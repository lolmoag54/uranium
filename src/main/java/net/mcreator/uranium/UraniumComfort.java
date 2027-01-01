package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ShulkerBoxMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;

/**
 * Confort (2027-01-01) : panneau de la machine qu'on regarde, tri, rangement dans les coffres proches, recette de l'objet sous la souris, main rechargee quand une pile ou un outil finit.
 * Touches : UraniumKeys. Chaque confort se coupe dans UraniumSettings.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumComfort {
    private UraniumComfort() {}

    private static final int NEAR = 8, SEE = 10;

    // ================================================================== paquets
    /** slot : case sous la souris, ou -1. */
    public record Sort(int slot) implements CustomPacketPayload {
        public static final Type<Sort> TYPE = new Type<>(UraniumReactor.id("comfort_sort"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sort> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Sort::slot, Sort::new);
        @Override public Type<Sort> type() { return TYPE; }
    }
    public record Stash() implements CustomPacketPayload {
        public static final Type<Stash> TYPE = new Type<>(UraniumReactor.id("comfort_stash"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Stash> CODEC = StreamCodec.unit(new Stash());
        @Override public Type<Stash> type() { return TYPE; }
    }
    public record Look(BlockPos at) implements CustomPacketPayload {
        public static final Type<Look> TYPE = new Type<>(UraniumReactor.id("comfort_look"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Look> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Look::at, Look::new);
        @Override public Type<Look> type() { return TYPE; }
    }
    /** cap 0 : pas d'energie. bare : sa coque n'est pas finie. */
    public record Seen(BlockPos at, long fe, long cap, boolean bare, List<ItemStack> items, String info) implements CustomPacketPayload {
        public static final Type<Seen> TYPE = new Type<>(UraniumReactor.id("comfort_seen"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Seen> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Seen::at, ByteBufCodecs.VAR_LONG, Seen::fe, ByteBufCodecs.VAR_LONG, Seen::cap, ByteBufCodecs.BOOL, Seen::bare, ItemStack.OPTIONAL_LIST_STREAM_CODEC, Seen::items, ByteBufCodecs.STRING_UTF8, Seen::info, Seen::new);
        @Override public Type<Seen> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("comfort1");
        r.playToServer(Sort.TYPE, Sort.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p && p.isAlive() && !p.isSpectator()) sort(p, m.slot); }));
        r.playToServer(Stash.TYPE, Stash.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p && p.isAlive() && !p.isSpectator()) stash(p); }));
        r.playToServer(Look.TYPE, Look.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p) look(p, m.at); }));
        r.playToClient(Seen.TYPE, Seen.CODEC, (m, c) -> c.enqueueWork(() -> Client.seen = m));
    }

    // ================================================================== tri
    private static void sort(ServerPlayer p, int at) {
        AbstractContainerMenu m = p.containerMenu;
        Slot over = at >= 0 && at < m.slots.size() ? m.slots.get(at) : null;
        boolean box = over != null && !(over.container instanceof Inventory) && (m instanceof ChestMenu || m instanceof ShulkerBoxMenu || m instanceof UraniumGear.Menu); // jamais les cases d'une machine
        sort(m.slots.stream().filter(s -> box ? s.container == over.container : s.container == p.getInventory() && s.getContainerSlot() >= 9 && s.getContainerSlot() < 36).toList(), p);
        m.broadcastChanges();
    }

    /** Regroupe les piles et les range par objet. Les cases bloquees ne bougent pas. */
    static void sort(List<Slot> all, Player p) {
        List<Slot> slots = all.stream().filter(s -> s.mayPickup(p)).toList();
        List<ItemStack> l = new ArrayList<>();
        for (Slot s : slots) {
            ItemStack rest = s.getItem().copy();
            for (ItemStack o : l) if (!rest.isEmpty() && ItemStack.isSameItemSameComponents(o, rest)) { int n = Math.min(rest.getCount(), o.getMaxStackSize() - o.getCount()); if (n > 0) { o.grow(n); rest.shrink(n); } }
            if (!rest.isEmpty()) l.add(rest);
        }
        l.sort(Comparator.<ItemStack>comparingInt(s -> BuiltInRegistries.ITEM.getId(s.getItem())).thenComparing(s -> s.getHoverName().getString()).thenComparingInt(s -> -s.getCount()));
        for (int i = 0; i < slots.size(); i++) slots.get(i).set(i < l.size() ? l.get(i) : ItemStack.EMPTY);
    }

    // ================================================================== rangement : coffres, tonneaux et boites de shulker, qui contiennent deja l'objet. La barre ne bouge pas
    private static void stash(ServerPlayer p) {
        ServerLevel l = p.level();
        BlockPos c = p.blockPosition();
        int items = 0, chests = 0;
        ChunkPos a = ChunkPos.containing(c.offset(-NEAR, 0, -NEAR)), b = ChunkPos.containing(c.offset(NEAR, 0, NEAR));
        for (int x = a.x(); x <= b.x(); x++) for (int z = a.z(); z <= b.z(); z++) {
            if (!l.hasChunk(x, z)) continue;
            for (BlockEntity be : List.copyOf(l.getChunk(x, z).getBlockEntities().values())) {
                if (!(be instanceof ChestBlockEntity || be instanceof BarrelBlockEntity || be instanceof ShulkerBoxBlockEntity) || be.getBlockPos().distSqr(c) > NEAR * NEAR) continue;
                RandomizableContainerBlockEntity r = (RandomizableContainerBlockEntity) be;
                if (r.getLootTable() != null || !r.canOpen(p)) continue; // un coffre de structure jamais ouvert garde son butin
                Container box = be.getBlockState().getBlock() instanceof ChestBlock k ? ChestBlock.getContainer(k, be.getBlockState(), l, be.getBlockPos(), false) : r;
                int n = box == null ? 0 : fill(p.getInventory(), box);
                if (n == 0) continue;
                items += n;
                chests++;
                l.sendParticles(ParticleTypes.HAPPY_VILLAGER, be.getBlockPos().getX() + 0.5, be.getBlockPos().getY() + 1, be.getBlockPos().getZ() + 0.5, 8, 0.3, 0.2, 0.3, 0);
            }
        }
        p.containerMenu.broadcastChanges();
        UraniumColossus.say(p, items == 0 ? "No chest nearby already holds what you carry" : "Stored " + items + (items == 1 ? " item in " : " items in ") + chests + (chests == 1 ? " chest" : " chests"), items == 0 ? ChatFormatting.GRAY : ChatFormatting.GREEN);
        if (items > 0) UraniumBosses.sound(l, p.position(), "item.bundle.insert", 1, 0.9f);
    }

    private static int fill(Inventory inv, Container box) {
        int moved = 0;
        for (int i = 9; i < 36; i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty()) continue;
            boolean known = false;
            for (int k = 0; k < box.getContainerSize() && !known; k++) known = ItemStack.isSameItemSameComponents(box.getItem(k), s);
            if (!known) continue;
            int was = s.getCount();
            for (int pass = 0; pass < 2; pass++) for (int k = 0; k < box.getContainerSize() && !s.isEmpty(); k++) {
                ItemStack o = box.getItem(k);
                int max = Math.min(s.getMaxStackSize(), box.getMaxStackSize());
                if (!box.canPlaceItem(k, s)) continue;
                if (pass == 0 && !o.isEmpty() && ItemStack.isSameItemSameComponents(o, s)) { int n = Math.min(s.getCount(), max - o.getCount()); if (n > 0) { o.grow(n); s.shrink(n); } }
                else if (pass == 1 && o.isEmpty()) box.setItem(k, s.split(max));
            }
            moved += was - s.getCount();
        }
        if (moved > 0) { box.setChanged(); inv.setChanged(); }
        return moved;
    }

    // ================================================================== le bloc regarde
    private static void look(ServerPlayer p, BlockPos at) {
        ServerLevel l = p.level();
        if (at.distToCenterSqr(p.position()) > SEE * SEE || !l.isLoaded(at)) return;
        BlockEntity be = l.getBlockEntity(at);
        if (be == null || !BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).getNamespace().equals(UraniumBosses.MODID)) return;
        EnergyHandler h = UraniumGrid.energy(l, at, null);
        List<ItemStack> items = new ArrayList<>();
        if (be instanceof Container box && !(be instanceof BaseContainerBlockEntity x && !x.canOpen(p))) for (int i = 0; i < Math.min(9, box.getContainerSize()); i++) items.add(box.getItem(i).copy());
        CompoundTag t = be.getPersistentData();
        PacketDistributor.sendToPlayer(p, new Seen(at, h == null ? 0 : h.getAmountAsLong(), h == null ? 0 : h.getCapacityAsLong(), !t.getBooleanOr("mbFormed", false) && t.getBooleanOr("mbNew", false), items, UraniumClimate.brief(l, at)));
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static Seen seen;
        private static BlockPos at;
        private static int step, bars;
        private static long moved, asked;

        @SubscribeEvent
        public static void inScreen(ScreenEvent.KeyPressed.Post e) {
            if (!(e.getScreen() instanceof AbstractContainerScreen<?> s) || s.getFocused() instanceof EditBox) return;
            Slot slot = s.getHoveredSlot();
            if (UraniumKeys.LOOKUP.hit(e.getKeyEvent())) {
                if (slot == null || !slot.hasItem()) return;
                String id = BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).toString();
                if (!UraniumTechTree.CraftScreen.canOpen(id)) return;
                Minecraft.getInstance().setScreen(new UraniumTechTree.CraftScreen(s, id));
            } else if (UraniumKeys.SORT.hit(e.getKeyEvent())) ClientPacketDistributor.sendToServer(new Sort(slot == null ? -1 : s.getMenu().slots.indexOf(slot)));
            else if (UraniumKeys.STASH.hit(e.getKeyEvent())) ClientPacketDistributor.sendToServer(new Stash());
            else return;
            e.setCanceled(true);
        }

        @SubscribeEvent
        public static void tooltip(ItemTooltipEvent e) {
            if (!UraniumSettings.HINTS.on() || UraniumKeys.LOOKUP.isUnbound() || !(Minecraft.getInstance().screen instanceof AbstractContainerScreen)) return;
            var k = BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem());
            if (k.getNamespace().equals(UraniumBosses.MODID) && UraniumTechTree.CraftScreen.canOpen(k.toString())) e.getToolTip().add(Component.literal("[" + UraniumKeys.LOOKUP.shown() + "] Recipe").withStyle(ChatFormatting.DARK_GRAY));
        }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft m = Minecraft.getInstance();
            if (m.player == null || m.level == null) { at = null; seen = null; return; }
            refill(m);
            BlockPos now = UraniumSettings.LOOK.on() && m.screen == null && m.hitResult instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK && m.level.getBlockEntity(h.getBlockPos()) != null
                    && BuiltInRegistries.BLOCK.getKey(m.level.getBlockState(h.getBlockPos()).getBlock()).getNamespace().equals(UraniumBosses.MODID) ? h.getBlockPos() : null;
            if (now == null) { at = null; return; }
            if (!now.equals(at)) { at = now; seen = null; step = -1; moved = 0; asked = 0; }
            if (m.level.getGameTime() - asked < 10 && asked != 0) return;
            asked = m.level.getGameTime();
            ClientPacketDistributor.sendToServer(new Look(at));
        }

        // ------------------------------------------------------------------ main rechargee : un echange de cases ordinaire, comme au clic
        private static final ItemStack[] HELD = {ItemStack.EMPTY, ItemStack.EMPTY};
        private static int sel, dropped;

        private static void refill(Minecraft m) {
            Player p = m.player;
            Inventory inv = p.getInventory();
            if (m.options.keyDrop.isDown()) dropped = p.tickCount;
            boolean same = sel == inv.getSelectedSlot(), quiet = m.screen == null && p.isAlive() && !p.hasInfiniteMaterials() && !p.isSpectator() && Math.abs(p.tickCount - dropped) > 10 && UraniumSettings.REFILL.on();
            sel = inv.getSelectedSlot();
            ItemStack[] now = {p.getMainHandItem(), p.getOffhandItem()};
            for (int i = 0; i < 2; i++) if (quiet && now[i].isEmpty() && !HELD[i].isEmpty() && (i == 1 || same) && !(HELD[1 - i].isEmpty() && ItemStack.isSameItem(now[1 - i], HELD[i]))) { // passe d'une main a l'autre : rien a faire
                int best = -1;
                for (int k = 9; k < 36; k++) {
                    ItemStack s = inv.getItem(k);
                    if (HELD[i].isDamageableItem() ? !ItemStack.isSameItem(s, HELD[i]) : !ItemStack.isSameItemSameComponents(s, HELD[i])) continue;
                    if (best < 0 || (s.isDamageableItem() ? s.getMaxDamage() - s.getDamageValue() > inv.getItem(best).getMaxDamage() - inv.getItem(best).getDamageValue() : s.getCount() < inv.getItem(best).getCount())) best = k;
                }
                if (best >= 0) m.gameMode.handleContainerInput(p.inventoryMenu.containerId, best, i == 0 ? sel : Inventory.SLOT_OFFHAND, ContainerInput.SWAP, p);
            }
            HELD[0] = p.getMainHandItem().copy();
            HELD[1] = p.getOffhandItem().copy();
        }

        // ------------------------------------------------------------------ panneau
        @SubscribeEvent public static void layers(RegisterGuiLayersEvent e) { e.registerAboveAll(UraniumReactor.id("look_panel"), Client::hud); }
        /** Les barres de boss passent avant : le panneau se met dessous. */
        @SubscribeEvent public static void boss(CustomizeGuiOverlayEvent.BossEventProgress e) { bars = Math.max(bars, e.getY() + e.getIncrement()); }

        static void hud(GuiGraphicsExtractor g, DeltaTracker dt) {
            int top = Math.max(4, bars);
            bars = 0;
            Minecraft m = Minecraft.getInstance();
            if (at == null || seen == null || !seen.at.equals(at) || m.level == null || m.options.hideGui || m.screen != null || m.getDebugOverlay().showDebugScreen()) return;
            BlockState st = m.level.getBlockState(at);
            UraniumMachineScreens.Spec p = UraniumMachineScreens.spec(BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath());
            List<ItemStack> items = seen.items;
            String name = Component.translatableWithFallback("item.uranium." + BuiltInRegistries.BLOCK.getKey(st.getBlock()).getPath(), st.getBlock().getName().getString()).getString(), line = null;
            int lamp = 0, done = -1;
            if (p != null) {
                int now = 0, max = 1, heat = -1, water = -1;
                for (var q : st.getProperties()) if (q instanceof IntegerProperty i) {
                    if (q.getName().equals(p.prop())) { now = st.getValue(i); max = i.getPossibleValues().getLast(); }
                    else if (q.getName().equals("heat")) heat = st.getValue(i);
                    else if (q.getName().equals("water")) water = st.getValue(i);
                }
                if (now != step) { if (now > 0) moved = System.currentTimeMillis(); step = now; }
                int ins = p.list().stream().mapToInt(r -> r.in().size()).max().orElse(1);
                List<ItemStack> in = items.subList(0, Math.min(ins, items.size())), out = items.subList(in.size(), items.size());
                var why = UraniumMachineScreens.why(p, in, out, (now > 0 || !in.stream().allMatch(ItemStack::isEmpty)) && System.currentTimeMillis() - moved < Math.max(1200, p.period() * 110), seen.bare && p.kind() != null, seen.fe, water, heat);
                line = why.text();
                lamp = why.lamp();
                done = now * 100 / max;
            }
            List<ItemStack> full = items.stream().filter(s -> !s.isEmpty()).toList();
            if (p == null && !seen.info.isEmpty()) { line = seen.info; lamp = 0xFFB6C0CA; }
            if (p == null && seen.cap == 0 && full.isEmpty() && line == null) return;
            String fe = seen.cap == 0 ? null : UraniumPower.amount(seen.fe) + " / " + UraniumPower.amount(seen.cap) + " FE";
            String state = line == null ? null : line + (done > 0 ? "  " + done + "%" : "");
            int w = Math.max(90, Math.max(m.font.width(name), Math.max(state == null ? 0 : m.font.width(state) + 8, Math.max(fe == null ? 0 : m.font.width(fe), full.size() * 18 - 2))) + 12);
            int h = 16 + (state == null ? 0 : 11 + (done > 0 ? 4 : 0)) + (fe == null ? 0 : 15) + (full.isEmpty() ? 0 : 19), x = (g.guiWidth() - w) / 2, y = top;
            g.fill(x, y, x + w, y + h, 0xFF0B0D10);
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xE8232A32);
            g.fill(x + 1, y + 1, x + w - 1, y + 2, p == null ? 0xFF566877 : p.color());
            g.text(m.font, name, x + 6, y += 5, 0xFFE8EDF1, false);
            y += 11;
            if (state != null) {
                g.fill(x + 6, y + 2, x + 10, y + 6, lamp);
                g.text(m.font, state, x + 14, y, lamp, false);
                y += 11;
                if (done > 0) { bar(g, x + 6, y, w - 12, 3, done / 100.0, p.color()); y += 4; }
            }
            if (fe != null) { g.text(m.font, fe, x + 6, y, 0xFFB6C0CA, false); bar(g, x + 6, y + 10, w - 12, 3, seen.fe / (double) seen.cap, 0xFFFF4B4B); y += 15; }
            for (int i = 0; i < full.size(); i++) { g.item(full.get(i), x + 6 + i * 18, y + 1); g.itemDecorations(m.font, full.get(i), x + 6 + i * 18, y + 1); }
        }

        private static void bar(GuiGraphicsExtractor g, int x, int y, int w, int h, double k, int c) { g.fill(x, y, x + w, y + h, 0xFF0B0D10); g.fill(x, y, x + (int) Math.round(w * Math.clamp(k, 0, 1)), y + h, c); }
    }
}
