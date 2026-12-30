package net.mcreator.uranium;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@EventBusSubscriber(modid = TeleporteurSystem.MOD_ID)
public class TeleporteurSystem {

    public static final String MOD_ID = "uranium";
    public static final int TELEPORT_ENERGY_COST = 10000;
    public static final int MAX_ENERGY = 50000;
    public static final int DISCOVERY_RADIUS = 16;
    /** Distance maximale entre le joueur et le téléporteur de départ. */
    public static final int USE_RADIUS = 8;

    public static boolean isTeleporteurBlock(BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id != null && id.getNamespace().equals(MOD_ID) && id.getPath().equals("teleporteur");
    }

    /**
     * ✅ Nouveau helper : vrai SEULEMENT si le téléporteur peut fonctionner
     *    (au moins TELEPORT_ENERGY_COST FE disponibles).
     */
    static boolean hasSufficientEnergy(ServerLevel level, BlockPos pos) {
        EnergyHandler handler = getEnergyHandler(level, pos);
        return UraniumWorkshops.free(level, pos) && handler != null && handler.getAmountAsInt() >= TELEPORT_ENERGY_COST;
    }

    @SubscribeEvent
    public static void onPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(TeleporteurListPayload.TYPE, TeleporteurListPayload.STREAM_CODEC, TeleporteurListPayload::handleClient);
        registrar.playToServer(TeleporteurTeleportPayload.TYPE, TeleporteurTeleportPayload.STREAM_CODEC, TeleporteurTeleportPayload::handleServer);
        registrar.playToServer(TeleporteurRenamePayload.TYPE, TeleporteurRenamePayload.STREAM_CODEC, TeleporteurRenamePayload::handleServer);
        registrar.playToServer(TeleporteurForgetPayload.TYPE, TeleporteurForgetPayload.STREAM_CODEC, TeleporteurForgetPayload::handleServer);
        registrar.playToServer(TeleporteurRefreshPayload.TYPE, TeleporteurRefreshPayload.STREAM_CODEC, TeleporteurRefreshPayload::handleServer);
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("teleporteur")
                .then(Commands.literal("list").executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    TeleporteurNetwork.sendList(player, null, null);
                    return 1;
                }))
                .then(Commands.literal("tp")
                        .then(Commands.argument("name", StringArgumentType.string())
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    TeleporteurNetwork.teleportByName(player, StringArgumentType.getString(ctx, "name"));
                                    return 1;
                                }))));
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (!isTeleporteurBlock(event.getPlacedBlock())) return;
        BlockPos pos = event.getPos();

        String name = "Teleporter_" + pos.getX() + "_" + pos.getY() + "_" + pos.getZ();
        TeleporteurNetwork.register(sl, pos, name, sp.getUUID());
        discoverWithEffect(sp, sl, pos, name);

        // ✅ Utilise le seuil TELEPORT_ENERGY_COST
        updateOnProperty(sl, pos, hasSufficientEnergy(sl, pos));
    }

    /** En dernier : une casse refusée par une protection ne doit rien effacer. */
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void onBlockBreak(BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (!isTeleporteurBlock(event.getState())) return;
        TeleporteurNetwork.purge(sl.dimension(), event.getPos());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        if (!isTeleporteurBlock(level.getBlockState(event.getPos()))) return;
        if (event.getEntity().isSecondaryUseActive()) return; // accroupi : on peut poser un bloc contre
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!(level instanceof ServerLevel sl) || !(event.getEntity() instanceof ServerPlayer sp)) return;

        BlockPos pos = event.getPos();
        TeleporteurEntry existing = TeleporteurNetwork.findByPos(sl, pos);
        if (existing == null) {
            TeleporteurNetwork.register(sl, pos, "Teleporter_" + pos.getX() + "_" + pos.getY() + "_" + pos.getZ(), sp.getUUID());
            existing = TeleporteurNetwork.findByPos(sl, pos);
        }
        discoverWithEffect(sp, sl, pos, existing.name());
        updateOnProperty(sl, pos, hasSufficientEnergy(sl, pos));
        TeleporteurNetwork.sendList(sp, sl, pos); // l'énergie est prise au départ, pas à l'ouverture
    }

    /**
     * ✅ Tick serveur plus réactif : 10 ticks (0,5 s) au lieu de 20.
     *    Seuil changé : >= TELEPORT_ENERGY_COST au lieu de > 0.
     */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 10 != 0) return;
        if (TeleporteurNetwork.dirty) TeleporteurNetwork.save(server);

        for (ServerLevel sl : server.getAllLevels()) {
            Map<BlockPos, TeleporteurEntry> map = TeleporteurNetwork.ENTRIES.get(sl.dimension());
            if (map == null || map.isEmpty()) continue;

            for (TeleporteurEntry e : List.copyOf(map.values())) {
                if (!sl.isLoaded(e.pos())) continue;
                if (!isTeleporteurBlock(sl.getBlockState(e.pos()))) { // explosion, /setblock…
                    TeleporteurNetwork.purge(sl.dimension(), e.pos());
                    continue;
                }
                boolean sufficient = hasSufficientEnergy(sl, e.pos());
                updateOnProperty(sl, e.pos(), sufficient);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;
        ServerLevel sl = (ServerLevel) sp.level();
        if (sl.getGameTime() % 20 != 0) return;

        UUID uid = sp.getUUID();
        BlockPos pp = sp.blockPosition();
        int r2 = DISCOVERY_RADIUS * DISCOVERY_RADIUS;
        Identifier dimId = sl.dimension().identifier();

        Map<BlockPos, TeleporteurEntry> map = TeleporteurNetwork.ENTRIES.get(sl.dimension());
        if (map == null) return;

        for (TeleporteurEntry e : map.values()) {
            if (TeleporteurNetwork.isDiscovered(uid, dimId, e.pos())) continue;
            if (e.pos().distSqr(pp) > r2) TeleporteurNetwork.unmute(uid, dimId, e.pos());
            else if (!TeleporteurNetwork.isMuted(uid, dimId, e.pos())) discoverWithEffect(sp, sl, e.pos(), e.name());
        }
    }

    private static boolean discoverWithEffect(ServerPlayer player, ServerLevel level, BlockPos pos, String name) {
        UUID uid = player.getUUID();
        Identifier dimId = level.dimension().identifier();
        boolean isNew = TeleporteurNetwork.discover(uid, dimId, pos);
        if (!isNew) return false;

        player.sendSystemMessage(
                Component.literal("§a◆ §7Teleporter discovered: §f" + name),
                true);

        // Seul le joueur qui découvre entend et voit l'effet.
        notifySound(player, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.5f, 1.4f);
        notifySound(player, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, 0.3f, 1.7f);
        UraniumVfx.puffs(level, player, ParticleTypes.ELECTRIC_SPARK, false, false, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 16, 0.5, 0.5, 0.5, 0.08);
        UraniumVfx.puffs(level, player, ParticleTypes.END_ROD, false, false, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 8, 0.3, 0.35, 0.3, 0.03);

        return true;
    }

    private static void notifySound(ServerPlayer player, BlockPos pos, SoundEvent sound, float volume, float pitch) {
        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(sound),
                SoundSource.PLAYERS, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, volume, pitch, player.getRandom().nextLong()));
    }

    static void updateOnProperty(ServerLevel level, BlockPos pos, boolean on) {
        BlockState state = level.getBlockState(pos);
        if (!isTeleporteurBlock(state)) return;

        for (Property<?> prop : state.getProperties()) {
            if (prop.getName().equals("on") && prop instanceof BooleanProperty boolProp) {
                boolean current = state.getValue(boolProp);
                if (current != on) {
                    level.setBlock(pos, state.setValue(boolProp, on), 3);
                }
                return;
            }
        }
    }

    static boolean consumeStoredEnergy(ServerLevel level, BlockPos pos) {
        EnergyHandler handler = getEnergyHandler(level, pos);
        if (handler == null || !UraniumWorkshops.free(level, pos)) return false;
        try (Transaction tx = Transaction.openRoot()) {
            if (handler.getAmountAsInt() < TELEPORT_ENERGY_COST) return false;
            int extracted = handler.extract(TELEPORT_ENERGY_COST, tx);
            if (extracted >= TELEPORT_ENERGY_COST) {
                tx.commit();
                return true;
            }
            return false;
        }
    }

    static EnergyHandler getEnergyHandler(ServerLevel level, BlockPos pos) {
        EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, pos, null);
        if (handler == null) {
            for (Direction dir : Direction.values()) {
                handler = level.getCapability(Capabilities.Energy.BLOCK, pos, dir);
                if (handler != null) break;
            }
        }
        return handler;
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) { TeleporteurNetwork.load(event.getServer()); }
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) { TeleporteurNetwork.save(event.getServer()); }
}

