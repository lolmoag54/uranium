package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.mcreator.uranium.UraniumMultiblocks.Kind;
import net.mcreator.uranium.init.UraniumModScreens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import static net.mcreator.uranium.UraniumReactorClient.*;

/**
 * Ecrans des machines (2026-12-29, demande de Paul). Code personnalise verrouille, client seulement.
 *
 * Remplace a l'ouverture les ecrans MCreator des 28 machines, sans toucher a leurs menus ni a la place de leurs cases. Tout est dessine par le code :
 * jauges exactes, machine animee entre les cases d'entree et de sortie, progression et temps restant, etat en clair, bonus de la coque et de la clim, recettes a droite.
 * Panel est la base commune ; UraniumMultiblocks.Client.Screen s'en sert aussi.
 */
@EventBusSubscriber(modid = UraniumMultiblocks.MODID, value = Dist.CLIENT)
public final class UraniumMachineScreens {
    private UraniumMachineScreens() {}

    enum Art { CRUSH, SPIN, SPLIT, CHEM, GROW, SEAL, SCAN, ELECTRO, POOL, PUREX, KILN, MELT, FORGE, BAND, MILL, STIR, ROLL, VAPOR, WASH, TOWER, COIL, BEAM, DRY, PRINT, VAULT, BURN, ENGINE, CELL }

