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
    public static final int TELEPORT_ENERGY_COST = 200;
    public static final int MAX_ENERGY = 500;
    public static final int DISCOVERY_RADIUS = 16;

    public static boolean isTeleporteurBlock(BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id != null && id.getNamespace().equals(MOD_ID) && id.getPath().equals("teleporteur");
    }

    @SubscribeEvent
    public static void onPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(TeleporteurListPayload.TYPE, TeleporteurListPayload.STREAM_CODEC, TeleporteurListPayload::handleClient);
        registrar.playToServer(TeleporteurTeleportPayload.TYPE, TeleporteurTeleportPayload.STREAM_CODEC, TeleporteurTeleportPayload::handleServer);
        registrar.playToServer(TeleporteurRenamePayload.TYPE, TeleporteurRenamePayload.STREAM_CODEC, TeleporteurRenamePayload::handleServer);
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

        EnergyHandler handler = getEnergyHandler(sl, pos);
        boolean hasPower = handler != null && handler.getAmountAsInt() > 0;
        updateOnProperty(sl, pos, hasPower);
    }

    @SubscribeEvent
    public static void onBlockBreak(BreakBlockEvent event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        if (!isTeleporteurBlock(event.getState())) return;
        TeleporteurNetwork.unregister(sl, event.getPos());
        TeleporteurNetwork.forgetPosition(sl.dimension().identifier(), event.getPos());
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        BlockState state = level.getBlockState(event.getPos());
        if (!isTeleporteurBlock(state)) return;
        if (level.isClientSide()) return;
        if (!(level instanceof ServerLevel sl)) return;
        if (!(event.getEntity() instanceof ServerPlayer sp)) return;

        BlockPos pos = event.getPos();
        TeleporteurEntry existing = TeleporteurNetwork.findByPos(sl, pos);
        if (existing == null) {
            String defaultName = "Teleporter_" + pos.getX() + "_" + pos.getY() + "_" + pos.getZ();
            TeleporteurNetwork.register(sl, pos, defaultName, sp.getUUID());
            existing = TeleporteurNetwork.findByPos(sl, pos);
        } else if (!sp.getUUID().equals(existing.owner())) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.CONSUME);
            return;
        }

        String name = existing != null ? existing.name() : "?";
        discoverWithEffect(sp, sl, pos, name);

        if (!consumeStoredEnergy(sl, pos)) {
            sp.sendSystemMessage(Component.literal("§cEnergie insuffisante"), true);
            // 🔊 Son négatif baissé
            sl.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.PLAYERS, 0.4f, 1.4f);
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.CONSUME);
            return;
        }

        TeleporteurNetwork.sendList(sp, sl, pos);
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 20 != 0) return;

        for (ServerLevel sl : server.getAllLevels()) {
            Map<BlockPos, TeleporteurEntry> map = TeleporteurNetwork.ENTRIES.get(sl.dimension());
            if (map == null || map.isEmpty()) continue;

            for (TeleporteurEntry e : map.values()) {
                if (!sl.isLoaded(e.pos())) continue;
                EnergyHandler handler = getEnergyHandler(sl, e.pos());
                boolean hasPower = handler != null && handler.getAmountAsInt() > 0;
                updateOnProperty(sl, e.pos(), hasPower);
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
            if (!uid.equals(e.owner())) continue;
            if (TeleporteurNetwork.isDiscovered(uid, dimId, e.pos())) continue;
            if (e.pos().distSqr(pp) <= r2) {
                discoverWithEffect(sp, sl, e.pos(), e.name());
            }
        }
    }

    private static boolean discoverWithEffect(ServerPlayer player, ServerLevel level, BlockPos pos, String name) {
        UUID uid = player.getUUID();
        Identifier dimId = level.dimension().identifier();
        boolean isNew = TeleporteurNetwork.discover(uid, dimId, pos);
        if (!isNew) return false;

        player.sendSystemMessage(
                Component.literal("§a◆ §7Téléporteur découvert : §f" + name),
                true);

        // 🔊 Sons de découverte baissés
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.5f, 1.4f);
        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.3f, 1.7f);

        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5;

        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, cx, cy, cz, 16, 0.5, 0.5, 0.5, 0.08);
        level.sendParticles(ParticleTypes.END_ROD, cx, pos.getY() + 1.05, cz, 8, 0.3, 0.35, 0.3, 0.03);

        return true;
    }

    private static void updateOnProperty(ServerLevel level, BlockPos pos, boolean on) {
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

    private static boolean consumeStoredEnergy(ServerLevel level, BlockPos pos) {
        EnergyHandler handler = getEnergyHandler(level, pos);
        if (handler == null) return false;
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

record TeleporteurEntry(String name, BlockPos pos, ResourceKey<Level> dimension, UUID owner) {}
record SpawnResult(BlockPos pos, float yRot) {}

class TeleporteurNetwork {

    static final Map<ResourceKey<Level>, Map<BlockPos, TeleporteurEntry>> ENTRIES = new HashMap<>();
    private static final Map<UUID, Set<String>> DISCOVERED = new HashMap<>();

    private static Path getSavePath(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("uranium_teleporteurs.dat");
    }

    private static String key(Identifier dim, BlockPos pos) {
        return dim + "|" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    static boolean discover(UUID uid, Identifier dim, BlockPos pos) {
        Set<String> set = DISCOVERED.computeIfAbsent(uid, k -> new HashSet<>());
        return set.add(key(dim, pos));
    }

    static boolean isDiscovered(UUID uid, Identifier dim, BlockPos pos) {
        Set<String> set = DISCOVERED.get(uid);
        return set != null && set.contains(key(dim, pos));
    }

    static void forgetPosition(Identifier dim, BlockPos pos) {
        String k = key(dim, pos);
        for (Set<String> set : DISCOVERED.values()) {
            set.remove(k);
        }
    }

    static void register(ServerLevel level, BlockPos pos, String name, UUID owner) {
        ENTRIES.computeIfAbsent(level.dimension(), k -> new HashMap<>())
                .put(pos, new TeleporteurEntry(name, pos, level.dimension(), owner));
    }

    static void unregister(ServerLevel level, BlockPos pos) {
        Map<BlockPos, TeleporteurEntry> map = ENTRIES.get(level.dimension());
        if (map != null) map.remove(pos);
    }

    static TeleporteurEntry findByPos(ServerLevel level, BlockPos pos) {
        Map<BlockPos, TeleporteurEntry> map = ENTRIES.get(level.dimension());
        return map != null ? map.get(pos) : null;
    }

    static void sendList(ServerPlayer player, ServerLevel sourceLevel, BlockPos sourcePos) {
        UUID uid = player.getUUID();
        Identifier sourceDim = null;
        String sourceName = "";
        int sourceEnergy = 0;

        if (sourceLevel != null && sourcePos != null) {
            TeleporteurEntry sourceEntry = findByPos(sourceLevel, sourcePos);
            if (sourceEntry == null && TeleporteurSystem.isTeleporteurBlock(sourceLevel.getBlockState(sourcePos))) {
                String defaultName = "Teleporter_" + sourcePos.getX() + "_" + sourcePos.getY() + "_" + sourcePos.getZ();
                register(sourceLevel, sourcePos, defaultName, uid);
                sourceEntry = findByPos(sourceLevel, sourcePos);
                discover(uid, sourceLevel.dimension().identifier(), sourcePos);
            }
            sourceDim = sourceLevel.dimension().identifier();
            sourceName = sourceEntry != null ? sourceEntry.name() : "";
            EnergyHandler handler = TeleporteurSystem.getEnergyHandler(sourceLevel, sourcePos);
            if (handler != null) sourceEnergy = handler.getAmountAsInt();
        }

        List<TeleporteurEntry> filtered = new ArrayList<>();
        for (Map<BlockPos, TeleporteurEntry> map : ENTRIES.values()) {
            for (TeleporteurEntry e : map.values()) {
                if (!uid.equals(e.owner())) continue;
                if (!isDiscovered(uid, e.dimension().identifier(), e.pos())) continue;

                boolean isSource = sourceLevel != null && sourcePos != null
                        && e.dimension().equals(sourceLevel.dimension())
                        && e.pos().equals(sourcePos);
                if (!isSource) filtered.add(e);
            }
        }

        PacketDistributor.sendToPlayer(player,
                new TeleporteurListPayload(filtered, sourcePos, sourceDim, sourceName, sourceEnergy));
    }

    static void teleportToPos(ServerPlayer player, BlockPos pos, Identifier dimId) {
        ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, dimId);
        Map<BlockPos, TeleporteurEntry> map = ENTRIES.get(dimKey);
        if (map == null) return;
        TeleporteurEntry target = map.get(pos);
        if (target == null || !player.getUUID().equals(target.owner())) return;
        ServerLevel cur = (ServerLevel) player.level();
        ServerLevel targetLevel = cur.getServer().getLevel(dimKey);
        if (targetLevel == null) return;
        if (!TeleporteurSystem.isTeleporteurBlock(targetLevel.getBlockState(pos))) {
            map.remove(pos);
            return;
        }
        SpawnResult spawn = findFrontSpawn(targetLevel, pos, player.getDirection());
        if (spawn == null) {
            player.sendSystemMessage(Component.literal("§cPas de place pour apparaitre"), true);
            return;
        }

        // 🔊 Sons de départ baissés (~60%)
        BlockPos fromPos = player.blockPosition();
        cur.playSound(null, fromPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 0.55f);
        cur.playSound(null, fromPos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.5f, 0.7f);
        cur.playSound(null, fromPos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.PLAYERS, 0.4f, 1.3f);

        cur.sendParticles(ParticleTypes.REVERSE_PORTAL,
                player.getX(), player.getY() + 1, player.getZ(),
                40, 0.3, 0.5, 0.3, 0.15);
        cur.sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 1, player.getZ(),
                12, 0.4, 0.6, 0.4, 0.08);

        player.teleportTo(targetLevel, spawn.pos().getX() + 0.5, spawn.pos().getY(), spawn.pos().getZ() + 0.5,
                Set.of(), spawn.yRot(), 0.0f, false);

        // 🔊 Sons d'arrivée baissés
        targetLevel.playSound(null, spawn.pos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 1.5f);
        targetLevel.playSound(null, spawn.pos(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.5f, 1.6f);
        targetLevel.playSound(null, spawn.pos(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.25f, 1.8f);

        targetLevel.sendParticles(ParticleTypes.PORTAL,
                spawn.pos().getX() + 0.5, spawn.pos().getY() + 1, spawn.pos().getZ() + 0.5,
                40, 0.4, 0.6, 0.4, 0.25);
        targetLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                spawn.pos().getX() + 0.5, spawn.pos().getY() + 1, spawn.pos().getZ() + 0.5,
                20, 0.5, 0.5, 0.5, 0.1);
    }

    static void teleportByName(ServerPlayer player, String name) {
        UUID uid = player.getUUID();
        TeleporteurEntry target = null;
        for (Map<BlockPos, TeleporteurEntry> map : ENTRIES.values()) {
            for (TeleporteurEntry e : map.values()) {
                if (e.name().equals(name) && uid.equals(e.owner())) { target = e; break; }
            }
            if (target != null) break;
        }
        if (target == null) return;
        ServerLevel cur = (ServerLevel) player.level();
        ServerLevel targetLevel = cur.getServer().getLevel(target.dimension());
        if (targetLevel == null) return;
        if (!TeleporteurSystem.isTeleporteurBlock(targetLevel.getBlockState(target.pos()))) {
            Map<BlockPos, TeleporteurEntry> map = ENTRIES.get(target.dimension());
            if (map != null) map.remove(target.pos());
            return;
        }
        SpawnResult spawn = findFrontSpawn(targetLevel, target.pos(), player.getDirection());
        if (spawn == null) {
            player.sendSystemMessage(Component.literal("§cPas de place pour apparaitre"), true);
            return;
        }

        BlockPos fromPos = player.blockPosition();
        cur.playSound(null, fromPos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 0.55f);
        cur.playSound(null, fromPos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.5f, 0.7f);

        cur.sendParticles(ParticleTypes.REVERSE_PORTAL,
                player.getX(), player.getY() + 1, player.getZ(),
                40, 0.3, 0.5, 0.3, 0.15);

        player.teleportTo(targetLevel, spawn.pos().getX() + 0.5, spawn.pos().getY(), spawn.pos().getZ() + 0.5,
                Set.of(), spawn.yRot(), 0.0f, false);

        targetLevel.playSound(null, spawn.pos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.6f, 1.5f);
        targetLevel.playSound(null, spawn.pos(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.5f, 1.6f);

        targetLevel.sendParticles(ParticleTypes.PORTAL,
                spawn.pos().getX() + 0.5, spawn.pos().getY() + 1, spawn.pos().getZ() + 0.5,
                40, 0.4, 0.6, 0.4, 0.25);
    }

    static void rename(ServerPlayer player, BlockPos pos, Identifier dimId, String newName) {
        ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, dimId);
        Map<BlockPos, TeleporteurEntry> map = ENTRIES.get(dimKey);
        if (map == null) return;
        TeleporteurEntry old = map.get(pos);
        if (old == null || !player.getUUID().equals(old.owner())) return;
        String trimmed = newName.trim();
        if (trimmed.isEmpty()) return;
        if (trimmed.length() > 32) trimmed = trimmed.substring(0, 32);
        map.put(pos, new TeleporteurEntry(trimmed, pos, dimKey, old.owner()));
        ServerLevel sl = (ServerLevel) player.level();
        save(sl.getServer());
        sendList(player, sl, pos);

        // 🔊 Confirmation renommage baissée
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
                    tag.putString("Owner", e.owner().toString());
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
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    static void load(MinecraftServer server) {
        try {
            Path path = getSavePath(server);
            if (!Files.exists(path)) return;
            CompoundTag root = NbtIo.readCompressed(path, NbtAccounter.unlimitedHeap());

            ListTag list = root.getList("Teleporteurs").orElseGet(ListTag::new);
            ENTRIES.clear();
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
                UUID owner = UUID.fromString(ownerStr);
                BlockPos pos = new BlockPos(x, y, z);
                ENTRIES.computeIfAbsent(dimKey, k -> new HashMap<>())
                        .put(pos, new TeleporteurEntry(name, pos, dimKey, owner));
            }

            DISCOVERED.clear();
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

record TeleporteurListPayload(List<TeleporteurEntry> entries, BlockPos sourcePos, Identifier sourceDim, String sourceName, int sourceEnergy)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TeleporteurListPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TeleporteurSystem.MOD_ID, "teleporteur_list"));

    public static final StreamCodec<FriendlyByteBuf, TeleporteurListPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> {
                        buf.writeVarInt(payload.entries().size());
                        for (TeleporteurEntry e : payload.entries()) {
                            buf.writeUtf(e.name());
                            buf.writeBlockPos(e.pos());
                            buf.writeIdentifier(e.dimension().identifier());
                            buf.writeUUID(e.owner());
                        }
                        buf.writeBoolean(payload.sourcePos() != null);
                        if (payload.sourcePos() != null) {
                            buf.writeBlockPos(payload.sourcePos());
                            buf.writeIdentifier(payload.sourceDim());
                            buf.writeUtf(payload.sourceName() == null ? "" : payload.sourceName());
                            buf.writeVarInt(payload.sourceEnergy());
                        }
                    },
                    buf -> {
                        int size = buf.readVarInt();
                        List<TeleporteurEntry> list = new ArrayList<>(size);
                        for (int i = 0; i < size; i++) {
                            String name = buf.readUtf();
                            BlockPos pos = buf.readBlockPos();
                            Identifier loc = buf.readIdentifier();
                            UUID owner = buf.readUUID();
                            list.add(new TeleporteurEntry(name, pos, ResourceKey.create(Registries.DIMENSION, loc), owner));
                        }
                        BlockPos sourcePos = null;
                        Identifier sourceDim = null;
                        String sourceName = "";
                        int sourceEnergy = 0;
                        if (buf.readBoolean()) {
                            sourcePos = buf.readBlockPos();
                            sourceDim = buf.readIdentifier();
                            sourceName = buf.readUtf();
                            sourceEnergy = buf.readVarInt();
                        }
                        return new TeleporteurListPayload(list, sourcePos, sourceDim, sourceName, sourceEnergy);
                    });

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleClient(TeleporteurListPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.screen instanceof TeleporteurScreen ts
                    && Objects.equals(ts.getSourcePos(), payload.sourcePos())) {
                ts.updateData(payload.entries(), payload.sourceName(), payload.sourceEnergy());
            } else {
                mc.setScreen(new TeleporteurScreen(payload.entries(), payload.sourcePos(),
                        payload.sourceDim(), payload.sourceName(), payload.sourceEnergy()));
            }
        });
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
                if (srcLevel != null) TeleporteurNetwork.sendList(sp, srcLevel, payload.sourcePos());
            }
        });
    }
}

