package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Balises (2027-01-01) : posees sur la carte (UraniumKeys.WAYPOINTS), affichees a l'ecran avec leur distance. Une balise « Death » se pose toute seule ou l'on meurt et s'en va quand on y revient.
 * Gardees avec le joueur sur le serveur : elles suivent d'un ordinateur a l'autre et survivent a la mort.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumWaypoints {
    private UraniumWaypoints() {}

    static final int MAX = 64, NAME = 24;
    static final int[] COLORS = {0xFFFFC25A, 0xFF7BE83A, 0xFF4DA3FF, 0xFFB58CFF, 0xFFFF5FA2, 0xFF57E0C0, 0xFFE8EDF1};

    record Mark(String name, String dim, BlockPos at, int color, boolean shown, boolean death) {
        static final Codec<Mark> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("name").forGetter(Mark::name), Codec.STRING.fieldOf("dim").forGetter(Mark::dim), BlockPos.CODEC.fieldOf("at").forGetter(Mark::at),
                Codec.INT.fieldOf("color").forGetter(Mark::color), Codec.BOOL.fieldOf("shown").forGetter(Mark::shown), Codec.BOOL.fieldOf("death").forGetter(Mark::death)).apply(i, Mark::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Mark> STREAM = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Mark::name, ByteBufCodecs.STRING_UTF8, Mark::dim, BlockPos.STREAM_CODEC, Mark::at, ByteBufCodecs.INT, Mark::color, ByteBufCodecs.BOOL, Mark::shown, ByteBufCodecs.BOOL, Mark::death, Mark::new);
        int paint() { return death ? 0xFFFF4B4B : COLORS[Math.floorMod(color, COLORS.length)]; }
    }

    static final AttachmentType<List<Mark>> MARKS = AttachmentType.<List<Mark>>builder(() -> List.of()).serialize(Mark.CODEC.listOf().fieldOf("marks")).copyOnDeath().sync((holder, to) -> holder == to, Mark.STREAM.apply(ByteBufCodecs.list())).build();

    @SubscribeEvent
    public static void register(RegisterEvent e) { e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, h -> h.register(UraniumReactor.id("waypoints"), MARKS)); }

    private static String dim(Level l) { return l.dimension().identifier().toString(); }

    // ================================================================== paquet. at : la balise visee (sa place, unique par monde) ou, pour ADD, la nouvelle
    public record Edit(int op, BlockPos at, String name) implements CustomPacketPayload {
        static final int ADD = 0, REMOVE = 1, RENAME = 2, COLOR = 3, SHOW = 4;
        public static final Type<Edit> TYPE = new Type<>(UraniumReactor.id("waypoint_edit"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Edit> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Edit::op, BlockPos.STREAM_CODEC, Edit::at, ByteBufCodecs.stringUtf8(NAME), Edit::name, Edit::new);
        @Override public Type<Edit> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) { e.registrar("waypoints1").playToServer(Edit.TYPE, Edit.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p) edit(p, m); })); }

    private static void edit(ServerPlayer p, Edit m) {
        List<Mark> l = new ArrayList<>(p.getData(MARKS));
        String dim = dim(p.level()), name = m.name.strip();
        int i = 0;
        while (i < l.size() && !(l.get(i).at.equals(m.at) && l.get(i).dim.equals(dim))) i++;
        if (m.op == Edit.ADD) {
            if (l.size() >= MAX) { UraniumColossus.say(p, "No more than " + MAX + " waypoints", ChatFormatting.RED); return; }
            if (i < l.size() || !p.level().getWorldBorder().isWithinBounds(m.at)) return;
            l.add(new Mark(name.isEmpty() ? "Waypoint " + (l.size() + 1) : name, dim, m.at, l.size(), true, false));
        } else {
            if (i == l.size()) return;
            Mark k = l.get(i);
            switch (m.op) {
                case Edit.REMOVE -> l.remove(i);
                case Edit.RENAME -> { if (!name.isEmpty()) l.set(i, new Mark(name, k.dim, k.at, k.color, k.shown, k.death)); }
                case Edit.COLOR -> l.set(i, new Mark(k.name, k.dim, k.at, k.color + 1, k.shown, k.death));
                case Edit.SHOW -> l.set(i, new Mark(k.name, k.dim, k.at, k.color, !k.shown, k.death));
                default -> { return; }
            }
        }
        p.setData(MARKS, l);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void death(LivingDeathEvent e) {
        if (e.isCanceled() || !(e.getEntity() instanceof ServerPlayer p)) return;
        List<Mark> l = new ArrayList<>(p.getData(MARKS));
        l.removeIf(k -> k.death || k.at.equals(p.blockPosition()) && k.dim.equals(dim(p.level())));
        l.addFirst(new Mark("Death", dim(p.level()), p.blockPosition(), 0, true, true));
        p.setData(MARKS, l);
    }

    @SubscribeEvent
    public static void back(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0 || p.tickCount < 200 || !p.isAlive()) return; // mort pres de son lit : elle reste dix secondes
        List<Mark> l = p.getData(MARKS);
        if (l.isEmpty() || !l.getFirst().death || !l.getFirst().dim.equals(dim(p.level())) || l.getFirst().at.distToCenterSqr(p.position()) > 16) return;
        p.setData(MARKS, List.copyOf(l.subList(1, l.size())));
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent public static void layers(RegisterGuiLayersEvent e) { e.registerBelowAll(UraniumReactor.id("waypoints"), Client::hud); }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) { Minecraft m = Minecraft.getInstance(); while (UraniumKeys.WAYPOINTS.consumeClick()) if (m.player != null) m.setScreen(new Chart()); }

        static List<Mark> here(Player p) { String d = dim(p.level()); return p.getData(MARKS).stream().filter(k -> k.dim.equals(d)).toList(); }
        static String far(Player p, Mark k) { double d = Math.sqrt(k.at.distToCenterSqr(p.position())); return d < 1000 ? Math.round(d) + " m" : String.format(java.util.Locale.ROOT, "%.1f km", d / 1000); }
        static void gem(GuiGraphicsExtractor g, int x, int y, int r, int c) { for (int i = -r; i <= r; i++) { int w = r - Math.abs(i); g.fill(x - w - 1, y + i, x + w + 2, y + i + 1, 0xC0000000); } for (int i = -r + 1; i < r; i++) { int w = r - 1 - Math.abs(i); g.fill(x - w, y + i, x + w + 1, y + i + 1, c); } }

        static void hud(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft m = Minecraft.getInstance();
            if (m.player == null || m.options.hideGui || m.screen != null) return;
            Vec3 eye = m.gameRenderer.getMainCamera().position();
            Vec3 look = Vec3.directionFromRotation(m.gameRenderer.getMainCamera().xRot(), m.gameRenderer.getMainCamera().yRot());
            for (Mark k : here(m.player)) {
                if (!k.shown || !(k.death ? UraniumSettings.DEATHS : UraniumSettings.WAYPOINTS).on()) continue;
                Vec3 to = Vec3.atCenterOf(k.at).add(0, 1, 0), d = to.subtract(eye);
                if (d.lengthSqr() < 9 || d.normalize().dot(look) < 0.15) continue;
                Vec3 s = m.gameRenderer.projectPointToScreen(eye.add(d.normalize().scale(20))); // meme direction, mais jamais au-dela du plan lointain
                int x = (int) ((s.x + 1) / 2 * g.guiWidth()), y = (int) ((1 - s.y) / 2 * g.guiHeight());
                if (x < 0 || y < 0 || x > g.guiWidth() || y > g.guiHeight()) continue;
                gem(g, x, y, 5, k.paint());
                boolean aimed = Math.abs(x - g.guiWidth() / 2) < 40 && Math.abs(y - g.guiHeight() / 2) < 30;
                String t = aimed ? k.name + "  " + far(m.player, k) : far(m.player, k);
                int w = m.font.width(t);
                g.fill(x - w / 2 - 2, y + 8, x + w / 2 + 2, y + 18, 0x80000000);
                g.text(m.font, t, x - w / 2, y + 9, aimed ? 0xFFFFFFFF : 0xC0FFFFFF, false);
            }
        }
    }

    /** La carte du sol charge autour du joueur, et la liste des balises de ce monde. Clic sur la carte : une balise la ou l'on a clique. */
    static final class Chart extends Screen {
        private static final int N = 256, LIST = 150, ROW = 24;
        private static final Identifier ID = Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "chart");
        private BlockPos middle;
        private DynamicTexture tex;
        private EditBox name;
        private BlockPos chosen;
        private int top;
        Chart() { super(Component.literal("Map and waypoints")); }

        private int side() { return Math.min(Math.min(N, height - 44), width - LIST - 36); }
        private int mapX() { return (width - side() - LIST - 8) / 2; }
        private int mapY() { return (height - side()) / 2 + 6; }
        private int listX() { return mapX() + side() + 8; }
        private int rows() { return Math.max(1, (side() - 48) / ROW); }
        private List<Mark> marks() { return Client.here(minecraft.player); }
        private static void send(int op, BlockPos at, String n) { ClientPacketDistributor.sendToServer(new Edit(op, at, n)); }

        @Override
        protected void init() {
            if (tex == null) { middle = minecraft.player.blockPosition(); tex = new DynamicTexture("uranium_chart", N, N, true); minecraft.getTextureManager().register(ID, tex); draw(); }
            String old = name == null ? "" : name.getValue();
            name = addRenderableWidget(new EditBox(font, listX() + 4, mapY() + 4, LIST - 8, 16, Component.literal("Name")));
            name.setMaxLength(NAME);
            name.setHint(Component.literal("Name of the waypoint"));
            name.setValue(old);
            addRenderableWidget(Button.builder(Component.literal("Add one here"), b -> { send(Edit.ADD, minecraft.player.blockPosition(), name.getValue()); name.setValue(""); }).bounds(listX() + 4, mapY() + 24, 80, 16).build(UraniumReactorClient.Steel::new));
            addRenderableWidget(Button.builder(Component.literal("Rename"), b -> { if (chosen != null) send(Edit.RENAME, chosen, name.getValue()); }).bounds(listX() + 88, mapY() + 24, LIST - 92, 16).build(UraniumReactorClient.Steel::new));
        }

        /** Une couleur par bloc, plus claire ou plus sombre selon la pente, comme une carte du jeu. */
        private void draw() {
            Level l = minecraft.level;
            NativeImage img = tex.getPixels();
            BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
            boolean roof = l.dimensionType().hasCeiling();
            for (int x = 0; x < N; x++) {
                int before = Integer.MIN_VALUE;
                for (int z = 0; z < N; z++) {
                    int wx = middle.getX() + x - N / 2, wz = middle.getZ() + z - N / 2;
                    if (!l.hasChunk(wx >> 4, wz >> 4)) { img.setPixel(x, z, (x + z) % 8 == 0 ? 0xFF1A2229 : 0xFF0E1216); before = Integer.MIN_VALUE; continue; }
                    int y = roof ? Math.min(middle.getY() + 12, l.getMaxY()) : l.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz) - 1;
                    BlockState s = l.getBlockState(q.set(wx, y, wz));
                    while (y > l.getMinY() && s.getMapColor(l, q) == MapColor.NONE) s = l.getBlockState(q.set(wx, --y, wz));
                    MapColor c = s.getMapColor(l, q);
                    var shade = before == Integer.MIN_VALUE || y == before ? MapColor.Brightness.NORMAL : y > before ? MapColor.Brightness.HIGH : MapColor.Brightness.LOW;
                    img.setPixel(x, z, c == MapColor.NONE ? 0xFF0E1216 : 0xFF000000 | c.calculateARGBColor(shade));
                    before = y;
                }
            }
            tex.upload();
        }

        private int px(double wx) { return mapX() + side() / 2 + (int) Math.floor(wx - middle.getX()); }
        private int py(double wz) { return mapY() + side() / 2 + (int) Math.floor(wz - middle.getZ()); }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            int x = mapX(), y = mapY(), s = side(), lx = listX();
            g.fill(x - 6, y - 20, lx + LIST + 6, y + s + 6, 0xFF566877);
            g.fill(x - 5, y - 19, lx + LIST + 5, y + s + 5, 0xFF10151A);
            g.text(font, title, x, y - 13, 0xFFE8EDF1, false);
            BlockPos p = minecraft.player.blockPosition();
            String at = p.getX() + "  " + p.getY() + "  " + p.getZ();
            g.text(font, at, lx + LIST - font.width(at), y - 13, 0xFF8A939C, false);
            g.fill(x - 1, y - 1, x + s + 1, y + s + 1, 0xFF05070A);
            float in = (N - s) / 2f / N;
            g.blit(ID, x, y, x + s, y + s, in, 1 - in, in, 1 - in);
            g.enableScissor(x, y, x + s, y + s);
            List<Mark> l = marks();
            for (Mark k : l) {
                int kx = px(k.at.getX()), ky = py(k.at.getZ());
                Client.gem(g, Mth.clamp(kx, x + 4, x + s - 5), Mth.clamp(ky, y + 4, y + s - 5), k.at.equals(chosen) ? 6 : 4, k.paint()); // trop loin : au bord, du bon cote
            }
            Vec3 f = Vec3.directionFromRotation(0, minecraft.player.getYRot());
            int cx = px(minecraft.player.getX()), cy = py(minecraft.player.getZ());
            for (int i = 0; i < 7; i++) { int ax = cx + (int) Math.round(f.x * i), ay = cy + (int) Math.round(f.z * i); g.fill(ax - 1, ay - 1, ax + 2, ay + 2, 0xFF05070A); }
            for (int i = 0; i < 7; i++) { int ax = cx + (int) Math.round(f.x * i), ay = cy + (int) Math.round(f.z * i); g.fill(ax, ay, ax + 1, ay + 1, 0xFFFFFFFF); }
            g.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFF05070A);
            g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);
            g.disableScissor();
            g.fill(lx, y, lx + LIST, y + s, 0xFF1A2229);
            top = Math.clamp(top, 0, Math.max(0, l.size() - rows()));
            for (int i = top; i < Math.min(l.size(), top + rows()); i++) {
                Mark k = l.get(i);
                int ry = y + 46 + (i - top) * ROW;
                boolean over = mx >= lx && mx < lx + LIST && my >= ry && my < ry + ROW - 2;
                g.fill(lx + 2, ry, lx + LIST - 2, ry + ROW - 2, k.at.equals(chosen) ? 0xFF3A4652 : over ? 0xFF2B343E : 0xFF20282F);
                Client.gem(g, lx + 11, ry + 10, 5, k.shown ? k.paint() : 0xFF4A5462);
                g.text(font, font.plainSubstrByWidth(k.name, LIST - 64), lx + 21, ry + 2, k.shown ? 0xFFE8EDF1 : 0xFF8A939C, false);
                g.text(font, Client.far(minecraft.player, k), lx + 21, ry + 12, 0xFF8A939C, false);
                g.text(font, k.shown ? "Hide" : "Show", lx + LIST - 40, ry + 7, over && mx >= lx + LIST - 42 && mx < lx + LIST - 16 ? 0xFFFFC25A : 0xFFB6C0CA, false);
                g.text(font, "x", lx + LIST - 12, ry + 6, over && mx >= lx + LIST - 16 ? 0xFFFF4B4B : 0xFFB6C0CA, false);
            }
            if (l.isEmpty()) { int ty = y + 52; for (var t : font.split(Component.literal("No waypoint yet. Click the map, or add one where you stand."), LIST - 12)) { g.text(font, t, lx + 6, ty, 0xFF8A939C, false); ty += 10; } }
            else if (l.size() > rows()) g.text(font, (top + 1) + "-" + Math.min(l.size(), top + rows()) + " / " + l.size(), lx + 4, y + s - 9, 0xFF8A939C, false);
            super.extractRenderState(g, mx, my, a);
            if (over(mx, my)) {
                int wx = middle.getX() + mx - x - s / 2, wz = middle.getZ() + my - y - s / 2;
                g.setTooltipForNextFrame(font, Component.literal(wx + "  " + wz + "  Click: new waypoint"), mx, my);
            } else for (int i = top; i < Math.min(l.size(), top + rows()); i++) if (Math.abs(mx - lx - 11) < 7 && Math.abs(my - (y + 56 + (i - top) * ROW)) < 7 && !l.get(i).death) g.setTooltipForNextFrame(font, Component.literal("Click: change its color"), mx, my);
        }

        private boolean over(double mx, double my) { return mx >= mapX() && mx < mapX() + side() && my >= mapY() && my < mapY() + side(); }

        @Override
        public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
            if (super.mouseClicked(e, twice)) return true;
            setFocused(null);
            if (over(e.x(), e.y())) {
                int wx = middle.getX() + (int) e.x() - mapX() - side() / 2, wz = middle.getZ() + (int) e.y() - mapY() - side() / 2;
                boolean known = minecraft.level.hasChunk(wx >> 4, wz >> 4) && !minecraft.level.dimensionType().hasCeiling();
                send(Edit.ADD, new BlockPos(wx, known ? minecraft.level.getHeight(Heightmap.Types.MOTION_BLOCKING, wx, wz) : minecraft.player.getBlockY(), wz), name.getValue());
                name.setValue("");
                return true;
            }
            List<Mark> l = marks();
            int i = top + (int) Math.floor((e.y() - mapY() - 46) / ROW);
            double in = e.x() - listX();
            if (in < 0 || in >= LIST || e.y() < mapY() + 46 || i >= l.size() || i >= top + rows()) return false;
            Mark k = l.get(i);
            if (in >= LIST - 16) { send(Edit.REMOVE, k.at, ""); if (k.at.equals(chosen)) chosen = null; }
            else if (in >= LIST - 42) send(Edit.SHOW, k.at, "");
            else if (in < 20 && !k.death) send(Edit.COLOR, k.at, "");
            else { chosen = k.at; name.setValue(k.name); }
            return true;
        }

        @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { top -= (int) Math.signum(dy); return true; }
        @Override public boolean keyPressed(KeyEvent e) { if (!name.isFocused() && UraniumKeys.WAYPOINTS.getKey().getValue() == e.key()) { onClose(); return true; } return super.keyPressed(e); }
        @Override public void removed() { if (tex != null) { minecraft.getTextureManager().release(ID); tex = null; } }
        @Override public boolean isPauseScreen() { return false; }
    }
}
