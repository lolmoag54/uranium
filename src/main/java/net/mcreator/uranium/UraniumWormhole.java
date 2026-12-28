package net.mcreator.uranium;

import java.util.Set;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.component.DataComponents;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Trou de ver de poche (2026-12-27, demande de Paul) : teleporteur portatif fait avec le trou noir de Ylem. Code personnalise verrouille.
 *  - Clic droit : la liste des teleporteurs decouverts, comme devant un vrai teleporteur (TeleporteurSystem), toutes dimensions.
 *  - Accroupi + clic droit sur un bloc : retient cet endroit. Accroupi + clic droit en l'air : y retourne.
 * Un voyage coute COST FE pris dans un coeur d'energie a portee, sinon un lingot de plutonium du sac. Rien n'est pris si le voyage est impossible.
 * Refuse dans les salles et les mondes des boss, au depart comme a l'arrivee.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumWormhole {
    static final String ID = "pocket_wormhole";
    static final long COST = 1_000_000;
    static final int COOLDOWN = 200;

    private UraniumWormhole() {}

    static boolean forbidden(ResourceKey<Level> d) { return d.equals(UraniumArenas.KEY) || d.equals(UraniumGroundZero.KEY) || d.equals(UraniumEmpyrean.KEY) || d.equals(UraniumGenesis.KEY); }

    /** L'objet pret a servir, dans une main ; EMPTY sinon. */
    static ItemStack held(ServerPlayer p) {
        for (ItemStack s : new ItemStack[]{p.getMainHandItem(), p.getOffhandItem()}) if (UraniumBosses.holds(s, ID) && !p.getCooldowns().isOnCooldown(s)) return s;
        return ItemStack.EMPTY;
    }

    /** Fait payer le voyage. A appeler en dernier, quand il est certain. */
    static boolean pay(ServerPlayer p) {
        ItemStack s = held(p);
        if (s.isEmpty()) return false;
        if (!p.hasInfiniteMaterials()) {
            ServerLevel l = (ServerLevel) p.level();
            UraniumPower.Core c = UraniumPower.nearest(l, p.blockPosition());
            if (c != null && c.fe >= COST) c.take(COST, l.getGameTime());
            else {
                int slot = p.getInventory().findSlotMatchingItem(new ItemStack(UraniumReactor.item("plutoniumingot")));
                if (slot < 0) return false;
                p.getInventory().getItem(slot).shrink(1);
            }
        }
        p.getCooldowns().addCooldown(s, COOLDOWN);
        return true;
    }

    private static void say(ServerPlayer p, String s, ChatFormatting c) { p.sendOverlayMessage(Component.literal(s).withStyle(c)); }

    private static boolean ready(PlayerInteractEvent e) { return UraniumBosses.holds(e.getItemStack(), ID); }

    @SubscribeEvent
    public static void onBlock(PlayerInteractEvent.RightClickBlock e) {
        if (!ready(e) || !e.getEntity().isShiftKeyDown()) return; // debout, le bloc vise garde son clic
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        BlockPos at = e.getPos().relative(e.getFace() == null ? net.minecraft.core.Direction.UP : e.getFace());
        if (forbidden(l.dimension())) { say(p, "Space is too thin here to remember this place.", ChatFormatting.RED); return; }
        if (spot(l, at) == null) { say(p, "Not enough room to stand here.", ChatFormatting.RED); return; }
        CustomData.update(DataComponents.CUSTOM_DATA, e.getItemStack(), t -> { t.putString("dim", l.dimension().identifier().toString()); t.putLong("pos", at.asLong()); });
        UraniumBosses.sound(l, Vec3.atCenterOf(at), "block.respawn_anchor.charge", 1, 1.4f);
        say(p, "Anchor set: " + at.toShortString(), ChatFormatting.LIGHT_PURPLE);
    }

    @SubscribeEvent
    public static void onAir(PlayerInteractEvent.RightClickItem e) {
        if (!ready(e)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        if (forbidden(l.dimension())) { say(p, "It cannot open here.", ChatFormatting.RED); return; }
        if (held(p).isEmpty()) { say(p, "The wormhole is still closing.", ChatFormatting.GRAY); return; }
        if (!p.isShiftKeyDown()) { TeleporteurNetwork.sendList(p, null, null); return; }
        GlobalPos g = anchor(e.getItemStack());
        ServerLevel to = g == null ? null : l.getServer().getLevel(g.dimension());
        if (to == null) { say(p, "No anchor yet: sneak and right-click a block.", ChatFormatting.YELLOW); return; }
        to.getChunkAt(g.pos()); // la zone doit etre chargee avant de regarder s'il y a de la place
        BlockPos at = spot(to, g.pos());
        if (at == null) { say(p, "Something fills the anchor point now.", ChatFormatting.RED); return; }
        if (!pay(p)) { say(p, "Needs 1 M FE from an energy core in range, or a plutonium ingot.", ChatFormatting.RED); return; }
        fold(l, p.position());
        p.teleportTo(to, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, Set.of(), p.getYRot(), p.getXRot(), false);
        p.resetFallDistance();
        fold(to, p.position());
    }

    static GlobalPos anchor(ItemStack s) {
        var t = s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        Identifier d = Identifier.tryParse(t.getStringOr("dim", ""));
        return !t.contains("pos") || d == null ? null : GlobalPos.of(ResourceKey.create(Registries.DIMENSION, d), BlockPos.of(t.getLongOr("pos", 0)));
    }

    /** L'endroit lui-meme ou jusqu'a 3 blocs au-dessus : deux cases libres sur un sol, sans lave. null sinon. */
    static BlockPos spot(ServerLevel l, BlockPos p) {
        for (int i = 0; i < 4; i++) {
            BlockPos q = p.above(i);
            if (free(l, q) && free(l, q.above()) && !l.getBlockState(q.below()).getCollisionShape(l, q.below()).isEmpty()) return q;
        }
        return null;
    }

    private static boolean free(ServerLevel l, BlockPos q) { BlockState s = l.getBlockState(q); return l.isInWorldBounds(q) && s.getCollisionShape(l, q).isEmpty() && s.getFluidState().isEmpty(); }

    private static void fold(ServerLevel l, Vec3 p) {
        Vec3 c = p.add(0, 1, 0);
        UraniumVfx.fx(l, "wormhole/pull", c);
        UraniumBosses.fx(l, UraniumBosses.IMPLODE, c, 3, 0, 0, 14, 0x9A5CFF);
        UraniumVfx.puffs(l, ParticleTypes.REVERSE_PORTAL, c.x, c.y, c.z, 60, 0.3, 0.6, 0.3, 0.2);
        UraniumBosses.sound(l, c, "entity.enderman.teleport", 0.8f, 0.5f);
        UraniumBosses.sound(l, c, "block.end_portal.spawn", 0.25f, 1.8f);
    }
}
