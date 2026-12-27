package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.lwjgl.glfw.GLFW;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Reliques portees (2026-12-27, demande de Paul : des emplacements a part, facon Curios, sans dependance). Code personnalise verrouille ; objets : tools/atelier/emplacements.js.
 *
 * Neuf emplacements : un par boss, deux pour les mini-boss. Une relique n'agit que la, jamais depuis l'inventaire, et les effets de toutes s'additionnent.
 * Rangees dans une donnee du joueur (WORN) : enregistree avec lui, envoyee au client, gardee a la mort. Rien ne tombe, donc rien ne peut etre double ni perdu.
 * Pour equilibrer ou ajouter une relique : la liste ALL, rien d'autre (et son objet). Les effets particuliers sont plus bas, reconnus par wears().
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumRelics {
    /** Emplacements, dans l'ordre des boss. */
    enum Place { DONAR("Donar", UraniumVfx.THORIUM), VAELKOR("Vaelkor", UraniumVfx.URANIUM), ORLOGAR("Orlogar", UraniumVfx.RADIUM), VESPER("Vesper", UraniumVfx.POLONIUM), RUFUS("Rufus", UraniumVfx.PLUTONIUM), URIEL("Uriel", 0xFFE27A), YLEM("Ylem", 0xD8C4FF), MINI("Mini-boss", UraniumVfx.STEEL);
        final String title; final int color;
        Place(String title, int color) { this.title = title; this.color = color; }
    }
    static final int SLOTS = 9;
    static Place place(int slot) { return slot < 7 ? Place.values()[slot] : Place.MINI; }

    /**
     * damage : degats infliges ; ranged : armes a feu et projectiles seulement ; resist : degats recus en moins ; speed : vitesse ; health : points de vie (2 = un coeur).
     * Parts de 1 : 0.12 = 12 %. text : effets particuliers, ecrits dans l'infobulle.
     */
    record Relic(String id, Place place, double damage, double ranged, double resist, double speed, double health, String... text) {}
    static final Map<String, Relic> ALL = new LinkedHashMap<>();
    private static void add(String id, Place p, double damage, double ranged, double resist, double speed, double health, String... text) { ALL.put(id, new Relic(id, p, damage, ranged, resist, speed, health, text)); }
    static {
        add("storm_band", Place.DONAR, 0, 0, 0, 0.08, 0, "Melee hits arc to 3 nearby monsters (6 damage, every 1.5 s)");
        add("vaelkor_visor", Place.VAELKOR, 0, 0, 0.12, 0, 0, "Fire and lava do not hurt you");
        add("stopped_watch", Place.ORLOGAR, 0, 0, 0, 0, 0, "Undoes your death, 4 seconds back, once every 5 minutes");
        add("antidote_charm", Place.VESPER, 0, 0, 0, 0, 0, "No poison, no wither, and radiation slowly leaves you");
        add("critical_dial", Place.RUFUS, 0, 0, 0, 0, 0, "Up to +30% damage as your health drops");
        add("seraph_feather", Place.URIEL, 0, 0, 0, 0, 0, "No fall damage. Half a heart per second when unhurt for 6 s");
        add("first_ember", Place.YLEM, 0.10, 0, 0, 0, 10, "The percentages of your other relics count half as much again");
        add("warden_rotor", Place.MINI, 0, 0, 0, 0.12, 0);
        add("resonant_dosimeter", Place.MINI, 0, 0, 0, 0, 0, "While you sneak: every creature within 24 blocks glows");
        add("vitrified_lens", Place.MINI, 0, 0.12, 0, 0, 0);
        add("crucible_heart", Place.MINI, 0, 0, 0.05, 0, 0, "Whoever hits you in melee burns for 4 s");
        add("matriarch_spore", Place.MINI, 0, 0, 0, 0, 4, "Your hits poison for 4 s (not bosses)");
    }
    static final double EMBER = 1.5, DIAL = 0.30, RESIST_MAX = 0.5;

    // ================================================================== rangement
    private static List<ItemStack> empty() { List<ItemStack> l = new ArrayList<>(); for (int i = 0; i < SLOTS; i++) l.add(ItemStack.EMPTY); return l; }
    /** Toujours SLOTS cases, meme si la sauvegarde vient d'une version qui en avait moins. */
    private static List<ItemStack> fit(List<ItemStack> in) { List<ItemStack> l = empty(); for (int i = 0; i < Math.min(SLOTS, in.size()); i++) l.set(i, in.get(i)); return l; }

    static final AttachmentType<List<ItemStack>> WORN = AttachmentType.<List<ItemStack>>builder(() -> empty()).serialize(ItemStack.OPTIONAL_CODEC.listOf().<List<ItemStack>>xmap(UraniumRelics::fit, x -> x).fieldOf("worn"))
            .copyOnDeath().sync((holder, to) -> holder == to, ItemStack.OPTIONAL_LIST_STREAM_CODEC.map(UraniumRelics::fit, x -> x)).build();

    static Relic of(ItemStack s) {
        if (s.isEmpty()) return null;
        var k = BuiltInRegistries.ITEM.getKey(s.getItem());
        return k.getNamespace().equals(UraniumBosses.MODID) ? ALL.get(k.getPath()) : null;
    }

    static ItemStack worn(Player p, String id) { for (ItemStack s : p.getData(WORN)) if (UraniumBosses.holds(s, id)) return s; return ItemStack.EMPTY; }
    static boolean wears(Player p, String id) { return !worn(p, id).isEmpty(); }

    /** Une relique va dans sa case, une seule fois ; deux reliques de mini-boss differentes vont ensemble. */
    static boolean fits(List<ItemStack> worn, int slot, ItemStack s) {
        Relic r = of(s);
        if (r == null || r.place != place(slot)) return false;
        for (int i = 0; i < worn.size(); i++) if (i != slot && UraniumBosses.holds(worn.get(i), r.id)) return false;
        return true;
    }

    private static void save(ServerPlayer p, List<ItemStack> l) { p.setData(WORN, l); apply(p); }

    /** Les bonus chiffres : somme de tout ce qui est porte. */
    record Sum(double damage, double ranged, double resist, double speed, double health) {}
    static Sum sum(Player p) {
        double d = 0, r = 0, x = 0, v = 0, h = 0, k = wears(p, "first_ember") ? EMBER : 1;
        for (ItemStack s : p.getData(WORN)) {
            Relic q = of(s);
            if (q == null) continue;
            double m = q.place == Place.YLEM ? 1 : k;
            d += q.damage * m; r += q.ranged * m; x += q.resist * m; v += q.speed * m;
            h += q.health; // les coeurs ne sont pas des pourcentages : la braise n'y touche pas
        }
        return new Sum(d, r, Math.min(RESIST_MAX, x), v, h);
    }

    // ================================================================== effets
    private static void attribute(ServerPlayer p, Holder<Attribute> a, String name, double v, AttributeModifier.Operation op) {
        AttributeInstance i = p.getAttribute(a);
        if (i == null) return;
        var id = UraniumReactor.id("relic_" + name);
        if (v == 0) i.removeModifier(id); else i.addOrUpdateTransientModifier(new AttributeModifier(id, v, op));
    }

    static void apply(ServerPlayer p) {
        Sum s = sum(p);
        attribute(p, Attributes.MOVEMENT_SPEED, "speed", s.speed, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        attribute(p, Attributes.MAX_HEALTH, "health", s.health, AttributeModifier.Operation.ADD_VALUE);
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
    }

    private static final String HURT_AT = "uraniumRelicHurt", ARC_AT = "uraniumRelicArc";

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        apply(p); // aussi apres une mort, un retour ou un changement de monde
        if (p.isAlive() && p.getHealth() < p.getMaxHealth() && p.level().getGameTime() - p.getPersistentData().getLongOr(HURT_AT, 0) > 120 && wears(p, "seraph_feather")) {
            p.heal(1);
            UraniumVfx.play(p.level(), UraniumVfx.EMBERS, p.position().add(0, 1, 0), Vec3.ZERO, 0.4, Place.URIEL.color);
        }
        if (p.isOnFire() && wears(p, "vaelkor_visor")) p.clearFire();
    }

    /** Priorite haute : le plafond de degats des boss (UraniumBosses.onIncoming) passe apres, et garde le dernier mot. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            if (e.getSource().is(DamageTypeTags.IS_FIRE) && wears(p, "vaelkor_visor")) { e.setCanceled(true); return; }
            if (!e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) e.setAmount(e.getAmount() * (float) (1 - sum(p).resist));
        }
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || p == e.getEntity()) return;
        Sum s = sum(p);
        boolean far = UraniumGuns.shooting() || !e.getSource().isDirect();
        double k = 1 + s.damage + (far ? s.ranged : 0);
        if (wears(p, "critical_dial")) k += DIAL * (1 - p.getHealth() / p.getMaxHealth()) * (wears(p, "first_ember") ? EMBER : 1);
        e.setAmount(e.getAmount() * (float) k);
    }

    private static boolean arcing;

    @SubscribeEvent
    public static void onHurt(LivingDamageEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            p.getPersistentData().putLong(HURT_AT, p.level().getGameTime());
            if (e.getSource().isDirect() && e.getSource().getEntity() instanceof LivingEntity foe && foe != p && wears(p, "crucible_heart")) foe.igniteForSeconds(4);
        }
        if (arcing || !(e.getSource().getEntity() instanceof ServerPlayer p) || p == e.getEntity() || !(e.getEntity().level() instanceof ServerLevel l)) return;
        LivingEntity x = e.getEntity();
        if (!UraniumBosses.isBoss(x) && wears(p, "matriarch_spore")) x.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0), p);
        if (UraniumGuns.shooting() || !e.getSource().isDirect() || !wears(p, "storm_band") || l.getGameTime() < p.getPersistentData().getLongOr(ARC_AT, 0)) return;
        p.getPersistentData().putLong(ARC_AT, l.getGameTime() + 30);
        Vec3 c = x.position().add(0, x.getBbHeight() * 0.6, 0);
        arcing = true; // un arc ne doit pas en lancer un autre
        try {
            l.getEntitiesOfClass(LivingEntity.class, x.getBoundingBox().inflate(6), y -> y != x && y != p && y instanceof Enemy && y.isAlive()).stream().sorted(Comparator.comparingDouble(y -> y.distanceToSqr(x))).limit(3).forEach(y -> {
                UraniumBosses.bolt(l, c, y.position().add(0, y.getBbHeight() * 0.6, 0), 7, UraniumVfx.THORIUM);
                UraniumGuns.hit(l, p, y, 6);
            });
        } finally { arcing = false; }
    }

    @SubscribeEvent
    public static void onFall(LivingFallEvent e) { if (e.getEntity() instanceof ServerPlayer p && wears(p, "seraph_feather")) e.setCanceled(true); }

    // ================================================================== obtention
    /** La relique d'un boss vaincu : une par joueur, seulement s'il ne l'a pas deja. */
    static void award(ServerPlayer p, String boss) {
        Relic r = ALL.values().stream().filter(x -> x.place != Place.MINI && x.place.title.equalsIgnoreCase(boss)).findFirst().orElse(null);
        if (r == null || p.isSpectator() || wears(p, r.id) || p.getInventory().contains(s -> UraniumBosses.holds(s, r.id))) return;
        ItemStack s = new ItemStack(UraniumBosses.item(r.id));
        p.sendSystemMessage(Component.literal("Relic of " + r.place.title + ": ").withStyle(ChatFormatting.GOLD).append(s.getHoverName().copy().withStyle(ChatFormatting.LIGHT_PURPLE)).append(Component.literal(". Right click to wear it.").withStyle(ChatFormatting.GRAY)));
        if (!p.getInventory().add(s)) p.drop(s, false);
    }

    /** Clic droit : la relique va dans sa case si elle est libre. */
    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickItem e) {
        if (of(e.getItemStack()) == null) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        List<ItemStack> l = new ArrayList<>(p.getData(WORN));
        for (int i = 0; i < SLOTS; i++) if (l.get(i).isEmpty() && fits(l, i, e.getItemStack())) {
            l.set(i, e.getItemStack().split(1));
            save(p, l);
            feedback(p, place(i));
            return;
        }
        open(p);
    }

    private static void feedback(ServerPlayer p, Place at) {
        UraniumBosses.sound(p.level(), p.position(), "item.armor.equip_netherite", 1, 1.2f);
        UraniumBosses.sound(p.level(), p.position(), "block.amethyst_block.chime", 0.8f, 0.9f);
        UraniumVfx.play(p.level(), UraniumVfx.FLARE, p.position().add(0, 1.1, 0), Vec3.ZERO, 1.4, at.color);
    }

    // ================================================================== interface
    static MenuType<Menu> MENU;

    public record Open() implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(UraniumReactor.id("relics_open"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = StreamCodec.unit(new Open());
        @Override public Type<Open> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) { e.registrar("relics1").playToServer(Open.TYPE, Open.CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp && sp.isAlive() && !sp.isSpectator()) open(sp); })); }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, h -> h.register(UraniumReactor.id("worn_relics"), WORN));
        e.register(Registries.MENU, h -> h.register(UraniumReactor.id("relics"), MENU = IMenuTypeExtension.create((id, inv, buf) -> new Menu(id, inv))));
    }

    static void open(ServerPlayer p) { p.openMenu(new SimpleMenuProvider((id, inv, who) -> new Menu(id, inv), Component.literal("Relics"))); }

    public static final class Menu extends AbstractContainerMenu {
        static final int W = 214, H = 210, INV_X = 26, INV_Y = 128;
        private final SimpleContainer box = new SimpleContainer(SLOTS) { @Override public int getMaxStackSize() { return 1; } };
        private final Player who;
        private boolean loading = true;

        static int x(int i) { return i < 7 ? 14 + i * 28 : 14 + (i - 7) * 28; }
        static int y(int i) { return i < 7 ? 28 : 70; }

        Menu(int id, Inventory inv) {
            super(MENU, id);
            who = inv.player;
            List<ItemStack> l = who.getData(WORN);
            for (int i = 0; i < SLOTS; i++) box.setItem(i, l.get(i).copy());
            for (int i = 0; i < SLOTS; i++) {
                int slot = i;
                addSlot(new Slot(box, i, x(i), y(i)) {
                    @Override public boolean mayPlace(ItemStack s) { return fits(box.getItems(), slot, s); }
                    @Override public int getMaxStackSize() { return 1; }
                    @Override public void setByPlayer(ItemStack now, ItemStack old) { super.setByPlayer(now, old); if (!now.isEmpty() && who instanceof ServerPlayer p) feedback(p, place(slot)); }
                    @Override public void setChanged() { super.setChanged(); store(); }
                });
            }
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, INV_X + c * 18, INV_Y + r * 18));
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, INV_X + c * 18, INV_Y + 58));
            loading = false;
        }

        /** Tout changement est range tout de suite : fermer le jeu au milieu ne perd rien. */
        private void store() { if (!loading && who instanceof ServerPlayer p) { List<ItemStack> l = empty(); for (int i = 0; i < SLOTS; i++) l.set(i, box.getItem(i).copy()); save(p, l); } }

        @Override public boolean stillValid(Player p) { return p.isAlive(); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            Slot s = slots.get(index);
            if (!s.hasItem()) return ItemStack.EMPTY;
            ItemStack now = s.getItem(), old = now.copy();
            if (index < SLOTS ? !moveItemStackTo(now, SLOTS, slots.size(), true) : !moveItemStackTo(now, 0, SLOTS, false)) return ItemStack.EMPTY;
            if (now.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged();
            store();
            return old;
        }
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static final KeyMapping KEY = new KeyMapping("Relics", GLFW.GLFW_KEY_H, KeyMapping.Category.INVENTORY);
        private static Button button;
        private static net.minecraft.client.gui.screens.Screen owner;

        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent e) { e.register(KEY); }

        @SubscribeEvent
        public static void screens(RegisterMenuScreensEvent e) { e.register(MENU, Panel::new); }

        static void ask() { ClientPacketDistributor.sendToServer(new Open()); }

        @SubscribeEvent
        public static void inScreen(ScreenEvent.KeyPressed.Post e) { if ((e.getScreen() instanceof InventoryScreen || e.getScreen() instanceof CreativeModeInventoryScreen) && KEY.matches(e.getKeyEvent())) { ask(); e.setCanceled(true); } }

        /** Bouton a cote de celui de l'arbre technologique, qui suit le livre de recettes. */
        private static int[] spot(net.minecraft.client.gui.screens.Screen s) { int[] a = UraniumTechTree.TechTreeClient.anchor(s); return s instanceof CreativeModeInventoryScreen ? new int[]{a[0], a[1] + 23} : new int[]{a[0] + 22, a[1]}; }

        @SubscribeEvent
        public static void init(ScreenEvent.Init.Post e) {
            Screen s = e.getScreen();
            if (!(s instanceof InventoryScreen) && !(s instanceof CreativeModeInventoryScreen)) return;
            int[] p = spot(s);
            button = Button.builder(Component.literal("§d\u2726"), b -> ask()).bounds(p[0], p[1], 20, 20).tooltip(Tooltip.create(Component.literal("Relics (").append(KEY.getTranslatedKeyMessage()).append(")"))).build();
            owner = s;
            e.addListener(button);
        }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft m = Minecraft.getInstance();
            while (KEY.consumeClick()) if (m.screen == null && m.player != null) ask();
            if (button == null) return;
            if (m.screen != owner) { button = null; owner = null; return; }
            int[] p = spot(owner);
            button.setPosition(p[0], p[1]);
        }

        static String percent(double v) { return "+" + Math.round(v * 100) + "%"; }

        /** Ce que donne une relique, en lignes courtes. */
        static List<String> lines(Relic r) {
            List<String> o = new ArrayList<>();
            if (r.damage > 0) o.add(percent(r.damage) + " damage");
            if (r.ranged > 0) o.add(percent(r.ranged) + " damage with guns and projectiles");
            if (r.resist > 0) o.add(Math.round(r.resist * 100) + "% less damage taken");
            if (r.speed > 0) o.add(percent(r.speed) + " speed");
            if (r.health > 0) o.add("+" + String.format(Locale.ROOT, "%.0f", r.health / 2) + " hearts");
            o.addAll(List.of(r.text));
            return o;
        }

        @SubscribeEvent
        public static void tooltip(ItemTooltipEvent e) {
            Relic r = of(e.getItemStack());
            if (r == null) return;
            boolean on = e.getEntity() != null && wears(e.getEntity(), r.id);
            List<Component> t = e.getToolTip();
            t.add(Component.literal("Relic: " + r.place.title + " slot" + (on ? " (worn)" : "")).withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GOLD));
            for (String s : lines(r)) t.add(Component.literal(" " + s).withStyle(ChatFormatting.BLUE));
            t.add(Component.literal("Right click to wear. Adds up with your other relics. [").append(KEY.getTranslatedKeyMessage()).append("]").withStyle(ChatFormatting.DARK_GRAY));
        }

        static final class Panel extends AbstractContainerScreen<Menu> {
            Panel(Menu m, Inventory inv, Component title) { super(m, inv, title, Menu.W, Menu.H); }

            private static void frame(GuiGraphicsExtractor g, int x, int y, int c, int in) { g.fill(x - 1, y - 1, x + 17, y + 17, c); g.fill(x, y, x + 16, y + 16, in); }

            @Override
            public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partial) {
                super.extractBackground(g, mx, my, partial);
                int x = leftPos, y = topPos;
                g.fill(x, y, x + Menu.W, y + Menu.H, 0xFF566877);
                g.fill(x + 1, y + 1, x + Menu.W - 1, y + Menu.H - 1, 0xFF10151A);
                g.fill(x + 1, y + 1, x + Menu.W - 1, y + 16, 0xFF1A2229);
                g.fill(x + 1, y + 16, x + Menu.W - 1, y + 17, 0xFFB58CFF);
                g.fill(x + 8, y + Menu.INV_Y - 8, x + Menu.W - 8, y + Menu.INV_Y - 7, 0xFF2B343E);
                for (int i = 0; i < SLOTS; i++) {
                    boolean full = !menu.box.getItem(i).isEmpty();
                    int c = 0xFF000000 | place(i).color, sx = x + Menu.x(i), sy = y + Menu.y(i);
                    if (full) g.fill(sx - 3, sy - 3, sx + 19, sy + 19, c & 0x50FFFFFF);
                    frame(g, sx, sy, full ? c : c & 0x90FFFFFF, 0xFF0B0E12);
                    if (full || i >= 7) continue;
                    Relic r = null;
                    for (Relic q : ALL.values()) if (q.place == place(i)) r = q;
                    if (r != null) { g.item(new ItemStack(UraniumBosses.item(r.id)), sx, sy); g.nextStratum(); g.fill(sx, sy, sx + 16, sy + 16, 0xC80B0E12); } // silhouette de ce qui va la
                }
                for (int i = SLOTS; i < menu.slots.size(); i++) frame(g, x + menu.slots.get(i).x, y + menu.slots.get(i).y, 0xFF2B343E, 0xFF161C21);
            }

            private void small(GuiGraphicsExtractor g, String s, float x, float y, float k, int c) { g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(k, k); g.text(font, s, 0, 0, c, false); g.pose().popMatrix(); }

            @Override
            protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
                g.text(font, "Relics", 8, 5, 0xFFE8EDF1, false);
                int n = 0;
                for (int i = 0; i < SLOTS; i++) if (!menu.box.getItem(i).isEmpty()) n++;
                String c = n + " of " + SLOTS + " worn";
                g.text(font, c, Menu.W - 8 - font.width(c), 5, 0xFF8A939C, false);
                for (int i = 0; i < 7; i++) { String t = place(i).title; small(g, t, Menu.x(i) + 8 - font.width(t) * 0.35f, Menu.y(i) + 20, 0.7f, 0xFF000000 | place(i).color); }
                small(g, "Mini-bosses", Menu.x(7), Menu.y(7) + 20, 0.7f, 0xFF000000 | Place.MINI.color);
                Sum s = sum(minecraft.player);
                List<String> l = new ArrayList<>();
                if (s.damage > 0) l.add(percent(s.damage) + " damage");
                if (s.ranged > 0) l.add(percent(s.ranged) + " with guns");
                if (s.resist > 0) l.add(Math.round(s.resist * 100) + "% less damage taken");
                if (s.speed > 0) l.add(percent(s.speed) + " speed");
                if (s.health > 0) l.add("+" + Math.round(s.health / 2) + " hearts");
                for (ItemStack q : menu.box.getItems()) { Relic r = of(q); if (r != null) for (String t : r.text) l.add(t); }
                if (l.isEmpty()) l.add("Bosses leave relics. Wear them here: their effects add up.");
                float y = 62;
                for (String t : l) for (var line : font.split(Component.literal(t), 168)) { if (y > 112) return; g.pose().pushMatrix(); g.pose().translate(76, y); g.pose().scale(0.75f, 0.75f); g.text(font, line, 0, 0, 0xFFC9D3DA, false); g.pose().popMatrix(); y += 7.5f; }
            }

            @Override
            public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
                super.extractRenderState(g, mx, my, partial);
                for (int i = 0; i < SLOTS; i++) if (menu.box.getItem(i).isEmpty() && mx >= leftPos + Menu.x(i) && mx < leftPos + Menu.x(i) + 16 && my >= topPos + Menu.y(i) && my < topPos + Menu.y(i) + 16)
                    g.setTooltipForNextFrame(font, Component.literal(i < 7 ? "Relic of " + place(i).title : "Relic of a mini-boss"), mx, my);
            }
        }
    }

    private UraniumRelics() {}
}
