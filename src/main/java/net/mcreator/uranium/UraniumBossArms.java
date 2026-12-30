package net.mcreator.uranium;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.AttackSweepParticle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import static net.mcreator.uranium.UraniumBossArt.crescent;
import static net.mcreator.uranium.UraniumBossArt.glyph;
import static net.mcreator.uranium.UraniumBossArt.scar;
import static net.mcreator.uranium.UraniumBosses.bolt;
import static net.mcreator.uranium.UraniumBosses.dir;
import static net.mcreator.uranium.UraniumBosses.fx;
import static net.mcreator.uranium.UraniumBosses.later;

/**
 * Les dix armes laissees par les boss : ce qu'on voit et ce qu'on entend quand on s'en sert (demande du 2026-12-30). Code personnalise verrouille.
 *
 *  - Coup dans le vide : le client dessine la lame qui balaie l'air (SWEEP) ou l'estoc (DART), vu par tous, sans paquet (UraniumVfxWorld voit partir le bras).
 *  - Coup porte, coup fatal : le serveur ajoute l'eclat et la marque propre a l'arme.
 *  - Competences : la mise en scene est ici, une methode par competence ; degats, portee et recharge restent dans la classe de chaque boss.
 *
 * Modeles et mouvements : tools/atelier/boss_armes.js et BossArmRenderer. Sons : uranium_boss:arm_ARME_ROLE (tools/atelier/boss_bruits.py).
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumBossArms {
    /** move : tranche (coups alternes), masse (de haut en bas), estoc, large (toujours a plat). size : rayon du coup, en blocs. */
    record Arm(String id, int style, int color, int pale, Move move, double size) {}
    enum Move { SLASH, SMASH, THRUST, WIDE }

    private static final Map<String, Arm> ARMS = new HashMap<>();
    private static void arm(String id, int style, int color, int pale, Move move, double size) { ARMS.put(id, new Arm(id, style, color, pale, move, size)); }
    static {
        arm("vaelkor_greatsword", UraniumBossArt.VAELKOR, UraniumBosses.GREEN, UraniumBosses.PALE, Move.SLASH, 2.1);
        arm("donar_hammer", UraniumBossArt.DONAR, UraniumDonar.STORMY, UraniumDonar.PALE, Move.SMASH, 2);
        arm("polymer_maul", UraniumBossArt.BAKEL, UraniumBakel.AMBER, UraniumBakel.WHITE, Move.SMASH, 2.1);
        arm("minute_hand", UraniumBossArt.ORLOGAR, UraniumOrlogar.RADIUM, UraniumOrlogar.PALE, Move.SLASH, 2);
        arm("vesper_needle", UraniumBossArt.VESPER, UraniumVesper.VIOLET, UraniumVesper.ROSE, Move.THRUST, 1.8);
        arm("slotin_screwdriver", UraniumBossArt.RUFUS, UraniumRufus.BLUE, UraniumRufus.WHITE, Move.THRUST, 1.7);
        arm("fiat_lux", UraniumBossArt.URIEL, UraniumEmpyrean.GOLD, 0xFFF3D0, Move.SLASH, 2.1);
        arm("axis_blade", UraniumBossArt.YLEM, UraniumGenesis.GATE, UraniumYlem.WHITE, Move.SLASH, 2.2);
        arm("axis_scythe", UraniumBossArt.YLEM, UraniumYlem.SOUL, UraniumYlem.WHITE, Move.WIDE, 2.5);
        arm("axis_dawn", UraniumBossArt.YLEM, 0xFFE2A0, 0xFFF6E0, Move.SLASH, 2.3);
    }

    /** L'arme de boss tenue, ou null. */
    static Arm of(ItemStack s) {
        if (s.isEmpty()) return null;
        Identifier id = BuiltInRegistries.ITEM.getKey(s.getItem());
        return id.getNamespace().equals(UraniumBosses.MODID) ? ARMS.get(id.getPath()) : null;
    }

    private static final Random RND = new Random();

    private UraniumBossArms() {}

    /** L'aiguille et le tournevis piquent : le bras avance au lieu de balayer. */
    @SubscribeEvent
    public static void onComponents(ModifyDefaultComponentsEvent e) {
        for (Arm a : ARMS.values()) if (a.move == Move.THRUST) e.modify(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, a.id)), (DataComponentMap.Builder b) -> b.set(DataComponents.SWING_ANIMATION, new SwingAnimation(SwingAnimationType.STAB, 6)));
    }

    // ================================================================== coup balaye
    /** Trainee de lame devant des yeux : l'arc est penche vers l'avant, on en voit toute la largeur. roll : 0 de gauche a droite, PI de droite a gauche, -PI / 2 de haut en bas. */
    static UraniumBosses.Fx sweep(int style, Vec3 eye, Vec3 look, double r, double far, double roll, int life, int color) {
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        right = right.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : right.normalize();
        Vec3 up = right.cross(look), side = right.scale(Math.cos(roll)).add(up.scale(Math.sin(roll))), n = up.scale(Math.cos(roll)).subtract(right.scale(Math.sin(roll)));
        if (Math.cos(roll) < -0.01) n = n.scale(-1); // le creux de l'arc reste au-dessus du regard
        Vec3 d = look.scale(0.80).subtract(n.scale(0.60)), o = eye.add(look.scale(far)).subtract(n.scale(0.35)).subtract(d.scale(r));
        Vec3 h = new Vec3(-d.z, 0, d.x), v; // repere du dessin : UraniumBossArt.Client.sweep
        h = h.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : h.normalize();
        v = h.cross(d);
        return new UraniumBosses.Fx(UraniumBossArt.SWEEP, o.x, o.y, o.z, (float) (d.x * r), (float) (d.y * r), (float) (d.z * r), ((int) Math.round(Math.atan2(side.dot(v), side.dot(h)) * 40) & 255) << 8 | life, color, style);
    }

    // ================================================================== serveur : coups portes
    private static void say(ServerLevel l, Vec3 p, String arm, String role, float vol) { UraniumBossArt.once(l, p, "arm_" + arm + "_" + role, SoundSource.PLAYERS, vol, 0.95f + RND.nextFloat() * 0.1f); }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingDamageEvent.Post e) {
        LivingEntity x = e.getEntity();
        if (UraniumBossArt.style > 0 || e.getHealthDamage() <= 0 || !(x.level() instanceof ServerLevel l) || !e.getSource().isDirect() || !(e.getSource().getEntity() instanceof LivingEntity by)) return; // une competence a deja son effet
        Arm a = of(by.getMainHandItem());
        if (a == null) return;
        Vec3 eye = by.getEyePosition(), look = by.getLookAngle(), mid = x.getBoundingBox().getCenter(), c = x.getBoundingBox().clip(eye, eye.add(look.scale(9))).orElse(mid.add(eye.subtract(mid).normalize().scale(x.getBbWidth() * 0.5)));
        boolean crit = by.fallDistance > 0 && !by.onGround();
        UraniumBossArt.with(a.style, () -> {
            fx(l, UraniumBossArt.FLARE, c, (crit ? 1.9 : 1.2) + x.getBbWidth() * 0.4, 0, 0, crit ? 9 : 7, crit ? a.pale : a.color);
            UraniumBossArt.burst(l, "hit", c, look, crit ? 1.3 : 0.9, a.color);
            touch(l, a, by, x, c, mid, look);
        });
        say(l, c, a.id, "hit", crit ? 1.2f : 0.9f);
    }

    /** La marque de chaque arme sur ce qu'elle touche. */
    private static void touch(ServerLevel l, Arm a, LivingEntity by, LivingEntity x, Vec3 c, Vec3 mid, Vec3 look) {
        double w = x.getBbWidth();
        Vec3 g = new Vec3(x.getX(), UraniumBosses.ground(l, x.getX(), x.getY(), x.getZ()), x.getZ());
        switch (a.id) {
            case "vaelkor_greatsword" -> { scar(l, g, 0.9 + w * 0.6, 46, a.color); fx(l, UraniumBossArt.DART, c, look.x * 2.2, 0.9, look.z * 2.2, 14 << 8 | 8, a.pale); }
            // les arcs partent derriere la cible : vers celui qui frappe, ils lui boucheraient la vue
            case "donar_hammer" -> { for (int i = 0; i < 3; i++) { Vec3 d = dir(by.getYRot() + (i - 1) * 70 + RND.nextInt(40) - 20).scale(1.2 + w * 0.6 + RND.nextDouble()); bolt(l, c, c.add(d.x, (RND.nextDouble() - 0.35) * 2, d.z), 6, i == 1 ? a.pale : a.color); } }
            case "polymer_maul" -> { goo(l, g, 0.8 + w * 0.6, 22); fx(l, UraniumBosses.RING, g, 0.3, 1.6 + w, 0.5, 7, a.color); }
            case "minute_hand" -> glyph(l, mid.add(look.scale(w * 0.5 + 0.3)), 0.9 + w * 0.5, by.getYRot(), -by.getXRot(), 13, a.color);
            case "vesper_needle" -> { fx(l, UraniumBossArt.DART, c.subtract(look.scale(0.8)), look.x * (3 + w), look.y * (3 + w), look.z * (3 + w), 15 << 8 | 8, a.pale); UraniumBossArt.burst(l, "cut", c, look, 0.8, a.color); }
            case "slotin_screwdriver" -> { glyph(l, c, 0.8 + w * 0.3, by.getYRot(), -by.getXRot(), 9, a.color); fx(l, UraniumBosses.SPHERE, c, 0.15, 0.7 + w * 0.3, 0, 7, a.color); }
            case "fiat_lux" -> fx(l, UraniumBosses.PILLAR, g, 0.4 + w * 0.2, x.getBbHeight() + 2.2, 0, 9, a.pale);
            case "axis_blade" -> fx(l, UraniumBosses.SPHERE, mid, 0.2, 0.7 + w * 0.6, 0, 9, a.color);
            case "axis_scythe" -> soul(l, mid, by, a.color);
            default -> crescent(l, c.subtract(look.scale(0.4)), look.scale(1.6), 1.2 + w * 0.4, RND.nextDouble() * 3 - 1.5, 7, UraniumYlem.MASKS[RND.nextInt(6)].color());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent e) {
        LivingEntity x = e.getEntity();
        if (e.isCanceled() || UraniumBosses.isBoss(x) || !(x.level() instanceof ServerLevel l) || !e.getSource().isDirect() || !(e.getSource().getEntity() instanceof LivingEntity by)) return;
        Arm a = of(by.getMainHandItem());
        if (a == null) return;
        Vec3 c = x.getBoundingBox().getCenter();
        double k = Mth.clamp(x.getBbHeight() / 1.8, 0.7, 2.2);
        UraniumBossArt.with(a.style, () -> {
            fx(l, UraniumBosses.RAYS, c, 1.8 * k, 0, 0, 12, a.color);
            glyph(l, new Vec3(x.getX(), UraniumBosses.ground(l, x.getX(), x.getY(), x.getZ()) + 0.1, x.getZ()), 1.5 * k, by.getYRot(), 90, 22, a.color);
            UraniumBossArt.burst(l, "burst", c, Vec3.ZERO, k, a.color);
            if (a.move == Move.WIDE) soul(l, c, by, a.color);
        });
        say(l, c, a.id, "kill", 1);
    }

    /** L'ame de la victime rejoint celui qui a frappe. */
    private static void soul(ServerLevel l, Vec3 from, LivingEntity by, int color) { UraniumBossArt.orb(l, from, by.position().add(0, by.getBbHeight() * 0.6, 0), 0.14, 0.9, 11, color); }

    /** Flaque de resine : elle s'etale, reste, puis se retire. */
    private static void goo(ServerLevel l, Vec3 g, double r, int stay) {
        int c = UraniumBakel.AMBER;
        fx(l, UraniumBossArt.POOL, g, r, 0, 0, 8, c);
        later(8, () -> fx(l, UraniumBossArt.POOL, g, r, 1, 0, stay, c));
        later(8 + stay, () -> fx(l, UraniumBossArt.POOL, g, r, 2, 0, 12, c));
    }

    // ================================================================== serveur : mise en scene des competences (appelees avec le style de l'arme)
    private static Vec3 hand(Player p) {
        Vec3 d = p.getLookAngle(), s = dir(p.getYRot() + 90);
        return p.getEyePosition().add(d.scale(1.1)).add(s.scale(0.5)).add(0, -0.3, 0);
    }
    private static Vec3 floor(ServerLevel l, Vec3 p) { return new Vec3(p.x, UraniumBosses.ground(l, p.x, p.y, p.z), p.z); }
    private static void dart(ServerLevel l, Vec3 p, Vec3 v, double w, int dur, int color) { fx(l, UraniumBossArt.DART, p, v.x, v.y, v.z, (int) (w * 100) << 8 | dur, color); }

    /** Epee de Vaelkor : un croissant dresse chevauche la vague de corium. */
    static void corium(ServerLevel l, Player p) {
        Vec3 o = p.position(), d = dir(p.getYRot());
        int c = UraniumBosses.GREEN;
        crescent(l, o.add(0, 1.4, 0).add(d.scale(1.4)), d.scale(13.6), 2.7, Math.PI / 2, 13, c);
        scar(l, floor(l, o.add(d.scale(1.3))), 2.3, 80, c);
        fx(l, UraniumBosses.RING, o, 0.5, 3.6, 0.9, 8, c);
        fx(l, UraniumBosses.SHAKE, o, 0.45, 0, 0, 12, 0);
        for (int i = 0; i < 9; i++) {
            Vec3 g = o.add(d.scale(2 + i * 1.5));
            later(1 + (int) (i * 1.4), () -> { Vec3 f = floor(l, g); for (int s = -1; s <= 1; s += 2) { Vec3 v = dir(p.getYRot() + s * (40 + RND.nextInt(50))).scale(1.2 + RND.nextDouble()); dart(l, f.add(0, 0.2, 0), v.add(0, 1.6 + RND.nextDouble() * 1.6, 0), 0.17, 9, s > 0 ? UraniumBosses.PALE : c); } });
        }
        say(l, o, "vaelkor_greatsword", "skill", 1.5f);
    }

    /** Marteau de Donar : un sceau s'ouvre dans le ciel, la foudre en tombe et se ramifie au sol. */
    static void thunder(ServerLevel l, Player p, Vec3 c, Vec3 top) {
        int s = UraniumDonar.STORMY, w = UraniumDonar.PALE;
        double h = Math.min(17, top.y - c.y);
        Vec3 sky = c.add(0, h, 0), hand = hand(p);
        bolt(l, hand, hand.add(0, 6, 0), 6, w);
        fx(l, UraniumBossArt.FLARE, hand, 0.9, 0, 0, 8, s);
        if (h > 4) { glyph(l, sky.add(0, -0.3, 0), 4.4, p.getYRot(), 90, 20, s); glyph(l, c.add(0, h * 0.62, 0), 2.6, p.getYRot() + 45, 90, 16, s); }
        bolt(l, sky, c, 11, w);
        bolt(l, sky.add(1.6, 0, 0.8), c, 9, s);
        for (int i = 0; i < 6; i++) { Vec3 d = dir(i * 60 + RND.nextInt(40)).scale(2.2 + RND.nextDouble() * 1.6), g = floor(l, c.add(d)); bolt(l, c.add(0, 0.4, 0), g.add(0, 0.1, 0), 8, s); if (i % 2 == 0) scar(l, g, 0.9, 46, s); }
        later(4, () -> { bolt(l, sky.add(-1.8, 0, -1.2), c.add(0.6, 0, 0.4), 7, s); fx(l, UraniumBosses.RING, c, 0.5, 5, 0.7, 9, w); });
        fx(l, UraniumBosses.RING, c, 0.5, 4, 1.2, 8, s);
        fx(l, UraniumBosses.PILLAR, c, 1, 10, 0, 10, s);
        fx(l, UraniumBosses.SPHERE, c.add(0, 0.6, 0), 0.3, 2, 0, 8, s);
        fx(l, UraniumBosses.SHAKE, c, 0.7, 0, 0, 10, 0);
        scar(l, c, 3.2, 90, s);
        say(l, c, "donar_hammer", "skill", 2.2f);
    }

    /** Masse de Bakel : la presse tombe, la resine jaillit et se repand. */
    static void press(ServerLevel l, Player p, Vec3 c) {
        int a = UraniumBakel.AMBER;
        goo(l, c, 5.6, 46);
        glyph(l, c.add(0, 2.6, 0), 2.6, p.getYRot(), 90, 10, a);
        fx(l, UraniumBosses.RING, c, 0.5, 7, 1.1, 10, a);
        fx(l, UraniumBosses.PILLAR, c, 1.3, 5.5, 0, 11, a);
        fx(l, UraniumBosses.SHAKE, c, 0.8, 0, 0, 12, 0);
        for (int i = 0; i < 9; i++) { Vec3 to = floor(l, c.add(dir(i * 40 + RND.nextInt(25)).scale(3 + RND.nextDouble() * 2.6))); int k = 10 + RND.nextInt(5); UraniumBossArt.orb(l, c.add(0, 0.6, 0), to, 0.22 + RND.nextDouble() * 0.16, 1.8 + RND.nextDouble() * 1.4, k, a); later(k, () -> fx(l, UraniumBossArt.POOL, to, 0.9, 2, 0, 24, a)); }
        say(l, c, "polymer_maul", "skill", 1.6f);
    }
    /** Fils de resine entre la cible et le sol. */
    static void glue(ServerLevel l, LivingEntity x) {
        Vec3 m = x.position().add(0, x.getBbHeight() * 0.55, 0);
        for (int i = 0; i < 4; i++) { Vec3 v = floor(l, m.add(dir(i * 90 + RND.nextInt(60)).scale(1 + x.getBbWidth()))).subtract(m); fx(l, UraniumBosses.BEAM, m, v.x, v.y, v.z, 7 << 8 | 24, UraniumBakel.AMBER); }
    }

    /** Grande aiguille : un cadran s'ouvre sous le joueur et bat jusqu'a ce que le temps reparte. */
    static void stop(ServerLevel l, Player p, double range, int ticks) {
        Vec3 c = p.position(), g = floor(l, c), d = dir(p.getYRot());
        int a = UraniumOrlogar.RADIUM;
        glyph(l, c.add(d.scale(3.4)).add(0, 1.7, 0), 2.4, p.getYRot(), 0, 18, a);
        fx(l, UraniumBosses.SPHERE, c.add(0, 1, 0), 0.5, range, 0, 14, a);
        fx(l, UraniumBosses.ANCHOR, g, range, 0, 0, ticks, a);
        fx(l, UraniumBosses.RING, g, 2.4, range, 0.8, 10, a);
        fx(l, UraniumBosses.SHAKE, c, 0.3, 0, 0, 8, 0);
        say(l, c, "minute_hand", "skill", 1.6f);
    }
    /** Une petite horloge au-dessus de chaque creature arretee. */
    static void frozen(ServerLevel l, LivingEntity m, int ticks) {
        glyph(l, m.position().add(0, m.getBbHeight() + 0.45, 0), 0.45 + m.getBbWidth() * 0.4, m.getYRot(), 90, ticks, UraniumOrlogar.RADIUM);
        fx(l, UraniumBossArt.FLARE, m.getBoundingBox().getCenter(), 1 + m.getBbWidth(), 0, 0, 8, UraniumOrlogar.PALE);
    }
    /** Le temps la rattrape : tous les coups retenus tombent ensemble. */
    static void thaw(ServerLevel l, LivingEntity m) {
        Vec3 c = m.getBoundingBox().getCenter();
        for (int i = 0; i < 3; i++) { Vec3 d = dir(i * 120 + RND.nextInt(80)); crescent(l, c.subtract(d.scale(0.9)), d.scale(1.8), 1 + m.getBbWidth() * 0.5, i * 1.05 - 1.05, 7 + i, UraniumOrlogar.RADIUM); }
        fx(l, UraniumBosses.RAYS, c, 1.9, 0, 0, 8, UraniumOrlogar.RADIUM);
        say(l, c, "minute_hand", "hit", 1);
    }

    /** Aiguille de Vesper : une rose s'ouvre, le joueur n'y est plus. */
    static void vanish(ServerLevel l, Player p) {
        Vec3 o = p.position(), c = o.add(0, 1.1, 0);
        int v = UraniumVesper.VIOLET;
        glyph(l, c, 1.9, p.getYRot(), 0, 16, v);
        fx(l, UraniumBosses.CLOUD, floor(l, o), 1.7, 0, 0, 30, v);
        fx(l, UraniumBosses.RING, o, 0.4, 3.4, 0.9, 9, v);
        for (int i = 0; i < 10; i++) { Vec3 d = dir(i * 36 + RND.nextInt(20)).scale(1.8 + RND.nextDouble() * 1.4); dart(l, c, d.add(0, RND.nextDouble() * 1.6 - 0.3, 0), 0.14, 9 + RND.nextInt(5), i % 3 == 0 ? UraniumVesper.ROSE : v); }
        UraniumBossArt.burst(l, "burst", c, Vec3.ZERO, 1, v);
        say(l, o, "vesper_needle", "skill", 1.2f);
    }
    /** Premier coup sorti de l'ombre : deux entailles croisees et la rose derriere la cible. */
    static void stab(ServerLevel l, Player p, LivingEntity x) {
        Vec3 c = x.position().add(0, x.getBbHeight() * 0.6, 0), d = p.getLookAngle();
        int r = UraniumVesper.ROSE;
        double w = 1.5 + x.getBbWidth() * 0.4;
        for (int s = -1; s <= 1; s += 2) crescent(l, c.subtract(d.scale(0.7)), d.scale(1.8), w, s * 0.8, 9, r);
        glyph(l, c.add(d.scale(x.getBbWidth() * 0.6 + 0.4)), w, p.getYRot(), -p.getXRot(), 20, UraniumVesper.VIOLET);
        fx(l, UraniumBosses.RAYS, c, 2.6, 0, 0, 10, r);
        UraniumBossArt.burst(l, "burst", c, d, 1.2, r);
        say(l, c, "vesper_needle", "skill2", 1.5f);
    }

    /** Tournevis de Slotin : le rayon traverse trois anneaux bleus. */
    static void ray(ServerLevel l, Player p, Vec3 from, Vec3 to) {
        Vec3 v = to.subtract(from), d = v.normalize();
        int b = UraniumRufus.BLUE;
        fx(l, UraniumBosses.BEAM, from, v.x, v.y, v.z, 28 << 8 | 11, b);
        for (int i = 0; i < 3; i++) if (v.length() > 2 + i * 2.6) glyph(l, from.add(d.scale(1.7 + i * 2.6)), 0.7 + i * 0.45, p.getYRot(), -p.getXRot(), 14 + i * 3, b);
        fx(l, UraniumBosses.SPHERE, to, 0.2, 2.6, 0, 10, b);
        later(2, () -> fx(l, UraniumBosses.SPHERE, to, 0.2, 1.5, 0, 9, UraniumRufus.WHITE));
        for (int i = 0; i < 6; i++) dart(l, to, new Vec3(RND.nextGaussian(), RND.nextGaussian(), RND.nextGaussian()).normalize().scale(1.6 + RND.nextDouble()).subtract(d), 0.15, 8 + RND.nextInt(4), b);
        fx(l, UraniumBosses.SHAKE, p.position(), 0.35, 0, 0, 8, 0);
        say(l, p.position(), "slotin_screwdriver", "skill", 1.4f);
    }
    /** Pas d'eclair : le bleu reste ou il etait et s'ouvre ou il arrive. */
    static void blink(ServerLevel l, Player p, Vec3 old, Vec3 to) {
        Vec3 v = to.subtract(old), s = dir(p.getYRot() + 90);
        int b = UraniumRufus.BLUE;
        fx(l, UraniumBosses.SPHERE, old.add(0, 1, 0), 1.5, 0.2, 0, 8, b);
        glyph(l, old.add(0, 1, 0), 1.2, p.getYRot(), 0, 14, b);
        for (int i = 0; i < 5; i++) dart(l, old.add(s.scale((i - 2) * 0.28)).add(0, 0.3 + 0.35 * (i * 2 % 5), 0), v, 0.16, 7 + i % 3, i == 2 ? UraniumRufus.WHITE : b);
        fx(l, UraniumBosses.RING, to, 0.4, 3.2, 0.8, 8, b);
        fx(l, UraniumBossArt.FLARE, to.add(0, 1, 0), 1.8, 0, 0, 8, b);
        say(l, to, "slotin_screwdriver", "skill2", 1);
    }

    /** Fiat Lux : un seul croissant de jour, qui garde la vitesse des anciens coups. */
    static void daylight(ServerLevel l, Player p, Vec3 from, Vec3 d, int steps, double step) {
        int g = 0xFFE9A8;
        Vec3 a = from.add(d.scale(1.5)), v = d.scale(steps * step);
        for (int i = 0; i < 2; i++) { // deux croissants se font face : un oeil de lumiere qui avance
            crescent(l, a, v, 2.6, i * Math.PI, 1.05, steps + 1, g);
            crescent(l, a, v, 1.7, i * Math.PI, 1.25, steps + 2, 0xFFF3D0);
        }
        UraniumBossArt.orb(l, a, a.add(v), 0.42, 0, steps + 1, 0xFFF3D0);
        for (int i = 0; i < 6; i++) { Vec3 s = dir(p.getYRot() + 90).scale((i - 2.5) * 0.7); int k = i; later(1 + i, () -> dart(l, from.add(s).add(d.scale(2 + k * 1.6)), d.scale(4).add(0, 0.5, 0), 0.13, 9, g)); }
        say(l, p.position(), "fiat_lux", "skill", 1.1f);
    }
    /** Jugement : le soleil se leve au-dessus du point vise, puis ses rayons tombent un a un. */
    static void sun(ServerLevel l, Player p, Vec3 c) {
        Vec3 g = floor(l, c);
        glyph(l, g.add(0, 13, 0), 6, p.getYRot(), 90, 44, 0xFFE9A8);
        glyph(l, g.add(0, 9, 0), 3.4, p.getYRot() + 45, 90, 40, 0xFFF3D0);
        glyph(l, g.add(0, 0.1, 0), 5.8, p.getYRot(), 90, 40, 0xFFE9A8);
        say(l, c, "fiat_lux", "skill2", 2);
    }

    /** Axis, clic droit : le ciel s'ouvre au-dessus des six etoiles. */
    static void heaven(ServerLevel l, Player p, Vec3 c) {
        glyph(l, c.add(0, 15, 0), 6.5, p.getYRot(), 90, 44, UraniumGenesis.GATE);
        fx(l, UraniumBossArt.FLARE, hand(p), 1, 0, 0, 9, UraniumGenesis.GATE);
        say(l, p.position(), "axis_blade", "skill", 1.4f);
    }
    /** Axis, accroupi : le trou noir et son disque. */
    static void hole(ServerLevel l, Player p, Vec3 c, Vec3 o, int ticks) {
        int g = UraniumGenesis.GATE;
        fx(l, UraniumBosses.IMPLODE, o, 10, 0, 0, ticks, g);
        fx(l, UraniumBosses.SPHERE, o, 0.3, 1.7, 0, ticks + 6, g);
        for (int i = 0; i < 4; i++) { int k = i; later(1 + i * 10, () -> glyph(l, o, 4.6 - k * 0.7, p.getYRot() + k * 40, 90 - 14, 14, k % 2 == 0 ? 0xFFB45A : g)); } // disque d'accretion, un peu penche
        glyph(l, c.add(0, 0.1, 0), 5.5, p.getYRot(), 90, ticks, g);
        say(l, c, "axis_blade", "skill2", 2);
    }
    static void collapse(ServerLevel l, Vec3 c, Vec3 o) {
        int g = UraniumGenesis.GATE;
        fx(l, UraniumBosses.SPHERE, o, 0.5, 6, 0, 14, UraniumYlem.WHITE);
        fx(l, UraniumBosses.SPHERE, o, 1, 8, 0, 18, g);
        fx(l, UraniumBosses.RING, c, 0.5, 9, 1.6, 12, g);
        fx(l, UraniumBosses.RAYS, o, 6, 0, 0, 14, UraniumYlem.WHITE);
        fx(l, UraniumBosses.SHAKE, c, 1, 0, 0, 14, 0);
        scar(l, c, 5, 110, g);
    }

    /** Faux, clic droit : six coups en couronne. */
    static void harvest(ServerLevel l, Player p) {
        Vec3 c = p.position(), a = c.add(0, 1.1, 0);
        int s = UraniumYlem.SOUL;
        for (int i = 0; i < 6; i++) { int k = i; later(1 + i, () -> crescent(l, a.add(dir(p.getYRot() + k * 60).scale(1.2)), dir(p.getYRot() + k * 60).scale(4.4), 3, k % 2 == 0 ? 0.12 : -0.12, 8, k % 3 == 0 ? UraniumYlem.WHITE : s)); }
        glyph(l, floor(l, c).add(0, 0.1, 0), 6.4, p.getYRot(), 90, 20, s);
        fx(l, UraniumBosses.RING, c, 1, 7, 1.4, 9, s);
        fx(l, UraniumBosses.SHAKE, c, 0.5, 0, 0, 9, 0);
        say(l, c, "axis_scythe", "skill", 1.6f);
    }
    static void reap(ServerLevel l, Player p, LivingEntity t) { soul(l, t.getBoundingBox().getCenter(), p, UraniumYlem.SOUL); }
    /** Faux, accroupi : le glas, puis les os. */
    static void toll(ServerLevel l, Player p, Vec3 c) {
        glyph(l, c.add(0, 0.1, 0), 6.4, p.getYRot(), 90, 34, UraniumYlem.SOUL);
        fx(l, UraniumBosses.CLOUD, c, 5, 0, 0, 40, UraniumYlem.SOUL);
        say(l, c, "axis_scythe", "skill2", 2);
    }
    static void bone(ServerLevel l, Vec3 g) { fx(l, UraniumBosses.PILLAR, g, 0.6, 5, 0, 12, UraniumYlem.SOUL); scar(l, g, 1, 50, UraniumYlem.SOUL); }

    /** Epee du geant, clic droit : le mur blanc, suivi des couleurs de ses six enfants. */
    static void rainbow(ServerLevel l, Player p, Vec3 from, Vec3 d, int steps, double step) {
        crescent(l, from.add(d.scale(1.6)), d.scale(steps * step), 3.5, 0, 1.15, steps + 1, 0xFFF3D0);
        for (int i = 0; i < 6; i++) { int k = i; later(1 + i, () -> crescent(l, from.add(d.scale(1.4)), d.scale(steps * step), 3.2 - k * 0.34, 0, 1.15, steps + 1, UraniumYlem.MASKS[k].color())); }
        fx(l, UraniumBosses.SHAKE, p.position(), 0.4, 0, 0, 9, 0);
        say(l, p.position(), "axis_dawn", "skill", 1.4f);
    }
    /** Epee du geant, accroupi : la boule blanche se leve (le son dure jusqu'a l'eclatement). */
    static void dawn(ServerLevel l, Player p, int ticks) {
        glyph(l, floor(l, p.position()).add(0, 0.1, 0), 9.5, p.getYRot(), 90, ticks, 0xFFE2A0);
        say(l, p.position(), "axis_dawn", "skill2", 2);
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        private static final Map<LivingEntity, Integer> TURN = new WeakHashMap<>();
        private static String held = "";
        private static float wait;
        private static int usedAt = -99;

        /** Un bras part (UraniumVfxWorld) : trainee et sifflement de l'arme de boss tenue. Vrai si c'en est une. */
        static boolean swing(LivingEntity x, boolean mine) {
            Arm a = of(x.getMainHandItem());
            if (a == null) return false;
            if (mine && (UraniumBosses.Client.clock - usedAt < 3 || cooldown((LocalPlayer) x) > wait + 0.01f)) return true; // c'est la competence qui part : elle a son propre dessin
            int n = TURN.merge(x, 1, Integer::sum);
            Vec3 look = x.getLookAngle(), eye = x.getEyePosition().add(0, mine ? -0.1 : -0.35, 0);
            double r = a.size * (mine ? 1 : 1.15), far = mine ? 2.3 : 1.9;
            if (a.move == Move.THRUST) {
                Vec3 s = look.cross(new Vec3(0, 1, 0)).normalize(), from = eye.add(look.scale(0.9)).add(s.scale(0.35)).add(0, -0.25, 0), to = eye.add(look.scale(3.7)), v = to.subtract(from);
                put(new UraniumBosses.Fx(UraniumBossArt.DART, from.x, from.y, from.z, (float) v.x, (float) v.y, (float) v.z, 20 << 8 | 7, a.color, a.style));
                put(new UraniumBosses.Fx(UraniumBossArt.DART, from.x, from.y, from.z, (float) (v.x * 1.15), (float) (v.y * 1.15), (float) (v.z * 1.15), 8 << 8 | 6, a.pale, a.style));
                put(new UraniumBosses.Fx(UraniumBossArt.GLYPH, to.x, to.y, to.z, 0.75f, x.getYRot(), -x.getXRot(), 9, a.color, a.style)); // le sceau du boss s'ouvre au bout de l'estoc
                put(new UraniumBosses.Fx(UraniumBossArt.FLARE, to.x, to.y, to.z, 1.1f, 0, 0, 6, a.pale, a.style));
                if (n % 3 == 0) put(cut(a, sweep(a.style, eye, look, r, far, n % 2 == 0 ? 0.5 : Math.PI - 0.5, 9, a.color)));
                else UraniumVfx.Client.run("art/" + UraniumBossArt.ID[a.style] + "_cut", from.add(v.scale(0.5)), v, 0.5, a.color);
            } else {
                double roll = a.move == Move.SMASH ? -Math.PI / 2 + (n % 2 == 0 ? 0.3 : -0.3) : a.move == Move.WIDE ? (n % 2 == 0 ? 0.12 : Math.PI - 0.12) : n % 3 == 1 ? Math.PI + 0.5 : n % 3 == 2 ? -0.5 : -Math.PI / 2;
                put(cut(a, sweep(a.style, eye, look, r, far, roll, 10, a.color)));
            }
            Vec3 p = eye.add(look.scale(far));
            x.level().playLocalSound(p.x, p.y, p.z, UraniumBossArt.event("arm_" + a.id + "_swing"), SoundSource.PLAYERS, 0.75f, 0.94f + RND.nextFloat() * 0.12f, false);
            return true;
        }
        private static void put(UraniumBosses.Fx f) { UraniumBosses.Client.accept(f); }
        /** Ce que la pointe arrache a l'air, seme le long de l'arc et lance dans son sens. */
        private static UraniumBosses.Fx cut(Arm a, UraniumBosses.Fx f) {
            for (double x = 0.35; x < 1; x += 0.25) UraniumVfx.Client.run("art/" + UraniumBossArt.ID[a.style] + "_cut", UraniumBossArt.Client.tip(f, x), UraniumBossArt.Client.tip(f, x + 0.1).subtract(UraniumBossArt.Client.tip(f, x)), 0.4, a.color);
            return f;
        }

        /** Le balayage gris du jeu ferait doublon avec la trainee de ces armes. */
        @SubscribeEvent
        public static void onParticles(RegisterParticleProvidersEvent e) {
            e.registerSpriteSet(ParticleTypes.SWEEP_ATTACK, s -> {
                AttackSweepParticle.Provider game = new AttackSweepParticle.Provider(s);
                return (o, l, x, y, z, a, b, c, r) -> {
                    Player p = l.getNearestPlayer(x, y, z, 2, false);
                    return p != null && of(p.getMainHandItem()) != null ? null : game.createParticle(o, l, x, y, z, a, b, c, r);
                };
            });
        }

        private static float cooldown(LocalPlayer p) { return p.getCooldowns().getCooldownPercent(p.getMainHandItem(), 0); }

        /** Arme degainee, competence partie, competence prete. */
        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post e) {
            LocalPlayer p = Minecraft.getInstance().player;
            if (p == null) { held = ""; return; }
            Arm a = of(p.getMainHandItem());
            String now = a == null ? "" : a.id;
            float w = a == null ? 0 : cooldown(p);
            if (!now.equals(held)) { if (a != null) cue(p, "arm_" + a.id + "_draw", 0.55f); }
            else if (a != null && w > wait + 0.01f) usedAt = UraniumBosses.Client.clock;
            else if (a != null && w == 0 && wait > 0) cue(p, UraniumBossArt.ID[a.style] + "_ting", 0.4f);
            held = now;
            wait = w;
        }
        private static void cue(LocalPlayer p, String sound, float vol) { p.level().playLocalSound(p.getX(), p.getY() + 1, p.getZ(), UraniumBossArt.event(sound), SoundSource.PLAYERS, vol, 1, false); }
    }
}
