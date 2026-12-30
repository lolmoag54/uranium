package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.List;

import net.mcreator.uranium.UraniumTechTree.Ing;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Etabli d'armurier (2026-12-26, demande de Paul : « une table pour fabriquer les armes »). Code personnalise verrouille.
 *
 *  - Le bloc est un element MCreator (GunsmithBench) ; ce fichier le reconnait par son nom de registre et ouvre l'ecran.
 *  - RECIPES : toutes les recettes d'armes, munitions, accessoires, materiaux et peintures. Elles ne sont plus a l'etabli vanilla
 *    (anciennes recettes : _archives/removed_recipes_armory). L'arbre technologique lit la meme liste.
 *  - Sans energie. Les ingredients sont pris dans l'inventaire ; le serveur verifie tout (distance, ingredients, technologie).
 * Pour equilibrer : changer les quantites dans RECIPES. « #minecraft:planks » designe une etiquette.
 */
@EventBusSubscriber(modid = UraniumArmory.MODID)
public final class UraniumArmory {
    public static final String MODID = "uranium", BENCH = "gunsmith_bench";

    public enum Group {
        WEAPONS("Weapons", "ak47"), AMMO("Ammo", "ammo_762"), PARTS("Attachments", "marksman_scope"), MATERIALS("Materials", "receiver"), PAINT("Paint kits", "paint_kit_hazard");

        final String title, icon;
        Group(String title, String icon) { this.title = title; this.icon = icon; }
    }

    public record Craft(Group group, String item, int count, List<Ing> in) {}

    public static final List<Craft> RECIPES = new ArrayList<>();

    /** « 2 steel, 1 minecraft:coal » : l'espace de noms du mod est sous-entendu. */
    static void add(Group g, String item, int count, String in) {
        List<Ing> l = new ArrayList<>();
        for (String s : in.split(", ")) { int i = s.indexOf(' '); String id = s.substring(i + 1); l.add(new Ing(id.contains(":") ? id : MODID + ":" + id, Integer.parseInt(s.substring(0, i)))); }
        RECIPES.add(new Craft(g, item, count, List.copyOf(l)));
    }

