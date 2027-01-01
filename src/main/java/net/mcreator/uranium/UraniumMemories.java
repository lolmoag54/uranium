package net.mcreator.uranium;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stat;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

import org.jspecify.annotations.Nullable;

/**
 * Les souvenirs (demande de dolbe, 2027-01-01) : le jeu garde en silence quelques images de ce que le joueur vit dans ce monde,
 * et le scanner de cerveau (UraniumCopilot.Seat) les fait defiler, melees a ses progres et a ses statistiques.
 * Tout reste sur ce PC : dossier uranium_memories du monde, ou du jeu pour un serveur.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
public final class UraniumMemories {
    private UraniumMemories() {}

    static final int KEEP = 40, W = 480, H = 270;
    private static final int PERIOD = 6000, GAP = 1200, FLASHES = 18, END = UraniumCopilot.TIME - 18;

    // ================================================================== retenir
    private static @Nullable String caption;
    private static int wait, calm = GAP, since, session;
    private static @Nullable String world, place;
    private static boolean hurt, dead;
    private static final Set<String> seen = new HashSet<>();

    /** Demande une image dans quelques ticks ; la premiere demande gagne. */
    static void remember(String what, int delay) { if (caption == null) { caption = what; wait = delay; } }

    private static String pretty(String path) {
        StringBuilder b = new StringBuilder();
        for (String w : path.substring(path.lastIndexOf('/') + 1).split("_")) if (!w.isEmpty()) b.append(b.isEmpty() ? "" : " ").append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        return b.toString();
    }

    static @Nullable Path folder() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) return mc.getSingleplayerServer().getWorldPath(LevelResource.ROOT).resolve("uranium_memories");
        return mc.getCurrentServer() == null ? null : mc.gameDirectory.toPath().resolve("uranium_memories").resolve(UUID.nameUUIDFromBytes(mc.getCurrentServer().ip.toLowerCase(Locale.ROOT).getBytes(java.nio.charset.StandardCharsets.UTF_8)).toString());
    }

    /** Un souvenir sur le disque : instant~legende~jour.png. */
    record Saved(Path file, long time, String title, String day) {
        static @Nullable Saved of(Path f) {
            String n = f.getFileName().toString();
            String[] p = n.endsWith(".png") ? n.substring(0, n.length() - 4).split("~") : new String[0];
            return p.length == 3 && p[0].matches("\\d{10,15}") ? new Saved(f, Long.parseLong(p[0]), p[1], p[2]) : null;
        }
    }

    static List<Saved> list(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) return new ArrayList<>();
        try (Stream<Path> s = Files.list(dir)) { return new ArrayList<>(s.map(Saved::of).filter(x -> x != null).sorted(Comparator.comparingLong(Saved::time)).toList()); }
    }

    /** Souvenir a oublier : celui dont les voisins sont les plus proches. Le premier et le dernier restent toujours. */
    static int weakest(List<Saved> l) {
        int best = 1;
        for (int i = 1; i < l.size() - 1; i++) if (l.get(i + 1).time - l.get(i - 1).time < l.get(best + 1).time - l.get(best - 1).time) best = i;
        return best;
    }

    private static void save(Path dir, String title, String day, NativeImage small) {
        try (small) {
            long sum = 0;
            for (int y = 0; y < H; y += 9) for (int x = 0; x < W; x += 9) { int c = small.getPixel(x, y); sum += (c >> 16 & 255) + (c >> 8 & 255) + (c & 255); }
            if (sum / (3L * (H / 9) * (W / 9 + 1)) < 12) return; // nuit noire ou grotte : rien a voir
            Files.createDirectories(dir);
            small.writeToFile(dir.resolve(System.currentTimeMillis() + "~" + title + "~" + day + ".png"));
            List<Saved> l = list(dir);
            while (l.size() > KEEP) Files.deleteIfExists(l.remove(weakest(l)).file);
        } catch (IOException x) {
            com.mojang.logging.LogUtils.getLogger().warn("Uranium: memory not saved", x);
        }
    }

    /** Image de la vue actuelle, sans interface, recadree en 16/9 puis reduite. */
    private static void shoot(java.util.function.Consumer<NativeImage> then) {
        var target = Minecraft.getInstance().getMainRenderTarget();
        int f = target.width % 4 == 0 && target.height % 4 == 0 && target.width >= 4 * W ? 4 : target.width % 2 == 0 && target.height % 2 == 0 && target.width >= 2 * W ? 2 : 1;
        Screenshot.takeScreenshot(target, f, full -> Util.ioPool().execute(() -> {
            try (full) {
                int w = Math.min(full.getWidth(), full.getHeight() * 16 / 9), h = Math.min(full.getHeight(), full.getWidth() * 9 / 16);
                NativeImage small = new NativeImage(W, H, false);
                full.resizeSubRectTo((full.getWidth() - w) / 2, (full.getHeight() - h) / 2, w, h, small);
                then.accept(small);
            }
        }));
    }

    @SubscribeEvent
    public static void onAfterLevel(RenderLevelStageEvent.AfterLevel e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (now) {
            now = false;
            int run = session;
            shoot(img -> mc.execute(() -> add(run, System.currentTimeMillis(), "This very moment", day(mc), img)));
        }
        if (caption == null || wait > 0) return;
        String title = caption.replaceAll("[^\\p{L}\\p{N} ',.()-]", "").strip(), day = day(mc);
        Path dir = folder();
        caption = null;
        since = 0;
        if (dir != null && !title.isEmpty()) shoot(img -> save(dir, title.length() > 48 ? title.substring(0, 48) : title, day, img));
    }

    private static String day(Minecraft mc) { return mc.level == null ? "" : "Day " + (mc.level.getGameTime() / 24000 + 1); }

    @SubscribeEvent
    public static void boss(CustomizeGuiOverlayEvent.BossEventProgress e) { if (seen.add("boss " + e.getBossEvent().getId())) remember("Facing " + e.getBossEvent().getName().getString(), 30); }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            if (seat != null) leave();
            white = 0;
            caption = null;
            world = place = null;
            seen.clear();
            return;
        }
        if (mc.isPaused()) return;
        play(mc, p);
        if (wait > 0) wait--;
        if (seat != null) return;
        String dim = pretty(mc.level.dimension().identifier().getPath()), biome = mc.level.getBiome(p.blockPosition()).unwrapKey().map(k -> pretty(k.identifier().getPath())).orElse("Unknown land");
        calm++;
        since++;
        if (!dim.equals(world)) {
            if (world != null) remember("Entering " + dim, 60);
            world = dim;
        }
        if (!biome.equals(place) && calm >= GAP) {
            place = biome;
            if (seen.add("biome " + biome)) { calm = 0; remember(biome, 40); }
        }
        boolean d = p.isDeadOrDying(), low = p.getHealth() <= 4 && !d;
        if (d && !dead) { caption = null; remember("The day you died", 0); }
        dead = d;
        if (low && !hurt) remember("Almost dead", 0);
        hurt = low || hurt && p.getHealth() < p.getMaxHealth() * 0.6f;
        Entity v = p.getRootVehicle();
        if (v != p && seen.add("ride " + v.getType())) remember("Riding " + v.getType().getDescription().getString(), 40);
        if (since >= PERIOD && !d) remember(biome, 0);
    }

    // ================================================================== revoir
    /** Une image (w = 1) ou un progres (icone). */
    private record Flash(long time, String title, String sub, @Nullable Identifier image, ItemStack icon) {}

    private static UraniumCopilot.@Nullable Seat seat;
    private static final List<Flash> flashes = new ArrayList<>();
    private static @Nullable List<Flash> plan;
    private static boolean now, loaded;
    private static int step = -1, serial, white;

    private static void play(Minecraft mc, LocalPlayer p) {
        UraniumCopilot.Seat s = p.getVehicle() instanceof UraniumCopilot.Seat x ? x : null;
        if (white > 0) white--;
        if (s != seat) {
            if (seat != null) leave();
            if (s != null) enter(mc, p, s);
        }
        if (seat == null) return;
        float a = seat.tickCount;
        if (a < UraniumCopilot.FALL) { if (seat.tickCount % 20 == 5) beat(mc, 0.8f); return; }
        if (plan == null && (loaded || a > 80)) plan = plan(flashes);
        if (plan == null || plan.isEmpty()) return;
        int i = at(plan.size(), a);
        if (i != step) { step = i; beat(mc, 0.9f + 0.6f * i / plan.size()); }
    }

    private static void beat(Minecraft mc, float pitch) { mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WARDEN_HEARTBEAT, pitch, 1)); }

    private static void enter(Minecraft mc, LocalPlayer p, UraniumCopilot.Seat s) {
        seat = s;
        now = true;
        int run = ++session;
        p.connection.send(new ServerboundClientCommandPacket(ServerboundClientCommandPacket.Action.REQUEST_STATS));
        feats(p);
        Path dir = folder();
        Util.ioPool().execute(() -> {
            try {
                List<Saved> l = dir == null ? List.of() : list(dir);
                for (Saved x : spread(l, FLASHES - 7)) {
                    try (InputStream in = Files.newInputStream(x.file)) {
                        NativeImage img = NativeImage.read(in);
                        mc.execute(() -> add(run, x.time, x.title, x.day, img));
                    } catch (IOException bad) { // une image abimee ne doit pas priver des autres
                        com.mojang.logging.LogUtils.getLogger().warn("Uranium: unreadable memory {}", x.file, bad);
                    }
                }
            } catch (IOException bad) {
                com.mojang.logging.LogUtils.getLogger().warn("Uranium: memories not read", bad);
            }
            mc.execute(() -> { if (run == session) loaded = true; });
        });
    }

    private static void add(int run, long time, String title, String day, NativeImage img) {
        if (run != session || seat == null || plan != null) { img.close(); return; }
        Identifier id = UraniumColossus.id("memory/" + serial++);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, img));
        flashes.add(new Flash(time, title, day, id, ItemStack.EMPTY));
    }

    private static void leave() {
        if (seat != null && seat.tickCount >= END) white = 16;
        for (Flash f : flashes) if (f.image != null) Minecraft.getInstance().getTextureManager().release(f.image);
        flashes.clear();
        plan = null;
        seat = null;
        now = loaded = false;
        step = -1;
        session++;
    }

    /** Les progres reussis, avec leur vraie date. */
    private static void feats(LocalPlayer p) {
        List<Flash> out = new ArrayList<>();
        ClientAdvancements a = p.connection.getAdvancements();
        a.setListener(new ClientAdvancements.Listener() {
            @Override public void onUpdateAdvancementProgress(AdvancementNode n, AdvancementProgress g) {
                var d = n.advancement().display().orElse(null);
                if (d == null || !g.isDone() || g.getFirstProgressDate() == null) return;
                out.add(new Flash(g.getFirstProgressDate().toEpochMilli(), d.getTitle().getString(), d.getDescription().getString(), null, d.getIcon().create()));
            }
            @Override public void onSelectedTabChanged(@Nullable AdvancementHolder h) {}
            @Override public void onAddAdvancementRoot(AdvancementNode n) {}
            @Override public void onRemoveAdvancementRoot(AdvancementNode n) {}
            @Override public void onAddAdvancementTask(AdvancementNode n) {}
            @Override public void onRemoveAdvancementTask(AdvancementNode n) {}
            @Override public void onAdvancementsCleared() {}
        });
        a.setListener(null);
        out.sort(Comparator.comparingLong(Flash::time));
        flashes.addAll(spread(out, 6));
    }

    /** Au plus n elements, repartis du premier au dernier. */
    static <T> List<T> spread(List<T> l, int n) {
        if (l.size() <= n) return l;
        List<T> r = new ArrayList<>();
        for (int i = 0; i < n; i++) r.add(l.get(Math.round(i * (l.size() - 1f) / (n - 1))));
        return r;
    }

    /** Ordre du temps ; une vie encore courte repasse en boucle pour remplir le scan. */
    private static List<Flash> plan(List<Flash> all) {
        List<Flash> l = new ArrayList<>(all);
        l.sort(Comparator.comparingLong(Flash::time));
        int n = l.size();
        while (n > 1 && l.size() < 8) l.add(l.get(l.size() - n));
        return l;
    }

    /** Debut du flash i sur n : ils durent deux fois moins longtemps a la fin qu'au debut (jamais moins de 8 ticks pour 18). */
    static float start(int i, int n) { float u = (float) i / n; return UraniumCopilot.FALL + (END - UraniumCopilot.FALL) * (4 * u - u * u) / 3; }
    static int at(int n, float a) { int i = 0; while (i < n - 1 && a >= start(i + 1, n)) i++; return i; }

    // ================================================================== a l'ecran
    @SubscribeEvent
    public static void onLayers(RegisterGuiLayersEvent e) { e.registerAboveAll(UraniumColossus.id("memories"), UraniumMemories::draw); }

    private static int fade(float alpha, int rgb) { return Mth.clamp((int) (alpha * 255), 0, 255) << 24 | rgb; }

    private static void words(GuiGraphicsExtractor g, String s, float x, float y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.centeredText(Minecraft.getInstance().font, s, 0, 0, color);
        g.pose().popMatrix();
    }

    private static void picture(GuiGraphicsExtractor g, Identifier id, float x, float y, float scale, int color) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(scale, scale);
        g.blit(RenderPipelines.GUI_TEXTURED, id, -W / 2, -H / 2, 0, 0, W, H, W, H, W, H, color);
        g.pose().popMatrix();
    }

    private static void draw(GuiGraphicsExtractor g, DeltaTracker d) {
        Minecraft mc = Minecraft.getInstance();
        float part = d.getGameTimeDeltaPartialTick(false);
        int w = g.guiWidth(), h = g.guiHeight();
        boolean soft = mc.options.hideLightningFlash().get(); // joueur sensible aux flashs : du noir a la place du blanc
        int flash = soft ? 0x05070C : 0xEAF4FF;
        if (seat == null) {
            if (white > 0) g.fill(0, 0, w, h, fade((white - part) / 16f, flash));
            return;
        }
        float a = seat.tickCount + part;
        if (a < UraniumCopilot.FALL) { // le casque descend : le noir vient du haut et du bas
            float k = Mth.clamp((a - 12) / (UraniumCopilot.FALL - 12), 0, 1);
            k = k * k * (3 - 2 * k);
            int edge = Math.round(h * 0.5f * k);
            g.fill(0, 0, w, edge, 0xFF05070C);
            g.fill(0, h - edge, w, h, 0xFF05070C);
            g.fillGradient(0, edge, w, Math.min(h, edge + h / 4), fade(k, 0x05070C), 0x0005070C);
            g.fillGradient(0, Math.max(0, h - edge - h / 4), w, h - edge, 0x0005070C, fade(k, 0x05070C));
            return;
        }
        g.fill(0, 0, w, h, 0xFF05070C);
        float done = Mth.clamp((a - UraniumCopilot.FALL) / (UraniumCopilot.TIME - UraniumCopilot.FALL), 0, 1);
        if (plan != null && !plan.isEmpty()) {
            int n = plan.size(), i = at(n, a);
            float from = start(i, n), t = (a - from) / (start(i + 1, n) - from);
            Flash f = plan.get(i);
            if (f.image != null) {
                float s = Math.max((float) w / W, (float) h / H) * (1.04f + 0.1f * t), ghost = 2 + 5 * Math.max(0, 1 - t * 4);
                picture(g, f.image, w / 2f, h / 2f, s, 0xFFFFF0D8);
                picture(g, f.image, w / 2f - ghost, h / 2f, s, 0x30FF8070);
                picture(g, f.image, w / 2f + ghost, h / 2f, s, 0x3070D8FF);
            } else {
                float s = 4 + t;
                g.fillGradient(0, 0, w, h, 0xFF0B1B2A, 0xFF05070C);
                g.pose().pushMatrix();
                g.pose().translate(w / 2f, h * 0.4f);
                g.pose().scale(s, s);
                g.item(f.icon, -8, -8);
                g.pose().popMatrix();
            }
            for (int y = 0; y < h; y += 3) g.fill(0, y, w, y + 1, 0x22000000);
            g.fillGradient(0, 0, w, h / 4, 0x8005070C, 0x0005070C);
            g.fillGradient(0, h * 3 / 5, w, h, 0x0005070C, 0xE005070C);
            // ponctuation entre deux souvenirs : au plus 2,5 par seconde
            g.fill(0, 0, w, h, fade((soft ? 0.5f : 0.6f) * Math.max(0, 1 - (a - from) / 4), flash));
            float fit = Math.min(1.6f, (w - 20f) / Math.max(1, mc.font.width(f.title)));
            words(g, f.title, w / 2f, h * 0.68f, fit, 0xFFF4F8FF);
            words(g, f.sub, w / 2f, h * 0.68f + 18, Math.min(1, (w - 20f) / Math.max(1, mc.font.width(f.sub))), 0xFF9FC4D8);
        }
        int bar = Math.min(220, w - 40), x = (w - bar) / 2, y = h - 34;
        words(g, "NEURAL COPY " + (int) (done * 100) + "%", w / 2f, y - 12, 1, 0xFF7FE0FF);
        g.fill(x - 1, y - 1, x + bar + 1, y + 5, 0xFF1B3444);
        g.fill(x, y, x + Math.round(bar * done), y + 4, 0xFF58D0FF);
        String life = life(mc.player);
        words(g, life, w / 2f, y + 12, Math.min(1, (w - 20f) / Math.max(1, mc.font.width(life))), 0xFF8AA0AC);
        if (a > END) g.fill(0, 0, w, h, fade((a - END) / (UraniumCopilot.TIME - END), flash));
    }

    private static int stat(LocalPlayer p, Identifier id) { return p.getStats().getValue(Stats.CUSTOM.get(id)); }

    private static String life(LocalPlayer p) {
        Stat<Identifier> time = Stats.CUSTOM.get(Stats.PLAY_TIME);
        return "Lived " + time.format(p.getStats().getValue(time)) + "  |  Travelled " + (stat(p, Stats.WALK_ONE_CM) + stat(p, Stats.SPRINT_ONE_CM)) / 100 + " m  |  Killed " + stat(p, Stats.MOB_KILLS) + "  |  Died " + stat(p, Stats.DEATHS);
    }
}
