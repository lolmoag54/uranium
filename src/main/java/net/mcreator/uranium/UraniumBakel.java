package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Bakel, the Molten Colossus (2026-12-28, choix de Paul : « Colosse de plastique fondu », boss obligatoire a la fin de Plastics, ouvre Radium).
 * Code personnalise verrouille. Moteur commun : UraniumBosses ; corps et animations : tools/atelier/bakel_corps.js ; salle : Room.MOULD.
 *
 * Idee : la bakelite est le premier plastique de synthese. Une presse a injecter qui a avale tout ce qu'on a jete, et qui s'est moulee un corps avec.
 * Il n'est pas un enfant de Ylem : ce sont les hommes qui l'ont fait. Il ne laisse donc pas d'essence.
 *
 * Regle du combat : il est chaud, donc mou. Quatre bouches de froid (cercles bleus) s'ouvrent a tour de role : l'attirer dedans le refroidit ;
 * a 100 il durcit, tombe a genoux et devient cassant (degats x BRITTLE). Les flaques qu'il laisse collent et brulent ; une bouche de froid les efface.
 *
 * Donnee « attack » = numero ci-dessous. Test : /data merge entity @e[type=uranium:bakel,limit=1] {Dataattack:5}
 * 14 a 17 : appelees par UraniumFury. Reglages : DMG_* ici, PV et vitesse dans l'element MCreator.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
final class UraniumBakel extends UraniumBosses.Fight {
    static final int MAUL = 1, LUNGE = 2, MELT = 3, SPIT = 4, CAST = 5, PRESS = 6, SPIN = 7, CLAP = 8, OOZE = 9, PHASE = 10, STAGGER = 11, INTRO = 12, DEATH = 13, THREADS = 14, BOIL = 15, MOULD = 16;
    static final int AMBER = 0xFFB43C, ROSE = 0xFF4F6A, WHITE = 0xFFF0C0, COLD = 0x7FE0FF, WARN = 0xFF4A2A, GOLD = 0xFFD44A;
    static final float DMG_MAUL = 11, DMG_SLAM = 17, DMG_LUNGE = 14, DMG_CUT = 11, DMG_BURST = 16, DMG_GLOB = 9, DMG_GOO = 2.5f, DMG_CAST = 12, DMG_PRESS = 22, DMG_SPIN = 9, DMG_CLAP = 13, DMG_RING = 7, DMG_THREAD = 5, DMG_BUBBLE = 10, DMG_MOULD = 22;
    static final float BRITTLE = 1.35f;
    static final String KEY = "master_mold", WEAPON = "polymer_maul";
    static final int T_NAME = 74, T_TWO = 75, T_LAST = 76, T_WIN = 77, T_ROOM = 78, T_PRESS = 79, T_MOULD = 80, T_HARD = 81;
    static final int L_INTRO = 61, L_TWO = 62, L_LAST = 63, L_END = 64, WHO = 7;

    int pressCd = 420, castCd = 160, chain;
    /** En combat, il parle de temps en temps : le froid (65, 66), la presse, ses copies, un joueur mort, et trois piques au hasard. */
    static final int L_COLD = 65, L_COLD2 = 66, L_PRESS = 67, L_CAST = 68, L_KILL = 71;
    static final int[] L_TAUNTS = {69, 70, 72};
    private int silence = 260, colds, taunts;
    /** Une replique en plein combat, jamais deux a moins de rest ticks. force : passe avant le silence, pour les moments rares. */
    void say(int line, boolean force) {
        if (silence > 0 && !(force && silence < 200)) return;
        silence = 300;
        UraniumBosses.fx(l, UraniumBosses.SPEECH, pos(), line, WHO, 0, UraniumBosses.TALK[line], color());
    }

    float lockYaw, cold;
    boolean brittle;
    Vec3 home;
    /** Bouche de froid ouverte (-1 : aucune) et temps restant avant le prochain changement. */
    int vent = -1, ventT = 120;
    final List<Goo> goo = new ArrayList<>();
    final List<Glob> globs = new ArrayList<>();
    final List<Figure> figures = new ArrayList<>();
    final List<Entity> decor = new ArrayList<>();
    final List<Vec3> safe = new ArrayList<>();
    final Map<Entity, Vec3> tied = new HashMap<>();

    UraniumBakel(Mob m) { super(m); }

    @Override int introId() { return INTRO; }
    @Override int phaseId() { return PHASE; }
    @Override int staggerId() { return STAGGER; }
    @Override int deathId() { return DEATH; }
    @Override boolean untouchable() { return atk == INTRO || atk == PHASE || atk == DEATH || atk == MELT && t > 20 && t < 54; }
    /** Pendant la presse, il tire de toutes ses forces : c'est le moment de casser sa posture. */
    @Override float poiseFactor() { return atk == PRESS ? 1.8f : brittle ? 0 : 1; }

    @Override float incoming(float amount, Entity src) {
        float eff = super.incoming(amount, src);
        return brittle ? eff * BRITTLE : atk == MELT && t > 20 && t < 54 ? eff * 0.35f : eff; // une flaque se frappe mal
    }

    @Override int length(int a) {
        var c = UraniumForge.BAKEL.rig().clips.get(UraniumForge.BAKEL.clip(a));
        return c == null ? 60 : (int) c.len;
    }

