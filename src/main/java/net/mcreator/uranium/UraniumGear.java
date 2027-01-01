package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.minecraft.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import org.jspecify.annotations.Nullable;

/**
 * Equipement de tous les jours (2027-01-01) : un sac a dos par metal, avec sa taille et sa capacite ; un marteau de mine par metal, coule a la fonderie (UraniumCasting) ; foreuse et aimant electriques.
 * Enregistres ici et pas par MCreator ; noms et infobulles ecrits ici. Images, modeles, recettes et arbre : tools/atelier/equipement.js ; marteaux et foreuse en volume : tools/atelier/outils_fins.js.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumGear {
    private UraniumGear() {}

    static final String DRILL = "electric_drill", MAGNET = "electric_magnet", HAMMER = UraniumCasting.HAMMER;
    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    // ================================================================== donnees portees par l'objet
    private static boolean flag(ItemStack s, String k) { CustomData d = s.get(DataComponents.CUSTOM_DATA); return d != null && d.copyTag().getBooleanOr(k, false); }
    private static void flag(ItemStack s, String k, boolean v) { CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { if (v) t.putBoolean(k, true); else t.remove(k); }); }
    private static final String OFF = "gearOff", SINGLE = "digSingle";

    static int energy(ItemStack s) { CustomData d = s.get(DataComponents.CUSTOM_DATA); return d == null ? 0 : d.copyTag().getIntOr("fe", 0); }
    static void energy(ItemStack s, int v) { CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putInt("fe", Mth.clamp(v, 0, capacity(s)))); }
    /** Ce que l'objet peut garder ; 0 : il n'est pas electrique. */
    static int capacity(ItemStack s) { return s.getItem() instanceof Electric e ? e.capacity : UraniumBosses.holds(s, "plutonium_shield") || UraniumBosses.holds(s, "plutonium_tower_shield") ? UraniumArsenal.FE_MAX : 0; }

    // ================================================================== sacs a dos
    enum Pack {
        LEAD("Lead", 2, 0xFF8C96A3, "Shielding", "Nothing inside irradiates you. The other packs let half of it through."),
        BISMUTH("Bismuth", 2, 0xFFE08AC8, "Collector", "What you pick up goes inside, if there is already some of it there."),
        STEEL("Steel", 3, 0xFFB4BEC8, "Restock", "Keeps the stacks of your hotbar full with what is inside."),
        THORIUM("Thorium", 3, 0xFF4DA3FF, "Smelter", "Smelts the ores inside, one every two seconds, with its decay heat."),
        URANIUM("Uranium", 4, 0xFF7BE83A, "Charger", "Charges what is electric in your inventory: 40 FE per tick."),
        RADIUM("Radium", 4, 0xFF9DF7C8, "Glow", "You see in the dark while you carry it."),
        POLONIUM("Polonium", 5, 0xFFFFC25A, "Compactor", "Presses nuggets into ingots and ingots into blocks."),
        PLUTONIUM("Plutonium", 6, 0xFFFF5A3C, "Vault", "Stays with you when you die. Fire and lava cannot burn it.");

        final String title, mode, text;
        final int rows, color;
        Pack(String title, int rows, int color, String mode, String text) { this.title = title; this.rows = rows; this.color = color; this.mode = mode; this.text = text; }
        String id() { return name().toLowerCase(java.util.Locale.ROOT) + "_backpack"; }
        int size() { return rows * 9; }
    }

    static NonNullList<ItemStack> load(ItemStack s, Pack p) { NonNullList<ItemStack> l = NonNullList.withSize(p.size(), ItemStack.EMPTY); s.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(l); return l; }
    static void save(ItemStack s, List<ItemStack> l) { s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(l)); }

    /** Range un objet dans la liste, sur les piles deja commencees d'abord. Rend ce qui n'est pas entre. */
    static ItemStack insert(List<ItemStack> l, ItemStack in) {
        ItemStack rest = in.copy();
        for (ItemStack o : l) if (!rest.isEmpty() && !o.isEmpty() && ItemStack.isSameItemSameComponents(o, rest)) { int n = Math.min(rest.getCount(), o.getMaxStackSize() - o.getCount()); if (n > 0) { o.grow(n); rest.shrink(n); } }
        for (int i = 0; i < l.size() && !rest.isEmpty(); i++) if (l.get(i).isEmpty()) l.set(i, rest.split(rest.getMaxStackSize()));
        return rest;
    }

    static final class Bag extends UraniumGiants.Thing {
        final Pack pack;
        Bag(Properties q, Pack p) { super(q, p.title + " Backpack", p.size() + " slots. Open it from any slot with its key, or by using it."); pack = p; }

        @Override public boolean canFitInsideContainerItems() { return false; }
        @Override public void onDestroyed(ItemEntity e) { ItemStack s = e.getItem(); ItemUtils.onContainerDestroyed(e, load(s, pack).stream().filter(x -> !x.isEmpty())); s.remove(DataComponents.CONTAINER); }

        @Override
        public InteractionResult use(Level l, Player who, InteractionHand hand) {
            if (who instanceof ServerPlayer p) open(p, hand == InteractionHand.OFF_HAND ? Inventory.SLOT_OFFHAND : p.getInventory().getSelectedSlot());
            return InteractionResult.SUCCESS;
        }

        @Override
        public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
            super.appendHoverText(s, c, d, out, f);
            out.accept(Component.literal(pack.mode + ": ").withColor(pack.color).append(Component.literal(pack.text).withStyle(ChatFormatting.GRAY)));
            if (flag(s, OFF)) out.accept(Component.literal("Switched off").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    static void open(ServerPlayer p, int at) {
        ItemStack s = p.getInventory().getItem(at);
        if (!(s.getItem() instanceof Bag b) || !p.isAlive() || p.isSpectator()) return;
        p.openMenu(new SimpleMenuProvider((id, inv, who) -> new Menu(id, inv, at, b.pack), s.getHoverName()), buf -> { buf.writeVarInt(at); buf.writeVarInt(b.pack.ordinal()); });
        UraniumBosses.sound(p.level(), p.position(), "item.armor.equip_leather", 0.8f, 0.9f);
    }

    static MenuType<Menu> MENU;

    public static final class Menu extends AbstractContainerMenu {
        static final int TOGGLE = 0, SORT = 1;
        final Pack pack;
        private final Player who;
        private final int at;
        private final ItemStack stack;
        private final DataSlot on = DataSlot.standalone();
        private boolean loading = true;
        private final SimpleContainer box;

        Menu(int id, Inventory inv, int at, Pack pack) {
            super(MENU, id);
            this.pack = pack;
            this.at = at;
            who = inv.player;
            stack = inv.getItem(at);
            box = new SimpleContainer(pack.size()) { @Override public void setChanged() { super.setChanged(); store(); } };
            if (!who.level().isClientSide()) { List<ItemStack> l = load(stack, pack); for (int i = 0; i < l.size(); i++) box.setItem(i, l.get(i)); }
            for (int i = 0; i < pack.size(); i++) addSlot(new Slot(box, i, 8 + i % 9 * 18, 20 + i / 9 * 18) { @Override public boolean mayPlace(ItemStack s) { return s.getItem().canFitInsideContainerItems(); } });
            int y = bagTop(pack);
            for (int i = 0; i < 36; i++) {
                int k = i < 27 ? i + 9 : i - 27;
                // le sac ouvert ne quitte pas sa case : son contenu serait ecrit sur un objet parti ailleurs
                addSlot(new Slot(inv, k, 8 + i % 9 * 18, i < 27 ? y + i / 9 * 18 : y + 58) { @Override public boolean mayPickup(Player p) { return k != at; } });
            }
            on.set(flag(stack, OFF) ? 0 : 1);
            addDataSlot(on);
            loading = false;
        }

        static int bagTop(Pack p) { return 20 + p.rows * 18 + 14; }
        boolean active() { return on.get() == 1; }
        List<ItemStack> content() { return box.getItems(); }
        private boolean mine() { return who.getInventory().getItem(at) == stack; }
        private void store() { if (!loading && !who.level().isClientSide() && mine()) save(stack, box.getItems()); }

        @Override public boolean stillValid(Player p) { return p.isAlive() && (p.level().isClientSide() || mine() && stack.getItem() instanceof Bag); }

        /** Les touches 1 a 9 et F echangent une case de la barre sans demander a cette case : celle du sac est refusee ici. */
        @Override public void clicked(int slot, int button, ContainerInput input, Player p) { if (input != ContainerInput.SWAP || button != at) super.clicked(slot, button, input, p); }

        @Override
        public boolean clickMenuButton(Player p, int id) {
            if (id == TOGGLE) { flag(stack, OFF, active()); on.set(active() ? 0 : 1); return true; }
            if (id == SORT) { UraniumComfort.sort(slots.subList(0, pack.size()), p); return true; }
            return false;
        }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            Slot s = slots.get(index);
            if (!s.hasItem() || !s.mayPickup(p)) return ItemStack.EMPTY;
            ItemStack now = s.getItem(), old = now.copy();
            if (index < pack.size() ? !moveItemStackTo(now, pack.size(), slots.size(), true) : !moveItemStackTo(now, 0, pack.size(), false)) return ItemStack.EMPTY;
            if (now.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged();
            return old;
        }
    }

    /** Rayonnement du contenu d'un sac : tout est arrete par le plomb, a moitie par les autres. */
    static double leak(ItemStack s) {
        if (!(s.getItem() instanceof Bag b) || b.pack == Pack.LEAD && !flag(s, OFF)) return 0;
        double r = 0;
        for (ItemStack x : load(s, b.pack)) { Double w = x.isEmpty() ? null : UraniumRadiation.SOURCES.get(UraniumRadiation.modPath(x)); if (w != null) r += w * Math.sqrt(x.getCount()); }
        return r / 2;
    }

    private static @Nullable ItemStack active(ServerPlayer p, Pack want) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) { ItemStack s = p.getInventory().getItem(i); if (s.getItem() instanceof Bag b && b.pack == want && !flag(s, OFF) && !(p.containerMenu instanceof Menu m && m.stack == s)) return s; }
        return null;
    }

    /** Un seul sac de chaque metal travaille a la fois, et jamais pendant qu'il est ouvert. */
    private static void work(ServerPlayer p) {
        ServerLevel l = p.level();
        ItemStack s;
        if ((s = active(p, Pack.STEEL)) != null) restock(p, s);
        if ((s = active(p, Pack.URANIUM)) != null) {
            int left = 400;
            for (int i = 0; i < p.getInventory().getContainerSize() && left > 0; i++) { ItemStack x = p.getInventory().getItem(i); int n = Math.min(left, capacity(x) - energy(x)); if (n > 0) { energy(x, energy(x) + n); left -= n; } }
        }
        if (active(p, Pack.RADIUM) != null && l.getMaxLocalRawBrightness(p.blockPosition()) < 8) {
            MobEffectInstance e = p.getEffect(MobEffects.NIGHT_VISION);
            if (e == null || e.getDuration() < 220 && !e.isInfiniteDuration()) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 420, 0, true, false, true));
        }
        if (p.tickCount % 40 != 0) return;
        if ((s = active(p, Pack.THORIUM)) != null) smelt(l, p, s);
        if ((s = active(p, Pack.POLONIUM)) != null) press(l, s);
    }

    private static void restock(ServerPlayer p, ItemStack s) {
        List<ItemStack> in = null;
        boolean moved = false;
        for (int i = 0; i < 10; i++) {
            ItemStack x = p.getInventory().getItem(i == 9 ? Inventory.SLOT_OFFHAND : i);
            if (x.isEmpty() || x.getCount() >= x.getMaxStackSize()) continue;
            if (in == null) in = load(s, Pack.STEEL);
            for (ItemStack o : in) if (x.getCount() < x.getMaxStackSize() && !o.isEmpty() && ItemStack.isSameItemSameComponents(o, x)) { int n = Math.min(o.getCount(), x.getMaxStackSize() - x.getCount()); x.grow(n); o.shrink(n); moved = true; }
        }
        if (moved) save(s, in);
    }

    private static ItemStack smelted(ServerLevel l, ItemStack x) {
        SingleRecipeInput in = new SingleRecipeInput(x);
        var blast = l.recipeAccess().getRecipeFor(RecipeType.BLASTING, in, l);
        if (blast.isPresent()) return blast.get().value().assemble(in);
        var r = l.recipeAccess().getRecipeFor(RecipeType.SMELTING, in, l); // plusieurs metaux du mod n'ont qu'une recette de four
        ItemStack o = r.isEmpty() ? ItemStack.EMPTY : r.get().value().assemble(in);
        return !o.isEmpty() && UraniumRadiation.modPath(o) != null && !o.has(DataComponents.FOOD) ? o : ItemStack.EMPTY;
    }

    private static void smelt(ServerLevel l, ServerPlayer p, ItemStack s) {
        List<ItemStack> in = load(s, Pack.THORIUM);
        for (ItemStack x : in) {
            if (x.isEmpty() || x.isDamageableItem()) continue; // un outil use ne part pas en pepite
            ItemStack o = smelted(l, x);
            if (o.isEmpty()) continue;
            List<ItemStack> after = new ArrayList<>(in.stream().map(ItemStack::copy).toList());
            after.get(in.indexOf(x)).shrink(1);
            if (!insert(after, o).isEmpty()) continue;
            save(s, after);
            UraniumBosses.sound(l, p.position(), "block.furnace.fire_crackle", 0.35f, 1.3f);
            return;
        }
    }

    // shortcut: la recette trouvee pour un objet est gardee jusqu'au redemarrage du serveur ; a vider aussi a /reload si des recettes 3x3 changent en cours de partie
    private static final Map<Item, ItemStack> PRESSED = new HashMap<>();
    @SubscribeEvent public static void started(ServerStartedEvent e) { PRESSED.clear(); }

    /** Le bloc que donnent neuf de ces objets, seulement si la recette inverse rend les neuf. */
    private static ItemStack pressed(ServerLevel l, ItemStack x) {
        return PRESSED.computeIfAbsent(x.getItem(), k -> {
            CraftingInput nine = CraftingInput.of(3, 3, java.util.Collections.nCopies(9, new ItemStack(k)));
            var r = l.recipeAccess().getRecipeFor(RecipeType.CRAFTING, nine, l);
            ItemStack o = r.isEmpty() ? ItemStack.EMPTY : r.get().value().assemble(nine);
            if (o.getCount() != 1) return ItemStack.EMPTY;
            CraftingInput one = CraftingInput.of(1, 1, List.of(o));
            var back = l.recipeAccess().getRecipeFor(RecipeType.CRAFTING, one, l);
            ItemStack b = back.isEmpty() ? ItemStack.EMPTY : back.get().value().assemble(one);
            return b.is(k) && b.getCount() == 9 ? o : ItemStack.EMPTY;
        });
    }

    private static void press(ServerLevel l, ItemStack s) {
        List<ItemStack> in = load(s, Pack.POLONIUM);
        boolean any = false;
        for (ItemStack x : new ArrayList<>(in)) {
            if (x.isEmpty() || !x.isComponentsPatchEmpty()) continue;
            Item k = x.getItem();
            int n = in.stream().filter(q -> q.is(k) && q.isComponentsPatchEmpty()).mapToInt(ItemStack::getCount).sum() / 9;
            ItemStack o = n == 0 ? ItemStack.EMPTY : pressed(l, x);
            if (o.isEmpty()) continue;
            List<ItemStack> after = new ArrayList<>(in.stream().map(ItemStack::copy).toList());
            int take = n * 9;
            for (ItemStack q : after) if (take > 0 && q.is(k) && q.isComponentsPatchEmpty()) { int t = Math.min(take, q.getCount()); q.shrink(t); take -= t; }
            if (!insert(after, o.copyWithCount(n)).isEmpty()) continue;
            in = after;
            any = true;
        }
        if (any) save(s, in);
    }

    /** Sac en bismuth : ramasse avant l'inventaire ce qu'il contient deja. */
    @SubscribeEvent
    public static void pickup(ItemEntityPickupEvent.Pre e) {
        ItemEntity drop = e.getItemEntity();
        if (!(e.getPlayer() instanceof ServerPlayer p) || drop.hasPickUpDelay() || e.canPickup() == TriState.FALSE || drop.getTarget() != null && !drop.getTarget().equals(p.getUUID())) return;
        ItemStack s = active(p, Pack.BISMUTH), x = drop.getItem();
        if (s == null || x.isEmpty() || !x.getItem().canFitInsideContainerItems()) return;
        List<ItemStack> in = load(s, Pack.BISMUTH);
        if (in.stream().noneMatch(q -> !q.isEmpty() && ItemStack.isSameItemSameComponents(q, x))) return;
        ItemStack rest = insert(in, x);
        int n = x.getCount() - rest.getCount();
        if (n == 0) return;
        save(s, in);
        p.take(drop, n);
        if (rest.isEmpty()) { e.setCanPickup(TriState.FALSE); drop.discard(); } else drop.setItem(rest);
    }

    /** Sac en plutonium : garde jusqu'a la reapparition, sauvegarde avec le joueur. */
    static final AttachmentType<List<ItemStack>> KEPT = AttachmentType.<List<ItemStack>>builder(() -> List.of()).serialize(ItemStack.OPTIONAL_CODEC.listOf().fieldOf("kept")).copyOnDeath().build();

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void drops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        List<ItemStack> l = new ArrayList<>(p.getData(KEPT));
        e.getDrops().removeIf(d -> d.getItem().getItem() instanceof Bag b && b.pack == Pack.PLUTONIUM && !flag(d.getItem(), OFF) && l.add(d.getItem().copy()));
        if (!l.isEmpty()) p.setData(KEPT, l);
    }

    @SubscribeEvent
    public static void respawn(PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.getData(KEPT).isEmpty()) return;
        List<ItemStack> l = p.getData(KEPT);
        p.setData(KEPT, List.of());
        for (ItemStack s : l) p.getInventory().placeItemBackInInventory(s.copy());
    }

    // ================================================================== objets electriques
    static class Electric extends UraniumGiants.Thing {
        final int capacity;
        Electric(Properties q, int capacity, String name, String... tips) { super(q, name, tips); this.capacity = capacity; }

        @Override public boolean isBarVisible(ItemStack s) { return true; }
        @Override public int getBarWidth(ItemStack s) { return Math.round(13f * energy(s) / capacity); }
        @Override public int getBarColor(ItemStack s) { return 0xFF5A3C; }
        @Override public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean slot) { return slot || a.getItem() != b.getItem(); } // l'energie change : pas de secousse

        /** Accroupi, clic droit sur un bloc qui a de l'energie. */
        @Override
        public InteractionResult useOn(UseOnContext c) {
            if (c.getPlayer() == null || !c.getPlayer().isSecondaryUseActive()) return super.useOn(c);
            if (!(c.getLevel() instanceof ServerLevel l)) return InteractionResult.SUCCESS;
            EnergyHandler h = UraniumGrid.energy(l, c.getClickedPos(), null);
            if (h == null) return InteractionResult.PASS;
            ItemStack s = c.getItemInHand();
            int got;
            try (Transaction tx = Transaction.openRoot()) { got = h.extract(capacity - energy(s), tx); tx.commit(); }
            energy(s, energy(s) + got);
            UraniumColossus.say(c.getPlayer(), UraniumPower.amount(energy(s)) + " / " + UraniumPower.amount(capacity) + " FE", got > 0 ? ChatFormatting.GOLD : ChatFormatting.GRAY);
            if (got > 0) UraniumVfx.play(l, UraniumVfx.CRACKLE, c.getClickedPos().above(), Vec3.ZERO, 1.2, UraniumVfx.STEEL);
            return InteractionResult.SUCCESS;
        }

        @Override
        public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
            super.appendHoverText(s, c, d, out, f);
            out.accept(Component.literal(UraniumPower.amount(energy(s)) + " / " + UraniumPower.amount(capacity) + " FE").withStyle(ChatFormatting.RED));
            out.accept(Component.literal("Sneak + right-click a battery or a generator to charge it.").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    static final int DIG_COST = 80, PULL_COST = 2;
    static final double PULL = 7;

    /** Foreuse : pioche et pelle a la fois, sans usure. Vide, elle ne creuse plus rien. */
    static final class Drill extends Electric {
        Drill(Properties q) { super(q, 200_000, "Electric Drill", "Digs 3 x 3, stone and earth alike. Never wears out.", DIG_COST + " FE per block."); }
        private static boolean alive(ItemStack s) { return energy(s) >= DIG_COST; }
        @Override public float getDestroySpeed(ItemStack s, BlockState b) { return alive(s) ? super.getDestroySpeed(s, b) : 0.5f; }
        @Override public boolean isCorrectToolForDrops(ItemStack s, BlockState b) { return alive(s) && super.isCorrectToolForDrops(s, b); }
        @Override public boolean mineBlock(ItemStack s, Level l, BlockState b, BlockPos p, LivingEntity who) { if (!l.isClientSide() && b.getDestroySpeed(l, p) != 0 && !(who instanceof Player q && q.isCreative())) energy(s, energy(s) - DIG_COST); return true; }
        @Override public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return like(s, e); }
        @Override public boolean isPrimaryItemFor(ItemStack s, Holder<Enchantment> e) { return like(s, e); }
    }

    private static boolean like(ItemStack s, Holder<Enchantment> e) { return s.is(Items.ENCHANTED_BOOK) || e.value().isSupportedItem(new ItemStack(Items.DIAMOND_PICKAXE)); }

    private static void pull(ServerPlayer p) {
        ItemStack s = null;
        for (int i = 0; i < p.getInventory().getContainerSize() && s == null; i++) { ItemStack x = p.getInventory().getItem(i); if (x.is(ITEMS.get(MAGNET)) && !flag(x, OFF) && energy(x) >= PULL_COST) s = x; }
        if (s == null || p.isSpectator() || !p.isAlive()) return;
        int left = energy(s), was = left;
        for (ItemEntity e : p.level().getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(PULL), x -> x.isAlive() && !x.hasPickUpDelay())) {
            if (left < PULL_COST) break;
            if (e.getTarget() != null && !e.getTarget().equals(p.getUUID()) || p.getInventory().getSlotWithRemainingSpace(e.getItem()) < 0 && p.getInventory().getFreeSlot() < 0) continue;
            Vec3 d = p.position().add(0, 0.6, 0).subtract(e.position());
            e.setDeltaMovement(d.normalize().scale(Math.min(0.55, 0.2 + d.length() * 0.08)));
            e.hurtMarked = true;
            left -= PULL_COST;
        }
        if (left != was) energy(s, left);
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.tickCount % 2 == 0) pull(p);
        if (p.tickCount % 10 == 0 && p.isAlive()) work(p);
    }

    // ================================================================== marteaux
    /** reach : 1 pour 3 x 3, 2 pour 5 x 5, 3 pour 7 x 7. cap : vitesse la plus haute en grande taille, enchantements compris : un grand trou demande du temps. */
    record Head(int reach, int deep, int wear, float speed, float cap, double damage, TagKey<Block> tier, String text) {}
    static final Map<String, Head> HEADS = new LinkedHashMap<>();
    static {
        HEADS.put("steel", new Head(1, 1, 2400, 6, 13, 8, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, "Digs 3 x 3."));
        HEADS.put("lead", new Head(1, 1, 3000, 4.5f, 11, 9, BlockTags.INCORRECT_FOR_IRON_TOOL, "Digs 3 x 3. Slow, but it lasts."));
        HEADS.put("thorium", new Head(1, 1, 9000, 9, 16, 15, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, "Digs 3 x 3, fast."));
        HEADS.put("uranium", new Head(1, 2, 11000, 9, 13, 17, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, "Digs 3 x 3, two blocks deep."));
        HEADS.put("radium", new Head(2, 1, 14000, 9, 10, 18, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, "Digs 5 x 5."));
        HEADS.put("bismuth", new Head(1, 1, 1800, 8, 15, 11, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, "Digs 3 x 3. Brittle, but enchantments love it."));
        HEADS.put("polonium", new Head(2, 1, 18000, 12, 14, 20, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, "Digs 5 x 5, fast."));
        HEADS.put("plutonium", new Head(3, 1, 26000, 8, 8, 24, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, "Digs 7 x 7. Costs 24 ingots, and takes its time."));
    }

    static final class Hammer extends UraniumGiants.Thing {
        final Head head;
        Hammer(Properties q, String name, Head h) { super(q, name + " Mining Hammer", h.text, "Every block costs durability."); head = h; }
        @Override public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return like(s, e); }
        @Override public boolean isPrimaryItemFor(ItemStack s, Holder<Enchantment> e) { return like(s, e); }
    }

    private static final Head BIT = new Head(1, 1, 0, 11, 16, 6, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, "");
    /** La tete qui creuse large, ou null : objet ordinaire, petite taille choisie, ou joueur accroupi. */
    static @Nullable Head wide(Player p) {
        ItemStack s = p.getMainHandItem();
        Head h = s.getItem() instanceof Hammer m ? m.head : s.getItem() instanceof Drill ? BIT : null;
        return h == null || flag(s, SINGLE) || p.isSecondaryUseActive() ? null : h;
    }

    /** Les blocs creuses avec celui-ci. A plat, le trou monte : il ne descend que d'un bloc sous celui qu'on vise. */
    static List<BlockPos> area(Player p, BlockPos at, Direction face, Head h) {
        Level l = p.level();
        ItemStack s = p.getMainHandItem();
        BlockState first = l.getBlockState(at);
        float hard = first.getDestroySpeed(l, at);
        List<BlockPos> out = new ArrayList<>();
        if (hard < 0 || !s.isCorrectToolForDrops(first) || s.getDestroySpeed(first) <= 1) return out;
        int lift = face.getAxis().isHorizontal() ? h.reach - 1 : 0;
        for (int d = 0; d < h.deep; d++) for (int a = -h.reach; a <= h.reach; a++) for (int b = -h.reach; b <= h.reach; b++) {
            BlockPos q = switch (face.getAxis()) { case Y -> at.offset(a, 0, b); case X -> at.offset(0, a + lift, b); case Z -> at.offset(b, a + lift, 0); };
            q = q.relative(face, -d);
            if (q.equals(at)) continue;
            BlockState x = l.getBlockState(q);
            float k = x.getDestroySpeed(l, q);
            // les blocs a contenu, les machines et ce qui est bien plus dur que le bloc vise restent en place
            if (!x.isAir() && k >= 0 && k <= hard + 4 && !x.hasBlockEntity() && s.isCorrectToolForDrops(x) && s.getDestroySpeed(x) > 1) out.add(q);
        }
        return out;
    }

    private static @Nullable Direction face(Player p, BlockPos at) {
        HitResult r = p.pick(p.blockInteractionRange() + 1, 1, false);
        return r instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK && b.getBlockPos().equals(at) ? b.getDirection() : null;
    }

    private static final Set<UUID> DIGGING = new HashSet<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dig(BreakBlockEvent e) {
        if (e.isCanceled() || !(e.getPlayer() instanceof ServerPlayer p) || DIGGING.contains(p.getUUID())) return;
        Head h = wide(p);
        if (h == null) return;
        Direction f = face(p, e.getPos());
        List<BlockPos> l = area(p, e.getPos(), f == null ? Direction.orderedByNearest(p)[0].getOpposite() : f, h);
        ItemStack s = p.getMainHandItem();
        DIGGING.add(p.getUUID());
        try {
            for (BlockPos q : l) {
                if (p.getMainHandItem() != s || s.isEmpty() || s.getItem() instanceof Drill && !p.isCreative() && energy(s) < 2 * DIG_COST || s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() <= 2) break; // il reste de quoi finir le bloc vise
                p.gameMode.destroyBlock(q);
            }
        } finally { DIGGING.remove(p.getUUID()); }
    }

    @SubscribeEvent
    public static void speed(PlayerEvent.BreakSpeed e) { Head h = wide(e.getEntity()); if (h != null) e.setNewSpeed(Math.min(e.getNewSpeed(), h.cap)); }

    // ================================================================== paquet : les touches
    public record Press(int what) implements CustomPacketPayload {
        static final int PACK = 0, MAG = 1, DIG = 2;
        public static final Type<Press> TYPE = new Type<>(UraniumReactor.id("gear_press"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Press> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Press::what, Press::new);
        @Override public Type<Press> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) { e.registrar("gear1").playToServer(Press.TYPE, Press.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p && p.isAlive() && !p.isSpectator()) press(p, m.what); })); }

    private static void press(ServerPlayer p, int what) {
        Inventory inv = p.getInventory();
        if (what == Press.DIG) {
            ItemStack s = p.getMainHandItem();
            if (!(s.getItem() instanceof Hammer) && !(s.getItem() instanceof Drill)) return;
            flag(s, SINGLE, !flag(s, SINGLE));
            int n = (s.getItem() instanceof Hammer m ? m.head : BIT).reach * 2 + 1;
            UraniumColossus.say(p, flag(s, SINGLE) ? "Digging: 1 block" : "Digging: " + n + " x " + n, ChatFormatting.AQUA);
            return;
        }
        if (what == Press.PACK) {
            if (p.containerMenu instanceof Menu) return;
            if (inv.getItem(inv.getSelectedSlot()).getItem() instanceof Bag) { open(p, inv.getSelectedSlot()); return; }
            for (int i = 0; i < inv.getContainerSize(); i++) if (inv.getItem(i).getItem() instanceof Bag) { open(p, i); return; }
            UraniumColossus.say(p, "No backpack in your inventory", ChatFormatting.GRAY);
            return;
        }
        if (what != Press.MAG) return;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.is(ITEMS.get(MAGNET))) continue;
            flag(s, OFF, !flag(s, OFF));
            boolean on = !flag(s, OFF);
            UraniumColossus.say(p, !on ? "Magnet off" : energy(s) < PULL_COST ? "Magnet on, but it has no power" : "Magnet on", on ? ChatFormatting.AQUA : ChatFormatting.GRAY);
            UraniumBosses.sound(p.level(), p.position(), "block.beacon." + (on ? "activate" : "deactivate"), 0.4f, 1.8f);
            return;
        }
        UraniumColossus.say(p, "No magnet in your inventory", ChatFormatting.GRAY);
    }

    // ================================================================== registre
    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, h -> h.register(UraniumReactor.id("kept_packs"), KEPT));
        e.register(Registries.MENU, h -> h.register(UraniumReactor.id("backpack"), MENU = IMenuTypeExtension.create((id, inv, buf) -> new Menu(id, inv, buf.readVarInt(), Pack.values()[buf.readVarInt()]))));
        e.register(Registries.ITEM, h -> {
            for (Pack p : Pack.values()) add(h, p.id(), q -> { q.stacksTo(1).rarity(p.rows > 5 ? Rarity.EPIC : p.rows > 3 ? Rarity.RARE : Rarity.UNCOMMON); return p == Pack.PLUTONIUM ? q.fireResistant() : q; }, q -> new Bag(q, p));
            HEADS.forEach((metal, d) -> add(h, metal + "_" + HAMMER, q -> q.pickaxe(new ToolMaterial(d.tier, d.wear, d.speed, 0, metal.equals("bismuth") ? 40 : 15, TagKey.create(Registries.ITEM, UraniumReactor.id("arsenal_" + metal))), (float) d.damage - 1, -3.3f),
                    q -> new Hammer(q, UraniumArsenal.METALS.get(metal).name(), d)));
            add(h, DRILL, q -> q.stacksTo(1).rarity(Rarity.RARE).enchantable(15).component(DataComponents.TOOL, bit()), Drill::new);
            add(h, MAGNET, q -> q.stacksTo(1).rarity(Rarity.UNCOMMON), q -> new Electric(q, 50_000, "Electric Magnet", "Pulls items on the ground, " + (int) PULL + " blocks around you.", "Works from any slot of your inventory.") {
                @Override public boolean isFoil(ItemStack s) { return !flag(s, OFF) && energy(s) >= PULL_COST; }
            });
        });
        e.register(Registries.CREATIVE_MODE_TAB, h -> h.register(UraniumReactor.id("gearcreativetab"), CreativeModeTab.builder().title(Component.literal("Uranium: Gear")).icon(() -> new ItemStack(ITEMS.get(Pack.THORIUM.id())))
                .withTabsBefore(UraniumReactor.id("weaponscreativetab")).displayItems((a, out) -> { for (Item i : ITEMS.values()) { out.accept(i); if (i instanceof Electric x) { ItemStack full = new ItemStack(i); energy(full, x.capacity); out.accept(full); } } }).build()));
    }

    private static Tool bit() {
        var r = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
        return new Tool(List.of(Tool.Rule.deniesDrops(r.getOrThrow(BIT.tier)), Tool.Rule.minesAndDrops(r.getOrThrow(BlockTags.MINEABLE_WITH_PICKAXE), BIT.speed), Tool.Rule.minesAndDrops(r.getOrThrow(BlockTags.MINEABLE_WITH_SHOVEL), BIT.speed)), 1, 0, true);
    }

    private static void add(RegisterEvent.RegisterHelper<Item> h, String id, UnaryOperator<Item.Properties> more, Function<Item.Properties, Item> make) {
        Identifier key = UraniumReactor.id(id);
        Item i = make.apply(more.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, key))));
        ITEMS.put(id, i);
        h.register(key, i);
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void screens(RegisterMenuScreensEvent e) { e.register(MENU, Panel::new); }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft m = Minecraft.getInstance();
            while (UraniumKeys.BACKPACK.consumeClick()) if (m.player != null) ClientPacketDistributor.sendToServer(new Press(Press.PACK));
            while (UraniumKeys.MAGNET.consumeClick()) if (m.player != null) ClientPacketDistributor.sendToServer(new Press(Press.MAG));
            while (UraniumKeys.DIG.consumeClick()) if (m.player != null) ClientPacketDistributor.sendToServer(new Press(Press.DIG));
            if (m.player == null || m.screen != null || !UraniumSettings.DIG.on() || !(m.hitResult instanceof BlockHitResult b) || b.getType() != HitResult.Type.BLOCK) return;
            Head h = wide(m.player);
            if (h == null) return;
            for (BlockPos q : area(m.player, b.getBlockPos(), b.getDirection(), h)) Gizmos.cuboid(new AABB(q).inflate(0.002), GizmoStyle.stroke(0x70FFC25A, 1.5f));
        }

        static final class Panel extends AbstractContainerScreen<Menu> {
            private Button mode;
            Panel(Menu m, Inventory inv, Component title) { super(m, inv, title, 176, Menu.bagTop(m.pack) + 82); }

            private void send(int id) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); }

            @Override
            protected void init() {
                super.init();
                mode = addRenderableWidget(Button.builder(Component.empty(), b -> send(Menu.TOGGLE)).bounds(leftPos + 66, topPos + 3, 72, 14).tooltip(Tooltip.create(Component.literal(menu.pack.text))).build(UraniumReactorClient.Steel::new));
                addRenderableWidget(Button.builder(Component.literal("Sort"), b -> send(Menu.SORT)).bounds(leftPos + 140, topPos + 3, 30, 14).tooltip(Tooltip.create(Component.literal(UraniumKeys.tip("Sort the backpack", UraniumKeys.SORT)))).build(UraniumReactorClient.Steel::new));
            }

            @Override
            public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partial) {
                super.extractBackground(g, mx, my, partial);
                mode.setMessage(Component.literal(menu.pack.mode + (menu.active() ? ": on" : ": off")).withColor(menu.active() ? menu.pack.color : 0xFF8A939C));
                int x = leftPos, y = topPos, c = menu.pack.color;
                g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF05070A);
                g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF566877);
                g.fillGradient(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF262E36, 0xFF171C22);
                g.fill(x + 2, y + 17, x + imageWidth - 2, y + 18, c);
                for (Slot s : menu.slots) {
                    boolean own = s.index < menu.pack.size();
                    int sx = x + s.x, sy = y + s.y;
                    g.fill(sx - 1, sy - 1, sx + 17, sy + 17, own ? c & 0x60FFFFFF : 0xFF2B343E);
                    g.fill(sx, sy, sx + 16, sy + 16, own ? 0xFF0B0E12 : 0xFF11161B);
                }
            }

            @Override
            protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
                g.text(font, menu.pack.title, 8, 6, 0xFFE8EDF1, false);
                g.text(font, "Inventory", 8, Menu.bagTop(menu.pack) - 10, 0xFF8A939C, false);
            }
        }
    }
}
