package net.mcreator.uranium;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Orlogar, the Radium Clockmaker (2026-12-23, demande de Paul) : boss de fin du systeme Radium, ouvre le Polonium.
 * Code personnalise verrouille. Meme principe que Vaelkor : l'element MCreator Orlogar garde le modele, la texture, les PV et les
 * animations ; ici, seulement le combat. Moteur commun (effets, posture, barre, musique) : UraniumBosses.
 *
 * Idee : les cadrans de montres ont vraiment ete peints au radium pour briller la nuit. Toutes ses attaques parlent de temps.
 * Phase 1 vert radium, phase 2 « minuit » violette a 50 % de vie.
 *
 * Donnee « attack » = numero ci-dessous, une animation MCreator par numero.
 * Test en jeu : /data merge entity @e[type=uranium:orlogar,limit=1] {Dataattack:5}
 * Reglages : DMG_* ici, PV et vitesse dans l'element MCreator.
 * La table Blade vient des animations attack_combo et attack_thrust : si on les change, il faut la regenerer.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
final class UraniumOrlogar extends UraniumBosses.Fight {
    static final int COMBO = 1, THRUST = 2, PENDULUM = 3, GEARS = 4, HANDS = 5, CHIMES = 6, ECHO = 7, MIDNIGHT = 8, SKIP = 9, PHASE = 10, STAGGER = 11, INTRO = 12, DEATH = 13;
    static final int RADIUM = 0x47E5A6, NIGHT = 0x8C7BFF, PALE = 0xDCFFF2, GOLD = 0xFFD44A, WARN = 0xFF4A2A;
    static final float DMG_SLASH = 15, DMG_SLAM = 21, DMG_THRUST = 23, DMG_PENDULUM = 16, DMG_GEAR = 14, DMG_HAND = 12, DMG_CHIME = 14, DMG_ECHO = 14, DMG_RING = 10, DMG_MIDNIGHT = 46;
    static final String KEY = "winding_key", HAND = "minute_hand", WATCH = "stopped_watch";

    static final class Blade {
        static final short[] COMBO = { 116, 127, 275, 353, 155, 412, 114, 134, 276, 350, 173, 411, 105, 153, 281, 339, 221, 410, 88, 178, 291, 309, 287, 413, 60, 203, 306, 255, 358, 422, 23, 221, 325, 179, 416, 440, -14, 227, 347, 96, 451, 464, -45, 224, 368, 22, 461, 489, -65, 217, 383, -29, 459, 509, -72, 214, 388, -48, 456, 517, -65, 224, 376, -57, 483, 467, -58, 232, 362, -64, 502, 413, -50, 238, 348, -68, 512, 356, 120, 222, 291, 289, 429, 226, 231, 88, 252, 482, 100, 142, 218, -83, 241, 383, -270, 125, 99, -190, 258, 61, -449, 174, 53, -194, 318, -41, -451, 345, 34, -184, 355, -78, -417, 449, 27, -176, 373, -87, -392, 500, 26, -173, 380, -88, -382, 517, 25, -173, 380, -88, -381, 520, 26, -178, 364, -100, -403, 459, 29, -181, 345, -102, -418, 393, 35, -182, 327, -96, -424, 325, 182, -121, 277, 293, -360, 197, 232, 58, 257, 479, 28, 139, 119, 221, 279, 274, 425, 181, -79, 232, 334, -158, 494, 308, -61, 235, 350, -105, 506, 353, -18, 225, 394, 24, 482, 482, 17, 174, 457, 127, 328, 656, 1, 86, 507, 72, 66, 772, -71, 7, 513, -137, -144, 733, -154, -26, 478, -343, -202, 572, -207, -24, 434, -442, -166, 412, -223, -19, 414, -462, -139, 348, -232, -14, 399, -466, -120, 301, -239, -8, 384, -466, -98, 256, -245, -2, 369, -459, -75, 212, -240, 1, 378, -463, -74, 235, -192, 20, 437, -455, -58, 410, 31, 62, 503, -86, 26, 750, 305, 16, 155, 553, -59, 64, 303, 17, 151, 550, -59, 57, 302, 17, 148, 548, -59, 52, 301, 17, 147, 547, -59, 48, 301, 17, 145, 546, -59, 46, 301, 17, 145, 546, -59, 45, 301, 17, 145, 545, -59, 45, 301, 17, 145, 545, -59, 45, 299, 19, 148, 546, -54, 52, 293, 27, 155, 546, -40, 72, 283, 39, 167, 544, -18, 103, 268, 53, 182, 537, 9, 142, 250, 69, 198, 523, 39, 187, 228, 85, 215, 502, 69, 234, 204, 99, 231, 474, 96, 281, 178, 110, 246, 442, 119, 324, 155, 118, 258, 409, 136, 361, 135, 123, 267, 380, 147, 388, 121, 126, 273, 360, 153, 406, 116, 127, 275, 353, 155, 412 };
        static final short[] THRUST = { 116, 127, 275, 353, 155, 412, 114, 130, 273, 351, 163, 408, 106, 136, 270, 347, 184, 395, 94, 146, 266, 336, 215, 377, 78, 156, 261, 318, 253, 354, 59, 164, 256, 291, 292, 329, 37, 169, 252, 255, 329, 304, 16, 171, 250, 213, 361, 280, -4, 170, 248, 168, 385, 260, -20, 167, 248, 126, 400, 243, -33, 163, 248, 90, 409, 231, -41, 160, 248, 67, 412, 224, -43, 159, 248, 58, 413, 221, -45, 157, 248, 51, 413, 220, -47, 155, 248, 44, 412, 219, -49, 152, 248, 38, 411, 218, -51, 150, 247, 31, 411, 217, -53, 148, 247, 25, 410, 216, -54, 146, 247, 18, 409, 215, -45, 156, 243, 42, 415, 212, 54, 208, 222, 231, 417, 195, 332, 9, 237, 604, -16, 203, 332, 9, 238, 604, -17, 204, 332, 8, 238, 604, -18, 205, 333, 7, 239, 604, -19, 206, 333, 6, 239, 605, -20, 207, 333, 5, 240, 605, -21, 208, 333, 4, 241, 605, -22, 209, 333, 3, 241, 605, -23, 210, 329, 6, 242, 601, -25, 215, 318, 13, 245, 589, -29, 228, 299, 18, 250, 569, -37, 249, 277, 22, 254, 543, -47, 271, 259, 23, 258, 521, -55, 289, 251, 23, 260, 511, -59, 296, 248, 28, 260, 509, -51, 299, 242, 38, 261, 503, -31, 308, 230, 54, 262, 493, -2, 321, 214, 71, 264, 476, 32, 337, 195, 88, 266, 454, 66, 355, 174, 103, 268, 428, 97, 372, 152, 114, 271, 401, 123, 388, 134, 122, 273, 377, 141, 401, 121, 126, 274, 359, 152, 409, 116, 127, 275, 353, 155, 412 };
    }