/** « owner » est null si le poseur est inconnu : tout le monde peut alors renommer. */
record TeleporteurEntry(String name, BlockPos pos, ResourceKey<Level> dimension, UUID owner) {}
/** Une ligne de l'écran. */
record TeleporteurRow(String name, BlockPos pos, ResourceKey<Level> dimension, String owner) {}
record SpawnResult(BlockPos pos, float yRot) {}

class TeleporteurNetwork {

    static final Map<ResourceKey<Level>, Map<BlockPos, TeleporteurEntry>> ENTRIES = new HashMap<>();
    private static final Map<UUID, Set<String>> DISCOVERED = new HashMap<>();
    /** Oubliés alors que le joueur était à côté : redécouverts seulement après s'être éloigné. Non sauvegardé. */
    private static final Map<UUID, Set<String>> MUTED = new HashMap<>();
    /** Quelque chose a changé depuis la dernière sauvegarde. */
    static boolean dirty;

    private static Path getSavePath(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("uranium_teleporteurs.dat");
    }

    private static String key(Identifier dim, BlockPos pos) {
        return dim + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    static boolean discover(UUID uid, Identifier dim, BlockPos pos) {
        Set<String> set = DISCOVERED.computeIfAbsent(uid, k -> new HashSet<>());
        unmute(uid, dim, pos);
        return set.add(key(dim, pos)) && (dirty = true);
    }

    static boolean isDiscovered(UUID uid, Identifier dim, BlockPos pos) {
        Set<String> set = DISCOVERED.get(uid);
        return set != null && set.contains(key(dim, pos));
    }

    static boolean isMuted(UUID uid, Identifier dim, BlockPos pos) {
        Set<String> set = MUTED.get(uid);
        return set != null && set.contains(key(dim, pos));
    }

    static void unmute(UUID uid, Identifier dim, BlockPos pos) {
        Set<String> set = MUTED.get(uid);
        if (set != null) set.remove(key(dim, pos));
    }

    /** Le bloc n'existe plus : retire l'entrée et sa découverte, pour tout le monde. */
    static void purge(ResourceKey<Level> dim, BlockPos pos) {
        Map<BlockPos, TeleporteurEntry> map = ENTRIES.get(dim);
        if (map != null) map.remove(pos);
        String k = key(dim.identifier(), pos);
        DISCOVERED.values().forEach(set -> set.remove(k));
        MUTED.values().forEach(set -> set.remove(k));
        dirty = true;
    }

    /** Retire un téléporteur de la liste personnelle ; le bloc reste. */
    static void forget(ServerPlayer player, BlockPos pos, Identifier dim) {
        Set<String> set = DISCOVERED.get(player.getUUID());
        if (set == null || !set.remove(key(dim, pos))) return;
        MUTED.computeIfAbsent(player.getUUID(), k -> new HashSet<>()).add(key(dim, pos));
        dirty = true;
    }

    static void register(ServerLevel level, BlockPos pos, String name, UUID owner) {
        ENTRIES.computeIfAbsent(level.dimension(), k -> new HashMap<>())
                .put(pos, new TeleporteurEntry(name, pos, level.dimension(), owner));
        dirty = true;
    }

    static TeleporteurEntry findByPos(ServerLevel level, BlockPos pos) {
        Map<BlockPos, TeleporteurEntry> map = ENTRIES.get(level.dimension());
        return map != null ? map.get(pos) : null;
    }

    private static boolean isAdmin(ServerPlayer player) {
        return player.hasInfiniteMaterials() || player.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER);
    }

    private static boolean canRename(ServerPlayer player, TeleporteurEntry e) {
        return e.owner() == null || e.owner().equals(player.getUUID()) || isAdmin(player);
    }

    /** Vrai si le joueur est à côté de ce téléporteur, dans la même dimension. */
    static boolean near(ServerPlayer player, ResourceKey<Level> dim, BlockPos pos) {
        return player.level().dimension().equals(dim)
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= TeleporteurSystem.USE_RADIUS * TeleporteurSystem.USE_RADIUS;
    }

    private static List<TeleporteurEntry> discovered(UUID uid) {
        List<TeleporteurEntry> list = new ArrayList<>();
        for (Map<BlockPos, TeleporteurEntry> map : ENTRIES.values())
            for (TeleporteurEntry e : map.values())
                if (isDiscovered(uid, e.dimension().identifier(), e.pos())) list.add(e);
        return list;
    }

    private static String ownerName(MinecraftServer server, UUID owner) {
        return owner == null ? "Unknown" : server.services().nameToIdCache().get(owner).map(net.minecraft.server.players.NameAndId::name).orElse("Unknown");
    }

    static void sendList(ServerPlayer player, ServerLevel sourceLevel, BlockPos sourcePos) {
        MinecraftServer server = player.level().getServer();
        TeleporteurEntry source = sourceLevel != null && sourcePos != null ? findByPos(sourceLevel, sourcePos) : null;
        int sourceEnergy = 0;
        if (source != null) {
            EnergyHandler handler = TeleporteurSystem.getEnergyHandler(sourceLevel, sourcePos);
            if (handler != null) sourceEnergy = handler.getAmountAsInt();
        }

        // Même dimension d'abord, du plus proche au plus loin ; les autres dimensions à la fin.
        List<TeleporteurEntry> list = discovered(player.getUUID());
        list.remove(source);
        ResourceKey<Level> here = player.level().dimension();
        list.sort(Comparator.comparing((TeleporteurEntry e) -> !e.dimension().equals(here))
                .thenComparing(e -> e.dimension().equals(here) ? "" : e.dimension().identifier().toString())
                .thenComparingDouble(e -> e.dimension().equals(here) ? e.pos().distSqr(player.blockPosition()) : 0)
                .thenComparing(TeleporteurEntry::name));
        List<TeleporteurRow> rows = new ArrayList<>();
        for (TeleporteurEntry e : list) rows.add(new TeleporteurRow(e.name(), e.pos(), e.dimension(), ownerName(server, e.owner())));

        PacketDistributor.sendToPlayer(player, new TeleporteurListPayload(rows, source == null ? null : sourcePos,
                source == null ? null : source.dimension().identifier(), source == null ? "" : source.name(), sourceEnergy,
                source == null ? "" : ownerName(server, source.owner()), source != null && canRename(player, source)));
    }

    private static void refuse(ServerPlayer player, String message) {
        player.sendSystemMessage(Component.literal("§c" + message), true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.4f, 1.4f);
    }

