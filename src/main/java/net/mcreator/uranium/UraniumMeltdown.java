package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Fusion du coeur : compte a rebours, explosion, cratere, champignon et retombees (2026-12-25). Code personnalise verrouille.
 *
 * Deroule : a 100 de chaleur, start() lance COUNTDOWN ticks de sirene. Casser le reacteur n'annule rien. Puis detonate() : flash et champignon
 * chez les joueurs, onde de choc (degats selon la distance, moitie moins a l'abri), cratere creuse anneau par anneau (un anneau par tick, pour
 * ne pas figer le jeu), sol brule autour, et une zone de retombees qui irradie pendant FALLOUT_TIME puis s'efface.
 * Tout est sauvegarde : une explosion interrompue par une deconnexion reprend au meme anneau.
 *
 * Commandes (operateur) : /uranium fallout clear (efface les zones de la dimension), /uranium meltdown <x y z> (explosion d'essai).
 */
@EventBusSubscriber(modid = UraniumReactor.MODID)
public final class UraniumMeltdown {
    // ------------------------------------------------------------------ reglages
    static final int COUNTDOWN = 240;              // 12 s pour fuir
    static final int CRATER = 40;                  // rayon du cratere (choix de Paul)
    static final int DEPTH = 21;                   // profondeur au centre
    static final int SCORCH = 76;                  // rayon du sol brule
    static final int SHOCK = 110;                  // rayon de l'onde de choc
    static final float CORE_DAMAGE = 250, EDGE_DAMAGE = 60;
    static final int FALLOUT = 100;                // rayon des retombees
    static final long FALLOUT_TIME = 5 * 24000L;   // 5 jours de jeu
    static final double FALLOUT_RATE = 6;          // rad/s au centre, au debut
    static final double INDOORS = 0.35;            // sous un toit
    static final int KEEP = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS;

    private UraniumMeltdown() {}

    // ------------------------------------------------------------------ sauvegarde
    static final class Blast {
        final BlockPos pos;
        int left, ring;                            // ticks avant l'explosion, puis anneau en cours (-1 = pas encore)
        int waited;                                // ticks passes a attendre un chunk
        final Set<UUID> hit = new HashSet<>();

        Blast(BlockPos pos, int left, int ring) { this.pos = pos; this.left = left; this.ring = ring; }
    }

    record Zone(BlockPos pos, int radius, long end) {}

    static final class Saved extends SavedData {
        static final SavedDataType<Saved> TYPE = new SavedDataType<>(UraniumReactor.id("meltdown"), l -> new Saved(new CompoundTag()), l -> CompoundTag.CODEC.xmap(Saved::new, Saved::tag));
        final List<Blast> blasts = new ArrayList<>();
        final List<Zone> zones = new ArrayList<>();

        Saved(CompoundTag t) {
            for (var x : t.getListOrEmpty("blasts")) if (x instanceof CompoundTag c) blasts.add(new Blast(BlockPos.of(c.getLongOr("pos", 0)), c.getIntOr("left", 0), c.getIntOr("ring", -1)));
            for (var x : t.getListOrEmpty("zones")) if (x instanceof CompoundTag c) zones.add(new Zone(BlockPos.of(c.getLongOr("pos", 0)), c.getIntOr("radius", FALLOUT), c.getLongOr("end", 0)));
        }

        CompoundTag tag() {
            CompoundTag t = new CompoundTag();
            ListTag b = new ListTag(), z = new ListTag();
            for (Blast x : blasts) {
                CompoundTag c = new CompoundTag();
                c.putLong("pos", x.pos.asLong());
                c.putInt("left", x.left);
                c.putInt("ring", x.ring);
                b.add(c);
            }
            for (Zone x : zones) {
                CompoundTag c = new CompoundTag();
                c.putLong("pos", x.pos.asLong());
                c.putInt("radius", x.radius);
                c.putLong("end", x.end);
                z.add(c);
            }
            t.put("blasts", b);
            t.put("zones", z);
            return t;
        }
    }

    static Saved saved(ServerLevel l) { return l.getDataStorage().computeIfAbsent(Saved.TYPE); }

    static Blast blast(ServerLevel l, BlockPos p) {
        for (Blast b : saved(l).blasts) if (b.pos.closerThan(p, 2.9)) return b; // le coeur est a 2,83 blocs du pupitre
        return null;
    }

    static boolean melting(ServerLevel l, BlockPos p) { return blast(l, p) != null; }

    /** Ticks avant l'explosion, 0 si le coeur va bien. */
    static int left(ServerLevel l, BlockPos p) { Blast b = blast(l, p); return b == null ? 0 : Math.max(1, b.left); }

    // ------------------------------------------------------------------ paquets : COUNT, BOOM
    static final int COUNT = 0, BOOM = 1;

    public record Msg(int kind, long pos, int value) implements CustomPacketPayload {
        public static final Type<Msg> TYPE = new Type<>(UraniumReactor.id("meltdown_msg"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Msg> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Msg::kind, ByteBufCodecs.VAR_LONG, Msg::pos,
                ByteBufCodecs.VAR_INT, Msg::value, Msg::new);
        @Override public Type<Msg> type() { return TYPE; }
    }

    private static void tell(ServerLevel l, BlockPos p, double range, Msg m) { PacketDistributor.sendToPlayersNear(l, null, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, range, m); }

    // ------------------------------------------------------------------ deroule
    public static void start(ServerLevel l, BlockPos pos) {
        if (melting(l, pos)) return;
        Saved s = saved(l);
        s.blasts.add(new Blast(pos.immutable(), COUNTDOWN, -1));
        s.setDirty();
        tell(l, pos, 200, new Msg(COUNT, pos.asLong(), COUNTDOWN));
        UraniumReactor.sound(l, pos, "minecraft:entity.generic.explode", SoundSource.BLOCKS, 2, 0.6f);
        UraniumMod.LOGGER.info("Reactor core lost at {} in {}: detonation in {} s", pos.toShortString(), l.dimension(), COUNTDOWN / 20);
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !l.tickRateManager().runsNormally()) return;
        Saved s = saved(l);
        if (s.blasts.isEmpty() && s.zones.isEmpty()) return;
        long now = l.getGameTime();
        if (now % 200 == 0 && s.zones.removeIf(z -> z.end <= now)) s.setDirty();
        for (Iterator<Blast> it = new ArrayList<>(s.blasts).iterator(); it.hasNext(); ) {
            Blast b = it.next();
            if (!l.isLoaded(b.pos)) continue; // attend que quelqu'un revienne
            // Le terrain reste charge jusqu'au bout, meme si tout le monde s'enfuit ou meurt : sinon des morceaux restaient debout.
            if (now % 40 == 0 || b.left == COUNTDOWN) l.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(b.pos), 6);
            s.setDirty();
            if (b.ring < 0) {
                if (b.left > 0) { countdown(l, b); continue; }
                detonate(l, s, b);
            }
            if (b.ring <= SCORCH && b.waited < 200 && !ready(l, b.pos, b.ring + 2)) { b.waited++; continue; }
            shock(l, b);
            if (b.ring <= SCORCH) {
                if (b.ring <= CRATER) carve(l, b.pos, b.ring);
                else scorch(l, b.pos, b.ring);
                if (b.ring == CRATER + 4) for (int r = CRATER - 6; r <= CRATER + 3; r++) flood(l, b.pos, r);
            }
            if (++b.ring > SHOCK) s.blasts.remove(b);
        }
    }

    private static void countdown(ServerLevel l, Blast b) {
        double x = b.pos.getX() + 0.5, y = b.pos.getY() + 0.5, z = b.pos.getZ() + 0.5, k = 1 - b.left / (double) COUNTDOWN;
        if (b.left % 20 == 0) {
            tell(l, b.pos, 200, new Msg(COUNT, b.pos.asLong(), b.left));
            UraniumBosses.fx(l, UraniumBosses.SHAKE, new Vec3(x, y, z), 0.4 + 1.6 * k, 0, 0, 24, 0);
        }
        if ((COUNTDOWN - b.left) % 60 == 0) UraniumReactor.sound(l, b.pos, "reactor_siren", SoundSource.BLOCKS, 8, 1);
        UraniumVfx.puffs(l, ParticleTypes.LARGE_SMOKE, true, true, x, y + 0.8, z, 2 + (int) (6 * k), 0.4, 0.4, 0.4, 0.04 + 0.08 * k);
        if (b.left % 3 == 0) UraniumVfx.puffs(l, ParticleTypes.FLAME, true, true, x, y, z, (int) (3 + 14 * k), 0.7, 0.6, 0.7, 0.03 + 0.1 * k);
        if (b.left % 9 == 0) UraniumVfx.puffs(l, ParticleTypes.LAVA, true, true, x, y + 0.6, z, 4, 0.4, 0.2, 0.4, 0);
        // dernieres secondes : un rayon de lumiere sort du toit
        if (b.left == 60) UraniumBosses.fx(l, UraniumBosses.PILLAR, new Vec3(x, y, z), 1.6, 90, 0, 60, 0x7FC8FF);
        b.left--;
    }

    private static void detonate(ServerLevel l, Saved s, Blast b) {
        b.ring = 0;
        tell(l, b.pos, 640, new Msg(BOOM, b.pos.asLong(), l.getRandom().nextInt(1 << 20)));
        s.zones.removeIf(z -> z.pos.closerThan(b.pos, 30));
        s.zones.add(new Zone(b.pos, FALLOUT, l.getGameTime() + FALLOUT_TIME));
        s.setDirty();
        Vec3 c = b.pos.getCenter();
        for (ItemEntity i : l.getEntitiesOfClass(ItemEntity.class, new AABB(c, c).inflate(CRATER))) if (i.position().distanceTo(c) < CRATER) i.discard();
    }

    /** L'onde avance d'un bloc par tick et frappe chacun une seule fois. */
    private static void shock(ServerLevel l, Blast b) {
        Vec3 c = b.pos.getCenter();
        double reach = b.ring < 6 ? 16 : b.ring * 1.1 + 10;
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(Math.min(SHOCK, reach)), LivingEntity::isAlive)) {
            double d = e.position().distanceTo(c);
            if (d > reach || d > SHOCK || !b.hit.add(e.getUUID()) || UraniumBosses.isBoss(e)) continue;
            if (e instanceof Player p && (p.isCreative() || p.isSpectator())) continue;
            boolean seen = l.clip(new ClipContext(c.add(0, 8, 0), e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e)).getType() == HitResult.Type.MISS;
            double k = d < CRATER ? 1 : 1 - (d - CRATER) / (SHOCK - CRATER);
            float dmg = (float) (d < CRATER ? EDGE_DAMAGE + (CORE_DAMAGE - EDGE_DAMAGE) * (1 - d / CRATER) : EDGE_DAMAGE * k * k * (seen ? 1 : 0.4));
            if (dmg > 0.5f) e.hurtServer(l, l.damageSources().explosion(null, null), dmg);
            Vec3 push = e.position().subtract(c).multiply(1, 0, 1).normalize().scale((seen ? 2.4 : 0.8) * k);
            e.push(push.x, 0.35 + 0.5 * k, push.z);
            e.hurtMarked = true;
            if (seen && d < 90) e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, false));
        }
    }

    // ------------------------------------------------------------------ terrain
    private interface Column { void at(int dx, int dz, double d); }

    /** Toutes les colonnes dont la distance au centre est dans [r, r+1[. */
    private static void ring(int r, Column c) {
        for (int dx = -r - 1; dx <= r + 1; dx++) {
            double in = (double) r * r - dx * dx, out = (double) (r + 1) * (r + 1) - dx * dx;
            if (out <= 0) continue;
            for (int dz = in <= 0 ? 0 : (int) Math.ceil(Math.sqrt(in)); dz * dz < out; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                c.at(dx, dz, d);
                if (dz != 0) c.at(dx, -dz, d);
            }
        }
    }

    private static double noise(int x, int z) { return Math.sin(x * 0.23 + z * 0.11) * 0.9 + Math.sin(z * 0.31 - x * 0.07) * 0.8 + Math.sin((x + z) * 0.53) * 0.4; }

    private static BlockState mod(String id, Block or) {
        Block b = UraniumReactor.block(id);
        return (b == Blocks.AIR ? or : b).defaultBlockState();
    }

    private static boolean tough(ServerLevel l, BlockPos p, BlockState s) { return s.getDestroySpeed(l, p) < 0 || s.getBlock().getExplosionResistance() >= 1200; }

    private static void carve(ServerLevel l, BlockPos c, int r) {
        var rnd = l.getRandom();
        BlockState air = Blocks.AIR.defaultBlockState(), crust = mod("corium_crust", Blocks.MAGMA_BLOCK), trin = mod("trinitite", Blocks.GREEN_STAINED_GLASS),
                dirt = mod("contaminated_dirt", Blocks.COARSE_DIRT), ash = mod("fallout_ash", Blocks.GRAY_CONCRETE_POWDER), burnt = Blocks.BLACKSTONE.defaultBlockState(), basalt = Blocks.SMOOTH_BASALT.defaultBlockState();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        ring(r, (dx, dz, d) -> {
            int x = c.getX() + dx, z = c.getZ() + dz;
            if (!l.isLoaded(p.set(x, c.getY(), z))) return;
            double n = noise(x, z), k = Math.max(0, 1 - (d + n * 0.8) * (d + n * 0.8) / (CRATER * CRATER));
            if (k <= 0) return;
            int down = (int) Math.round(DEPTH * Math.pow(k, 0.8) + n * 0.5), up = (int) Math.round(CRATER * 0.85 * Math.sqrt(k)) + 2;
            int bottom = Math.max(l.getMinY() + 1, c.getY() - down), top = Math.min(l.getMaxY(), Math.max(c.getY() + up, l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) < c.getY() + up + 12 ? c.getY() + up + 12 : 0));
            for (int y = top; y >= bottom; y--) {
                BlockState s = l.getBlockState(p.set(x, y, z));
                if (!s.isAir() && !tough(l, p, s)) l.setBlock(p, air, KEEP);
            }
            // le fond : corium au centre, verre et roche brulee, puis terre contaminee
            for (int i = 1; i <= 3; i++) {
                BlockState s = l.getBlockState(p.set(x, bottom - i, z));
                if (s.isAir() || tough(l, p, s)) continue;
                double q = rnd.nextDouble();
                BlockState f = d < 9 + n ? (q < 0.16 && i == 1 && d < 7 ? Blocks.LAVA.defaultBlockState() : q < 0.5 ? Blocks.MAGMA_BLOCK.defaultBlockState() : crust)
                        : d < 23 + n * 2 ? (q < 0.3 ? trin : q < 0.62 ? burnt : q < 0.8 ? basalt : crust)
                        : q < 0.55 ? dirt : q < 0.85 ? ash : burnt;
                l.setBlock(p, f, KEEP);
                if (i == 1 && d > 8 && rnd.nextFloat() < 0.05f && l.getBlockState(p.above()).isAir()) l.setBlock(p.immutable().above(), Blocks.FIRE.defaultBlockState(), KEEP);
            }
        });
    }

    /** Tous les chunks touches par ce rayon sont-ils charges ? */
    private static boolean ready(ServerLevel l, BlockPos c, int r) {
        for (int cx = c.getX() - r >> 4; cx <= c.getX() + r >> 4; cx++) for (int cz = c.getZ() - r >> 4; cz <= c.getZ() + r >> 4; cz++)
            if (l.getChunkSource().getChunkNow(cx, cz) == null) return false;
        return true;
    }

    /** L'eau et la lave du bord coulent dans le trou au lieu de rester en mur. */
    private static void flood(ServerLevel l, BlockPos c, int r) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        ring(r, (dx, dz, d) -> {
            for (int y = c.getY() - DEPTH; y <= c.getY() + CRATER; y++) {
                var f = l.getFluidState(p.set(c.getX() + dx, y, c.getZ() + dz));
                if (!f.isEmpty()) l.scheduleTick(p.immutable(), f.getType(), 5 + l.getRandom().nextInt(20));
            }
        });
    }

    private static void scorch(ServerLevel l, BlockPos c, int r) {
        var rnd = l.getRandom();
        double k = 1 - (r - CRATER) / (double) (SCORCH - CRATER);
        BlockState air = Blocks.AIR.defaultBlockState(), dirt = mod("contaminated_dirt", Blocks.COARSE_DIRT), sand = mod("scorched_sand", Blocks.SAND), ash = mod("fallout_ash", Blocks.GRAY_CONCRETE_POWDER);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        ring(r, (dx, dz, d) -> {
            int x = c.getX() + dx, z = c.getZ() + dz;
            if (!l.isLoaded(p.set(x, c.getY(), z))) return;
            int top = l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            for (int y = top; y > top - 26 && y > l.getMinY(); y--) {
                BlockState s = l.getBlockState(p.set(x, y, z));
                if (s.isAir()) continue;
                String id = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
                if (s.is(BlockTags.LEAVES)) { if (rnd.nextDouble() < 0.35 + k) l.setBlock(p, air, KEEP); continue; }
                if (s.is(BlockTags.LOGS)) { if (rnd.nextDouble() < k * 0.55) l.setBlock(p, air, KEEP); continue; }
                if (id.contains("glass") && !id.contains("turbine")) { if (rnd.nextDouble() < 0.3 + k) l.setBlock(p, air, KEEP); continue; }
                if (s.canBeReplaced() && s.getFluidState().isEmpty()) { l.setBlock(p, air, KEEP); continue; }
                if (rnd.nextDouble() < 0.25 + k * 0.75) {
                    BlockState f = s.is(BlockTags.SAND) ? sand : s.is(Blocks.GRASS_BLOCK) || s.is(BlockTags.DIRT) ? (rnd.nextDouble() < 0.3 ? ash : dirt) : s.is(Blocks.SNOW_BLOCK) ? ash : null;
                    if (f != null) l.setBlock(p, f, KEEP);
                }
                if (rnd.nextDouble() < 0.035 * k && l.getBlockState(p.above()).isAir()) l.setBlock(p.immutable().above(), Blocks.FIRE.defaultBlockState(), KEEP);
                break;
            }
        });
    }

    // ------------------------------------------------------------------ retombees
    /** Radiation (rad/s) des zones de retombees a cet endroit, sans la protection d'un toit. */
    static double fallout(ServerLevel l, BlockPos p) {
        double r = 0;
        long now = l.getGameTime();
        for (Zone z : saved(l).zones) {
            double d = Math.sqrt(z.pos.distSqr(p));
            if (d >= z.radius || z.end <= now) continue;
            double t = Mth.clamp((z.end - now) / (double) FALLOUT_TIME, 0, 1);
            r += FALLOUT_RATE * Math.pow(1 - d / z.radius, 1.2) * (0.25 + 0.75 * t);
        }
        return r;
    }

    static double radiation(ServerLevel l, BlockPos p) {
        double r = fallout(l, p);
        return r <= 0 ? 0 : l.canSeeSky(p.above()) ? r : r * INDOORS;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("uranium").requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("fallout").then(Commands.literal("clear").executes(c -> {
                    Saved s = saved(c.getSource().getLevel());
                    int n = s.zones.size();
                    s.zones.clear();
                    s.setDirty();
                    c.getSource().sendSuccess(() -> Component.literal("Fallout zones cleared: " + n), true);
                    return n;
                })))
                .then(Commands.literal("meltdown").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(c -> {
                    BlockPos p = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos");
                    start(c.getSource().getLevel(), p);
                    c.getSource().sendSuccess(() -> Component.literal("Meltdown started at " + p.toShortString()), true);
                    return 1;
                }))));
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumReactor.MODID, value = Dist.CLIENT)
    public static final class Client {
        static final int LIFE = 1100;              // duree du champignon (55 s)
        static final double SOUND_SPEED = 6;       // blocs par tick : le bruit arrive apres la lumiere

        record Boom(Vec3 c, int born, long seed, Puff[] puffs) {}
        record Puff(double a, double b, double c, double d, double e, double size, int kind) {}

        static final List<Boom> BOOMS = new ArrayList<>();
        static int clock, countAt = -9999, countLeft;
        static BlockPos countPos = BlockPos.ZERO;
        static final List<double[]> LATER = new ArrayList<>(); // instant, puissance, x, y, z

        static void accept(Msg m) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) return;
            BlockPos p = BlockPos.of(m.pos);
            if (m.kind == COUNT) {
                countAt = clock;
                countLeft = m.value;
                countPos = p;
                return;
            }
            countAt = -9999;
            Vec3 c = p.getCenter();
            BOOMS.add(new Boom(c, clock, m.value, puffs(m.value)));
            double d = mc.player.position().distanceTo(c);
            LATER.add(new double[]{clock + d / SOUND_SPEED, Mth.clamp(1.15 - d / 420, 0.15, 1), c.x, c.y, c.z});
        }

        /** Les cubes de fumee : tires une fois, puis deplaces par des formules. kind 0 = chapeau, 1 = pied, 2 = nuage au sol, 3 = boule de feu. */
        static Puff[] puffs(long seed) {
            Random r = new Random(seed);
            List<Puff> out = new ArrayList<>();
            for (int i = 0; i < 420; i++) out.add(new Puff(r.nextDouble() * Math.PI * 2, r.nextDouble() * Math.PI * 2, 0.45 + 0.55 * Math.sqrt(r.nextDouble()), r.nextDouble(), r.nextDouble(), 4.2 + r.nextDouble() * 4.6, 0));
            for (int i = 0; i < 210; i++) out.add(new Puff(r.nextDouble() * Math.PI * 2, r.nextDouble(), Math.sqrt(r.nextDouble()), r.nextDouble(), r.nextDouble(), 2.6 + r.nextDouble() * 3.2, 1));
            for (int i = 0; i < 260; i++) out.add(new Puff(r.nextDouble() * Math.PI * 2, r.nextDouble(), Math.pow(r.nextDouble(), 0.6), r.nextDouble(), r.nextDouble(), 2.2 + r.nextDouble() * 4, 2));
            for (int i = 0; i < 130; i++) out.add(new Puff(r.nextDouble() * Math.PI * 2, Math.acos(1 - r.nextDouble()), 0.6 + 0.4 * r.nextDouble(), r.nextDouble(), r.nextDouble(), 4 + r.nextDouble() * 5, 3));
            return out.toArray(new Puff[0]);
        }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) { BOOMS.clear(); LATER.clear(); countAt = -9999; return; }
            if (mc.isPaused()) return;
            clock++;
            BOOMS.removeIf(b -> clock - b.born > LIFE);
            LATER.removeIf(s -> {
                if (s[0] > clock) return false;
                SoundEvent blast = BuiltInRegistries.SOUND_EVENT.getValue(UraniumReactor.id("reactor_blast"));
                // jouee pres du joueur, du bon cote, pour etre entendue de loin
                Vec3 to = new Vec3(s[2], s[3], s[4]).subtract(mc.player.position());
                Vec3 at = mc.player.getEyePosition().add(to.lengthSqr() < 1 ? Vec3.ZERO : to.normalize().scale(6));
                if (blast != null) mc.level.playLocalSound(at.x, at.y, at.z, blast, SoundSource.BLOCKS, (float) (s[1] * 2.5), (float) (0.8 + 0.2 * s[1]), false);
                UraniumBosses.Client.SHAKES.add(new double[]{UraniumBosses.Client.clock + 90, 90, 4.5 * s[1]});
                return true;
            });
        }

        // -------------------------------------------------------------- champignon
        static double out(double t, double tau) { return 1 - Math.exp(-t / tau); }

        @SubscribeEvent
        public static void geometry(SubmitCustomGeometryEvent e) {
            if (BOOMS.isEmpty()) return;
            Vec3 cam = e.getLevelRenderState().cameraRenderState.pos;
            double now = clock + UraniumBosses.Client.part();
            List<Boom> all = new ArrayList<>(BOOMS);
            UraniumShade.put(1, e.getSubmitNodeCollector(), e.getPoseStack(), RenderTypes.debugQuads(), (pose, vc) -> { for (Boom b : all) cloud(pose, vc, cam, b, (now - b.born) / 20); });
            UraniumShade.put(2, e.getSubmitNodeCollector(), e.getPoseStack(), RenderTypes.dragonRays(), (pose, vc) -> {
                UraniumBosses.Client.Pen pen = new UraniumBosses.Client.Pen(pose, vc, cam);
                for (Boom b : all) light(pen, b, (now - b.born) / 20);
            });
        }

        static void cloud(PoseStack.Pose pose, VertexConsumer vc, Vec3 cam, Boom b, double t) {
            double end = LIFE / 20.0, fade = Mth.clamp((end - t) / 14, 0, 1);
            double height = 16 + 78 * out(t, 8), major = 9 + 25 * out(t, 9), minor = 7 + 11 * out(t, 7), roll = 9 * out(t, 10);
            for (Puff p : b.puffs) {
                double x, y, z, size, heat;
                double born = 0;
                switch (p.kind) {
                    case 0 -> { // chapeau : un tore qui s'enroule
                        born = 0.5 + p.d * 1.2;
                        double phi = p.b + roll, w = minor * p.c;
                        double rad = major * (0.72 + 0.28 * p.e) + Math.cos(phi) * w;
                        x = Math.cos(p.a + t * 0.012) * rad;
                        z = Math.sin(p.a + t * 0.012) * rad;
                        y = height + Math.sin(phi) * w * 0.8 + (p.e < 0.35 ? minor * 0.5 * p.d : 0);
                        size = p.size * (0.75 + 0.75 * out(t, 9));
                        heat = Math.exp(-t / (4 + 8 * (1 - p.c))) * (1.25 - 0.45 * Math.sin(phi));
                    }
                    case 1 -> { // pied
                        born = 0.4 + p.b * 2.2;
                        double h = height * p.b, r = (5.5 + 7 * Math.pow(1 - p.b, 3) + 5 * Math.pow(p.b, 4)) * (0.6 + 0.4 * out(t, 5)) * p.c;
                        double an = p.a + t * 0.25 * (1 - 0.6 * p.b);
                        x = Math.cos(an) * r;
                        z = Math.sin(an) * r;
                        y = h;
                        size = p.size * (0.8 + 0.6 * out(t, 8));
                        heat = Math.exp(-t / (3.5 + 5 * (1 - p.c))) * (1.1 - 0.3 * p.b);
                    }
                    case 2 -> { // nuage de poussiere au ras du sol
                        born = 0.2 + p.d * 0.8;
                        double r = 8 + (30 + 58 * p.c) * out(t, 6);
                        x = Math.cos(p.a) * r;
                        z = Math.sin(p.a) * r;
                        y = -1 + p.b * (3 + 9 * out(t, 4) * (1 - 0.5 * p.c)) + 1.5 * Math.sin(t * 0.5 + p.e * 9);
                        size = p.size * (0.8 + 0.9 * out(t, 6)) * Mth.clamp((30 + 12 * p.e - t) / 9, 0, 1);
                        heat = Math.exp(-t / 1.6) * 0.9;
                    }
                    default -> { // boule de feu des premieres secondes
                        double r = 34 * out(t, 0.55) * p.c, lift = height * 0.55 * out(t, 5);
                        x = Math.cos(p.a) * Math.sin(p.b) * r;
                        z = Math.sin(p.a) * Math.sin(p.b) * r;
                        y = Math.cos(p.b) * r + lift;
                        size = p.size * 1.25 * Mth.clamp((5.5 + 2 * p.d - t) / 3, 0, 1);
                        heat = Math.exp(-t / 3.2) * 1.5;
                    }
                }
                size *= Mth.clamp((t - born) / 0.35 + (p.kind == 3 ? 1 : 0), 0, 1) * (0.25 + 0.75 * fade) * (fade <= 0.02 ? 0 : 1);
                if (size < 0.15) continue;
                cube(pose, vc, b.c.x + x - cam.x, b.c.y + y - cam.y, b.c.z + z - cam.z, size / 2, color(Mth.clamp(heat, 0, 1), 0.75 + 0.25 * p.e, p.kind), (int) (255 * Math.min(1, fade * 1.6)));
            }
        }

        /** Du blanc au jaune, a l'orange, au rouge sombre, puis fumee grise ou poussiere brune. */
        static int color(double h, double shade, int kind) {
            int smoke = kind == 2 ? 0x7A6A58 : 0x5B5450;
            int c = h > 0.75 ? UraniumBosses.Client.mix(0xFFD878, 0xFFFFF0, (h - 0.75) * 4) : h > 0.45 ? UraniumBosses.Client.mix(0xFF7A20, 0xFFD878, (h - 0.45) / 0.3)
                    : h > 0.2 ? UraniumBosses.Client.mix(0x8E3418, 0xFF7A20, (h - 0.2) / 0.25) : UraniumBosses.Client.mix(smoke, 0x8E3418, h / 0.2);
            return UraniumBosses.Client.mix(0, c, h > 0.5 ? 1 : shade);
        }

        static final float[] FACE = {0.52f, 1f, 0.8f, 0.8f, 0.66f, 0.66f};

        static void cube(PoseStack.Pose p, VertexConsumer v, double x, double y, double z, double r, int rgb, int a) {
            float x0 = (float) (x - r), x1 = (float) (x + r), y0 = (float) (y - r), y1 = (float) (y + r), z0 = (float) (z - r), z1 = (float) (z + r);
            // seulement les trois faces tournees vers la camera
            if (y > 0) quad(p, v, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, tone(rgb, 0, a)); else quad(p, v, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, tone(rgb, 1, a));
            if (z > 0) quad(p, v, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, tone(rgb, 2, a)); else quad(p, v, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, tone(rgb, 3, a));
            if (x > 0) quad(p, v, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, tone(rgb, 4, a)); else quad(p, v, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, tone(rgb, 5, a));
        }

        static int tone(int rgb, int f, int a) {
            float k = FACE[f], glow = Math.max(0, ((rgb >> 16 & 255) - 170) / 85f); // ce qui brule n'a pas d'ombre
            k = k + (1 - k) * Math.min(1, glow);
            return a << 24 | (int) ((rgb >> 16 & 255) * k) << 16 | (int) ((rgb >> 8 & 255) * k) << 8 | (int) ((rgb & 255) * k);
        }

        static void quad(PoseStack.Pose p, VertexConsumer v, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, int c) {
            v.addVertex(p, ax, ay, az).setColor(c);
            v.addVertex(p, bx, by, bz).setColor(c);
            v.addVertex(p, cx, cy, cz).setColor(c);
            v.addVertex(p, dx, dy, dz).setColor(c);
        }

        /** Lumiere additive : coeur blanc, onde de choc, anneaux de condensation, colonne. */
        static void light(UraniumBosses.Client.Pen p, Boom b, double t) {
            Vec3 c = b.c;
            if (t < 5) {
                double k = Math.exp(-t / 1.4), r = 40 * out(t, 0.5) + 6;
                for (int i = 0; i < 10; i++) for (int j = 0; j < 20; j++) {
                    double a0 = Math.PI * i / 10, a1 = Math.PI * (i + 1) / 10, b0 = Math.PI * j / 10, b1 = Math.PI * (j + 1) / 10;
                    int in = UraniumBosses.Client.col(0xFFE9B0, 0.5 * k);
                    p.quad(UraniumBosses.Client.sph(c, r, a1, b0), UraniumBosses.Client.sph(c, r, a1, b1), UraniumBosses.Client.sph(c, r, a0, b1), UraniumBosses.Client.sph(c, r, a0, b0), in, in, in, in);
                }
                Random q = new Random(b.seed);
                for (int i = 0; i < 26; i++) {
                    double a = q.nextDouble() * Math.PI * 2, s = q.nextDouble() * 1.25, len = (50 + 90 * q.nextDouble()) * out(t, 0.4);
                    p.line(c, c.add(Math.cos(a) * Math.sin(s) * len, Math.cos(s) * len, Math.sin(a) * Math.sin(s) * len), 2.5 + 3 * q.nextDouble(), UraniumBosses.Client.col(0xFFF2C8, 0.7 * k), 0xFFE0A0);
                }
            }
            // onde de choc : un mur de lumiere qui court au sol
            double r = 22 * t + 4, w = Mth.clamp(1 - t / 6, 0, 1);
            if (w > 0) {
                int n = 72, hi = UraniumBosses.Client.col(0xFFF6E0, 0.55 * w);
                for (int i = 0; i < n; i++) {
                    double a0 = Math.PI * 2 * i / n, a1 = Math.PI * 2 * (i + 1) / n, h = 9 + 5 * Math.sin(i * 1.7);
                    p.quad(UraniumBosses.Client.polar(c, r, a0, -2), UraniumBosses.Client.polar(c, r, a1, -2), UraniumBosses.Client.polar(c, r - 5, a1, h), UraniumBosses.Client.polar(c, r - 5, a0, h), hi, hi, 0xFFE0A0, 0xFFE0A0);
                }
            }
            // deux anneaux de condensation autour du pied
            for (int i = 0; i < 2; i++) {
                double u = t - 1.6 - i * 1.5;
                if (u <= 0 || u > 11) continue;
                double al = 0.34 * Math.min(1, u) * Mth.clamp((11 - u) / 6, 0, 1), rr = 16 + 9 * u;
                UraniumBosses.Client.band(p, c.add(0, 26 + i * 22 + 1.6 * u, 0), rr - 4, rr, 0xE8F0FF, UraniumBosses.Client.col(0xE8F0FF, al), 64, 0);
                UraniumBosses.Client.band(p, c.add(0, 26 + i * 22 + 1.6 * u, 0), rr, rr + 7, UraniumBosses.Client.col(0xE8F0FF, al), 0xE8F0FF, 64, 0);
            }
        }

        // -------------------------------------------------------------- ecran : flash, compte a rebours, brouillard
        @SubscribeEvent
        public static void layers(RegisterGuiLayersEvent e) { e.registerAboveAll(UraniumReactor.id("meltdown_hud"), Client::hud); }

        /** Force du flash (0 a 1) : pleine pendant une demi-seconde, puis l'oeil se rehabitue. */
        static double flash(Minecraft mc, double now) {
            double best = 0;
            for (Boom b : BOOMS) {
                double t = (now - b.born) / 20;
                if (t > 7) continue;
                Vec3 to = b.c.add(0, 14, 0).subtract(mc.player.getEyePosition());
                double near = Mth.clamp(1.2 - to.length() / 520, 0.12, 1), look = 0.62 + 0.38 * mc.player.getViewVector(1).dot(to.normalize());
                boolean open = mc.level.canSeeSky(mc.player.blockPosition().above());
                best = Math.max(best, near * look * (open ? 1 : 0.5) * (t < 0.5 ? 1 : Math.exp(-(t - 0.5) / 1.3)));
            }
            return best;
        }

        static void hud(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) return;
            double now = clock + UraniumBosses.Client.part();
            int w = g.guiWidth(), h = g.guiHeight();
            double f = BOOMS.isEmpty() ? 0 : flash(mc, now) * Math.max(0.35, UraniumBosses.Client.effects());
            if (f > 0.01) g.fill(0, 0, w, h, (int) (Math.min(1, f) * 250) << 24 | UraniumBosses.Client.mix(0xFFB060, 0xFFFFF4, Math.min(1, f * 1.3)));
            double left = countLeft - (now - countAt);
            if (mc.options.hideGui || left <= 0 || now - countAt > 45) return;
            Font font = mc.font;
            double d = Math.sqrt(mc.player.blockPosition().distSqr(countPos));
            boolean blink = (int) (now / 6) % 2 == 0;
            int cx = w / 2, y = 34, half = 104;
            g.fill(cx - half, y, cx + half, y + 46, 0xD0100808);
            for (int x = -half; x < half; x += 12) for (int i = 0; i < 6; i++) { // bandes de danger qui defilent
                int px = cx + x + Math.floorMod((int) (now * 0.6), 12) + i;
                if (px < cx + half) { g.fill(px, y, px + 1, y + 3, 0xFFFFC020); g.fill(px, y + 43, px + 1, y + 46, 0xFFFFC020); }
            }
            g.centeredText(font, "CORE MELTDOWN", cx, y + 7, blink ? 0xFFFF4A3A : 0xFFFFB0A0);
            g.pose().pushMatrix();
            g.pose().translate(cx, y + 17);
            g.pose().scale(1.6f, 1.6f);
            g.centeredText(font, String.format(java.util.Locale.ROOT, "%.1f", left / 20), 0, 0, 0xFFFFFFFF);
            g.pose().popMatrix();
            boolean safe = d > SHOCK;
            g.centeredText(font, safe ? "Out of range: " + (int) d + " m" : "RUN! " + (int) d + " m / " + SHOCK + " m", cx, y + 33, safe ? 0xFF7CE08A : 0xFFFFD040);
        }

        /** Le ciel se voile de cendre dans une zone de retombees, et rougeoie pres d'une explosion recente. */
        @SubscribeEvent
        public static void fog(ViewportEvent.ComputeFogColor e) {
            float k = (float) Mth.clamp(UraniumNuclear.Client.fallout / 5, 0, 0.75);
            double now = clock + UraniumBosses.Client.part();
            float hot = 0;
            for (Boom b : BOOMS) hot = Math.max(hot, (float) (0.7 * Math.exp(-(now - b.born) / 160)));
            if (k > 0.01f) { e.setRed(Mth.lerp(k, e.getRed(), 0.38f * lum(e))); e.setGreen(Mth.lerp(k, e.getGreen(), 0.36f * lum(e))); e.setBlue(Mth.lerp(k, e.getBlue(), 0.30f * lum(e))); }
            if (hot > 0.01f) { e.setRed(Mth.lerp(hot, e.getRed(), 0.95f)); e.setGreen(Mth.lerp(hot, e.getGreen(), 0.42f)); e.setBlue(Mth.lerp(hot, e.getBlue(), 0.16f)); }
        }

        private static float lum(ViewportEvent.ComputeFogColor e) { return Math.min(1, 0.15f + (e.getRed() + e.getGreen() + e.getBlue()) / 2); }
    }
}