    /** Table de la lame pour la trainee cote client et les coups cote serveur. */
    static short[] table(int atk) { return atk == COMBO ? Blade.COMBO : atk == THRUST ? Blade.THRUST : null; }

    int midnightCd = 240, handsCd = 100, chain;
    float lockYaw;
    Vec3 dial;
    final List<Gear> gears = new ArrayList<>();
    final List<Sweep> sweeps = new ArrayList<>();
    final Map<Entity, Integer> burn = new HashMap<>();
    final List<Vec3> safe = new ArrayList<>();

    UraniumOrlogar(Mob m) { super(m); }

    @Override int introId() { return INTRO; }
    @Override int phaseId() { return PHASE; }
    @Override int staggerId() { return STAGGER; }
    @Override int deathId() { return DEATH; }
    @Override boolean untouchable() { return atk == INTRO || atk == PHASE || atk == DEATH; }
    @Override int color() { return UraniumFury.hue(this); }
    /** Pendant les douze coups de minuit, le mecanisme est a nu : c'est le moment de casser sa posture. */
    @Override float poiseFactor() { return atk == MIDNIGHT && t < 86 ? 2.4f : 1; }

    @Override float incoming(float amount, Entity src) {
        float eff = super.incoming(amount, src);
        return atk == MIDNIGHT && t > 98 ? eff * 1.4f : eff; // apres minuit, son ressort est a plat
    }

    @Override int length(int a) {
        return switch (a) {
            case COMBO -> 62;
            case THRUST -> 44;
            case PENDULUM -> 104;
            case GEARS -> 56;
            case HANDS -> 112;
            case CHIMES -> 92;
            case ECHO -> 60;
            case MIDNIGHT -> 140;
            case SKIP -> 14;
            case PHASE -> 100;
            case STAGGER, INTRO -> 80;
            default -> 120;
        };
    }

    // ================================================================== boucle
    @Override void tick() {
        midnightCd--;
        handsCd--;
        super.tick();
        tickGears();
        tickSweeps();
        if (b.isRemoved()) { clearGears(); return; }
        if (two && t % 3 == 0) UraniumBosses.parts(l, UraniumBosses.dust(NIGHT, 1.2f), pos().add(0, 2.6, 0), 2, 0.8, 0.01);
        // tic, tac : une seconde sur deux plus grave
        if (atk != DEATH && b.tickCount % (two ? 10 : 20) == 0) UraniumBosses.sound(l, pos(), "block.note_block.hat", 1.6f, b.tickCount % (two ? 20 : 40) == 0 ? 0.6f : 0.8f);
    }

    @Override void prowl() {
        if (chain != 0 && t >= 3 && target != null) {
            int c = chain;
            chain = 0;
            start(c);
            return;
        }
        super.prowl();
    }

    @Override void choose(double d) {
        if (two && midnightCd <= 0 && d < 18) {
            midnightCd = 1000;
            start(MIDNIGHT);
            return;
        }
        // il punit celui qui se soigne
        if (target.isUsingItem() && target.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && d > 4 && d < 14) { start(THRUST); return; }
        int hands = handsCd <= 0 ? 1 : 0;
        if (d < 5.5) start(two ? pick(COMBO, 6, PENDULUM, 3, HANDS, 3 * hands, ECHO, 3, SKIP, 2, CHIMES, 1) : pick(COMBO, 6, PENDULUM, 4, HANDS, 3 * hands, SKIP, 1));
        else if (d < 11) start(two ? pick(THRUST, 4, GEARS, 3, CHIMES, 3, ECHO, 3, PENDULUM, 2, HANDS, 2 * hands, SKIP, 2) : pick(THRUST, 4, GEARS, 4, CHIMES, 3, PENDULUM, 1, HANDS, 2 * hands));
        else if (d < 28) start(pick(GEARS, 4, SKIP, 4, CHIMES, 3, THRUST, d < 14 ? 3 : 0, ECHO, two ? 2 : 0));
        else cooldown = 10;
    }

