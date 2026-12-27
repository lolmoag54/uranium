package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import net.mcreator.uranium.entity.DemonCoreEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Rufus, the Demon Core : boss final (element MCreator DemonCore). Code personnalise verrouille.
 *
 * Vraie histoire : « Rufus » est le surnom du noyau de plutonium de 1945, rebaptise « demon core » apres deux accidents mortels.
 * Louis Slotin tenait les deux demi-spheres ecartees avec un tournevis ; il a glisse. D'ou le tournevis plante dans la poitrine.
 *
 * Trois phases (donnee « phase » : 0 = statue endormie, 1 bleu, 2 violet des 66 % de vie, 3 rouge des 33 %).
 * Attaques (donnee « attack » = numero ci-dessous, une animation MCreator par numero).
 * Test en jeu : /data merge entity @e[type=uranium:demon_core,limit=1] {Dataattack:6}   et   {Dataphase:3}
 *
 * Reglages : DMG_*, HP dans l'element MCreator, CD_* (delai des grandes attaques, en ticks).
 */
final class UraniumRufus extends UraniumBosses.Fight {
    static final int COMBO = 1, STOMP = 2, LEAP = 3, GUARD = 4, COUNTER = 5, BEAM = 6, METEORS = 7, BRICKS = 8, LANCE = 9, IMPALE = 10, COLLAPSE = 11, GRAVITY = 12, SHADOWS = 13, NOVA = 14, CROSS = 15, BLINK = 16,
            PHASE_TWO = 17, PHASE_THREE = 18, STAGGER = 19, INTRO = 20, DEATH = 21, DORMANT = 22;
    static final int BLUE = 0x5AD0FF, VIOLET = 0xB45CFF, CRIMSON = 0xFF2A3C, WHITE = 0xF4FBFF;
    static final float DMG_FIST = 18, DMG_HAMMER = 24, DMG_STOMP = 16, DMG_LEAP = 28, DMG_COUNTER = 24, DMG_BEAM = 13, DMG_METEOR = 18, DMG_BRICK = 12, DMG_LANCE = 20, DMG_THRUST = 26, DMG_WALL = 9, DMG_SLAM = 22, DMG_RING = 10, DMG_CROSS = 14, DMG_BLINK = 20, DMG_NOVA = 400;
    static final int CD_TERRAIN = 420, CD_SHADOWS = 760, CD_NOVA = 1300, CD_CROSS = 700;
    static final double CORE_H = 5.4;

    /** Attaque choisie pendant la marche : il s'arrete d'abord (sinon les jambes sautent d'une pose a l'autre). */
    int next, brake;
    int terrainCd = 200, shadowCd = 160, novaCd = 260, crossCd = 420, guardCd = 160, chain, chainLeft, shade, stuck, players = 1, lastTerrain;
    boolean arena, shadowsAlt;
    Vec3 home;
    final List<Rotor> rotors = new ArrayList<>();
    final List<Brick> bricks = new ArrayList<>();
    final Map<Entity, Integer> burn = new HashMap<>();
    final Set<Integer> fallen = new HashSet<>();
    final List<Vec3> anchors = new ArrayList<>();

    UraniumRufus(Mob m) { super(m); }

    /** Coups portes : par tick, deux points (avant, droite, haut en centiemes de bloc). COMBO : poing droit et poing gauche ; les autres : main et pointe du tournevis. */
    static final class Tab {
        static final short[] COMBO = { 92, 281, 205, 118, -278, 206, 86, 285, 205, 127, -287, 213, 77, 291, 204, 150, -277, 227, 58, 291, 219, 181, -262, 250, 37, 300, 243, 215, -241, 285, 13, 315, 268, 240, -231, 322, -18, 335, 301, 255, -203, 357, -42, 353, 336, 270, -189, 388, -65, 371, 374, 281, -167, 413, -89, 381, 409, 287, -143, 429, -114, 387, 425, 286, -122, 428, -128, 384, 434, 289, -107, 420, -117, 367, 431, 277, -112, 400, -37, 337, 417, 245, -162, 373, 96, 278, 385, 204, -222, 344, 249, 201, 340, 174, -271, 322, 489, 97, 295, 85, -344, 305, 745, -112, 250, -42, -358, 319, 793, -173, 217, -70, -352, 326, 781, -123, 246, -70, -359, 339, 783, -101, 228, -90, -355, 348, 696, -49, 254, -86, -358, 366, 534, 23, 320, -75, -363, 389, 379, 93, 378, -79, -363, 412, 270, 124, 411, -79, -361, 416, 234, 122, 423, -10, -325, 409, 193, 123, 445, 120, -253, 396, 140, 164, 418, 299, -172, 386, 83, 213, 376, 550, -79, 335, 37, 301, 329, 830, 76, 241, 30, 376, 325, 884, 152, 209, -8, 405, 388, 867, 120, 243, -49, 458, 477, 867, 117, 251, -56, 494, 638, 822, 43, 292, -29, 457, 839, 735, -39, 436, 17, 347, 995, 592, -118, 654, 54, 223, 1059, 373, -151, 877, 75, 162, 1052, 177, -138, 1021, 63, 142, 1035, 52, -132, 1048, 17, 127, 1029, -7, -139, 1041, 2, 112, 1028, -21, -128, 1036, 83, 88, 1022, 73, -95, 1027, 209, 35, 925, 231, -3, 891, 398, 33, 719, 411, 25, 638, 594, 73, 433, 586, -26, 334, 763, 104, 157, 744, -112, 84, 764, 105, 70, 750, -112, 48, 732, 112, 94, 730, -112, 92, 748, 113, 61, 745, -112, 59, 735, 116, 89, 731, -113, 88, 741, 118, 76, 737, -113, 75, 734, 122, 78, 726, -113, 74, 728, 125, 80, 725, -108, 85, 724, 127, 80, 722, -104, 90, 726, 136, 90, 719, -107, 97, 681, 145, 103, 682, -111, 114, 574, 164, 111, 590, -119, 133, 457, 181, 125, 482, -137, 153, 360, 204, 129, 398, -174, 151, 306, 220, 132, 338, -206, 150, 276, 240, 136, 308, -221, 158, 253, 237, 146, 274, -237, 164, 221, 242, 153, 239, -248, 170, 192, 251, 159, 206, -256, 177, 163, 262, 171, 180, -262, 183, 129, 274, 183, 154, -265, 191, 114, 277, 193, 138, -270, 198, 101, 279, 200, 126, -275, 203, 92, 281, 205, 118, -278, 206 };
        static final short[] LANCE = { 92, 281, 205, -400, 533, -11, 84, 288, 207, -408, 542, -7, 73, 298, 209, -413, 570, 4, 56, 310, 216, -420, 621, 43, 50, 322, 238, -393, 688, 88, 36, 345, 263, -378, 759, 168, 18, 364, 294, -368, 813, 241, -6, 378, 319, -369, 848, 308, -24, 385, 341, -357, 877, 363, -39, 389, 351, -345, 896, 401, -54, 390, 354, -347, 903, 412, -70, 392, 356, -386, 893, 401, -85, 397, 358, -442, 870, 386, -98, 400, 353, -493, 843, 368, -105, 400, 344, -514, 831, 356, -107, 367, 323, -261, 941, 313, -146, 340, 279, 434, 449, 211, -106, 388, 244, 481, 325, 177, -37, 358, 208, 537, 216, 151, 56, 246, 179, 585, -20, 131, 162, 65, 181, 600, -333, 131, 210, -180, 229, 440, -727, 198, 214, -234, 240, 383, -803, 208, 201, -232, 241, 311, -815, 219, 170, -231, 270, 180, -825, 267, 146, -232, 279, 89, -823, 291, 129, -229, 294, -18, -804, 322, 115, -227, 305, -89, -783, 346, 111, -223, 307, -103, -776, 342, 124, -211, 287, -141, -741, 327, 147, -191, 258, -156, -700, 305, 158, -191, 255, 425, -722, 258, 231, -136, 214, 817, -212, 160, 252, -20, 183, 843, -45, 127, 256, 119, 159, 840, 207, 96, 233, 246, 157, 769, 492, 87, 212, 309, 177, 636, 718, 100, 209, 358, 224, 493, 878, 177, 200, 351, 233, 509, 857, 191, 173, 347, 245, 519, 828, 203, 123, 339, 263, 541, 760, 241, 48, 348, 277, 525, 701, 250, -12, 354, 305, 517, 624, 290, -73, 366, 329, 488, 559, 312, -125, 370, 357, 459, 479, 347, -169, 370, 378, 423, 415, 380, -204, 372, 391, 390, 394, 387, -229, 370, 396, 364, 394, 397, -238, 376, 394, 356, 389, 392, -188, 404, 385, 405, 404, 382, -37, 422, 373, 556, 396, 364, 230, 346, 354, 822, 329, 311, 517, 26, 348, 1107, 7, 279, 519, 49, 342, 1110, 42, 285, 522, 14, 357, 1111, -7, 290, 519, 36, 341, 1108, 18, 271, 513, 13, 357, 1102, -24, 289, 514, 30, 346, 1103, 8, 277, 513, 23, 344, 1100, -3, 259, 512, 29, 341, 1099, 7, 255, 512, 37, 338, 1100, 19, 259, 510, 39, 339, 1099, 22, 264, 506, 42, 342, 1096, 30, 270, 493, 53, 341, 1083, 60, 270, 468, 77, 334, 1056, 120, 264, 437, 114, 323, 1018, 220, 260, 394, 150, 311, 962, 313, 249, 349, 199, 300, 899, 416, 245, 296, 242, 289, 814, 528, 236, 248, 269, 278, 728, 616, 234, 210, 281, 267, 665, 659, 216, 186, 280, 256, 635, 664, 204, 172, 277, 248, 543, 737, 187, 157, 288, 241, 353, 842, 161, 152, 276, 229, 188, 855, 103, 133, 281, 218, 92, 859, 93, 122, 275, 208, 16, 841, 63, 118, 264, 200, -101, 778, 0, 108, 271, 201, -251, 695, -10, 100, 277, 203, -350, 602, -9, 92, 281, 205, -400, 533, -11 };
        static final short[] BLINK = { 92, 281, 205, -400, 533, -11, 54, 286, 188, -444, 549, -3, -8, 288, 175, -511, 567, 26, -82, 288, 190, -583, 593, 96, -144, 287, 216, -639, 614, 185, -188, 287, 245, -670, 634, 275, -215, 289, 264, -691, 640, 312, -282, 455, 367, -730, 801, 547, -184, 456, 544, -557, 775, 878, -110, 432, 599, -456, 755, 957, -129, 433, 618, -494, 724, 985, -144, 433, 626, -516, 706, 1001, -146, 435, 627, -509, 710, 1007, -139, 431, 630, -488, 716, 1017, -144, 449, 629, -520, 706, 1011, -122, 505, 576, -500, 750, 962, -58, 547, 465, 4, 778, 1009, 88, 470, 279, 646, 425, 479, 234, 234, 132, 780, 22, 230, 356, -193, 101, 736, -644, 33, 348, -207, 127, 728, -661, 75, 349, -199, 108, 722, -656, 40, 342, -205, 117, 708, -668, 50, 344, -201, 109, 704, -668, 41, 343, -207, 123, 687, -689, 78, 343, -202, 110, 687, -683, 56, 328, -190, 118, 676, -667, 47, 330, -163, 121, 730, -597, 54, 305, -108, 159, 800, -428, 88, 293, -7, 181, 862, -158, 108, 271, 85, 204, 860, 82, 135, 236, 152, 203, 822, 214, 126, 209, 173, 202, 731, 433, 84, 183, 212, 195, 461, 718, 58, 129, 236, 189, 271, 791, 33, 115, 257, 200, -162, 740, -8, 92, 281, 205, -400, 533, -11 };
        static final short[] COUNTER = { 329, -134, 536, 216, -594, 893, 329, -93, 483, 271, -545, 865, 352, -46, 439, 330, -432, 890, 407, 64, 392, 491, -183, 926, 448, 204, 384, 642, 202, 946, 399, 401, 389, 714, 697, 797, 324, 475, 456, 627, 984, 503, 329, 467, 450, 630, 977, 493, 292, 493, 447, 578, 1012, 487, 301, 474, 446, 570, 1002, 473, 280, 480, 433, 545, 1011, 433, 276, 474, 441, 503, 1023, 444, 265, 470, 445, 462, 1030, 445, 258, 462, 443, 411, 1036, 428, 254, 452, 438, 353, 1037, 404, 250, 443, 437, 297, 1033, 386, 239, 434, 431, 233, 1023, 356, 202, 430, 428, 140, 1016, 350, 164, 416, 413, 43, 989, 314, 131, 400, 389, -36, 957, 266, 102, 381, 356, -113, 916, 210, 95, 369, 315, -162, 883, 165, 117, 366, 280, -169, 856, 105, 140, 371, 261, -175, 834, 65, 136, 368, 246, -219, 800, 47, 134, 365, 234, -260, 755, 22, 124, 355, 225, -303, 712, 16, 108, 346, 218, -347, 672, 20, 107, 325, 212, -359, 631, 4, 95, 312, 208, -385, 586, -8, 90, 301, 206, -398, 561, -9, 92, 289, 205, -398, 544, -11, 92, 281, 205, -400, 533, -11 };