record TeleporteurTeleportPayload(BlockPos pos, Identifier dim, String name) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TeleporteurTeleportPayload> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(TeleporteurSystem.MOD_ID, "teleporteur_tp"));
    public static final StreamCodec<FriendlyByteBuf, TeleporteurTeleportPayload> STREAM_CODEC =
            StreamCodec.of(
                    (buf, payload) -> { buf.writeBlockPos(payload.pos()); buf.writeIdentifier(payload.dim()); buf.writeUtf(payload.name() == null ? "" : payload.name()); },
                    buf -> new TeleporteurTeleportPayload(buf.readBlockPos(), buf.readIdentifier(), buf.readUtf()));

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handleServer(TeleporteurTeleportPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer sp) TeleporteurNetwork.teleportToPos(sp, payload.pos(), payload.dim());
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
//      ÉCRAN HOLOGRAPHIQUE FUTURISTE — GRIS ACIER + ACCENTS ANIMÉS
// ═══════════════════════════════════════════════════════════════════
class TeleporteurScreen extends Screen {

    // ══════════════════════ PALETTE ══════════════════════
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
    private static final int GRID_DOT       = 0x18FFFFFF;

    private static final int TXT_FAINT      = 0xFF7A808C;
    private static final int TXT_DIM        = 0xFF8F95A0;
    private static final int TXT            = 0xFFB4B9C2;
    private static final int TXT_BRIGHT     = 0xFFEBEEF2;
    private static final int TXT_WHITE      = 0xFFFFFFFF;