    @Override void run() {
        switch (atk) {
            case INTRO -> intro();
            case COMBO -> combo();
            case THRUST -> thrust();
            case PENDULUM -> pendulum();
            case GEARS -> throwGears();
            case HANDS -> hands();
            case CHIMES -> chimes();
            case ECHO -> echo();
            case MIDNIGHT -> midnight();
            case SKIP -> skip();
            case PHASE -> phaseTwo();
            case STAGGER -> {
                if (t == 1) { clearGears(); sweeps.clear(); chain = 0; bell(0.5f, 1.2f); }
                if (t % 6 == 0) UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, pos().add(0, 2, 0), 6, 0.6, 0.1);
                if (t % 14 == 0) UraniumBosses.sound(l, pos(), "block.chain.break", 2, 0.6f);
            }
            case DEATH -> finish();
        }
    }

    // ================================================================== outils
    void bell(float pitch, float vol) {
        UraniumBosses.sound(l, pos(), "block.bell.use", 3 * vol, pitch);
        UraniumBosses.sound(l, pos(), "block.bell.resonate", 1.6f * vol, pitch);
    }

    void swing(float pitch) {
        UraniumBosses.sound(l, pos(), "entity.player.attack.sweep", 2.2f, pitch);
        UraniumBosses.sound(l, pos(), "item.trident.riptide_1", 0.9f, pitch * 1.2f);
    }

    void crash(Vec3 c, double power) {
        UraniumBosses.sound(l, c, "item.mace.smash_ground_heavy", 2.5f, 0.75f);
        UraniumBosses.sound(l, c, "entity.generic.explode", 1.2f, 1.3f);
        shake(power, 9);
    }

    Vec3 floor(Vec3 p) { return new Vec3(p.x, UraniumBosses.ground(l, p.x, p.y, p.z), p.z); }

    /** Balaye l'aiguille entre le tick precedent et ce tick : touche ce que le segment garde-pointe traverse. */
    void blade(float dmg, double push, double lift) {
        short[] v = table(atk);
        Vec3 p = pos();
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(7, 3, 7))) {
            if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
            AABB bb = e.getBoundingBox().inflate(0.45);
            for (int i = 0; i <= 5; i++) {
                double k = t - 1 + i / 5.0;
                Vec3 g = UraniumBosses.Blade.at(v, k, false, p, yaw()), tip = UraniumBosses.Blade.at(v, k, true, p, yaw());
                if (!bb.contains(g) && !bb.contains(tip) && bb.clip(g, tip).isEmpty()) continue;
                hit.add(e);
                Vec3 d = e.position().subtract(p).multiply(1, 0, 1).normalize();
                if (UraniumBosses.hurt(l, b, e, dmg, new Vec3(d.x * push, lift, d.z * push), 15)) {
                    UraniumBosses.sound(l, e.position(), "entity.player.attack.crit", 1.2f, 0.6f);
                    UraniumBosses.fx(l, UraniumBosses.SHAKE, e.position(), 0.35, 0, 0, 5, 0);
                }
                break;
            }
        }
    }

    // ================================================================== 12 : entree
    void intro() {
        speak(3, 7, 2, true);
        if (t < 30) face(20);
        if (t >= 6 && t <= 26 && (t - 6) % 5 == 0) { // on remonte la cle, cran par cran
            UraniumBosses.sound(l, pos(), "block.grindstone.use", 1.4f, 0.5f + t * 0.02f);
            UraniumBosses.sound(l, pos(), "block.iron_trapdoor.close", 2, 0.6f + t * 0.02f);
            shake(0.25, 5);
        }
        if (t == 40) {
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 15, 0, 0, 90, RADIUM);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 16, 1.4, 22, RADIUM);
            UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2.8, 0), 6, 0, 0, 30, RADIUM);
            bell(0.5f, 1.3f);
            UraniumBosses.sound(l, pos(), "entity.warden.roar", 2.5f, 1.2f);
            shake(0.9, 24);
            UraniumBosses.rocks(l, pos(), 3.4, 14, 14, rnd);
        }
        if (t == 66) swing(0.6f);
    }

    // ================================================================== 1 : tic, tac, coup
    void combo() {
        if (t < 10) face(12);
        if (t == 12) { swing(0.75f); UraniumBosses.sound(l, pos(), "block.note_block.hat", 3, 0.8f); }
        if (t >= 12 && t <= 16) { window(1); step(0.30); blade(DMG_SLASH, 0.55, 0.18); }
        else if (t > 16 && t < 22) { face(12); step(0.05); }
        if (t == 24) { swing(0.65f); UraniumBosses.sound(l, pos(), "block.note_block.hat", 3, 0.6f); }
        if (t >= 24 && t <= 28) { window(2); step(0.34); blade(DMG_SLASH, 0.55, 0.18); }
        else if (t > 28 && t < 38) { face(9); step(t > 33 ? 0.12 : 0); }
        if (t == 38) UraniumBosses.sound(l, pos(), "item.mace.smash_air", 2, 0.7f);
        if (t >= 40 && t <= 43) { window(3); step(t < 42 ? 0.42 : 0); blade(DMG_SLAM, 0.4, 0.35); }
        if (t == 43) {
            Vec3 c = floor(UraniumBosses.local(pos(), yaw(), 4.6, 0.4, 0));
            area(c, 2.4, 2.5, DMG_SLAM, 0.6, 0.45, 15);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 0.9, 4, 0, 10, color());
            UraniumBosses.rocks(l, c, 2.4, 9, 12, rnd);
            crash(c, 0.9);
            bell(0.7f, 0.8f);
            if (two) { // l'onde fait le tour du cadran, il faut la sauter
                shock(c, 1.5, 12, 0.6, DMG_RING, color());
            } else UraniumBosses.fx(l, UraniumBosses.RING, c, 0.5, 5, 0.8, 9, color());
        }
        if (t == 54 && two && target != null && dist() < 7 && rnd.nextInt(100) < 45) { end(3); chain = rnd.nextBoolean() ? SKIP : PENDULUM; }
    }

    // ================================================================== 2 : estoc
    void thrust() {
        if (t < 18) face(14);
        if (t == 4) UraniumBosses.sound(l, pos(), "item.trident.return", 2, 0.5f);
        if (t < 18 && t % 2 == 0) UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.4f), UraniumBosses.Blade.at(Blade.THRUST, t, true, pos(), yaw()), 5, 0.12, 0.02);
        if (t == 12) UraniumBosses.fx(l, UraniumBosses.LINE, pos(), yaw(), two ? 16 : 13, 1.1, 8, WARN);
        if (t == 16) {
            UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 3, 0), 1.6, 0, 0, 5, PALE);
            UraniumBosses.sound(l, pos(), "block.note_block.bell", 3, 1.6f);
        }
        if (t == 20) {
            swing(1.0f);
            UraniumBosses.sound(l, pos(), "entity.breeze.shoot", 2.5f, 0.6f);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 0.6, 4, 1.6, 7, color());
            shake(0.5, 6);
        }
        if (t >= 20 && t <= 27) {
            window(1);
            step(dist() < 2.6 ? 0.2 : two ? 1.8 : 1.4);
            blade(DMG_THRUST, 1.3, 0.3);
            UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.6f), pos().add(0, 1.2, 0), 6, 0.5, 0.01);
        } else if (t > 27 && t < 31) step(0.12);
    }

    // ================================================================== 3 : balancier (changer de cote a chaque battement)
    void pendulum() {
        if (t < 9) { face(16); lockYaw = yaw(); }
        else b.setYRot(lockYaw);
        for (int i = 0; i < 5; i++) {
            int at = 25 + i * 17, side = i % 2 == 0 ? 90 : -90;
            double r = two ? 11 : 9.5;
            if (t == at - 15) {
                UraniumBosses.fx(l, UraniumBosses.SECTOR, floor(pos()), lockYaw + side, 86, r, 15, two ? NIGHT : WARN);
                UraniumBosses.sound(l, pos(), "block.chain.place", 2, 0.6f);
            }
            if (t == at - 4) UraniumBosses.sound(l, pos(), "entity.breeze.whirl", 2, 0.7f);
            if (t != at) continue;
            window(i + 1);
            Vec3 c = floor(pos()), d = UraniumBosses.dir(lockYaw + side);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r + 1, 3.5, r + 1))) {
                if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
                Vec3 v = e.position().subtract(c).multiply(1, 0, 1);
                double len = v.length();
                if (len > r + 0.3 || len > 0.8 && v.dot(d) / len < 0.09) continue; // l'autre moitie du cadran est sure
                hit.add(e);
                UraniumBosses.hurt(l, b, e, DMG_PENDULUM, new Vec3(d.x * 0.7, 0.4, d.z * 0.7), 14);
            }
            for (int a = -2; a <= 2; a++) for (int k = 0; k < 2; k++) {
                Vec3 q = floor(c.add(UraniumBosses.dir(lockYaw + side + a * 34).scale(r * (k == 0 ? 0.45 : 0.85))));
                UraniumBosses.fx(l, UraniumBosses.PILLAR, q, 0.7, 2.6 + k, 0, 9, color());
                UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, UraniumBosses.floor(l, q)), q.add(0, 0.2, 0), 7, 0.4, 0.1);
            }
            bell(i % 2 == 0 ? 0.8f : 0.6f, 0.9f);
            UraniumBosses.sound(l, pos(), "item.mace.smash_ground", 2, 0.7f);
            shake(0.7, 8);
        }
    }

    // ================================================================== 4 : engrenages boomerang
    static final class Gear {
        Vec3 from, dir;
        int age;
        boolean back;
        double turn;
        final Entity[] bars = new Entity[4];
        final Set<Entity> hit = new HashSet<>();
    }

    static final int GEAR_LIFE = 44;
    static final double GEAR_REACH = 17;

    void throwGears() {
        if (t < 40) face(t % 11 < 6 ? 14 : 2);
        for (int i = 0; i < 3; i++) {
            int at = 17 + i * 11;
            if (t == at - 6) for (int k = two ? -1 : 0; k <= (two ? 1 : 0); k++) UraniumBosses.fx(l, UraniumBosses.LINE, pos(), yaw() + k * 24, GEAR_REACH, 1.1, 8, two ? NIGHT : WARN);
            if (t == at - 6) lockYaw = yaw();
            if (t > at - 6 && t < at) b.setYRot(lockYaw);
            if (t == at) {
                for (int k = two ? -1 : 0; k <= (two ? 1 : 0); k++) gear(lockYaw + k * 24);
                swing(0.9f);
                UraniumBosses.sound(l, pos(), "block.grindstone.use", 2.5f, 1.3f);
            }
        }
    }

    void gear(float yaw) {
        Gear g = new Gear();
        g.from = floor(pos());
        g.dir = UraniumBosses.dir(yaw);
        for (int i = 0; i < 4; i++) {
            g.bars[i] = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
            if (g.bars[i] == null) return;
        }
        place(g, 0);
        for (Entity e : g.bars) l.addFreshEntity(e);
        gears.add(g);
    }

    Vec3 at(Gear g, double age) {
        Vec3 p = g.from.add(g.dir.scale(1.2 + GEAR_REACH * Math.sin(Math.PI * Mth.clamp(age / GEAR_LIFE, 0, 1))));
        return new Vec3(p.x, UraniumBosses.ground(l, p.x, g.from.y + 0.5, p.z), p.z);
    }

    /** Une roue = quatre barres croisees autour du moyeu, qui roulent dans le sens de la marche. */
    void place(Gear g, int interp) {
        Vec3 p = at(g, g.age).add(0, 1.15, 0);
        double yaw = Math.atan2(g.dir.x, g.dir.z);
        UraniumBosses.slide = interp;
        UraniumBosses.middle = true;
        for (int i = 0; i < 4; i++) UraniumBosses.display(l, g.bars[i], p, (i % 2 == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.GOLD_BLOCK).defaultBlockState(), 0.30 + i * 0.02, 2.3, 0.62, 0, yaw, g.turn + i * Math.PI / 4, interp, true);
        UraniumBosses.middle = false;
        UraniumBosses.slide = 0;
    }

    void tickGears() {
        for (Iterator<Gear> it = gears.iterator(); it.hasNext(); ) {
            Gear g = it.next();
            g.age++;
            if (g.age >= GEAR_LIFE) {
                for (Entity e : g.bars) e.discard();
                it.remove();
                continue;
            }
            if (!g.back && g.age > GEAR_LIFE / 2) { g.back = true; g.hit.clear(); UraniumBosses.sound(l, at(g, g.age), "block.grindstone.use", 2, 0.7f); }
            g.turn += g.back ? -0.42 : 0.42;
            if (g.age % 2 == 0) place(g, 2);
            Vec3 p = at(g, g.age);
            if (g.age % 3 == 0) UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, p.add(0, 0.1, 0), 4, 0.15, 0.15);
            if (g.age % 6 == 0) UraniumBosses.sound(l, p, "block.chain.step", 1.5f, 0.6f);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 1, p.y, p.z - 1, p.x + 1, p.y + 2.2, p.z + 1))) {
                if (!UraniumBosses.valid(e) || !g.hit.add(e)) continue;
                double s = g.back ? -0.6 : 0.6;
                UraniumBosses.hurt(l, b, e, DMG_GEAR, new Vec3(g.dir.x * s, 0.35, g.dir.z * s), 10);
            }
        }
    }

    void clearGears() {
        for (Gear g : gears) for (Entity e : g.bars) if (e != null) e.discard();
        gears.clear();
    }

    // ================================================================== 5 : les deux aiguilles (a sauter)
    /** Meme formule d'angle que l'effet ROTOR de type « croix » dessine par UraniumBosses.Client. */
    static final class Sweep {
        Vec3 c;
        double yaw0, total, len;
        int dur, age;
        double angle(double a) { double k = Mth.clamp(a / dur, 0, 1); return yaw0 + total * k * (0.45 + 0.55 * k); }
    }

    void sweep(double yaw0, double total, double len, int dur, int color) {
        Sweep s = new Sweep();
        s.c = floor(pos());
        s.yaw0 = yaw0;
        s.total = total;
        s.len = len;
        s.dur = dur;
        sweeps.add(s);
        UraniumBosses.fx(l, UraniumBosses.ROTOR, s.c.add(0, 0.5, 0), yaw0, total, len, dur, (16 + 1) << 24 | color);
    }

    void hands() {
        if (t < 14) face(12);
        if (t == 1) handsCd = 420;
        if (t == 4) UraniumBosses.fx(l, UraniumBosses.CIRCLE, floor(pos()), 14, 0, 0, 18, color());
        if (t == 12) UraniumBosses.sound(l, pos(), "item.mace.smash_air", 2, 0.6f);
        if (t == 18) {
            Vec3 c = floor(pos());
            window(1);
            area(c, 3, 3, DMG_SLASH, 1.0, 0.4, 15);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, floor(UraniumBosses.local(pos(), yaw(), 0.8, 1.2, 0)), 0.8, 9, 0, 78, color());
            UraniumBosses.rocks(l, c, 2.6, 10, 12, rnd);
            crash(c, 0.9);
            bell(0.6f, 1);
            // la grande aiguille va vite et loin, la petite tourne a l'envers
            sweep(yaw() + 180, two ? 900 : 640, 14, 76, color());
            sweep(yaw() + 60, two ? -420 : -260, 8, 76, two ? RADIUM : GOLD);
        }
        if (t > 18 && t < 94 && t % 10 == 0) UraniumBosses.sound(l, pos(), "block.note_block.hat", 3, t % 20 == 0 ? 0.6f : 0.8f);
    }

    void tickSweeps() {
        burn.replaceAll((e, v) -> v - 1);
        burn.values().removeIf(v -> v <= 0);
        if (atk == DEATH || atk == PHASE) sweeps.clear();
        for (Iterator<Sweep> it = sweeps.iterator(); it.hasNext(); ) {
            Sweep s = it.next();
            if (++s.age > s.dur) { it.remove(); continue; }
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(s.c, s.c).inflate(s.len + 1, 3, s.len + 1))) {
                if (!UraniumBosses.valid(e) || burn.containsKey(e)) continue;
                double dx = e.getX() - s.c.x, dz = e.getZ() - s.c.z, d = Math.sqrt(dx * dx + dz * dz);
                double y = e.getY() - UraniumBosses.ground(l, e.getX(), e.getY(), e.getZ());
                if (d > s.len + 0.3 || d < 1.4 || y > 0.55 || Math.abs(e.getY() - s.c.y) > 1.6) continue; // en l'air : evite
                for (double q = 0; q < 1; q += 0.25) {
                    Vec3 u = UraniumBosses.dir((float) s.angle(s.age - q));
                    if (dx * u.x + dz * u.z < 0 || Math.abs(dx * u.z - dz * u.x) > 0.55) continue;
                    burn.put(e, 14);
                    UraniumBosses.hurt(l, b, e, DMG_HAND, new Vec3(dx / d * 0.5, 0.4, dz / d * 0.5), 12);
                    break;
                }
            }
        }
    }

    // ================================================================== 6 : les douze coups
    void chimes() {
        if (t < 10) face(12);
        if (t == 10) {
            dial = floor(target == null ? pos() : target.position());
            lockYaw = yaw();
            UraniumBosses.fx(l, UraniumBosses.CIRCLE, dial, 6.6, 0, 0, 62, color());
        }
        if (dial == null || t < 10) return;
        for (int i = 0; i < 12; i++) if (t == 14 + i * 4) {
            UraniumBosses.sound(l, pos(), "block.note_block.bell", 3, 0.5f + i * 0.06f);
            mark(dial.add(UraniumBosses.dir(lockYaw + 180 + i * 30).scale(5.2)), 1.9, 16);
            if (i % (two ? 2 : 3) == 0) for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.distanceToSqr(b) < 32 * 32) mark(p.position().add(p.getDeltaMovement().multiply(8, 0, 8)), 1.6, 17);
        }
        if (t == 52) UraniumBosses.fx(l, UraniumBosses.CIRCLE, dial, 3.6, 0, 0, 18, WARN);
        if (t == 70) {
            Vec3 c = dial;
            window(99);
            area(c, 3.6, 3, DMG_SLAM, 0.6, 0.6, 18);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 2, 16, 0, 20, color());
            UraniumBosses.fx(l, UraniumBosses.RING, c, 1, 8, 1.2, 12, color());
            UraniumBosses.rocks(l, c, 3, 12, 14, rnd);
            crash(c, 1.0);
            bell(0.5f, 1.3f);
            if (two) shock(c, 3.6, 13, 0.6, DMG_RING, color());
        }
    }

    /** Un repere d'heure lumineux tombe du ciel apres un avertissement au sol. */
    void mark(Vec3 where, double r, int delay) {
        Vec3 p = floor(where);
        int c = color();
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, p, r, 0, 0, delay, two ? NIGHT : WARN);
        Entity bar = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED), cap = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
        if (bar == null || cap == null) return;
        BlockState s1 = (two ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.VERDANT_FROGLIGHT).defaultBlockState(), s2 = Blocks.GOLD_BLOCK.defaultBlockState();
        double yw = rnd.nextDouble() * 1.5;
        UraniumBosses.display(l, bar, p, s1, 0.6, 3.4, 0.28, 24, yw, 0, 0, true);
        UraniumBosses.display(l, cap, p, s2, 0.8, 0.5, 0.45, 27.4, yw, 0, 0, true);
        l.addFreshEntity(bar);
        l.addFreshEntity(cap);
        UraniumBosses.later(delay - 6, () -> {
            UraniumBosses.display(l, bar, p, s1, 0.6, 3.4, 0.28, -0.6, yw, 0, 6, true);
            UraniumBosses.display(l, cap, p, s2, 0.8, 0.5, 0.45, 2.8, yw, 0, 6, true);
            UraniumBosses.sound(l, p, "item.trident.throw", 1.1f, 0.7f);
        });
        UraniumBosses.later(delay, () -> {
            if (!b.isAlive() || atk == DEATH) return;
            Set<Entity> keep = new HashSet<>(hit);
            hit.clear();
            area(p, r, 3, DMG_CHIME, 0.35, 0.3, 14);
            hit.clear();
            hit.addAll(keep);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, p, 1.0, 5, 0, 8, c);
            UraniumBosses.fx(l, UraniumBosses.RING, p, 0.3, r + 0.8, 0.6, 7, c);
            UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, UraniumBosses.floor(l, p)), p.add(0, 0.2, 0), 12, 0.4, 0.2);
            UraniumBosses.sound(l, p, "block.bell.use", 1.2f, 1.2f);
            UraniumBosses.sound(l, p, "item.trident.hit_ground", 1.4f, 0.6f);
        });
        UraniumBosses.later(delay + 14, () -> {
            UraniumBosses.display(l, bar, p, s1, 0.05, 3.4, 0.05, -4.2, yw, 0, 6, true);
            UraniumBosses.display(l, cap, p, s2, 0.05, 0.5, 0.05, -1, yw, 0, 6, true);
        });
        UraniumBosses.later(delay + 21, () -> { bar.discard(); cap.discard(); });
    }

    // ================================================================== 7 : echo (le chemin que tu viens de faire explose a l'envers)
    void echo() {
        if (t < 10) face(12);
        if (t == 3) UraniumBosses.sound(l, pos(), "block.beacon.deactivate", 3, 1.4f);
        if (t == 10) {
            UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 3, 0), 5, 0, 0, 22, color());
            for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.distanceToSqr(b) < 40 * 40) replay(p);
        }
        if (t > 10 && t < 32 && t % 3 == 0) UraniumBosses.sound(l, pos(), "block.note_block.hat", 3, 1.8f - t * 0.03f);
        if (t == 34) { swing(0.7f); UraniumBosses.sound(l, pos(), "entity.warden.sonic_boom", 1.2f, 1.5f); shake(0.5, 10); }
    }

    void replay(ServerPlayer p) {
        ArrayDeque<Past> past = PAST.get(p);
        List<Vec3> path = new ArrayList<>();
        path.add(p.position());
        if (past != null) for (Iterator<Past> it = past.descendingIterator(); it.hasNext(); ) {
            Past q = it.next();
            if (q.level != l) break;
            if (path.size() < 14 && q.pos.distanceToSqr(path.get(path.size() - 1)) > 1.7 * 1.7) path.add(q.pos);
        }
        Set<Entity> once = new HashSet<>();
        for (int i = 0; i < path.size(); i++) {
            Vec3 q = floor(path.get(i));
            int at = 22 + i * 2;
            UraniumBosses.fx(l, UraniumBosses.CIRCLE, q, 1.5, 0, 0, at, two ? NIGHT : WARN);
            UraniumBosses.later(at, () -> {
                if (!b.isAlive() || atk == DEATH) return;
                UraniumBosses.fx(l, UraniumBosses.SPHERE, q.add(0, 0.9, 0), 0.4, 1.9, 0, 8, NIGHT);
                UraniumBosses.fx(l, UraniumBosses.PILLAR, q, 0.8, 3, 0, 8, color());
                UraniumBosses.sound(l, q, "entity.illusioner.mirror_move", 1.2f, 0.7f);
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(q.x - 1.5, q.y - 0.5, q.z - 1.5, q.x + 1.5, q.y + 2.5, q.z + 1.5))) {
                    if (!UraniumBosses.valid(e) || e.position().subtract(q).multiply(1, 0, 1).length() > 1.8 || !once.add(e)) continue;
                    UraniumBosses.hurt(l, b, e, DMG_ECHO, new Vec3(0, 0.4, 0), 14);
                }
            });
        }
    }

    // ================================================================== 8 : minuit
    void midnight() {
        Vec3 c = pos().add(0, 3, 0);
        if (t < 12) face(12);
        if (t == 6) UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 17, 0, 0, 74, NIGHT);
        if (t == 12) {
            UraniumBosses.fx(l, UraniumBosses.CIRCLE, floor(pos()), 20, 0, 0, 76, NIGHT);
            UraniumBosses.fx(l, UraniumBosses.IMPLODE, c, 14, 0, 0, 74, PALE);
            safe.clear();
            int n = 1;
            for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.distanceToSqr(b) < 32 * 32) n++;
            double a0 = rnd.nextDouble() * 360;
            for (int i = 0; i < Math.min(4, Math.max(2, n)); i++) {
                Vec3 q = refuge(a0 + i * 360.0 / Math.min(4, Math.max(2, n)));
                safe.add(q);
                UraniumBosses.fx(l, UraniumBosses.ANCHOR, q, 2.6, 0, 0, 76, RADIUM);
            }
        }
        for (int i = 0; i < 12; i++) if (t == 14 + i * 6) { // les douze coups : au dernier, il est trop tard
            bell(0.5f + i * 0.02f, 1 + i * 0.05f);
            UraniumBosses.fx(l, UraniumBosses.RING, floor(pos()), 20 - i * 1.4, 1, 0.7, 8, NIGHT);
            shake(0.15 + i * 0.05, 7);
        }
        if (t == 84) UraniumBosses.sound(l, pos(), "block.beacon.deactivate", 4, 0.5f);
        if (t == 88) {
            UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 1, 21, 0, 16, NIGHT);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 0.5, 16, 0, 20, PALE);
            UraniumBosses.fx(l, UraniumBosses.RING, floor(pos()), 1, 24, 3, 18, NIGHT);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, floor(pos()), 3, 44, 0, 26, NIGHT);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.8, 0, 0, 16, 0xE6E0FF);
            bell(0.5f, 1.6f);
            UraniumBosses.sound(l, pos(), "entity.generic.explode", 4, 0.5f);
            UraniumBosses.sound(l, pos(), "entity.lightning_bolt.thunder", 4, 0.6f);
            shake(2.0, 26);
            UraniumBosses.rocks(l, pos(), 5, 18, 18, rnd);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(21))) {
                if (!UraniumBosses.valid(e) || e.distanceToSqr(b) > 21 * 21 || !b.hasLineOfSight(e)) continue;
                boolean lit = false;
                for (Vec3 q : safe) lit |= e.position().subtract(q).multiply(1, 0, 1).length() <= 2.9 && Math.abs(e.getY() - q.y) < 4;
                if (lit) continue;
                Vec3 k = e.position().subtract(pos()).multiply(1, 0, 1).normalize();
                UraniumBosses.hurt(l, b, e, DMG_MIDNIGHT, new Vec3(k.x * 1.4, 0.7, k.z * 1.4), 140);
            }
            safe.clear();
        }
        if (t == 102) { UraniumBosses.sound(l, pos(), "item.trident.hit_ground", 3, 0.4f); shake(0.6, 8); }
        if (t > 102 && t < 126 && t % 5 == 0) UraniumBosses.parts(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, pos().add(0, 2.4, 0), 3, 0.5, 0.02);
    }

    /** Un cercle sur, a un endroit ou un joueur peut vraiment tenir debout. */
    Vec3 refuge(double yaw) {
        Vec3 o = pos();
        for (int i = 0; i < 40; i++) {
            double r = 9 - i * 0.15, a = yaw + (rnd.nextDouble() - 0.5) * (20 + i * 4);
            Vec3 q = floor(o.add(UraniumBosses.dir((float) a).scale(r)));
            if (Math.abs(q.y - o.y) > 2.2) continue;
            if (l.getBlockState(net.minecraft.core.BlockPos.containing(q.x, q.y - 0.3, q.z)).isAir()) continue;
            if (!l.noCollision(new AABB(q.x - 0.6, q.y + 0.1, q.z - 0.6, q.x + 0.6, q.y + 1.9, q.z + 0.6))) continue;
            return q;
        }
        return floor(target == null ? o : target.position());
    }

    // ================================================================== 9 : saut de seconde
    void skip() {
        if (t < 6) face(20);
        if (t == 1) {
            UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 2.4, 0), 4, 0, 0, 7, color());
            UraniumBosses.sound(l, pos(), "block.beacon.deactivate", 2.5f, 1.8f);
        }
        if (t == 6 && target != null) {
            Vec3 old = pos(), look = UraniumBosses.dir(target.getYRot());
            for (double[] k : new double[][]{{-3.2, 0}, {-2.2, 2.4}, {-2.2, -2.4}, {0, 3.4}, {0, -3.4}, {3.4, 0}}) {
                Vec3 q = floor(target.position().add(look.x * k[0] - look.z * k[1], 0, look.z * k[0] + look.x * k[1]));
                if (Math.abs(q.y - target.getY()) > 2.5 || !l.noCollision(b, b.getBoundingBox().move(q.subtract(old)).deflate(0.1).move(0, 0.1, 0))) continue;
                b.teleportTo(q.x, q.y, q.z);
                b.setDeltaMovement(Vec3.ZERO);
                b.fallDistance = 0;
                break;
            }
            face(360);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, old.add(0, 2.2, 0), 2.4, 0.2, 0, 8, color());
            UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2.4, 0), 3, 0, 0, 9, color());
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 0.5, 5, 1, 9, color());
            UraniumBosses.sound(l, pos(), "entity.enderman.teleport", 2.5f, 0.6f);
            UraniumBosses.sound(l, pos(), "block.note_block.bell", 3, 0.7f);
        }
        if (t == 13) { end(3); chain = pick(COMBO, 5, PENDULUM, 2, THRUST, 1); }
    }

    // ================================================================== 10 : phase 2
    void phaseTwo() {
        speak(6, 26, 2, true);
        if (t == 1) {
            poise = 0;
            waves.clear();
            clearGears();
            UraniumBosses.sound(l, pos(), "entity.wither.hurt", 3, 0.6f);
        }
        if (t == 14) UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 2.4, 0), 12, 0, 0, 36, NIGHT);
        if (t >= 18 && t < 50 && (t - 18) % 4 == 0) { // les aiguilles s'emballent jusqu'a minuit
            UraniumBosses.sound(l, pos(), "block.note_block.hat", 4, 0.5f + (t - 18) * 0.045f);
            UraniumBosses.sound(l, pos(), "block.chain.step", 3, 0.6f + (t - 18) * 0.03f);
            shake(0.2 + t / 160.0, 5);
        }
        if (t == 51) {
            UraniumBosses.data(b, 1, 2);
            two = true;
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 16, 0, 0, 80, NIGHT);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.7, 0, 0, 14, 0xC8BEFF);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 2.4, 0), 1, 9, 0, 14, NIGHT);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, pos(), 2.4, 44, 0, 40, NIGHT);
            UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2.8, 0), 9, 0, 0, 44, PALE);
            shock(pos(), 2, 20, 0.8, 8, NIGHT);
            UraniumBosses.rocks(l, pos(), 4.5, 18, 22, rnd);
            bell(0.5f, 1.8f);
            UraniumBosses.sound(l, pos(), "entity.warden.roar", 4, 0.8f);
            UraniumBosses.sound(l, pos(), "entity.generic.explode", 3, 0.6f);
            shake(1.8, 40);
            window(1);
            area(pos(), 7, 4, 6, 1.6, 0.6, 30);
            midnightCd = 220;
        }
    }

    // ================================================================== 13 : mort
    @Override void finish() {
        speak(8, 13, 2, true);
        if (t == 1) {
            waves.clear();
            clearGears();
            sweeps.clear();
            safe.clear();
            b.setHealth(1);
            UraniumBosses.sound(l, pos(), "entity.wither.death", 3, 0.8f);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.5, 0, 0, 10, PALE);
        }
        if (t == 14) { UraniumBosses.sound(l, pos(), "item.trident.hit_ground", 3, 0.4f); shake(0.6, 8); }
        // le tic-tac ralentit, puis s'arrete
        if (t == 18 || t == 26 || t == 36 || t == 48 || t == 63 || t == 80) UraniumBosses.sound(l, pos(), "block.note_block.hat", 4, 0.9f - t / 160f);
        if (t == 60) UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2.2, 0), 7, 0, 0, 58, RADIUM);
        if (t > 20 && t % 8 == 0) UraniumBosses.parts(l, UraniumBosses.dust(RADIUM, 2), pos().add(0, 2, 0), 18, 0.8, 0.02);
        if (t == 84) {
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 18, 0, 0, 110, GOLD);
            bell(0.5f, 1.4f);
            shake(0.5, 10);
        }
        if (t >= 118) {
            UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 1.6, 0), 0.5, 11, 0, 18, PALE);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 24, 2, 24, RADIUM);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, pos(), 2.5, 60, 0, 50, RADIUM);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.7, 0, 0, 20, PALE);
            UraniumBosses.parts(l, ParticleTypes.TOTEM_OF_UNDYING, pos().add(0, 2, 0), 160, 0.8, 0.8);
            UraniumBosses.sound(l, pos(), "entity.generic.explode", 4, 0.6f);
            UraniumBosses.sound(l, pos(), "ui.toast.challenge_complete", 3, 0.8f);
            shake(1.6, 24);
            int n = 0;
            for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < UraniumBosses.PLAYER_RANGE * UraniumBosses.PLAYER_RANGE && !p.isSpectator()) n++;
            for (int i = 0; i < Math.max(1, n); i++) { loot(HAND, 1); loot(WATCH, 1); }
            ExperienceOrb.award(l, pos().add(0, 1, 0), 1100);
            dieNow();
        }
    }

    // ================================================================== memoire des 4 dernieres secondes de chaque joueur (echo, montre arretee)
    record Past(ServerLevel level, Vec3 pos) {}

    static final Map<Player, ArrayDeque<Past>> PAST = new WeakHashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 4 != 0) return;
        ArrayDeque<Past> q = PAST.computeIfAbsent(p, k -> new ArrayDeque<>());
        if (!p.isAlive()) { q.clear(); return; }
        q.addLast(new Past((ServerLevel) p.level(), p.position()));
        while (q.size() > 20) q.pollFirst();
    }

    // ================================================================== recompense : la grande aiguille (arret du temps)
    /** Creatures figees : heure du monde a laquelle elles repartent. */
    static final Map<Entity, Frozen> FROZEN = new WeakHashMap<>();

    record Frozen(long until, Player by) {}

    static final int STOP_TICKS = 60, STOP_COOLDOWN = 240;
    static final double STOP_RANGE = 8;

    @SubscribeEvent
    public static void onUseItem(PlayerInteractEvent.RightClickItem e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !UraniumBosses.holds(e.getItemStack(), HAND)) return;
        Player p = e.getEntity();
        if (p.getCooldowns().isOnCooldown(e.getItemStack())) return;
        p.getCooldowns().addCooldown(e.getItemStack(), STOP_COOLDOWN);
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        e.getItemStack().hurtAndBreak(4, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        Vec3 c = p.position();
        UraniumBosses.fx(l, UraniumBosses.SPHERE, c.add(0, 1, 0), 0.5, STOP_RANGE, 0, 12, RADIUM);
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, c.add(0, 0.05, 0), STOP_RANGE, 0, 0, STOP_TICKS, RADIUM);
        UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.3, 0, 0, 8, 0);
        UraniumBosses.sound(l, c, "block.bell.use", 1.5f, 0.6f);
        UraniumBosses.sound(l, c, "block.beacon.deactivate", 1.5f, 1.5f);
        for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(c, c).inflate(STOP_RANGE))) {
            if (!m.isAlive() || m.distanceToSqr(p) > STOP_RANGE * STOP_RANGE || m.isVehicle()) continue;
            if (m instanceof net.minecraft.world.entity.TamableAnimal a && a.isTame()) continue;
            if (UraniumBosses.isBoss(m)) { // le temps ne s'arrete pas pour un boss, mais sa posture en prend un coup
                UraniumBosses.Fight f = UraniumBosses.fight(m);
                if (UraniumBosses.poise(m) < 0 || f.l == null || f.shielded() || f.atk == f.staggerId()) continue;
                f.poise += 25;
                f.sinceHit = 0;
                if (f.poise >= 100) f.breakPosture();
                continue;
            }
            m.setDeltaMovement(Vec3.ZERO);
            FROZEN.put(m, new Frozen(l.getGameTime() + STOP_TICKS, p));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onFrozenTick(EntityTickEvent.Pre e) {
        if (FROZEN.isEmpty() || !(e.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel l)) return;
        Frozen f = FROZEN.get(m);
        if (f == null) return;
        if (!m.isAlive() || l.getGameTime() >= f.until) {
            FROZEN.remove(m);
            if (!m.isAlive()) return;
            UraniumBosses.fx(l, UraniumBosses.RAYS, m.position().add(0, m.getBbHeight() * 0.5, 0), 1.6, 0, 0, 7, RADIUM);
            UraniumBosses.sound(l, m.position(), "block.note_block.bell", 1, 1.4f);
            m.invulnerableTime = 0;
            if (f.by.isAlive() && f.by.level() == l) UraniumBosses.hurt(l, f.by, m, 8, Vec3.ZERO, 0); // le temps la rattrape
            return;
        }
        if (m.invulnerableTime > 0) m.invulnerableTime--; // on peut la frapper normalement
        if (l.getGameTime() % 5 == 0) UraniumBosses.parts(l, UraniumBosses.dust(RADIUM, 0.9f), m.position().add(0, m.getBbHeight() * 0.6, 0), 3, 0.35, 0);
        e.setCanceled(true);
    }

    // ================================================================== recompense : la montre arretee (annule une mort toutes les 5 minutes)
    static final String WATCH_READY = "uranium_watch_ready";
    static final int WATCH_COOLDOWN = 6000;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        ServerLevel l = (ServerLevel) p.level();
        long now = l.getServer().overworld().getGameTime();
        if (now < p.getPersistentData().getLongOr(WATCH_READY, 0L)) return;
        ItemStack watch = ItemStack.EMPTY;
        for (ItemStack s : p.getInventory()) if (UraniumBosses.holds(s, WATCH)) { watch = s; break; }
        if (watch.isEmpty()) return;
        e.setCanceled(true);
        p.getPersistentData().putLong(WATCH_READY, now + WATCH_COOLDOWN);
        p.getCooldowns().addCooldown(watch, WATCH_COOLDOWN);
        p.setHealth(p.getMaxHealth() * 0.5f);
        p.clearFire();
        p.fallDistance = 0;
        Vec3 old = p.position();
        ArrayDeque<Past> q = PAST.get(p);
        Past back = q == null ? null : q.peekFirst();
        UraniumBosses.fx(l, UraniumBosses.SPHERE, old.add(0, 1, 0), 3, 0.2, 0, 10, RADIUM);
        if (back != null && back.level == l && l.noCollision(p, p.getBoundingBox().move(back.pos.subtract(old)))) p.teleportTo(back.pos.x, back.pos.y, back.pos.z);
        p.setDeltaMovement(Vec3.ZERO);
        p.hurtMarked = true;
        p.invulnerableTime = 40;
        UraniumBosses.fx(l, UraniumBosses.RAYS, p.position().add(0, 1, 0), 3, 0, 0, 16, RADIUM);
        UraniumBosses.fx(l, UraniumBosses.RING, p.position(), 0.4, 5, 1, 12, RADIUM);
        UraniumBosses.sound(l, p.position(), "item.totem.use", 0.7f, 1.4f);
        UraniumBosses.sound(l, p.position(), "block.bell.resonate", 1.5f, 1.2f);
        p.sendOverlayMessage(Component.literal("The watch rewinds. It needs 5 minutes to wind up again.").withStyle(net.minecraft.ChatFormatting.AQUA));
    }
}