        static short[] of(int a) {
            return switch (a) {
                case UraniumRufus.COMBO -> COMBO;
                case UraniumRufus.LANCE -> LANCE;
                case UraniumRufus.BLINK -> BLINK;
                case UraniumRufus.COUNTER -> COUNTER;
                default -> null;
            };
        }
    }

    static short[] trail(Entity e, int a) { return UraniumBosses.phase(e) >= 2 && a != COMBO ? Tab.of(a) : null; }

    @Override int introId() { return INTRO; }
    @Override int phaseId() { return PHASE_TWO; }
    @Override int staggerId() { return STAGGER; }
    @Override int deathId() { return DEATH; }
    @Override boolean untouchable() { return ghost() || atk == INTRO || atk == PHASE_TWO || atk == PHASE_THREE || atk == DEATH || atk == NOVA && t < 146; }
    @Override float poiseFactor() { return atk == BEAM || atk == CROSS ? 1.6f : 0.75f; }
    @Override int color() { return ghost() ? 0x7A5AA8 : UraniumFury.hue(this); }

    @Override boolean busy() { return next != 0; }
    boolean ghost() { return UraniumBosses.poise(b) < 0; }
    boolean awake() { return UraniumBosses.phase(b) > 0; }
    int phase() { return UraniumBosses.phase(b); }

    @Override int length(int a) {
        return switch (a) {
            case COMBO -> 68;
            case STOMP -> 34;
            case LEAP -> 56;
            case GUARD -> 52;
            case COUNTER -> 32;
            case BEAM -> 104;
            case METEORS -> 60;
            case BRICKS -> 64;
            case LANCE -> 80;
            case IMPALE -> 60;
            case COLLAPSE -> 58;
            case GRAVITY -> 100;
            case SHADOWS -> 52;
            case NOVA -> 190;
            case CROSS -> 152;
            case BLINK -> 36;
            case PHASE_TWO -> 140;
            case PHASE_THREE -> 160;
            case STAGGER -> 100;
            case INTRO -> 140;
            default -> 200;
        };
    }