    static {
        // --- materiaux
        add(Group.MATERIALS, "ordnance_steel", 2, "3 steel, 1 thoriumingot, 1 minecraft:coal");
        add(Group.MATERIALS, "rifled_barrel", 1, "2 ordnance_steel");
        add(Group.MATERIALS, "receiver", 1, "2 ordnance_steel, 1 steel_gear");
        add(Group.MATERIALS, "polymer_furniture", 1, "2 plasticsheet");
        add(Group.MATERIALS, "precision_optics", 1, "2 minecraft:glass, 2 minecraft:copper_ingot, 1 minecraft:quartz");
        // --- armes, par palier
        add(Group.WEAPONS, "pipe_rifle", 1, "4 steel, 3 #minecraft:planks, 2 minecraft:copper_ingot");
        add(Group.WEAPONS, "lead_slinger", 1, "1 receiver, 1 rifled_barrel, 3 #minecraft:planks, 3 minecraft:copper_ingot");
        add(Group.WEAPONS, "ak47", 1, "1 receiver, 1 rifled_barrel, 2 steel_plate, 3 #minecraft:planks");
        add(Group.WEAPONS, "twin_rod", 1, "1 receiver, 2 rifled_barrel, 1 depleteduranium, 2 #minecraft:planks");
        add(Group.WEAPONS, "thorium_coil_gun", 1, "1 receiver, 3 copper_coil, 2 capacitor, 1 thoriumingot, 1 circuit_board");
        add(Group.WEAPONS, "cherenkov_rifle", 1, "1 receiver, 2 rifled_barrel, 1 precision_optics, 1 enricheduranium, 2 #minecraft:planks");
        add(Group.WEAPONS, "glock17", 1, "1 receiver, 1 rifled_barrel, 1 polymer_furniture");
        add(Group.WEAPONS, "shotgun", 1, "1 receiver, 1 rifled_barrel, 2 polymer_furniture");
        add(Group.WEAPONS, "neutron_smg", 1, "1 receiver, 1 rifled_barrel, 2 steel_plate, 1 geigercounter");
        add(Group.WEAPONS, "isotope_pistol", 1, "1 receiver, 1 rifled_barrel, 1 polymer_furniture, 2 enricheduranium");
        add(Group.WEAPONS, "fallout_carbine", 1, "1 ak47, 1 receiver, 1 rifled_barrel, 1 circuit_board");
        add(Group.WEAPONS, "centrifuge_minigun", 1, "1 receiver, 3 rifled_barrel, 1 electric_motor, 1 machine_casing, 1 hydraulic_piston");
        add(Group.WEAPONS, "corium_launcher", 1, "1 receiver, 1 rifled_barrel, 1 heat_sink, 1 hydraulic_piston, 1 machine_casing");
        add(Group.WEAPONS, "half_life_revolver", 1, "1 receiver, 1 rifled_barrel, 1 radiumingot, 1 #minecraft:planks");
        add(Group.WEAPONS, "radium_plasma_pistol", 1, "1 receiver, 1 copper_coil, 1 radiumingot, 1 capacitor, 1 circuit_board");
        add(Group.WEAPONS, "polonium_railgun", 1, "1 receiver, 1 rifled_barrel, 2 copper_coil, 2 poloniumingot, 2 capacitor, 1 motherboard");
        // armes des mini-boss
        add(Group.WEAPONS, "cyclone_lmg", 1, "2 warden_rotor, 1 receiver, 2 rifled_barrel, 1 electric_motor, 1 machine_casing");
        add(Group.WEAPONS, "whisper_carbine", 1, "1 resonant_dosimeter, 1 receiver, 1 rifled_barrel, 1 silencer_9mm, 1 polymer_furniture");
        add(Group.WEAPONS, "prism_rifle", 1, "2 vitrified_lens, 1 receiver, 1 precision_optics, 2 copper_coil, 1 capacitor");
        add(Group.WEAPONS, "slagthrower", 1, "2 crucible_heart, 1 receiver, 1 heat_sink, 1 hydraulic_piston, 2 steel_plate");
        add(Group.WEAPONS, "blight_launcher", 1, "2 matriarch_spore, 1 receiver, 1 rifled_barrel, 1 hydraulic_piston, 2 #minecraft:planks");
        // --- munitions
        add(Group.AMMO, "ammo_9mm", 16, "1 pepitedeplomb, 1 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "ammo_762", 20, "2 pepitedeplomb, 2 minecraft:gunpowder, 2 minecraft:copper_ingot");
        add(Group.AMMO, "ammo_12g", 8, "3 pepitedeplomb, 1 minecraft:paper, 1 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "energy_cell", 16, "4 minecraft:copper_ingot, 4 minecraft:redstone, 1 uraniumpellet");
        add(Group.AMMO, "corium_shell", 4, "1 corium_crust, 2 pepitedeplomb, 1 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "slag_charge", 32, "1 corium_crust, 2 minecraft:coal, 1 minecraft:iron_ingot");
        add(Group.AMMO, "spore_shell", 4, "2 minecraft:red_mushroom, 1 yellowcake, 1 minecraft:gunpowder, 1 minecraft:copper_ingot");
        // --- accessoires
        add(Group.PARTS, "red_dot_sight", 1, "1 precision_optics, 1 polymer_furniture, 1 circuit_board");
        add(Group.PARTS, "marksman_scope", 1, "2 precision_optics, 1 ordnance_steel");
        add(Group.PARTS, "vitrified_optic", 1, "1 vitrified_lens, 1 precision_optics, 1 ordnance_steel");
        add(Group.PARTS, "silencer_9mm", 1, "2 ordnance_steel, 3 #minecraft:wool");
        add(Group.PARTS, "muzzle_brake", 1, "2 ordnance_steel");
        add(Group.PARTS, "long_barrel", 1, "1 rifled_barrel, 1 ordnance_steel");
        add(Group.PARTS, "extended_magazine_9mm", 1, "4 steel_plate, 1 polymer_furniture");
        add(Group.PARTS, "drum_magazine", 1, "5 steel_plate, 1 steel_gear");
        add(Group.PARTS, "skeleton_stock", 1, "3 steel_plate");
        add(Group.PARTS, "heavy_stock", 1, "1 polymer_furniture, 3 lingotdeplomb");
        add(Group.PARTS, "vertical_grip", 1, "1 polymer_furniture");
        add(Group.PARTS, "angled_grip", 1, "1 polymer_furniture, 1 steel_plate");
        add(Group.PARTS, "coolant_module", 1, "1 heat_sink, 2 copper_coil");
        add(Group.PARTS, "isotope_module", 1, "2 uraniumpellet, 1 circuit_board, 1 steel_plate");
        // --- peintures
        add(Group.PAINT, "paint_kit_hazard", 2, "2 minecraft:yellow_dye, 2 minecraft:black_dye, 1 minecraft:iron_ingot");
        add(Group.PAINT, "paint_kit_trinitite", 2, "2 trinitite, 1 minecraft:green_dye, 1 minecraft:iron_ingot");
        add(Group.PAINT, "paint_kit_corium", 2, "2 corium_crust, 1 minecraft:orange_dye, 1 minecraft:iron_ingot");
        add(Group.PAINT, "paint_kit_overgrown", 2, "1 matriarch_spore, 1 minecraft:purple_dye, 1 minecraft:iron_ingot");
        UraniumFirearms.recipes(); // deuxieme serie, a la suite : le numero d'une recette voyage dans le paquet
    }

    static Item item(String id) { return BuiltInRegistries.ITEM.getValue(Identifier.parse(id.contains(":") ? id : MODID + ":" + id)); }

    static boolean matches(ItemStack s, String id) {
        return !s.isEmpty() && (id.startsWith("#") || id.contains(":#") ? s.is(TagKey.create(Registries.ITEM, Identifier.parse(id.substring(id.indexOf('#') + 1)))) : s.is(item(id)));
    }

    static int count(Inventory inv, String id) {
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) if (matches(inv.getItem(i), id)) n += inv.getItem(i).getCount();
        return n;
    }

    /** Combien de fois l'inventaire permet cette recette. */
    static int times(Player p, Craft c) {
        if (p.hasInfiniteMaterials()) return 64;
        int n = 64;
        for (Ing i : c.in) n = Math.min(n, count(p.getInventory(), i.itemId()) / i.count());
        return n;
    }

    static boolean isBench(Level l, BlockPos p) { return BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).equals(Identifier.fromNamespaceAndPath(MODID, BENCH)); }

    static boolean near(Player p) {
        for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-5, -4, -5), p.blockPosition().offset(5, 4, 5))) if (isBench(p.level(), q) && (!(p.level() instanceof net.minecraft.server.level.ServerLevel w) || UraniumWorkshops.free(w, q))) return true;
        return false;
    }

    // ------------------------------------------------------------------ paquets
    /** Serveur vers client : ouvrir l'ecran. */
    public record Open() implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MODID, "gunsmith_open"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.unit(new Open());
        @Override public Type<Open> type() { return TYPE; }
    }

    /** Client vers serveur : fabriquer la recette n° index, times fois au plus. */
    public record Make(int index, int times) implements CustomPacketPayload {
        public static final Type<Make> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MODID, "gunsmith_make"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Make> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Make::index, ByteBufCodecs.VAR_INT, Make::times, Make::new);
        @Override public Type<Make> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("armory1");
        r.playToClient(Open.TYPE, Open.CODEC, (m, c) -> c.enqueueWork(Client::open));
        r.playToServer(Make.TYPE, Make.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p) make(p, m.index, m.times); }));
    }

    /** Priorite basse : le verrou des machines de l'arbre technologique passe avant. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onUse(PlayerInteractEvent.RightClickBlock e) {
        if (e.isCanceled() || e.getHand() != InteractionHand.MAIN_HAND || e.getEntity().isSecondaryUseActive() || !isBench(e.getLevel(), e.getPos())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getEntity() instanceof ServerPlayer p) PacketDistributor.sendToPlayer(p, new Open());
    }

    /** Renvoie le nombre d'exemplaires fabriques. */
    static int make(ServerPlayer p, int index, int times) {
        if (index < 0 || index >= RECIPES.size() || times < 1 || !p.isAlive() || p.isSpectator() || !near(p)) return 0;
        Craft c = RECIPES.get(index);
        ItemStack out = new ItemStack(item(c.item), c.count);
        if (!UraniumTechTree.TechTreeCommon.allowed(p, out)) { p.sendOverlayMessage(Component.literal("Locked: discover the previous technologies first.").withStyle(ChatFormatting.RED)); return 0; }
        int n = Math.min(Math.min(times, 64), times(p, c));
        if (n <= 0) return 0;
        Inventory inv = p.getInventory();
        if (!p.hasInfiniteMaterials()) for (Ing i : c.in) {
            int left = i.count() * n;
            for (int s = 0; s < inv.getContainerSize() && left > 0; s++) if (matches(inv.getItem(s), i.itemId())) { int k = Math.min(left, inv.getItem(s).getCount()); inv.getItem(s).shrink(k); left -= k; }
        }
        for (int total = n * c.count, max = out.getMaxStackSize(); total > 0; total -= max) inv.placeItemBackInInventory(new ItemStack(out.getItem(), Math.min(max, total)));
        UraniumBosses.sound(p.level(), p.position(), "block.smithing_table.use", 0.8f, c.group == Group.AMMO ? 1.4f : 1);
        return n;
    }

    // ------------------------------------------------------------------ ecran
    public static final class Client {
        static void open() { Minecraft.getInstance().setScreen(new Bench()); }

        static final class Bench extends Screen {
            static final int W = 330, H = 204, COLS = 6, CELL = 22, BG = 0xFF161A1F, EDGE = 0xFF3A444E, INNER = 0xFF0F1215, ACCENT = 0xFFE0903A, OK = 0xFF7BE83A, NO = 0xFFE0564A, GREY = 0xFF8A939C, WHITE = 0xFFE8ECEF;
            private static Group group = Group.WEAPONS;
            private static int chosen = 5;
            private static int scroll; // lignes passees
            private static final int LINES = 6;
            private int left, top;

            Bench() { super(Component.literal("Gunsmith Bench")); }

            @Override protected void init() { left = (width - W) / 2; top = (height - H) / 2; }
            @Override public boolean isPauseScreen() { return false; }
            @Override public void tick() { if (!minecraft.player.isAlive() || !near(minecraft.player)) onClose(); }

            /** Toutes les recettes de l'onglet ; shown : celles que la grille montre. */
            private static List<Integer> all() { List<Integer> l = new ArrayList<>(); for (int i = 0; i < RECIPES.size(); i++) if (RECIPES.get(i).group == group) l.add(i); return l; }
            private static int last() { return Math.max(0, (all().size() + COLS - 1) / COLS - LINES); }
            private static List<Integer> shown() { List<Integer> l = all(); scroll = Math.clamp(scroll, 0, last()); return l.subList(Math.min(l.size(), scroll * COLS), Math.min(l.size(), (scroll + LINES) * COLS)); }
            @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { scroll = Math.clamp(scroll - (int) Math.signum(dy), 0, last()); return true; }
            private int tabX(int i) { return left + 8 + i * 27; }
            private int cellX(int i) { return left + 9 + i % COLS * CELL; }
            private int cellY(int i) { return top + 50 + i / COLS * CELL; }
            private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }

            @Override
            public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
                super.extractRenderState(g, mx, my, partial);
                var p = minecraft.player;
                g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF07090B);
                g.fill(left, top, left + W, top + H, BG);
                g.outline(left, top, W, H, EDGE);
                g.fill(left + 1, top + 1, left + W - 1, top + 17, 0xFF20272E);
                g.fill(left + 1, top + 17, left + W - 1, top + 18, ACCENT);
                g.fill(left + 7, top + 6, left + 12, top + 11, ACCENT);
                g.text(font, "GUNSMITH BENCH", left + 17, top + 5, WHITE);
                Component tip = null;
                for (Group t : Group.values()) {
                    int x = tabX(t.ordinal()), y = top + 23;
                    boolean on = t == group, h = in(mx, my, x, y, 24, 22);
                    g.fill(x, y, x + 24, y + 22, on ? 0xFF2C353E : h ? 0xFF252D35 : INNER);
                    g.outline(x, y, 24, 22, on ? ACCENT : EDGE);
                    g.item(new ItemStack(item(t.icon)), x + 4, y + 3);
                    if (h) tip = Component.literal(t.title);
                }
                List<Integer> list = shown();
                for (int k = 0; k < list.size(); k++) {
                    Craft c = RECIPES.get(list.get(k));
                    int x = cellX(k), y = cellY(k);
                    boolean can = times(p, c) > 0, on = list.get(k) == chosen;
                    g.fill(x, y, x + 20, y + 20, in(mx, my, x, y, 20, 20) ? 0xFF2C353E : INNER);
                    g.outline(x, y, 20, 20, on ? ACCENT : can ? 0xFF4E7A35 : EDGE);
                    g.item(new ItemStack(item(c.item)), x + 2, y + 2);
                    if (!can) g.fill(x + 1, y + 1, x + 19, y + 19, 0x70101418);
                    if (in(mx, my, x, y, 20, 20)) tip = new ItemStack(item(c.item)).getHoverName();
                }
                if (last() > 0) { // barre de defilement
                    int bar = LINES * CELL - 2, size = Math.max(10, bar * LINES / (LINES + last())), at = top + 50 + (bar - size) * scroll / last();
                    g.fill(left + 142, top + 50, left + 144, top + 50 + bar, INNER);
                    g.fill(left + 142, at, left + 144, at + size, ACCENT);
                    g.text(font, (scroll * COLS + 1) + "-" + (scroll * COLS + list.size()) + " of " + all().size(), left + 9, top + H - 14, GREY);
                }
                int x = left + 148, y = top + 24, w = W - 156;
                g.fill(x, y, x + w, top + H - 8, INNER);
                g.outline(x, y, w, top + H - 8 - y, EDGE);
                Craft c = RECIPES.get(chosen);
                ItemStack out = new ItemStack(item(c.item));
                g.pose().pushMatrix();
                g.pose().translate(x + 6, y + 6);
                g.pose().scale(2, 2);
                g.item(out, 0, 0);
                g.pose().popMatrix();
                g.textWithWordWrap(font, out.getHoverName(), x + 44, y + 7, w - 48, ACCENT);
                if (c.count > 1) g.text(font, "Makes " + c.count, x + 44, y + 28, GREY);
                String key = out.getItem().getDescriptionId() + ".description_0";
                if (Language.getInstance().has(key)) g.textWithWordWrap(font, Component.translatable(key), x + 6, y + 42, w - 12, GREY);
                int row = y + 66;
                for (Ing i : c.in) {
                    int have = count(p.getInventory(), i.itemId());
                    boolean ok = p.hasInfiniteMaterials() || have >= i.count();
                    ItemStack st = icon(i.itemId());
                    g.item(st, x + 6, row);
                    String n = font.plainSubstrByWidth(i.itemId().contains("#") ? tagName(i.itemId()) : st.getHoverName().getString(), w - 74);
                    g.text(font, n, x + 26, row + 4, WHITE);
                    String q = Math.min(have, 999) + "/" + i.count();
                    g.text(font, q, x + w - 6 - font.width(q), row + 4, ok ? OK : NO);
                    row += 17;
                }
                int can = times(p, c);
                button(g, "Craft", x + 6, 74, can > 0, mx, my);
                button(g, c.group == Group.AMMO || c.group == Group.MATERIALS ? "Craft all" : "Craft 5", x + 86, 74, can > 0, mx, my);
                if (tip != null) g.setTooltipForNextFrame(font, tip, mx, my);
            }

            private void button(GuiGraphicsExtractor g, String s, int x, int w, boolean on, int mx, int my) {
                int y = top + H - 30;
                boolean h = on && in(mx, my, x, y, w, 16);
                g.fill(x, y, x + w, y + 16, h ? 0xFF3A2C1C : 0xFF20272E);
                g.outline(x, y, w, 16, on ? ACCENT : EDGE);
                g.centeredText(font, s, x + w / 2, y + 4, on ? WHITE : GREY);
            }

            static String tagName(String id) { return id.endsWith("planks") ? "Any planks" : id.endsWith("wool") ? "Any wool" : id; }
            static ItemStack icon(String id) { return new ItemStack(id.endsWith("#minecraft:planks") ? net.minecraft.world.item.Items.OAK_PLANKS : id.endsWith("#minecraft:wool") ? net.minecraft.world.level.block.Blocks.WHITE_WOOL.asItem() : item(id)); }

            @Override
            public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
                double mx = e.x(), my = e.y();
                if (e.button() == 0) {
                    for (Group t : Group.values()) if (in(mx, my, tabX(t.ordinal()), top + 23, 24, 22)) { group = t; scroll = 0; chosen = shown().getFirst(); click(); return true; }
                    List<Integer> list = shown();
                    for (int k = 0; k < list.size(); k++) if (in(mx, my, cellX(k), cellY(k), 20, 20)) { chosen = list.get(k); click(); if (twice) ClientPacketDistributor.sendToServer(new Make(chosen, 1)); return true; }
                    int x = left + 148, y = top + H - 30;
                    boolean bulk = RECIPES.get(chosen).group == Group.AMMO || RECIPES.get(chosen).group == Group.MATERIALS;
                    if (in(mx, my, x + 6, y, 74, 16)) { ClientPacketDistributor.sendToServer(new Make(chosen, 1)); click(); return true; }
                    if (in(mx, my, x + 86, y, 74, 16)) { ClientPacketDistributor.sendToServer(new Make(chosen, bulk ? 64 : 5)); click(); return true; }
                }
                return super.mouseClicked(e, twice);
            }

            private void click() { minecraft.player.playSound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.25f, 1); }

            @Override
            public boolean keyPressed(net.minecraft.client.input.KeyEvent e) {
                if (minecraft.options.keyInventory.matches(e)) { onClose(); return true; }
                return super.keyPressed(e);
            }
        }
    }

    private UraniumArmory() {}
}