    // ================================================================== boucle
    @Override void tick() {
        pressCd--;
        castCd--;
        silence--;
        if (l != null && atk != DEATH && atk != INTRO && atk != PHASE && atk != UraniumFury.LAST) { // l : null au tout premier tick
            for (net.minecraft.server.level.ServerPlayer p : l.players()) if (p.deathTime == 1 && p.distanceToSqr(b) < 48 * 48) say(L_KILL, true);
            if (silence < -420 && target != null) say(L_TAUNTS[taunts++ % L_TAUNTS.length], false);
        }
        super.tick();
        if (b.isRemoved()) { clear(); return; }
        if (UraniumBosses.poise(b) < 0) return;
        if (home == null) home = UraniumArenas.in(l) ? UraniumArenas.nearest(pos()) : pos();
        if (atk != PRESS && atk != MOULD && !decor.isEmpty()) { for (Entity e : decor) e.discard(); decor.clear(); safe.clear(); }
        if (atk != THREADS) tied.clear();
        if (atk != STAGGER) brittle = false;
        tickGoo();
        tickGlobs();
        tickFigures();
        if (atk != DEATH && atk != INTRO && atk != PHASE && atk != UraniumFury.LAST) tickVents();
        // il goutte
        if (atk != DEATH && t % (two ? 3 : 5) == 0) UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), pos().add(0, 2.2, 0), 2, 0.9, 0.02);
    }

    void clear() {
        for (Goo g : goo) g.end();
        goo.clear();
        for (Glob g : globs) if (g.e != null) g.e.discard();
        globs.clear();
        for (Figure f : figures) f.end();
        figures.clear();
        for (Entity e : decor) e.discard();
        decor.clear();
        safe.clear();
        tied.clear();
    }

    @Override void prowl() {
        if (chain != 0 && t >= 3 && target != null) { int c = chain; chain = 0; start(c); return; }
        super.prowl();
    }

    @Override void choose(double d) {
        if (two && pressCd <= 0 && d < 24) { pressCd = 1150; start(PRESS); return; }
        int c = castCd <= 0 && figures.isEmpty() ? 3 : 0;
        // il punit celui qui se soigne
        if (target.isUsingItem() && target.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && d > 5 && d < 16) { start(LUNGE); return; }
        if (d < 6) start(two ? pick(MAUL, 5, CLAP, 3, SPIN, 4, MELT, 2, OOZE, 2, CAST, c) : pick(MAUL, 6, CLAP, 3, MELT, 2, OOZE, 1, CAST, c));
        else if (d < 13) start(two ? pick(LUNGE, 4, MELT, 3, SPIT, 3, SPIN, 2, OOZE, 2, CAST, c) : pick(LUNGE, 4, MELT, 3, SPIT, 3, CAST, c));
        else if (d < 32) start(pick(SPIT, 4, LUNGE, d < 18 ? 3 : 0, MELT, d < 22 ? 4 : 1, OOZE, two ? 3 : 1, CAST, c));
        else cooldown = 10;
    }

    @Override void run() {
        switch (atk) {
            case INTRO -> intro();
            case MAUL -> maul();
            case LUNGE -> lunge();
            case MELT -> melt();
            case SPIT -> spit();
            case CAST -> cast();
            case PRESS -> press();
            case SPIN -> spin();
            case CLAP -> clap();
            case OOZE -> ooze();
            case PHASE -> phaseTwo();
            case STAGGER -> {
                if (t == 1) { chain = 0; }
                if (t % 5 == 0) UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, (brittle ? Blocks.ICE : Blocks.ORANGE_TERRACOTTA).defaultBlockState()), pos().add(0, 2.4, 0), 10, 0.9, 0.1);
                if (brittle && t % 4 == 0) UraniumBosses.parts(l, ParticleTypes.SNOWFLAKE, pos().add(0, 2.4, 0), 8, 1.1, 0.02);
            }
            case DEATH -> finish();
        }
    }

    // ================================================================== outils
    Vec3 floor(Vec3 p) { return new Vec3(p.x, UraniumBosses.ground(l, p.x, p.y, p.z), p.z); }
    void snd(Vec3 p, String s, double v, double pitch) { UraniumBosses.sound(l, p, s, (float) v, (float) pitch); }
    void splash(Vec3 p, int n, double r) { UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), p, n, r, 0.25); UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.8f), p, n / 2, r, 0.05); }
    void goopy(Vec3 p, double v) { snd(p, "block.honey_block.break", 2 * v, 0.5); snd(p, "entity.slime.squish", 2 * v, 0.5); }

    void swing(double pitch) { snd(pos(), "item.mace.smash_air", 2, pitch); snd(pos(), "entity.player.attack.sweep", 2, pitch * 0.7); }

    void crash(Vec3 c, double power) {
        snd(c, "item.mace.smash_ground_heavy", 2.6, 0.55);
        snd(c, "block.anvil.land", 1.5, 0.45);
        snd(c, "block.honey_block.break", 2.5, 0.5);
        shake(power, 10);
    }

    /** Point de l'arme en main a l'instant k : tete de la masse ou lame. */
    Vec3 tool(double k, boolean blade, double z) { return UraniumForge.BAKEL.socket(atk, k, blade ? "blade" : "maul", 0, 0, z, pos(), yaw()); }

    /** Balaye l'arme entre le tick precedent et ce tick. */
    void weapon(boolean blade, float dmg, double push, double lift) {
        Vec3 p = pos();
        double near = blade ? 14 : 26, far = blade ? 94 : 52, fat = blade ? 0.55 : 1.05;
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(9, 3, 9))) {
            if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
            AABB bb = e.getBoundingBox().inflate(fat);
            for (int i = 0; i <= 5; i++) {
                double k = t - 1 + i / 5.0;
                Vec3 g = tool(k, blade, near), tip = tool(k, blade, far);
                if (!bb.contains(g) && !bb.contains(tip) && bb.clip(g, tip).isEmpty()) continue;
                hit.add(e);
                Vec3 d = e.position().subtract(p).multiply(1, 0, 1).normalize();
                if (UraniumBosses.hurt(l, b, e, dmg, new Vec3(d.x * push, lift, d.z * push), 0)) {
                    snd(e.position(), blade ? "entity.player.attack.crit" : "block.anvil.land", 0.9, blade ? 0.7 : 1.1);
                    splash(e.position().add(0, 1, 0), 10, 0.4);
                }
                break;
            }
        }
    }

    /** Trainee : 0 la masse, 1 la lame, -1 rien. */
    static int trail(int atk) { return atk == MAUL || atk == MELT || atk == THREADS ? 0 : atk == LUNGE || atk == SPIN ? 1 : -1; }

    // ------------------------------------------------------------------ flaques
    final class Goo {
        final Vec3 p;
        final double r;
        int age;
        final int life;
        Entity e;
        Goo(Vec3 p, double r, int life) {
            this.p = p;
            this.r = r;
            this.life = life;
            e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
            if (e != null) { show(0.1); l.addFreshEntity(e); }
        }
        void show(double k) { UraniumBosses.display(l, e, p.add(0, 0.02, 0), (two ? Blocks.MAGMA_BLOCK : Blocks.HONEY_BLOCK).defaultBlockState(), r * 1.7 * k, 0.10, r * 1.7 * k, 0, (p.x + p.z) % 3, 0, 6, true); }
        void end() { if (e != null) e.discard(); }
    }

    void puddle(Vec3 where, double r, int life) {
        Vec3 p = floor(where);
        if (home != null && p.subtract(home).horizontalDistance() > 26) return;
        for (Goo g : goo) if (g.p.distanceTo(p) < g.r * 0.6) { g.age = Math.min(g.age, 10); return; }
        if (goo.size() > 22) { goo.get(0).end(); goo.remove(0); }
        goo.add(new Goo(p, r, life));
    }

    void tickGoo() {
        for (Iterator<Goo> it = goo.iterator(); it.hasNext(); ) {
            Goo g = it.next();
            g.age++;
            if (g.age == 2 && g.e != null) g.show(1);
            if (g.age == g.life - 8 && g.e != null) g.show(0.05);
            boolean iced = vent >= 0 && g.p.subtract(spot(vent)).horizontalDistance() < 3.4;
            if (g.age >= g.life || iced) { if (iced) UraniumBosses.parts(l, ParticleTypes.SNOWFLAKE, g.p.add(0, 0.3, 0), 12, g.r * 0.5, 0.03); g.end(); it.remove(); continue; }
            if (g.age % 12 == 0) UraniumBosses.fx(l, UraniumBosses.CIRCLE, g.p, g.r, 0, 0, 13, color());
            if (g.age % 9 == 0) UraniumBosses.parts(l, ParticleTypes.LAVA, g.p.add(0, 0.2, 0), 1, g.r * 0.4, 0);
            if (g.age < 8 || g.age % 10 != 0) continue;
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(g.p, g.p).inflate(g.r, 1.2, g.r))) {
                if (!UraniumBosses.valid(e) || e.position().subtract(g.p).horizontalDistance() > g.r || e.getY() > g.p.y + 0.6) continue;
                e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 24, 2), b);
                UraniumBosses.hurt(l, b, e, DMG_GOO, Vec3.ZERO, 0);
                snd(g.p, "block.honey_block.slide", 0.8, 0.7);
            }
        }
    }

    // ------------------------------------------------------------------ paquets de resine lances
    static final class Glob { Vec3 a, b; int age, dur; double r, high; Entity e; }

    void lob(Vec3 from, Vec3 where, int dur, double r) {
        Glob g = new Glob();
        g.a = from;
        g.b = floor(where);
        g.dur = dur;
        g.r = r;
        g.high = 2.5 + from.distanceTo(g.b) * 0.12;
        g.e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
        if (g.e != null) { ball(g, 0); l.addFreshEntity(g.e); }
        globs.add(g);
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, g.b, r, 0, 0, dur, two ? ROSE : WARN);
    }

    void ball(Glob g, double k) {
        Vec3 p = new Vec3(Mth.lerp(k, g.a.x, g.b.x), Mth.lerp(k, g.a.y, g.b.y) + Math.sin(Math.PI * k) * g.high, Mth.lerp(k, g.a.z, g.b.z));
        UraniumBosses.slide = 1;
        UraniumBosses.middle = true;
        UraniumBosses.display(l, g.e, p, (two ? Blocks.MAGMA_BLOCK : Blocks.HONEY_BLOCK).defaultBlockState(), 0.9, 0.9, 0.9, 0, k * 7, k * 9, 1, true);
        UraniumBosses.middle = false;
        UraniumBosses.slide = 0;
        if (g.age % 2 == 0) UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.5f), p, 3, 0.15, 0.01);
    }

    void tickGlobs() {
        for (Iterator<Glob> it = globs.iterator(); it.hasNext(); ) {
            Glob g = it.next();
            g.age++;
            if (g.age < g.dur) { if (g.e != null) ball(g, g.age / (double) g.dur); continue; }
            if (g.e != null) g.e.discard();
            it.remove();
            if (atk == DEATH || atk == PHASE) continue;
            goopy(g.b, 0.8);
            splash(g.b.add(0, 0.4, 0), 24, g.r * 0.35);
            UraniumBosses.fx(l, UraniumBosses.RING, g.b, 0.3, g.r * 1.3, 0.7, 7, color());
            Set<Entity> keep = new HashSet<>(hit);
            hit.clear();
            area(g.b, g.r, 2.6, DMG_GLOB, 0.3, 0.25, 0);
            hit.clear();
            hit.addAll(keep);
            puddle(g.b, g.r * 0.95, two ? 200 : 150);
        }
    }

    // ------------------------------------------------------------------ moulages : des bonshommes de plastique qui marchent sur les joueurs, puis eclatent
    final class Figure {
        Vec3 p;
        float yaw;
        int age;
        final Entity[] e = new Entity[4];
        Figure(Vec3 p) {
            this.p = p;
            for (int i = 0; i < 4; i++) if ((e[i] = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED)) != null) { part(i, 0); l.addFreshEntity(e[i]); }
        }
        void part(int i, int interp) {
            double bob = Math.abs(Math.sin(age * 0.45)) * 0.14, y = Math.toRadians(-yaw), tilt = age < 14 ? 0 : 0.10 * Math.sin(age * 0.45);
            Block k = i == 3 ? Blocks.SMOOTH_QUARTZ : i == 0 ? Blocks.ORANGE_CONCRETE : two ? Blocks.RED_CONCRETE : Blocks.ORANGE_TERRACOTTA;
            double[][] s = {{0.55, 0.85, 0.35, 0}, {0.8, 0.85, 0.42, 0.85}, {1.35, 0.26, 0.26, 1.35}, {0.52, 0.52, 0.52, 1.72}};
            UraniumBosses.slide = interp;
            UraniumBosses.display(l, e[i], p.add(0, bob, 0), k.defaultBlockState(), s[i][0], s[i][1], s[i][2], s[i][3], y, tilt, interp, true);
            UraniumBosses.slide = 0;
        }
        void end() { for (Entity x : e) if (x != null) x.discard(); }
    }

    void tickFigures() {
        for (Iterator<Figure> it = figures.iterator(); it.hasNext(); ) {
            Figure f = it.next();
            f.age++;
            LivingEntity q = null;
            double best = 1e9;
            for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.position().distanceToSqr(f.p) < best) { best = p.position().distanceToSqr(f.p); q = p; }
            if (q != null && f.age > 14) {
                Vec3 d = q.position().subtract(f.p).multiply(1, 0, 1);
                f.yaw = Mth.rotLerp(0.25f, f.yaw, (float) Math.toDegrees(Math.atan2(-d.x, d.z)));
                if (d.length() > 0.6) f.p = floor(f.p.add(UraniumBosses.dir(f.yaw).scale(two ? 0.20 : 0.17)));
            }
            boolean pop = f.age > 150 || q != null && f.age > 20 && Math.sqrt(best) < 1.9;
            if (f.age % 2 == 0) for (int i = 0; i < 4; i++) if (f.e[i] != null) f.part(i, 2);
            if (f.age % 10 == 0) snd(f.p, "block.honey_block.step", 1.2, 0.7);
            if (!pop && atk != DEATH && atk != PHASE) continue;
            f.end();
            it.remove();
            if (atk == DEATH || atk == PHASE) { splash(f.p.add(0, 1, 0), 16, 0.4); continue; }
            burst(f.p, 3.0, 14, DMG_CAST);
        }
    }

    /** Eclatement annonce, avec sa flaque. */
    void burst(Vec3 where, double r, int wait, float dmg) {
        Vec3 p = floor(where);
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, p, r, 0, 0, wait, two ? ROSE : WARN);
        snd(p, "entity.creeper.primed", 1.2, 0.7);
        UraniumBosses.later(wait, () -> {
            if (!b.isAlive() || atk == DEATH || atk == PHASE) return;
            goopy(p, 1);
            snd(p, "entity.generic.explode", 0.9, 1.3);
            splash(p.add(0, 0.8, 0), 40, r * 0.35);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, p, r * 0.4, 5 + r, 0, 9, color());
            UraniumBosses.fx(l, UraniumBosses.RING, p, 0.4, r * 1.4, 0.8, 8, color());
            Set<Entity> keep = new HashSet<>(hit);
            hit.clear();
            area(p, r, 3.2, dmg, 0.6, 0.45, 0);
            hit.clear();
            hit.addAll(keep);
            puddle(p, r * 0.75, 140);
        });
    }

    // ------------------------------------------------------------------ bouches de froid
    static final int OPEN_FOR = 170, REST_FOR = 150;
    Vec3 spot(int i) { return floor(home.add(UraniumBosses.dir(45 + 90 * i).scale(UraniumArenas.in(l) ? 13 : 9))); }

    void tickVents() {
        if (--ventT <= 0) {
            if (vent >= 0) { snd(spot(vent), "block.beacon.deactivate", 2, 1.4); vent = -1; ventT = two ? REST_FOR - 40 : REST_FOR; }
            else {
                vent = rnd.nextInt(4);
                ventT = OPEN_FOR;
                Vec3 p = spot(vent);
                UraniumBosses.fx(l, UraniumBosses.CIRCLE, p, 3.2, 0, 0, OPEN_FOR, COLD);
                UraniumBosses.fx(l, UraniumBosses.PILLAR, p, 1.1, 9, 0, OPEN_FOR, COLD);
                snd(p, "block.beacon.activate", 3, 1.6);
                snd(p, "block.fire.extinguish", 2, 0.6);
            }
        }
        if (vent < 0) { if (cold > 0 && t % 4 == 0) cold = Math.max(0, cold - 0.5f); return; }
        Vec3 p = spot(vent);
        if (ventT % 3 == 0) { UraniumBosses.parts(l, ParticleTypes.CLOUD, p.add(0, 0.4, 0), 4, 1.1, 0.05); UraniumBosses.parts(l, ParticleTypes.SNOWFLAKE, p.add(0, 1.4, 0), 5, 1.2, 0.03); }
        if (ventT % 40 == 0) snd(p, "block.fire.extinguish", 1.2, 0.6);
        if (atk == STAGGER || shielded() && atk != MELT) return;
        if (pos().subtract(p).horizontalDistance() > 4.1) return;
        cold += atk == MELT && t > 20 && t < 54 ? 5 : 2.1f; // une flaque prend tout de suite
        if (ventT % 3 == 0) UraniumBosses.parts(l, ParticleTypes.SNOWFLAKE, pos().add(0, 2.6, 0), 10, 1.2, 0.02);
        if (ventT % 8 == 0) snd(pos(), "block.powder_snow.step", 2, 0.6 + cold * 0.006);
        if (cold >= 100) harden();
    }

    /** Refroidi d'un coup : il prend en masse, a genoux et cassant. */
    void harden() {
        cold = 0;
        vent = -1;
        ventT = REST_FOR + 120;
        b.setInvisible(false);
        breakPosture();
        brittle = true;
        say(colds++ % 2 == 0 ? L_COLD : L_COLD2, true);
        UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), T_HARD, 0, 0, 60, COLD);
        UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 2.6, 0), 0.5, 6, 0, 14, COLD);
        UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2.6, 0), 6, 0, 0, 24, 0xEAF8FF);
        UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), pos().add(0, 2.6, 0), 80, 1.3, 0.2);
        for (String s : new String[]{"block.glass.break", "entity.player.hurt_freeze", "block.anvil.land"}) snd(pos(), s, 3, 0.6);
    }

    // ================================================================== 12 : entree (il se dresse hors de sa flaque, rugit a 58)
    void intro() {
        speak(4, L_INTRO, WHO, true);
        if (t < 40) face(20);
        if (t < 40 && t % 6 == 0) { goopy(pos(), 0.7); splash(pos().add(0, 0.3 + t * 0.05, 0), 16, 1.2); UraniumBosses.fx(l, UraniumBosses.RING, pos(), 0.5, 5, 0.6, 9, AMBER); }
        if (t == 46) { snd(pos(), "block.piston.contract", 4, 0.5); snd(pos(), "block.iron_door.close", 4, 0.4); shake(0.5, 8); }
        if (t != 58) return;
        UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), T_NAME, 0, 0, 90, AMBER);
        UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 18, 1.6, 24, AMBER);
        UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 4.6, 0), 8, 0, 0, 30, WHITE);
        UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.45, 0, 0, 10, WHITE);
        snd(pos(), "entity.warden.roar", 3, 0.6);
        snd(pos(), "block.piston.extend", 4, 0.5);
        goopy(pos(), 1.5);
        splash(pos().add(0, 3, 0), 90, 1.6);
        shake(1.2, 28);
        for (int i = 0; i < 6; i++) lob(pos().add(0, 5, 0), pos().add(UraniumBosses.dir(i * 60 + 20).scale(7 + rnd.nextDouble() * 5)), 16 + i, 1.6);
    }

    // ================================================================== 1 : masse : balayage, revers, enclume
    void maul() {
        if (t < 11) face(12);
        if (t == 12) swing(0.55);
        if (t >= 13 && t <= 18) { window(1); step(0.24); weapon(false, DMG_MAUL, 1.0, 0.28); }
        else if (t > 18 && t < 27) { face(10); step(0.05); }
        if (t == 28) swing(0.5);
        if (t >= 29 && t <= 34) { window(2); step(0.26); weapon(false, DMG_MAUL, 1.0, 0.28); }
        else if (t > 34 && t < 50) { face(8); step(t > 44 ? 0.12 : 0); }
        if (t == 47) { UraniumBosses.fx(l, UraniumBosses.CIRCLE, floor(UraniumBosses.local(pos(), yaw(), 5.2, 1.1, 0)), 3.4, 0, 0, 8, two ? ROSE : WARN); snd(pos(), "block.piston.contract", 3, 0.6); }
        if (t >= 52 && t <= 54) { window(3); weapon(false, DMG_SLAM, 0.5, 0.4); }
        if (t == 55) {
            Vec3 c = floor(tool(55, false, 44));
            area(c, 3.4, 2.6, DMG_SLAM, 0.7, 0.5, 0);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 1.3, 6, 0, 10, color());
            UraniumBosses.rocks(l, c, 3.2, 12, 12, rnd);
            crash(c, 1.2);
            splash(c.add(0, 0.4, 0), 40, 1.2);
            shock(c, 2, two ? 15 : 10, 0.58, DMG_RING, color());
            puddle(c, 2.6, 150);
            if (two) for (int i = -1; i <= 1; i++) lob(c.add(0, 0.8, 0), c.add(UraniumBosses.dir(yaw() + i * 42).scale(6.5)), 14, 1.9);
            if (UraniumBosses.phase(b) >= 3) for (int i = -1; i <= 1; i++) line(c, yaw() + i * 26, 4, 3);
        }
        if (t == 68 && two && target != null && dist() < 9 && rnd.nextInt(100) < 45) { end(3); chain = rnd.nextBoolean() ? CLAP : SPIN; }
    }

    /** Ligne d'eclatements qui avance. */
    void line(Vec3 from, float yaw, int n, double gap) { for (int i = 1; i <= n; i++) { int k = i; UraniumBosses.later(i * 4, () -> { if (b.isAlive() && atk != DEATH && atk != PHASE) burst(from.add(UraniumBosses.dir(yaw).scale(2 + k * gap)), 1.7, 10, DMG_BUBBLE); }); } }

    // ================================================================== 2 : la main se remoule en lame ; fente, puis retour
    void lunge() {
        if (t == 4) { snd(pos(), "block.piston.contract", 2.5, 1.3); goopy(pos(), 1); splash(UraniumBosses.local(pos(), yaw(), 0.6, 2.2, 2.6), 24, 0.4); }
        if (t < 21) face(14);
        if (t == 14) { lockYaw = yaw(); snd(pos(), "block.grindstone.use", 1.6, 0.6); }
        if (t == 21) { lockYaw = yaw(); UraniumBosses.fx(l, UraniumBosses.LINE, pos(), lockYaw, 17, 1.5, 6, two ? ROSE : WARN); }
        if (t > 21 && t < 42) b.setYRot(lockYaw);
        if (t == 25) { swing(0.8); snd(pos(), "item.trident.riptide_2", 2, 0.6); UraniumBosses.rocks(l, pos(), 2, 8, 8, rnd); shake(0.5, 7); }
        if (t >= 25 && t <= 31) { window(1); step(t < 30 ? 1.25 : 0.3); weapon(true, DMG_LUNGE, 0.7, 0.35); if (two && t % 2 == 1) puddle(pos(), 1.8, 130); }
        if (t > 31 && t < 45) { face(9); step(0); }
        if (t == 42) UraniumBosses.fx(l, UraniumBosses.SECTOR, floor(pos()), yaw(), 100, 8.6, 6, two ? ROSE : WARN);
        if (t == 45) swing(0.7);
        if (t >= 46 && t <= 49) { window(2); fan(8.6, 100, DMG_CUT, 0.7); }
        if (t == 48 && UraniumBosses.phase(b) >= 3) for (int i = -2; i <= 2; i++) lob(pos().add(0, 3, 0), pos().add(UraniumBosses.dir(yaw() + i * 24).scale(9)), 13, 1.8);
    }

    /** Tout ce qui est devant lui : rayon, demi-angle. */
    void fan(double r, double half, float dmg, double push) {
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(r, 2, r))) {
            if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
            Vec3 d = e.position().subtract(pos()).multiply(1, 0, 1);
            if (d.length() > r + 0.3 || Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(-d.x, d.z)) - yaw())) > half) continue;
            hit.add(e);
            d = d.normalize();
            if (UraniumBosses.hurt(l, b, e, dmg, new Vec3(d.x * push, 0.3, d.z * push), 0)) splash(e.position().add(0, 1, 0), 10, 0.4);
        }
    }

    // ================================================================== 3 : il fond, glisse sous le joueur et jaillit
    void melt() {
        if (t < 16) { face(10); if (t % 4 == 0) { goopy(pos(), 0.8); splash(pos().add(0, 2 - t * 0.1, 0), 20, 1); } }
        if (t == 20) puddle(pos(), 2.6, 120);
        if (t > 20 && t < 46 && target != null) {
            Vec3 d = target.position().subtract(pos()).multiply(1, 0, 1);
            double v = Math.min(d.length(), two ? 0.56 : 0.46);
            d = d.lengthSqr() < 0.01 ? Vec3.ZERO : d.normalize();
            b.setDeltaMovement(d.x * v, b.getDeltaMovement().y, d.z * v);
            face(30);
            if (t % 4 == 0) { UraniumBosses.fx(l, UraniumBosses.RING, floor(pos()), 0.5, 3, 0.5, 7, color()); splash(pos().add(0, 0.3, 0), 10, 1); snd(pos(), "block.honey_block.slide", 2, 0.5); }
            if (t % 9 == 0) puddle(pos(), 1.9, 110);
            if (t % 8 == 0) { hit.clear(); area(floor(pos()), 1.9, 1.2, DMG_THREAD, 0.2, 0.2, 0); }
        }
        if (t == 46) { b.setDeltaMovement(0, 0, 0); UraniumBosses.fx(l, UraniumBosses.CIRCLE, floor(pos()), 4.6, 0, 0, 10, two ? ROSE : WARN); UraniumBosses.fx(l, UraniumBosses.IMPLODE, floor(pos()).add(0, 0.5, 0), 5, 0, 0, 10, color()); snd(pos(), "block.bubble_column.upwards_inside", 3, 0.5); }
        if (t == 56) {
            Vec3 c = floor(pos());
            window(1);
            area(c, 4.6, 4.5, DMG_BURST, 0.7, 0.95, 0);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 2.2, 14, 0, 14, color());
            splash(c.add(0, 2, 0), 90, 1.8);
            goopy(c, 1.6);
            snd(c, "entity.generic.explode", 2, 0.8);
            shake(1.1, 12);
            int n = two ? 8 : 5;
            for (int i = 0; i < n; i++) lob(c.add(0, 4, 0), c.add(UraniumBosses.dir(i * 360f / n + 15).scale(6.5 + (i % 2) * 3)), 18, 1.8);
        }
        if (t == 63) { Vec3 c = floor(tool(63, false, 44)); crash(c, 1.1); window(2); area(c, 3.2, 2.6, DMG_SLAM, 0.6, 0.45, 0); shock(c, 2, two ? 16 : 11, 0.6, DMG_RING, color()); }
    }

    // ================================================================== 4 : la buse crache
    void spit() {
        if (t < 56) face(9);
        if (t == 4) snd(pos(), "block.respawn_anchor.charge", 2, 0.6);
        for (int i = 0; i < 5; i++) {
            if (t != 18 + i * 8 || target == null) continue;
            Vec3 o = UraniumForge.BAKEL.socket(atk, t, "hand_l", 0, -14, 0, pos(), yaw());
            snd(o, "block.piston.extend", 2.5, 0.7);
            snd(o, "entity.llama.spit", 2, 0.5);
            splash(o, 12, 0.2);
            UraniumBosses.fx(l, UraniumBosses.RAYS, o, 1.4, 0, 0, 6, color());
            for (ServerPlayer p : UraniumFury.players(this, 40)) lob(o, p.position().add(p.getDeltaMovement().multiply(12, 0, 12)), 16, 2.3);
            if (two) for (int k = -1; k <= 1; k += 2) lob(o, target.position().add(UraniumBosses.dir(yaw() + 90).scale(k * 4.2)), 18, 1.9);
        }
    }

    // ================================================================== 5 : le moule du dos se ferme et s'ouvre : des copies en sortent
    void cast() {
        if (t == 1) { castCd = 620; say(L_CAST, false); }
        if (t < 20) face(10);
        if (t == 22 || t == 46) { snd(pos(), "block.piston.contract", 3, 0.5); snd(pos(), "block.iron_door.close", 3, 0.5); shake(0.4, 6); }
        if (t > 22 && t < 58 && t % 5 == 0) UraniumBosses.parts(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, pos().add(0, 4, 0), 3, 0.8, 0.02);
        if (t != 34 && t != 58) return;
        snd(pos(), "block.fire.extinguish", 3, 0.6);
        snd(pos(), "block.iron_door.open", 3, 0.5);
        int n = Math.min(3, UraniumBosses.phase(b));
        for (int i = 0; i < n; i++) {
            Vec3 p = floor(UraniumBosses.local(pos(), yaw(), -1.5 + rnd.nextDouble() * 2, (i - (n - 1) / 2.0) * 3.4 + (t == 34 ? 2.6 : -2.6), 0));
            figures.add(new Figure(p));
            UraniumBosses.fx(l, UraniumBosses.PILLAR, p, 0.8, 4, 0, 12, color());
            UraniumBosses.parts(l, ParticleTypes.CLOUD, p.add(0, 1, 0), 14, 0.5, 0.05);
        }
    }

    // ================================================================== 6 : la presse : le plafond tombe, il faut etre dans un moule bleu
    static final int[] STROKES = {52, 76, 98, 118};

    void press() {
        if (t == 6) say(L_PRESS, true);
        if (t == 2) UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), T_PRESS, 0, 0, 70, COLD);
        if (t == 1) { Vec3 d = home.subtract(pos()); if (d.horizontalDistance() > 5) lockYaw = yaw(); }
        if (t < 16) { Vec3 d = home.subtract(pos()).multiply(1, 0, 1); if (d.length() > 1.5) { d = d.normalize().scale(Math.min(0.7, d.length() * 0.2)); b.setDeltaMovement(d.x, b.getDeltaMovement().y, d.z); } }
        if (t == 18) {
            snd(pos(), "block.piston.contract", 5, 0.4);
            snd(pos(), "block.beacon.power_select", 4, 0.5);
            for (int i = 0; i < 9; i++) { Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED); if (e == null) continue; decor.add(e); plate(e, i, 11, 0); l.addFreshEntity(e); }
        }
        for (int i = 0; i < STROKES.length; i++) {
            int at = STROKES[i], lead = i == 0 ? 32 : 19;
            if (t == at - lead) {
                safe.clear();
                List<ServerPlayer> who = UraniumFury.players(this, 40);
                int n = Math.max(3, Math.min(5, who.size() + 1));
                double a0 = rnd.nextDouble() * 360;
                for (int k = 0; k < n; k++) {
                    Vec3 base = k < who.size() && i > 0 ? who.get(k).position().add(UraniumBosses.dir(rnd.nextInt(360)).scale(4.5 + rnd.nextDouble() * 2)) : home.add(UraniumBosses.dir((float) (a0 + k * 360.0 / n)).scale(6 + rnd.nextDouble() * 6));
                    Vec3 o = base.subtract(home).multiply(1, 0, 1);
                    if (o.length() > 19) base = home.add(o.normalize().scale(19));
                    if (o.length() < 4) base = home.add((o.lengthSqr() < 0.1 ? UraniumBosses.dir(k * 90) : o.normalize()).scale(4.5));
                    Vec3 p = floor(base);
                    safe.add(p);
                    UraniumBosses.fx(l, UraniumBosses.CIRCLE, p, 2.3, 0, 0, lead + 3, COLD);
                    UraniumBosses.fx(l, UraniumBosses.PILLAR, p, 0.5, 10, 0, lead, COLD);
                }
                UraniumBosses.fx(l, UraniumBosses.CIRCLE, floor(home), 25, 0, 0, lead, two ? ROSE : WARN);
                UraniumBosses.fx(l, UraniumBosses.LIFT, floor(home), 24, 1, 0, lead, color());
                snd(home, "block.respawn_anchor.charge", 4, 0.6 + i * 0.12);
            }
            if (t == at - 9) for (int k = 0; k < decor.size(); k++) plate(decor.get(k), k, 14, 7);
            if (t == at - 2) { for (int k = 0; k < decor.size(); k++) plate(decor.get(k), k, 2.7, 2); snd(home, "block.piston.extend", 5, 0.4); }
            if (t == at) {
                window(20 + i);
                snd(home, "block.anvil.land", 5, 0.4);
                snd(home, "item.mace.smash_ground_heavy", 5, 0.4);
                shake(1.8, 14);
                UraniumBosses.fx(l, UraniumBosses.FLASH, home, 0.3, 0, 0, 6, WHITE);
                UraniumBosses.fx(l, UraniumBosses.RING, floor(home), 1, 25, 1.4, 10, color());
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(home, home).inflate(26, 9, 26))) {
                    if (!UraniumBosses.valid(e) || hit.contains(e) || e.position().subtract(home).horizontalDistance() > 25.5) continue;
                    boolean ok = false;
                    for (Vec3 p : safe) ok |= e.position().subtract(p).horizontalDistance() < 2.4;
                    if (ok) { UraniumBosses.parts(l, ParticleTypes.CLOUD, e.position().add(0, 1.6, 0), 10, 0.6, 0.02); continue; }
                    hit.add(e);
                    e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2), b);
                    UraniumBosses.hurt(l, b, e, DMG_PRESS, new Vec3(0, -0.3, 0), 0);
                }
                for (int k = 0; k < 10; k++) splash(floor(home.add(UraniumBosses.dir(k * 36).scale(5 + rnd.nextDouble() * 15))).add(0, 0.4, 0), 14, 0.8);
            }
            if (t == at + 5) for (int k = 0; k < decor.size(); k++) plate(decor.get(k), k, 11, 9);
        }
        if (t == 130) for (int k = 0; k < decor.size(); k++) plate(decor.get(k), k, 30, 14);
    }

    /** Une des neuf plaques du plateau de la presse, a la hauteur h. */
    void plate(Entity e, int i, double h, int interp) {
        double s = 11.8, rim = i % 2 == 0 ? 0 : 0.35; // une plaque sur deux depasse : on voit le relief
        UraniumBosses.display(l, e, home.add((i % 3 - 1) * s, 0, (i / 3 - 1) * s), (i == 4 ? Blocks.WAXED_COPPER_BLOCK : i % 2 == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.WAXED_CUT_COPPER).defaultBlockState(), s, 2.2, s, h + rim, 0, 0, interp, false);
    }

    // ================================================================== 7 : toupie de lame
    void spin() {
        if (t < 10) face(14);
        if (t == 6) UraniumBosses.fx(l, UraniumBosses.CIRCLE, floor(pos()), 7, 0, 0, 8, two ? ROSE : WARN);
        if (t < 15 || t > 58) return;
        window((t - 15) / 10);
        step(dist() > 3 ? 0.32 : 0.08);
        weapon(true, DMG_SPIN, 1.0, 0.3);
        if (t % 7 == 0) { swing(0.7); shake(0.25, 5); }
        if (t % 8 == 0) lob(pos().add(0, 3, 0), pos().add(UraniumBosses.dir(rnd.nextInt(360)).scale(6 + rnd.nextDouble() * 6)), 15, UraniumBosses.phase(b) >= 3 ? 2.2 : 1.7);
    }

    // ================================================================== 8 : il claque les coquilles de son moule
    void clap() {
        if (t < 9) face(14);
        if (t == 5) { UraniumBosses.fx(l, UraniumBosses.SECTOR, floor(pos()), yaw(), 60, 7.6, 9, two ? ROSE : WARN); snd(pos(), "block.iron_door.open", 3, 0.5); }
        if (t != 14) return;
        window(1);
        fan(7.6, 60, DMG_CLAP, 1.3);
        snd(pos(), "block.anvil.land", 3, 0.5);
        snd(pos(), "block.iron_door.close", 4, 0.4);
        snd(pos(), "entity.generic.explode", 1.5, 1.2);
        shake(0.9, 9);
        Vec3 c = UraniumBosses.local(pos(), yaw(), 2.6, 0, 3);
        UraniumBosses.fx(l, UraniumBosses.RAYS, c, 4, 0, 0, 12, color());
        splash(c, 40, 0.8);
        if (two) for (int i = -2; i <= 2; i++) lob(c, pos().add(UraniumBosses.dir(yaw() + i * 26).scale(8)), 12, 1.7);
    }

    // ================================================================== 9 : il glisse en flaque
    void ooze() {
        if (t == 1) { lockYaw = target == null ? yaw() : (float) (Math.toDegrees(Math.atan2(-(target.getX() - b.getX()), target.getZ() - b.getZ())) + (dist() < 6 ? 150 : 24) * (rnd.nextBoolean() ? 1 : -1)); goopy(pos(), 1); }
        if (t >= 5 && t <= 13) { Vec3 d = UraniumBosses.dir(lockYaw).scale(1.0); b.setDeltaMovement(d.x, b.getDeltaMovement().y, d.z); if (t % 3 == 0) puddle(pos(), 1.7, 110); splash(pos().add(0, 0.3, 0), 8, 0.8); }
        if (t > 13) { b.setDeltaMovement(0, b.getDeltaMovement().y, 0); face(30); }
        if (t == 19 && rnd.nextInt(3) > 0) { end(3); chain = dist() < 7 ? MAUL : LUNGE; }
    }

    // ================================================================== 10 : deuxieme forme : il s'enferme dans son moule et en sort arme (eclate a 46)
    void phaseTwo() {
        speak(6, L_TWO, WHO, true);
        if (t == 1) { waves.clear(); clear(); poise = 0; cold = 0; vent = -1; ventT = 160; snd(pos(), "entity.wither.hurt", 4, 0.4); }
        if (t == 16) { snd(pos(), "block.iron_door.close", 5, 0.4); shake(0.6, 8); }
        if (t > 16 && t < 46 && t % 6 == 0) { snd(pos(), "block.anvil.use", 2, 0.5 + t * 0.01); snd(pos(), "entity.warden.heartbeat", 4, 0.7 + t * 0.008); shake(0.2 + t * 0.008, 6); UraniumBosses.parts(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, pos().add(0, 4, 0), 6, 0.8, 0.03); }
        if (t == 20) UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 3, 0), 12, 0, 0, 26, ROSE);
        if (t != 46) return;
        UraniumBosses.data(b, 1, 2);
        two = true;
        UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), T_TWO, 0, 0, 84, ROSE);
        UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.7, 0, 0, 16, 0xFFD0D8);
        UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 3, 0), 1, 10, 0, 14, ROSE);
        UraniumBosses.fx(l, UraniumBosses.PILLAR, pos(), 1.6, 40, 0, 22, ROSE);
        for (String s : new String[]{"entity.generic.explode", "entity.warden.roar", "block.glass.break"}) snd(pos(), s, 4, 0.6);
        splash(pos().add(0, 3, 0), 120, 1.8);
        UraniumBosses.rocks(l, pos(), 4, 16, 18, rnd);
        shock(pos(), 2, 20, 0.75, DMG_RING, ROSE);
        shake(1.8, 30);
        window(1);
        area(pos(), 6, 5, 6, 1.6, 0.6, 0);
    }

    // ================================================================== 13 : mort : il bout, crie, et sa propre presse le recycle (118)
    @Override void finish() {
        speak(10, L_END, WHO, true);
        if (t == 1) { waves.clear(); clear(); vent = -1; b.setNoGravity(false); b.setInvisible(false); b.setHealth(1); snd(pos(), "entity.warden.death", 3, 0.6); UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.5, 0, 0, 10, WHITE); }
        if (t > 8 && t < 116 && t % 9 == 0) { goopy(pos(), 1); splash(pos().add(0, 1 + rnd.nextDouble() * 4, 0), 20, 0.9); }
        if (t > 20 && t < 112 && t % 16 == 0) snd(pos(), "entity.warden.heartbeat", 4, 1.0 - t / 220.0);
        if (t == 60) UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 3, 0), 8, 0, 0, 58, AMBER);
        if (t == 96) snd(pos(), "block.piston.contract", 5, 0.4);
        if (t == 118) {
            crash(pos(), 2.2);
            snd(pos(), "entity.generic.explode", 3, 0.7);
            snd(pos(), "block.piston.extend", 5, 0.4);
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), T_WIN, 0, 0, 110, GOLD);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 1.4, 0), 0.5, 9, 0, 18, AMBER);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 24, 2, 24, AMBER);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, pos(), 2, 60, 0, 40, AMBER);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.6, 0, 0, 20, WHITE);
            splash(pos().add(0, 1, 0), 160, 2.4);
        }
        if (t < 150) return;
        snd(pos(), "ui.toast.challenge_complete", 3, 0.8);
        int n = 0;
        for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < UraniumBosses.PLAYER_RANGE * UraniumBosses.PLAYER_RANGE && !p.isSpectator()) n++;
        for (int i = 0; i < Math.max(1, n); i++) loot(WEAPON, 1);
        loot("plasticsheet", 24);
        loot("steel", 12);
        ExperienceOrb.award(l, pos().add(0, 1, 0), 900);
        dieNow();
    }

    // ================================================================== 14 : filets de resine : il attrape, tire a lui, et frappe
    void threads() {
        if (t < 13) face(14);
        if (t == 5) for (ServerPlayer p : UraniumFury.players(this, 26)) { Vec3 d = p.position().subtract(pos()); UraniumBosses.fx(l, UraniumBosses.LINE, pos(), Math.toDegrees(Math.atan2(-d.x, d.z)), 24, 1.1, 10, color()); tied.put(p, p.position()); }
        if (t == 15) {
            List<Entity> free = new ArrayList<>();
            snd(pos(), "entity.fishing_bobber.throw", 3, 0.4);
            goopy(pos(), 1.2);
            for (Map.Entry<Entity, Vec3> x : tied.entrySet()) {
                Vec3 d = x.getValue().subtract(pos());
                if (!UraniumFury.inLane(x.getKey(), pos(), (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 24, 1.0)) { free.add(x.getKey()); continue; } // il s'est ecarte de la ligne
                if (x.getKey() instanceof LivingEntity e) UraniumBosses.hurt(l, b, e, DMG_THREAD, Vec3.ZERO, 0);
            }
            free.forEach(tied::remove);
        }
        if (t > 15 && t < 56) for (Entity e : tied.keySet()) {
            if (!(e instanceof LivingEntity q) || !UraniumBosses.valid(q)) continue;
            Vec3 h = UraniumForge.BAKEL.socket(atk, t, "hand_l", 0, -10, 0, pos(), yaw()), d = pos().subtract(e.position()).multiply(1, 0, 1);
            if (t % 3 == 0) UraniumBosses.bolt(l, h, e.position().add(0, 1, 0), 4, color());
            if (t % 5 == 0) splash(e.position().add(0, 0.8, 0), 6, 0.3);
            q.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 10, t < 44 ? 1 : 3), b);
            if (t >= 44 && t <= 52 && d.length() > 5) { d = d.normalize().scale(0.55); e.setDeltaMovement(d.x, 0.12, d.z); e.hurtMarked = true; }
        }
        if (t == 44) { snd(pos(), "block.piston.contract", 4, 0.5); UraniumBosses.fx(l, UraniumBosses.CIRCLE, floor(UraniumBosses.local(pos(), yaw(), 5.2, 1.1, 0)), 4, 0, 0, 16, two ? ROSE : WARN); }
        if (t == 60) {
            tied.clear();
            Vec3 c = floor(tool(60, false, 44));
            window(1);
            area(c, 4, 2.8, DMG_SLAM + 3, 0.7, 0.6, 0);
            crash(c, 1.4);
            shock(c, 2, 14, 0.6, DMG_RING, color());
            splash(c.add(0, 0.5, 0), 50, 1.4);
            puddle(c, 3, 160);
        }
    }

    // ================================================================== 15 : la buse plantee dans le sol, des couronnes de bulles
    void boil() {
        if (t < 14) face(10);
        if (t == 20) { crash(floor(pos()), 0.9); for (int i = 0; i < 4; i++) puddle(pos().add(UraniumBosses.dir(i * 90 + 45).scale(2.4)), 1.9, 120); UraniumBosses.fx(l, UraniumBosses.LIFT, floor(pos()), 16, 1, 0, 70, color()); }
        for (int i = 0; i < 4; i++) {
            if (t != 28 + i * 16) continue;
            snd(pos(), "block.bubble_column.upwards_inside", 4, 0.5 + i * 0.1);
            double r = 4.2 + i * 3.6;
            int n = 5 + i * 3, gap = rnd.nextInt(n); // toujours deux trous
            for (int k = 0; k < n; k++) if (k != gap && k != (gap + n / 2) % n) burst(pos().add(UraniumBosses.dir(k * 360f / n + i * 17).scale(r)), 1.95, 16, DMG_BUBBLE);
            for (ServerPlayer p : UraniumFury.players(this, 30)) if (UraniumBosses.phase(b) >= 3) burst(p.position(), 1.9, 20, DMG_BUBBLE);
        }
    }

    // ================================================================== 16 : le grand moule : deux murs se referment ; le joint bleu est sauf
    void mould() {
        if (t == 2) UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), T_MOULD, 0, 0, 60, COLD);
        for (int i = 0; i < 2; i++) {
            int from = i == 0 ? 16 : 82, at = i == 0 ? 72 : 112;
            if (t == from) {
                lockYaw = target == null ? yaw() : (float) (rnd.nextInt(180));
                to = floor(home.add(UraniumBosses.dir(lockYaw + 90).scale((rnd.nextDouble() - 0.5) * 18))); // milieu du joint
                Vec3 a = to.subtract(UraniumBosses.dir(lockYaw).scale(24));
                UraniumBosses.fx(l, UraniumBosses.LINE, a, lockYaw, 48, 1.5, at - from + 2, COLD);
                UraniumBosses.fx(l, UraniumBosses.LIFT, floor(home), 24, 1, 0, at - from, color());
                snd(home, "block.beacon.power_select", 4, 0.5);
                for (Entity e : decor) e.discard();
                decor.clear();
                for (int s = 0; s < 10; s++) { Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED); if (e == null) continue; decor.add(e); wall(e, s, 26, 0); l.addFreshEntity(e); }
            }
            if (t == from + 3) for (int s = 0; s < decor.size(); s++) wall(decor.get(s), s, 7, at - from - 9);
            if (t > from && t < at && t % 9 == 0) { snd(home, "block.grindstone.use", 3, 0.4); shake(0.25, 9); }
            if (t == at - 4) for (int s = 0; s < decor.size(); s++) wall(decor.get(s), s, 1.7, 4);
            if (t == at) {
                window(30 + i);
                snd(home, "block.anvil.land", 5, 0.4);
                snd(home, "block.iron_door.close", 5, 0.4);
                shake(2, 16);
                UraniumBosses.fx(l, UraniumBosses.FLASH, home, 0.35, 0, 0, 7, WHITE);
                Vec3 d = UraniumBosses.dir(lockYaw), n = UraniumBosses.dir(lockYaw + 90);
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(home, home).inflate(27, 9, 27))) {
                    if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
                    Vec3 v = e.position().subtract(to);
                    double off = v.x * n.x + v.z * n.z;
                    if (Math.abs(off) < 1.65) continue;
                    hit.add(e);
                    UraniumBosses.hurt(l, b, e, DMG_MOULD, new Vec3(-Math.signum(off) * n.x * 0.8, 0.3, -Math.signum(off) * n.z * 0.8), 0);
                }
                for (int k = -5; k <= 5; k++) { Vec3 p = to.add(d.scale(k * 4)); UraniumBosses.fx(l, UraniumBosses.PILLAR, p, 0.8, 10, 0, 10, color()); splash(p.add(0, 2, 0), 12, 0.8); }
            }
            if (t == at + 6) for (int s = 0; s < decor.size(); s++) wall(decor.get(s), s, 26, 10);
        }
    }

    /** Un des cinq pans d'un mur du moule, a la distance d du joint. */
    void wall(Entity e, int s, double d, int interp) {
        Vec3 p = to.add(UraniumBosses.dir(lockYaw + 90).scale((s % 2 == 0 ? 1 : -1) * (d + 1.2 + (s / 2 % 2) * 0.3))).add(UraniumBosses.dir(lockYaw).scale((s / 2 - 2) * 9.2));
        UraniumBosses.slide = interp;
        UraniumBosses.display(l, e, p, (s / 2 % 2 == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.WAXED_CUT_COPPER).defaultBlockState(), 2.4, 9, 9.2, 0, Math.toRadians(-lockYaw), 0, interp, false);
        UraniumBosses.slide = 0;
    }

    // ================================================================== arme du joueur : Bakel's Press-Maul
    /** Clic droit : le sol se remplit de resine, tout ce qui est autour est colle et frappe (6 s de recharge). */
    @SubscribeEvent
    public static void onUse(PlayerInteractEvent.RightClickItem e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !UraniumBosses.holds(e.getItemStack(), WEAPON)) return;
        Player p = e.getEntity();
        if (p.getCooldowns().isOnCooldown(e.getItemStack())) return;
        p.getCooldowns().addCooldown(e.getItemStack(), 120);
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        e.getItemStack().hurtAndBreak(3, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        Vec3 c = p.position().add(UraniumBosses.dir(p.getYRot()).scale(2.4));
        c = new Vec3(c.x, UraniumBosses.ground(l, c.x, p.getY(), c.z), c.z);
        UraniumBosses.fx(l, UraniumBosses.RING, c, 0.5, 7, 0.9, 9, AMBER);
        UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 1.2, 5, 0, 10, AMBER);
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, c, 5.5, 0, 0, 60, AMBER);
        UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.7, 0, 0, 10, 0);
        UraniumBosses.rocks(l, c, 3, 12, 14, new java.util.Random());
        UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState()), c.add(0, 0.5, 0), 70, 1.8, 0.2);
        UraniumBosses.sound(l, c, "item.mace.smash_ground_heavy", 1.8f, 0.6f);
        UraniumBosses.sound(l, c, "block.honey_block.break", 2, 0.5f);
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(5.5, 2.5, 5.5))) {
            if (x == p || x instanceof Player || !x.isAlive() || x.position().subtract(c).horizontalDistance() > 5.8) continue;
            Vec3 d = x.position().subtract(c).multiply(1, 0, 1);
            d = d.lengthSqr() < 0.01 ? Vec3.ZERO : d.normalize();
            UraniumBosses.hurt(l, p, x, 14, new Vec3(d.x * 0.5, 0.45, d.z * 0.5), 0);
            if (!UraniumBosses.isBoss(x)) x.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 100, 3), p);
        }
    }
}
