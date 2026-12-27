package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Donar, the Thorium Thunderer (2026-12-23, demande de Paul : « que tu refasses le boss du thorium », choix : dieu du tonnerre).
 * Code personnalise verrouille. Remplace le Lien Thorium-Uranium : l'element MCreator reste « Thoriumboss » (meme balise, meme salle,
 * meme noeud de l'arbre), avec un nouveau modele (ModelThunderer) et de nouvelles animations. Moteur commun : UraniumBosses.
 *
 * Idee : le thorium porte le nom de Thor, le dieu du tonnerre. Donar est son nom germanique. Son marteau est une cuve de reacteur,
 * ses cornes sont des isolateurs haute tension.
 * Phase 1 verte (thorium), phase 2 bleue (l'orage) a 50 % de vie.
 *
 * Donnee « attack » = numero ci-dessous, une animation MCreator par numero.
 * Test en jeu : /data merge entity @e[type=uranium:thoriumboss,limit=1] {Dataattack:5}
 * Reglages : DMG_* ici, PV et vitesse dans l'element MCreator.
 * La table Blade vient des animations attack_combo, attack_leap et attack_spin : si on les change, il faut la regenerer.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
final class UraniumDonar extends UraniumBosses.Fight {
    static final int COMBO = 1, THROW = 2, LEAP = 3, BOLTS = 4, RODS = 5, SPIN = 6, STORM = 7, CLAP = 8, DASH = 9, PHASE = 10, STAGGER = 11, INTRO = 12, DEATH = 13;
    static final int THORIUM = 0x7DFF5A, STORMY = 0x4FB4FF, PALE = 0xEAF8FF, GOLD = 0xFFD44A, WARN = 0xFF4A2A;
    static final float DMG_SWING = 11, DMG_SLAM = 16, DMG_THROW = 13, DMG_LEAP = 17, DMG_RING = 7, DMG_BOLT = 11, DMG_ARC = 9, DMG_SPIN = 8, DMG_STORM = 13, DMG_CLAP = 12;
    static final String HAMMER = "donar_hammer";

    static final class Blade {
        static final short[] COMBO = { 94, 174, 152, 184, 225, 53, 86, 183, 153, 170, 241, 52, 76, 207, 170, 157, 285, 80, 51, 239, 198, 124, 342, 129, 13, 266, 238, 68, 392, 198, -34, 276, 287, -1, 416, 279, -75, 268, 336, -63, 409, 361, -103, 249, 378, -103, 383, 428, -116, 230, 405, -122, 357, 471, -120, 222, 415, -126, 346, 487, -124, 232, 404, -142, 361, 463, -126, 239, 393, -156, 373, 437, -128, 246, 380, -168, 381, 409, 92, 280, 297, 165, 402, 278, 259, 120, 237, 393, 135, 188, 242, -108, 219, 325, -213, 165, 67, -231, 243, 25, -364, 211, 10, -221, 321, -62, -343, 347, -10, -201, 367, -89, -304, 428, -15, -188, 389, -93, -280, 466, -16, -183, 397, -93, -271, 480, -16, -182, 398, -93, -269, 481, -20, -189, 381, -106, -283, 449, -23, -195, 364, -114, -295, 414, -23, -200, 346, -117, -304, 376, 178, -171, 275, 217, -308, 255, 267, 55, 243, 400, 31, 195, 111, 267, 270, 188, 381, 230, -152, 239, 344, -217, 367, 344, -130, 248, 361, -176, 384, 374, -71, 250, 408, -71, 384, 460, -15, 201, 477, 29, 289, 582, -18, 102, 533, 16, 103, 673, -94, 12, 538, -125, -58, 659, -188, -23, 491, -285, -109, 553, -246, -15, 434, -371, -87, 438, -263, -6, 409, -391, -68, 390, -273, 0, 382, -399, -54, 337, -280, 8, 354, -397, -38, 286, -282, 17, 327, -387, -20, 237, -279, 20, 338, -390, -17, 256, -239, 42, 417, -377, 8, 396, 10, 92, 526, -53, 86, 655, 322, 19, 124, 451, -22, 77, 321, 19, 123, 452, -22, 79, 320, 19, 120, 450, -22, 75, 320, 19, 121, 451, -21, 80, 319, 19, 120, 451, -21, 78, 319, 19, 119, 450, -21, 77, 319, 19, 119, 450, -21, 77, 319, 19, 119, 450, -21, 77, 316, 22, 120, 447, -17, 76, 307, 31, 122, 438, -6, 75, 294, 44, 125, 425, 13, 73, 276, 62, 129, 406, 38, 71, 253, 82, 130, 378, 69, 61, 228, 104, 138, 353, 102, 66, 200, 125, 142, 320, 136, 65, 171, 143, 147, 286, 167, 64, 141, 157, 148, 247, 193, 58, 118, 166, 151, 218, 211, 58, 100, 172, 151, 192, 222, 53, 94, 174, 152, 184, 225, 53 };
        static final short[] LEAP = { 94, 174, 152, 184, 225, 53, 97, 174, 152, 196, 225, 60, 99, 173, 147, 207, 220, 65, 97, 170, 140, 215, 209, 67, 94, 166, 136, 221, 190, 73, 89, 161, 135, 220, 169, 76, 84, 159, 134, 213, 151, 72, 83, 155, 138, 211, 132, 76, 83, 153, 140, 207, 122, 74, 83, 154, 139, 204, 121, 69, 83, 154, 139, 204, 121, 69, 83, 154, 139, 204, 121, 69, 83, 154, 139, 204, 121, 69, 145, 62, 448, 180, 25, 583, -192, 77, 461, -333, 67, 488, -267, 90, 361, -399, 88, 305, -272, 92, 345, -399, 90, 277, -273, 92, 341, -399, 90, 271, -274, 92, 337, -399, 91, 265, -275, 92, 333, -398, 91, 258, -276, 92, 329, -397, 91, 252, -277, 92, 325, -397, 91, 246, -277, 92, 321, -396, 91, 239, -278, 92, 317, -395, 91, 233, -278, 92, 313, -393, 91, 227, -279, 92, 309, -392, 91, 221, -279, 92, 305, -391, 92, 214, -279, 92, 301, -389, 92, 208, -277, 92, 314, -393, 92, 230, -237, 93, 405, -379, 94, 385, 33, 91, 523, -21, 92, 656, 311, 70, 93, 454, 59, 81, 310, 71, 93, 453, 60, 85, 310, 71, 92, 453, 60, 83, 309, 71, 90, 452, 60, 80, 309, 71, 92, 452, 61, 87, 309, 71, 92, 452, 61, 86, 308, 71, 91, 452, 61, 85, 308, 71, 91, 452, 61, 84, 308, 71, 90, 451, 61, 84, 308, 71, 90, 451, 61, 83, 308, 71, 90, 451, 61, 83, 308, 71, 90, 451, 61, 83, 306, 73, 93, 449, 63, 85, 298, 77, 97, 440, 67, 82, 285, 84, 103, 427, 75, 81, 268, 94, 109, 407, 88, 74, 247, 106, 119, 384, 106, 75, 222, 121, 126, 353, 128, 69, 195, 135, 136, 322, 153, 71, 166, 149, 142, 285, 177, 65, 139, 160, 146, 248, 198, 60, 117, 168, 150, 218, 213, 59, 101, 172, 152, 196, 222, 57, 94, 174, 152, 184, 225, 53 };
        static final short[] SPIN = { 94, 174, 152, 184, 225, 53, 91, 179, 152, 178, 235, 52, 85, 195, 158, 168, 260, 61, 77, 216, 171, 158, 295, 83, 65, 237, 189, 142, 331, 112, 50, 254, 209, 122, 360, 144, 34, 264, 228, 99, 380, 173, 20, 268, 242, 79, 391, 197, 9, 267, 252, 62, 394, 211, 1, 264, 256, 50, 393, 218, -4, 261, 257, 43, 392, 220, -6, 260, 257, 40, 391, 220, -3, 260, 257, 44, 390, 220, 16, 259, 257, 73, 386, 220, 68, 251, 256, 149, 363, 219, 159, 206, 255, 277, 278, 218, 252, 69, 254, 390, 54, 216, 201, -168, 252, 266, -290, 215, -119, -233, 251, -225, -323, 214, -249, -81, 251, -388, -69, 214, -233, 119, 251, -323, 225, 214, -81, 249, 251, -69, 388, 214, 119, 233, 251, 225, 323, 214, 249, 81, 251, 388, 69, 214, 233, -119, 251, 323, -225, 214, 81, -249, 251, 69, -388, 214, -119, -233, 251, -225, -323, 214, -249, -81, 251, -388, -69, 214, -233, 119, 251, -323, 225, 214, -81, 249, 251, -69, 388, 214, 119, 233, 251, 225, 323, 214, 249, 81, 251, 388, 69, 214, 233, -119, 251, 323, -225, 214, 81, -249, 251, 69, -388, 214, -119, -233, 251, -225, -323, 214, -249, -81, 251, -388, -69, 214, -233, 119, 251, -323, 225, 214, -81, 249, 251, -69, 388, 214, 119, 233, 251, 225, 323, 214, 249, 81, 251, 388, 69, 214, 233, -119, 251, 323, -225, 214, 81, -249, 251, 69, -388, 214, -119, -233, 251, -225, -323, 214, -249, -81, 251, -388, -69, 214, -233, 119, 251, -323, 225, 214, -81, 249, 251, -69, 388, 214, 119, 233, 251, 225, 323, 214, 198, 171, 249, 331, 213, 212, 238, 110, 247, 377, 115, 210, 254, 64, 246, 391, 43, 209, 260, 35, 245, 394, -2, 208, 261, 20, 245, 393, -24, 208, 262, 15, 245, 392, -33, 208, 262, 14, 245, 392, -34, 208, 263, 25, 244, 395, -17, 207, 262, 55, 242, 398, 28, 203, 253, 96, 235, 389, 92, 190, 230, 138, 220, 362, 157, 166, 195, 170, 200, 316, 208, 132, 155, 184, 179, 263, 234, 97, 121, 184, 162, 215, 237, 67, 100, 177, 153, 190, 229, 54, 94, 174, 152, 184, 225, 53 };
    }

    static short[] table(int atk) { return atk == COMBO ? Blade.COMBO : atk == LEAP ? Blade.LEAP : atk == SPIN ? Blade.SPIN : null; }

    int stormCd = 260, rodsCd = 80, chain;
    float lockYaw;
    Vec3 caught, rodsAt;
    double flight;
    boolean back;
    final Entity[] mallet = new Entity[3];
    final List<Vec3> rods = new ArrayList<>();
    final List<Entity> poles = new ArrayList<>();
    final Set<Entity> flown = new HashSet<>();

    UraniumDonar(Mob m) { super(m); }

    @Override int introId() { return INTRO; }
    @Override int phaseId() { return PHASE; }
    @Override int staggerId() { return STAGGER; }
    @Override int deathId() { return DEATH; }
    @Override boolean untouchable() { return atk == INTRO || atk == PHASE || atk == DEATH; }
    @Override int color() { return UraniumBosses.poise(b) < 0 ? 0x7A5AA8 : UraniumFury.hue(this); }
    /** Pendant l'orage, toute sa puissance passe dans le marteau : c'est le moment de casser sa posture. */
    @Override float poiseFactor() { return atk == STORM && t < 132 ? 2.2f : 1; }

    @Override float incoming(float amount, Entity src) {
        float eff = super.incoming(amount, src);
        return atk == STORM && t >= 132 ? eff * 1.4f : eff; // apres l'orage, il est a genoux
    }

    @Override int length(int a) {
        return switch (a) {
            case COMBO, THROW, SPIN -> 62;
            case LEAP -> 54;
            case BOLTS -> 70;
            case RODS -> 104;
            case STORM -> 166;
            case CLAP -> 38;
            case DASH -> 14;
            case PHASE -> 100;
            case STAGGER, INTRO -> 80;
            default -> 120;
        };
    }

    // ================================================================== boucle
    @Override void tick() {
        stormCd--;
        rodsCd--;
        super.tick();
        if (b.isRemoved()) { clear(); return; }
        if (atk != THROW && atk != 14 && mallet[0] != null) clearMallet();
        if (atk != RODS && !poles.isEmpty()) clearRods();
        if (UraniumBosses.poise(b) < 0) return;
        // de petits arcs sautent entre ses bobines
        if (atk != DEATH && b.tickCount % (two ? 9 : 26) == 0) {
            Vec3 a = UraniumBosses.local(pos(), yaw(), -1.2, 0.95, 4.9), z = UraniumBosses.local(pos(), yaw(), -1.2, -0.95, 4.9);
            UraniumBosses.bolt(l, a, z, 5, color());
            if (two) UraniumBosses.sound(l, pos(), "block.redstone_torch.burnout", 0.7f, 1.6f);
        }
        if (two && t % 4 == 0) UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, pos().add(0, 2.8, 0), 2, 0.9, 0.05);
    }

    void clear() { clearMallet(); clearRods(); }

    void clearMallet() { for (int i = 0; i < 3; i++) if (mallet[i] != null) { mallet[i].discard(); mallet[i] = null; } }

    void clearRods() { for (Entity e : poles) e.discard(); poles.clear(); rods.clear(); }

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
        if (two && stormCd <= 0 && d < 20) {
            stormCd = 1000;
            start(STORM);
            return;
        }
        // il punit celui qui se soigne
        if (target.isUsingItem() && target.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && d > 4 && d < 20) { start(THROW); return; }
        int r = rodsCd <= 0 ? 3 : 0;
        if (d < 5.5) start(two ? pick(COMBO, 5, CLAP, 3, SPIN, 4, RODS, r, DASH, 1, LEAP, 1) : pick(COMBO, 6, CLAP, 3, LEAP, 1, RODS, r));
        else if (d < 11) start(two ? pick(LEAP, 4, THROW, 3, SPIN, 2, BOLTS, 3, DASH, 2, RODS, r) : pick(LEAP, 4, THROW, 4, BOLTS, 2, RODS, r));
        else if (d < 30) start(pick(THROW, 4, LEAP, d < 18 ? 4 : 0, BOLTS, 4, DASH, two ? 4 : 1));
        else cooldown = 10;
    }

    @Override void run() {
        switch (atk) {
            case INTRO -> intro();
            case COMBO -> combo();
            case THROW -> hurl();
            case LEAP -> leap();
            case BOLTS -> bolts();
            case RODS -> conductors();
            case SPIN -> spin();
            case STORM -> storm();
            case CLAP -> clap();
            case DASH -> dash();
            case PHASE -> phaseTwo();
            case STAGGER -> {
                if (t == 1) { clear(); chain = 0; }
                if (t % 6 == 0) UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, pos().add(0, 2.4, 0), 8, 0.8, 0.15);
                if (t % 16 == 0) UraniumBosses.sound(l, pos(), "block.beacon.deactivate", 1.5f, 1.7f);
            }
            case DEATH -> finish();
        }
    }

    // ================================================================== outils
    Vec3 floor(Vec3 p) { return new Vec3(p.x, UraniumBosses.ground(l, p.x, p.y, p.z), p.z); }

    void swing(float pitch) {
        UraniumBosses.sound(l, pos(), "item.mace.smash_air", 2, pitch);
        UraniumBosses.sound(l, pos(), "entity.player.attack.sweep", 2.2f, pitch * 0.8f);
    }

    void crash(Vec3 c, double power) {
        UraniumBosses.sound(l, c, "item.mace.smash_ground_heavy", 2.5f, 0.65f);
        UraniumBosses.sound(l, c, "block.anvil.land", 1.4f, 0.5f);
        UraniumBosses.sound(l, c, "entity.lightning_bolt.impact", 2, 0.8f);
        shake(power, 9);
    }

    void thunder(Vec3 c, float vol) {
        UraniumBosses.sound(l, c, "entity.lightning_bolt.thunder", 3 * vol, 0.9f + rnd.nextFloat() * 0.3f);
        UraniumBosses.sound(l, c, "entity.lightning_bolt.impact", 2 * vol, 0.7f + rnd.nextFloat() * 0.3f);
    }

    /** La foudre tombe du plafond (ou du ciel) sur un point. */
    void sky(Vec3 p, double h, int c) {
        UraniumBosses.bolt(l, p.add((rnd.nextDouble() - 0.5) * 5, h, (rnd.nextDouble() - 0.5) * 5), p, 8, c);
        UraniumBosses.fx(l, UraniumBosses.RING, p, 0.3, 2.6, 0.6, 7, c);
    }

    /** Hauteur libre au-dessus d'un point. */
    double roof(Vec3 p) {
        HitResult h = l.clip(new ClipContext(p.add(0, 1, 0), p.add(0, 24, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, b));
        return Math.max(6, h.getLocation().y - p.y);
    }

    /** Frappe de foudre annoncee par un cercle. */
    void strike(Vec3 where, double r, int delay, float dmg) {
        Vec3 p = floor(where);
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, p, r, 0, 0, delay, two ? STORMY : WARN);
        UraniumBosses.later(delay, () -> {
            if (!b.isAlive() || atk == DEATH || atk == PHASE) return;
            sky(p, roof(p), color());
            UraniumBosses.fx(l, UraniumBosses.PILLAR, p, 0.8, 9, 0, 8, color());
            UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, UraniumBosses.floor(l, p)), p.add(0, 0.2, 0), 14, 0.5, 0.2);
            UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, p.add(0, 0.6, 0), 10, 0.5, 0.3);
            thunder(p, 0.6f);
            Set<Entity> keep = new HashSet<>(hit);
            hit.clear();
            area(p, r, 4, dmg, 0.4, 0.4, 6);
            hit.clear();
            hit.addAll(keep);
        });
    }

    /** Balaye le marteau entre le tick precedent et ce tick (la tete est large : 0,9 bloc de marge). */
    void hammer(float dmg, double push, double lift) {
        short[] v = table(atk);
        Vec3 p = pos();
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(6, 3, 6))) {
            if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
            AABB bb = e.getBoundingBox().inflate(0.9);
            for (int i = 0; i <= 5; i++) {
                double k = t - 1 + i / 5.0;
                Vec3 g = UraniumBosses.Blade.at(v, k, false, p, yaw()), tip = UraniumBosses.Blade.at(v, k, true, p, yaw());
                if (!bb.contains(g) && !bb.contains(tip) && bb.clip(g, tip).isEmpty()) continue;
                hit.add(e);
                Vec3 d = e.position().subtract(p).multiply(1, 0, 1).normalize();
                if (UraniumBosses.hurt(l, b, e, dmg, new Vec3(d.x * push, lift, d.z * push), 6)) {
                    UraniumBosses.sound(l, e.position(), "block.anvil.land", 0.8f, 1.2f);
                    UraniumBosses.bolt(l, tip, e.position().add(0, 1, 0), 5, color());
                    UraniumBosses.fx(l, UraniumBosses.SHAKE, e.position(), 0.5, 0, 0, 6, 0);
                }
                break;
            }
        }
    }

    // ================================================================== 12 : entree
    void intro() {
        speak(3, 6, 1, true);
        if (t < 30) face(20);
        if (t == 2 || t == 12 || t == 22 || t == 30) { sky(floor(pos()).add((rnd.nextDouble() - 0.5) * 6, 0, (rnd.nextDouble() - 0.5) * 6), roof(pos()), THORIUM); thunder(pos(), 0.5f); shake(0.3, 6); }
        if (t == 38) UraniumBosses.sound(l, pos(), "item.trident.thunder", 3, 0.7f);
        if (t == 40) {
            Vec3 top = UraniumBosses.local(pos(), yaw(), 0.4, 1.4, 6.6);
            for (int i = 0; i < 3; i++) UraniumBosses.bolt(l, top.add((i - 1) * 3, Math.max(4, roof(pos()) - 6), rnd.nextDouble() * 4 - 2), top, 14, i == 1 ? PALE : THORIUM);
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 5, 0, 0, 90, THORIUM);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 16, 1.6, 22, THORIUM);
            UraniumBosses.fx(l, UraniumBosses.RAYS, top, 7, 0, 0, 30, PALE);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.45, 0, 0, 10, PALE);
            thunder(pos(), 1.2f);
            UraniumBosses.sound(l, pos(), "entity.warden.roar", 2.5f, 0.9f);
            shake(1.1, 26);
            UraniumBosses.rocks(l, pos(), 3.4, 14, 14, rnd);
        }
    }

    // ================================================================== 1 : revers, revers, enclume
    void combo() {
        if (t < 10) face(12);
        if (t == 12) swing(0.7f);
        if (t >= 12 && t <= 16) { window(1); step(0.28); hammer(DMG_SWING, 0.9, 0.25); }
        else if (t > 16 && t < 22) { face(11); step(0.05); }
        if (t == 24) swing(0.6f);
        if (t >= 24 && t <= 28) { window(2); step(0.32); hammer(DMG_SWING, 0.9, 0.25); }
        else if (t > 28 && t < 38) { face(9); step(t > 33 ? 0.12 : 0); }
        if (t == 36) { UraniumBosses.bolt(l, UraniumBosses.local(pos(), yaw(), -2, 0, roof(pos())), UraniumBosses.local(pos(), yaw(), -2.6, 0.4, 4.6), 7, color()); UraniumBosses.sound(l, pos(), "item.trident.thunder", 1.5f, 1.4f); }
        if (t >= 40 && t <= 43) { window(3); step(t < 42 ? 0.36 : 0); hammer(DMG_SLAM, 0.5, 0.4); }
        if (t == 43) {
            Vec3 c = floor(UraniumBosses.local(pos(), yaw(), 3.6, 0, 0));
            area(c, 2.8, 2.5, DMG_SLAM, 0.6, 0.45, 6);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 1.1, 6, 0, 10, color());
            UraniumBosses.rocks(l, c, 2.8, 10, 12, rnd);
            crash(c, 1.0);
            shock(c, 1.8, two ? 13 : 9, 0.6, DMG_RING, color());
            if (two) for (int i = -1; i <= 1; i++) for (int k = 1; k <= 3; k++) strike(c.add(UraniumBosses.dir(yaw() + i * 32).scale(k * 3.1)), 1.5, 6 + k * 4, DMG_BOLT * 0.8f);
        }
        if (t == 55 && two && target != null && dist() < 9 && rnd.nextInt(100) < 40) { end(3); chain = rnd.nextBoolean() ? DASH : CLAP; }
    }

    // ================================================================== 2 : le marteau part et revient (un aimant peut le retenir)
    static final double REACH = 19;

    Vec3 flying(double age) { // age 0..28 : aller, retour
        return from.add(UraniumBosses.dir(lockYaw).scale(1.5 + flight * Math.sin(Math.PI * Mth.clamp(age / 28, 0, 1)))).add(0, 1.6 - 0.4 * Math.sin(Math.PI * age / 28), 0);
    }

    void hurl() {
        if (t < 13) face(14);
        if (t == 1) { caught = null; back = false; flown.clear(); }
        if (t == 6) UraniumBosses.sound(l, pos(), "item.trident.riptide_1", 1.6f, 0.6f);
        if (t == 11) {
            lockYaw = yaw();
            for (int i = two ? -1 : 0; i <= (two ? 1 : 0); i++) UraniumBosses.fx(l, UraniumBosses.LINE, pos(), lockYaw + i * 26, i == 0 ? REACH : 12, i == 0 ? 1.7 : 1, 8, two ? STORMY : WARN);
        }
        if (t > 11 && t < 50) b.setYRot(lockYaw);
        if (t == 18) {
            swing(0.8f);
            UraniumBosses.sound(l, pos(), "item.trident.throw", 3, 0.5f);
            shake(0.5, 6);
            from = pos();
            flight = REACH;
            for (int i = 0; i < 3; i++) if ((mallet[i] = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED)) != null) { place(flying(0), 0, i, 0); l.addFreshEntity(mallet[i]); }
            if (two) for (int i = -1; i <= 1; i += 2) for (int k = 1; k <= 4; k++) strike(from.add(UraniumBosses.dir(lockYaw + i * 26).scale(k * 3)), 1.5, 4 + k * 3, DMG_BOLT * 0.8f);
        }
        if (t < 19 || t > 46) return;
        double age = t - 18;
        if (caught == null) {
            Vec3 p = flying(age), q = flying(age - 1);
            if (!back && age <= 14) {
                HitResult h = l.clip(new ClipContext(q, p.add(UraniumBosses.dir(lockYaw).scale(0.6)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, b));
                if (h.getType() != HitResult.Type.MISS) {
                    back = true;
                    Vec3 at = h.getLocation().subtract(UraniumBosses.dir(lockYaw).scale(0.5));
                    if (magnet(h.getLocation())) {
                        caught = at;
                        for (int i = 0; i < 3; i++) if (mallet[i] != null) place(at, 0, i, 2);
                        UraniumBosses.sound(l, at, "block.anvil.land", 3, 0.6f);
                        UraniumBosses.sound(l, at, "block.beacon.activate", 3, 1.6f);
                        UraniumBosses.fx(l, UraniumBosses.RAYS, at, 3, 0, 0, 24, GOLD);
                        UraniumBosses.fx(l, UraniumBosses.RING, floor(at), 0.5, 5, 1.2, 10, GOLD);
                        return;
                    }
                    flight = Math.max(2, at.distanceTo(from.add(0, 1.2, 0)) - 1.5); // un mur : il rebondit et rentre
                    UraniumBosses.sound(l, at, "block.anvil.land", 2, 0.9f);
                    UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, at, 16, 0.3, 0.4);
                }
            }
            if (age == 14) flown.clear(); // il peut toucher a l'aller et au retour
            for (int i = 0; i < 3; i++) if (mallet[i] != null) place(p, age * 0.75, i, 1);
            if ((int) age % 4 == 0) UraniumBosses.sound(l, p, "item.trident.riptide_1", 0.9f, 1.5f);
            if ((int) age % 3 == 0) UraniumBosses.bolt(l, p, UraniumBosses.local(pos(), yaw(), 1.6, 1, 3.2), 4, color());
            UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, p, 3, 0.3, 0.1);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, q).inflate(1.15))) {
                if (!UraniumBosses.valid(e) || !flown.add(e)) continue;
                Vec3 d = UraniumBosses.dir(lockYaw).scale(age < 14 ? 0.9 : -0.7);
                if (UraniumBosses.hurt(l, b, e, DMG_THROW, new Vec3(d.x, 0.4, d.z), 6)) UraniumBosses.sound(l, e.position(), "block.anvil.land", 1, 1.1f);
            }
        } else { // l'aimant tient bon : il tire de toutes ses forces
            if (t % 3 == 0) UraniumBosses.bolt(l, caught, UraniumBosses.local(pos(), yaw(), 1.6, 1, 3.2), 4, GOLD);
            if (t % 6 == 0) { UraniumBosses.sound(l, caught, "block.chain.break", 2, 0.6f); shake(0.25, 5); }
        }
        if (t == 46) {
            clearMallet();
            UraniumBosses.sound(l, pos(), "item.trident.return", 3, 0.6f);
            UraniumBosses.fx(l, UraniumBosses.RAYS, UraniumBosses.local(pos(), yaw(), 1.6, 1, 3.2), 2, 0, 0, 8, color());
            if (caught != null) { // il le recoit en pleine tete
                caught = null;
                UraniumBosses.bolt(l, UraniumBosses.local(pos(), yaw(), 6, 0, 2), pos().add(0, 3.4, 0), 8, GOLD);
                UraniumBosses.sound(l, pos(), "block.anvil.land", 3, 0.8f);
                breakPosture();
            }
        }
    }

    /** Les quatre aimants du tore ; ailleurs que dans la salle, n'importe quel bloc fait l'affaire. */
    boolean magnet(Vec3 h) {
        if (!UraniumArenas.in(l)) return true;
        Vec3 c = UraniumArenas.nearest(pos());
        return h.subtract(c).horizontalDistance() < 21;
    }

    void place(Vec3 p, double turn, int i, int interp) {
        double yaw = Math.toRadians(-lockYaw);
        Vec3 along = UraniumBosses.dir(lockYaw).scale(Math.cos(turn)).add(0, -Math.sin(turn), 0); // direction du manche
        UraniumBosses.slide = interp;
        UraniumBosses.middle = true;
        if (i == 0) UraniumBosses.display(l, mallet[i], p, Blocks.POLISHED_DEEPSLATE.defaultBlockState(), 0.8, 1.35, 0.8, 0, yaw, turn, interp, true);
        else if (i == 1) UraniumBosses.display(l, mallet[i], p, Blocks.WAXED_COPPER_BLOCK.defaultBlockState(), 0.88, 0.45, 0.88, 0, yaw, turn, interp, true);
        else UraniumBosses.display(l, mallet[i], p.subtract(along.scale(1.0)), Blocks.DARK_OAK_PLANKS.defaultBlockState(), 0.16, 0.16, 1.7, 0, yaw, turn, interp, true);
        UraniumBosses.middle = false;
        UraniumBosses.slide = 0;
    }

    // ================================================================== 3 : saut foudroyant
    void leap() {
        if (t < 11) face(16);
        if (t == 11) { UraniumBosses.sound(l, pos(), "entity.breeze.jump", 3, 0.4f); from = pos(); }
        if (t == 12) {
            from = pos();
            aim();
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 0.5, 5, 1, 8, color());
            UraniumBosses.rocks(l, pos(), 2, 8, 8, rnd);
            b.setNoGravity(true);
        }
        if (t >= 12 && t < 31) {
            if (t < 21) aim();
            if (t == 21) UraniumBosses.fx(l, UraniumBosses.CIRCLE, to, 4.6, 0, 0, 10, two ? STORMY : WARN);
            face(20);
            double k = (t - 11) / 20.0, y = Math.sin(Math.PI * k) * 6.5;
            Vec3 want = new Vec3(Mth.lerp(k, from.x, to.x), Mth.lerp(k, from.y, to.y) + y, Mth.lerp(k, from.z, to.z));
            b.setDeltaMovement(want.subtract(pos()));
            b.fallDistance = 0;
        }
        if (t == 31) {
            b.setNoGravity(false);
            b.setDeltaMovement(0, -0.6, 0);
            b.fallDistance = 0;
            Vec3 c = floor(pos());
            window(1);
            area(c, 4.6, 3, DMG_LEAP, 0.9, 0.6, 6);
            for (int i = 0; i < 3; i++) sky(c, roof(c), i == 0 ? PALE : color());
            thunder(c, 1);
            shock(c, 3, two ? 17 : 12, 0.62, DMG_RING, color());
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 1.8, 12, 0, 14, color());
            UraniumBosses.rocks(l, c, 3.8, 14, 16, rnd);
            crash(c, 1.3);
            if (two) UraniumBosses.later(10, () -> { if (b.isAlive() && atk != STAGGER && atk != DEATH) shock(c, 2, 17, 0.62, DMG_RING, PALE); });
        }
    }

    void aim() {
        if (target == null) { to = from; return; }
        Vec3 g = target.position().add(target.getDeltaMovement().multiply(5, 0, 5)).subtract(from).multiply(1, 0, 1);
        double d = g.length();
        Vec3 p = d < 0.1 ? from : from.add(g.scale(Math.min(18, Math.max(0.5, d - 1)) / d));
        to = new Vec3(p.x, UraniumBosses.ground(l, p.x, target.getY(), p.z), p.z);
    }

    // ================================================================== 4 : la foudre suit les joueurs
    void bolts() {
        if (t < 14) face(12);
        if (t == 12) {
            Vec3 top = UraniumBosses.local(pos(), yaw(), 0.2, 1.2, 6.4);
            UraniumBosses.bolt(l, top.add(0, Math.max(3, roof(pos()) - 6), 0), top, 10, PALE);
            UraniumBosses.fx(l, UraniumBosses.RAYS, top, 3, 0, 0, 44, color());
            UraniumBosses.sound(l, pos(), "item.trident.thunder", 3, 0.9f);
        }
        if (t >= 14 && t <= 54 && (t - 14) % (two ? 6 : 8) == 0) {
            for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.distanceToSqr(b) < 40 * 40) strike(p.position().add(p.getDeltaMovement().multiply(9, 0, 9)), 2.1, 17, DMG_BOLT);
            int n = two ? 3 : 1;
            for (int i = 0; i < n; i++) strike(pos().add(UraniumBosses.dir(rnd.nextInt(360)).scale(4 + rnd.nextDouble() * 12)), 2.1, 17, DMG_BOLT);
        }
    }

    // ================================================================== 5 : paratonnerres (des arcs les relient, il faut lire les lignes)
    void conductors() {
        if (t < 13) face(12);
        if (t == 1) rodsCd = 460;
        if (t == 13) swing(0.6f);
        if (t == 16) {
            Vec3 c = floor(pos());
            window(1);
            area(floor(UraniumBosses.local(pos(), yaw(), 2.6, 0.6, 0)), 3, 3, DMG_SLAM, 0.8, 0.4, 6);
            crash(c, 0.9);
            UraniumBosses.fx(l, UraniumBosses.RING, c, 1, 11, 1, 10, color());
            clearRods();
            rodsAt = target == null ? c : floor(c.add(target.position()).scale(0.5));
            double a0 = rnd.nextDouble() * 360;
            for (int i = 0; i < 6; i++) {
                Vec3 p = floor(rodsAt.add(UraniumBosses.dir((float) (a0 + i * 60)).scale(9.5)));
                rods.add(p);
                pole(p, Blocks.WAXED_COPPER_BLOCK, 0.34, 2.6, 0);
                pole(p, Blocks.WAXED_CUT_COPPER, 0.7, 0.35, 0);
                pole(p, two ? Blocks.SEA_LANTERN : Blocks.VERDANT_FROGLIGHT, 0.5, 0.5, 2.6);
                UraniumBosses.fx(l, UraniumBosses.PILLAR, p, 0.5, 6, 0, 10, color());
                UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, UraniumBosses.floor(l, p)), p.add(0, 0.2, 0), 10, 0.3, 0.1);
            }
        }
        if (rods.size() < 6) return;
        int rounds = two ? 4 : 3, gap = two ? 17 : 22;
        for (int i = 0; i < rounds; i++) {
            int at = 26 + i * gap, figure = (i + b.tickCount / 600) % 3; // hexagone, etoile, diagonales
            if (t == at) for (int k = 0; k < (figure == 2 ? 3 : 6); k++) {
                Vec3 p = rods.get(k), q = rods.get((k + figure + 1) % 6), d = q.subtract(p);
                UraniumBosses.fx(l, UraniumBosses.LINE, p, Math.toDegrees(Math.atan2(-d.x, d.z)), d.horizontalDistance(), 0.75, 14, two ? STORMY : WARN);
                UraniumBosses.sound(l, p, "block.respawn_anchor.charge", 1, 1.6f);
            }
            if (t == at + 14) {
                window(10 + i);
                for (int k = 0; k < (figure == 2 ? 3 : 6); k++) {
                    Vec3 p = rods.get(k), q = rods.get((k + figure + 1) % 6);
                    UraniumBosses.bolt(l, p.add(0, 2.8, 0), q.add(0, 2.8, 0), 9, PALE);
                    UraniumBosses.bolt(l, p.add(0, 1.0, 0), q.add(0, 1.0, 0), 9, color());
                    arc(p, q);
                }
                thunder(rodsAt, 0.8f);
                shake(0.6, 7);
            }
        }
        if (t == 98) { UraniumBosses.sound(l, pos(), "block.beacon.deactivate", 2, 1.2f); clearRods(); }
    }

    void pole(Vec3 p, net.minecraft.world.level.block.Block k, double w, double h, double y) {
        Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
        if (e == null) return;
        UraniumBosses.display(l, e, p, k.defaultBlockState(), w, h, w, y - 4, 0, 0, 0, true);
        l.addFreshEntity(e);
        poles.add(e);
        UraniumBosses.later(2, () -> { if (!e.isRemoved()) UraniumBosses.display(l, e, p, k.defaultBlockState(), w, h, w, y, 0, 0, 4, true); });
    }

    void arc(Vec3 p, Vec3 q) {
        Vec3 d = q.subtract(p).multiply(1, 0, 1);
        double len = d.length();
        d = d.scale(1 / Math.max(0.1, len));
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, q).inflate(1.5, 3, 1.5))) {
            if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
            Vec3 v = e.position().subtract(p);
            double k = v.x * d.x + v.z * d.z, s = Math.abs(v.x * d.z - v.z * d.x);
            if (k < -0.3 || k > len + 0.3 || s > 0.75) continue;
            hit.add(e);
            UraniumBosses.hurt(l, b, e, DMG_ARC, new Vec3(0, 0.35, 0), 5);
        }
    }

    // ================================================================== 6 : tourbillon
    void spin() {
        if (t < 11) face(14);
        if (t == 8) UraniumBosses.fx(l, UraniumBosses.CIRCLE, floor(pos()), 5.2, 0, 0, 8, two ? STORMY : WARN);
        if (t >= 14 && t <= 50) {
            window((t - 14) / 9);
            face(4);
            step(dist() > 2.5 ? 0.34 : 0.1);
            hammer(DMG_SPIN, 1.2, 0.3);
            if ((t - 14) % 7 == 0) { swing(0.8f); shake(0.3, 5); }
            if ((t - 14) % 9 == 4) strike(pos().add(UraniumBosses.dir(rnd.nextInt(360)).scale(5 + rnd.nextDouble() * 4)), 1.7, 14, DMG_BOLT);
        }
    }

    // ================================================================== 7 : l'orage (le sol se charge : sauter quand il frappe)
    void storm() {
        if (t < 14) face(10);
        if (t == 4) UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 22, 0, 0, 74, STORMY);
        if (t == 14) {
            UraniumBosses.fx(l, UraniumBosses.IMPLODE, UraniumBosses.local(pos(), yaw(), 0.2, 1.2, 6), 12, 0, 0, 30, PALE);
            UraniumBosses.fx(l, UraniumBosses.LIFT, floor(pos()), 24, 1, 0, 120, STORMY);
            UraniumBosses.sound(l, pos(), "block.beacon.power_select", 4, 0.5f);
        }
        if (t < 132 && t % 5 == 0 && t > 14) { Vec3 p = floor(pos().add(UraniumBosses.dir(rnd.nextInt(360)).scale(6 + rnd.nextDouble() * 14))); UraniumBosses.bolt(l, p.add(0, roof(p), 0), p.add(0, roof(p) - 5, 0), 5, STORMY); }
        for (int i = 0; i < 5; i++) {
            int at = 50 + i * 18;
            if (t == at - 16) { // l'anneau se referme sur lui : quand il arrive, il faut etre en l'air
                UraniumBosses.fx(l, UraniumBosses.RING, floor(pos()), 24, 1, 0.8, 16, STORMY);
                UraniumBosses.sound(l, pos(), "block.note_block.basedrum", 4, 0.6f + i * 0.08f);
            }
            if (t == at - 5) UraniumBosses.sound(l, pos(), "block.note_block.bell", 4, 1.2f + i * 0.08f);
            if (t != at) continue;
            Vec3 c = floor(pos());
            window(20 + i);
            crash(floor(UraniumBosses.local(pos(), yaw(), 3.6, 0, 0)), 1.1);
            thunder(c, 1);
            UraniumBosses.fx(l, UraniumBosses.RING, c, 1, 26, 0.5, 7, PALE);
            UraniumBosses.fx(l, UraniumBosses.FLASH, c, 0.22, 0, 0, 5, 0xBFE4FF);
            for (int k = 0; k < 9; k++) { // le sol crepite partout
                Vec3 p = floor(c.add(UraniumBosses.dir(k * 40 + rnd.nextInt(30)).scale(5 + rnd.nextDouble() * 13))), q = floor(p.add(UraniumBosses.dir(rnd.nextInt(360)).scale(5)));
                UraniumBosses.bolt(l, p.add(0, 0.25, 0), q.add(0, 0.25, 0), 8, k % 3 == 0 ? PALE : STORMY);
            }
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(26, 8, 26))) {
                if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
                if (e.getY() - UraniumBosses.ground(l, e.getX(), e.getY(), e.getZ()) > 0.3) continue; // en l'air : evite
                hit.add(e);
                if (UraniumBosses.hurt(l, b, e, DMG_STORM, new Vec3(0, 0.45, 0), 8)) UraniumBosses.bolt(l, e.position().add(0, 6, 0), e.position(), 7, STORMY);
            }
        }
        if (t > 132 && t < 156 && t % 5 == 0) UraniumBosses.parts(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, pos().add(0, 3, 0), 3, 0.6, 0.02);
    }

    // ================================================================== 8 : claque de tonnerre
    void clap() {
        if (t < 11) face(14);
        if (t == 6) UraniumBosses.fx(l, UraniumBosses.SECTOR, floor(pos()), yaw(), 62, two ? 9.5 : 8, 9, two ? STORMY : WARN);
        if (t == 6) lockYaw = yaw();
        if (t > 6 && t < 20) b.setYRot(lockYaw);
        if (t == 15) {
            double r = two ? 9.5 : 8;
            Vec3 c = floor(pos()), f = UraniumBosses.dir(lockYaw), k = UraniumBosses.local(pos(), lockYaw, 1.8, 0, 3);
            window(1);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r + 1, 4, r + 1))) {
                if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
                Vec3 v = e.position().subtract(c).multiply(1, 0, 1);
                double len = v.length();
                if (len > r + 0.3 || len > 0.8 && v.dot(f) / len < Math.cos(Math.toRadians(62))) continue;
                hit.add(e);
                UraniumBosses.hurt(l, b, e, DMG_CLAP, new Vec3(f.x * 1.5, 0.5, f.z * 1.5), 6);
            }
            for (int i = -3; i <= 3; i++) UraniumBosses.bolt(l, k, floor(c.add(UraniumBosses.dir(lockYaw + i * 18).scale(r * (0.75 + rnd.nextDouble() * 0.25)))).add(0, 0.4, 0), 8, i % 2 == 0 ? PALE : color());
            UraniumBosses.fx(l, UraniumBosses.SPHERE, k, 0.4, 3.4, 0, 8, PALE);
            thunder(k, 1.1f);
            UraniumBosses.sound(l, k, "block.anvil.land", 2.5f, 0.7f);
            shake(0.9, 10);
        }
    }

    // ================================================================== 9 : il devient eclair
    void dash() {
        if (t < 5) face(20);
        if (t == 1) UraniumBosses.sound(l, pos(), "item.trident.riptide_2", 2, 1.2f);
        if (t == 5 && target != null) {
            Vec3 old = pos(), look = UraniumBosses.dir(target.getYRot());
            for (double[] k : new double[][]{{-3.6, 0}, {-2.6, 2.8}, {-2.6, -2.8}, {0, 3.8}, {0, -3.8}, {3.8, 0}}) {
                Vec3 q = floor(target.position().add(look.x * k[0] - look.z * k[1], 0, look.z * k[0] + look.x * k[1]));
                if (Math.abs(q.y - target.getY()) > 2.5 || !l.noCollision(b, b.getBoundingBox().move(q.subtract(old)).deflate(0.1).move(0, 0.1, 0))) continue;
                b.teleportTo(q.x, q.y, q.z);
                b.setDeltaMovement(Vec3.ZERO);
                b.fallDistance = 0;
                break;
            }
            face(360);
            for (int i = 0; i < 3; i++) UraniumBosses.bolt(l, old.add(0, 1 + i, 0), pos().add(0, 1 + i, 0), 9, i == 1 ? PALE : color());
            sky(floor(pos()), roof(pos()), color());
            UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2.6, 0), 3, 0, 0, 9, PALE);
            thunder(pos(), 0.7f);
            shake(0.4, 6);
        }
        if (t == 13) { end(3); chain = pick(COMBO, 5, CLAP, 3, SPIN, two ? 2 : 0); }
    }

    // ================================================================== 10 : phase 2, la foudre tombe sur le marteau
    void phaseTwo() {
        speak(6, 24, 1, true);
        if (t == 1) {
            poise = 0;
            waves.clear();
            clear();
            UraniumBosses.sound(l, pos(), "entity.wither.hurt", 3, 0.5f);
        }
        if (t == 14) UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 2.6, 0), 12, 0, 0, 32, STORMY);
        if (t >= 16 && t < 46 && t % 5 == 0) {
            Vec3 p = floor(pos().add(UraniumBosses.dir(rnd.nextInt(360)).scale(4 + rnd.nextDouble() * 5)));
            sky(p, roof(p), t % 2 == 0 ? STORMY : PALE);
            thunder(p, 0.4f);
            shake(0.15 + t / 120.0, 5);
        }
        if (t == 47) {
            UraniumBosses.data(b, 1, 2);
            two = true;
            Vec3 top = UraniumBosses.local(pos(), yaw(), 0.2, 1.2, 6.4);
            for (int i = 0; i < 5; i++) UraniumBosses.bolt(l, top.add(rnd.nextDouble() * 10 - 5, Math.max(4, roof(pos()) - 5), rnd.nextDouble() * 10 - 5), top, 20, i % 2 == 0 ? PALE : STORMY);
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 6, 0, 0, 80, STORMY);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.75, 0, 0, 14, 0xD8F0FF);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 2.6, 0), 1, 9, 0, 14, STORMY);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, pos(), 2.4, 44, 0, 40, STORMY);
            UraniumBosses.fx(l, UraniumBosses.RAYS, top, 9, 0, 0, 44, PALE);
            shock(pos(), 2, 20, 0.8, 6, STORMY);
            UraniumBosses.rocks(l, pos(), 4.5, 18, 22, rnd);
            thunder(pos(), 1.5f);
            UraniumBosses.sound(l, pos(), "item.trident.thunder", 5, 0.6f);
            UraniumBosses.sound(l, pos(), "entity.warden.roar", 4, 0.7f);
            shake(1.8, 40);
            window(1);
            area(pos(), 7, 4, 5, 1.6, 0.6, 10);
            stormCd = 200;
        }
        if (t > 47 && t < 78 && t % 8 == 0) { Vec3 p = floor(pos().add(UraniumBosses.dir(rnd.nextInt(360)).scale(3 + rnd.nextDouble() * 5))); sky(p, roof(p), STORMY); }
    }

    // ================================================================== 13 : mort
    @Override void finish() {
        speak(2, 12, 1, true);
        if (t == 1) {
            waves.clear();
            clear();
            b.setHealth(1);
            UraniumBosses.sound(l, pos(), "entity.wither.death", 3, 0.7f);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.5, 0, 0, 10, PALE);
        }
        if (t == 14) { UraniumBosses.sound(l, pos(), "block.anvil.land", 3, 0.5f); shake(0.7, 8); }
        if (t > 18 && t < 84 && t % 9 == 0) { // la charge le quitte : les eclairs repartent vers le ciel
            Vec3 p = pos().add(rnd.nextDouble() * 1.6 - 0.8, 3 + rnd.nextDouble() * 1.6, rnd.nextDouble() * 1.6 - 0.8);
            UraniumBosses.bolt(l, p, p.add(rnd.nextDouble() * 6 - 3, roof(pos()) - 4, rnd.nextDouble() * 6 - 3), 9, t % 2 == 0 ? THORIUM : STORMY);
            UraniumBosses.sound(l, pos(), "entity.lightning_bolt.impact", 1.4f, 0.6f + t / 120f);
        }
        if (t == 56) UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2.4, 0), 7, 0, 0, 62, STORMY);
        if (t == 86) {
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 7, 0, 0, 110, GOLD);
            UraniumBosses.sound(l, pos(), "item.mace.smash_ground_heavy", 3, 0.5f);
            shake(0.6, 10);
        }
        if (t >= 126) { // il finit sa phrase
            for (int i = 0; i < 6; i++) UraniumBosses.bolt(l, pos().add(0, 1.6, 0), pos().add(UraniumBosses.dir(i * 60).scale(9)).add(0, 9 + rnd.nextDouble() * 5, 0), 16, i % 2 == 0 ? PALE : STORMY);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 1.8, 0), 0.5, 11, 0, 18, STORMY);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 1.8, 0), 0.3, 7, 0, 20, THORIUM);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 24, 2, 24, THORIUM);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, pos(), 2.5, 60, 0, 50, STORMY);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.7, 0, 0, 20, PALE);
            UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, pos().add(0, 2, 0), 160, 0.9, 1.2);
            thunder(pos(), 1.5f);
            UraniumBosses.sound(l, pos(), "ui.toast.challenge_complete", 3, 0.8f);
            shake(1.8, 26);
            int n = 0;
            for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < UraniumBosses.PLAYER_RANGE * UraniumBosses.PLAYER_RANGE && !p.isSpectator()) n++;
            for (int i = 0; i < Math.max(1, n); i++) loot(HAMMER, 1);
            loot("enricheduranium", 4);
            ExperienceOrb.award(l, pos().add(0, 1, 0), 450);
            dieNow();
        }
    }

    // ================================================================== recompense : le marteau de Donar (clic droit : la foudre tombe la ou on regarde)
    @SubscribeEvent
    public static void onUseItem(PlayerInteractEvent.RightClickItem e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !UraniumBosses.holds(e.getItemStack(), HAMMER)) return;
        Player p = e.getEntity();
        if (p.getCooldowns().isOnCooldown(e.getItemStack())) return;
        p.getCooldowns().addCooldown(e.getItemStack(), 100);
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        e.getItemStack().hurtAndBreak(3, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        Vec3 eye = p.getEyePosition(), far = eye.add(p.getLookAngle().scale(26));
        HitResult h = l.clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 end = h.getLocation(), at = end;
        double best = 99;
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, new AABB(eye, end).inflate(1.2))) { // la creature visee d'abord
            if (x instanceof Player || !x.isAlive() || x.getBoundingBox().inflate(0.6).clip(eye, end).isEmpty() || x.distanceTo(p) >= best) continue;
            best = x.distanceTo(p);
            at = x.position();
        }
        Vec3 c = new Vec3(at.x, UraniumBosses.ground(l, at.x, at.y, at.z), at.z);
        HitResult up = l.clip(new ClipContext(c.add(0, 1, 0), c.add(0, 26, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 top = up.getLocation();
        UraniumBosses.bolt(l, top.add(1.5, 0, 0), c, 9, STORMY);
        UraniumBosses.bolt(l, top, c, 9, PALE);
        UraniumBosses.fx(l, UraniumBosses.RING, c, 0.5, 4, 1, 8, STORMY);
        UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 0.9, 10, 0, 9, STORMY);
        UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.5, 0, 0, 8, 0);
        UraniumBosses.sound(l, c, "entity.lightning_bolt.thunder", 1.5f, 1.1f);
        UraniumBosses.sound(l, c, "entity.lightning_bolt.impact", 1.5f, 0.9f);
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(3.4, 3, 3.4))) {
            if (x instanceof Player || !x.isAlive() || x instanceof net.minecraft.world.entity.TamableAnimal a && a.isTame()) continue;
            Vec3 k = x.position().subtract(c).multiply(1, 0, 1).normalize().scale(0.4);
            UraniumBosses.hurt(l, p, x, 9, new Vec3(k.x, 0.4, k.z), 0);
        }
    }
}