    /**
     * Voyage vers un téléporteur découvert. « sourcePos » : téléporteur de départ, qui paie le trajet.
     * Sans départ à portée (commande), seul un opérateur ou un joueur en créatif voyage, gratuitement.
     */
    static void teleportToPos(ServerPlayer player, BlockPos pos, Identifier dimId, BlockPos sourcePos) {
        ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, dimId);
        if (!isDiscovered(player.getUUID(), dimId, pos)) return;
        ServerLevel cur = (ServerLevel) player.level();
        ServerLevel targetLevel = cur.getServer().getLevel(dimKey);
        if (targetLevel == null) return;
        if (!TeleporteurSystem.isTeleporteurBlock(targetLevel.getBlockState(pos))) {
            purge(dimKey, pos);
            refuse(player, "This teleporter no longer exists");
            return;
        }
        if (!UraniumWorkshops.free(targetLevel, pos)) {
            refuse(player, "The frame of this teleporter is not complete");
            return;
        }
        boolean fromSource = sourcePos != null && !sourcePos.equals(pos) && near(player, cur.dimension(), sourcePos) && findByPos(cur, sourcePos) != null
                && TeleporteurSystem.isTeleporteurBlock(cur.getBlockState(sourcePos));
        boolean pocket = sourcePos == null && !UraniumWormhole.held(player).isEmpty() && !UraniumWormhole.forbidden(cur.dimension()); // trou de ver de poche
        if (!fromSource && !pocket && !(sourcePos == null && isAdmin(player))) {
            refuse(player, "Move closer to a teleporter");
            return;
        }
        SpawnResult spawn = findFrontSpawn(targetLevel, pos, player.getDirection());
        if (spawn == null) {
            refuse(player, "No room to appear there");
            return;
        }
        // En dernier : rien n'est débité si le voyage est impossible.
        if (fromSource) {
            boolean paid = TeleporteurSystem.consumeStoredEnergy(cur, sourcePos);
            TeleporteurSystem.updateOnProperty(cur, sourcePos, TeleporteurSystem.hasSufficientEnergy(cur, sourcePos));
            if (!paid) {
                refuse(player, "Not enough energy");
                return;
            }
        }

        if (pocket && !UraniumWormhole.pay(player)) {
            refuse(player, "Needs 1 M FE in an energy core in range, or a plutonium ingot");
            return;
        }

        BlockPos fromPos = player.blockPosition();
        cur.playSound(null, fromPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 0.55f);
        cur.playSound(null, fromPos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.5f, 0.7f);
        cur.playSound(null, fromPos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.PLAYERS, 0.4f, 1.3f);

        UraniumVfx.puffs(cur, ParticleTypes.REVERSE_PORTAL,
                player.getX(), player.getY() + 1, player.getZ(),
                40, 0.3, 0.5, 0.3, 0.15);
        UraniumVfx.puffs(cur, ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1, player.getZ(),
                12, 0.4, 0.6, 0.4, 0.08);

        UraniumVfx.fx(cur, "teleport/out", player.position().add(0, 1, 0));
        UraniumBosses.later(2, () -> UraniumVfx.fx(targetLevel, "teleport/in", player.position().add(0, 1, 0)));
        player.teleportTo(targetLevel, spawn.pos().getX() + 0.5, spawn.pos().getY(), spawn.pos().getZ() + 0.5,
                Set.of(), spawn.yRot(), 0.0f, false);

        targetLevel.playSound(null, spawn.pos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 1.5f);
        targetLevel.playSound(null, spawn.pos(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.5f, 1.6f);
        targetLevel.playSound(null, spawn.pos(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.25f, 1.8f);

        UraniumVfx.puffs(targetLevel, ParticleTypes.PORTAL,
                spawn.pos().getX() + 0.5, spawn.pos().getY() + 1, spawn.pos().getZ() + 0.5,
                40, 0.4, 0.6, 0.4, 0.25);
        UraniumVfx.puffs(targetLevel, ParticleTypes.ELECTRIC_SPARK,
                spawn.pos().getX() + 0.5, spawn.pos().getY() + 1, spawn.pos().getZ() + 0.5,
                20, 0.5, 0.5, 0.5, 0.1);
    }

    /** Commande : le départ est le téléporteur le plus proche, s'il y en a un à portée. */
    static void teleportByName(ServerPlayer player, String name) {
        ServerLevel cur = (ServerLevel) player.level();
        for (TeleporteurEntry target : discovered(player.getUUID())) {
            if (!target.name().equals(name)) continue;
            BlockPos source = ENTRIES.getOrDefault(cur.dimension(), Map.of()).keySet().stream()
                    .filter(p -> !(p.equals(target.pos()) && target.dimension().equals(cur.dimension())) && near(player, cur.dimension(), p))
                    .min(Comparator.comparingDouble(p -> p.distSqr(player.blockPosition()))).orElse(null);
            teleportToPos(player, target.pos(), target.dimension().identifier(), source);
            return;
        }
        refuse(player, "Unknown teleporter: " + name);
    }

    static void rename(ServerPlayer player, BlockPos pos, Identifier dimId, String newName) {
        ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, dimId);
        Map<BlockPos, TeleporteurEntry> map = ENTRIES.get(dimKey);
        if (map == null) return;
        TeleporteurEntry old = map.get(pos);
        if (old == null || !near(player, dimKey, pos) || !canRename(player, old)) return;
        String trimmed = newName.trim();
        if (trimmed.isEmpty()) return;
        if (trimmed.length() > 32) trimmed = trimmed.substring(0, 32);
        map.put(pos, new TeleporteurEntry(trimmed, pos, dimKey, old.owner()));
        ServerLevel sl = (ServerLevel) player.level();
        save(sl.getServer());
        sendList(player, sl, pos);

        sl.playSound(null, pos, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.4f, 1.5f);
    }