    private static final int ACCENT         = 0xFFF0A800;
    private static final int ACCENT_BRIGHT  = 0xFFFFCC33;
    private static final int CYAN           = 0xFF4ADEDE;
    private static final int OK             = 0xFF4ADE80;
    private static final int DANGER         = 0xFFEF4444;

    // ══════════════════════ LAYOUT ══════════════════════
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

    private List<TeleporteurEntry> entries;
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

    public TeleporteurScreen(List<TeleporteurEntry> entries, BlockPos sourcePos, Identifier sourceDim,
                             String sourceName, int sourceEnergy) {
        super(Component.literal("Teleporter Network"));
        this.entries = new ArrayList<>(entries);
        this.sourcePos = sourcePos;
        this.sourceDim = sourceDim;
        this.sourceName = sourceName == null ? "" : sourceName;
        this.sourceEnergy = sourceEnergy;
    }

    public BlockPos getSourcePos() { return sourcePos; }

    public void updateData(List<TeleporteurEntry> newEntries, String newSourceName, int newEnergy) {
        this.entries = new ArrayList<>(newEntries);
        if (newSourceName != null && !newSourceName.isEmpty()) this.sourceName = newSourceName;
        this.sourceEnergy = newEnergy;
        int maxScroll = Math.max(0, entries.size() - visibleRows);
        if (scrollOffset > maxScroll) scrollOffset = maxScroll;
    }

