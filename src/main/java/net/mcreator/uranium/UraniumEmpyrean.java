package net.mcreator.uranium;

import java.io.DataInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.mcreator.uranium.entity.UrielEntity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Empyrean : dimension du boss optionnel Uriel (elements MCreator Empyrean + biome EmpyreanVoid). Code personnalise verrouille.
 * Quatre lieux empiles dans les memes chunks (aucun chargement quand le decor change) : cathedrale en ruine (y 0), eclat de nef au-dessus
 * des nuages (y 110), cadran sous l'oeil du ciel (y 200), desert de Trinity (y 285). Blocs lus dans assets/uranium/rig/empyrean.vox.
 * Entree et retour : objet Halo of Trinity.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumEmpyrean {
    static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "empyrean"));
    static final int[] BASE = {0, 0, 110, 200, 285};
    /** Le vide du jugement : au-dessus du plafond du monde, dans la meme colonne. Rien a charger, et le jeu dessine toujours une entite hors des limites. */
    static final Vec3 VOID = new Vec3(0.5, 560, 0.5);
    static final String HOME = "uranium_empyrean_home", SEEN = "uranium_seen_uriel", FELL = "uranium_fell_uriel", KEEP = "uranium_keep_halo", HALO = "halo_of_trinity", LUX = "fiat_lux", WINGS = "wings_of_uriel";
    static final int GOLD = 0xFFD98A;

    static boolean in(Level l) { return l.dimension().equals(KEY); }
    static Vec3 origin(int arena) { return new Vec3(0.5, BASE[Mth.clamp(arena, 1, 4)], 0.5); }
    static int arena(double y) { return y > 262 ? 4 : y > 176 ? 3 : y > 84 ? 2 : 1; }

    @SubscribeEvent
    public static void register(RegisterEvent e) { e.register(Registries.FEATURE, Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "empyrean_terrain"), Terrain::new); }

    static double hash(int x, int y, int z) {
        int n = x * 374761393 + y * 668265263 + z * 1274126177;
        n = (n ^ n >>> 13) * 1274126177;
        return ((n ^ n >>> 16) & 0xFFFF) / 65535.0;
    }

    static double noise(double x, double y, double z) {
        int i = Mth.floor(x), j = Mth.floor(y), k = Mth.floor(z);
        double u = x - i, v = y - j, w = z - k;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        w = w * w * (3 - 2 * w);
        double a = Mth.lerp(v, Mth.lerp(u, hash(i, j, k), hash(i + 1, j, k)), Mth.lerp(u, hash(i, j + 1, k), hash(i + 1, j + 1, k)));
        double b = Mth.lerp(v, Mth.lerp(u, hash(i, j, k + 1), hash(i + 1, j, k + 1)), Mth.lerp(u, hash(i, j + 1, k + 1), hash(i + 1, j + 1, k + 1)));
        return Mth.lerp(w, a, b);
    }

    static double fbm(double x, double y, double z, int o) {
        double s = 0, a = 1, t = 0, f = 1;
        for (int k = 0; k < o; k++) { s += noise(x * f + k * 11.7, y * f + k * 11.7, z * f + k * 11.7) * a; t += a; a *= 0.5; f *= 2; }
        return s / t;
    }

    // ================================================================== les lieux
    static final class Vox { int base, y0, h, n; byte[] a; }
    static Vox[] vox;
    static BlockState[] palette;

    static synchronized void load() {
        if (vox != null) return;
        try (DataInputStream in = UraniumRig.open("/assets/uranium/rig/empyrean.vox")) {
            palette = new BlockState[in.readUnsignedShort()];
            for (int i = 0; i < palette.length; i++) {
                String s = in.readUTF();
                try { palette[i] = BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, s, false).blockState(); }
                catch (Exception x) { palette[i] = BuiltInRegistries.BLOCK.getValue(Identifier.parse(s.replaceAll("\\[.*", ""))).defaultBlockState(); }
            }
            Vox[] v = new Vox[in.readUnsignedByte()];
            for (int i = 0; i < v.length; i++) {
                Vox q = v[i] = new Vox();
                q.base = in.readShort();
                q.y0 = in.readShort();
                q.h = in.readUnsignedShort();
                q.n = in.readUnsignedShort();
                q.a = new byte[q.h * q.n * q.n];
                in.readFully(q.a);
            }
            vox = v;
        } catch (Exception e) { throw new IllegalStateException("empyrean.vox", e); }
    }

    static final class Terrain extends Feature<NoneFeatureConfiguration> {
        Terrain() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            load();
            WorldGenLevel l = c.level();
            int x0 = c.origin().getX() & ~15, z0 = c.origin().getZ() & ~15;
            if (Math.abs(x0 + 8) > 72 || Math.abs(z0 + 8) > 72) return false;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (Vox v : vox) {
                int r = v.n / 2;
                for (int x = Math.max(x0, -r); x < Math.min(x0 + 16, r + 1); x++) for (int z = Math.max(z0, -r); z < Math.min(z0 + 16, r + 1); z++) for (int y = 0; y < v.h; y++) {
                    int k = v.a[(y * v.n + z + r) * v.n + x + r];
                    if (k != 0) l.setBlock(p.set(x, v.base + v.y0 + y, z), palette[k], 2 | 16);
                }
            }
            return true;
        }
    }

    // ------------------------------------------------------------------ remise a neuf d'un monde genere avec d'anciennes arenes
    static final java.util.List<int[]> TODO = new ArrayList<>();
    static ServerLevel cleaned;

    static int version() { load(); int h = 1; for (Vox v : vox) h = h * 31 + java.util.Arrays.hashCode(v.a); for (BlockState s : palette) h = h * 31 + s.toString().hashCode(); return h; }
    static java.nio.file.Path mark(ServerLevel l) { return l.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("uranium_empyrean.txt"); }

    /** Compare une fois par partie les arenes du monde a celles du mod ; les morceaux a verifier passent quelques-uns par tick. */
    static void check(ServerLevel l) {
        if (cleaned == l) return;
        cleaned = l;
        load();
        TODO.clear();
        try { if (java.nio.file.Files.exists(mark(l)) && java.nio.file.Files.readString(mark(l)).trim().equals(String.valueOf(version()))) return; } catch (java.io.IOException x) { return; }
        int r = 0;
        for (Vox v : vox) r = Math.max(r, v.n / 2);
        for (int x = -r >> 4; x <= r >> 4; x++) for (int z = -r >> 4; z <= r >> 4; z++) TODO.add(new int[]{x, z});
        TODO.sort(java.util.Comparator.comparingInt(a -> a[0] * a[0] + a[1] * a[1]));
    }

    static void renew(ServerLevel l, int n) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        BlockState air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        for (; n > 0 && !TODO.isEmpty(); n--) {
            int[] c = TODO.removeFirst();
            var k = l.getChunk(c[0], c[1]);
            for (Vox v : vox) {
                int r = v.n / 2, x0 = c[0] << 4, z0 = c[1] << 4;
                for (int x = Math.max(x0, -r); x < Math.min(x0 + 16, r + 1); x++) for (int z = Math.max(z0, -r); z < Math.min(z0 + 16, r + 1); z++) for (int y = 0; y < v.h; y++) {
                    int i = v.a[(y * v.n + z + r) * v.n + x + r];
                    BlockState s = i == 0 ? air : palette[i];
                    p.set(x, v.base + v.y0 + y, z);
                    if (k.getBlockState(p) != s) l.setBlock(p, s, 2 | 16);
                }
            }
        }
        if (TODO.isEmpty()) try { java.nio.file.Files.writeString(mark(l), String.valueOf(version())); } catch (java.io.IOException x) { cleaned = l; }
    }

    // ================================================================== entree et sortie
    static final Map<UUID, Long> BUSY = new HashMap<>();
    /** Combat gagne : pas de nouvel Uriel tant que quelqu'un est la. */
    static boolean won;
    static int ready;
    /** Difficulte choisie avec le Halo (0 : selon les joueurs presents). */
    static int squad;

    /** Donnees du joueur qui survivent a la mort. */
    static CompoundTag kept(Player p) {
        CompoundTag d = p.getPersistentData(), t = d.getCompoundOrEmpty(Player.PERSISTED_NBT_TAG);
        d.put(Player.PERSISTED_NBT_TAG, t);
        return t;
    }

    /** Mort dans ce combat : une seule vie par essai, il faut attendre que les autres finissent. */
    static boolean barred(ServerPlayer p) {
        ServerLevel em = p.level().getServer().getLevel(KEY);
        UraniumUriel f = em == null ? null : fight(em);
        return f != null && !f.over() && !p.isCreative() && f.b.getStringUUID().equals(kept(p).getStringOr(FELL, ""));
    }

    static void say(ServerPlayer p, String s) { p.sendOverlayMessage(Component.literal(s).withStyle(ChatFormatting.GOLD)); }

    static UraniumUriel fight(ServerLevel l) {
        for (Map.Entry<Entity, UraniumBosses.Fight> e : UraniumBosses.FIGHTS.entrySet())
            if (e.getValue() instanceof UraniumUriel r && e.getKey().level() == l && !e.getKey().isRemoved()) return r;
        return null;
    }

    static void depart(ServerLevel l, Vec3 c) { UraniumBossArt.with(UraniumBossArt.URIEL, () -> leave(l, c)); }

    private static void leave(ServerLevel l, Vec3 c) {
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, c.add(0, 0.05, 0), 6, 0, 0, 70, GOLD);
        UraniumBosses.fx(l, UraniumBosses.IMPLODE, c.add(0, 2, 0), 9, 0, 0, 66, GOLD);
        UraniumBosses.fx(l, UraniumBosses.RAYS, c.add(0, 2.4, 0), 5, 0, 0, 70, 0xFFF3D0);
        for (int i = 0; i < 60; i++) UraniumBosses.later(4 + i, () -> { ServerLevel em = l.getServer().getLevel(KEY); if (em != null) { check(em); if (!TODO.isEmpty()) renew(em, 2); } });
        for (int i = 0; i < 4; i++) {
            int k = i;
            UraniumBosses.later(2 + i * 18, () -> {
                UraniumBosses.sound(l, c, "block.bell.use", 4, 0.5f + k * 0.08f);
                UraniumBosses.sound(l, c, "block.beacon.power_select", 2, 0.6f + k * 0.15f);
                UraniumBosses.fx(l, UraniumBosses.RING, c, 0.5, 6 + k * 2, 1.2, 16, GOLD);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.12 * (k + 1), 0, 0, 10, 0);
            });
        }
        UraniumBosses.later(70, () -> {
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 3, 40, 0, 24, 0xFFF3D0);
            UraniumBosses.fx(l, UraniumBosses.FLASH, c, 1, 0, 0, 24, 0xFFF6DC);
            UraniumBosses.sound(l, c, "entity.lightning_bolt.thunder", 3, 1.4f);
            ServerLevel em = l.getServer().getLevel(KEY);
            if (em == null) return;
            check(em);
            if (!TODO.isEmpty()) renew(em, 999);
            UraniumUriel f = fight(em);
            int a = f == null ? 1 : Math.max(1, f.phase());
            int n = 0;
            for (ServerPlayer p : new ArrayList<>(l.players())) {
                if (p.position().distanceTo(c) > 6.5 || p.isSpectator() || barred(p)) continue;
                CompoundTag t = new CompoundTag();
                t.putString("dim", l.dimension().identifier().toString());
                t.putDouble("x", p.getX());
                t.putDouble("y", p.getY());
                t.putDouble("z", p.getZ());
                p.getPersistentData().put(HOME, t);
                p.teleport(new TeleportTransition(em, origin(a).add(((n % 5) - 2) * 1.3, 0.1, a == 1 ? 31 : 24), Vec3.ZERO, 180, 0, TeleportTransition.DO_NOTHING));
                n++;
            }
        });
    }

    static void home(ServerPlayer p) {
        CompoundTag t = p.getPersistentData().getCompoundOrEmpty(HOME);
        ServerLevel o = p.level().getServer().overworld(), l = o;
        Vec3 at = null;
        if (t.contains("dim")) {
            ServerLevel q = p.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(t.getStringOr("dim", "minecraft:overworld"))));
            if (q != null && q.dimension() != KEY) { l = q; at = new Vec3(t.getDoubleOr("x", 0), t.getDoubleOr("y", 100), t.getDoubleOr("z", 0)); }
        }
        if (at == null) at = Vec3.atBottomCenterOf(o.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, o.getRespawnData().pos()));
        UraniumCinema.release(p);
        p.teleport(new TeleportTransition(l, at, Vec3.ZERO, p.getYRot(), 0, TeleportTransition.DO_NOTHING));
        UraniumBosses.sound(l, at, "block.bell.resonate", 1.5f, 0.8f);
    }

    // ================================================================== objets
    /** L'aureole vient d'etre posee sur l'autel de l'aube (UraniumShrines). */
    static void rise(ServerPlayer sp, ServerLevel l) {
        if (BUSY.getOrDefault(sp.getUUID(), 0L) > l.getGameTime()) return;
        BUSY.put(sp.getUUID(), l.getGameTime() + 110);
        if (l.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) { say(sp, "Uriel does not answer in peaceful difficulty."); return; }
        if (barred(sp)) { say(sp, "You have fallen. The gates stay shut until this fight is over."); return; }
        ServerLevel em = l.getServer().getLevel(KEY);
        UraniumUriel f = em == null ? null : fight(em);
        if (f != null && !f.over()) { depart(l, sp.position()); return; } // le combat a deja commence : on le rejoint
        BUSY.remove(sp.getUUID());
        UraniumSquad.ask(sp, "Uriel", GOLD, 6.5, n -> {
            if (sp.level() != l || BUSY.getOrDefault(sp.getUUID(), 0L) > l.getGameTime() || !UraniumBosses.holds(sp.getMainHandItem(), HALO) || !UraniumShrines.near(sp, HALO)) return;
            BUSY.put(sp.getUUID(), l.getGameTime() + 110);
            squad = n;
            depart(l, sp.position());
        });
    }

    @SubscribeEvent
    public static void onUseItem(PlayerInteractEvent.RightClickItem e) {
        if (e.getHand() != InteractionHand.MAIN_HAND) return;
        Player p = e.getEntity();
        ItemStack s = e.getItemStack();
        if (UraniumBosses.holds(s, HALO)) {
            if (!in(p.level())) return; // ailleurs : UraniumShrines
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
            if (!(p instanceof ServerPlayer sp) || !(p.level() instanceof ServerLevel l) || BUSY.getOrDefault(p.getUUID(), 0L) > l.getGameTime()) return;
            BUSY.put(p.getUUID(), l.getGameTime() + 110);
            UraniumUriel f = fight(l);
            if (f != null && !f.over() && !sp.isCreative()) { say(sp, "The light will not let you leave."); return; }
            home(sp);
        } else if (UraniumBosses.holds(s, LUX) && !p.getCooldowns().isOnCooldown(s)) {
            boolean big = p.isSecondaryUseActive();
            p.getCooldowns().addCooldown(s, big ? 200 : 26);
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
            p.swing(InteractionHand.MAIN_HAND);
            if (!(p.level() instanceof ServerLevel l)) return;
            s.hurtAndBreak(big ? 4 : 1, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            UraniumBossArt.with(UraniumBossArt.URIEL, () -> { if (big) judgment(l, p); else crescent(l, p); });
        }
    }

    /** Wings of Uriel : portees a la place du plastron, vol libre en survie et six fois un plastron de netherite (bareme du 2026-12-26). L'element MCreator reste un objet simple. */
    @SubscribeEvent
    public static void onComponents(ModifyDefaultComponentsEvent e) {
        e.modify(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, WINGS)), (DataComponentMap.Builder b) -> {
            b.set(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.CHEST).setEquipSound(SoundEvents.ARMOR_EQUIP_ELYTRA).setDamageOnHurt(false).build());
            b.set(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.builder()
                    .add(NeoForgeMod.CREATIVE_FLIGHT, wing("flight", 1), EquipmentSlotGroup.CHEST)
                    .add(Attributes.ARMOR, wing("armor", 48), EquipmentSlotGroup.CHEST)
                    .add(Attributes.ARMOR_TOUGHNESS, wing("toughness", 18), EquipmentSlotGroup.CHEST)
                    .add(Attributes.KNOCKBACK_RESISTANCE, wing("knockback", 0.6), EquipmentSlotGroup.CHEST).build());
        });
    }
    static AttributeModifier wing(String n, double v) { return new AttributeModifier(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "wings_of_uriel_" + n), v, AttributeModifier.Operation.ADD_VALUE); }

    static List<LivingEntity> foes(ServerLevel l, Player p, AABB box) {
        List<LivingEntity> o = new ArrayList<>();
        for (LivingEntity t : l.getEntitiesOfClass(LivingEntity.class, box)) if (t != p && !(t instanceof Player) && t.isAlive()) o.add(t);
        return o;
    }

    /** Fiat Lux, clic droit : croissant de lumiere qui file devant. */
    static void crescent(ServerLevel l, Player p) {
        Vec3 d = p.getLookAngle(), from = p.getEyePosition().add(0, -0.3, 0);
        java.util.Set<Entity> done = new java.util.HashSet<>();
        UraniumBossArms.daylight(l, p, from, d, 9, 1.9);
        for (int i = 0; i < 9; i++) {
            int k = i;
            UraniumBosses.later(1 + i, () -> {
                Vec3 c = from.add(d.scale(1.5 + k * 1.9));
                Vec3 side = d.cross(new Vec3(0, 1, 0)).normalize(), a = c.add(side.scale(1.9)), b = c.subtract(side.scale(1.9));
                for (LivingEntity t : foes(l, p, new AABB(a, b).inflate(1.1))) if (done.add(t)) UraniumBosses.hurt(l, p, t, 9, new Vec3(d.x * 0.5, 0.15, d.z * 0.5), 0);
            });
        }
    }

    /** Fiat Lux, accroupi : le jugement. Cinq colonnes de lumiere la ou l'on regarde. */
    static void judgment(ServerLevel l, Player p) {
        Vec3 eye = p.getEyePosition(), to = eye.add(p.getLookAngle().scale(30));
        Vec3 c = l.clip(new net.minecraft.world.level.ClipContext(eye, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getLocation();
        UraniumBossArms.sun(l, p, c);
        for (int i = 0; i < 5; i++) {
            double a = Math.PI * 2 * i / 4;
            Vec3 q = i == 4 ? c : c.add(Math.cos(a) * 3.4, 0, Math.sin(a) * 3.4), g = new Vec3(q.x, UraniumBosses.ground(l, q.x, q.y, q.z), q.z);
            int at = i == 4 ? 26 : 10 + i * 3;
            UraniumBosses.fx(l, UraniumBosses.CIRCLE, g, 2.2, 0, 0, at, 0xFFE9A8);
            UraniumBosses.later(at, () -> {
                UraniumBosses.fx(l, UraniumBosses.PILLAR, g, 1.7, 22, 0, 12, 0xFFF3D0);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, g, 0.3, 0, 0, 8, 0);
                UraniumBosses.fx(l, UraniumBosses.RING, g, 0.4, 3.4, 0.8, 9, 0xFFE9A8);
                UraniumBossArt.scar(l, g, 2, 60, 0xFFE9A8);
                UraniumBosses.sound(l, g, "entity.lightning_bolt.impact", 1.5f, 1.3f);
                for (LivingEntity t : foes(l, p, new AABB(g.x - 2.2, g.y - 1, g.z - 2.2, g.x + 2.2, g.y + 6, g.z + 2.2))) UraniumBosses.hurt(l, p, t, 12, new Vec3(0, 0.5, 0), 0);
            });
        }
    }

    // ================================================================== vie de la dimension
    @SubscribeEvent
    public static void onTick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !in(l)) return;
        if (l.players().isEmpty()) { won = false; ready = 0; return; }
        check(l);
        if (!TODO.isEmpty()) { renew(l, 2); return; }
        UraniumUriel f = fight(l);
        for (ServerPlayer p : new ArrayList<>(l.players())) {
            if (p.isSpectator() || UraniumCinema.held(p) || p.isDeadOrDying()) continue;
            int a = f != null && !f.over() ? Math.max(1, f.phase()) : arena(p.getY());
            Vec3 o = origin(a);
            double x = p.getX() - o.x, z = p.getZ() - o.z, r = Math.hypot(x, z), y = p.getY() - o.y;
            if (y < (a == 4 ? -4 : -13) || y > (a == 4 ? 34 : 66) || r > 70) { // tombe dans les nuages, ou parti trop loin
                double k = Math.min(1, 24 / Math.max(1, r));
                Vec3 to = r > 70 ? o.add(0, 0.2, 24) : new Vec3(o.x + x * k, o.y + 0.2, o.z + z * k);
                p.teleportTo(to.x, to.y, to.z);
                p.setDeltaMovement(0, 0, 0);
                p.hurtMarked = true;
                p.fallDistance = 0;
                if (f != null && !f.over() && !p.isCreative()) p.hurtServer(l, l.damageSources().magic(), 7);
                UraniumBosses.fx(l, UraniumBosses.PILLAR, to, 1.4, 18, 0, 16, 0xFFF3D0);
                UraniumBosses.sound(l, to, "block.bell.resonate", 1.2f, 1.3f);
            } else if (a == 4 && r > 43.5 || a == 1 && r > 40 && y < 20) {
                p.setDeltaMovement(-x / r * 0.6, 0.12, -z / r * 0.6);
                p.hurtMarked = true;
            }
        }
        if (f == null && !won) {
            boolean here = true;
            for (ServerPlayer p : l.players()) here &= p.connection.hasClientLoaded();
            ready = here ? ready + 1 : 0;
            if (ready > 14 && l.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL && l.isPositionEntityTicking(BlockPos.containing(origin(1))) && l.getEntitiesOfClass(UrielEntity.class, new AABB(origin(1), origin(4)).inflate(120)).isEmpty()) {
                ready = 0;
                Entity b = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "uriel")).create(l, EntitySpawnReason.TRIGGERED);
                if (b instanceof Mob m) {
                    Vec3 o = origin(1);
                    m.snapTo(o.x, o.y, o.z - 13, 0, 0);
                    m.addTag(UraniumBosses.SUMMONED);
                    UraniumSquad.mark(m, squad);
                    m.setPersistenceRequired();
                    l.addFreshEntity(m);
                }
            }
        }
    }

    static final Vec3 RIFT = new Vec3(0.5, 286.2, 18.5);

    static boolean locked(Level l, Player who) { return in(l) && (who == null || !who.isCreative()); }

    @SubscribeEvent
    public static void onBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent e) { if (e.getLevel() instanceof Level l && locked(l, e.getPlayer())) e.setCanceled(true); }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) { if (e.getLevel() instanceof Level l && locked(l, e.getEntity() instanceof Player p ? p : null)) e.setCanceled(true); }

    /** Les affaires d'un joueur mort l'attendent sous le portail de la cathedrale, sans disparaitre ; un Halo revient avec lui pour retenter sa chance. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel l) || !in(l)) return;
        UraniumUriel f = fight(l);
        if (f != null) kept(p).putString(FELL, f.b.getStringUUID());
        for (java.util.Iterator<ItemEntity> it = e.getDrops().iterator(); it.hasNext();) {
            ItemStack s = it.next().getItem();
            if (!UraniumBosses.holds(s, HALO)) continue;
            kept(p).putBoolean(KEEP, true);
            s.shrink(1);
            if (s.isEmpty()) it.remove();
            break;
        }
        Random r = new Random();
        for (ItemEntity i : e.getDrops()) {
            i.setPos(0.5 + (r.nextDouble() - 0.5) * 3, 0.4, 31.5 + (r.nextDouble() - 0.5) * 3);
            i.setDeltaMovement(Vec3.ZERO);
            i.setUnlimitedLifetime();
        }
    }

    @SubscribeEvent
    public static void onRespawn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !kept(p).getBooleanOr(KEEP, false)) return;
        kept(p).remove(KEEP);
        ItemStack s = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, HALO)));
        if (!p.getInventory().add(s)) p.drop(s, false);
        say(p, "The Halo came back with you.");
    }

    // ================================================================== client : ciels, nuages, boule de feu
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static final RenderType[] SKY = new RenderType[6];

        static RenderType sky(int k) {
            if (SKY[k] == null) SKY[k] = RenderType.create("uranium_empyrean_sky", RenderSetup.builder(UraniumRigClient.SOLID_P).withTexture("Sampler0", Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "textures/environment/empyrean_" + k + ".png"), () -> RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR)).bufferSize(1 << 16).createRenderSetup());
            return SKY[k];
        }
        static RenderType dawnSky;

        static boolean here() { Minecraft mc = Minecraft.getInstance(); return mc.level != null && in(mc.level); }

        static Mob boss() {
            Mob b = null;
            for (Mob m : UraniumBosses.Client.BOSSES.keySet()) if (m instanceof UrielEntity) b = m;
            return b;
        }

        /** Lieu affiche : celui de la cinematique, sinon celui ou se trouve le joueur. 0 = le vide. */
        static int place() {
            Minecraft mc = Minecraft.getInstance();
            if (UraniumCinema.Client.filming()) {
                int p = UraniumCinema.Client.place(UraniumCinema.Client.now(UraniumBosses.Client.part()));
                if (p >= 0) return p;
                return UraniumCinema.Client.phase;
            }
            if (mc.player.getY() > 440) return 0;
            return arena(mc.player.getY());
        }

        static double fire = 0.24, fireO = 0.24, dawn, dawnO;
        static float[][] cloudA, cloudB, ballA, ballB, stemA, stemB, dustA, dustB, plain;
        static int madeAt = -99, shown = -1;

        /** Avancement de l'explosion figee : les secondes reprennent leur cours a mesure qu'Uriel perd sa vie. */
        static double wantFire() {
            if (UraniumCinema.Client.playing() && !UraniumCinema.Client.cur.fire.isEmpty() && UraniumCinema.Client.place(UraniumCinema.Client.now(0)) == 4) return UraniumCinema.Client.line(UraniumCinema.Client.cur.fire, UraniumCinema.Client.now(0), 0.24);
            Mob b = boss();
            if (b == null) return won() ? 1 : fire;
            return UraniumBosses.phase(b) >= 4 ? 0.24 + 0.31 * (1 - b.getHealth() / b.getMaxHealth()) : 0.24;
        }
        static boolean won() { return dawn > 0.5; }

        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || mc.isPaused() || !here()) { shown = -1; if (mc.level == null || !here()) { dawn = dawnO = 0; fire = fireO = 0.24; } return; }
            int p = place();
            fireO = fire;
            dawnO = dawn;
            boolean cine = UraniumCinema.Client.playing();
            fire = cine ? wantFire() : fire + (wantFire() - fire) * 0.05;
            if (cine && !UraniumCinema.Client.cur.dawn.isEmpty()) dawn = UraniumCinema.Client.line(UraniumCinema.Client.cur.dawn, UraniumCinema.Client.now(0), 0);
            else if (boss() != null && UraniumBosses.phase(boss()) >= 1 && !(UraniumBosses.attack(boss()) == UraniumUriel.DEATH)) dawn = 0;
            double t = UraniumBosses.Client.clock;
            if (p == 2) { cloudA = cloudB == null || shown != 2 ? clouds(t) : cloudB; cloudB = clouds(t + 1); }
            if (p == 4) {
                if (plain == null) plain = plain();
                boolean jump = shown != 4 || Math.abs(fire - fireO) > 0.02;
                ballA = jump || ballB == null ? ball(t, fire, dawn) : ballB;
                ballB = ball(t + 1, fire, dawn);
                stemA = jump || stemB == null ? stem(t, fire, dawn) : stemB;
                stemB = stem(t + 1, fire, dawn);
                dustA = jump || dustB == null ? dust(t, fire, dawn) : dustB;
                dustB = dust(t + 1, fire, dawn);
            }
            shown = p;
        }

        // -------------------------------------------------------------- grilles de points : {x, y, z, r, g, b}
        static final int[] FIRE_T = {0, 22, 42, 60, 78, 100}, FIRE_C = {0x1A0C10, 0x5A1C12, 0xD2491A, 0xFF8F2A, 0xFFD267, 0xFFFBE8};

        static void ramp(int[] at, int[] c, double v, float[] o, int k) {
            v = Mth.clamp(v, 0, 1) * 100;
            int i = 0;
            while (i < at.length - 2 && v > at[i + 1]) i++;
            double f = Mth.clamp((v - at[i]) / (at[i + 1] - at[i]), 0, 1);
            for (int j = 0; j < 3; j++) o[k + j] = (float) (Mth.lerp(f, c[i] >> 16 - j * 8 & 255, c[i + 1] >> 16 - j * 8 & 255) / 255);
        }

        static void cool(float[] o, int k, double d) {
            if (d <= 0) return;
            d *= 0.92;
            double l = o[k] * 0.3 + o[k + 1] * 0.55 + o[k + 2] * 0.15;
            double[] a = {0.54, 0.415, 0.525}, b = {1, 0.86, 0.75};
            for (int j = 0; j < 3; j++) o[k + j] = (float) (o[k + j] * (1 - d) + (a[j] * (1 - l) + b[j] * l) * d);
        }

        static float[][] clouds(double t) {
            int n = 52;
            float[][] g = new float[n][n * 6];
            double[] h = new double[n * n], S = new double[n];
            for (int i = 0; i < n; i++) { double u = i * 2.0 / (n - 1) - 1; S[i] = Math.signum(u) * Math.pow(Math.abs(u), 1.6) * 230; }
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) h[i * n + j] = fbm(S[j] * 0.035 + t * 0.0035, S[i] * 0.035 - t * 0.0012, t * 0.0016, 4);
            int[] at = {0, 45, 75, 100}, c = {0x8F86B8, 0xE3CDD4, 0xFFF2DF, 0xFFFFFF};
            for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                double x = S[j], z = S[i], d = Math.hypot(x, z) / 230, v = h[i * n + j];
                double dz = i < n - 1 ? (h[(i + 1) * n + j] - v) / Math.max(1, S[i + 1] - z) : 0;
                int k = j * 6;
                g[i][k] = (float) x;
                g[i][k + 1] = (float) (-13 + (v - 0.5) * 13 - d * d * 6);
                g[i][k + 2] = (float) z;
                ramp(at, c, 0.62 - dz * 9 + (v - 0.5) * 1.4, g[i], k + 3);
                double f = Math.pow(Mth.clamp((d - 0.35) / 0.65, 0, 1), 1.3);
                g[i][k + 3] = (float) Mth.lerp(f, g[i][k + 3], 1);
                g[i][k + 4] = (float) Mth.lerp(f, g[i][k + 4], 0.863);
                g[i][k + 5] = (float) Mth.lerp(f, g[i][k + 5], 0.659);
            }
            return g;
        }

        static double radius(double p) { return p < 0.30 ? Mth.lerp(Math.pow(p / 0.30, 0.6), 8, 92) : Mth.lerp((p - 0.30) / 0.70, 92, 78); }
        static double height(double p) { return p < 0.30 ? -4 : Mth.lerp(Math.pow((p - 0.30) / 0.70, 1.2), -4, 128); }
        static final double FAR = -215;

        static float[][] ball(double t, double p, double d) {
            int n = 64, m = 32;
            float[][] g = new float[m + 1][(n + 1) * 6];
            double R = radius(p), cy = height(p);
            for (int i = 0; i <= m; i++) for (int j = 0; j <= n; j++) {
                double a = Math.PI * 2 * (j % n) / n, e = Math.PI * i / m - Math.PI / 2, x = Math.cos(a) * Math.cos(e), y = Math.sin(e), z = Math.sin(a) * Math.cos(e);
                double w = fbm(x * 3.1 + 20, y * 3.1 - t * 0.010, z * 3.1 + 20, 4), v = fbm(x * 7.3 + 23, y * 7.3 - t * 0.018, z * 7.3 + 21, 3), r = R * (1 + (w - 0.5) * (0.16 + 0.35 * p));
                int k = j * 6;
                g[i][k] = (float) (x * r);
                g[i][k + 1] = (float) (y * r * Mth.lerp(p, 1, 0.78) + cy);
                g[i][k + 2] = (float) (z * r + FAR);
                ramp(FIRE_T, FIRE_C, 1.02 - 0.42 * p + (v - 0.5) * (0.7 + 0.9 * p) + (w - 0.5) * 0.8 - 0.25 * Math.max(0, -y) * p, g[i], k + 3);
                cool(g[i], k + 3, d);
            }
            return g;
        }

        static float[][] stem(double t, double p, double d) {
            if (p < 0.32) return new float[0][];
            int n = 40, m = 16;
            float[][] g = new float[m + 1][(n + 1) * 6];
            double top = height(p) - radius(p) * 0.35;
            for (int i = 0; i <= m; i++) {
                double u = i / (double) m, r0 = (26 + 34 * Math.exp(-u * 9) + 22 * Math.exp(-(1 - u) * 6)) * Math.min(1, (p - 0.30) * 5), y = Mth.lerp(u, -8, top);
                for (int j = 0; j <= n; j++) {
                    double a = Math.PI * 2 * (j % n) / n, c = Math.cos(a), s = Math.sin(a), r = r0 * (1 + (fbm(c * 2.2 + 9, y * 0.03 - t * 0.012, s * 2.2 + 9, 3) - 0.5) * 0.7);
                    int k = j * 6;
                    g[i][k] = (float) (c * r);
                    g[i][k + 1] = (float) y;
                    g[i][k + 2] = (float) (s * r + FAR);
                    ramp(FIRE_T, FIRE_C, 0.86 - 0.40 * p + (fbm(c * 4 + 30, y * 0.06 - t * 0.02, s * 4 + 30, 3) - 0.5) * 1.3, g[i], k + 3);
                    cool(g[i], k + 3, d);
                }
            }
            return g;
        }

        static float[][] dust(double t, double p, double d) {
            int n = 64, m = 8;
            float[][] g = new float[m + 1][(n + 1) * 6];
            double R = Mth.lerp(Math.pow(Math.min(1, p * 1.25), 0.55), 10, 138);
            int[] at = {0, 50, 100}, c = {0x3A1C18, 0xB8562A, 0xFFD08A};
            for (int i = 0; i <= m; i++) for (int j = 0; j <= n; j++) {
                double th = Math.PI * i / m, a = Math.PI * 2 * (j % n) / n, x = Math.cos(a), z = Math.sin(a), w = fbm(x * 5 + 40 + t * 0.006, th + t * 0.006, z * 5 + 40, 3), r = (9 + 16 * p) * (1 + (w - 0.5) * 1.2);
                int k = j * 6;
                g[i][k] = (float) (x * (R - Math.cos(th) * r));
                g[i][k + 1] = (float) (-7 + Math.sin(th) * r);
                g[i][k + 2] = (float) (z * (R - Math.cos(th) * r) + FAR);
                ramp(at, c, 0.45 + (w - 0.5) * 1.4 + 0.3 * Math.sin(th), g[i], k + 3);
                cool(g[i], k + 3, d);
            }
            return g;
        }

        static float[][] plain() {
            double[] r = {46, 60, 85, 130, 220, 420};
            int n = 72;
            float[][] g = new float[r.length][(n + 1) * 6];
            int[] at = {0, 45, 100}, c = {0x241510, 0x7A4426, 0xFFB765};
            for (int i = 0; i < r.length; i++) for (int j = 0; j <= n; j++) {
                double a = Math.PI * 2 * j / n, x = Math.sin(a) * r[i], z = -Math.cos(a) * r[i];
                int k = j * 6;
                g[i][k] = (float) x;
                g[i][k + 1] = r[i] > 50 ? -1.4f : -1.05f;
                g[i][k + 2] = (float) z;
                ramp(at, c, 0.22 + 0.62 * Math.max(0, Math.cos(a)) * Mth.clamp(r[i] / 200, 0.25, 1) + (fbm(x * 0.05 + 50, 0, z * 0.05 + 50, 3) - 0.5) * 0.35, g[i], k + 3);
            }
            return g;
        }

        static void grid(UraniumCinema.Client.Ink p, float[][] a, float[][] b, double f, Vec3 o, double warm) {
            if (a == null || b == null || a.length != b.length) return;
            for (int i = 0; i + 1 < a.length; i++) for (int j = 0; j + 11 < a[i].length; j += 6) {
                pt(p, a[i], b[i], j, f, o, warm);
                pt(p, a[i], b[i], j + 6, f, o, warm);
                pt(p, a[i + 1], b[i + 1], j + 6, f, o, warm);
                pt(p, a[i + 1], b[i + 1], j, f, o, warm);
            }
        }

        static void pt(UraniumCinema.Client.Ink p, float[] a, float[] b, int k, double f, Vec3 o, double warm) {
            int r = (int) (Mth.lerp(warm, Mth.lerp(f, a[k + 3], b[k + 3]), 0.86) * 255), g = (int) (Mth.lerp(warm, Mth.lerp(f, a[k + 4], b[k + 4]), 0.66) * 255), l = (int) (Mth.lerp(warm, Mth.lerp(f, a[k + 5], b[k + 5]), 0.52) * 255);
            p.v(o.x + Mth.lerp(f, a[k], b[k]), o.y + Mth.lerp(f, a[k + 1], b[k + 1]), o.z + Mth.lerp(f, a[k + 2], b[k + 2]), 0xFF000000 | r << 16 | g << 8 | l);
        }

        /** Ciel texture autour de la camera, rabote en haut et en bas pour cacher les autres lieux. */
        static void dome(PoseStack.Pose pose, VertexConsumer vc, Vec3 cam, double lo, double hi, int color) {
            int n = 48, m = 24;
            for (int i = 0; i < n; i++) for (int j = 0; j < m; j++) {
                corner(pose, vc, cam, i, j, n, m, lo, hi, color);
                corner(pose, vc, cam, i + 1, j, n, m, lo, hi, color);
                corner(pose, vc, cam, i + 1, j + 1, n, m, lo, hi, color);
                corner(pose, vc, cam, i, j + 1, n, m, lo, hi, color);
            }
        }

        static void corner(PoseStack.Pose pose, VertexConsumer vc, Vec3 cam, int i, int j, int n, int m, double lo, double hi, int color) {
            double a = Math.toRadians(-180 + i * 360.0 / n), el = 90 - j * 180.0 / m, e = Math.toRadians(el), x = Math.sin(a) * Math.cos(e), y = Math.sin(e), z = -Math.cos(a) * Math.cos(e), d = 300;
            if (y > 0.001) d = Math.min(d, Math.max(20, hi - cam.y) / y);
            if (y < -0.001) d = Math.min(d, Math.max(4, cam.y - lo) / -y);
            vc.addVertex(pose, (float) (x * d), (float) (y * d), (float) (z * d)).setUv(Mth.clamp(i / (float) n, 0.0005f, 0.9995f), (float) Mth.clamp((90 - el) / 120, 0.001, 0.999)).setColor(color);
        }

        static final double[][] LIMIT = {{-300, 600}, {-46, 92}, {87, 186}, {181, 278}, {277, 700}};

        @SubscribeEvent
        public static void onGeometry(SubmitCustomGeometryEvent e) {
            if (!here()) return;
            Vec3 cam = e.getLevelRenderState().cameraRenderState.pos;
            float part = UraniumBosses.Client.part();
            double now = UraniumBosses.Client.clock + part;
            int p = place();
            var c = e.getSubmitNodeCollector();
            var ps = e.getPoseStack();
            boolean film = UraniumCinema.Client.filming();
            double tc = film ? UraniumCinema.Client.now(part) : 0;
            if (p == 0) { // fond noir : gros plan (sphere proche, le decor disparait) ou vide du jugement (sphere lointaine)
                boolean night = film && UraniumCinema.Client.cur.name.equals("vers4") && tc >= 98;
                double r = film && !UraniumCinema.Client.judging() ? 9 : 150;
                decor(e, cam, 0, now, film && !night && r > 9 ? tc : -1, film ? tc : -1, 0);
                if (night) return;
                UraniumShade.put(c, ps, UraniumRigClient.PAINT, (pose, vc) -> ball(new UraniumCinema.Client.Ink(pose, vc, cam), cam, r));
                return;
            }
            double dim = film ? UraniumCinema.Client.line(UraniumCinema.Client.cur.dim, tc, 1) : 1, dw = Mth.lerp(part, dawnO, dawn);
            int g = (int) (255 * dim), cl = 0xFF000000 | g << 16 | g << 8 | g;
            double[] L = LIMIT[p];
            UraniumShade.put(c, ps, sky(p == 4 && dw >= 0.999 ? 5 : p), (pose, vc) -> dome(pose, vc, cam, L[0], L[1], cl));
            if (p == 4 && dw > 0.001 && dw < 0.999) {
                if (dawnSky == null) dawnSky = UraniumRigClient.FADE.apply(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "textures/environment/empyrean_5.png"));
                int a = (int) (dw * 255) << 24 | 0xFFFFFF;
                UraniumShade.put(-1, c.order(-1), ps, dawnSky, (pose, vc) -> dome(pose, vc, cam, L[0], L[1], a));
            }
            Vec3 o = origin(p);
            double fr = Mth.lerp(part, fireO, fire);
            decor(e, cam, p, now, film ? tc : -1, film ? tc : -1, fr);
            UraniumShade.put(c, ps, UraniumRigClient.PAINT, (pose, vc) -> {
                UraniumCinema.Client.Ink k = new UraniumCinema.Client.Ink(pose, vc, cam);
                if (p == 1 || p == 2) UraniumCinema.Client.feathers(k, o.add(0, 9, 0), 13, 0xFFF4DC, now % 660 + 60, 40, 700);
                if (p == 2) grid(k, cloudA, cloudB, part, o, 0);
                if (p == 3) rings(k, now);
                if (p == 4) {
                    grid(k, ballA, ballB, part, o, 0);
                    grid(k, stemA, stemB, part, o, 0);
                    grid(k, dustA, dustB, part, o, 0);
                    grid(k, plain, plain, 0, o, dw * 0.8);
                }
            });
            UraniumShade.put(c, ps, UraniumRigClient.LIGHT, (pose, vc) -> {
                UraniumCinema.Client.Ink k = new UraniumCinema.Client.Ink(pose, vc, cam);
                if (p == 1) {
                    if (!film) UraniumCinema.Client.cone(k, o.add(0, -0.2, 0), o.add(0, 61, 0), 3.6, 8, 0xFFDC9A, 0.05, 0.02, 20);
                    for (int i = 0; i < 1; i++) { // jour colore de la rosace ; les autres verrieres sont dans UraniumDecor
                        double a = Math.toRadians(i * 30), s = Math.sin(a), z = -Math.cos(a);
                        int[] col = {0xFFE0A0, 0x6699D8, 0xE5B533, 0xD87F33, 0xB04040, 0x7F5FD2};
                        UraniumCinema.Client.cone(k, o.add(s * 37, i == 0 ? 24 : 19, z * 37), o.add(s * 13, 0, z * 13), i == 0 ? 7 : 2.6, i == 0 ? 9 : 4.2, col[i % 6], 0.055 + 0.015 * Math.sin(now * 0.02 + i), 0, 14);
                    }
                }
                if (p == 4) {
                    Vec3 b = o.add(0, height(fr), FAR);
                    double r = radius(fr);
                    UraniumCinema.Client.disc(k, b.add(0, r * 0.3, r), r * 3.4, 0xFF9A40, 0.85 * (1 - dw), 32);
                    UraniumCinema.Client.disc(k, b.add(0, 0, r * 1.02), r * 1.5, 0xFFD890, 0.55 * (1 - dw * 0.8), 32);
                }
                if (dawn > 0.9 && boss() == null && p == 4) { // passage du retour
                    double s = 1 + 0.06 * Math.sin(now * 0.1);
                    UraniumCinema.Client.cone(k, RIFT.add(0, -1.3, 0), RIFT.add(0, 26, 0), 1.3 * s, 2.2 * s, 0xFFE9B0, 0.42, 0, 20);
                    UraniumCinema.Client.disc(k, RIFT, 2.4 * s, 0xFFE9B0, 0.7, 20);
                }
            });
        }

        // -------------------------------------------------------------- ce qui vit dans le lieu
        private static final UraniumDecor.Ink[] INK = {new UraniumDecor.Ink(), new UraniumDecor.Ink(), new UraniumDecor.Ink()};
        private static int ink;

        static void decor(SubmitCustomGeometryEvent e, Vec3 cam, int p, double now, double film, double tc, double fr) {
            UraniumDecor.Ink k = INK[ink = (ink + 1) % 3];
            org.joml.Matrix4f m = e.getLevelRenderState().cameraRenderState.viewRotationMatrix;
            k.clear();
            k.cam = cam;
            k.rt = new Vec3(m.m00(), m.m10(), m.m20());
            k.up = new Vec3(m.m01(), m.m11(), m.m21());
            k.fw = new Vec3(-m.m02(), -m.m12(), -m.m22());
            k.o = tc >= 0 ? UraniumCinema.Client.origin(tc) : origin(Math.max(1, p));
            UraniumDecor.draw(k, p, now, film, tc >= 0 ? UraniumCinema.Client.cur.shake : java.util.List.of(), i -> tc >= 0 ? UraniumCinema.Client.sky(i, tc) : 1, fr);
            if (tc >= 0) UraniumDecor.film(k, UraniumCinema.Client.cur.fx, tc);
            var c = e.getSubmitNodeCollector();
            var ps = e.getPoseStack();
            for (int i = 0; i < k.tn.length; i++) if (k.tn[i] > 0) { int j = i; c.submitCustomGeometry(ps, stone(i), (pose, vc) -> tiles(pose, vc, k.tp[j], k.tc[j], k.tn[j])); }
            if (k.n > 0) UraniumShade.put(c, ps, UraniumRigClient.PAINT, (pose, vc) -> flush(pose, vc, k.p, k.c, k.n));
            if (k.m > 0) UraniumShade.put(c, ps, UraniumRigClient.LIGHT, (pose, vc) -> flush(pose, vc, k.l, k.k, k.m));
        }

        private static final RenderType[] STONE = new RenderType[UraniumDecor.TILES.length];
        private static RenderType stone(int i) { if (STONE[i] == null) STONE[i] = net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(Identifier.withDefaultNamespace("textures/block/" + UraniumDecor.TILES[i] + ".png")); return STONE[i]; }

        /** La lumiere est deja dans la couleur : normale vers le haut = aucun ombrage en plus. */
        private static void tiles(PoseStack.Pose pose, VertexConsumer vc, float[] p, int[] c, int n) {
            for (int i = 0; i < n * 4; i++) vc.addVertex(pose, p[i * 5], p[i * 5 + 1], p[i * 5 + 2]).setColor(c[i / 4]).setUv(p[i * 5 + 3], p[i * 5 + 4]).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, 0, 1, 0);
        }

        private static void flush(PoseStack.Pose pose, VertexConsumer vc, float[] p, int[] c, int n) {
            for (int i = 0; i < n * 4; i++) vc.addVertex(pose, p[i * 3], p[i * 3 + 1], p[i * 3 + 2]).setColor(c[i]);
        }

        static void ball(UraniumCinema.Client.Ink p, Vec3 c, double r) {
            for (int i = 0; i < 16; i++) for (int j = 0; j < 8; j++) {
                double a0 = Math.PI * 2 * i / 16, a1 = Math.PI * 2 * (i + 1) / 16, e0 = Math.PI * j / 8 - Math.PI / 2, e1 = Math.PI * (j + 1) / 8 - Math.PI / 2;
                p.quad(sph(c, r, a0, e0), sph(c, r, a1, e0), sph(c, r, a1, e1), sph(c, r, a0, e1), 0xFF020104, 0xFF020104, 0xFF020104, 0xFF020104);
            }
        }
        static Vec3 sph(Vec3 c, double r, double a, double e) { return c.add(Math.cos(a) * Math.cos(e) * r, Math.sin(e) * r, Math.sin(a) * Math.cos(e) * r); }

        /** Roues d'or immenses dans le ciel du cadran. */
        static void rings(UraniumCinema.Client.Ink p, double now) {
            Vec3 o = origin(3).add(0, 40, 0);
            for (int k = 0; k < 3; k++) {
                double R = 118 + k * 26, w = 5 + k * 1.5;
                org.joml.Quaternionf q = new org.joml.Quaternionf().rotateY((float) (now * 0.0011 * (k % 2 == 0 ? 1 : -1) + k * 1.1)).rotateX((float) (1.05 + 0.32 * k + 0.12 * Math.sin(now * 0.0016 + k))).rotateZ((float) (now * 0.0016));
                org.joml.Vector3f x = q.transform(new org.joml.Vector3f(1, 0, 0)), y = q.transform(new org.joml.Vector3f(0, 1, 0)), z = q.transform(new org.joml.Vector3f(0, 0, 1));
                int n = 96;
                Vec3 h = new Vec3(z.x, z.y, z.z).scale(w), hb = h.scale(1.10);
                Vec3[] d = new Vec3[n + 1];
                for (int i = 0; i <= n; i++) { double a = Math.PI * 2 * i / n; d[i] = new Vec3(x.x * Math.cos(a) + y.x * Math.sin(a), x.y * Math.cos(a) + y.y * Math.sin(a), x.z * Math.cos(a) + y.z * Math.sin(a)); }
                for (int i = 0; i < n; i++) {
                    Vec3 d0 = d[i], d1 = d[i + 1], a0 = o.add(d0.scale(R)), a1 = o.add(d1.scale(R)), b0 = o.add(d0.scale(R + 3)), b1 = o.add(d1.scale(R + 3)), i0 = o.add(d0.scale(R - 1.2)), i1 = o.add(d1.scale(R - 1.2));
                    double s = 0.42 + 0.30 * Math.abs(d0.y) + (i % 2 == 0 ? 0.05 : 0);
                    int cl = UraniumCinema.Client.shade(0xD9A441, s), c2 = UraniumCinema.Client.shade(0x8A4D16, s), hi = UraniumCinema.Client.shade(0xFFE3A0, Math.min(1, s + 0.35)), lo = UraniumCinema.Client.shade(0x4A2A10, s);
                    p.quad(a0.add(h), a1.add(h), a1.subtract(h), a0.subtract(h), cl, cl, c2, c2);
                    p.quad(b0.add(h), b1.add(h), b1.subtract(h), b0.subtract(h), c2, c2, lo, lo);
                    for (int g = -1; g <= 1; g += 2) { // tranches et bourrelets
                        Vec3 e = h.scale(g), f = hb.scale(g), in = h.scale(g * 0.86);
                        p.quad(a0.add(e), a1.add(e), b1.add(e), b0.add(e), hi, hi, cl, cl);
                        p.quad(i0.add(f), i1.add(f), i1.add(in), i0.add(in), hi, hi, cl, cl);
                        p.quad(i0.add(in), i1.add(in), a1.add(in), a0.add(in), cl, cl, lo, lo);
                        p.quad(i0.add(f), i1.add(f), b1.add(f), b0.add(f), hi, hi, cl, cl);
                    }
                    Vec3 m = d0.add(d1).scale(0.5).normalize(), t = d1.subtract(d0).normalize();
                    for (int g = -1; g <= 1; g += 2) { // filets graves
                        Vec3 e = h.scale(0.70 * g), f = h.scale(0.62 * g), j0 = o.add(d0.scale(R - 0.05)), j1 = o.add(d1.scale(R - 0.05));
                        p.quad(j0.add(e), j1.add(e), j1.add(f), j0.add(f), lo, lo, lo, lo);
                    }
                    if (i % 8 != 4 && i % 8 != 0) { // clous
                        Vec3 c = o.add(m.scale(R - 0.12)), u = t.scale(R * 0.011), v = h.scale(0.20), top = c.subtract(m.scale(0.55));
                        p.quad(c.subtract(u), c.add(v), top, top, hi, cl, hi, hi);
                        p.quad(c.add(v), c.add(u), top, top, cl, c2, cl, cl);
                        p.quad(c.add(u), c.subtract(v), top, top, c2, lo, c2, c2);
                        p.quad(c.subtract(v), c.subtract(u), top, top, lo, cl, cl, cl);
                    }
                    if (i % 8 == 0) { // dents tournees vers le centre
                        Vec3 tip = o.add(m.scale(R - (i % 16 == 0 ? 15 : 7)));
                        for (int g = -1; g <= 1; g += 2) { Vec3 e = h.scale(0.30 * g); p.quad(o.add(d0.scale(R - 1)).add(e), o.add(d1.scale(R - 1)).add(e), tip, tip, hi, cl, cl, hi); p.quad(o.add(d0.scale(R - 1)), o.add(d0.scale(R - 1)).add(e), tip, tip, c2, c2, cl, cl); p.quad(o.add(d1.scale(R - 1)), o.add(d1.scale(R - 1)).add(e), tip, tip, c2, c2, cl, cl); }
                    }
                    if (i % 8 == 4) { // heures : plaque sombre, chiffre romain lumineux
                        Vec3 c = o.add(m.scale(R - 0.25)), u = t.scale(R * 0.052), v = h.scale(0.62);
                        p.quad(c.subtract(u).subtract(v), c.add(u).subtract(v), c.add(u).add(v), c.subtract(u).add(v), 0xFF160A28, 0xFF160A28, 0xFF26103C, 0xFF26103C);
                        numeral(p, c.subtract(m.scale(0.25)), u.scale(0.70), v.scale(0.62), 1 + i / 8);
                    }
                }
            }
        }

        static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"};

        /** Chiffre romain en traits : u = demi-largeur, v = demi-hauteur. */
        static void numeral(UraniumCinema.Client.Ink p, Vec3 c, Vec3 u, Vec3 v, int k) {
            String s = ROMAN[(k - 1) % 12];
            double n = s.length(), w = 2 / Math.max(3, n), x = -w * n / 2;
            for (int i = 0; i < s.length(); i++, x += w) {
                double a = x + w * 0.16, b = x + w * 0.84, m = x + w * 0.5;
                switch (s.charAt(i)) {
                    case 'I' -> stroke(p, c, u, v, m, -1, m, 1);
                    case 'V' -> { stroke(p, c, u, v, a, 1, m, -1); stroke(p, c, u, v, b, 1, m, -1); }
                    default -> { stroke(p, c, u, v, a, 1, b, -1); stroke(p, c, u, v, b, 1, a, -1); }
                }
            }
        }

        static void stroke(UraniumCinema.Client.Ink p, Vec3 c, Vec3 u, Vec3 v, double x0, double y0, double x1, double y1) {
            Vec3 a = c.add(u.scale(x0)).add(v.scale(y0)), b = c.add(u.scale(x1)).add(v.scale(y1)), t = u.normalize().scale(v.length() * 0.13);
            p.quad(a.subtract(t), a.add(t), b.add(t), b.subtract(t), 0xFFF6C8FF, 0xFFF6C8FF, 0xFFC060FF, 0xFFC060FF);
        }
    }
}
