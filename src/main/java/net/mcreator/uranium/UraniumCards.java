package net.mcreator.uranium;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import org.jspecify.annotations.Nullable;

/**
 * Cartes de distance (paliers 1 a 6) et module inter-dimensionnel, pour les deux antennes du mod : le relais sans fil du stockage (UraniumRelay) et les pylones d'energie (UraniumPower).
 * Demande de Frivolus du 2026-12-29. Code personnalise verrouille ; objets, recettes et images : tools/atelier/cartes.js.
 *
 * Quatre logements par antenne, une carte par logement, les portees s'additionnent. Le module enleve toute limite, meme entre deux dimensions.
 * Une antenne qui porte loin garde sa zone chargee (keep) : sinon le reseau s'eteindrait des qu'on s'en eloigne. L'accumulateur d'energie, lui, est range avec le monde et n'en a pas besoin.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumCards {
    /** Blocs ajoutes par une carte, selon son palier. */
    static final int[] REACH = {0, 16, 32, 64, 128, 256, 512};
    /** Au-dela de cette portee, la zone de l'antenne reste chargee. CHUNKS : au plus tant de chunks par antenne. */
    static final int FAR = 160, CHUNKS = 25;

    private UraniumCards() {}

    static int tier(ItemStack s) {
        if (s.isEmpty()) return 0;
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString();
        return id.equals("uranium:range_card") ? 1 : id.startsWith("uranium:range_card_") ? id.charAt(id.length() - 1) - '0' : 0;
    }
    static boolean module(ItemStack s) { return !s.isEmpty() && s.is(UraniumReactor.item("dimension_module")); }
    static boolean fits(ItemStack s) { return tier(s) > 0 || module(s); }

    static int reach(Container c) { int n = 0; for (int i = 0; i < c.getContainerSize(); i++) n += REACH[tier(c.getItem(i))]; return n; }
    static int count(Container c) { int n = 0; for (int i = 0; i < c.getContainerSize(); i++) if (!c.getItem(i).isEmpty()) n++; return n; }
    static boolean anywhere(Container c) { for (int i = 0; i < c.getContainerSize(); i++) if (module(c.getItem(i))) return true; return false; }

    /** Pose la carte tenue dans un logement libre ; si tout est plein, elle remplace la moins bonne. */
    static boolean insert(Player p, ItemStack held, Container c) {
        if (module(held) && anywhere(c)) return false;
        int slot = -1, worst = module(held) ? 99 : tier(held);
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            if (s.isEmpty()) { slot = i; break; }
            if (!module(s) && tier(s) < worst) { worst = tier(s); slot = i; }
        }
        if (slot < 0) return false;
        ItemStack old = c.getItem(slot).copy();
        c.setItem(slot, held.copyWithCount(1));
        held.consume(1, p);
        if (!old.isEmpty()) p.getInventory().placeItemBackInInventory(old);
        c.setChanged();
        return true;
    }

    static void takeAll(Player p, Container c) {
        for (int i = 0; i < c.getContainerSize(); i++) { ItemStack s = c.removeItemNoUpdate(i); if (!s.isEmpty()) p.getInventory().placeItemBackInInventory(s); }
        c.setChanged();
    }

    static Component full() { return Component.literal("No free slot: take a card back first (sneak + right-click, empty hand).").withStyle(ChatFormatting.YELLOW); }

    /** Le monde de ce nom, ou null. */
    static @Nullable ServerLevel world(Player p, String dim) {
        if (!(p instanceof ServerPlayer sp)) return null;
        if (sp.level().dimension().identifier().toString().equals(dim)) return sp.level();
        Identifier id = Identifier.tryParse(dim);
        return id == null ? null : sp.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
    }

    // ================================================================== zones gardees chargees
    static final TicketController KEEP = new TicketController(UraniumReactor.id("keep"));
    private static final Map<ServerLevel, Map<BlockPos, Set<Long>>> HELD = new WeakHashMap<>();

    @SubscribeEvent
    public static void tickets(RegisterTicketControllersEvent e) { e.register(KEEP); }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) { HELD.clear(); }

    /** Garde exactement ces chunks charges pour le bloc « owner » (ensemble vide : tout relacher). Sans effet si rien n'a change. */
    static void keep(ServerLevel l, BlockPos owner, Set<Long> want) {
        Map<BlockPos, Set<Long>> all = HELD.computeIfAbsent(l, k -> new HashMap<>());
        Set<Long> have = all.getOrDefault(owner, Set.of());
        if (have.equals(want)) return;
        for (long c : have) if (!want.contains(c)) KEEP.forceChunk(l, owner, ChunkPos.getX(c), ChunkPos.getZ(c), false, false);
        for (long c : want) if (!have.contains(c)) KEEP.forceChunk(l, owner, ChunkPos.getX(c), ChunkPos.getZ(c), true, false);
        if (want.isEmpty()) all.remove(owner); else all.put(owner.immutable(), new HashSet<>(want));
    }

    static int held(ServerLevel l) { int n = 0; for (Set<Long> s : HELD.getOrDefault(l, Map.of()).values()) n += s.size(); return n; }

    /** Blocs qui ont le droit de garder leur zone chargee. */
    static final Set<String> KEEPERS = Set.of("wireless_access_point", "chunk_anchor", "datacenter_link");

    /** Le bloc a disparu : sa zone est relachee. */
    @SubscribeEvent
    public static void sweep(net.neoforged.neoforge.event.tick.LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || l.getGameTime() % 40 != 0) return;
        Map<BlockPos, Set<Long>> all = HELD.get(l);
        if (all == null) return;
        for (BlockPos p : new java.util.ArrayList<>(all.keySet())) if (l.isLoaded(p) && !KEEPERS.contains(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).getPath())) keep(l, p, Set.of());
    }

    /** Les chunks d'un reseau de stockage, celui de l'antenne d'abord. */
    static Set<Long> chunks(BlockPos first, Iterable<BlockPos> members) {
        Set<Long> out = new HashSet<>();
        out.add(ChunkPos.pack(first.getX() >> 4, first.getZ() >> 4));
        for (BlockPos p : members) { if (out.size() >= CHUNKS) break; out.add(ChunkPos.pack(p.getX() >> 4, p.getZ() >> 4)); }
        return out;
    }

    static @Nullable Container slots(BlockEntity be) { return be instanceof Container c && c.getContainerSize() > 0 ? c : null; }
}
