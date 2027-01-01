package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.mcreator.uranium.UraniumDatacenter.BayMenu;
import net.mcreator.uranium.UraniumDatacenter.Order;
import net.mcreator.uranium.UraniumDatacenter.View;
import net.mcreator.uranium.UraniumReactorClient.Zone;
import net.mcreator.uranium.init.UraniumModBlockEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import static net.mcreator.uranium.UraniumDatacenter.*;
import static net.mcreator.uranium.UraniumReactorClient.*;

/** Datacenter, cote client : modules visibles dans les baies, texte de la console murale, ecrans. */
@EventBusSubscriber(modid = "uranium", value = Dist.CLIENT)
public final class UraniumDatacenterClient {
    private UraniumDatacenterClient() {}

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(UraniumModBlockEntities.SERVER_CABINET.get(), Rack::new);
        e.registerBlockEntityRenderer(UraniumModBlockEntities.FLUID_CABINET.get(), Rack::new);
        e.registerBlockEntityRenderer(UraniumModBlockEntities.OPS_CONSOLE.get(), Wall::new);
    }

    @SubscribeEvent
    public static void screens(RegisterMenuScreensEvent e) { e.register(BAY_MENU, BayScreen::new); e.register(UraniumRack.MENU, RackScreen::new); }

    static void accept(View v) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof Ops o) o.v = v.data();
        else if (v.open()) mc.setScreen(new Ops(v.data()));
    }

    /** Couleur d'un etat de UraniumDatacenter.state, la meme sur la baie, dans son ecran et sur la console. */
    static int diskColor(char k) { return switch (k) { case 'e' -> GOOD; case 'o' -> 0xFF3F8CFF; case 'n' -> WARN; default -> BAD; }; }
    static String diskText(char k) { return switch (k) { case 'e' -> "empty"; case 'o' -> "in use"; case 'n' -> "no room for new types"; case 'f' -> "disk full"; default -> "failed disk"; }; }

    // ================================================================== modules dans la baie
    static final class Modules extends BlockEntityRenderState { float yaw; int light; final List<@Nullable ItemStackRenderState> rows = new ArrayList<>(); }

    static final class Rack implements BlockEntityRenderer<BlockEntity, Modules> {
        private final ItemModelResolver models;
        /** Un module ne bouge pas : son modele n'est resolu qu'une fois, pour toutes les baies. */
        private final Map<String, ItemStackRenderState> cache = new HashMap<>();
        Rack(BlockEntityRendererProvider.Context c) { models = c.itemModelResolver(); }

        private static @Nullable String model(char c, boolean on) {
            return switch (c) {
                case 'x' -> on ? "dc_disk_fail" : "dc_disk_off";
                case 'e' -> on ? "dc_disk_empty" : "dc_disk_off";
                case 'o' -> on ? "dc_disk_ok" : "dc_disk_off";
                case 'n' -> on ? "dc_disk_types" : "dc_disk_off";
                case 'f' -> on ? "dc_disk_full" : "dc_disk_off";
                case 'r' -> on ? "dc_raid" : "dc_raid_off";
                case 'c' -> on ? "dc_compress" : "dc_compress_off";
                case 's' -> on ? "dc_switch" : "dc_switch_off";
                case 't' -> on ? "dc_switch_busy" : "dc_switch_off";
                case 'u' -> on ? "dc_ups" : "dc_ups_off";
                default -> null;
            };
        }

        @Override public Modules createRenderState() { return new Modules(); }

        @Override
        public void extractRenderState(BlockEntity be, Modules s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
            BlockEntityRenderState.extractBase(be, s, crack);
            s.rows.clear();
            s.light = UraniumReactor.is(be.getBlockState(), "formed") ? 0xF000F0 : s.lightCoords; // une baie allumee brille dans le noir
            s.yaw = 180 - UraniumReactor.facing(be.getBlockState()).toYRot();
            String led = be.getPersistentData().getStringOr("dcLed", "");
            boolean on = UraniumReactor.is(be.getBlockState(), "formed");
            long now = be.getLevel().getGameTime();
            for (char c : led.toCharArray()) { // un disque clignote vite quand il travaille, lentement quand il est en panne
                String m = model(Character.toLowerCase(c), on && !(Character.isUpperCase(c) ? now / 2 % 2 == 0 : c == 'x' && now / 10 % 2 == 0));
                s.rows.add(m == null ? null : cache.computeIfAbsent(m, k -> {
                    ItemStack i = new ItemStack(Items.STICK);
                    i.set(DataComponents.ITEM_MODEL, UraniumReactor.id(k));
                    ItemStackRenderState r = new ItemStackRenderState();
                    models.updateForTopItem(r, i, ItemDisplayContext.NONE, be.getLevel(), null, 0);
                    return r;
                }));
            }
        }

        @Override
        public void submit(Modules s, PoseStack ps, SubmitNodeCollector out, CameraRenderState cam) {
            ps.pushPose();
            ps.translate(0.5, 0.5, 0.5);
            ps.mulPose(Axis.YP.rotationDegrees(s.yaw));
            for (int i = 0; i < s.rows.size(); i++) {
                if (s.rows.get(i) == null) continue;
                ps.pushPose();
                ps.translate(0, (5.5 - i) / 16, 0); // douze unites, de 14 a 2, la premiere en haut
                s.rows.get(i).submit(ps, out, s.light, OverlayTexture.NO_OVERLAY, 0);
                ps.popPose();
            }
            ps.popPose();
        }
    }

    // ================================================================== texte de la console murale
    static final class Lines extends BlockEntityRenderState { float yaw; String[] text = {}; }

    static final class Wall implements BlockEntityRenderer<BlockEntity, Lines> {
        private final Font font;
        Wall(BlockEntityRendererProvider.Context c) { font = c.font(); }
        @Override public Lines createRenderState() { return new Lines(); }

        @Override
        public void extractRenderState(BlockEntity be, Lines s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
            BlockEntityRenderState.extractBase(be, s, crack);
            s.yaw = 180 - UraniumReactor.facing(be.getBlockState()).toYRot();
            s.text = be.getPersistentData().getStringOr("dcLed", "").split("\\|");
        }

        @Override
        public void submit(Lines s, PoseStack ps, SubmitNodeCollector out, CameraRenderState cam) {
            if (s.text.length < 5) return;
            int lamp = s.text[0].equals("0") ? GOOD : s.text[0].equals("1") ? WARN : BAD;
            ps.pushPose();
            ps.translate(0.5, 0.5, 0.5);
            ps.mulPose(Axis.YP.rotationDegrees(s.yaw));
            ps.translate(0, 0.33, 11.8 / 16 - 0.5 - 0.004);
            ps.mulPose(Axis.YP.rotationDegrees(180));
            ps.scale(0.0105f, -0.0105f, 0.0105f);
            for (int i = 1; i < s.text.length; i++) {
                int col = i == 1 ? s.text[1].equals("ONLINE") ? GOOD : BAD : i == s.text.length - 1 ? lamp : 0xFF9FE8FF;
                out.submitText(ps, -font.width(s.text[i]) / 2f, (i - 1) * 11, Component.literal(s.text[i]).getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, 0xF000F0, col, 0, 0);
            }
            ps.popPose();
        }
    }

    // ================================================================== ecran d'une baie
    public static final class BayScreen extends AbstractContainerScreen<BayMenu> {
        public BayScreen(BayMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 176); }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            UraniumStorage.Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            for (int i = 0; i < menu.size; i++) {
                int x = leftPos + menu.slots.get(i).x, y = topPos + menu.slots.get(i).y;
                UraniumStorage.Ui.slot(g, x, y);
                if (UraniumDatacenter.failed(menu.slots.get(i).getItem())) g.fill(x, y, x + 16, y + 16, 0x90FF2020);
            }
            for (int i = 0; i < menu.size; i++) { // apres toutes les cases, sinon la rangee du bas cache les voyants de celle du haut
                char k = UraniumDatacenter.state(menu.slots.get(i).getItem(), UraniumDatacenter.factor(menu.slots.get(i).container));
                if (k != '.') g.fill(leftPos + menu.slots.get(i).x, topPos + menu.slots.get(i).y + 16, leftPos + menu.slots.get(i).x + 16, topPos + menu.slots.get(i).y + 18, diskColor(k));
            }
            frame(g, leftPos + 7, topPos + 59, 162, 24, 0xFF0D1116);
            UraniumStorage.Ui.playerSlots(g, leftPos, topPos + 94);
        }

        @Override
        protected List<Component> getTooltipFromContainerItem(ItemStack s) {
            List<Component> out = new ArrayList<>(super.getTooltipFromContainerItem(s));
            if (hoveredSlot != null && hoveredSlot.index < menu.size) {
                char k = UraniumDatacenter.state(s, UraniumDatacenter.factor(hoveredSlot.container));
                if (k != '.') out.add(1, Component.literal("State: " + diskText(k)).withColor(diskColor(k) & 0xFFFFFF));
            }
            return out;
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, title, 8, 6, INK, false);
            g.text(font, playerInventoryTitle, 8, 84, INK, false);
            int t = menu.info[0].get(), build = menu.info[4].get(), lost = menu.info[6].get();
            boolean on = menu.info[5].get() == 1;
            small(g, font, on ? "ONLINE" : "NO POWER", 12, 63, on ? GOOD : BAD, 0.85f);
            small(g, font, menu.info[1].get() + " FE/t   reserve " + menu.info[2].get() + "%", 66, 63, INK, 0.85f);
            if (menu.size == 8) { small(g, font, "Archives what nobody uses above 80% full", 12, 73, DIM, 0.75f); return; }
            small(g, font, t == -999 ? "outdoors" : t / 10 + " C", 12, 73, t >= 450 ? BAD : t >= 380 ? WARN : INK, 0.85f);
            small(g, font, build > 0 ? "Rebuilding " + build + "%" : lost > 0 ? lost + " failed disk" + (lost > 1 ? "s" : "") : "Capacity x" + menu.info[3].get() / 100.0, 66, 73, build > 0 ? WARN : lost > 0 ? BAD : INK, 0.85f);
        }
    }

    // ================================================================== baie de calcul
    static final String[] TASK_TIPS = {"Speeds up the autocrafting of its network and of its room.\nWith a CPU it also crafts the patterns below by itself.\nBetter CPUs: faster. RAM: longer and more jobs.",
            "Rebuilds RAID disks faster in the cabinets of its network.\nBetter GPUs: faster.", "Repairs the failed disks of its network, one by one, without a kit.\nBetter GPUs: faster.",
            "Speeds up the finished machines of its room, up to twice as fast.\nThey also use more power. Better GPUs: faster."};

    public static final class RackScreen extends AbstractContainerScreen<UraniumRack.RackMenu> {
        final Board b = new Board();

        public RackScreen(UraniumRack.RackMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 224); }

        private int v(int i) { return menu.info[i].get(); }
        private void press(int id) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); }
        private void key(GuiGraphicsExtractor g, int mx, int my, int x, int y, int w, String s, boolean lit, int col, String tip, int id) {
            b.button(g, mx, my, x, y, w, 13, "", lit, col, tip, () -> press(id));
            small(g, font, s, x + w / 2f - font.width(s) * 0.35f, y + 4, lit ? 0xFFFFFFFF : INK, 0.7f);
        }

        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return b.click(e) || super.mouseClicked(e, dbl); }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            b.frameTime();
            int x = leftPos, y = topPos, state = v(0), load = v(2) - 1;
            boolean on = (state & 1) != 0, run = (state & 8) != 0;
            UraniumStorage.Ui.panel(g, x, y, imageWidth, imageHeight);
            frame(g, x + 7, y + 17, 162, 41, 0xFF0D1116);
            for (int i = 0; i < 2; i++) {
                int by = y + 30 + i * 9;
                small(g, font, i == 0 ? "CPU" : "GPU", x + 12, by, INK, 0.8f);
                g.fill(x + 30, by, x + 90, by + 6, 0xFF2A323C);
                g.fill(x + 31, by + 1, x + 31 + 58 * Math.min(100, v(3 + i)) / 100, by + 5, i == 0 ? COLD : 0xFFB58CFF);
                small(g, font, v(3 + i) + "%", x + 93, by, INK, 0.8f);
            }
            for (int i = 0; i < UraniumRack.SIZE; i++) UraniumStorage.Ui.slot(g, x + menu.slots.get(i).x, y + menu.slots.get(i).y);
            UraniumStorage.Ui.playerSlots(g, x, y + 142);
            key(g, mx, my, x + 7, y + 88, 20, on ? "ON" : "OFF", on, GOOD, "Power", 0);
            int[] w = {28, 34, 31, 43};
            for (int i = 0, bx = x + 29; i < 4; bx += w[i++] + 2) key(g, mx, my, bx, y + 88, w[i], UraniumRack.TASKS[i], v(1) == i, i == UraniumRack.OVERCLOCK ? WARN : COLD, TASK_TIPS[i], 10 + i);
            key(g, mx, my, x + 118, y + 102, 50, load < 0 ? "Load: AUTO" : "Load: " + load + "%", load >= 0, WARN, "AUTO: does its task.\nA fixed load does nothing useful: it only makes heat, to test the cooling.", 1);
            String st = (state & 4) != 0 ? "Shut down: too hot" : (state & 2) == 0 ? "No power: PDU or wire" : !on ? "Off" : !run ? "Stopped: room too hot" : load >= 0 ? "Fixed load" : v(8) != 2 && v(1) != UraniumRack.OVERCLOCK ? v(8) == 0 ? "Not on a storage network" : "Storage network offline"
                    : v(1) == UraniumRack.REPAIR && v(9) > 0 ? "Repairing a disk: " + v(9) + "%" : (state & 16) != 0 ? "Working" : "Waiting for work";
            small(g, font, st, x + 12, y + 20, run ? v(8) != 2 && load < 0 && v(1) != UraniumRack.OVERCLOCK ? WARN : GOOD : on ? BAD : DIM, 0.85f);
            small(g, font, "x" + v(10), x + 152, y + 20, INK, 0.85f);
            small(g, font, v(5) / 10 + " C", x + 118, y + 30, v(5) >= 900 ? BAD : v(5) >= 750 ? WARN : INK, 0.8f);
            small(g, font, "air " + v(6) / 10 + " C", x + 118, y + 39, DIM, 0.8f);
            small(g, font, String.format(Locale.ROOT, "Heat %.1f kW, uses %.0f FE/t", v(7) / 100.0, v(7) / 100.0 * UraniumClimate.FE_PER_KW), x + 12, y + 49, INK, 0.8f);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, title, 8, 6, INK, false);
            small(g, font, "CPU", 9, 60, DIM, 0.75f);
            small(g, font, "GPU", 54, 60, DIM, 0.75f);
            small(g, font, "RAM", 99, 60, DIM, 0.75f);
            small(g, font, "Patterns (needs a CPU)", 9, 104, INK, 0.75f);
            small(g, font, playerInventoryTitle.getString(), 9, 133, INK, 0.75f);
            b.tips(g, mx, my);
        }
    }

    // ================================================================== console de supervision
    static final class Ops extends Screen {
        static final int W = 340, H = 226;
        static final String[] TABS = {"OVERVIEW", "CABINETS", "STOCK", "ACCESS", "HISTORY", "TAPES", "CAMERAS"}, LEVELS = {"NONE", "READ", "DEPOSIT", "WITHDRAW", "ADMIN"};
        final Board b = new Board();
        CompoundTag v;
        int tab, scroll;

        Ops(CompoundTag v) { super(Component.literal("Operations Console")); this.v = v; }

        void send(int op, int arg, String who) { ClientPacketDistributor.sendToServer(new Order(v.getLongOr("p", 0), op, arg, who)); }
        boolean admin() { return v.getIntOr("me", 0) >= ADMIN; }

        List<CompoundTag> list(String k) {
            List<CompoundTag> l = new ArrayList<>();
            for (Tag t : v.getListOrEmpty(k)) if (t instanceof CompoundTag c) l.add(c);
            return l;
        }

        static ItemStack item(CompoundTag t) { return stack(Minecraft.getInstance().level, t); }

        @Override public boolean isPauseScreen() { return false; }
        @Override public void onClose() { send(CLOSE, 0, ""); super.onClose(); }
        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return b.click(e) || super.mouseClicked(e, dbl); }
        @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { scroll -= (int) Math.signum(sy); return true; }
        @Override public boolean keyPressed(KeyEvent e) {
            if (minecraft.options.keyInventory.matches(e)) { onClose(); return true; }
            return super.keyPressed(e);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractRenderState(g, mx, my, a);
            b.frameTime();
            int x = (width - W) / 2, y = (height - H) / 2;
            var al = v.getListOrEmpty("alerts");
            boolean grave = !al.isEmpty() && al.getStringOr(0, "").startsWith("2");
            b.shell(g, x, y, W, H, "OPERATIONS CONSOLE", al.isEmpty() ? GOOD : grave ? b.time % 1 < 0.5 ? BAD : 0xFF501818 : WARN);
            for (int i = 0; i < TABS.length; i++) {
                int k = i;
                b.button(g, mx, my, x + 5 + i * 47, y + 19, 46, 13, "", tab == i, COLD, null, () -> { tab = k; scroll = 0; });
                small(g, b.font, TABS[i], x + 28 + i * 47 - b.font.width(TABS[i]) * 0.35f, y + 23, tab == i ? 0xFFFFFFFF : INK, 0.7f);
            }
            panel(g, x + 5, y + 34, W - 10, H - 39);
            int px = x + 10, py = y + 39;
            switch (tab) {
                case 0 -> overview(g, px, py, mx, my);
                case 1 -> cabinets(g, px, py, mx, my);
                case 2 -> stock(g, px, py, mx, my);
                case 3 -> people(g, px, py, mx, my);
                case 4 -> history(g, px, py);
                case 5 -> tapes(g, px, py, mx, my);
                default -> cameras(g, px, py, mx, my);
            }
            b.tips(g, mx, my);
        }

        /** Les lignes visibles, et la barre de defilement. */
        private <T> List<T> page(GuiGraphicsExtractor g, List<T> l, int shown, int x, int y, int h) {
            scroll = Math.clamp(scroll, 0, Math.max(0, l.size() - shown));
            if (l.size() > shown) {
                int k = Math.max(6, h * shown / l.size()), o = (h - k) * scroll / (l.size() - shown);
                g.fill(x + 316, y, x + 318, y + h, 0xFF0B0D10);
                g.fill(x + 316, y + o, x + 318, y + o + k, DIM);
            }
            return l.subList(scroll, Math.min(l.size(), scroll + shown));
        }

        private void line(GuiGraphicsExtractor g, String k, String s, int x, int y, int col) {
            small(g, b.font, k, x, y, DIM, 0.8f);
            small(g, b.font, s, x + 56, y, col, 0.8f);
        }

        void overview(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
            Font f = b.font;
            long[] s = v.getLongArray("space").orElse(new long[3]);
            int[] up = v.getIntArray("links").orElse(new int[2]);
            int pct = s[1] == 0 ? 0 : (int) (s[0] * 100 / s[1]), draw = v.getIntOr("draw", 0), ups = v.getIntOr("ups", 0);
            boolean online = v.getBooleanOr("online", false);
            line(g, "Status", online ? "ONLINE" : "OFFLINE", x, y, online ? GOOD : BAD);
            line(g, "Disks", pct + "% of " + UraniumPower.amount(s[1]) + " bytes", x, y + 13, pct > 90 ? WARN : INK);
            g.fill(x, y + 23, x + 142, y + 29, 0xFF0B0D10);
            g.fill(x + 1, y + 24, x + 1 + 140 * Math.min(100, pct) / 100, y + 28, pct > 90 ? WARN : COLD);
            line(g, "Types", Long.toString(s[2]), x, y + 35, INK);
            line(g, "Cabinets", v.getListOrEmpty("cabs").size() + ",  " + draw + " FE/t", x, y + 48, INK);
            line(g, "PDU", v.getIntOr("pdus", 0) == 0 ? "none" : fe(v.getLongOr("pdu", 0)) + " FE", x, y + 61, v.getIntOr("pdus", 0) > 0 && v.getLongOr("pdu", 0) == 0 ? BAD : INK);
            line(g, "Autonomy", draw == 0 ? "-" : (v.getLongOr("pdu", 0) + ups) / draw / 20 + " s without mains", x, y + 74, INK);
            line(g, "Switches", v.getIntOr("sw", 0) + " / 4", x, y + 87, INK);
            line(g, "Site links", up[1] == 0 ? "none" : up[0] + " / " + up[1] + " up", x, y + 100, up[0] < up[1] ? WARN : INK);
            line(g, "Tapes", Integer.toString(v.getIntOr("tapes", 0)), x, y + 113, INK);
            line(g, "Autocraft", v.getStringOr("jobs", "").isEmpty() ? "-" : v.getStringOr("jobs", ""), x, y + 126, INK);
            int flow = v.getIntOr("flow", 0);
            line(g, "Cooling", flow > 0 ? "water, " + flow + " mB/s" : "air only", x, y + 139, flow > 0 ? COLD : INK);
            b.zones.add(new Zone(x, y + 137, 150, 11, null, "Water in the fluid cells of the network cools\nits cabinets and compute racks by 6 C.\nIt never touches the last " + UraniumDatacenter.WATER_KEPT / 1000 + " buckets."));
            boolean mute = v.getBooleanOr("mute", false);
            b.button(g, mx, my, x, y + 160, 80, 14, mute ? "ALARM OFF" : "ALARM ON", !mute, WARN, "Sound of the console when something serious happens.", admin() ? () -> send(MUTE, 0, "") : null);
            var al = v.getListOrEmpty("alerts");
            small(g, f, al.isEmpty() ? "NO ALERT" : al.size() + " ALERT" + (al.size() > 1 ? "S" : ""), x + 156, y, al.isEmpty() ? GOOD : WARN, 0.9f);
            List<String> lines = new ArrayList<>();
            for (Tag t : al) if (t instanceof StringTag q) lines.add(q.value());
            int yy = y + 13;
            for (String q : page(g, lines, 13, x, y + 13, 162)) {
                g.fill(x + 156, yy, x + 158, yy + 8, q.startsWith("2") ? BAD : WARN);
                String cut = f.plainSubstrByWidth(q.substring(1), 210);
                small(g, f, cut, x + 161, yy + 1, INK, 0.72f);
                if (cut.length() < q.length() - 1) b.zones.add(new Zone(x + 156, yy, 158, 10, null, q.substring(1)));
                yy += 12;
            }
        }

        void rack(GuiGraphicsExtractor g, CompoundTag c, int x, int y, int mx, int my) {
            Font f = b.font;
            String who = Long.toString(c.getLongOr("p", 0)), st = c.getStringOr("st", "");
            boolean on = c.getBooleanOr("on", false), run = c.getBooleanOr("run", false);
            float t = c.getFloatOr("t", 20);
            g.fill(x, y, x + 312, y + 23, 0xFF20262D);
            g.fill(x, y, x + 2, y + 23, run ? COLD : on ? BAD : DIM);
            small(g, f, "Compute " + BlockPos.of(c.getLongOr("p", 0)).toShortString(), x + 6, y + 3, INK, 0.8f);
            small(g, f, st, x + 6, y + 13, run ? c.getBooleanOr("busy", false) ? GOOD : DIM : on ? BAD : DIM, 0.75f);
            b.zones.add(new Zone(x, y, 100, 23, null, c.getStringOr("parts", "")));
            int[] w = {28, 34, 31, 43};
            b.button(g, mx, my, x + 104, y + 5, 20, 13, "", on, GOOD, null, admin() ? () -> send(RACK_POWER, 0, who) : null);
            small(g, f, on ? "ON" : "OFF", x + 114 - f.width(on ? "ON" : "OFF") * 0.35f, y + 9, INK, 0.7f);
            for (int i = 0, bx = x + 126; i < 4; bx += w[i++] + 2) {
                int k = i;
                boolean lit = c.getIntOr("task", 0) == i;
                b.button(g, mx, my, bx, y + 5, w[i], 13, "", lit, i == UraniumRack.OVERCLOCK ? WARN : COLD, TASK_TIPS[i], admin() ? () -> send(RACK_TASK, k, who) : null);
                small(g, f, UraniumRack.TASKS[i], bx + w[i] / 2f - f.width(UraniumRack.TASKS[i]) * 0.35f, y + 9, lit ? 0xFFFFFFFF : INK, 0.7f);
            }
            small(g, f, Math.round(t) + " C", x + 274, y + 3, t >= UraniumClimate.RACK_SLOW ? BAD : t >= 75 ? WARN : INK, 0.8f);
            small(g, f, c.getIntOr("cost", 0) + " FE/t", x + 274, y + 13, DIM, 0.75f);
        }

        void cabinets(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
            Font f = b.font;
            List<CompoundTag> l = list("cabs");
            l.addAll(list("racks"));
            if (l.isEmpty()) { g.centeredText(f, "No server cabinet or compute rack on this network.", x + 160, y + 80, DIM); return; }
            for (CompoundTag c : page(g, l, 7, x, y, 175)) {
                if (c.contains("task")) { rack(g, c, x, y, mx, my); y += 25; continue; }
                boolean on = c.getBooleanOr("on", false);
                float t = c.getFloatOr("t", Float.NaN);
                g.fill(x, y, x + 312, y + 23, 0xFF20262D);
                g.fill(x, y, x + 2, y + 23, on ? GOOD : BAD);
                small(g, f, BlockPos.of(c.getLongOr("p", 0)).toShortString(), x + 6, y + 3, INK, 0.8f);
                small(g, f, !on ? "No power" : c.getIntOr("build", 0) > 0 ? "Rebuilding " + c.getIntOr("build", 0) + "%" : c.getBooleanOr("raid", false) ? "RAID" : "No RAID", x + 6, y + 13, !on ? BAD : c.getIntOr("build", 0) > 0 ? WARN : DIM, 0.75f);
                String led = c.getStringOr("led", "");
                for (int i = 0; i < led.length(); i++) {
                    boolean busy = Character.isUpperCase(led.charAt(i));
                    char k = Character.toLowerCase(led.charAt(i));
                    int col = !on && k != '.' ? 0xFF454C55 : switch (k) { case 'x', 'e', 'o', 'n', 'f' -> diskColor(k); case 'r' -> 0xFFB58CFF; case 'c' -> 0xFFE08A40; case 's', 't' -> COLD; case 'u' -> 0xFFFFE27A; default -> 0xFF12161B; };
                    g.fill(x + 92 + i * 10, y + 6, x + 100 + i * 10, y + 17, col);
                    if (k == 'x') g.centeredText(f, "x", x + 96 + i * 10, y + 7, 0xFFFFFFFF);
                    if (k != '.') b.zones.add(new Zone(x + 92 + i * 10, y + 6, 8, 11, null, "Bay " + (i + 1) + ": " + switch (k) { case 'x', 'e', 'o', 'n', 'f' -> diskText(k) + (busy ? ", working" : ""); case 'r' -> "RAID controller"; case 'c' -> "compression"; case 'u' -> "UPS"; default -> "switch"; }));
                }
                small(g, f, Float.isNaN(t) ? "outdoors" : Math.round(t) + " C", x + 222, y + 3, t >= UraniumDatacenter.HOT ? BAD : t >= 38 ? WARN : INK, 0.8f);
                small(g, f, c.getIntOr("cost", 0) + " FE/t", x + 222, y + 13, DIM, 0.75f);
                int cap = Math.max(1, c.getIntOr("cap", 1)), e = c.getIntOr("fe", 0);
                g.fill(x + 264, y + 8, x + 306, y + 15, 0xFF0B0D10);
                g.fill(x + 265, y + 9, x + 265 + (int) (40L * Math.min(e, cap) / cap), y + 14, 0xFFFFE27A);
                b.zones.add(new Zone(x + 264, y + 8, 42, 7, null, fe(e) + " / " + fe(cap) + " FE"));
                y += 25;
            }
        }

        void stock(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
            Font f = b.font;
            List<CompoundTag> l = list("rules");
            if (l.isEmpty()) { g.centeredText(f, "Right-click the console with an item to watch its stock.", x + 160, y + 80, DIM); return; }
            for (CompoundTag r : page(g, l, 8, x, y, 176)) {
                ItemStack i = item(r);
                int h = r.getIntOr("h", 0);
                long min = r.getLongOr("min", 0), have = r.getLongOr("have", 0);
                boolean auto = r.getBooleanOr("auto", false), ok = admin();
                String why = r.getStringOr("why", "");
                g.fill(x, y, x + 312, y + 20, 0xFF20262D);
                g.fill(x, y, x + 2, y + 20, r.getBooleanOr("low", false) ? BAD : GOOD);
                g.item(i, x + 4, y + 2);
                small(g, f, f.plainSubstrByWidth(i.getHoverName().getString(), 130), x + 24, y + 3, INK, 0.8f);
                small(g, f, have + " in stock, minimum " + min + (why.isEmpty() ? "" : "  (!)"), x + 24, y + 12, r.getBooleanOr("low", false) ? WARN : DIM, 0.7f);
                if (!why.isEmpty()) b.zones.add(new Zone(x + 24, y, 130, 20, null, why));
                int[] step = {-64, -1, 1, 64};
                for (int k = 0; k < 4; k++) { int d = step[k]; b.button(g, mx, my, x + 158 + k * 25, y + 3, 24, 14, (d > 0 ? "+" : "") + d, false, COLD, null, ok ? () -> send(RULE_MIN, h, Integer.toString(d)) : null); }
                b.button(g, mx, my, x + 260, y + 3, 32, 14, "AUTO", auto, GOOD, "Orders a craft by itself when the stock is low.\nNeeds a pattern in a crafting assembler.", ok ? () -> send(RULE_AUTO, h, "") : null);
                b.button(g, mx, my, x + 294, y + 3, 14, 14, "x", false, BAD, "Stop watching", ok ? () -> send(DROP_RULE, h, "") : null);
                y += 22;
            }
        }

        void people(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
            Font f = b.font;
            boolean locked = v.getBooleanOr("locked", false);
            b.button(g, mx, my, x, y, 90, 14, locked ? "RESTRICTED" : "OPEN TO ALL", locked, WARN, "Restricted: only the people below can use this network,\nbreak its blocks or build against it.\nServer operators always can.", admin() ? () -> send(LOCK, 0, "") : null);
            small(g, f, "Right-click the console with a signed badge to add its owner.", x + 96, y + 4, DIM, 0.72f);
            if (!admin()) { g.centeredText(f, "Your level: " + LEVELS[v.getIntOr("me", 0)], x + 160, y + 80, DIM); return; }
            y += 19;
            for (CompoundTag u : page(g, list("users"), 8, x, y, 152)) {
                String id = u.getStringOr("id", "");
                boolean me = id.equals(v.getStringOr("id", ""));
                int lv = Math.clamp(u.getIntOr("lv", 0), NONE, ADMIN);
                g.fill(x, y, x + 312, y + 17, 0xFF20262D);
                small(g, f, u.getStringOr("n", "?"), x + 6, y + 5, INK, 0.85f);
                for (int k = READ; k <= ADMIN; k++) { int q = k; b.button(g, mx, my, x + 92 + (k - 1) * 50, y + 2, 49, 13, "", lv == k, k == ADMIN ? WARN : COLD, null, me ? null : () -> send(LEVEL, q, id)); small(g, f, LEVELS[k], x + 116 + (k - 1) * 50 - f.width(LEVELS[k]) * 0.35f, y + 6, lv == k ? 0xFFFFFFFF : DIM, 0.7f); }
                b.button(g, mx, my, x + 296, y + 2, 13, 13, "x", false, BAD, "Remove from the list", me ? null : () -> send(DROP_USER, 0, id));
                y += 19;
            }
        }

        void cameras(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
            Font f = b.font;
            List<CompoundTag> l = list("cams");
            if (l.isEmpty()) { g.centeredText(f, "No security camera within " + UraniumSecurity.SIGHT + " blocks.", x + 160, y + 74, DIM); g.centeredText(f, "Others see yours only on a restricted network you run.", x + 160, y + 88, DIM); return; }
            for (CompoundTag c : page(g, l, 9, x, y, 176)) {
                BlockPos q = BlockPos.of(c.getLongOr("p", 0));
                int k = l.indexOf(c);
                g.fill(x, y, x + 312, y + 17, 0xFF20262D);
                small(g, f, String.format(Locale.ROOT, "CAM %02d", k + 1), x + 6, y + 5, COLD, 0.85f);
                small(g, f, q.toShortString(), x + 60, y + 5, INK, 0.8f);
                small(g, f, c.getStringOr("n", ""), x + 150, y + 5, DIM, 0.8f);
                b.button(g, mx, my, x + 262, y + 2, 47, 13, "WATCH", false, COLD, null, () -> minecraft.setScreen(new UraniumSecurityClient.Feed(this, l, k)));
                y += 19;
            }
        }

        void history(GuiGraphicsExtractor g, int x, int y) {
            Font f = b.font;
            if (!admin()) { g.centeredText(f, "Only administrators read the history.", x + 160, y + 80, DIM); return; }
            List<CompoundTag> l = list("log").reversed();
            if (l.isEmpty()) { g.centeredText(f, "Nobody took or stored anything yet.", x + 160, y + 80, DIM); return; }
            for (CompoundTag t : page(g, l, 16, x, y, 176)) {
                boolean in = t.getBooleanOr("in", false);
                long ago = Math.max(0, v.getLongOr("now", 0) - t.getLongOr("t", 0)) / 20;
                small(g, f, ago < 60 ? ago + " s" : ago < 3600 ? ago / 60 + " min" : ago / 3600 + " h", x, y + 1, DIM, 0.75f);
                small(g, f, t.getStringOr("n", "?"), x + 36, y + 1, INK, 0.75f);
                small(g, f, (in ? "stored " : "took ") + String.format(Locale.ROOT, "%,d", t.getLongOr("q", 0)) + " x " + t.getStringOr("i", ""), x + 124, y + 1, in ? GOOD : 0xFFE08A40, 0.75f);
                y += 11;
            }
        }

        void tapes(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
            Font f = b.font;
            List<CompoundTag> l = list("tape");
            if (l.isEmpty()) { g.centeredText(f, v.getIntOr("tapes", 0) == 0 ? "No tape library on this network." : "The tapes are empty.", x + 160, y + 80, DIM); return; }
            for (CompoundTag t : page(g, l, 8, x, y, 176)) {
                ItemStack i = item(t);
                int h = t.getIntOr("h", 0);
                boolean go = t.getBooleanOr("go", false);
                g.fill(x, y, x + 312, y + 20, 0xFF20262D);
                g.item(i, x + 4, y + 2);
                small(g, f, i.getHoverName().getString(), x + 24, y + 3, INK, 0.8f);
                small(g, f, String.format(Locale.ROOT, "%,d on tape", t.getLongOr("q", 0)), x + 24, y + 12, DIM, 0.7f);
                b.button(g, mx, my, x + 246, y + 3, 62, 14, go ? "READING" : "RECALL", go, WARN, "Brings it back to the disks, 512 items per second.", go || v.getIntOr("me", 0) < WITHDRAW ? null : () -> send(FETCH, h, ""));
                y += 22;
            }
        }
    }
}