    // ================================================================== boucle
    @Override void tick() {
        l = (ServerLevel) b.level();
        if (home == null) {
            arena = UraniumGroundZero.in(l) && Math.hypot(b.getX(), b.getZ()) < 45;
            home = arena ? UraniumGroundZero.CENTER : pos();
        }
        if (ghost()) { shadow(); return; }
        if (UraniumBosses.aspect(b)) { // forme de Ylem
            terrainCd--;
            crossCd--;
            guardCd--;
            tickRotors();
            tickBricks();
            embody();
            return;
        }
        boolean away = started ? l.getGameTime() - seenAt > 200 : phase() > 0;
        seenAt = l.getGameTime();
        if (!started) {
            started = true;
            if (away && UraniumBosses.attack(b) == DEATH) { set(DEATH); away = false; }
            else if (phase() == 0) sleep();
            else UraniumBosses.data(b, 0, 0);
        }
        if (away && atk != DEATH) { giveUp(); return; }
        findTarget();
        if (phase() == 0) {
            if (atk != DORMANT) sleep();
            t++;
            if (t % 80 == 20) UraniumBosses.sound(l, pos(), "entity.warden.heartbeat", 3, 0.5f);
            for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < 15 * 15 && UraniumBosses.valid(p)) { wake(); break; }
            return;
        }
        if (UraniumBosses.attack(b) != atk && UraniumBosses.attack(b) != 0 && atk != DEATH) start(UraniumBosses.attack(b)); // test par commande
        t++;
        sinceHit++;
        two = phase() >= 2;
        terrainCd--;
        shadowCd--;
        novaCd--;
        crossCd--;
        guardCd--;
        if (sinceHit > 100 && poise > 0) poise = Math.max(0, poise - 0.3f);
        UraniumBosses.data(b, 2, (int) poise);
        tickWaves();
        tickRotors();
        tickBricks();
        UraniumFury.tick(this);
        if (lonely > 200 && atk != DEATH) { giveUp(); return; }
        if (atk == 0) {
            float hp = b.getHealth() / b.getMaxHealth();
            if (phase() == 1 && hp <= 0.75f) { chain = 0; start(PHASE_TWO); }
            else if (phase() == 2 && hp <= 0.5f) { chain = 0; start(PHASE_THREE); }
            else if (phase() == 3 && hp <= 0.25f) { chain = 0; start(UraniumFury.R_LAST); }
            else prowl();
        } else {
            act();
            if (atk != 0 && atk != DEATH && t >= len(atk)) end(phase() == 1 ? 12 + rnd.nextInt(14) : phase() == 2 ? 8 + rnd.nextInt(11) : phase() == 3 ? 5 + rnd.nextInt(8) : 3 + rnd.nextInt(6));
        }
        hover();
        b.setYBodyRot(b.getYRot());
        b.setYHeadRot(b.getYRot());
        if (phase() >= 2 && t % 3 == 0) UraniumBosses.parts(l, UraniumBosses.dust(color(), 2.2f), pos().add(0, 5, 0), 3, 1.4, 0.01);
    }

    @Override void set(int a) {
        super.set(a);
        b.noPhysics = false;
        b.setNoGravity(arena);
    }

    @Override void start(int a) {
        if (atk == 0 && next == 0 && b.getDeltaMovement().horizontalDistance() > 0.05) { next = a; brake = 5; return; }
        next = 0;
        super.start(a);
    }

    void sleep() {
        set(DORMANT);
        next = 0;
        poise = 0;
        UraniumBosses.data(b, 2, 0);
        UraniumBosses.data(b, 1, 0);
    }

    void wake() {
        UraniumBosses.data(b, 1, 1);
        players = 0;
        for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < 90 * 90 && !p.isSpectator()) players++;
        b.setHealth(b.getMaxHealth());
        b.setPersistenceRequired();
        terrainCd = 200;
        shadowCd = 160;
        novaCd = 260;
        crossCd = 420;
        guardCd = 160;
        set(INTRO);
    }

    /** Dans l'arene, le colosse ne tombe jamais dans les trous : sa hauteur est imposee. */
    void hover() {
        if (!arena || atk == LEAP && t >= 12 && t < 32) return;
        b.setNoGravity(true);
        b.fallDistance = 0;
        Vec3 v = b.getDeltaMovement();
        b.setDeltaMovement(v.x, Mth.clamp((UraniumGroundZero.FLOOR - b.getY()) * 0.4, -0.8, 0.8), v.z);
        double r = Math.hypot(b.getX() - 0.5, b.getZ() - 0.5);
        if (r > 29) b.setDeltaMovement(b.getDeltaMovement().add(UraniumGroundZero.CENTER.subtract(pos()).multiply(1, 0, 1).normalize().scale(0.08 * (r - 29))));
    }

    @Override void giveUp() {
        clear();
        UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, CORE_H, 0), 8, 0, 0, 26, color());
        UraniumBosses.sound(l, pos(), "entity.enderman.teleport", 2, 0.4f);
        if (!arena) { b.discard(); return; }
        UraniumGroundZero.rebuild(l);
        b.setHealth(b.getMaxHealth());
        b.setYRot(0);
        b.teleportTo(home.x, home.y, home.z);
        lonely = 0;
        chain = 0;
        sleep();
    }

    void clear() {
        waves.clear();
        rotors.clear();
        for (Brick k : bricks) k.e.discard();
        bricks.clear();
        fallen.clear();
        anchors.clear();
        for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(home, home).inflate(60), x -> UraniumBosses.isBoss(x) && UraniumBosses.poise(x) < 0)) m.discard();
    }

    @Override void end(int cd) {
        super.end(cd);
        b.setNoGravity(arena);
    }

    // ================================================================== choix
    @Override void prowl() {
        if (next != 0) {
            glide(0, 0);
            if (target != null) face(6);
            if (--brake <= 0) { int a = next; next = 0; super.start(a); }
            return;
        }
        if (chain != 0 && t >= 3 && target != null) {
            int c = chain;
            if (--chainLeft <= 0) chain = 0;
            start(c);
            return;
        }
        if (target == null) { glide(0, 0); return; }
        double d = dist();
        face(phase() >= 3 ? 7 : 5);
        double sp = phase() == 1 ? 0.17 : phase() == 2 ? 0.205 : 0.24;
        Vec3 f = UraniumBosses.dir(yaw());
        if (d > 6) {
            Vec3 to = target.position().subtract(pos()).multiply(1, 0, 1).normalize(), v = f.scale(0.7).add(to.scale(0.3)).normalize().scale(sp);
            glide(v.x, v.z);
            // il ne contourne pas les monolithes : il passe au travers
            if (b.horizontalCollision && ++stuck > 12) { stuck = 0; breakNear(pos().add(f.scale(3)), 4.5); }
        } else {
            if (rnd.nextInt(40) == 0) strafe = -strafe;
            glide(-f.z * 0.07 * strafe, f.x * 0.07 * strafe);
        }
        if (--cooldown <= 0 && !UraniumFury.choose(this, d)) choose(d);
    }

    void glide(double x, double z) { b.getNavigation().stop(); b.setDeltaMovement(x, b.getDeltaMovement().y, z); }

    @Override void step(double speed) {
        if (target != null && speed > 0 && dist() < 4.6) speed = 0;
        Vec3 d = UraniumBosses.dir(yaw());
        glide(d.x * speed, d.z * speed);
    }

    @Override void choose(double d) {
        int p = phase();
        if (d > 46) { cooldown = 10; return; }
        if (p >= 3 && novaCd <= 0) { novaCd = CD_NOVA; start(NOVA); return; }
        if (p >= 3 && crossCd <= 0) { crossCd = CD_CROSS; start(CROSS); return; }
        if (p >= 2 && shadowCd <= 0) { shadowCd = CD_SHADOWS; start(SHADOWS); return; }
        if (p >= 2 && terrainCd <= 0) {
            terrainCd = CD_TERRAIN - 60 * Math.min(1, p - 2);
            int[] o = arena ? new int[]{IMPALE, COLLAPSE, GRAVITY} : new int[]{IMPALE, GRAVITY};
            int k = o[rnd.nextInt(o.length)];
            if (k == lastTerrain) k = o[(rnd.nextInt(o.length - 1) + 1 + List.of(IMPALE, COLLAPSE, GRAVITY).indexOf(k)) % o.length];
            lastTerrain = k;
            start(k);
            return;
        }
        // il punit celui qui se soigne
        if (target.isUsingItem() && target.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && d > 6) {
            start(p >= 2 ? BLINK : BRICKS);
            return;
        }
        if (guardCd <= 0 && d < 9 && sinceHit < 30) { guardCd = 420; start(GUARD); return; }
        boolean behind = Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-(target.getX() - b.getX()), target.getZ() - b.getZ())) - b.getYRot())) > 80;
        if (d < 5 && (behind || rnd.nextInt(4) == 0)) { start(STOMP); return; }
        if (d < 9) start(p == 1 ? pick(COMBO, 7, STOMP, 2, LEAP, 1, BRICKS, 1) : p == 2 ? pick(LANCE, 6, COMBO, 2, BLINK, 3, STOMP, 1, METEORS, 1) : pick(LANCE, 5, COMBO, 2, BLINK, 5, LEAP, 2, STOMP, 1));
        else if (d < 18) start(p == 1 ? pick(LEAP, 4, BRICKS, 3, BEAM, 3, METEORS, 2) : p == 2 ? pick(BLINK, 4, LEAP, 3, BEAM, 3, BRICKS, 2, METEORS, 2, LANCE, 2) : pick(BLINK, 5, LEAP, 4, BEAM, 2, METEORS, 2, BRICKS, 2));
        else start(pick(LEAP, 5, BEAM, 3, METEORS, 3, BRICKS, 3, BLINK, p >= 2 ? 4 : 0));
        int a = next != 0 ? next : atk;
        if (a == LEAP && p >= 3) { chain = LEAP; chainLeft = 2; }
        if (a == BLINK && p >= 3 && rnd.nextInt(100) < 65) { chain = BLINK; chainLeft = 1 + rnd.nextInt(2); }
    }

    // ================================================================== degats
    @Override float incoming(float amount, Entity src) {
        if (phase() == 0) { wake(); return 0; }
        if (atk == GUARD && t >= 7 && t <= 44) {
            UraniumBosses.sound(l, pos(), "block.anvil.land", 1.6f, 0.6f);
            UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, CORE_H, 0), 3, 0, 0, 8, WHITE);
            if (src instanceof LivingEntity le && UraniumBosses.valid(le)) target = le;
            start(COUNTER);
            return 0;
        }
        float eff = super.incoming(amount, src);
        if (atk == NOVA && t >= 146) eff *= 1.7f; // epuise apres la nova : c'est le moment de frapper
        return eff / (1 + 0.5f * (players - 1));
    }

    boolean inArc(Entity e, double half) {
        double a = Math.toDegrees(Math.atan2(-(e.getX() - b.getX()), e.getZ() - b.getZ()));
        return Math.abs(Mth.wrapDegrees(a - yaw())) < half;
    }

    /** Balaye les deux points de la table entre deux ticks. fists : deux boules ; sinon un segment main-pointe epais. */
    void sweep(float dmg, double thick, double push, double lift, int which) {
        short[] v = Tab.of(atk);
        Vec3 p = pos();
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(9, 2, 9))) {
            if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
            AABB bb = e.getBoundingBox().inflate(thick);
            for (int i = 0; i <= 5; i++) {
                double k = t - 1 + i / 5.0;
                Vec3 g = UraniumBosses.Blade.at(v, k, false, p, yaw()), tip = UraniumBosses.Blade.at(v, k, true, p, yaw());
                boolean in = which == 1 ? bb.contains(g) : which == 2 ? bb.contains(tip) : bb.contains(g) || bb.contains(tip) || bb.clip(g, tip).isPresent();
                if (!in) continue;
                hit.add(e);
                Vec3 d = e.position().subtract(p).multiply(1, 0, 1).normalize();
                if (UraniumBosses.hurt(l, b, e, dmg, new Vec3(d.x * push, lift, d.z * push), 20)) {
                    UraniumBosses.sound(l, e.position(), "entity.player.attack.crit", 1.3f, 0.5f);
                    UraniumBosses.fx(l, UraniumBosses.SHAKE, e.position(), 0.6, 0, 0, 7, 0);
                }
                break;
            }
        }
    }

    void swing(float pitch) {
        UraniumBosses.sound(l, pos(), "entity.player.attack.sweep", 3f, pitch);
        UraniumBosses.sound(l, pos(), "entity.breeze.shoot", 1.6f, pitch * 0.7f);
    }

    void crash(Vec3 c, double power) {
        UraniumBosses.sound(l, c, "item.mace.smash_ground_heavy", 4f, 0.5f);
        UraniumBosses.sound(l, c, "entity.generic.explode", 2.4f, 0.8f);
        UraniumBosses.sound(l, c, "block.anvil.land", 1.2f, 0.4f);
        shake(power, 12);
        UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, UraniumBosses.floor(l, c)), c.add(0, 0.3, 0), 50, 1.6, 0.25);
        UraniumBosses.parts(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, c.add(0, 0.2, 0), 16, 1.6, 0.03);
    }

    Vec3 onFloor(Vec3 p) { return arena ? new Vec3(p.x, UraniumGroundZero.FLOOR, p.z) : new Vec3(p.x, UraniumBosses.ground(l, p.x, p.y, p.z), p.z); }
    Vec3 core() { return UraniumBosses.local(pos(), yaw(), 0.6, 0, CORE_H); }

    List<ServerPlayer> foes(double r) {
        List<ServerPlayer> o = new ArrayList<>();
        for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.distanceToSqr(home) < (r + 40) * (r + 40) && p.distanceToSqr(b) < r * r) o.add(p);
        return o;
    }

    boolean sees(Vec3 from, Entity e) {
        for (double h : new double[]{0.3, 0.9, 1.6}) {
            HitResult q = l.clip(new ClipContext(from, e.position().add(0, h, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, b));
            if (q.getType() == HitResult.Type.MISS) return true;
        }
        return false;
    }

    // ================================================================== rayons tournants (rayon du coeur, croix, murs de feu)
    static final int R_BEAM = 0, R_CROSS = 1, R_WALL = 2;

    final class Rotor {
        int kind, arms, dur, age, color;
        Vec3 c;
        double yaw0, total, len;
        float dmg;

        double angle(double a) {
            double k = Mth.clamp(a / dur, 0, 1);
            return yaw0 + total * (kind == R_BEAM ? k * k * (3 - 2 * k) : kind == R_CROSS ? k * (0.45 + 0.55 * k) : k);
        }
    }

    Rotor rotor(int kind, Vec3 c, double yaw0, double total, double len, int arms, int dur, float dmg) {
        Rotor r = new Rotor();
        r.kind = kind;
        r.c = c;
        r.yaw0 = yaw0;
        r.total = total;
        r.len = len;
        r.arms = arms;
        r.dur = dur;
        r.dmg = dmg;
        r.color = color();
        rotors.add(r);
        UraniumBosses.fx(l, UraniumBosses.ROTOR, c, yaw0, total, len, dur, (kind * 16 + arms) << 24 | r.color & 0xFFFFFF);
        return r;
    }

    void tickRotors() {
        burn.replaceAll((e, v) -> v - 1);
        burn.values().removeIf(v -> v <= 0);
        for (Iterator<Rotor> it = rotors.iterator(); it.hasNext(); ) {
            Rotor r = it.next();
            r.age++;
            if (r.age > r.dur) { it.remove(); continue; }
            if (r.kind == R_WALL && r.age % 6 == 0) UraniumBosses.sound(l, r.c, "block.fire.ambient", 2.5f, 0.5f);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(r.c, r.c).inflate(r.len + 2, 9, r.len + 2))) {
                if (!UraniumBosses.valid(e) || burn.containsKey(e)) continue;
                double dx = e.getX() - r.c.x, dz = e.getZ() - r.c.z, d = Math.sqrt(dx * dx + dz * dz), fy = home.y;
                if (d > r.len + 0.6 || d < 1.2) continue;
                boolean touch = false;
                for (int a = 0; a < r.arms && !touch; a++) for (double s = 0; s < 1 && !touch; s += 0.34) {
                    Vec3 q = UraniumBosses.dir((float) (r.angle(r.age - s) + 360.0 * a / r.arms));
                    double al = dx * q.x + dz * q.z, off = Math.abs(dx * q.z - dz * q.x);
                    if (al < 0) continue;
                    double y = e.getY() - fy;
                    if (r.kind == R_WALL) touch = off < 0.55 && y < 2.4;
                    else if (r.kind == R_CROSS) touch = off < 0.6 && y < 0.95;
                    else { double by = (r.c.y - fy) * (1 - al / r.len); touch = off < 1.0 && y < by + 0.8 && y + e.getBbHeight() > by - 0.8; }
                }
                if (!touch) continue;
                if (r.kind == R_BEAM && !sees(r.c, e)) continue; // les monolithes arretent le rayon
                burn.put(e, 11);
                Vec3 k = new Vec3(dx, 0, dz).normalize();
                if (UraniumBosses.hurt(l, b, e, r.dmg, new Vec3(k.x * 0.35, r.kind == R_CROSS ? 0.3 : 0.15, k.z * 0.35), 30)) {
                    if (r.kind == R_WALL) e.igniteForSeconds(3);
                    UraniumBosses.sound(l, e.position(), "entity.generic.burn", 1.4f, 0.7f);
                }
            }
        }
    }

    // ================================================================== briques de tungstene lancees
    final class Brick {
        Entity e;
        Vec3 p, v;
        int age;
        LivingEntity aim;
    }

    void throwBrick(Vec3 from, Vec3 dir, double speed, LivingEntity aim) {
        Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
        if (e == null) return;
        UraniumBosses.slide = 2; // le jeu lisse ses deplacements sur deux ticks
        UraniumBosses.display(l, e, from, Blocks.CHISELED_DEEPSLATE.defaultBlockState(), 1.5, 0.95, 0.95, -0.45, rnd.nextDouble() * 6, rnd.nextDouble() * 6, 0, true);
        UraniumBosses.slide = 0;
        l.addFreshEntity(e);
        Brick k = new Brick();
        k.e = e;
        k.p = from;
        k.v = dir.normalize().scale(speed);
        k.aim = aim;
        bricks.add(k);
    }

    void tickBricks() {
        for (Iterator<Brick> it = bricks.iterator(); it.hasNext(); ) {
            Brick k = it.next();
            k.age++;
            if (k.aim != null && k.aim.isAlive() && k.age < 14) {
                Vec3 w = k.aim.position().add(0, 0.9, 0).subtract(k.p).normalize().scale(k.v.length());
                k.v = k.v.scale(0.86).add(w.scale(0.14));
            }
            Vec3 n = k.p.add(k.v);
            HitResult q = l.clip(new ClipContext(k.p, n, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, b));
            boolean boom = q.getType() != HitResult.Type.MISS || k.age > 70;
            if (q.getType() != HitResult.Type.MISS) n = q.getLocation();
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(k.p, n).inflate(0.9))) if (UraniumBosses.valid(e)) boom = true;
            k.p = n;
            k.e.setPos(n.x, n.y, n.z);
            if (k.age % 2 == 0) UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.6f), n, 3, 0.15, 0.01);
            if (!boom) continue;
            hit.clear();
            area(n.add(0, -0.6, 0), 2.1, 2.4, DMG_BRICK, 0.5, 0.3, 20);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, n, 0.3, 2.3, 0, 7, color());
            UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CHISELED_DEEPSLATE.defaultBlockState()), n, 14, 0.4, 0.2);
            UraniumBosses.sound(l, n, "entity.generic.explode", 0.9f, 1.4f);
            UraniumBosses.sound(l, n, "block.netherite_block.break", 1.5f, 0.6f);
            k.e.discard();
            it.remove();
        }
    }

    // ================================================================== deroulement des attaques
    @Override void run() {
        switch (atk) {
            case INTRO -> intro();
            case COMBO -> combo();
            case STOMP -> stomp();
            case LEAP -> leap();
            case GUARD -> guard();
            case COUNTER -> counter();
            case BEAM -> beam();
            case METEORS -> meteors();
            case BRICKS -> volley();
            case LANCE -> lance();
            case IMPALE -> impale();
            case COLLAPSE -> collapse();
            case GRAVITY -> gravity();
            case SHADOWS -> shadows();
            case NOVA -> nova();
            case CROSS -> cross();
            case BLINK -> blink();
            case PHASE_TWO -> phaseTwo();
            case PHASE_THREE -> phaseThree();
            case STAGGER -> {
                glide(0, 0);
                if (t % 5 == 0) UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, pos().add(0, 3.5, 0), 10, 1.2, 0.15);
                if (t == 15) crash(onFloor(pos()), 0.8);
            }
            case DEATH -> finish();
            default -> end(5);
        }
    }

    void still() { glide(0, 0); }

    void intro() {
        speak(14, 9, 4, true);
        still();
        if (t == 12) { UraniumBosses.sound(l, pos(), "block.beacon.activate", 4, 0.4f); UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 3, 0), 9, 0, 0, 34, BLUE); }
        if (t == 46) { UraniumBosses.sound(l, pos(), "entity.warden.emerge", 3, 0.6f); shake(0.5, 30); UraniumBosses.rocks(l, pos(), 5, 16, 18, rnd); }
        if (t > 10 && t < 80 && t % 14 == 0) { UraniumBosses.sound(l, pos(), "entity.warden.heartbeat", 4, 0.55f + t / 150f); UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 9, 0.7, 14, BLUE); }
        if (t < 92) face(3);
        if (t == 92) {
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 8, 0, 0, 110, BLUE);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, core(), 1, 14, 0, 16, BLUE);
            UraniumBosses.fx(l, UraniumBosses.RAYS, core(), 13, 0, 0, 40, WHITE);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 2, 34, 2.4, 34, BLUE);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.6, 0, 0, 14, 0xBFEFFF);
            UraniumBosses.sound(l, pos(), "entity.warden.roar", 5, 0.5f);
            UraniumBosses.sound(l, pos(), "entity.ender_dragon.growl", 4, 0.4f);
            UraniumBosses.sound(l, pos(), "entity.lightning_bolt.thunder", 4, 0.6f);
            shake(1.8, 44);
            UraniumBosses.rocks(l, pos(), 7, 22, 30, rnd);
            for (ServerPlayer p : foes(16)) { Vec3 k = p.position().subtract(pos()).multiply(1, 0, 1).normalize(); p.setDeltaMovement(k.x * 1.4, 0.5, k.z * 1.4); p.hurtMarked = true; }
        }
    }

    // ------------------------------------------------------------------ corps a corps
    void combo() {
        if (t < 12) face(8);
        if (t == 13) swing(0.45f);
        if (t >= 14 && t <= 18) { window(1); step(0.42); sweep(DMG_FIST, 1.35, 1.1, 0.35, 1); }
        else if (t > 18 && t < 25) { face(9); step(0.06); }
        if (t == 25) swing(0.4f);
        if (t >= 26 && t <= 30) { window(2); step(0.46); sweep(DMG_FIST, 1.35, 1.1, 0.35, 2); }
        else if (t > 30 && t < 42) { face(7); step(t > 36 ? 0.16 : 0); }
        if (t == 40) UraniumBosses.fx(l, UraniumBosses.CIRCLE, onFloor(UraniumBosses.local(pos(), yaw(), 5.2, 0, 0)), 4, 0, 0, 6, CRIMSON);
        if (t >= 42 && t <= 45) step(0.3);
        if (t == 45) {
            Vec3 c = onFloor(UraniumBosses.local(pos(), yaw(), 4.8, 0, 0));
            window(3);
            area(c, 4, 4, DMG_HAMMER, 1.0, 0.6, 25);
            shock(c, 3, phase() == 1 ? 15 : 21, 0.62, DMG_RING, color());
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 1.6, 9, 0, 14, color());
            UraniumBosses.rocks(l, c, 4.2, 16, 18, rnd);
            crash(c, 1.4);
            breakNear(c, 4.5);
        }
        if (t > 46) still();
    }

    void stomp() {
        if (t < 12) face(6);
        still();
        if (t == 8) UraniumBosses.fx(l, UraniumBosses.CIRCLE, pos(), 5, 0, 0, 9, CRIMSON);
        if (t == 17) {
            window(1);
            area(onFloor(pos()), 5, 4, DMG_STOMP, 1.5, 0.7, 20);
            shock(pos(), 4, 14 + 4 * phase(), 0.6, DMG_RING, color());
            UraniumBosses.rocks(l, pos(), 4.4, 16, 14, rnd);
            crash(onFloor(pos()), 1.2);
        }
    }

    void leap() {
        if (t < 11) { face(9); still(); }
        if (t == 11) {
            from = pos();
            aim();
            UraniumBosses.sound(l, pos(), "entity.breeze.jump", 4, 0.35f);
            UraniumBosses.sound(l, pos(), "item.trident.riptide_3", 2, 0.5f);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 9, 1.6, 11, color());
            UraniumBosses.rocks(l, pos(), 3, 12, 12, rnd);
            b.setNoGravity(true);
        }
        if (t >= 12 && t < 32) {
            if (t < 21) aim();
            if (t == 21) UraniumBosses.fx(l, UraniumBosses.CIRCLE, to, 6.5, 0, 0, 11, CRIMSON);
            face(16);
            double k = (t - 11) / 21.0, y = Math.sin(Math.PI * Math.pow(k, 0.85)) * 13;
            Vec3 want = new Vec3(Mth.lerp(k, from.x, to.x), Mth.lerp(k, from.y, to.y) + y, Mth.lerp(k, from.z, to.z));
            b.setDeltaMovement(want.subtract(pos()));
            b.noPhysics = true;
            b.fallDistance = 0;
        }
        if (t == 32) {
            b.noPhysics = false;
            b.fallDistance = 0;
            if (arena) b.setPos(b.getX(), UraniumGroundZero.FLOOR, b.getZ()); else { b.setNoGravity(false); b.setDeltaMovement(0, -0.8, 0); }
            Vec3 c = onFloor(pos());
            window(1);
            area(c, 6.5, 4, DMG_LEAP, 1.4, 0.8, 30);
            shock(c, 5, 24, 0.66, DMG_RING, color());
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 2.6, 16, 0, 18, color());
            UraniumBosses.fx(l, UraniumBosses.SPHERE, c.add(0, 1, 0), 1, 8, 0, 12, color());
            UraniumBosses.rocks(l, c, 6, 22, 24, rnd);
            crash(c, 2.0);
            breakNear(c, 6.5);
            if (phase() >= 2) UraniumBosses.later(9, () -> { if (b.isAlive() && atk != STAGGER) shock(c, 3, 26, 0.66, DMG_RING, WHITE); });
        }
        if (t > 32) still();
        if (t == 44 && chain == LEAP) end(3); // plongeons enchaines : il ne se releve pas
    }

    void aim() {
        if (target == null) { to = from; return; }
        Vec3 g = target.position().add(target.getDeltaMovement().multiply(7, 0, 7)).subtract(from).multiply(1, 0, 1);
        double d = g.length();
        Vec3 p = d < 0.1 ? from : from.add(g.scale(Math.min(34, d) / d));
        if (arena) {
            Vec3 o = p.subtract(home).multiply(1, 0, 1);
            if (o.length() > 27) p = home.add(o.normalize().scale(27));
        }
        to = onFloor(new Vec3(p.x, target.getY(), p.z));
    }

    // ------------------------------------------------------------------ garde et riposte
    void guard() {
        still();
        if (t < 40) face(5);
        if (t == 7) {
            UraniumBosses.sound(l, pos(), "item.shield.block", 3, 0.4f);
            UraniumBosses.sound(l, pos(), "block.netherite_block.place", 3, 0.5f);
        }
        if (t >= 7 && t < 44 && t % 9 == 0) UraniumBosses.fx(l, UraniumBosses.SPHERE, core(), 3.2, 3.6, 0, 9, WHITE);
        if (t == 45) { // personne n'a mordu : il baisse sa garde un instant
            UraniumBosses.sound(l, pos(), "block.beacon.deactivate", 2, 0.7f);
            poise = Math.min(99, poise + 18);
        }
    }

    void counter() {
        still();
        if (t == 1) UraniumBosses.fx(l, UraniumBosses.IMPLODE, core(), 5, 0, 0, 6, WHITE);
        if (t < 5) face(25);
        if (t == 5) swing(0.35f);
        if (t >= 5 && t <= 9) sweep(DMG_COUNTER, 1.0, 1.6, 0.5, 0);
        if (t == 6) {
            window(1);
            area(onFloor(pos()), 7.5, 6, DMG_COUNTER, 2.0, 0.6, 40);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, core(), 1, 8, 0, 12, color());
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 9, 2, 9, WHITE);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.35, 0, 0, 8, 0xBFEFFF);
            UraniumBosses.sound(l, pos(), "entity.warden.sonic_boom", 2.4f, 0.8f);
            shake(1.2, 12);
        }
    }

    // ------------------------------------------------------------------ rayon du coeur : on s'en protege tout pres de lui, derriere un monolithe, ou en courant
    void beam() {
        still();
        if (t < 28) face(6);
        if (t == 4) { UraniumBosses.sound(l, pos(), "block.beacon.power_select", 4, 0.4f); UraniumBosses.fx(l, UraniumBosses.IMPLODE, core(), 9, 0, 0, 26, color()); }
        if (t % 6 == 0 && t < 28) UraniumBosses.sound(l, pos(), "block.beacon.ambient", 3, 0.6f + t / 24f);
        int side = strafe;
        if (t == 14) UraniumBosses.fx(l, UraniumBosses.LINE, onFloor(pos()), yaw() - 78 * side, 24, 0.8, 16, CRIMSON);
        if (t == 30) {
            double len = target == null ? 22 : Mth.clamp(dist() * 1.18, 15, 30);
            rotor(R_BEAM, UraniumBosses.local(pos(), yaw(), 0.6, 0, CORE_H - 0.1), yaw() - 78 * side, 156 * side, len, phase() >= 3 ? 2 : 1, 58, DMG_BEAM);
            UraniumBosses.sound(l, pos(), "entity.warden.sonic_boom", 3, 0.6f);
            UraniumBosses.sound(l, pos(), "entity.lightning_bolt.thunder", 2, 1.2f);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.3, 0, 0, 8, 0xBFEFFF);
        }
        if (t >= 30 && t < 88) {
            Rotor r = rotors.isEmpty() ? null : rotors.get(rotors.size() - 1);
            if (r != null && r.kind == R_BEAM) {
                b.setYRot((float) Mth.rotLerp(0.35f, b.getYRot(), (float) (yaw0(r) + (r.angle(r.age) - r.yaw0 - r.total / 2) * 0.45)));
                // le sol touche s'embrase, puis explose
                if (t % 3 == 0) for (int a = 0; a < r.arms; a++) {
                    Vec3 d = UraniumBosses.dir((float) (r.angle(r.age) + 360.0 * a / r.arms)), g = onFloor(r.c.add(d.scale(r.len)));
                    UraniumBosses.parts(l, ParticleTypes.SOUL_FIRE_FLAME, g.add(0, 0.2, 0), 10, 0.5, 0.05);
                    int n = t;
                    UraniumBosses.later(18, () -> { if (b.isAlive()) blast(g, 2.0, DMG_BRICK * 0.8f, n % 6 == 0); });
                }
            }
            if (t % 4 == 0) { UraniumBosses.sound(l, pos(), "block.beacon.ambient", 4, 1.8f); shake(0.35, 6); }
            if (t % 10 == 0) UraniumBosses.sound(l, pos(), "entity.guardian.attack", 3, 0.5f);
        }
    }

    double yaw0(Rotor r) { return r.yaw0 + r.total / 2; }

    void blast(Vec3 g, double rad, float dmg, boolean loud) {
        hit.clear();
        area(g, rad, 2.6, dmg, 0.4, 0.4, 15);
        UraniumBosses.fx(l, UraniumBosses.PILLAR, g, rad * 0.6, 5, 0, 9, color());
        if (loud) UraniumBosses.sound(l, g, "entity.generic.explode", 0.9f, 1.3f);
    }

    // ------------------------------------------------------------------ meteores
    void meteors() {
        still();
        if (t < 18) face(5);
        if (t == 18) { UraniumBosses.sound(l, pos(), "entity.breeze.jump", 4, 0.4f); UraniumBosses.fx(l, UraniumBosses.PILLAR, pos().add(0, 6, 0), 2.5, 40, 0, 26, color()); }
        if (t == 30) {
            UraniumBosses.sound(l, pos(), "entity.warden.roar", 3, 0.7f);
            shake(0.8, 16);
            int n = phase() == 1 ? 12 : phase() == 2 ? 18 : 26;
            for (int i = 0; i < n; i++) UraniumBosses.later(4 + i * (phase() >= 3 ? 4 : 6), () -> { if (b.isAlive() && phase() > 0 && atk != DEATH) drop(); });
            for (int w = 0; w < 3; w++) UraniumBosses.later(10 + w * 26, () -> { if (b.isAlive() && phase() > 0 && atk != DEATH) for (ServerPlayer p : foes(60)) meteor(p.position().add(p.getDeltaMovement().multiply(10, 0, 10)), 2.6); });
        }
    }

    void drop() {
        double a = rnd.nextDouble() * 6.28, r = Math.sqrt(rnd.nextDouble()) * (arena ? 30 : 18);
        meteor((arena ? home : pos()).add(Math.cos(a) * r, 0, Math.sin(a) * r), 2.4 + rnd.nextDouble());
    }

    void meteor(Vec3 at, double rad) {
        Vec3 g = onFloor(at);
        if (arena && Math.hypot(g.x - 0.5, g.z - 0.5) > 33) return;
        int c = color();
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, g, rad, 0, 0, 26, CRIMSON);
        Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED), f = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
        if (e == null || f == null) return;
        BlockState s = Blocks.CHISELED_DEEPSLATE.defaultBlockState(), glow = (phase() == 1 ? Blocks.SEA_LANTERN : phase() == 2 ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.MAGMA_BLOCK).defaultBlockState();
        double w = rad * 0.95, yw = rnd.nextDouble() * 6, ti = rnd.nextDouble() * 0.8 - 0.4;
        UraniumBosses.display(l, e, g, s, w * 1.5, w, w, 38, yw, ti, 0, true);
        UraniumBosses.display(l, f, g, glow, w * 1.05, w * 1.08, w * 0.6, 38, yw, ti, 0, true);
        l.addFreshEntity(e);
        l.addFreshEntity(f);
        UraniumBosses.later(13, () -> {
            UraniumBosses.display(l, e, g, s, w * 1.5, w, w, -0.35, yw + 1.4, ti, 12, true);
            UraniumBosses.display(l, f, g, glow, w * 1.05, w * 1.08, w * 0.6, -0.35, yw + 1.4, ti, 12, true);
            UraniumBosses.sound(l, g, "item.trident.riptide_2", 1.2f, 0.5f);
        });
        UraniumBosses.later(26, () -> {
            hit.clear();
            area(g, rad, 3.5, DMG_METEOR, 0.7, 0.5, 20);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, g, rad * 0.6, 8, 0, 10, c);
            UraniumBosses.fx(l, UraniumBosses.RING, g, 0.6, rad * 1.7, 0.9, 8, c);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, g, 0.55, 0, 0, 8, 0);
            UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, s), g.add(0, 0.5, 0), 26, 0.9, 0.25);
            UraniumBosses.sound(l, g, "entity.generic.explode", 1.4f, 0.8f);
            UraniumBosses.sound(l, g, "item.mace.smash_ground", 1.5f, 0.6f);
        });
        UraniumBosses.later(44, () -> {
            UraniumBosses.display(l, e, g, s, w * 1.2, w, w, -w - 1, yw + 1.4, ti, 10, true);
            UraniumBosses.display(l, f, g, glow, w * 0.8, w, w * 0.4, -w - 1, yw + 1.4, ti, 10, true);
        });
        UraniumBosses.later(55, () -> { e.discard(); f.discard(); });
    }

    // ------------------------------------------------------------------ volee de briques
    void volley() {
        still();
        if (t < 50) face(7);
        if (t == 14 || t == 24 || t == 34) {
            boolean right = t != 24;
            Vec3 h = UraniumBosses.local(pos(), yaw(), 4.2, right ? 1.4 : -1.4, 5.4);
            swing(0.8f);
            UraniumBosses.sound(l, h, "entity.breeze.shoot", 2.4f, 0.6f);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, h, 0.3, 1.6, 0, 5, color());
            for (ServerPlayer p : foes(50)) throwBrick(h, p.position().add(p.getDeltaMovement().multiply(6, 0, 6)).add(0, 0.8, 0).subtract(h), 0.95 + 0.1 * phase(), p);
        }
        if (t == 46) {
            Vec3 h = UraniumBosses.local(pos(), yaw(), 4.2, 0, 4.6);
            swing(0.6f);
            UraniumBosses.sound(l, h, "entity.warden.sonic_boom", 1.6f, 1.3f);
            int n = 3 + 2 * phase();
            Vec3 a = target == null ? UraniumBosses.dir(yaw()) : target.position().add(0, 0.8, 0).subtract(h).normalize();
            double base = Math.toDegrees(Math.atan2(-a.x, a.z)), hor = Math.sqrt(a.x * a.x + a.z * a.z);
            for (int i = 0; i < n; i++) {
                Vec3 d = UraniumBosses.dir((float) (base + (i - (n - 1) / 2.0) * 13)).scale(hor).add(0, a.y, 0);
                throwBrick(h, d, 1.05, null);
            }
            shake(0.7, 10);
        }
    }

    // ------------------------------------------------------------------ lance (le tournevis)
    void lance() {
        if (t < 15) { face(8); still(); }
        if (t == 6) UraniumBosses.fx(l, UraniumBosses.SECTOR, onFloor(pos()), yaw(), 105, 9.5, 12, CRIMSON);
        if (t == 16) swing(0.55f);
        if (t >= 17 && t <= 22) { window(1); step(0.38); sweep(DMG_LANCE, 0.8, 1.0, 0.3, 0); }
        else if (t > 22 && t < 32) { face(7); step(0.08); }
        if (t == 32) swing(0.5f);
        if (t >= 33 && t <= 38) { window(2); step(0.42); sweep(DMG_LANCE, 0.8, 1.0, 0.3, 0); }
        else if (t > 38 && t < 48) { face(9); still(); }
        if (t == 40) { UraniumBosses.fx(l, UraniumBosses.LINE, onFloor(pos()), yaw(), 17, 1.2, 10, CRIMSON); UraniumBosses.sound(l, pos(), "block.amethyst_block.chime", 4, 0.8f); }
        if (t == 50) {
            swing(0.9f);
            UraniumBosses.sound(l, pos(), "entity.warden.sonic_boom", 2, 1.2f);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 6, 2, 8, color());
            shake(0.9, 9);
        }
        if (t >= 50 && t <= 56) {
            window(3);
            step(dist() < 6 ? 0.25 : 1.15);
            sweep(DMG_THRUST, 0.9, 1.8, 0.4, 0);
            Vec3 tip = UraniumBosses.Blade.at(Tab.LANCE, t, true, pos(), yaw());
            UraniumBosses.parts(l, UraniumBosses.dust(color(), 2.4f), tip, 14, 0.4, 0.05);
        } else if (t > 56) still();
        if (t == 53 && phase() >= 2) { // l'onde de l'estoc continue tout droit
            for (int i = phase() >= 3 ? -1 : 0; i <= (phase() >= 3 ? 1 : 0); i++) UraniumBosses.fissure(l, b, onFloor(UraniumBosses.local(pos(), yaw(), 5, 0, 0)), yaw() + i * 20, 18, DMG_WALL + 3, color());
        }
    }

    // ------------------------------------------------------------------ pas d'eclair
    void blink() {
        if (t < 7) { still(); if (t == 2) { UraniumBosses.fx(l, UraniumBosses.IMPLODE, core(), 5, 0, 0, 7, color()); UraniumBosses.sound(l, pos(), "entity.breeze.inhale", 3, 0.7f); } }
        if (t == 7 && target != null) {
            Vec3 old = pos(), look = target.getLookAngle().multiply(1, 0, 1);
            if (look.lengthSqr() < 0.01) look = UraniumBosses.dir(target.getYRot());
            Vec3 at = target.position().subtract(look.normalize().scale(6.2));
            if (arena) { Vec3 o = at.subtract(home).multiply(1, 0, 1); if (o.length() > 28) at = home.add(o.normalize().scale(28)); }
            at = onFloor(at);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, old.add(0, 4, 0), 4, 0.4, 0, 9, color());
            UraniumBosses.fx(l, UraniumBosses.FLASH, old, 0.25, 0, 0, 6, 0xE8D8FF);
            UraniumBosses.sound(l, old, "entity.enderman.teleport", 3, 0.4f);
            b.teleportTo(at.x, at.y, at.z);
            Vec3 d = target.position().subtract(at);
            b.setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
            UraniumBosses.fx(l, UraniumBosses.SPHERE, at.add(0, 4, 0), 0.5, 6, 0, 10, color());
            UraniumBosses.fx(l, UraniumBosses.RING, at, 0.5, 7, 1.2, 8, color());
            UraniumBosses.fx(l, UraniumBosses.SECTOR, at, yaw(), 80, 9, 12, CRIMSON);
            UraniumBosses.sound(l, at, "entity.warden.sonic_boom", 1.6f, 1.5f);
            breakNear(at, 3.5);
        }
        if (t > 7 && t < 14) face(4);
        if (t == 17) swing(0.5f);
        if (t >= 17 && t <= 22) { window(1); step(0.34); sweep(DMG_BLINK, 0.85, 1.2, 0.45, 0); }
        if (t == 20) { shake(0.8, 9); UraniumBosses.fissure(l, b, onFloor(UraniumBosses.local(pos(), yaw(), 4, 0, 0)), yaw(), 10, DMG_WALL, color()); }
        if (t > 22) still();
        if (t == 27 && chain == BLINK) end(3);
    }

    // ------------------------------------------------------------------ le terrain : murs de feu
    void impale() {
        still();
        if (t < 8) face(6);
        Vec3 c = onFloor(UraniumBosses.local(pos(), yaw(), 3.1, 0, 0));
        int n = phase() >= 3 ? 4 : 3;
        if (t == 8) for (int i = 0; i < n; i++) UraniumBosses.fx(l, UraniumBosses.LINE, c, yaw() + 360.0 * i / n + 180.0 / n, 34, 0.7, 26, CRIMSON);
        if (t == 22) {
            window(1);
            area(c, 4, 4, DMG_HAMMER, 0.9, 0.7, 30);
            crash(c, 1.7);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, c, 2, 30, 0, 26, color());
            UraniumBosses.rocks(l, c, 4, 18, 24, rnd);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.3, 0, 0, 8, 0xE8D8FF);
        }
        if (t == 34) {
            rotor(R_WALL, c, yaw() + 180.0 / n, (phase() >= 3 ? 260 : 190) * strafe, 34, n, 190, DMG_WALL);
            UraniumBosses.sound(l, c, "item.firecharge.use", 4, 0.4f);
            UraniumBosses.sound(l, c, "entity.blaze.shoot", 4, 0.4f);
            shake(0.8, 14);
        }
    }

    // ------------------------------------------------------------------ le terrain : le sol s'effondre (secteurs de 45 degres)
    void collapse() {
        still();
        if (t < 14) face(5);
        if (t == 24) {
            Vec3 c = onFloor(UraniumBosses.local(pos(), yaw(), 3.8, 0, 0));
            window(1);
            area(c, 5, 4, DMG_HAMMER, 1.0, 0.7, 25);
            shock(c, 4, 20, 0.6, DMG_RING, color());
            crash(c, 2.0);
            UraniumBosses.rocks(l, c, 5, 20, 26, rnd);
            breakNear(c, 5);
            int n = phase() >= 3 ? 4 : 3, first = rnd.nextInt(8);
            if (target != null) first = Math.floorMod((int) Math.floor(Math.toDegrees(Math.atan2(target.getZ() - 0.5, target.getX() - 0.5)) / 45), 8);
            for (int i = 0; i < n; i++) {
                int s = (first + new int[]{0, 3, 5, 6}[i]) % 8;
                if (!arena || !fallen.add(s)) continue;
                UraniumBosses.fx(l, UraniumBosses.SECTOR, home, s * 45 + 22.5 - 90, 22.5, 33.5, 32, 9 << 24 | CRIMSON);
                for (int k = 0; k < 5; k++) UraniumBosses.later(6 + k * 5, () -> crackle(s));
                UraniumBosses.later(32, () -> { if (b.isAlive() && phase() > 0) sink(s); });
                UraniumBosses.later(32 + 260, () -> { if (b.isAlive() && phase() > 0) raise(s); else fallen.remove(s); });
            }
        }
        if (t == 39) { UraniumBosses.sound(l, pos(), "entity.warden.roar", 3, 0.6f); shake(1.2, 20); }
    }

    static boolean inSector(int x, int z, int s) {
        double r = Math.sqrt(x * x + z * z);
        if (r < UraniumGroundZero.SAFE || r >= UraniumGroundZero.RADIUS - 0.6) return false;
        return Math.floorMod((int) Math.floor(Math.toDegrees(Math.atan2(z, x)) / 45), 8) == s;
    }

    Vec3 inside(int s) {
        double a = Math.toRadians(s * 45 + rnd.nextDouble() * 45), r = 11 + rnd.nextDouble() * 21;
        return new Vec3(0.5 + Math.cos(a) * r, UraniumGroundZero.FLOOR, 0.5 + Math.sin(a) * r);
    }

    void crackle(int s) {
        for (int i = 0; i < 9; i++) {
            Vec3 p = inside(s);
            UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, UraniumBosses.floor(l, p)), p.add(0, 0.2, 0), 10, 0.6, 0.15);
            if (i < 3) UraniumBosses.sound(l, p, "block.deepslate.break", 2, 0.5f);
        }
        UraniumBosses.fx(l, UraniumBosses.SHAKE, home, 0.4, 0, 0, 8, 0);
    }

    void sink(int s) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        List<BlockPos> top = new ArrayList<>();
        for (int x = -34; x <= 34; x++) for (int z = -34; z <= 34; z++) {
            if (!inSector(x, z, s)) continue;
            for (int y = UraniumGroundZero.FLOOR + 10; y >= 61; y--) if (!l.getBlockState(p.set(x, y, z)).isAir()) {
                if (y == 63) top.add(p.immutable());
                l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
            }
        }
        for (int i = 0; i < 34 && !top.isEmpty(); i++) {
            BlockPos q = top.get(rnd.nextInt(top.size()));
            Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
            if (e == null) break;
            BlockState st = UraniumGroundZero.arena(q.getX(), q.getY(), q.getZ());
            Vec3 at = Vec3.atBottomCenterOf(q);
            double w = 1.6 + rnd.nextDouble() * 2.2, yw = rnd.nextDouble() * 6;
            UraniumBosses.display(l, e, at, st, w, 1.6, w, 0, 0, 0, 0, false);
            l.addFreshEntity(e);
            UraniumBosses.later(2 + rnd.nextInt(5), () -> UraniumBosses.display(l, e, at, st, w, 1.6, w, -15, yw, rnd.nextDouble() * 2 - 1, 16, false));
            UraniumBosses.later(24, e::discard);
        }
        Vec3 m = home.add(Math.cos(Math.toRadians(s * 45 + 22.5)) * 21, 0, Math.sin(Math.toRadians(s * 45 + 22.5)) * 21);
        UraniumBosses.sound(l, m, "entity.generic.explode", 4, 0.5f);
        UraniumBosses.sound(l, m, "block.deepslate.fall", 4, 0.4f);
        UraniumBosses.sound(l, m, "entity.player.splash.high_speed", 3, 0.4f);
        UraniumBosses.fx(l, UraniumBosses.SHAKE, home, 1.2, 0, 0, 18, 0);
    }

    void raise(int s) {
        fallen.remove(s);
        for (int ring = 0; ring < 13; ring++) {
            double r0 = 9 + ring * 2;
            UraniumBosses.later(1 + ring * 2, () -> {
                if (phase() == 0 && !b.isRemoved()) return; // deja reconstruit
                BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
                for (int x = -34; x <= 34; x++) for (int z = -34; z <= 34; z++) {
                    double r = Math.sqrt(x * x + z * z);
                    if (r < r0 || r >= r0 + 2 || !inSector(x, z, s)) continue;
                    for (int y = 61; y <= UraniumGroundZero.FLOOR + 10; y++) {
                        BlockState st = UraniumGroundZero.arena(x, y, z);
                        if (st != null && !st.isAir()) l.setBlock(p.set(x, y, z), st, 2 | 16);
                    }
                }
                double a = Math.toRadians(s * 45 + 22.5);
                Vec3 q = home.add(Math.cos(a) * r0, 0, Math.sin(a) * r0);
                UraniumBosses.sound(l, q, "block.deepslate.place", 3, 0.5f);
            });
        }
    }

    /** Un coup de Rufus brise les monolithes proches : moins d'abris, mais ils reviennent a chaque nova et a chaque phase. */
    void breakNear(Vec3 c, double rad) {
        if (!arena) return;
        for (int k = 0; k < UraniumGroundZero.MONOLITHS; k++) {
            Vec3 m = UraniumGroundZero.monolithPos(k);
            if (Math.hypot(m.x - c.x, m.z - c.z) > rad + 2) continue;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            boolean any = false;
            for (int x = -34; x <= 34; x++) for (int z = -34; z <= 34; z++) if (UraniumGroundZero.monolith(x, z) == k)
                for (int y = UraniumGroundZero.FLOOR; y <= UraniumGroundZero.FLOOR + 10; y++) if (!l.getBlockState(p.set(x, y, z)).isAir()) { any = true; l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16); }
            if (!any) continue;
            UraniumBosses.rocks(l, m, 1.8, 12, 26, rnd);
            UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, UraniumGroundZero.lead()), m.add(0, 3, 0), 120, 1.6, 0.3);
            UraniumBosses.sound(l, m, "entity.generic.explode", 2.5f, 0.6f);
            UraniumBosses.sound(l, m, "block.netherite_block.break", 4, 0.5f);
        }
    }

    void monoliths() {
        if (!arena) return;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -34; x <= 34; x++) for (int z = -34; z <= 34; z++) {
            if (UraniumGroundZero.monolith(x, z) < 0) continue;
            for (int y = 61; y <= UraniumGroundZero.FLOOR + 10; y++) {
                BlockState st = UraniumGroundZero.arena(x, y, z);
                if (st != null && l.getBlockState(p.set(x, y, z)).getBlock() != st.getBlock()) l.setBlock(p, st, 2 | 16);
            }
        }
        for (int k = 0; k < UraniumGroundZero.MONOLITHS; k++) UraniumBosses.fx(l, UraniumBosses.PILLAR, UraniumGroundZero.monolithPos(k), 2.2, 14, 0, 24, WHITE);
        UraniumBosses.sound(l, home, "block.netherite_block.place", 4, 0.5f);
    }

    // ------------------------------------------------------------------ le terrain : gravite inversee
    void gravity() {
        still();
        if (t == 4) {
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 14, 0, 0, 44, color());
            UraniumBosses.sound(l, pos(), "block.beacon.power_select", 4, 0.3f);
            anchors.clear();
            double a0 = rnd.nextDouble() * 6.28;
            for (int i = 0; i < 4; i++) {
                double a = a0 + i * Math.PI / 2, r = arena ? 15 : 9;
                Vec3 q = onFloor((arena ? home : pos()).add(Math.cos(a) * r, 0, Math.sin(a) * r));
                anchors.add(q);
                UraniumBosses.fx(l, UraniumBosses.ANCHOR, q, 3.2, 0, 0, 84, 0x7FE0FF);
            }
        }
        if (t == 26) { UraniumBosses.fx(l, UraniumBosses.LIFT, arena ? home : pos(), arena ? 34 : 24, 1, 0, 54, color()); UraniumBosses.sound(l, pos(), "entity.breeze.inhale", 4, 0.4f); UraniumBosses.rocks(l, pos(), 8, 20, 40, rnd); }
        if (t >= 30 && t < 79) {
            if (t % 12 == 0) UraniumBosses.sound(l, pos(), "block.beacon.ambient", 4, 0.5f);
            for (ServerPlayer p : l.players()) {
                if (!UraniumBosses.valid(p) || p.distanceToSqr(arena ? home : pos()) > (arena ? 36 * 36 : 26 * 26)) continue;
                if (anchored(p)) continue;
                double top = home.y + 11 + Math.sin(t * 0.2 + p.getId()) * 0.8, vy = Mth.clamp((top - p.getY()) * 0.09, -0.15, 0.42);
                p.setDeltaMovement(p.getDeltaMovement().x, vy, p.getDeltaMovement().z);
                p.hurtMarked = t % 2 == 0;
                p.fallDistance = 0;
            }
        }
        if (t == 74) UraniumBosses.fx(l, UraniumBosses.LIFT, arena ? home : pos(), arena ? 34 : 24, -1, 0, 9, WHITE);
        if (t == 79) for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.getY() > home.y + 2 && p.distanceToSqr(home) < 40 * 40) {
            p.setDeltaMovement(p.getDeltaMovement().x * 0.2, -2.6, p.getDeltaMovement().z * 0.2);
            p.hurtMarked = true;
            slammed.add(p);
        }
        if (t == 80) {
            Vec3 c = onFloor(UraniumBosses.local(pos(), yaw(), 3.6, 0, 0));
            window(1);
            area(c, 6, 4, DMG_SLAM, 1.2, 0.7, 25);
            shock(c, 5, 30, 0.7, DMG_RING, color());
            UraniumBosses.fx(l, UraniumBosses.RING, home, 2, 34, 2.4, 20, WHITE);
            UraniumBosses.rocks(l, c, 6, 22, 24, rnd);
            crash(c, 2.2);
        }
        if (t > 80) for (Iterator<ServerPlayer> it = slammed.iterator(); it.hasNext(); ) {
            ServerPlayer p = it.next();
            p.fallDistance = 0;
            if (!p.onGround() && !p.isInWater() && t < 96) continue;
            it.remove();
            UraniumBosses.hurt(l, b, p, DMG_SLAM, new Vec3(0, 0.2, 0), 25);
            UraniumBosses.fx(l, UraniumBosses.RING, p.position(), 0.4, 4, 0.9, 7, color());
            UraniumBosses.sound(l, p.position(), "item.mace.smash_ground", 2, 0.6f);
        }
    }

    final Set<ServerPlayer> slammed = new HashSet<>();

    boolean anchored(Entity e) {
        for (Vec3 a : anchors) if (Math.hypot(e.getX() - a.x, e.getZ() - a.z) < 3.3 && e.getY() < home.y + 3.5) return true;
        return false;
    }

    // ------------------------------------------------------------------ ombres : fantomes de Vaelkor et du Reactodon, puis ses propres doubles
    void shadows() {
        still();
        if (t == 6) { UraniumBosses.sound(l, pos(), "entity.wither.ambient", 4, 0.4f); UraniumBosses.fx(l, UraniumBosses.IMPLODE, core(), 12, 0, 0, 18, 0x7A5AA8); }
        if (t == 24) {
            UraniumBosses.fx(l, UraniumBosses.BLACKOUT, pos(), 0.75, 0, 0, 40, 0x05030A);
            UraniumBosses.sound(l, pos(), "entity.warden.roar", 4, 0.45f);
            UraniumBosses.sound(l, pos(), "entity.elder_guardian.curse", 2, 0.6f);
            shake(1.0, 24);
            shadowsAlt = !shadowsAlt;
            boolean own = !shadowsAlt || phase() >= 3 && rnd.nextBoolean();
            int n = own ? 2 + (phase() >= 3 ? 1 : 0) : 2;
            double a0 = rnd.nextDouble() * 6.28;
            Vec3 mid = arena ? home : pos();
            for (int i = 0; i < n; i++) {
                double a = a0 + i * 6.283 / n;
                Vec3 at = onFloor(mid.add(Math.cos(a) * 17, 0, Math.sin(a) * 17));
                int d = 8 + i * 16, move = own ? (i % 2 == 0 ? LANCE : LEAP) : i % 2 == 0 ? UraniumBosses.LEAP : UraniumDonar.LEAP;
                String id = own ? "demon_core" : i % 2 == 0 ? "vaelkor" : "thoriumboss";
                UraniumBosses.later(d, () -> { if (b.isAlive() && phase() > 0 && atk != DEATH) spawnShade(at, id, move); });
            }
        }
    }

    void spawnShade(Vec3 at, String id, int move) {
        Entity e = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, id)).create(l, EntitySpawnReason.TRIGGERED);
        if (!(e instanceof Mob m)) return;
        Vec3 d = target == null ? home.subtract(at) : target.position().subtract(at);
        m.snapTo(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 0);
        m.addTag(UraniumBosses.FX_TAG);
        UraniumBosses.data(m, 1, 2);
        UraniumBosses.data(m, 2, -1);
        m.setInvulnerable(true);
        UraniumBosses.Fight f = UraniumBosses.fight(m);
        f.plan = move;
        l.addFreshEntity(m);
        UraniumBosses.fx(l, UraniumBosses.SPHERE, at.add(0, 2.5, 0), 0.5, 5, 0, 12, 0x7A5AA8);
        UraniumBosses.fx(l, UraniumBosses.PILLAR, at, 1.6, 14, 0, 16, 0x7A5AA8);
        UraniumBosses.sound(l, at, "entity.vex.charge", 3, 0.4f);
        UraniumBosses.sound(l, at, "entity.enderman.scream", 2, 0.4f);
    }

    /** Vie d'une ombre de Rufus : une attaque, puis elle se dissipe. */
    void shadow() {
        t++;
        shade++;
        findTarget();
        tickWaves();
        tickRotors();
        for (ServerPlayer p : l.players()) b.stopSeenByPlayer(p);
        if (atk == 0) {
            face(12);
            if (plan != 0 && t > 8) { int m = plan; plan = 0; start(m); }
            else if (plan == 0 && waves.isEmpty() || shade > 260) { UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 4, 0), 6, 0, 0, 14, 0x7A5AA8); b.discard(); return; }
        } else {
            run();
            if (atk != 0 && t >= length(atk)) end(5);
        }
        hover();
        b.setYBodyRot(b.getYRot());
        b.setYHeadRot(b.getYRot());
    }

    // ------------------------------------------------------------------ nova : « tickling the dragon's tail »
    void nova() {
        glide(0, 0);
        if (t == 1) monoliths();
        if (t < 24 && arena) { // il rejoint le centre
            Vec3 d = home.subtract(pos()).multiply(1, 0, 1);
            glide(d.x * 0.18, d.z * 0.18);
        }
        if (t == 8) { UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), UraniumBosses.aspect(b) ? 64 : 11, 0, 0, 90, CRIMSON); UraniumBosses.sound(l, pos(), "block.respawn_anchor.charge", 4, 0.4f); UraniumBosses.sound(l, pos(), "entity.elder_guardian.curse", 3, 0.5f); }
        Vec3 c = pos().add(0, 8.6, 0);
        UraniumYlem y = UraniumBosses.aspect(b) ? UraniumYlem.of(b) : null; // releve par Ylem : pas de monolithes, il faut une lumiere bleue
        if (t == 26 && y != null) y.refuge(114);
        if (t == 26) { UraniumBosses.fx(l, UraniumBosses.IMPLODE, c, 30, 0, 0, 112, CRIMSON); UraniumBosses.fx(l, UraniumBosses.CIRCLE, onFloor(pos()), 34, 0, 0, 114, CRIMSON); }
        if (t >= 26 && t < 138) {
            int beat = t < 80 ? 14 : t < 115 ? 9 : 5;
            if (t % beat == 0) {
                UraniumBosses.sound(l, pos(), "entity.warden.heartbeat", 5, 0.6f + t / 160f);
                UraniumBosses.sound(l, pos(), "block.note_block.bit", 3, 0.5f + t / 110f);
                shake(0.2 + t / 160.0, 8);
                UraniumBosses.fx(l, UraniumBosses.RING, onFloor(pos()), 34, 2, 0.8, 12, CRIMSON);
            }
            if (t % 12 == 0 && t < 120) UraniumBosses.parts(l, ParticleTypes.LAVA, c, 12, 2.5, 0.1);
        }
        if (t == 140) {
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 1, 0, 0, 34, 0xFFF0E4);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 2, 40, 0, 26, 0xFFD8C0);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 1, 34, 0, 34, CRIMSON);
            UraniumBosses.fx(l, UraniumBosses.RING, onFloor(pos()), 2, 40, 6, 22, WHITE);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, onFloor(pos()), 6, 90, 0, 44, CRIMSON);
            UraniumBosses.fx(l, UraniumBosses.RAYS, c, 26, 0, 0, 40, WHITE);
            for (int i = 0; i < 6; i++) UraniumBosses.sound(l, UraniumGroundZero.monolithPos(i), "entity.generic.explode", 5, 0.4f);
            UraniumBosses.sound(l, pos(), "entity.lightning_bolt.thunder", 5, 0.4f);
            UraniumBosses.sound(l, pos(), "entity.warden.sonic_boom", 5, 0.4f);
            shake(3.4, 50);
            for (ServerPlayer p : l.players()) {
                if (!UraniumBosses.valid(p) || p.position().distanceTo(pos()) > (arena || y != null ? 42 : 26)) continue;
                if (y != null ? y.sheltered(p) : !sees(c, p)) { UraniumBosses.sound(l, p.position(), "item.shield.block", 2, 0.6f); continue; } // a l'abri du plomb
                Vec3 k = p.position().subtract(pos()).multiply(1, 0, 1).normalize();
                UraniumBosses.hurt(l, b, p, y != null ? 48 : DMG_NOVA, new Vec3(k.x * 2, 0.9, k.z * 2), y != null ? 120 : 600);
            }
            for (int k = 0; k < 6; k += 2) { Vec3 m = UraniumGroundZero.monolithPos((k + rnd.nextInt(2)) % 6); UraniumBosses.later(8 + k * 3, () -> breakNear(m, 0.5)); }
        }
        if (t == 163) crash(onFloor(pos()), 1.4);
    }

    // ------------------------------------------------------------------ croix : quatre rayons a hauteur de genou, il faut sauter
    void cross() {
        still();
        if (t < 24 && arena) { Vec3 d = home.subtract(pos()).multiply(1, 0, 1); glide(d.x * 0.18, d.z * 0.18); }
        if (t == 4) { UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 7.6, 0), 14, 0, 0, 26, color()); UraniumBosses.sound(l, pos(), "block.beacon.power_select", 4, 0.5f); }
        if (t == 8) for (int i = 0; i < 4; i++) UraniumBosses.fx(l, UraniumBosses.LINE, onFloor(pos()), yaw() + 90 * i, 34, 0.6, 20, CRIMSON);
        if (t == 28) {
            rotor(R_CROSS, onFloor(pos()).add(0, 0.55, 0), yaw(), 400 * strafe, 34, 4, 104, DMG_CROSS);
            UraniumBosses.sound(l, pos(), "entity.warden.sonic_boom", 4, 0.6f);
            shake(1.2, 16);
        }
        if (t > 28 && t < 132) {
            if (t % 8 == 0) { UraniumBosses.sound(l, pos(), "block.beacon.ambient", 4, 1.7f); shake(0.25, 9); }
            if (t % 16 == 0) drop();
            b.setYRot(b.getYRot() + 3f * strafe);
        }
    }

    // ================================================================== transitions
    void phaseTwo() {
        speak(6, 30, 4, true);
        still();
        if (t == 1) { poise = 0; waves.clear(); rotors.clear(); UraniumBosses.sound(l, pos(), "entity.wither.hurt", 4, 0.4f); }
        if (t == 15) crash(onFloor(pos()), 0.9);
        if (t < 30) face(5);
        if (t >= 34 && t < 58 && t % 5 == 0) {
            UraniumBosses.sound(l, pos(), "block.grindstone.use", 3, 0.5f + t / 100f);
            UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, UraniumBosses.local(pos(), yaw(), 1.6, 0.2, 3.6), 22, 0.4, 0.3);
            shake(0.3, 6);
        }
        if (t == 30) UraniumBosses.fx(l, UraniumBosses.IMPLODE, UraniumBosses.local(pos(), yaw(), 1, 0, 3.8), 12, 0, 0, 30, BLUE);
        if (t == 60) { // le tournevis sort, les demi-spheres claquent
            UraniumBosses.data(b, 1, 2);
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 9, 0, 0, 90, VIOLET);
            burst(VIOLET, 1.0);
            monoliths();
            terrainCd = 60;
            shadowCd = 420;
        }
        if (t > 60 && t < 112 && t % 12 == 0) { UraniumBosses.sound(l, pos(), "entity.lightning_bolt.thunder", 3, 0.7f); UraniumBosses.fx(l, UraniumBosses.PILLAR, UraniumBosses.local(pos(), yaw(), 0, 1.9, 8), 0.7, 60, 0, 10, VIOLET); shake(0.6, 10); }
        if (t == 122) swing(0.4f);
    }

    void burst(int c, double k) {
        Vec3 o = core();
        UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.9, 0, 0, 24, 0xF6ECFF);
        UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 1, 20 * k, 0, 20, c);
        UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 0.5, 13 * k, 0, 26, WHITE);
        UraniumBosses.fx(l, UraniumBosses.RING, pos(), 2, 36, 3, 26, c);
        UraniumBosses.fx(l, UraniumBosses.PILLAR, onFloor(pos()), 3.2, 80, 0, 50, c);
        UraniumBosses.fx(l, UraniumBosses.RAYS, o, 16, 0, 0, 60, WHITE);
        UraniumBosses.rocks(l, pos(), 7, 26, 34, rnd);
        shock(pos(), 4, 30, 0.8, DMG_RING, c);
        UraniumBosses.sound(l, pos(), "entity.ender_dragon.growl", 5, 0.45f);
        UraniumBosses.sound(l, pos(), "entity.warden.roar", 5, 0.45f);
        UraniumBosses.sound(l, pos(), "entity.generic.explode", 5, 0.45f);
        UraniumBosses.sound(l, pos(), "entity.warden.sonic_boom", 4, 0.5f);
        shake(2.8, 50);
        window(1);
        area(onFloor(pos()), 10, 8, 8, 2.4, 0.8, 60);
    }

    void phaseThree() {
        speak(10, 31, 4, true);
        still();
        if (t == 1) { poise = 0; waves.clear(); rotors.clear(); UraniumBosses.sound(l, pos(), "entity.wither.hurt", 4, 0.35f); }
        if (t == 16) crash(onFloor(pos()), 0.9);
        if (t < 30) face(5);
        if (t == 36) UraniumBosses.fx(l, UraniumBosses.IMPLODE, UraniumBosses.local(pos(), yaw(), 0.8, 0, 4.4), 18, 0, 0, 44, CRIMSON);
        if (t >= 38 && t < 80) {
            if (t % 7 == 0) { UraniumBosses.sound(l, pos(), "entity.iron_golem.damage", 4, 0.4f); UraniumBosses.sound(l, pos(), "entity.warden.heartbeat", 5, 0.5f + t / 90f); shake(0.2 + t / 120.0, 9); }
            if (t % 4 == 0) UraniumBosses.parts(l, ParticleTypes.LAVA, UraniumBosses.local(pos(), yaw(), 1.5, 0, 4.4), 6, 0.6, 0.1);
        }
        if (t == 80) {
            UraniumBosses.data(b, 1, 3);
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 10, 0, 0, 100, CRIMSON);
            burst(CRIMSON, 1.5);
            monoliths();
            novaCd = 200;
            crossCd = 560;
            terrainCd = 360;
            shadowCd = 700;
        }
        if (t > 84 && t < 130 && t % 6 == 0) drop();
        if (t == 142) { crash(onFloor(pos()), 1.8); shock(pos(), 4, 30, 0.75, DMG_RING, CRIMSON); window(2); area(onFloor(pos()), 7, 4, DMG_STOMP, 1.6, 0.7, 30); }
    }

    // ================================================================== mort
    @Override void finish() {
        speak(36, 15, 4, true);
        still();
        if (t == 1) {
            clear();
            b.setHealth(1);
            if (arena) UraniumBosses.later(2, () -> UraniumGroundZero.rebuild(l));
            UraniumBosses.sound(l, pos(), "entity.wither.death", 5, 0.4f);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.6, 0, 0, 14, WHITE);
            shake(1.2, 20);
        }
        if (t == 20) crash(onFloor(pos()), 1.2);
        if (t > 40 && t < 126 && t % (t < 90 ? 12 : 7) == 0) {
            UraniumBosses.sound(l, pos(), "entity.warden.heartbeat", 5, 0.4f + t / 160f);
            UraniumBosses.fx(l, UraniumBosses.RAYS, UraniumBosses.local(pos(), yaw(), 0.8, 0, 4.2), 5 + t / 20.0, 0, 0, 12, CRIMSON);
            shake(0.2 + t / 260.0, 9);
        }
        if (t == 126) {
            UraniumBosses.fx(l, UraniumBosses.RAYS, UraniumBosses.local(pos(), yaw(), 0.2, 0, 4.6), 22, 0, 0, 74, WHITE);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, onFloor(pos()), 2.6, 120, 0, 80, WHITE);
            UraniumBosses.fx(l, UraniumBosses.IMPLODE, UraniumBosses.local(pos(), yaw(), 0.2, 0, 4.6), 26, 0, 0, 70, 0x7FE0FF);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.5, 0, 0, 20, WHITE);
            UraniumBosses.sound(l, pos(), "block.beacon.activate", 5, 0.4f);
            UraniumBosses.sound(l, pos(), "entity.ender_dragon.death", 2, 0.7f);
        }
        if (t >= 196) {
            Vec3 o = pos().add(0, 4.4, 0);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 1, 0, 0, 50, WHITE);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 1, 36, 0, 40, 0x7FE0FF);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 0.5, 20, 0, 50, WHITE);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 40, 3, 40, 0x7FE0FF);
            UraniumBosses.parts(l, ParticleTypes.TOTEM_OF_UNDYING, o, 260, 1.8, 1.0);
            UraniumBosses.sound(l, pos(), "entity.generic.explode", 5, 0.4f);
            UraniumBosses.sound(l, pos(), "ui.toast.challenge_complete", 4, 0.7f);
            shake(2.2, 44);
            // le titre attend la fin de l'explosion : on voit la mort en entier
            UraniumBosses.later(26, () -> UraniumBosses.fx(l, UraniumBosses.TITLE, o, 12, 0, 0, 150, 0x9FDFFF));
            int n = 0;
            for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < 80 * 80 && !p.isSpectator()) n++;
            for (int i = 0; i < Math.max(1, n); i++) { loot("slotin_screwdriver", 1); loot("sleeping_core", 1); }
            loot("trinitite", 8 * Math.max(1, n));
            loot("plutoniumcore", 4);
            loot("enricheduranium", 24);
            ExperienceOrb.award(l, o, 3000);
            if (arena) {
                UraniumGroundZero.arm(l, false);
                UraniumBosses.later(70, () -> UraniumBossPortal.open(l, UraniumGroundZero.CENTER.add(0, 0, 14), 180, 0x7FE0FF, UraniumBossPortal.STYLE_RUFUS, () -> !l.players().isEmpty() && UraniumGroundZero.fight(l) == null, UraniumGroundZero::home));
            }
            dieNow();
        }
    }
}
