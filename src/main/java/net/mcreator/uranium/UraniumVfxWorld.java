package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Declencheurs des effets du catalogue (2026-12-28, demande de Frivolus : ameliorer les effets de tout le mod). Code personnalise verrouille.
 *
 * Presque tout est vu par le client, sans paquet : attaque et phase des boss, creatures blessees ou mortes, coups d'epee, machines qui tournent (etat du bloc), blocs radioactifs,
 * air des regions, armures completes. Le serveur ne signale que ce que le client ignore : touche, critique, mort par une arme du mod, bloc casse, recherche obtenue, irradiation.
 * Un effet absent du catalogue ne fait rien : on peut donc ajouter une creature ou une machine ici sans dessin, ou retirer un effet du catalogue sans toucher au code.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumVfxWorld {
    private UraniumVfxWorld() {}

    /** Matiere d'un bloc touche par une balle : « gun/hit/... ». */
    static String surface(BlockState s) {
        SoundType t = s.getSoundType();
        String id = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        if (s.getFluidState().is(FluidTags.WATER)) return "water";
        if (s.is(BlockTags.LEAVES)) return "leaves";
        if (METALS.contains(t)) return "metal";
        if (t == SoundType.GLASS) return id.contains("glass") || id.contains("pane") ? "glass" : "crystal";
        if (t == SoundType.AMETHYST || t == SoundType.AMETHYST_CLUSTER) return "crystal";
        if (t == SoundType.SAND || t == SoundType.SUSPICIOUS_SAND || t == SoundType.SOUL_SAND) return "sand";
        if (t == SoundType.SNOW || t == SoundType.POWDER_SNOW) return "snow";
        if (t == SoundType.WOOL) return "wool";
        if (t == SoundType.SLIME_BLOCK || t == SoundType.HONEY_BLOCK) return "slime";
        if (s.is(BlockTags.LOGS) || s.is(BlockTags.PLANKS) || t == SoundType.WOOD || t == SoundType.CHERRY_WOOD || t == SoundType.BAMBOO_WOOD || t == SoundType.NETHER_WOOD) return "wood";
        if (t == SoundType.GRASS && s.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty() || t == SoundType.CROP || t == SoundType.VINE) return "plant";
        if (id.contains("concrete") || id.contains("asphalt")) return "concrete";
        return t == SoundType.GRASS || t == SoundType.GRAVEL || t == SoundType.ROOTED_DIRT || t == SoundType.MUD || t == SoundType.NYLIUM ? "dirt" : "stone";
    }
    private static final Set<SoundType> METALS = Set.of(SoundType.METAL, SoundType.IRON, SoundType.COPPER, SoundType.NETHERITE_BLOCK, SoundType.ANVIL, SoundType.CHAIN, SoundType.LANTERN);

    // ================================================================== serveur
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingDamageEvent.Post e) {
        LivingEntity x = e.getEntity();
        if (!(x.level() instanceof ServerLevel l) || e.getHealthDamage() <= 0) return;
        String m = UraniumArsenal.metal(e.getSource());
        if (m != null && e.getSource().getEntity() instanceof LivingEntity by) {
            Vec3 c = x.getBoundingBox().getCenter(), to = by.getEyePosition().subtract(c).normalize();
            boolean crit = by.fallDistance > 0 && !by.onGround();
            UraniumVfx.fx(l, "melee/" + m + (crit ? "/crit" : "/hit"), c.add(to.scale(x.getBbWidth() * 0.5)), to, Mth.clamp(x.getBbHeight() / 1.8, 0.7, 2), 0xFFFFFF);
        }
        if (x instanceof ServerPlayer p && e.getHealthDamage() > 1) { String a = suit(p); if (a != null) UraniumVfx.fx(l, "armor/" + a + "_hit", p.position().add(0, 1, 0)); }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent e) {
        if (e.isCanceled() || !(e.getEntity().level() instanceof ServerLevel l)) return;
        String m = UraniumArsenal.metal(e.getSource());
        if (m != null) UraniumVfx.fx(l, "melee/" + m + "/kill", e.getEntity().getBoundingBox().getCenter(), Vec3.ZERO, Mth.clamp(e.getEntity().getBbHeight() / 1.8, 0.7, 2.4), 0xFFFFFF);
    }

    /** Premiere etiquette contenue dans le nom du bloc : effet « break/... ». */
    private static final String[][] BROKEN = {{"rawuranium", "uranium"}, {"yellowcake", "uranium"}, {"plutonium", "plutonium"}, {"polonium", "polonium"}, {"thorium", "thorium"}, {"bismuth", "bismuth"}, {"fluorite", "fluorite"}, {"zicron", "zircon"}, {"monazite", "monazite"},
            {"trinitite", "trinitite"}, {"lead", "lead"}, {"plomb", "lead"}, {"oil", "oil"}, {"mushroom", "fungus"}, {"mycelium", "fungus"}, {"sprout", "plant"}, {"reed", "plant"}, {"shrub", "plant"}, {"needles", "plant"}, {"ash", "ash"}, {"scorched", "ash"}, {"waste", "waste"}, {"corium", "waste"}};

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBreak(BreakBlockEvent e) {
        if (e.isCanceled() || !(e.getLevel() instanceof ServerLevel l)) return;
        Identifier id = BuiltInRegistries.BLOCK.getKey(e.getState().getBlock());
        if (id.getNamespace().equals(UraniumBosses.MODID)) for (String[] b : BROKEN) if (id.getPath().contains(b[0])) { UraniumVfx.fx(l, "break/" + b[1], Vec3.atCenterOf(e.getPos())); return; }
    }

    private static final Map<Player, Set<String>> KNOWN = new WeakHashMap<>();
    private static final Map<Player, String> SUITS = new WeakHashMap<>();

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        if (p.tickCount % 10 == 0) {
            Set<String> now = p.getData(UraniumTechTree.TechTreeCommon.UNLOCKED), was = KNOWN.put(p, now);
            if (was != null && now.size() > was.size() && now.size() - was.size() < 12) for (String id : now) if (!was.contains(id) && UraniumTechTree.TechTree.BY_ID.get(id) instanceof UraniumTechTree.TechNode n) { UraniumVfx.fx(p.level(), "tree/" + n.cat().id(), p.position().add(0, 1.1, 0)); break; }
            String s = suit(p), old = SUITS.put(p, s == null ? "" : s);
            if (s != null && old != null && !old.equals(s)) UraniumVfx.fx(p.level(), "armor/" + s + "_full", p.position().add(0, 1, 0));
        }
        if (p.tickCount % 8 == 0) {
            double d = p.getData(UraniumRadiation.DOSE);
            if (d >= UraniumRadiation.HUNGER) UraniumVfx.fx(p.level(), "radiation/" + (d >= UraniumRadiation.WITHER ? 4 : d >= UraniumRadiation.POISON ? 3 : d >= UraniumRadiation.WEAKNESS ? 2 : 1), p.position());
        }
    }

    private static final String[] SETS = {"plutonium", "polonium", "radium", "uranium", "thorium"};
    private static final EquipmentSlot[] WORN = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    /** L'armure complete portee, ou null. */
    static String suit(LivingEntity p) {
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.isEmpty()) return null;
        String id = BuiltInRegistries.ITEM.getKey(chest.getItem()).toString();
        for (String s : SETS) if (id.startsWith("uranium:" + s + "_armor")) {
            for (EquipmentSlot w : WORN) if (!BuiltInRegistries.ITEM.getKey(p.getItemBySlot(w).getItem()).toString().startsWith("uranium:" + s + "_armor")) return null;
            return s;
        }
        return null;
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        private static final RandomSource R = RandomSource.create();
        private static final class Seen { int attack = -1, hurt; boolean swing, dead; float at; }
        private static final Map<Entity, Seen> SEEN = new WeakHashMap<>();
        private static final Map<EntityType<?>, String> KIND = new HashMap<>();
        private static final Map<Block, String> AMBIENT = new IdentityHashMap<>();
        private static final Map<Block, Object[]> RUNS = new IdentityHashMap<>(); // [nom d'effet, propriete] ; tableau vide : sans effet
        private static final List<BlockEntity> WORKING = new ArrayList<>();
        /** Ces entiers ne disent pas que la machine tourne. */
        private static final Set<String> STILL = Set.of("heat", "water", "age", "rotation", "blockstate");

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft m = Minecraft.getInstance();
            ClientLevel l = m.level;
            if (l == null || m.player == null) { SEEN.clear(); WORKING.clear(); return; }
            if (m.isPaused()) return;
            UraniumVfx.Client.Quality q = UraniumVfx.Client.quality();
            Vec3 cam = m.gameRenderer.getMainCamera().position();
            for (Entity x : l.entitiesForRendering()) if (x instanceof LivingEntity y && !y.isInvisible() && y.distanceToSqr(cam) < 72 * 72) living(l, m, y, q, cam);
            blocks(l, cam, q);
            machines(l, cam, q);
            air(l, cam, q);
        }

        private static void run(String n, Vec3 p, Vec3 v, double k, int c) { UraniumVfx.Client.run(n, p, v, k, c); }

        // ------------------------------------------------------------------ creatures, boss et joueurs
        private static void living(ClientLevel l, Minecraft m, LivingEntity x, UraniumVfx.Client.Quality q, Vec3 cam) {
            boolean player = x instanceof Player;
            String id = player ? "" : KIND.computeIfAbsent(x.getType(), t -> { Identifier i = BuiltInRegistries.ENTITY_TYPE.getKey(t); return i.getNamespace().equals(UraniumBosses.MODID) ? i.getPath() : ""; });
            Seen s = SEEN.computeIfAbsent(x, k -> new Seen());
            // coup d'arme blanche
            boolean swing = x.swinging && (!s.swing || x.attackAnim < s.at);
            s.swing = x.swinging;
            s.at = x.attackAnim;
            if (swing) {
                String[] w = UraniumArsenal.style(x.getMainHandItem());
                boolean mine = x == m.player && m.options.getCameraType().isFirstPerson();
                if (!UraniumBossArms.Client.swing(x, mine) && w != null) {
                    Vec3 f = x.getLookAngle(), at = w[1].equals("smash") && !mine ? x.position().add(f.multiply(1.4, 0, 1.4)).add(0, 0.1, 0) : x.getEyePosition().add(f.scale(mine ? 2.1 : 1.2)).add(0, -0.35, 0);
                    if (!mine || !w[1].equals("smash")) run("melee/" + w[0] + "/" + w[1], at, f, mine ? 0.8 : 1, 0xFFFFFF);
                }
            }
            if (player) {
                boolean mine = x == m.player && m.options.getCameraType().isFirstPerson();
                if (!mine && (x.tickCount + x.getId()) % 5 == 0) { String a = suit(x); if (a != null) run("armor/" + a, x.position(), Vec3.ZERO, 1, 0xFFFFFF); }
                return;
            }
            if (id.isEmpty()) return;
            double h = x.getBbHeight();
            Vec3 c = x.position().add(0, h * 0.5, 0);
            int hurt = x.hurtTime;
            boolean hit = hurt > s.hurt, first = s.attack < 0;
            s.hurt = hurt;
            boolean boss = UraniumBosses.isBoss(x);
            if (boss) {
                double k = Mth.clamp(h / 3.6, 0.8, 2.6);
                int a = UraniumBosses.attack(x), p = UraniumBosses.phase(x), c0 = UraniumBosses.Client.tint((net.minecraft.world.entity.Mob) x);
                if (a != s.attack) { s.attack = a; if (a > 0 && !first) run("boss/" + id + "/atk" + a, a == UraniumBosses.fightDeath(x) ? c : x.position().add(0, h * 0.3, 0), x.getLookAngle(), k, c0); }
                if (hit) run("boss/" + id + "/hurt", c.add(R.nextGaussian() * x.getBbWidth() * 0.3, R.nextGaussian() * h * 0.2, R.nextGaussian() * x.getBbWidth() * 0.3), Vec3.ZERO, k, c0);
                if (x.isAlive() && (x.tickCount + x.getId()) % 6 == 0) run("boss/" + id + "/aura" + Mth.clamp(id.equals("ylem") ? 1 + p / 3 : p, 1, 3), x.position().add(0, h * 0.25, 0), Vec3.ZERO, k, c0);
                return;
            }
            double k = Mth.clamp(Math.max(h / 1.6, x.getBbWidth() / 1.2), 0.45, 2.2);
            if (first) { s.attack = 0; if (x.tickCount < 5) run("mob/" + id + "/arrive", x.position(), Vec3.ZERO, k, 0xFFFFFF); }
            if (hit && x.isAlive()) run("mob/" + id + "/hurt", c, Vec3.ZERO, k, 0xFFFFFF);
            if (!x.isAlive() && !s.dead) { s.dead = true; run("mob/" + id + "/death", c, Vec3.ZERO, k, 0xFFFFFF); }
            if (x.isAlive() && (x.tickCount + x.getId()) % 9 == 0 && x.distanceToSqr(cam) < 4.0 * q.near * q.near && R.nextDouble() < 0.7 * q.rate) run("mob/" + id + "/idle", c, Vec3.ZERO, k, 0xFFFFFF);
        }

        // ------------------------------------------------------------------ blocs qui rayonnent : quelques cases au hasard autour de la camera
        private static void blocks(ClientLevel l, Vec3 cam, UraniumVfx.Client.Quality q) {
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            int r = Math.min(16, q.near);
            for (int i = (int) (220 * q.rate); i > 0; i--) {
                p.set(cam.x + R.nextInt(r) - R.nextInt(r), cam.y + R.nextInt(r) - R.nextInt(r), cam.z + R.nextInt(r) - R.nextInt(r));
                BlockState s = l.getBlockState(p);
                if (s.isAir()) continue;
                String n = AMBIENT.computeIfAbsent(s.getBlock(), b -> {
                    Identifier id = BuiltInRegistries.BLOCK.getKey(b);
                    if (!id.getNamespace().equals(UraniumBosses.MODID)) return "";
                    String x = "block/" + id.getPath().replace("_deepslate", "").replace("deepslate_", "").replace("deepslate", "");
                    return UraniumVfx.Client.has(x) ? x : "";
                });
                if (n.isEmpty() || R.nextInt(3) != 0) continue;
                Vec3 at = Vec3.atCenterOf(p);
                if (s.isSolidRender()) { // sur une face a l'air libre
                    Direction d = Direction.getRandom(R);
                    if (l.getBlockState(p.relative(d)).isSolidRender()) continue;
                    at = at.add(d.getUnitVec3().scale(0.8));
                }
                run(n, at, Vec3.ZERO, 1, 0xFFFFFF);
            }
        }

        // ------------------------------------------------------------------ machines : l'etat du bloc dit si elle tourne
        private static Object[] kind(Block b) {
            Identifier id = BuiltInRegistries.BLOCK.getKey(b);
            String n = "machine/" + id.getPath();
            if (!id.getNamespace().equals(UraniumBosses.MODID) || !UraniumVfx.Client.has(n)) return new Object[0];
            Property<?> best = null;
            for (Property<?> p : b.getStateDefinition().getProperties()) if (p instanceof BooleanProperty && Set.of("on", "active", "leaking").contains(p.getName()) || best == null && p instanceof IntegerProperty && !STILL.contains(p.getName())) best = p;
            return best == null ? new Object[]{n} : new Object[]{n, best};
        }

        private static boolean on(BlockState s, Object[] k, ClientLevel l) {
            if (k.length == 0) return false;
            String n = (String) k[0];
            if (n.endsWith("solarpanel")) return l.isBrightOutside();
            if (k.length == 1) return false; // les grandes machines sont signalees par le serveur
            Object v = s.getValue((Property<?>) k[1]);
            return v instanceof Boolean b ? b : v instanceof Integer i && i > 0;
        }

        private static void machines(ClientLevel l, Vec3 cam, UraniumVfx.Client.Quality q) {
            long now = l.getGameTime();
            if (now % 20 == 0) {
                WORKING.clear();
                int cx = Mth.floor(cam.x) >> 4, cz = Mth.floor(cam.z) >> 4;
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (l.getChunkSource().getChunkNow(cx + x, cz + z) instanceof LevelChunk c)
                    for (BlockEntity b : c.getBlockEntities().values()) if (WORKING.size() < 160 && RUNS.computeIfAbsent(b.getBlockState().getBlock(), Client::kind).length > 0) WORKING.add(b);
            }
            if (now % 3 != 0) return;
            double far = 4.0 * q.near * q.near;
            for (BlockEntity b : WORKING) {
                BlockPos p = b.getBlockPos();
                if (b.isRemoved() || p.distToCenterSqr(cam) > far || (now / 3 + p.hashCode()) % 2 != 0) continue;
                BlockState s = l.getBlockState(p);
                Object[] k = RUNS.computeIfAbsent(s.getBlock(), Client::kind);
                if (on(s, k, l)) run((String) k[0], Vec3.atCenterOf(p).add(0, 0.55, 0), Vec3.ZERO, 1, 0xFFFFFF);
            }
        }

        // ------------------------------------------------------------------ l'air des regions et des arenes
        private static String arena = "";

        private static void air(ClientLevel l, Vec3 cam, UraniumVfx.Client.Quality q) {
            if (l.dimension() == Level.OVERWORLD || l.dimension() == Level.NETHER || l.dimension() == Level.END) return;
            if (l.getGameTime() % 40 == 0) {
                arena = l.dimension().identifier().equals(UraniumReactor.id("ground_zero")) ? "arena/ground_zero" : "";
                for (Entity x : l.entitiesForRendering()) if (x instanceof LivingEntity y && UraniumBosses.isBoss(y) && x.distanceToSqr(cam) < 80 * 80) arena = "arena/" + BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).getPath();
            }
            double want = 1.1 * q.rate;
            for (int i = R.nextDouble() < want % 1 ? (int) want + 1 : (int) want; i > 0; i--) {
                Vec3 at = cam.add(R.nextGaussian() * 8, R.nextDouble() * 11 - 3, R.nextGaussian() * 8);
                BlockPos p = BlockPos.containing(at);
                if (!l.getBlockState(p).isAir()) continue;
                Identifier b = l.getBiome(p).unwrapKey().map(k -> k.identifier()).orElse(null);
                if (b != null && b.getNamespace().equals(UraniumBosses.MODID)) run("biome/" + b.getPath(), at, Vec3.ZERO, 1, 0xFFFFFF);
                if (!arena.isEmpty() && R.nextInt(2) == 0) run(arena, at, Vec3.ZERO, 1, 0xFFFFFF);
            }
        }
    }
}
