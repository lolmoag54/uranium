package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * Pitchblende : le minerai d'uranium (pierre et ardoise) en lache parfois un morceau en plus (2026-12-26). Code personnalise verrouille :
 * une table de butin serait reecrite par MCreator a chaque « Regenerate Code ».
 * Le minerai se ramasse et se repose tel quel : ceux qu'un joueur a poses sont retenus dans leur portion de monde et ne donnent rien,
 * sinon un seul bloc de minerai suffirait pour en fabriquer a l'infini.
 * shortcut: un minerai pose puis deplace par un piston redevient « naturel », a revoir si quelqu'un en abuse.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumPitchblende {
    private UraniumPitchblende() {}

    /** Chance par minerai, et ce qu'ajoute chaque niveau de Fortune. */
    static final double CHANCE = 0.15, FORTUNE = 0.05;
    static final AttachmentType<List<Long>> PLACED = AttachmentType.<List<Long>>builder(() -> List.of()).serialize(Codec.LONG.listOf().fieldOf("ores")).build();

    static boolean ore(BlockState s) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(s.getBlock());
        return id.getNamespace().equals(UraniumBosses.MODID) && (id.getPath().equals("rawuranium") || id.getPath().equals("rawuranium_deepslate"));
    }

    @SubscribeEvent
    public static void register(RegisterEvent e) { e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "placed_uranium_ore"), () -> PLACED); }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !(e.getEntity() instanceof Player) || !ore(e.getPlacedBlock())) return;
        ChunkAccess c = l.getChunk(e.getPos());
        List<Long> t = new ArrayList<>(c.getData(PLACED));
        if (t.contains(e.getPos().asLong())) return;
        t.add(e.getPos().asLong());
        c.setData(PLACED, List.copyOf(t));
    }

    /** Ce minerai avait-il ete pose par un joueur ? L'oublie au passage. */
    static boolean forget(ServerLevel l, BlockPos p) {
        ChunkAccess c = l.getChunk(p);
        List<Long> t = c.getData(PLACED);
        if (!t.contains(p.asLong())) return false;
        List<Long> n = new ArrayList<>(t);
        n.remove(p.asLong());
        c.setData(PLACED, List.copyOf(n));
        return true;
    }

    @SubscribeEvent
    public static void onDrops(BlockDropsEvent e) {
        if (!ore(e.getState())) return;
        ServerLevel l = e.getLevel();
        if (forget(l, e.getPos()) || e.getDrops().isEmpty()) return; // pose par un joueur, ou casse sans le bon outil
        int f = e.getTool().getEnchantmentLevel(l.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE));
        if (l.getRandom().nextDouble() >= CHANCE + FORTUNE * f) return;
        BlockPos p = e.getPos();
        ItemEntity i = new ItemEntity(l, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, new ItemStack(UraniumBosses.item("penchblende")));
        i.setDefaultPickUpDelay();
        e.getDrops().add(i);
    }
}