    static void save(MinecraftServer server) {
        try {
            CompoundTag root = new CompoundTag();
            ListTag list = new ListTag();
            for (Map<BlockPos, TeleporteurEntry> map : ENTRIES.values()) {
                for (TeleporteurEntry e : map.values()) {
                    CompoundTag tag = new CompoundTag();
                    tag.putString("Name", e.name());
                    tag.putInt("X", e.pos().getX());
                    tag.putInt("Y", e.pos().getY());
                    tag.putInt("Z", e.pos().getZ());
                    tag.putString("Dim", e.dimension().identifier().toString());
                    if (e.owner() != null) tag.putString("Owner", e.owner().toString());
                    list.add(tag);
                }
            }
            root.put("Teleporteurs", list);

            ListTag discList = new ListTag();
            for (Map.Entry<UUID, Set<String>> entry : DISCOVERED.entrySet()) {
                UUID uid = entry.getKey();
                for (String k : entry.getValue()) {
                    String[] parts = k.split("\\|");
                    if (parts.length != 2) continue;
                    String dimStr = parts[0];
                    String[] coords = parts[1].split(",");
                    if (coords.length != 3) continue;
                    try {
                        CompoundTag t = new CompoundTag();
                        t.putString("Owner", uid.toString());
                        t.putString("Dim", dimStr);
                        t.putInt("X", Integer.parseInt(coords[0]));
                        t.putInt("Y", Integer.parseInt(coords[1]));
                        t.putInt("Z", Integer.parseInt(coords[2]));
                        discList.add(t);
                    } catch (NumberFormatException ignored) {}
                }
            }
            root.put("Discovered", discList);

            Path path = getSavePath(server);
            Files.createDirectories(path.getParent());
            NbtIo.writeCompressed(root, path);
            dirty = false;
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    static void load(MinecraftServer server) {
        try {
            ENTRIES.clear(); // avant tout : sinon les téléporteurs du monde précédent restent en mémoire
            DISCOVERED.clear();
            MUTED.clear();
            dirty = false;
            Path path = getSavePath(server);
            if (!Files.exists(path)) return;
            CompoundTag root = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());

            ListTag list = root.getList("Teleporteurs").orElseGet(ListTag::new);
            for (int i = 0; i < list.size(); i++) {
                Optional<CompoundTag> optTag = list.getCompound(i);
                if (optTag.isEmpty()) continue;
                CompoundTag tag = optTag.get();
                String name = tag.getString("Name").orElse("");
                int x = tag.getInt("X").orElse(0);
                int y = tag.getInt("Y").orElse(0);
                int z = tag.getInt("Z").orElse(0);
                String dimStr = tag.getString("Dim").orElse("minecraft:overworld");
                String ownerStr = tag.getString("Owner").orElse("");
                Identifier dimId = Identifier.parse(dimStr);
                ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, dimId);
                UUID owner = null; // anciennes sauvegardes : propriétaire parfois absent
                try { owner = UUID.fromString(ownerStr); } catch (IllegalArgumentException ignored) {}
                BlockPos pos = new BlockPos(x, y, z);
                ENTRIES.computeIfAbsent(dimKey, k -> new HashMap<>())
                        .put(pos, new TeleporteurEntry(name, pos, dimKey, owner));
            }

            ListTag discList = root.getList("Discovered").orElseGet(ListTag::new);
            for (int i = 0; i < discList.size(); i++) {
                Optional<CompoundTag> optTag = discList.getCompound(i);
                if (optTag.isEmpty()) continue;
                CompoundTag tag = optTag.get();
                String ownerStr = tag.getString("Owner").orElse("");
                if (ownerStr.isEmpty()) continue;
                try {
                    UUID uid = UUID.fromString(ownerStr);
                    String dimStr = tag.getString("Dim").orElse("minecraft:overworld");
                    Identifier dimId = Identifier.parse(dimStr);
                    int x = tag.getInt("X").orElse(0);
                    int y = tag.getInt("Y").orElse(0);
                    int z = tag.getInt("Z").orElse(0);
                    discover(uid, dimId, new BlockPos(x, y, z));
                } catch (IllegalArgumentException ignored) {}
            }
            dirty = false;
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private static SpawnResult findFrontSpawn(ServerLevel level, BlockPos teleporterPos, Direction playerDir) {
        BlockState state = level.getBlockState(teleporterPos);
        Direction blockFacing = getHorizontalFacing(state);
        if (blockFacing != null) {
            BlockPos frontPos = teleporterPos.relative(blockFacing);
            if (isSpawnable(level, frontPos)) return new SpawnResult(frontPos, blockFacing.getOpposite().toYRot());
        }
        if (playerDir != null && playerDir.getAxis().isHorizontal()) {
            BlockPos preferred = teleporterPos.relative(playerDir.getOpposite());
            if (isSpawnable(level, preferred)) return new SpawnResult(preferred, playerDir.toYRot());
        }
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockPos candidate = teleporterPos.relative(dir);
            if (isSpawnable(level, candidate)) return new SpawnResult(candidate, dir.getOpposite().toYRot());
        }
        BlockPos above = teleporterPos.above();
        if (isSpawnable(level, above)) return new SpawnResult(above, playerDir != null ? playerDir.toYRot() : 0f);
        return null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Direction getHorizontalFacing(BlockState state) {
        for (Property prop : state.getProperties()) {
            if (Direction.class.isAssignableFrom(prop.getValueClass())) {
                Object val = state.getValue(prop);
                if (val instanceof Direction dir && dir.getAxis().isHorizontal()) return dir;
            }
        }
        return null;
    }

    private static boolean isSpawnable(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isSolid();
    }
}

record TeleporteurListPayload(List<TeleporteurRow> entries, BlockPos sourcePos, Identifier sourceDim, String sourceName, int sourceEnergy, String sourceOwner, boolean canRename)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TeleporteurListPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TeleporteurSystem.MOD_ID, "teleporteur_list"));

    public static final StreamCodec<FriendlyByteBuf, TeleporteurListPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeVarInt(payload.entries().size());
                        for (TeleporteurRow e : payload.entries()) {
                            buf.writeUtf(e.name());
                            buf.writeBlockPos(e.pos());
                            buf.writeIdentifier(e.dimension().identifier());
                            buf.writeUtf(e.owner());
                        }
                        buf.writeBoolean(payload.sourcePos() != null);
                        if (payload.sourcePos() != null) {
                            buf.writeBlockPos(payload.sourcePos());
                            buf.writeIdentifier(payload.sourceDim());
                            buf.writeUtf(payload.sourceName() == null ? "" : payload.sourceName());
                            buf.writeVarInt(payload.sourceEnergy());
                            buf.writeUtf(payload.sourceOwner());
                            buf.writeBoolean(payload.canRename());
                        }
                    },
                    buf -> {
                        int size = buf.readVarInt();
                        List<TeleporteurRow> list = new ArrayList<>(size);
                        for (int i = 0; i < size; i++) {
                            String name = buf.readUtf();
                            BlockPos pos = buf.readBlockPos();
                            Identifier loc = buf.readIdentifier();
                            String owner = buf.readUtf();
                            list.add(new TeleporteurRow(name, pos, ResourceKey.create(Registries.DIMENSION, loc), owner));
                        }
                        BlockPos sourcePos = null;
                        Identifier sourceDim = null;
                        String sourceName = "";
                        int sourceEnergy = 0;
                        String sourceOwner = "";
                        boolean canRename = false;
                        if (buf.readBoolean()) {
                            sourcePos = buf.readBlockPos();
                            sourceDim = buf.readIdentifier();
                            sourceName = buf.readUtf();
                            sourceEnergy = buf.readVarInt();
                            sourceOwner = buf.readUtf();
                            canRename = buf.readBoolean();
                        }
                        return new TeleporteurListPayload(list, sourcePos, sourceDim, sourceName, sourceEnergy, sourceOwner, canRename);
                    });

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleClient(TeleporteurListPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> TeleporteurScreen.open(payload)); // le corps est dans l'ecran : un serveur dedie n'a pas les classes client
    }
}

record TeleporteurRefreshPayload(BlockPos sourcePos, Identifier sourceDim) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TeleporteurRefreshPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TeleporteurSystem.MOD_ID, "teleporteur_refresh"));
    public static final StreamCodec<FriendlyByteBuf, TeleporteurRefreshPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> { buf.writeBlockPos(payload.sourcePos()); buf.writeIdentifier(payload.sourceDim()); },
                    buf -> new TeleporteurRefreshPayload(buf.readBlockPos(), buf.readIdentifier()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleServer(TeleporteurRefreshPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) {
                ServerLevel cur = (ServerLevel) sp.level();
                ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, payload.sourceDim());
                ServerLevel srcLevel = cur.getServer().getLevel(dimKey);
                if (srcLevel != null && TeleporteurNetwork.near(sp, dimKey, payload.sourcePos())) TeleporteurNetwork.sendList(sp, srcLevel, payload.sourcePos());
            }
        });
    }
}

/** Oublier un téléporteur : il quitte la liste personnelle, le bloc reste. */
record TeleporteurForgetPayload(BlockPos pos, Identifier dim) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TeleporteurForgetPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TeleporteurSystem.MOD_ID, "teleporteur_forget"));
    public static final StreamCodec<FriendlyByteBuf, TeleporteurForgetPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> { buf.writeBlockPos(payload.pos()); buf.writeIdentifier(payload.dim()); },
                    buf -> new TeleporteurForgetPayload(buf.readBlockPos(), buf.readIdentifier()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleServer(TeleporteurForgetPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) TeleporteurNetwork.forget(sp, payload.pos(), payload.dim());
        });
    }
}

/** « source » : téléporteur de départ, null depuis /teleporteur list. */
record TeleporteurTeleportPayload(BlockPos pos, Identifier dim, BlockPos source) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TeleporteurTeleportPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TeleporteurSystem.MOD_ID, "teleporteur_tp"));
    public static final StreamCodec<FriendlyByteBuf, TeleporteurTeleportPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> { buf.writeBlockPos(payload.pos()); buf.writeIdentifier(payload.dim()); buf.writeNullable(payload.source(), (b, p) -> b.writeBlockPos(p)); },
                    buf -> new TeleporteurTeleportPayload(buf.readBlockPos(), buf.readIdentifier(), buf.readNullable(b -> b.readBlockPos())));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleServer(TeleporteurTeleportPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) TeleporteurNetwork.teleportToPos(sp, payload.pos(), payload.dim(), payload.source());
        });
    }
}