    // ═══ HELPERS SON (volumes réduits ~50%) ═══
    private static void playUISound(SoundEvent sound, float volume, float pitch) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, volume, pitch));
    }

    @Override
    protected void init() {
        computeLayout();
        if (sourcePos != null) {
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

        // 🔊 Sons d'ouverture discrets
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
            req += LABEL_H + LABEL_GAP + OUTER_INPUT_H + SECTION_GAP;
        }
        req += LABEL_H + LABEL_GAP;
        req += (ROW_H + ROW_GAP) * 5;
        req += FOOTER_PAD + 1 + FOOTER_TEXT_H + PAD;

        panelH = Math.min(req + 40, this.height - m * 2);
        panelH = Math.max(panelH, req);
        panelX = (this.width - panelW) / 2;
        panelY = (this.height - panelH) / 2;

        titleTextY = panelY + (TITLE_H - 8) / 2;

        int cy = panelY + TITLE_H + SECTION_GAP;
        if (sourcePos != null) {
            currentLabelY = cy;
            cy += LABEL_H + LABEL_GAP;
            currentBoxY = cy;
            cy += CURRENT_BOX_H + SECTION_GAP;

            renameLabelY = cy;
            cy += LABEL_H + LABEL_GAP;
            renameOuterY = cy;
            renameFieldY = cy + 2;
            cy += OUTER_INPUT_H + SECTION_GAP;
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

    // ═══════════════════════ RENDU ═══════════════════════
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float pt) {
        super.extractBackground(g, mx, my, pt);

        long now = System.currentTimeMillis();
        float pulse = 0.5f + 0.5f * (float) Math.sin(now / 500.0);          // lent
        float fastPulse = 0.5f + 0.5f * (float) Math.sin(now / 180.0);      // rapide

        // 1. Assombrissement
        g.fill(0, 0, this.width, this.height, SCRIM);

        // 2. Ombre portée
        g.fill(panelX + 5, panelY + 5, panelX + panelW + 5, panelY + panelH + 5, 0xA0000000);

        // 3. Halo pulsant autour du panneau (cyan subtil)
        int glowSteps = 10;
        for (int i = glowSteps; i >= 1; i--) {
            int a = (int) ((glowSteps - i + 1) * 3f * (0.5f + 0.5f * pulse));
            g.fill(panelX - i, panelY - i, panelX + panelW + i, panelY + panelH + i,
                    (a << 24) | 0x0044DDFF);
        }

        // 4. Panneau principal
        g.fill(panelX, panelY, panelX + panelW, panelY + panelH, PANEL);

        // 5. Dot matrix futuriste (grille de points très discrets)
        drawDotMatrix(g, pulse);

        // 6. Bordure externe (qui pulse en luminosité)
        drawFrame(g, panelX, panelY, panelW, panelH, BORDER);
        int borderPulseA = (int) (0x30 * pulse);
        drawFrame(g, panelX, panelY, panelW, panelH, (borderPulseA << 24) | 0x00FFFFFF);

        // 7. Barre de titre
        g.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + TITLE_H, PANEL_ELEV);
        g.fill(panelX + 1, panelY + 1, panelX + panelW - 1, panelY + 2, BORDER_LIGHT);
        g.fill(panelX + 1, panelY + TITLE_H, panelX + panelW - 1, panelY + TITLE_H + 1, BORDER);

        // 8. Scan line horizontale sous le titre (mouvement gauche→droite)
        drawTitleScanLine(g, now);

        // 9. Titre avec glow
        String title = "TELEPORT NETWORK";
        // Glow en dessous
        int glowA = (int) (0x25 + 0x20 * pulse);
        for (int dy = 1; dy <= 2; dy++) {
            textLeft(g, title, panelX + PAD, titleTextY + dy, (glowA << 24) | 0x00FFFFFF);
        }
        textLeft(g, title, panelX + PAD, titleTextY, TXT_BRIGHT);

        // 10. Indicateur LIVE avec pulse radial
        drawLiveIndicator(g, now, pulse, fastPulse);

        // 11. Contenu
        if (sourcePos != null) {
            drawCurrentNode(g, now, pulse);
            drawRename(g, mx, my, pulse);
        }
        drawDestinations(g, mx, my, now, pulse, fastPulse);
        drawFooter(g, pulse);

        // 12. Cornières futuristes (pulsent)
        drawCornerBrackets(g, pulse);

        // 13. Scan line verticale qui balaye tout le panneau
        drawScanLine(g, now);

        // 14. Refresh énergie (1 Hz)
        if (sourcePos != null && sourceDim != null && now - lastRefreshTime >= 1000) {
            lastRefreshTime = now;
            ClientPacketDistributor.sendToServer(new TeleporteurRefreshPayload(sourcePos, sourceDim));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
        super.extractRenderState(g, mx, my, pt);
    }

    // ═══════════════════ EFFETS FUTURISTES ═══════════════════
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
        // 4 équerres
        g.fill(cx, cy, cx + bLen, cy + 2, col);
        g.fill(cx, cy, cx + 2, cy + bLen, col);
        g.fill(ex - bLen, cy, ex, cy + 2, col);
        g.fill(ex - 2, cy, ex, cy + bLen, col);
        g.fill(cx, ey - 2, cx + bLen, ey, col);
        g.fill(cx, ey - bLen, cx + 2, ey, col);
        g.fill(ex - bLen, ey - 2, ex, ey, col);
        g.fill(ex - 2, ey - bLen, ex, ey, col);
        // Points white aux coins
        g.fill(cx, cy, cx + 3, cy + 3, 0xFFFFFFFF);
        g.fill(ex - 3, cy, ex, cy + 3, 0xFFFFFFFF);
        g.fill(cx, ey - 3, cx + 3, ey, 0xFFFFFFFF);
        g.fill(ex - 3, ey - 3, ex, ey, 0xFFFFFFFF);
    }

    private void drawScanLine(GuiGraphicsExtractor g, long now) {
        long cycle = 3500; // 3.5 sec par balayage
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
        // Traînée
        g.fill(scanX - 4, y, scanX, y + 1, 0x80F0A800);
        g.fill(scanX - 8, y, scanX - 4, y + 1, 0x40F0A800);
    }

    private void drawLiveIndicator(GuiGraphicsExtractor g, long now, float pulse, float fastPulse) {
        String liveTxt = "LIVE";
        int liveW = this.font.width(liveTxt);
        int liveX = panelX + panelW - PAD - liveW - 10;
        int dotSize = 5;
        int dotY = titleTextY + (8 - dotSize) / 2;

        // Halo radial (2 couches)
        int haloR = 3 + (int) (3 * fastPulse);
        g.fill(liveX - haloR, dotY - haloR, liveX + dotSize + haloR, dotY + dotSize + haloR,
                ((int) (0x25 * fastPulse) << 24) | (OK & 0x00FFFFFF));
        g.fill(liveX - 2, dotY - 2, liveX + dotSize + 2, dotY + dotSize + 2,
                ((int) (0x50 * fastPulse) << 24) | (OK & 0x00FFFFFF));

        // Point central
        g.fill(liveX, dotY, liveX + dotSize, dotY + dotSize,
                ((int) (0xCC + 0x33 * fastPulse) << 24) | (OK & 0x00FFFFFF));

        textLeft(g, liveTxt, liveX + dotSize + 4, titleTextY, TXT_DIM);
    }

    // ═══════════════════ CONTENU ═══════════════════
    private void drawCurrentNode(GuiGraphicsExtractor g, long now, float pulse) {
        textLeft(g, "CURRENT NODE", panelX + PAD, currentLabelY, TXT_FAINT);

        int bx = panelX + PAD;
        int bw = panelW - PAD * 2;
        int by = currentBoxY;
        int bh = CURRENT_BOX_H;

        g.fill(bx, by, bx + bw, by + bh, PANEL_ELEV);
        drawFrame(g, bx, by, bw, bh, BORDER);
        // Bordure pulsante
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

        // Barre segmentée (digital)
        int barX = bx + 8;
        int barY = by + 22;
        int barW = bw - 16;
        int barH = 6;
        float ratio = Math.min(1f, sourceEnergy / (float) TeleporteurSystem.MAX_ENERGY);

        g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, INPUT_BG);
        drawFrame(g, barX - 1, barY - 1, barW + 2, barH + 2, BORDER);

        // Segments digitaux (4px + 1px gap)
        int segW = 4;
        int segGap = 1;
        int totalSegs = barW / (segW + segGap);
        int filledSegs = (int) (totalSegs * ratio);
        for (int i = 0; i < totalSegs; i++) {
            int sx = barX + i * (segW + segGap);
            if (i < filledSegs) {
                g.fill(sx, barY, sx + segW, barY + barH, energyColor);
                // Reflet haut
                g.fill(sx, barY, sx + segW, barY + 1, 0x60FFFFFF);
            } else {
                g.fill(sx, barY, sx + segW, barY + barH, 0xFF161A1F);
            }
        }

        // Animation "shimmer" sur les segments remplis
        if (filledSegs > 0) {
            int shimX = barX + (int) (((now % 1600) / 1600.0) * (filledSegs * (segW + segGap)));
            if (shimX < barX + filledSegs * (segW + segGap)) {
                g.fill(shimX, barY, shimX + 2, barY + barH, 0x80FFFFFF);
            }
        }

        // Texte énergie
        String energyStr = sourceEnergy + " / " + TeleporteurSystem.MAX_ENERGY + " FE";
        textLeft(g, energyStr, bx + 8, by + 32, energyColor);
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
        // Glow si focused
        if (focused) {
            int glowA = (int) (0x40 + 0x30 * pulse);
            drawFrame(g, fx - 1, fy - 1, fw + 2, fh + 2, (glowA << 24) | 0x00FFFFFF);
        }

        boolean hover = mx >= btnX && mx <= btnX + BTN_W && my >= btnY && my <= btnY + btnH;
        if (hover && !lastApplyHover) {
            // 🔊 Hover apply baissé
            playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.08f, 1.8f);
        }
        lastApplyHover = hover;

        int bg = hover ? 0xFF2A2F38 : 0xFF1A1E24;
        g.fill(btnX, btnY, btnX + BTN_W, btnY + btnH, bg);
        drawFrame(g, btnX, btnY, BTN_W, btnH, hover ? BORDER_BRIGHT : BORDER_LIGHT);
        // Bordure pulsante au hover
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

        // Séparateur avec highlight animé
        int sepY = destLabelY + LABEL_H - 1;
        g.fill(panelX + PAD, sepY, panelX + panelW - PAD, sepY + 1, BORDER_DIM);
        int sepScanX = panelX + PAD + (int) (((now % 3000) / 3000.0) * (panelW - PAD * 2));
        g.fill(sepScanX, sepY, sepScanX + 20, sepY + 1, ACCENT);

        if (entries.isEmpty()) {
            int cy = listStartY + (listEndY - listStartY) / 2 - 12;
            textCenter(g, "NO DESTINATIONS", panelX + panelW / 2, cy, TXT_DIM);
            String hint = sourcePos != null ? "Place another teleporter and visit it" : "Place a teleporter first";
            textCenter(g, hint, panelX + panelW / 2, cy + 14, TXT_FAINT);
            lastHoveredRow = -1;
            return;
        }

        int visible = Math.min(visibleRows, entries.size() - scrollOffset);
        int bx = panelX + PAD;
        int bw = panelW - PAD * 2 - 8;

        // Détection hover row
        int hoveredRow = -1;
        for (int i = 0; i < visible; i++) {
            int ry = listStartY + i * (ROW_H + ROW_GAP);
            if (mx >= bx && mx <= bx + bw && my >= ry && my <= ry + ROW_H) {
                hoveredRow = i + scrollOffset;
                break;
            }
        }
        if (hoveredRow != lastHoveredRow && hoveredRow != -1) {
            // 🔊 Hover row baissé
            playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.06f, 2.0f);
        }
        lastHoveredRow = hoveredRow;

        for (int i = 0; i < visible; i++) {
            int idx = i + scrollOffset;
            TeleporteurEntry entry = entries.get(idx);
            int ry = listStartY + i * (ROW_H + ROW_GAP);
            boolean hover = mx >= bx && mx <= bx + bw && my >= ry && my <= ry + ROW_H;

            g.fill(bx, ry, bx + bw, ry + ROW_H, hover ? ROW_HOVER : ROW);
            g.fill(bx, ry, bx + bw, ry + 1, hover ? BORDER_BRIGHT : BORDER_DIM);
            g.fill(bx, ry + ROW_H - 1, bx + bw, ry + ROW_H, BORDER_DIM);

            // Barre d'accent gauche qui pulse + s'élargit au hover
            if (hover) {
                int accW = 2 + (int) (1 + pulse);
                g.fill(bx, ry, bx + accW, ry + ROW_H, ACCENT);
                g.fill(bx + accW, ry, bx + accW + 1, ry + ROW_H, (int) (0x60 * pulse) << 24 | 0x00F0A800);
            } else {
                g.fill(bx, ry, bx + 2, ry + ROW_H, BORDER);
            }

            // Badge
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

            // Distance / dimension
            int dist = distanceTo(entry);
            String rightTxt;
            int rightColor;
            if (dist < 0) {
                rightTxt = dimensionShort(entry.dimension());
                rightColor = ACCENT;
            } else {
                rightTxt = dist + "m";
                rightColor = TXT_DIM;
            }
            int rightW = this.font.width(rightTxt);

            // Nom (tronqué)
            int nameX = badgeX + BADGE_S + 6;
            int nameMaxW = (bx + bw) - nameX - rightW - 14;
            String name = truncate(entry.name(), Math.max(40, nameMaxW));
            textLeft(g, name, nameX, ry + (ROW_H - 8) / 2, hover ? TXT_WHITE : TXT);

            textRight(g, rightTxt, bx + bw - 6, ry + (ROW_H - 8) / 2, hover ? TXT_WHITE : rightColor);
        }

        // Scrollbar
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
            // Glow pulsant sur le thumb
            g.fill(sbX - 1, thumbY, sbX + 4, thumbY + thumbH,
                    ((int) (0x30 * fastPulse) << 24) | 0x00FFFFFF);
        }
    }

    private void drawFooter(GuiGraphicsExtractor g, float pulse) {
        g.fill(panelX + PAD, footerLineY, panelX + panelW - PAD, footerLineY + 1, BORDER_DIM);
        textLeft(g, "ESC  Close", panelX + PAD, footerTextY, TXT_FAINT);
        textRight(g, "Click destination to travel", panelX + panelW - PAD, footerTextY, TXT_FAINT);
    }

    // ═══════════════════ HELPERS ═══════════════════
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

    private int distanceTo(TeleporteurEntry entry) {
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
            default -> "Other";
        };
    }

    // ═══════════════════ INTERACTIONS ═══════════════════
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);

        // Lignes destination
        if (!entries.isEmpty()) {
            int visible = Math.min(visibleRows, entries.size() - scrollOffset);
            int bx = panelX + PAD;
            int bw = panelW - PAD * 2 - 8;
            for (int i = 0; i < visible; i++) {
                int ry = listStartY + i * (ROW_H + ROW_GAP);
                if (mx >= bx && mx <= bx + bw && my >= ry && my <= ry + ROW_H) {
                    int idx = i + scrollOffset;
                    TeleporteurEntry entry = entries.get(idx);

                    // 🔊 Clic destination baissé
                    playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.5f, 1.0f);
                    playUISound(SoundEvents.NOTE_BLOCK_PLING.value(), 0.3f, 1.6f);

                    closingForTeleport = true;
                    ClientPacketDistributor.sendToServer(
                            new TeleporteurTeleportPayload(entry.pos(), entry.dimension().identifier(), entry.name()));
                    this.onClose();
                    return true;
                }
            }
        }

        // Bouton APPLY
        if (sourcePos != null
                && mx >= btnX && mx <= btnX + BTN_W
                && my >= btnY && my <= btnY + btnH) {
            // 🔊 Clic apply baissé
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
            // 🔊 Scroll très discret
            playUISound(SoundEvents.UI_BUTTON_CLICK.value(), 0.05f, 2.2f);
            return true;
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}