    /** Une recette « entree+entree>sortie*2+sortie%20 » (% : chance). */
    record Rec(List<ItemStack> in, List<ItemStack> out, List<Integer> chance, List<Component> tip) {
        static Rec of(String s) {
            String[] h = s.split(">");
            List<Integer> c = new ArrayList<>();
            for (String o : h[1].split("\\+")) c.add(o.contains("%") ? Integer.parseInt(o.substring(o.indexOf('%') + 1)) : 100);
            return new Rec(stacks(h[0]), stacks(h[1]), c, null);
        }
        private static List<ItemStack> stacks(String s) {
            List<ItemStack> l = new ArrayList<>();
            for (String q : s.split("\\+")) {
                String[] n = q.replaceAll("%.*", "").split("\\*");
                l.add(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(n[0].contains(":") ? n[0] : UraniumMultiblocks.MODID + ":" + n[0])), n.length > 1 ? Integer.parseInt(n[1]) : 1));
            }
            return l;
        }
        boolean fits(List<Slot> slots) {
            if (tip == null) { for (int i = 0; i < in.size(); i++) if (i >= slots.size() || !slots.get(i).getItem().is(in.get(i).getItem())) return false; return true; }
            for (ItemStack s : in) if (slots.stream().filter(q -> q.getItem().is(s.getItem())).mapToInt(q -> q.getItem().getCount()).sum() < s.getCount()) return false; // grandes machines : l'ordre des cases ne compte pas
            return true;
        }
    }

    /** Ce que l'ecran sait d'une machine : bloc, titre, couleur, propriete d'avancement, ticks et FE par pas, dessin, verbe, conseil, recettes. */
    record Spec(String block, String title, int color, String prop, int period, int fe, Art art, String verb, String hint, String... recipes) {
        /** Points d'avancement par pas : 1, sauf deux anciennes machines. */
        int gain() { return block.equals("crusher") ? 5 : block.equals("centrifuge") ? 10 : 1; }
        Kind kind() { Kind k = Kind.of(block); return k != null && k.work() ? k : null; }
        List<Rec> list() { return RECS.computeIfAbsent(block, b -> { List<Rec> l = new ArrayList<>(); for (String r : recipes) l.add(Rec.of(r)); return l; }); }
    }
    /** Ce que fait une machine, ou ce qui l'arrete. Sert a son ecran et au panneau de ce qu'on regarde (UraniumComfort). */
    record Status(String text, int lamp) {}
    static Status why(Spec p, List<ItemStack> in, List<ItemStack> out, boolean run, boolean bare, long fe, int water, int heat) {
        if (bare) return new Status("Shell not complete", BAD);
        if (run) return new Status(p.verb, GOOD);
        if (in.stream().allMatch(ItemStack::isEmpty)) return new Status("Empty", DIM);
        Rec r = null;
        for (Rec q : p.list()) { boolean fit = q.in.size() <= in.size(); for (int i = 0; fit && i < q.in.size(); i++) fit = in.get(i).is(q.in.get(i).getItem()); if (fit) { r = q; break; } }
        if (r == null) return new Status(p.list().stream().anyMatch(q -> q.in.size() > 1) ? "Something is missing" : "Wrong item", WARN);
        if (p.fe > 0 && fe < p.fe) return new Status("No power", BAD);
        if (water == 0) return new Status("No water", BAD);
        if (heat >= 0 && heat < 10) return new Status("Too cold", WARN);
        if (p.art == Art.BEAM) return new Status("No running reactor", WARN);
        for (int i = 0; i < r.out.size() && i < out.size(); i++) { ItemStack o = out.get(i); if (!o.isEmpty() && (!o.is(r.out.get(i).getItem()) || o.getCount() + r.out.get(i).getCount() > o.getMaxStackSize())) return new Status("Output full", WARN); }
        return new Status("Starting", WARN);
    }
    /** La machine que ce bloc est, ou null. */
    static Spec spec(String block) { for (Spec s : SPECS.values()) if (s.block.equals(block)) return s; return null; }

    private static final Map<String, List<Rec>> RECS = new HashMap<>();
    private static final Map<String, Spec> SPECS = new HashMap<>();
    private static void add(String screen, Spec s) { SPECS.put(screen + "guiscreen", s); }
    private static void shop(String screen, String block, int fe, Art art, String verb, String hint, String... recipes) {
        Kind k = Kind.of(block);
        if (k != null) add(screen, new Spec(block, k.title, 0xFF000000 | k.color, k.prop, k.period, fe, art, verb, hint, recipes));
    }
    static {
        shop("crusher", "crusher", 20, Art.CRUSH, "Crushing", "Two toothed rollers turn ore into dust.", "rawuranium>cruched_rawuranium*2", "rawuranium_deepslate>cruched_rawuranium*2", "penchblende>powderedfertilizedsoil");
        shop("centrifuge", "centrifuge", 2000, Art.SPIN, "Spinning", "One cycle in five gives enriched uranium.", "uraniumhexafluoride>depleteduranium+enricheduranium%20");
        shop("splitter", "splitter", 80, Art.SPLIT, "Separating", "Needs heat and water. Its shell heats it.", "powderedfertilizedsoil>pitchblendeconcentrate+rochesteril");
        shop("cipu", "closedindustrialprocessingunit", 100, Art.CHEM, "Processing", "Sealed line: nothing leaks out.", "pitchblendeconcentrate>radiferousconcentrate", "minecraft:sand>silicon", "radiferouscapsuleanalysed>rawradiumore");
        shop("crystallizer", "crystallizer", 100, Art.GROW, "Growing", "Crystals grow slowly on the base.", "crystaliserbase+liquified_radiferouscencentrate>radiferouscrystal");
        shop("encapsulatingunit", "encapsulatingunit", 120, Art.SEAL, "Sealing", "Presses the crystal into its capsule.", "emptycapsule+radiferouscrystal>rdiderouscapsule");
        shop("xrfanalyser", "xr_fanalyser", 120, Art.SCAN, "Scanning", "X-rays tell the good capsules from the bad.", "rdiderouscapsule>radiferouscapsuleanalysed%60+invalidradiferouscapsule%40");
        shop("radiumelectrolyzer", "radiumelectrolyzer", 240, Art.ELECTRO, "Electrolysis", "Current pulls radium out of the ore.", "rawradiumore>radiumingot");
        shop("coolingpool", "coolingpool", 160, Art.POOL, "Cooling", "Needs water. The blue glow fades as the rod cools.", "spentfuelrod>cooledspentfuelrod");
        shop("reprocessingplant", "reprocessingplant", 800, Art.PUREX, "Extracting", "Acid, then solvent: plutonium leaves the rod.", "cooledspentfuelrod+nitricacid+tbpsolvent>plutoniumnitrate+depleteduranium*2+fissionwaste");
        shop("calcinationfurnace", "calcinationfurnace", 800, Art.KILN, "Calcining", "A turning drum over the fire.", "purifiedplutonium+oxalicacid>plutoniumdioxide");
        shop("vitrifier", "vitrifier", 480, Art.MELT, "Melting", "Locks fission waste in glass.", "fissionwaste+minecraft:glass>vitrified_waste");
        shop("plutoniumpurifier", "plutoniumpurifier", 640, Art.BAND, "Purifying", "Resin beds keep what is not plutonium.", "plutoniumnitrate>purifiedplutonium+fissionwaste");
        shop("moxfabricator", "moxfabricator", 1440, Art.MILL, "Blending", "Ball mill, then pellet press.", "plutoniumdioxide+uraniumdioxide>moxpellet*2");
        shop("plutoniumfoundry", "plutoniumfoundry", 1920, Art.FORGE, "Forging", "Three arcs over one crucible.", "plutoniumcomponent+minecraft:blaze_powder>plutoniumingot");
        shop("poloniumdissolver", "poloniumdissolver", 400, Art.STIR, "Dissolving", "Hot acid and a stirrer.", "irradiatedtarget+nitricacid>poloniumnitrate");
        shop("depositioncell", "depositioncell", 480, Art.ROLL, "Plating", "Polonium settles on the copper by itself.", "poloniumnitrate+minecraft:copper_ingot>poloniumplatedcopper");
        shop("sublimationfurnace", "sublimationfurnace", 640, Art.VAPOR, "Subliming", "Under vacuum, polonium flies to the cold finger.", "poloniumplatedcopper>poloniumingot+minecraft:copper_ingot");
        shop("hotwaterextractor", "hotwaterextractor", 80, Art.WASH, "Washing", "Hot water lifts bitumen off the sand.", "oilsand>bitumen+minecraft:sand");
        shop("distillationcolumn", "distillationcolumn", 180, Art.TOWER, "Distilling", "Light at the top, heavy at the bottom.", "bitumen>naphtha+heavyresidue");
        shop("steamcracker", "steamcracker", 160, Art.COIL, "Cracking", "Steam breaks long molecules in red-hot coils.", "naphtha+watervial>ethylene");
        shop("polymerizationreactor", "polymerizationreactor", 180, Art.STIR, "Polymerizing", "Ethylene links up around the catalyst.", "ethylene+polymerizationcatalyst>pepellets*4");
        int th = 0xFF4DA3FF;
        add("irradiationchannel", new Spec("irradiationchannel", "Irradiation Channel", 0xFF57E0C0, "irradiating", 12, 0, Art.BEAM, "Irradiating", "Works only against a running reactor.", "bismuthtarget>irradiatedtarget"));
        add("thoriumgrinder", new Spec("thoriumgrinder", "Thorium Grinder", th, "grinding", 1, 0, Art.CRUSH, "Grinding", "No energy needed.", "rawthorium>thoriumconcentrate", "monazitesand>thoriumconcentrate"));
        add("leachingvat", new Spec("leachingvat", "Leaching Vat", 0xFFA8D83A, "leaching", 1, 0, Art.STIR, "Leaching", "No energy needed.", "thoriumconcentrate+leachingreagent>thoriumsolution"));
        add("precipitationdryer", new Spec("precipitationdryer", "Precipitation Dryer", 0xFFE8C27A, "drying", 1, 0, Art.DRY, "Drying", "No energy needed.", "thoriumsolution>thoriumoxide"));
        add("metallurgicalfurnace", new Spec("metallurgicalfurnace", "Metallurgical Furnace", 0xFFFF8A2A, "smelting", 1, 0, Art.MELT, "Smelting", "Burns coal or charcoal. No energy needed.", "thoriumoxide+minecraft:coal>thoriumingot"));
    }

    @SubscribeEvent
    public static void swap(ScreenEvent.Opening e) {
        if (!(e.getNewScreen() instanceof AbstractContainerScreen<?> s) || s instanceof Panel) return;
        String n = s.getClass().getSimpleName().toLowerCase(Locale.ROOT);
        BlockPos at = SPECS.containsKey(n) || n.equals("shaperguiscreen") ? UraniumWorkshops.at(s.getMenu()) : null;
        if (at == null) return;
        Inventory inv = Minecraft.getInstance().player.getInventory();
        e.setNewScreen(SPECS.containsKey(n) ? new Machine(s.getMenu(), inv, s.getTitle(), SPECS.get(n), at) : new ShaperguiScreen(s.getMenu(), inv, s.getTitle(), at));
    }

    /** Infobulles en plaque d'acier : objets du mod partout, tout le reste dans nos seuls ecrans. Dessins : tools/atelier/infobulles.js. */
    @SubscribeEvent
    public static void tooltip(RenderTooltipEvent.Texture e) {
        if (e.getTexture() != null) return;
        var s = Minecraft.getInstance().screen;
        if (s != null && s.getClass().getName().startsWith("net.mcreator.uranium.") || !e.getItemStack().isEmpty() && BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()).getNamespace().equals(UraniumMultiblocks.MODID))
            e.setTexture(UraniumReactor.id(e.getComponents().size() > 1 ? "steel" : "steel_line"));
    }

    private static List<Component> text(String s) { List<Component> l = new ArrayList<>(); for (String q : s.split("\n")) l.add(Component.literal(q)); return l; }

    // ================================================================== le crayon : quart de pixel, centre sur la machine
    static final int STEEL = 0xFF6C7683, SHADE = 0xFF39424D, SHINE = 0xFFAAB6C2, FIRE = 0xFFFF8A2A, EMBER = 0xFFFFD27A;
    static final class Pen {
        final GuiGraphicsExtractor g;
        Pen(GuiGraphicsExtractor g, double cx, double cy) { this.g = g; g.pose().pushMatrix(); g.pose().translate((float) cx, (float) cy); g.pose().scale(0.25f, 0.25f); }
        void close() { g.pose().popMatrix(); }
        void box(double x, double y, double w, double h, int c) { int x0 = (int) Math.round(x * 4), y0 = (int) Math.round(y * 4); g.fill(x0, y0, Math.max(x0 + 1, (int) Math.round((x + w) * 4)), Math.max(y0 + 1, (int) Math.round((y + h) * 4)), c); }
        /** Plaque metallique : fond, reflet en haut, ombre en bas. */
        void metal(double x, double y, double w, double h, int c) { box(x, y, w, h, c); box(x, y, w, 0.75, mix(c, 0xFFFFFFFF, 0.35)); box(x, y + h - 0.75, w, 0.75, mix(c, 0xFF000000, 0.45)); box(x, y, 0.75, h, mix(c, 0xFFFFFFFF, 0.18)); }
        void disc(double x, double y, double r, int c) { for (double d = -r; d < r; d += 0.75) { double h = Math.sqrt(Math.max(0, r * r - d * d)); box(x - h, y + d, 2 * h, 0.75, c); } }
        void ring(double x, double y, double r, double w, int c) { int n = (int) Math.max(12, r * 5); for (int i = 0; i < n; i++) { double a = Math.PI * 2 * i / n; line(x + Math.cos(a) * r, y + Math.sin(a) * r, x + Math.cos(a + 0.28) * r, y + Math.sin(a + 0.28) * r, w, c); } }
        void line(double x0, double y0, double x1, double y1, double w, int c) {
            g.pose().pushMatrix();
            g.pose().translate((float) x0 * 4, (float) y0 * 4);
            g.pose().rotate((float) Math.atan2(y1 - y0, x1 - x0));
            int h = Math.max(1, (int) Math.round(w * 2));
            g.fill(0, -h, (int) Math.round(Math.hypot(x1 - x0, y1 - y0) * 4), h, c);
            g.pose().popMatrix();
        }
        void glow(double x, double y, double r, int c, double a) { for (int i = 4; i > 0; i--) disc(x, y, r * i / 4, alpha(c, a / 4)); }
        void item(ItemStack s, double x, double y, double size) { item(s, x, y, size, 0); }
        void item(ItemStack s, double x, double y, double size, double turn) {
            if (s.isEmpty() || size < 0.5) return;
            g.pose().pushMatrix();
            g.pose().translate((float) x * 4, (float) y * 4);
            g.pose().rotate((float) turn);
            g.pose().scale((float) size * 4, (float) size * 4);
            g.item(s, -8, -8);
            g.pose().popMatrix();
        }
        void flames(double x, double y, double w, double h, double t) { for (double q = 0; q < w; q += 1.5) { double k = 0.45 + 0.55 * Math.abs(Math.sin(t * 7 + q * 1.9) * Math.cos(t * 4.3 + q * 0.7)); box(x + q, y - h * k, 1.5, h * k, FIRE); box(x + q, y - h * k * 0.55, 1.5, h * k * 0.55, EMBER); } }
        /** Cuve de verre : niveau, vague, bulles. */
        void tank(double x, double y, double w, double h, double level, int c, double t, boolean run) {
            box(x - 1, y - 1, w + 2, h + 2, STEEL); box(x, y, w, h, 0xFF0C1116);
            double top = y + h * (1 - level);
            for (double q = 0; q < w; q += 1) { double d = run ? Math.sin(t * 4 + q * 0.7) * 0.6 : 0; box(x + q, top + d, 1, y + h - top - d, c); box(x + q, top + d, 1, 0.75, mix(c, 0xFFFFFFFF, 0.55)); }
            if (run) for (int i = 0; i < 6; i++) { double f = (t * 0.45 + i * 0.173) % 1; box(x + 1.5 + (i * 7.3 + Math.sin(t * 3 + i) * 0.8) % Math.max(1, w - 3), y + h - 1 - f * (h * level - 2), 1, 1, mix(c, 0xFFFFFFFF, 0.65)); }
            box(x + 1, y + 1, 1, h - 2, 0x40FFFFFF);
        }
    }

    // ================================================================== le cadre commun
    record Gauge(String name, double k, int color, String tip) {}
    /** Etat lu a chaque image. foot : ligne du bas ; seconds : temps restant, 0 si inconnu. */
    record State(String title, int color, double k, boolean run, String status, int lamp, List<Gauge> gauges, String foot, double seconds, String speed) {}

    abstract static class Panel<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> implements UraniumModScreens.ScreenAccessor {
        static boolean book = true;
        final Board b = new Board();
        final List<Slot> ins = new ArrayList<>(), outs = new ArrayList<>();
        final int bagTop;
        double k, spin, power;
        double[] levels = new double[0];
        State s;

        Panel(M m, Inventory inv, Component title, int w, int h) {
            super(m, inv, title, w, h);
            int top = h;
            for (Slot q : m.slots) if (q.container instanceof Inventory) top = Math.min(top, q.y); else (q.x < outFrom() ? ins : outs).add(q);
            bagTop = top;
        }
        abstract State read();
        abstract Art art();
        abstract List<Rec> recipes();
        int outFrom() { return 110; }
        String help() { return ""; }
        void extra(GuiGraphicsExtractor g, int mx, int my) {}
        @Override public void updateMenuState(int type, String name, Object state) {}
        @Override protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {}
        /** Le cadre deborde de l'ancien format : un clic dessus ne doit pas lacher l'objet tenu. */
        @Override protected boolean hasClickedOutside(double mx, double my, int left, int top) { return mx < left - 8 || my < top - 20 || mx >= left + imageWidth + 8 + (showBook() ? 84 : 0) || my >= top + imageHeight + 16; }
        boolean showBook() { return book && !recipes().isEmpty() && leftPos + imageWidth + 90 <= width; }
        @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) { return b.click(e) || super.mouseClicked(e, twice); }

        ItemStack input() { for (Slot q : ins) if (q.hasItem()) return q.getItem(); return ItemStack.EMPTY; }
        Rec current() { for (Rec r : recipes()) if (r.fits(ins)) return r; return null; }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partial) {
            super.extractBackground(g, mx, my, partial);
            b.frameTime();
            State old = s;
            s = read();
            if (old == null || s.k < k - 0.02) k = s.k; else k = b.ease(k, s.k, 8);
            power = b.ease(power, s.run ? 1 : 0, 3);
            spin += b.dt * power;
            int n = s.gauges.size(), x = leftPos, y = topPos, c = s.color;
            if (levels.length != n) { levels = new double[n]; for (int i = 0; i < n; i++) levels[i] = s.gauges.get(i).k; }

            // cadre, bandeau, voyant
            int L = x - 8, T = y - 20, W = imageWidth + 16, H = imageHeight + 36;
            g.fill(L - 1, T - 1, L + W + 1, T + H + 1, 0xFF000000);
            g.fill(L, T, L + W, T + H, 0xFF3B434D);
            g.fill(L, T, L + W, T + 1, 0xFF7A8591); g.fill(L, T, L + 1, T + H, 0xFF606B77);
            g.fill(L + 2, T + 2, L + W - 2, T + H - 2, 0xFF1B2026);
            g.fill(L + 2, T + 2, L + W - 2, T + 17, 0xFF11151A);
            g.fillGradient(L + 2, T + 17, L + W - 2, T + 19, c, mix(c, 0xFF11151A, 0.75));
            int right = L + W - 6;
            if (!recipes().isEmpty()) { b.button(g, mx, my, right - 11, T + 4, 11, 11, "?", book, c, "Show or hide the recipes" + (help().isEmpty() ? "" : "\n" + help()), () -> book = !book); right -= 15; }
            boolean blink = s.lamp != BAD || (int) (b.time * 2.5) % 2 == 0;
            g.fill(right - 7, T + 6, right, T + 13, 0xFF000000); g.fill(right - 6, T + 7, right - 1, T + 12, blink ? s.lamp : mix(s.lamp, DEEP, 0.7));
            right -= 11;
            float sc = Math.min(1, (right - L - 15) / (float) Math.max(1, font.width(s.title) + font.width(s.status)));
            small(g, font, s.title, L + 7, T + 6 + (1 - sc) * 4, INK, sc);
            small(g, font, s.status, right - font.width(s.status) * sc, T + 6 + (1 - sc) * 4, s.lamp, sc);

            // jauges
            int gh = bagTop - 26;
            for (int i = 0; i < n; i++) {
                Gauge q = s.gauges.get(i);
                levels[i] = b.ease(levels[i], q.k, 6);
                int gx = x - 3 + i * 11, gy = y + 4, fill = (int) Math.round((gh - 2) * Math.min(1, Math.max(0, levels[i])));
                frame(g, gx, gy, 10, gh, 0xFF0B0E12);
                g.fillGradient(gx + 1, gy + gh - 1 - fill, gx + 9, gy + gh - 1, mix(q.color, 0xFFFFFFFF, 0.25), mix(q.color, 0xFF000000, 0.35));
                for (int j = 1; j < 8; j++) g.fill(gx + 1, gy + gh * j / 8, gx + (j == 4 ? 6 : 4), gy + gh * j / 8 + 1, 0x60000000);
                g.fill(gx + 2, gy + 1, gx + 3, gy + gh - 1, 0x30FFFFFF);
                small(g, font, q.name, gx + 5 - font.width(q.name) * 0.3f, gy + gh + 3, DIM, 0.6f);
                b.zones.add(new Zone(gx, gy, 10, gh, null, q.tip));
            }

            // la machine en marche, derriere les cases
            int sx = x - 1 + n * 11, sy = y + 4, sw = x + imageWidth + 3 - sx, sh = gh;
            frame(g, sx, sy, sw, sh, 0xFF0D1116);
            g.enableScissor(sx + 1, sy + 1, sx + sw - 1, sy + sh - 1);
            g.fillGradient(sx + 1, sy + 1, sx + sw - 1, sy + sh - 1, mix(0xFF10151B, c, 0.05), mix(0xFF141A21, c, 0.16));
            for (int q = sx + 9; q < sx + sw; q += 10) g.fill(q, sy, q + 1, sy + sh, 0x0CFFFFFF);
            for (int q = sy + 9; q < sy + sh; q += 10) g.fill(sx, q, sx + sw, q + 1, 0x0CFFFFFF);
            int a = sx, z = sx + sw;
            for (Slot q : ins) a = Math.max(a, x + q.x + 17);
            for (Slot q : outs) z = Math.min(z, x + q.x - 1);
            scene(g, (a + z) / 2.0, sy + sh / 2.0, a, z);
            g.disableScissor();

            // avancement
            int by = y + bagTop - 13, bw = (int) Math.round((sw - 2) * Math.min(1, k));
            by = sy + sh + 1;
            g.fill(sx, by, sx + sw, by + 3, 0xFF05070A);
            g.fillGradient(sx + 1, by, sx + 1 + bw, by + 3, mix(c, 0xFFFFFFFF, 0.4), c);
            if (s.run && bw > 6) { int h = (int) (b.time * 60 % (bw + 20)); g.fill(sx + 1 + Math.max(0, Math.min(bw, h - 10)), by, sx + 1 + Math.min(bw, h), by + 3, 0x70FFFFFF); }
            int tx = sx + 1;
            for (Slot q : ins) if (q.y + 18 > gh + 6) tx = Math.max(tx, x + q.x + 21);
            if (s.k > 0) small(g, font, Math.round(s.k * 100) + "%" + (s.seconds > 0 ? "   " + (s.seconds >= 60 ? (int) s.seconds / 60 + " min " + (int) s.seconds % 60 + " s" : (int) Math.ceil(s.seconds) + " s left") : ""), tx, by + 5, INK, 0.7f);
            if (!s.speed.isEmpty()) small(g, font, s.speed, sx + sw - 1 - font.width(s.speed) * 0.7f, by + 5, GOOD, 0.7f);

            // cases
            for (Slot q : ins) slot(g, q, mix(LINE, COLD, 0.25));
            for (Slot q : outs) slot(g, q, mix(LINE, c, 0.6));
            for (Slot q : menu.slots) if (q.container instanceof Inventory) { frame(g, x + q.x - 1, y + q.y - 1, 18, 18, 0xFF12161B); g.fill(x + q.x, y + q.y, x + q.x + 16, y + q.y + 1, 0xFF090B0E); }
            ghosts(g);
            float fk = Math.min(0.75f, (W - 14) / (float) Math.max(1, font.width(s.foot)));
            small(g, font, s.foot, L + 7, T + H - 11, DIM, fk);
            if (showBook()) book(g, mx, my, L + W + 3, T, H);
            extra(g, mx, my);
        }

        private void slot(GuiGraphicsExtractor g, Slot q, int edge) {
            int x = leftPos + q.x, y = topPos + q.y;
            g.fill(x - 2, y - 2, x + 18, y + 18, 0xFF05070A);
            g.fill(x - 1, y - 1, x + 17, y + 17, edge);
            g.fill(x, y, x + 16, y + 16, 0xFF171C22);
        }

        /** Dans une case d'entree vide, l'objet attendu, en transparence. */
        private void ghosts(GuiGraphicsExtractor g) {
            List<Rec> l = recipes();
            if (l.isEmpty()) return;
            List<Rec> ok = new ArrayList<>();
            for (Rec r : l) { boolean fit = r.in.size() <= ins.size(); for (int i = 0; fit && i < r.in.size(); i++) fit = !ins.get(i).hasItem() || ins.get(i).getItem().is(r.in.get(i).getItem()); if (fit) ok.add(r); }
            if (ok.isEmpty()) return;
            Rec r = ok.get((int) (b.time / 1.6) % ok.size());
            if (r.tip != null && !input().isEmpty()) return;
            for (int i = 0; i < r.in.size(); i++) if (!ins.get(i).hasItem()) { int x = leftPos + ins.get(i).x, y = topPos + ins.get(i).y; g.fakeItem(r.in.get(i), x, y); g.fill(x, y, x + 16, y + 16, 0xB4171C22); }
        }

        private void book(GuiGraphicsExtractor g, int mx, int my, int x, int y, int h) {
            int w = 80, c = s.color;
            List<Rec> l = recipes();
            g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF000000);
            g.fill(x, y, x + w, y + h, 0xFF3B434D); g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF161B21);
            g.text(font, "Recipes", x + 6, y + 6, INK, false);
            g.fill(x + 1, y + 17, x + w - 1, y + 18, c);
            Rec now = current();
            int q = y + 22, rows = (h - 24) / 42;
            top = Math.max(0, Math.min(top, l.size() - rows));
            if (l.size() > rows) { String n = (top + 1) + "-" + (top + rows) + "/" + l.size(); small(g, font, n, x + w - 5 - font.width(n) * 0.7f, y + 7, DIM, 0.7f); }
            for (Rec r : l.subList(top, Math.min(l.size(), top + rows))) {
                if (r == now) { g.fill(x + 2, q - 2, x + w - 2, q + 38, mix(0xFF161B21, c, 0.2)); g.fill(x + 2, q - 2, x + 3, q + 38, c); }
                row(g, mx, my, r.in, null, x + 6, q);
                g.fill(x + 7, q + 26, x + 12, q + 27, DIM); for (int i = 0; i < 3; i++) g.fill(x + 12 + i, q + 24 + i, x + 13 + i, q + 29 - i, DIM);
                row(g, mx, my, r.out, r.chance, x + 20, q + 19);
                if (r.out.isEmpty()) g.text(font, "FE", x + 22, q + 23, WARN, false);
                if (r.tip != null && mx >= x && mx < x + w && my >= q && my < q + 38) g.setComponentTooltipForNextFrame(font, r.tip, mx, my);
                q += 42;
            }
            tail(g, x + 6, y + h - 8, w - 12);
        }
        private int top;
        @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) {
            if (!showBook() || mx < leftPos + imageWidth + 8 || mx >= leftPos + imageWidth + 96) return super.mouseScrolled(mx, my, dx, dy);
            top -= (int) Math.signum(dy);
            return true;
        }
        /** Lignes au bas du carnet, de bas en haut. */
        void tail(GuiGraphicsExtractor g, int x, int y, int w) {}
        private void row(GuiGraphicsExtractor g, int mx, int my, List<ItemStack> l, List<Integer> chance, int x, int y) {
            for (int i = 0; i < l.size(); i++) {
                ItemStack t = l.get(i);
                int q = x + i * 18;
                g.fakeItem(t, q, y); g.itemDecorations(font, t, q, y);
                boolean odd = chance != null && chance.get(i) < 100;
                if (odd) { g.pose().pushMatrix(); g.pose().translate(q + 5, y + 11); g.pose().scale(0.6f, 0.6f); g.fill(-1, -1, font.width(chance.get(i) + "%"), 8, 0xC0000000); g.text(font, chance.get(i) + "%", 0, 0, WARN, false); g.pose().popMatrix(); }
                if (mx >= q && mx < q + 16 && my >= y && my < y + 16) g.setComponentTooltipForNextFrame(font, odd ? List.of(t.getHoverName(), Component.literal("Chance: " + chance.get(i) + "%")) : List.of(t.getHoverName()), mx, my);
            }
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
            super.extractRenderState(g, mx, my, partial);
            if (menu.getCarried().isEmpty()) b.tips(g, mx, my);
        }

        // ============================================================== les dessins
        /** cx, cy : centre ; a, z : bord droit des entrees, bord gauche des sorties. */
        void scene(GuiGraphicsExtractor g, double cx, double cy, double a, double z) {
            Pen p = new Pen(g, cx, cy);
            int c = s.color;
            double t = spin;
            boolean run = power > 0.05;
            // conduites, avec le produit qui avance
            for (Slot q : ins) duct(p, leftPos + q.x + 17 - cx, topPos + q.y + 8 - cy, 0, t, mix(COLD, c, 0.4), run);
            for (Slot q : outs) duct(p, 0, topPos + q.y + 8 - cy, leftPos + q.x - 1 - cx, t, c, run && k > 0.4);
            if (run) p.glow(0, 0, 34, c, 0.25 * power * (0.8 + 0.2 * Math.sin(t * 3)));
            Rec r = current();
            ItemStack in = input(), out = r == null || r.out.isEmpty() ? ItemStack.EMPTY : r.out.get(0);
            draw(p, art(), c, t, run, in, out);
            p.close();
        }
        private void duct(Pen p, double x0, double y, double x1, double t, int c, boolean run) {
            p.box(x0, y - 2, x1 - x0, 4, SHADE); p.box(x0, y - 1, x1 - x0, 2, 0xFF12171C);
            if (run) for (double q = (t * 14) % 6; q < x1 - x0; q += 6) p.box(x0 + q, y - 0.75, Math.min(2.5, x1 - x0 - q), 1.5, c);
        }

        void draw(Pen p, Art art, int c, double t, boolean run, ItemStack in, ItemStack out) {
            int lite = mix(c, 0xFFFFFFFF, 0.5);
            double u = Math.max(0, Math.min(1, k)), w = Math.sin(t * 3);
            switch (art) {
                case CRUSH -> {
                    p.metal(-19, -10, 38, 26, STEEL); p.box(-17, -8, 34, 22, 0xFF0C1014);
                    p.line(-18, -26, -10, -10, 1.2, c); p.line(18, -26, 10, -10, 1.2, c);
                    p.item(in, Math.sin(t * 9) * 0.8, -20 + u * 15, 0.85 * (1 - u * 0.75));
                    for (int e = -1; e <= 1; e += 2) { p.disc(e * 8, 2, 7, SHINE); p.disc(e * 8, 2, 5, STEEL); for (int i = 0; i < 8; i++) { double q = -e * t * 4 + i * Math.PI / 4; p.line(e * 8 + Math.cos(q) * 5, 2 + Math.sin(q) * 5, e * 8 + Math.cos(q) * 8.5, 2 + Math.sin(q) * 8.5, 1, SHINE); } p.disc(e * 8, 2, 1.8, c); }
                    if (run) for (int i = 0; i < 9; i++) { double f = (t * 1.6 + i * 0.111) % 1; p.box(-4 + (i * 5 % 9), 9 + f * 16, 1.4, 1.4, i % 3 == 0 ? lite : i % 2 == 0 ? c : 0xFF9A9288); }
                    p.metal(-14, 24, 28, 4, SHADE); p.box(-12, 24 - 5 * u, 24, 5 * u, mix(c, 0xFF4A4238, 0.4));
                }
                case SPIN -> {
                    p.disc(0, 2, 25, STEEL); p.disc(0, 2, 23, 0xFF0B0F13); p.ring(0, 2, 20, 0.4, alpha(c, 0.4));
                    double q = t * 11;
                    for (int g1 = 4; g1 >= 0; g1--) for (int i = 0; i < 4; i++) { double a = q + i * Math.PI / 2 - g1 * 0.13; int col = g1 == 0 ? SHINE : alpha(c, 0.16); if (g1 > 0 && !run) continue; p.line(Math.cos(a) * 5, 2 + Math.sin(a) * 5, Math.cos(a) * 20, 2 + Math.sin(a) * 20, g1 == 0 ? 2.6 : 2.2, col); if (g1 == 0) { p.line(Math.cos(a) * 11, 2 + Math.sin(a) * 11, Math.cos(a) * (12 + 7 * u), 2 + Math.sin(a) * (12 + 7 * u), 1.5, c); } }
                    p.disc(0, 2, 6, STEEL); p.disc(0, 2, 4, SHADE); p.item(in, 0, 2, 0.5, q);
                    if (run) { String v = Math.round(power * 60) + "k rpm"; small(p.g, font, v, -66 * 4, -27 * 4, lite, 2.8f); }
                }
                case SPLIT -> {
                    p.metal(-9, -24, 18, 36, STEEL); p.box(-7, -22, 14, 32, 0xFF0C1014);
                    p.item(in, 0, -14 + w * 0.6, 0.7 * (1 - u * 0.6));
                    for (int i = 0; i < 14; i++) { double f = (t * 0.9 + i / 14.0) % 1, e = i % 2 == 0 ? 1 : -1; if (run) p.box(e * f * 17 - 0.7, -4 + f * f * 24, 1.6, 1.6, i % 2 == 0 ? c : 0xFF8FA06A); }
                    for (int i = 0; i < 4; i++) p.box(-7, 0 + i * 3 - 1, 14, 0.8, alpha(0xFF4FB4FF, 0.5 + 0.3 * Math.sin(t * 5 + i)));
                    p.metal(-19, 20, 12, 7, SHADE); p.metal(7, 20, 12, 7, SHADE); p.box(-17, 25 - 4 * u, 8, 4 * u, 0xFF8FA06A); p.box(9, 25 - 4 * u, 8, 4 * u, c);
                    p.metal(-6, 14, 12, 3, SHADE); if (run) p.flames(-5, 27, 10, 10, t);
                }
                case CHEM -> {
                    p.metal(-19, 12, 38, 6, SHADE); for (double q = (t * 9) % 5; q < 36; q += 5) p.box(-18 + q, 12.7, 1, 1.2, SHINE); for (int e = -1; e <= 1; e++) p.disc(e * 14, 15, 2, STEEL);
                    p.metal(-14, -26, 28, 14, STEEL); p.box(-12, -23, 24, 6, 0xFF0B0F13); for (int i = 0; i < 8; i++) p.box(-11 + i * 2.9, -18 - (run ? 1 + 4 * Math.abs(Math.sin(t * 5 + i * 1.7)) : 1), 1.8, run ? 1 + 4 * Math.abs(Math.sin(t * 5 + i * 1.7)) : 1, c);
                    for (int e = -1; e <= 1; e++) { p.metal(e * 9 - 1.5, -12, 3, 4, SHINE); if (run) for (int i = 0; i < 3; i++) { double f = (t * 1.8 + i / 3.0 + e * 0.2) % 1; p.box(e * 9 - 0.5 + e * f * 2, -8 + f * 18, 1, 2, alpha(c, 1 - f * 0.6)); } }
                    p.item(u < 0.55 || out.isEmpty() ? in : out, -13 + 26 * u, 6, 0.7);
                }
                case GROW -> {
                    p.tank(-15, -20, 30, 44, 0.86, alpha(mix(c, 0xFF0B2030, 0.45), 1), t, run);
                    p.metal(-9, 19, 18, 5, STEEL);
                    double h = 6 + 28 * (in.isEmpty() ? 0 : Math.max(0.12, u));
                    for (int i = 0; i < 5; i++) { double e = (i - 2) * 4, q = h * (1 - Math.abs(i - 2) * 0.24), lean = (i - 2) * 0.13; for (double d = 0; d < q; d += 1) { double r = Math.min(2.6, (q - d) * 0.6); p.box(e + lean * d - r, 19 - d, r, 1.1, mix(c, 0xFFFFFFFF, 0.55)); p.box(e + lean * d, 19 - d, r, 1.1, mix(c, 0xFF0A3040, 0.15 + 0.1 * (d / q))); } }
                    if (run) for (int i = 0; i < 4; i++) { double f = (t * 0.7 + i * 0.27) % 1; p.box(-10 + i * 6.4, -16 + i * 7, 2 * (1 - Math.abs(f - 0.5) * 2) + 0.2, 0.6, 0xFFFFFFFF); }
                    p.metal(-17, -25, 34, 5, STEEL);
                }
                case SEAL -> {
                    p.metal(-19, -28, 38, 7, STEEL); p.metal(-19, 22, 38, 6, STEEL); p.box(-17, -21, 2, 43, SHINE); p.box(15, -21, 2, 43, SHINE);
                    double hit = run ? Math.pow(Math.abs(Math.sin(t * 2.2)), 3) : 0, y = -14 + hit * 15;
                    p.box(-2, -21, 4, y + 21, SHINE); p.metal(-11, y - 2, 22, 7, c); p.box(-9, y + 5, 18, 1.5, SHADE);
                    p.item(u < 0.6 || out.isEmpty() ? in : out, 0, 14, 0.95); p.metal(-9, 20, 18, 2, SHADE);
                    if (hit > 0.9) for (int i = 0; i < 6; i++) p.line(Math.cos(i * 1.05) * 6, 9 + Math.sin(i * 1.05) * 3, Math.cos(i * 1.05) * 14, 9 + Math.sin(i * 1.05) * 8, 0.4, EMBER);
                }
                case SCAN -> {
                    p.metal(-19, -28, 38, 40, STEEL); p.box(-17, -26, 34, 36, 0xFF070A10);
                    p.item(in, 0, -8, 1.35); double x = run ? Math.sin(t * 1.9) * 15 : -15;
                    p.box(x - 3, -26, 6, 36, alpha(c, 0.25)); p.box(x - 0.6, -26, 1.2, 36, lite);
                    p.box(-19, 14, 38, 14, 0xFF070A10);
                    for (int i = 0; i < 18; i++) { double pk = 11 * Math.exp(-Math.pow((i - 5) / 1.6, 2)) + 8 * Math.exp(-Math.pow((i - 12) / 1.2, 2)) + 1.2, h = pk * Math.min(1, u * 1.3) * (run ? 0.85 + 0.15 * Math.sin(t * 13 + i * 2) : 1); p.box(-17.5 + i * 1.95, 27 - h, 1.4, h, mix(0xFF4F6AFF, 0xFFFF5AD0, i / 17.0)); }
                }
                case ELECTRO -> {
                    p.tank(-18, -8, 36, 32, 0.84, mix(c, 0xFF08200C, 0.45), t, run);
                    p.metal(-18, -26, 36, 5, STEEL);
                    for (int i = -1; i <= 1; i++) { p.metal(i * 11 - 2, -21, 4, 34, i == 0 ? 0xFFC98A4A : 0xFF4A5058); if (run) p.glow(i * 11, 8, 6, c, 0.7); if (i == 0) p.metal(-2 - 3 * u, 4, 4 + 6 * u, 10, lite); }
                    if (run) for (int e = -1; e <= 1; e += 2) { double x = 0, y = 6; for (int i = 1; i <= 4; i++) { double nx = e * 11 * i / 4.0, ny = 6 + (i == 4 ? 0 : Math.sin(Math.floor(t * 14) * 7.7 + i * 3.1 + e) * 6); p.line(x, y, nx, ny, 0.4, 0xFFFFFFFF); x = nx; y = ny; } }
                }
                case POOL -> {
                    p.box(-19, -26, 38, 54, SHADE); p.tank(-18, -14, 36, 41, 0.95, mix(0xFF1868B8, 0xFF0A3A70, 0.3), t, run);
                    double hot = in.isEmpty() ? 0 : 1 - u * 0.85;
                    p.glow(0, 9, 22, 0xFF6AE0FF, hot * (0.85 + 0.15 * w));
                    for (int i = -2; i <= 2; i++) if (i != 0) { p.box(i * 7 - 1.4, 6, 2.8, 19, 0xFF23506E); p.box(i * 7 - 0.6, 7, 1.2, 17, 0xFF3A86B8); }
                    p.box(-0.5, -26, 1, 26, SHINE); p.metal(-9, -28, 18, 5, 0xFFD88A2A); p.item(in, 0, 8, 1);
                }
                case PUREX -> {
                    int[] l = {0xFFC8761A, 0xFF2FAE4A, 0xFFC8B01A};
                    for (int i = 0; i < 3; i++) { double x = -30 + i * 23; p.metal(x - 1, -26, 16, 4, STEEL); p.tank(x, -21, 14, 42, 0.35 + 0.5 * Math.max(0, Math.min(1, u * 3 - i * 0.7 + 0.2)) * (in.isEmpty() ? 0.2 : 1), l[i], t + i, run); p.metal(x - 1, 21, 16, 5, STEEL); }
                    for (int i = 0; i < 2; i++) { double x = -16 + i * 23; p.box(x, -17, 9, 2.5, 0xFFC97A4A); if (run) for (double q = (t * 12 + i) % 4; q < 9; q += 4) p.box(x + q, -16.5, 1.5, 1.5, l[i]); }
                    p.item(in, -23, 6 + w, 0.75); p.item(out, 23, 6 - w, 0.75 * Math.max(0, u * 2 - 1));
                }
                case KILN -> {
                    p.metal(-22, -20, 5, 26, STEEL); p.metal(17, -20, 5, 26, STEEL); p.box(-18, -16, 36, 18, mix(0xFF6A3A22, FIRE, 0.4 * power)); p.box(-18, -16, 36, 2, 0x40FFFFFF);
                    for (int i = 0; i < 5; i++) { double q = ((t * 0.5 + i / 5.0) % 1) * Math.PI; p.box(-18, -7 - Math.cos(q) * 9, 36, 1, alpha(0xFF2A1408, Math.sin(q) * 0.7)); } for (int i = -1; i <= 1; i++) p.box(i * 13 - 1.5, -17, 3, 20, 0xFFB08A4A);
                    p.metal(-20, 20, 40, 8, SHADE); if (run) { p.flames(-17, 20, 34, 16, t); p.glow(0, 6, 20, FIRE, 0.35); }
                    p.item(u < 0.6 || out.isEmpty() ? in : out, -10 + 20 * u, -7 + Math.abs(Math.sin(t * 3)) * 2, 0.6, t * 2);
                }
                case MELT, FORGE -> {
                    boolean arc = art == Art.FORGE;
                    p.box(-15, -4, 30, 24, 0xFF3A2A26); p.box(-13, -4, 26, 21, 0xFF140C0A); double h = 18 * (in.isEmpty() ? 0.05 : 0.25 + 0.7 * u);
                    for (double q = 0; q < 26; q += 1) { double d = run ? Math.sin(t * 3 + q * 0.5) * 0.7 : 0, m = 0.5 + 0.5 * Math.sin(q * 0.8 + t * 2.4); p.box(-13 + q, 17 - h + d, 1, h - d, mix(run ? 0xFFFF5A1A : 0xFF7A3A1A, run ? 0xFFFFC04A : 0xFF9A4A1A, m)); }
                    if (run) p.glow(0, 4, 24, arc ? 0xFFFF7A4A : c, 0.5);
                    if (arc) for (int i = -1; i <= 1; i++) { p.metal(i * 8 - 1.6, -28, 3.2, 24 + Math.sin(t * 4 + i) * 1.5, 0xFF4A4E56); if (run) { double x = i * 8, y = -4; for (int j = 1; j <= 3; j++) { double nx = i * 8 + Math.sin(Math.floor(t * 18) * 5.1 + j * 2.3 + i) * 3, ny = -4 + (21 - h) * j / 3; p.line(x, y, nx, ny, 0.5, 0xFFE8F4FF); x = nx; y = ny; } } }
                    else { p.item(in, 0, -16 + 14 * Math.min(1, u * 2), 0.8 * (1 - Math.min(1, u * 2) * 0.7), w * 0.2); if (run) for (int i = 0; i < 5; i++) { double f = (t * 0.6 + i * 0.2) % 1; p.box(-9 + i * 4.4 + Math.sin(t * 3 + i) * 1.5, -5 - f * 20, 1.4, 1.4, alpha(EMBER, 1 - f)); } }
                    p.metal(-17, 20, 34, 6, SHADE); if (run && !arc) p.flames(-14, 27, 28, 8, t);
                    if (u > 0.65) p.item(out, 0, 6 - (u - 0.65) * 10, 0.9 * (u - 0.65) / 0.35);
                }
                case BAND -> {
                    p.metal(-9, -29, 18, 4, STEEL); p.metal(-9, 24, 18, 4, STEEL); p.box(-8, -25, 16, 49, 0xFF0C1014);
                    for (int i = 0; i < 40; i++) { double y = -24 + i * 1.2, d = Math.abs(i / 40.0 - u * 1.05); p.box(-7, y, 14, 1, mix(mix(0xFFC8B08A, 0xFF8A7454, i % 2), c, run || u > 0 ? Math.exp(-d * d * 60) : 0)); }
                    for (int i = 0; i < 3; i++) p.box(-9, -13 + i * 13, 18, 1.4, STEEL);
                    if (run) for (int i = 0; i < 5; i++) { double f = (t * 1.1 + i * 0.2) % 1; p.box(-5 + i * 2.4, -25 + f * 49, 0.8, 2, alpha(0xFFFFFFFF, 0.5)); }
                    p.box(-5, -22, 1, 43, 0x50FFFFFF); p.item(out, 0, 17, 0.7 * Math.max(0, u * 2 - 1));
                }
                case MILL -> {
                    p.disc(0, -4, 19, STEEL); p.disc(0, -4, 17, 0xFF11151A); double q = t * 2.4;
                    for (int i = 0; i < 8; i++) { double a = q + i * Math.PI / 4; p.line(Math.cos(a) * 14, -4 + Math.sin(a) * 14, Math.cos(a) * 17, -4 + Math.sin(a) * 17, 1, SHINE); }
                    for (int i = 0; i < 12; i++) { double a = Math.PI * 0.5 - 0.9 + i * 0.15 + (run ? 0.55 * Math.sin(t * 2.4 + i * 1.3) - 0.3 : 0), r = 8 + i % 3 * 3; p.disc(Math.cos(a) * r, -4 + Math.sin(a) * r, 2, i % 3 == 0 ? c : i % 3 == 1 ? 0xFF5A6068 : SHINE); }
                    p.item(in, 0, -10, 0.6, q); p.metal(-16, 21, 32, 5, SHADE); for (int i = 0; i < 6; i++) if (u * 6 > i) p.metal(-13 + i * 4.6, 17, 3.4, 4, mix(c, 0xFF202020, 0.4));
                }
                case STIR -> {
                    p.metal(-5, -29, 10, 8, 0xFF3A6AA8); p.box(-0.75, -21, 1.5, 34, SHINE); p.tank(-15, -17, 30, 41, 0.3 + 0.5 * (in.isEmpty() ? 0.2 : 1), mix(mix(c, 0xFFC8D0D0, 0.5), c, u), t, run); p.box(-0.75, -21, 1.5, 34, SHINE);
                    for (int i = 0; i < 2; i++) { double x = Math.cos(t * 6 + i * 1.57) * 11; p.box(Math.min(-x, x), 10 - i * 9, Math.abs(2 * x) + 1, 2, mix(SHINE, 0xFFB08A4A, 0.5)); }
                    p.item(in, Math.cos(t * 2) * 7, 1 + Math.sin(t * 2.6) * 5, 0.75 * (1 - u), t); p.item(out, Math.cos(t * 2 + 3) * 6, 5 + Math.sin(t * 2.6) * 4, 0.75 * Math.max(0, u * 2 - 1));
                }
                case ROLL -> {
                    p.tank(-18, 4, 36, 21, 0.85, mix(c, 0xFF301808, 0.3), t, run);
                    double[][] n = {{-15, -16}, {-6, 15}, {6, -16}, {15, 15}};
                    for (int i = 0; i < 3; i++) p.line(n[i][0], n[i][1], n[i + 1][0], n[i + 1][1], 0.8, mix(0xFFC97A4A, 0xFFE8F0FF, Math.max(0, Math.min(1, u * 3 - i))));
                    for (double[] q : n) { p.disc(q[0], q[1], 4.5, STEEL); p.disc(q[0], q[1], 3, SHADE); p.line(q[0] - Math.cos(t * 5) * 3, q[1] - Math.sin(t * 5) * 3, q[0] + Math.cos(t * 5) * 3, q[1] + Math.sin(t * 5) * 3, 0.6, SHINE); }
                    if (run) for (int i = 0; i < 8; i++) { double f = (t * 0.8 + i * 0.125) % 1; p.box(-14 + i * 4 + Math.sin(i * 9.1) * 2, 23 - f * 15, 1.2, 1.2, alpha(0xFFE0F0FF, 1 - f)); }
                }
                case VAPOR -> {
                    p.box(-16, -26, 32, 44, 0x30A8D8E8); p.box(-16, -26, 1, 44, 0x80D8F0FF); p.box(15, -26, 1, 44, 0x80D8F0FF); p.metal(-18, -30, 36, 5, STEEL); p.metal(-18, 18, 36, 4, STEEL);
                    p.metal(-3, -25, 6, 17, 0xFF7AC8E8); p.box(-3 - 4 * u, -14, 6 + 8 * u, 6 + 3 * u, lite); p.item(in, 0, 11, 0.85);
                    if (run) { p.flames(-13, 29, 26, 7, t); for (int i = 0; i < 12; i++) { double f = (t * 0.55 + i / 12.0) % 1, x = Math.sin(i * 4.3) * 12 * (1 - f); p.box(x + Math.sin(t * 3 + i), 6 - f * 14, 1.3, 1.3, alpha(lite, 1 - f * 0.4)); } }
                }
                case WASH -> {
                    p.tank(-18, -18, 36, 42, 0.82, 0xFF2A7AA8, t, run); p.box(-18, -11 + 0, 36, 1 + 6 * u, 0xFF1A1410);
                    for (int i = 0; i < 14; i++) { double a = t * 2.6 + i * 0.9, r = 3 + i % 5 * 3; p.box(Math.cos(a) * r, 8 + Math.sin(a) * r * 0.6, 1.8, 1.8, i % 3 == 0 ? 0xFF1A1410 : 0xFFC8A86A); }
                    p.box(-18, 24 - 5, 36, 5, 0xFFB89A62); p.item(in, 0, 6, 0.8 * (1 - u * 0.7), Math.sin(t * 2) * 0.4);
                    if (run) for (int i = 0; i < 4; i++) { double f = (t * 0.5 + i * 0.25) % 1; p.box(-10 + i * 6 + Math.sin(t * 2 + i) * 2, -19 - f * 9, 2, 2, alpha(0xFFFFFFFF, 0.5 * (1 - f))); }
                }
                case TOWER -> {
                    int[] l = {0xFFF4E8B0, 0xFFE8C04A, 0xFFC87A2A, 0xFF4A2A1A};
                    p.metal(-9, -30, 18, 3, STEEL); p.box(-8, -27, 16, 48, 0xFF0C1014);
                    for (int i = 0; i < 4; i++) { double y = -16 + i * 12; double h = 2 + 6 * Math.min(1, u * 1.4) * (0.8 + 0.2 * Math.sin(t * 3 + i)); p.box(-8, y - h, 16, h, l[i]); p.box(-9, y, 18, 1.2, STEEL); p.box(i % 2 == 0 ? 8 : -17, y - 3, 9, 2, 0xFFC97A4A); }
                    if (run) { for (int i = 0; i < 10; i++) { double f = (t * 0.5 + i * 0.1) % 1; p.box(-6 + i * 1.3 + Math.sin(t * 4 + i), 20 - f * 46, 1.2, 1.2, alpha(mix(l[3], l[0], f), 0.9)); } p.flames(-8, 29, 16, 8, t); }
                    p.metal(-11, 21, 22, 2, SHADE);
                }
                case COIL -> {
                    p.metal(-19, -24, 38, 48, 0xFF5A3A2E); p.box(-17, -22, 34, 44, 0xFF160C08); if (run) { p.flames(-16, 22, 32, 14, t); p.glow(0, 4, 20, FIRE, 0.3); }
                    for (int i = 0; i < 5; i++) { double y = -17 + i * 7; int hot = mix(0xFF8A5A3A, 0xFFFF6A1A, power * (0.35 + i * 0.14)); p.box(-14, y, 28, 2.4, hot); if (i < 4) p.box(i % 2 == 0 ? 12 : -14, y, 2.4, 9, hot); }
                    if (run) for (int i = 0; i < 7; i++) { double f = ((t * 0.35 + i / 7.0) % 1) * 5; int r = (int) f; double e = f - r; p.box((r % 2 == 0 ? -14 + 27 * e : 13 - 27 * e) - 0.5, -16.7 + r * 7, 2, 1.8, i % 2 == 0 ? 0xFFFFFFFF : 0xFFFFE8A0); }
                }
                case BEAM -> {
                    p.metal(-19, -22, 7, 44, STEEL); p.box(-17, -18, 3, 36, mix(0xFF1A3A4A, 0xFF6AE0FF, power)); p.ring(6, 4, 14, 0.5, alpha(c, 0.7)); p.glow(6, 4, 15, c, 0.2 + 0.5 * u); p.item(u < 0.98 || out.isEmpty() ? in : out, 6, 4, 1.1, w * 0.1);
                    if (run) for (int i = 0; i < 9; i++) { double f = (t * 1.5 + i * 0.111) % 1, y = -16 + i * 4; p.box(-12 + f * 17, y + (4 - y) * f, 2.4, 1, alpha(0xFFFFFFFF, 1 - f * 0.5)); }
                }
                case DRY -> {
                    p.metal(-18, 8, 36, 4, STEEL); p.box(-16, 5, 32, 3, mix(0xFF9AC8D8, 0xFFF0E8D0, u)); p.item(u < 0.7 || out.isEmpty() ? in : out, 0, -1, 0.9);
                    if (run) { p.flames(-14, 24, 28, 10, t); for (int i = 0; i < 6; i++) { double f = (t * 0.5 + i / 6.0) % 1; p.box(-13 + i * 5 + Math.sin(t * 2.5 + i + f * 5) * 2, -2 - f * 24, 1.6, 3, alpha(0xFFFFFFFF, 0.4 * (1 - f))); } } p.metal(-18, 24, 36, 4, SHADE);
                }
                case VAULT -> {
                    p.disc(0, 2, 24, STEEL); p.disc(0, 2, 21, 0xFF0C1014); p.glow(0, 2, 21, c, 0.3 + 0.5 * power); p.item(in, 0, 2, 1.1);
                    for (int i = 0; i < 3; i++) { double q = t * 1.6 + i * Math.PI * 2 / 3; p.line(Math.cos(q) * 13, 2 + Math.sin(q) * 13, Math.cos(q) * 20, 2 + Math.sin(q) * 20, 3, c); } for (int i = 0; i < 8; i++) p.disc(Math.cos(i * 0.785) * 22.5, 2 + Math.sin(i * 0.785) * 22.5, 1, SHINE);
                }
                case BURN, ENGINE -> { // foyer ou trois pistons, puis l'arbre et l'alternateur
                    p.metal(-54, 21, 108, 6, SHADE);
                    if (art == Art.BURN) {
                        p.metal(-40, -28, 9, 14, SHADE); p.metal(-48, -15, 38, 36, STEEL); p.box(-44, -9, 30, 24, 0xFF140C0A);
                        if (run) { p.flames(-43, 13, 28, 17, t); p.glow(-29, 5, 17, FIRE, 0.35); for (int i = 0; i < 5; i++) { double f = (t * 0.5 + i * 0.2) % 1; p.box(-38 + f * 9 + Math.sin(t * 2 + i) * 1.5, -28 - f * 6, 2 + 2 * f, 2, alpha(0xFF9AA2AA, 0.5 * (1 - f))); } }
                        for (int i = 0; i < 9; i++) p.box(-43 + i * 3.1, 11.5 + i % 2, 3, 3.5, mix(0xFF2A2624, FIRE, run ? 0.35 + 0.3 * Math.sin(t * 3 + i * 1.7) : 0));
                        for (int i = 0; i < 6; i++) p.box(-41 + i * 5, -9, 1.2, 24, SHADE);
                        p.metal(-46, 15, 34, 3, 0xFF3A4049);
                    } else {
                        p.metal(-48, 0, 48, 21, 0xFF5E342E); p.box(-45, 9, 42, 8, 0xFF140C0A);
                        for (int i = 0; i < 3; i++) {
                            double q = t * 9 + i * 2.1, h = run ? Math.sin(q) * 4 : 0, x = -46 + i * 15;
                            p.metal(x, -26, 13, 26, STEEL); p.box(x + 2, -23, 9, 23, 0xFF0C1014);
                            if (run) p.box(x + 2, -23, 9, 9 + h, alpha(mix(EMBER, FIRE, 0.5 + 0.5 * Math.sin(q)), 0.45 + 0.4 * Math.sin(q + 1)));
                            p.metal(x + 2, -14 + h, 9, 5, SHINE); p.line(x + 6.5, -9 + h, x + 6.5 + Math.cos(q) * 3, 13, 1, STEEL); p.disc(x + 6.5 + Math.cos(q) * 3, 13, 2.4, SHADE);
                        }
                    }
                    p.box(-8, 1, 24, 3, SHINE); p.box(-8, 3, 24, 1, SHADE); p.metal(-3, -3, 5, 11, STEEL);
                    p.disc(28, 2, 19, STEEL); p.disc(28, 2, 16.5, 0xFF0C1014); if (run) p.glow(28, 2, 16, c, 0.25);
                    for (int i = 0; i < 6; i++) { double q = t * 8 + i * Math.PI / 3; p.line(28 + Math.cos(q) * 5, 2 + Math.sin(q) * 5, 28 + Math.cos(q) * 14, 2 + Math.sin(q) * 14, 2.8, i % 2 == 0 ? 0xFFB0683E : 0xFF6E4030); }
                    p.disc(28, 2, 5.5, STEEL); p.disc(28, 2, 2.2, run ? lite : SHADE); for (int i = 0; i < 8; i++) p.disc(28 + Math.cos(i * 0.785) * 17.8, 2 + Math.sin(i * 0.785) * 17.8, 0.8, SHINE);
                    p.box(46, 0, 24, 5, SHADE); p.box(46, 1, 24, 3, 0xFF12171C); if (run) for (double q = (t * 24) % 7; q < 22; q += 7) p.box(46 + q, 1.5, 3, 2, c);
                }
                case CELL -> { // plasma tenu par quatre stabilisateurs : il grossit avec le stock
                    double r = 5 + 11 * Math.sqrt(u);
                    p.disc(0, 0, 26, SHADE); p.disc(0, 0, 24.5, 0xFF0A0E13); p.glow(0, 0, 24, c, 0.2 + 0.25 * u);
                    for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++) { double q = t * (0.9 + i * 0.5) * (i % 2 == 0 ? 1 : -1) + i * 2 + j * 0.16, d = 22.5 - i * 2.4; p.line(Math.cos(q) * d, Math.sin(q) * d, Math.cos(q + 0.17) * d, Math.sin(q + 0.17) * d, 0.6, alpha(lite, 0.25 + 0.07 * j)); }
                    for (int i = 0; i < 4; i++) { double q = i * Math.PI / 2, x = Math.cos(q), y = Math.sin(q); if (run) p.line(x * 21, y * 21, x * r, y * r, 0.5 + 0.35 * Math.sin(t * 9 + i * 1.6), alpha(lite, 0.8)); p.line(x * 20, y * 20, x * 28, y * 28, 3.4, STEEL); p.line(x * 19.4, y * 19.4, x * 20.6, y * 20.6, 2, run ? c : SHADE); }
                    p.disc(0, 0, r, mix(c, 0xFF0B1A2A, 0.5)); p.disc(Math.sin(t * 2) * 0.6, Math.cos(t * 1.7) * 0.6, r * 0.68, mix(c, 0xFF0B1A2A, run ? 0.1 : 0.6)); if (run) p.disc(0, 0, r * 0.34, lite);
                }
                case PRINT -> {
                    p.metal(-14, 14, 28, 4, SHADE); double x = run ? Math.sin(t * 5) * 11 : -11, y = 13 - 24 * u;
                    p.item(out, 0, 1, 1.4); if (!out.isEmpty()) p.box(-13, -13, 26, Math.max(0, 26 - 26 * u), 0xE00D1116);
                    p.box(-14, y - 1, 28, 0.6, alpha(c, 0.8)); p.metal(-15, -18, 30, 3, STEEL); p.metal(x - 3, -16, 6, 6, STEEL); if (run) { p.line(x, -10, x, y, 0.4, lite); p.glow(x, y, 5, c, 0.9); }
                }
            }
        }
    }

    // ================================================================== les machines MCreator
    static final class Machine extends Panel<AbstractContainerMenu> {
        private final Spec p;
        private final BlockPos at;
        private int step = -1;
        private long moved;

        Machine(AbstractContainerMenu m, Inventory inv, Component title, Spec p, BlockPos at) { super(m, inv, title, 176, 166); this.p = p; this.at = at; }

        @Override Art art() { return p.art; }
        @Override List<Rec> recipes() { return p.list(); }
        @Override String help() { return p.hint; }

        private double speed() { return p.kind() == null ? 1 : speed; }
        private double speed = 1;
        private int max = 100;

        @Override
        State read() {
            Level l = minecraft.level;
            BlockState st = l.getBlockState(at);
            int now = 0, heat = -1, water = -1;
            if (st.getBlock().getStateDefinition().getProperty(p.prop) instanceof IntegerProperty q) { now = st.getValue(q); max = q.getPossibleValues().getLast(); }
            if (st.getBlock().getStateDefinition().getProperty("heat") instanceof IntegerProperty q) heat = st.getValue(q);
            if (st.getBlock().getStateDefinition().getProperty("water") instanceof IntegerProperty q) water = st.getValue(q);
            if (now != step) { if (step >= 0 && now > 0) moved = System.currentTimeMillis(); step = now; }
            boolean run = (now > 0 || !input().isEmpty()) && System.currentTimeMillis() - moved < Math.max(600, p.period * 110);
            BlockEntity be = l.getBlockEntity(at);
            CompoundTag t = be == null ? new CompoundTag() : be.getPersistentData();
            var e = p.fe > 0 ? l.getCapability(Capabilities.Energy.BLOCK, at, null) : null;
            long fe = e == null ? 0 : e.getAmountAsLong(), cap = e == null ? 1 : Math.max(1, e.getCapacityAsLong());
            boolean formed = t.getBooleanOr("mbFormed", false), nice = formed && t.getIntOr("mbNice", 0) > 0, shell = p.kind() != null;
            speed = formed ? nice ? 2.5 : 2 : 1;
            List<Gauge> g = new ArrayList<>();
            if (p.fe > 0) g.add(new Gauge("FE", fe / (double) cap, 0xFFFF4B4B, fe(fe) + " / " + fe(cap) + " FE\nUses " + fe(p.fe / (double) p.period * speed) + " FE per tick" + (formed ? "\nAny port of the shell feeds it." : "")));
            if (heat >= 0) g.add(new Gauge("°C", heat / 20.0, HOT, "Heat: " + heat * 5 + "%\nToo cold, it stops."));
            if (water >= 0) g.add(new Gauge("H2O", water / 20.0, COLD, "Water: " + fe(water * 200) + " / 4 000 mB\nPipes, a water pump or buckets."));
            Status why = why(p, ins.stream().map(Slot::getItem).toList(), outs.stream().map(Slot::getItem).toList(), run, shell && !formed && t.getBooleanOr("mbNew", false), fe, water, heat);
            String w = why.text;
            int lamp = why.lamp;
            String foot = !shell ? p.hint : formed ? nice ? "Shell complete. Comfortable room: it works even faster." : "Shell complete. In a room between 18 and 26 °C it works even faster." : t.getBooleanOr("mbNew", false) ? "Build its shell first: use the machine to see the plan." : "Works alone. Inside its shell it is twice as fast.";
            double seconds = now > 0 ? (max - now) * p.period / speed / 20.0 / p.gain() : 0;
            return new State(p.title, p.color, now / (double) max, run, w, lamp, g, foot, seconds, speed > 1 ? "speed x" + (speed == 2 ? "2" : "2.5") : "");
        }

        @Override
        void tail(GuiGraphicsExtractor g, int x, int y, int w) {
            double sec = max * p.period / speed() / 20.0 / p.gain();
            String[] l = {p.fe > 0 ? fe((double) p.fe * max / p.gain()) + " FE each" : "No energy", (sec >= 10 ? Math.round(sec) + "" : String.format(Locale.ROOT, "%.1f", sec)) + " s each"};
            for (int i = 0; i < 2; i++) small(g, font, l[i], x, y - i * 9, DIM, 0.75f);
        }
    }

    // ================================================================== le fabricant (nom garde : ShaperRecipeBook le reconnait a son nom)
    static final class ShaperguiScreen extends Panel<AbstractContainerMenu> {
        private final BlockPos at;
        private int step = -1;
        private long moved;
        ShaperguiScreen(AbstractContainerMenu m, Inventory inv, Component title, BlockPos at) { super(m, inv, title, 200, 212); this.at = at; }
        @Override int outFrom() { return 150; }
        @Override Art art() { return Art.PRINT; }
        @Override List<Rec> recipes() { return List.of(); }

        @Override
        State read() {
            Level l = minecraft.level;
            BlockState st = l.getBlockState(at);
            int now = st.getBlock().getStateDefinition().getProperty("shaping") instanceof IntegerProperty q ? st.getValue(q) : 0;
            if (now != step) { if (step >= 0 && now > 0) moved = System.currentTimeMillis(); step = now; }
            boolean run = now > 0 && System.currentTimeMillis() - moved < 700;
            var e = l.getCapability(Capabilities.Energy.BLOCK, at, null);
            long fe = e == null ? 0 : e.getAmountAsLong(), cap = e == null ? 1 : Math.max(1, e.getCapacityAsLong());
            boolean any = !input().isEmpty();
            ItemStack made = made();
            String w = run ? "Shaping" : !any ? "Empty" : made.isEmpty() ? "No such recipe" : fe <= 0 ? "No power" : "Ready";
            return new State("Shaper", 0xFFFF5FA2, now / 100.0, run, w, run ? GOOD : !any ? DIM : fe <= 0 ? BAD : made.isEmpty() ? WARN : GOOD, List.of(new Gauge("FE", fe / (double) cap, 0xFFFF4B4B, fe(fe) + " / " + fe(cap) + " FE")), made.isEmpty() ? "Lay the items out in the grid. The recipe book shows every pattern." : "Makes: " + made.getHoverName().getString() + (made.getCount() > 1 ? " x" + made.getCount() : ""), 0, "");
        }

        private List<String> seen;
        private ItemStack made = ItemStack.EMPTY;
        /** Le resultat de la grille posee, cherche seulement quand elle change. */
        private ItemStack made() {
            List<String> grid = new ArrayList<>();
            for (Slot q : ins) grid.add(BuiltInRegistries.ITEM.getKey(q.getItem().getItem()).toString());
            if (!grid.equals(seen)) { seen = grid; made = ShaperLogic.preview(ins.stream().map(Slot::getItem).toList()); }
            return made;
        }

        @Override
        void scene(GuiGraphicsExtractor g, double cx, double cy, double a, double z) {
            // la grille reste nette ; l'imprimante est a sa droite, sous le bouton des recettes
            Pen q = new Pen(g, leftPos + 149, topPos + 72);
            draw(q, Art.PRINT, s.color, spin, power > 0.05, input(), made());
            q.close();
        }
    }
}