record TeleporteurRenamePayload(BlockPos pos, Identifier dim, String newName) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TeleporteurRenamePayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TeleporteurSystem.MOD_ID, "teleporteur_rename"));
    public static final StreamCodec<FriendlyByteBuf, TeleporteurRenamePayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> { buf.writeBlockPos(payload.pos()); buf.writeIdentifier(payload.dim()); buf.writeUtf(payload.newName()); },
                    buf -> new TeleporteurRenamePayload(buf.readBlockPos(), buf.readIdentifier(), buf.readUtf()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleServer(TeleporteurRenamePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) TeleporteurNetwork.rename(sp, payload.pos(), payload.dim(), payload.newName());
        });
    }
}

// ═══════════════════════════════════════════════════════════════════
//      ÉCRAN HOLOGRAPHIQUE FUTURISTE — (inchangé par rapport à la dernière version)
// ═══════════════════════════════════════════════════════════════════
class TeleporteurScreen extends Screen {
    static void open(TeleporteurListPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof TeleporteurScreen ts
                && Objects.equals(ts.getSourcePos(), payload.sourcePos())) {
            ts.updateData(payload.entries(), payload.sourceName(), payload.sourceEnergy());
            ts.sourceOwner = payload.sourceOwner();
        } else {
            mc.setScreen(new TeleporteurScreen(payload.entries(), payload.sourcePos(),
                    payload.sourceDim(), payload.sourceName(), payload.sourceEnergy(), payload.sourceOwner(), payload.canRename()));
        }
    }


    private static final int SCRIM          = 0x80000000;
    private static final int PANEL          = 0xFF0E1015;
    private static final int PANEL_ELEV     = 0xFF181C22;
    private static final int ROW            = 0xFF14171C;
    private static final int ROW_HOVER      = 0xFF22262E;
    private static final int INPUT_BG       = 0xFF0A0C0F;
    private static final int BADGE_BG       = 0xFF262A31;
    private static final int BORDER_DIM     = 0xFF252830;
    private static final int BORDER         = 0xFF3A3F48;
    private static final int BORDER_LIGHT   = 0xFF555B66;
    private static final int BORDER_BRIGHT  = 0xFF7A8290;
    private static final int TXT_FAINT      = 0xFF7A808C;
    private static final int TXT_DIM        = 0xFF8F95A0;
    private static final int TXT            = 0xFFB4B9C2;
    private static final int TXT_BRIGHT     = 0xFFEBEEF2;
    private static final int TXT_WHITE      = 0xFFFFFFFF;
    private static final int ACCENT         = 0xFFF0A800;
    private static final int OK             = 0xFF4ADE80;
    private static final int DANGER         = 0xFFEF4444;
    private static final int PAD = 14;
    private static final int TITLE_H = 24;
    private static final int LABEL_H = 10;
    private static final int LABEL_GAP = 4;
    private static final int SECTION_GAP = 10;
    private static final int CURRENT_BOX_H = 46;
    private static final int INPUT_H = 20;
    private static final int OUTER_INPUT_H = INPUT_H + 4;
    private static final int BTN_W = 76;
    private static final int ROW_H = 22;
    private static final int ROW_GAP = 2;
    private static final int BADGE_S = 16;
    private static final int FOOTER_TEXT_H = 9;
    private static final int FOOTER_PAD = 8;
    /** Largeur du bouton « oublier », au bout de chaque ligne. */
    private static final int FORGET_W = 16;

    private int panelX, panelY, panelW, panelH;
    private int titleTextY;
    private int currentLabelY, currentBoxY;
    private int renameLabelY, renameOuterY, renameFieldY;
    private int destLabelY;
    private int listStartY, listEndY;
    private int footerLineY, footerTextY;
    private int inputX, inputW;
    private int btnX, btnY, btnH;
    private int visibleRows;

    private List<TeleporteurRow> entries;
    private String sourceOwner;
    private final boolean canRename;
    private String sourceName;
    private int sourceEnergy;
    private final BlockPos sourcePos;
    private final Identifier sourceDim;
    private int scrollOffset = 0;
    private EditBox nameField;
    private long lastRefreshTime = 0;
    private long screenOpenTime = 0;

    private int lastHoveredRow = -1;
    private boolean lastApplyHover = false;
    private boolean closingForTeleport = false;

    public TeleporteurScreen(List<TeleporteurRow> entries, BlockPos sourcePos, Identifier sourceDim,
                             String sourceName, int sourceEnergy, String sourceOwner, boolean canRename) {
        super(Component.literal("Teleporter Network"));
        this.entries = new ArrayList<>(entries);
        this.sourcePos = sourcePos;
        this.sourceDim = sourceDim;
        this.sourceName = sourceName == null ? "" : sourceName;
        this.sourceEnergy = sourceEnergy;
        this.sourceOwner = sourceOwner;
        this.canRename = canRename;
    }

    public BlockPos getSourcePos() { return sourcePos; }

    public void updateData(List<TeleporteurRow> newEntries, String newSourceName, int newEnergy) {
        this.entries = new ArrayList<>(newEntries);
        if (newSourceName != null && !newSourceName.isEmpty()) this.sourceName = newSourceName;
        this.sourceEnergy = newEnergy;
        int maxScroll = Math.max(0, entries.size() - visibleRows);
        if (scrollOffset > maxScroll) scrollOffset = maxScroll;
    }

    private static void playUISound(SoundEvent sound, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, volume, pitch));
    }

    @Override
    protected void init() {
        computeLayout();
        if (canRename) {
            nameField = new EditBox(this.font,
                    inputX + 6, renameFieldY + 4,
                    inputW - 12, INPUT_H - 6,
                    Component.literal("Name"));
            nameField.setValue(sourceName);
            nameField.setMaxLength(32);
            nameField.setBordered(false);
            nameField.setTextColor(TXT_WHITE);
            addRenderableWidget(nameField);
            this.setInitialFocus(nameField);
        }
        lastRefreshTime = System.currentTimeMillis();
        screenOpenTime = System.currentTimeMillis();
        lastHoveredRow = -1;
        lastApplyHover = false;

        playUISound(SoundEvents.UI_TOAST_IN, 0.35f, 0.85f);
        playUISound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.2f, 1.2f);
    }

    @Override
    public void onClose() {
        if (!closingForTeleport) {
            playUISound(SoundEvents.UI_TOAST_OUT, 0.3f, 1.0f);
        }
        super.onClose();
    }

    private void computeLayout() {
        int m = 12;
        panelW = 380;
        if (panelW > this.width - m * 2) panelW = this.width - m * 2;
        panelW = Math.max(280, panelW);

        int req = TITLE_H + SECTION_GAP;
        if (sourcePos != null) {
            req += LABEL_H + LABEL_GAP + CURRENT_BOX_H + SECTION_GAP;
            if (canRename) req += LABEL_H + LABEL_GAP + OUTER_INPUT_H + SECTION_GAP;
        }
        req += LABEL_H + LABEL_GAP;
        req += (ROW_H + ROW_GAP) * 5;
        req += FOOTER_PAD + 1 + FOOTER_TEXT_H + PAD;

        panelH = Math.min(req + 40, this.height - m * 2);
        panelH = Math.max(panelH, req - (ROW_H + ROW_GAP) * 3); // petit écran : deux destinations visibles au moins, la molette fait le reste
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        titleTextY = panelY + (TITLE_H - 8) / 2;

        int cy = panelY + TITLE_H + SECTION_GAP;
        if (sourcePos != null) {
            currentLabelY = cy;
            cy += LABEL_H + LABEL_GAP;
            currentBoxY = cy;
            cy += CURRENT_BOX_H + SECTION_GAP;

            if (canRename) {
                renameLabelY = cy;
                cy += LABEL_H + LABEL_GAP;
                renameOuterY = cy;
                renameFieldY = cy + 2;
                cy += OUTER_INPUT_H + SECTION_GAP;
            }
        }

        destLabelY = cy;
        cy += LABEL_H + LABEL_GAP;
        listStartY = cy;

        footerTextY = panelY + panelH - PAD - FOOTER_TEXT_H;
        footerLineY = footerTextY - FOOTER_PAD;
        listEndY = footerLineY - 6;

        int avail = Math.max(ROW_H, listEndY - listStartY);
        visibleRows = Math.max(1, avail / (ROW_H + ROW_GAP));

        inputX = panelX + PAD;
        inputW = panelW - PAD * 2 - BTN_W - 6;
        btnX = panelX + panelW - PAD - BTN_W;
        btnY = renameOuterY;
        btnH = OUTER_INPUT_H;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
        super.extractBackground(g, mx, my, pt);

        long now = System.currentTimeMillis();
        float pulse = 0.5f + 0.5f * (float) Math.sin(now / 500.0);
        float fastPulse = 0.5f + 0.5f * (float) Math.sin(now / 180.0);

        g.fill(0, 0, this.width, this.height, SCRIM);
        g.fill(panelX + 5, panelY + 5, panelX + panelW + 5, panelY + panelH + 5, 0xA0000000);

        int glowSteps = 10;
        for (int i = glowSteps; i >= 1; i--) {
            int a = (int) ((glowSteps - i + 1) * 3f * (0.5f + 0.5f * pulse));
            g.fill(panelX - i, panelY - i, panelX + panelW + i, panelY + panelH + i,
                    (a << 24) | 0x0044DDFF);
        }

        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL);
        drawDotMatrix(g, pulse);

        drawFrame(g, panelX, panelY, panelW, panelH, BORDER);
        int borderPulseA = (int) (0x30 * pulse);
        drawFrame(g, panelX, panelY, panelW, panelH, (borderPulseA << 24) | 0x00FFFFFF);

        g.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + TITLE_H, PANEL_ELEV);
        g.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + 2, BORDER_LIGHT);
        g.fill(panelX + 1, panelY + TITLE_H, panelX + panelW - 1, panelY + TITLE_H + 1, BORDER);

        drawTitleScanLine(g, now);

        String title = "TELEPORT NETWORK";
        int glowA = (int) (0x25 + 0x20 * pulse);
        for (int dy = 1; dy <= 2; dy++) {
            textLeft(g, title, panelX + PAD, titleTextY + dy, (glowA << 24) | 0x00FFFFFF);
        }
        textLeft(g, title, panelX + PAD, titleTextY, TXT_BRIGHT);

        drawLiveIndicator(g, now, pulse, fastPulse);

        if (sourcePos != null) {
            drawCurrentNode(g, now, pulse);
            if (canRename) drawRename(g, mx, my, pulse);
        }
        drawDestinations(g, mx, my, now, pulse, fastPulse);
        drawFooter(g, pulse);

        drawCornerBrackets(g, pulse);
        drawScanLine(g, now);

        if (sourcePos != null && sourceDim != null && now - lastRefreshTime >= 1000) {
            lastRefreshTime = now;
            ClientPacketDistributor.sendToServer(new TeleporteurRefreshPayload(sourcePos, sourceDim));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        super.extractRenderState(g, mx, my, pt);
    }

    private void drawDotMatrix(GuiGraphicsExtractor g, float pulse) {
        int step = 12;
        int a = (int) (0x10 + 0x08 * pulse);
        for (int gy = panelY + 8; gy < panelY + panelH - 8; gy += step) {
            for (int gx = panelX + 8; gx < panelX + panelW - 8; gx += step) {
                g.fill(gx, gy, gx + 1, gy + 1, (a << 24) | 0x00FFFFFF);
            }
        }
    }

    private void drawCornerBrackets(GuiGraphicsExtractor g, float pulse) {
        int baseLen = 12;
        int pulseLen = 8;
        int bLen = baseLen + (int) (pulseLen * pulse);
        int cx = panelX - 2, cy = panelY - 2;
        int ex = panelX + panelW + 2, ey = panelY + panelH + 2;
        int col = BORDER_BRIGHT;
        g.fill(cx, cy, cx + bLen, cy + 2, col);
        g.fill(cx, cy, cx + 2, cy + bLen, col);
        g.fill(ex - bLen, cy, ex, cy + 2, col);
        g.fill(ex - 2, cy, ex, cy + bLen, col);
        g.fill(cx, ey - 2, cx + bLen, ey, col);
        g.fill(cx, ey - bLen, cx + 2, ey, col);
        g.fill(ex - bLen, ey - 2, ex, ey, col);
        g.fill(ex - 2, ey - bLen, ex, ey, col);
        g.fill(cx, cy, cx + 3, cy + 3, 0xFFFFFFFF);
        g.fill(ex - 3, cy, ex, cy + 3, 0xFFFFFFFF);
        g.fill(cx, ey - 3, cx + 3, ey, 0xFFFFFFFF);
        g.fill(ex - 3, ey - 3, ex, ey, 0xFFFFFFFF);
    }

    private void drawScanLine(GuiGraphicsExtractor g, long now) {
        long cycle = 3500;
        float t = (now % cycle) / (float) cycle;
        int scanY = panelY + (int) (t * panelH);
        int alpha = (int) (0x28 * (1.0f - Math.abs(t - 0.5f) * 2));
        if (alpha > 0) {
            g.fill(panelX + 1, scanY, panelX + panelW - 1, scanY + 1, (alpha << 24) | 0x00FFFFFF);
            g.fill(panelX + 1, scanY - 1, panelX + panelW - 1, scanY, (alpha / 2 << 24) | 0x00FFFFFF);
            g.fill(panelX + 1, scanY + 1, panelX + panelW - 1, scanY + 2, (alpha / 2 << 24) | 0x00FFFFFF);
        }
    }

    private void drawTitleScanLine(GuiGraphicsExtractor g, long now) {
        long cycle = 2200;
        int y = panelY + TITLE_H - 2;
        int scanX = panelX + PAD + (int) (((now % cycle) / (float) cycle) * (panelW - PAD * 2));
        g.fill(scanX, y, scanX + 6, y + 1, ACCENT);
        g.fill(scanX - 4, y, scanX, y + 1, 0x80F0A800);
        g.fill(scanX - 8, y, scanX - 4, y + 1, 0x40F0A800);
    }

    private void drawLiveIndicator(GuiGraphicsExtractor g, long now, float pulse, float fastPulse) {
        String liveTxt = "LIVE";
        int liveW = this.font.width(liveTxt);
        int liveX = panelX + panelW - PAD - liveW - 10;
        int dotSize = 5;
        int dotY = titleTextY + (8 - dotSize) / 2;

        int haloR = 3 + (int) (3 * fastPulse);
        g.fill(liveX - haloR, dotY - haloR, liveX + dotSize + haloR, dotY + dotSize + haloR,
                ((int) (0x25 * fastPulse) << 24) | (OK & 0x00FFFFFF));
        g.fill(liveX - 2, dotY - 2, liveX + dotSize + 2, dotY + dotSize + 2,
                ((int) (0x50 * fastPulse) << 24) | (OK & 0x00FFFFFF));
        g.fill(liveX, dotY, liveX + dotSize, dotY + dotSize,
                ((int) (0xCC + 0x33 * fastPulse) << 24) | (OK & 0x00FFFFFF));

        textLeft(g, liveTxt, liveX + dotSize + 4, titleTextY, TXT_DIM);
    }

    private void drawCurrentNode(GuiGraphicsExtractor g, long now, float pulse) {
        textLeft(g, "CURRENT NODE", panelX + PAD, currentLabelY, TXT_FAINT);

        int bx = panelX + PAD;
        int bw = panelW - PAD * 2;
        int by = currentBoxY;
        int bh = CURRENT_BOX_H;

        g.fill(bx, by, bx + bw, by + bh, PANEL_ELEV);
        drawFrame(g, bx, by, bw, bh, BORDER);
        drawFrame(g, bx, by, bw, bh, ((int) (0x28 * pulse) << 24) | 0x00FFFFFF);

        int energyColor;
        String pctStr;
        int pct = (int) (100f * sourceEnergy / TeleporteurSystem.MAX_ENERGY);
        if (sourceEnergy >= TeleporteurSystem.MAX_ENERGY) {
            energyColor = OK;
            pctStr = "100%";
        } else if (sourceEnergy >= TeleporteurSystem.TELEPORT_ENERGY_COST) {
            energyColor = ACCENT;
            pctStr = pct + "%";
        } else {
            energyColor = DANGER;
            pctStr = pct + "%";
        }

        int pctW = this.font.width(pctStr);
        int nameMaxW = bw - 16 - pctW - 6;
        String displayName = truncate(sourceName.isEmpty() ? "(unnamed)" : sourceName, nameMaxW);
        textLeft(g, displayName, bx + 8, by + 6, TXT_BRIGHT);
        textRight(g, pctStr, bx + bw - 8, by + 6, energyColor);

        int barX = bx + 8;
        int barY = by + 22;
        int barW = bw - 16;
        int barH = 6;
        float ratio = Math.min(1f, sourceEnergy / (float) TeleporteurSystem.MAX_ENERGY);

        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, INPUT_BG);
        drawFrame(g, barX - 1, barY - 1, barW + 2, barH + 2, BORDER);

        int segW = 4;
        int segGap = 1;
        int totalSegs = barW / (segW + segGap);
        int filledSegs = (int) (totalSegs * ratio);
        for (int i = 0; i < totalSegs; i++) {
            int sx = barX + i * (segW + segGap);
            if (i < filledSegs) {
                g.fill(sx, barY, sx + segW, barY + barH, energyColor);
                g.fill(sx, barY, sx + segW, barY + 1, 0x60FFFFFF);
            } else {
                g.fill(sx, barY, sx + segW, barY + barH, 0xFF161A1F);
            }
        }

        if (filledSegs > 0) {
            int shimX = barX + (int) (((now % 1600) / 1600.0) * (filledSegs * (segW + segGap)));
            if (shimX < barX + filledSegs * (segW + segGap)) {
                g.fill(shimX, barY, shimX + 2, barY + barH, 0x80FFFFFF);
            }
        }

        String energyStr = sourceEnergy + " / " + TeleporteurSystem.MAX_ENERGY + " FE";
        textLeft(g, energyStr, bx + 8, by + 32, energyColor);
        textRight(g, truncate("Owner: " + sourceOwner, bw - 24 - this.font.width(energyStr)), bx + bw - 8, by + 32, TXT_DIM);
    }

    private void drawRename(GuiGraphicsExtractor g, int mx, int my, float pulse) {
        textLeft(g, "RENAME", panelX + PAD, renameLabelY, TXT_FAINT);

        int fx = inputX - 2;
        int fy = renameOuterY;
        int fw = inputW + 4;
        int fh = OUTER_INPUT_H;
        g.fill(fx, fy, fx + fw, fy + fh, INPUT_BG);
        boolean focused = nameField != null && nameField.isFocused();
        drawFrame(g, fx, fy, fw, fh, focused ? BORDER_BRIGHT : BORDER_LIGHT);
        if (focused) {
            int glowA = (int) (0x40 + 0x30 * pulse);
            drawFrame(g, fx - 1, fy - 1, fw + 2, fh + 2, (glowA << 24) | 0x00FFFFFF);
        }

        boolean hover = mx >= btnX && mx <= btnX + BTN_W && my >= btnY && my <= btnY + btnH;
        if (hover && !lastApplyHover) {
            playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.08f, 1.8f);
        }
        lastApplyHover = hover;

        int bg = hover ? 0xFF2A2F38 : 0xFF1A1E24;
        g.fill(btnX, btnY, btnX + BTN_W, btnY + btnH, bg);
        drawFrame(g, btnX, btnY, BTN_W, btnH, hover ? BORDER_BRIGHT : BORDER_LIGHT);
        if (hover) {
            drawFrame(g, btnX, btnY, BTN_W, btnH, ((int) (0x50 + 0x40 * pulse) << 24) | 0x00F0A800);
        }

        g.centeredText(this.font, Component.literal("APPLY"),
                btnX + BTN_W / 2, btnY + (btnH - 8) / 2, hover ? TXT_WHITE : TXT);
    }

    private void drawDestinations(GuiGraphicsExtractor g, int mx, int my, long now, float pulse, float fastPulse) {
        textLeft(g, "DESTINATIONS", panelX + PAD, destLabelY, TXT_FAINT);

        String countStr;
        if (entries.size() > visibleRows) {
            countStr = (scrollOffset + 1) + "-" + Math.min(scrollOffset + visibleRows, entries.size())
                    + " / " + entries.size() + " nodes";
        } else {
            countStr = entries.size() + " " + (entries.size() == 1 ? "node" : "nodes");
        }
        textRight(g, countStr, panelX + panelW - PAD, destLabelY, TXT_DIM);

        int sepY = destLabelY + LABEL_H - 1;
        g.fill(panelX + PAD, sepY, panelX + panelW - PAD, sepY + 1, BORDER_DIM);
        int sepScanX = panelX + PAD + (int) (((now % 3000) / 3000.0) * (panelW - PAD * 2));
        g.fill(sepScanX, sepY, sepScanX + 20, sepY + 1, ACCENT);

        if (entries.isEmpty()) {
            int cy = listStartY + (listEndY - listStartY) / 2 - 12;
            textCenter(g, "NO DESTINATIONS", panelX + panelW / 2, cy, TXT_DIM);
            String hint = sourcePos != null ? "Walk near another teleporter to discover it" : "Discover a teleporter first";
            textCenter(g, hint, panelX + panelW / 2, cy + 14, TXT_FAINT);
            lastHoveredRow = -1;
            return;
        }

        int visible = Math.min(visibleRows, entries.size() - scrollOffset);
        int bx = panelX + PAD;
        int bw = panelW - PAD * 2 - 8;

        int hoveredRow = -1;
        for (int i = 0; i < visible; i++) {
            int ry = listStartY + i * (ROW_H + ROW_GAP);
            if (mx >= bx && mx <= bx + bw && my >= ry && my <= ry + ROW_H) {
                hoveredRow = i + scrollOffset;
                break;
            }
        }
        if (hoveredRow != lastHoveredRow && hoveredRow != -1) {
            playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.06f, 2.0f);
        }
        lastHoveredRow = hoveredRow;

        for (int i = 0; i < visible; i++) {
            int idx = i + scrollOffset;
            TeleporteurRow entry = entries.get(idx);
            int ry = listStartY + i * (ROW_H + ROW_GAP);
            boolean hover = mx >= bx && mx <= bx + bw && my >= ry && my <= ry + ROW_H;

            g.fill(bx, ry, bx + bw, ry + ROW_H, hover ? ROW_HOVER : ROW);
            g.fill(bx, ry, bx + bw, ry + 1, hover ? BORDER_BRIGHT : BORDER_DIM);
            g.fill(bx, ry + ROW_H - 1, bx + bw, ry + ROW_H, BORDER_DIM);

            if (hover) {
                int accW = 2 + (int) (1 + pulse);
                g.fill(bx, ry, bx + accW, ry + ROW_H, ACCENT);
                g.fill(bx + accW, ry, bx + accW + 1, ry + ROW_H, (int) (0x60 * pulse) << 24 | 0x00F0A800);
            } else {
                g.fill(bx, ry, bx + 2, ry + ROW_H, BORDER);
            }

            int badgeX = bx + 6;
            int badgeY = ry + (ROW_H - BADGE_S) / 2;
            g.fill(badgeX, badgeY, badgeX + BADGE_S, badgeY + BADGE_S, BADGE_BG);
            drawFrame(g, badgeX, badgeY, BADGE_S, BADGE_S, hover ? BORDER_BRIGHT : BORDER);
            if (hover) {
                drawFrame(g, badgeX - 1, badgeY - 1, BADGE_S + 2, BADGE_S + 2,
                        ((int) (0x50 * pulse) << 24) | 0x00FFFFFF);
            }
            String num = String.format("%02d", idx + 1);
            g.centeredText(this.font, Component.literal(num),
                    badgeX + BADGE_S / 2, badgeY + (BADGE_S - 8) / 2, hover ? TXT_WHITE : TXT_DIM);

            int dist = distanceTo(entry);
            String rightTxt = dist < 0 ? "--" : dist + "m";
            int xLeft = bx + bw - FORGET_W, rightX = xLeft - 6;
            int nameX = badgeX + BADGE_S + 6;
            int maxW = Math.max(40, rightX - nameX - this.font.width(rightTxt) - 8);
            boolean overX = hover && mx >= xLeft;
            textLeft(g, truncate(entry.name(), maxW), nameX, ry + 3, hover ? TXT_WHITE : TXT);
            textLeft(g, truncate(dimensionShort(entry.dimension()) + " - " + entry.owner(), maxW), nameX, ry + 12, dist < 0 ? ACCENT : TXT_FAINT);
            textRight(g, rightTxt, rightX, ry + (ROW_H - 8) / 2, hover ? TXT_WHITE : TXT_DIM);
            textCenter(g, "x", xLeft + FORGET_W / 2, ry + (ROW_H - 8) / 2, overX ? DANGER : TXT_FAINT);
        }

        if (entries.size() > visibleRows) {
            int sbX = panelX + panelW - PAD - 4;
            int sbY = listStartY;
            int sbH = listEndY - listStartY;
            int maxScroll = Math.max(1, entries.size() - visibleRows);

            g.fill(sbX, sbY, sbX + 3, sbY + sbH, 0xFF0A0C0F);

            float ratio = (float) visibleRows / entries.size();
            int thumbH = Math.max(14, (int) (sbH * ratio));
            int thumbY = sbY + (int) ((sbH - thumbH) * ((float) scrollOffset / maxScroll));
            g.fill(sbX, thumbY, sbX + 3, thumbY + thumbH, BORDER_LIGHT);
            g.fill(sbX - 1, thumbY, sbX + 4, thumbY + thumbH,
                    ((int) (0x30 * fastPulse) << 24) | 0x00FFFFFF);
        }
    }

    private void drawFooter(GuiGraphicsExtractor g, float pulse) {
        g.fill(panelX + PAD, footerLineY, panelX + panelW - PAD, footerLineY + 1, BORDER_DIM);
        textLeft(g, "ESC  Close", panelX + PAD, footerTextY, TXT_FAINT);
        textRight(g, "Click to travel (" + TeleporteurSystem.TELEPORT_ENERGY_COST + " FE)  -  x to forget", panelX + panelW - PAD, footerTextY, TXT_FAINT);
    }

    private void drawFrame(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        g.fill(x, y, x + w, y + 1, c);
        g.fill(x, y + h - 1, x + w, y + h, c);
        g.fill(x, y, x + 1, y + h, c);
        g.fill(x + w - 1, y, x + w, y + h, c);
    }

    private void textLeft(GuiGraphicsExtractor g, String text, int x, int y, int color) {
        int w = this.font.width(text);
        g.centeredText(this.font, Component.literal(text), x + w / 2, y, color);
    }

    private void textRight(GuiGraphicsExtractor g, String text, int rightX, int y, int color) {
        int w = this.font.width(text);
        g.centeredText(this.font, Component.literal(text), rightX - w / 2, y, color);
    }

    private void textCenter(GuiGraphicsExtractor g, String text, int cx, int y, int color) {
        g.centeredText(this.font, Component.literal(text), cx, y, color);
    }

    private String truncate(String s, int maxW) {
        if (this.font.width(s) <= maxW) return s;
        String ell = "...";
        int avail = maxW - this.font.width(ell);
        if (avail <= 0) return ell;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            String c = sb.toString() + s.charAt(i);
            if (this.font.width(c) > avail) break;
            sb.append(s.charAt(i));
        }
        return sb + ell;
    }

    private int distanceTo(TeleporteurRow entry) {
        var p = Minecraft.getInstance().player;
        if (p == null) return -1;
        if (!p.level().dimension().equals(entry.dimension())) return -1;
        BlockPos pp = p.blockPosition();
        int dx = entry.pos().getX() - pp.getX();
        int dy = entry.pos().getY() - pp.getY();
        int dz = entry.pos().getZ() - pp.getZ();
        return (int) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    private String dimensionShort(ResourceKey<Level> dim) {
        return switch (dim.identifier().getPath()) {
            case "overworld" -> "Overworld";
            case "the_nether" -> "Nether";
            case "the_end" -> "The End";
            case "radioactivewasteland" -> "Wasteland";
            default -> { // ground_zero -> Ground Zero
                StringBuilder name = new StringBuilder();
                for (String word : dim.identifier().getPath().split("[_/]"))
                    if (!word.isEmpty()) name.append(name.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
                yield name.toString();
            }
        };
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);

        if (!entries.isEmpty()) {
            int visible = Math.min(visibleRows, entries.size() - scrollOffset);
            int bx = panelX + PAD;
            int bw = panelW - PAD * 2 - 8;
            for (int i = 0; i < visible; i++) {
                int ry = listStartY + i * (ROW_H + ROW_GAP);
                if (mx >= bx && mx <= bx + bw && my >= ry && my <= ry + ROW_H) {
                    int idx = i + scrollOffset;
                    TeleporteurRow entry = entries.get(idx);

                    if (mx >= bx + bw - FORGET_W) {
                        playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 0.7f);
                        ClientPacketDistributor.sendToServer(new TeleporteurForgetPayload(entry.pos(), entry.dimension().identifier()));
                        entries.remove(idx);
                        scrollOffset = Math.min(scrollOffset, Math.max(0, entries.size() - visibleRows));
                        return true;
                    }
                    playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 1.0f);
                    playUISound(SoundEvents.NOTE_BLOCK_PLING.value(), 0.3f, 1.6f);

                    closingForTeleport = true;
                    ClientPacketDistributor.sendToServer(
                            new TeleporteurTeleportPayload(entry.pos(), entry.dimension().identifier(), sourcePos));
                    this.onClose();
                    return true;
                }
            }
        }

        if (canRename
                && mx >= btnX && mx <= btnX + BTN_W
                && my >= btnY && my <= btnY + btnH) {
            playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 1.1f);
            if (nameField != null) {
                String newName = nameField.getValue().trim();
                if (!newName.isEmpty()) {
                    ClientPacketDistributor.sendToServer(
                            new TeleporteurRenamePayload(sourcePos, sourceDim, newName));
                }
            }
            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        int maxScroll = Math.max(0, entries.size() - visibleRows);
        int newOffset = scrollOffset - (int) Math.signum(scrollY);
        if (newOffset < 0) newOffset = 0;
        if (newOffset > maxScroll) newOffset = maxScroll;
        if (newOffset != scrollOffset) {
            scrollOffset = newOffset;
            playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.05f, 2.2f);
            return true;
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}