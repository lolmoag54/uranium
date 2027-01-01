package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.mcreator.uranium.UraniumClimate.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Controle automatique de la climatisation, compare aux valeurs d'une vraie installation. Ne fait rien sans la variable d'environnement URANIUM_CLIMATE_CHECK.
 * A lancer sur un monde jetable : URANIUM_CLIMATE_CHECK=1 ./gradlew runServer ; il batit ses salles dans le ciel, ecrit « CLIM CHECK » dans le journal et arrete le serveur.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumClimateCheck {
    private UraniumClimateCheck() {}
    private static final boolean RUN = System.getenv("URANIUM_CLIMATE_CHECK") != null;
    private static final int Y = 100, GAP = 48;
    private static final List<Runnable> TESTS = new ArrayList<>();
    private static int time, bad, next;
    private static ServerLevel l;
    private static Site s;

    private static void say(boolean ok, String what, String got) {
        if (!ok) bad++;
        UraniumMod.LOGGER.info("CLIM CHECK {} {}: {}", ok ? "ok  " : "FAIL", what, got);
    }
    private static void is(String what, boolean ok) { say(ok, what, String.valueOf(ok)); }
    /** Valeur mesuree, et fourchette d'une vraie installation. */
    private static void in(String what, double v, double lo, double hi) { say(v >= lo && v <= hi, what, String.format(Locale.ROOT, "%.2f (real: %.2f to %.2f)", v, lo, hi)); }

    private static void run(String c) { l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack().withSuppressedOutput(), c); }
    private static void put(BlockPos p, String id, Direction f) {
        BlockState b = UraniumReactor.block(id).defaultBlockState();
        if (f != null) b = b.hasProperty(BlockStateProperties.FACING) ? b.setValue(BlockStateProperties.FACING, f) : b.setValue(BlockStateProperties.HORIZONTAL_FACING, f);
        l.setBlock(p, b, 3);
    }
    private static void charge(BlockPos p) {
        var e = l.getCapability(Capabilities.Energy.BLOCK, p, null);
        if (e != null) try (var tx = Transaction.openRoot()) { e.insert(Integer.MAX_VALUE / 2, tx); tx.commit(); }
    }

    /** Une salle de 7 x 4 x 7, son unite dans le mur ouest, son groupe dehors. */
    private static final class Lab {
        final BlockPos o, unit, out;
        boolean power = true;
        Lab(String biome, int hour, int fires, String id) {
            int z = next++ * GAP;
            o = new BlockPos(8, Y, z + 8);
            unit = o.offset(0, 3, 4);
            out = o.offset(-3, 3, 4);
            run("fillbiome -12 " + (Y - 4) + " " + (z - 4) + " 27 " + (Y + 15) + " " + (z + 27) + " " + biome);
            run("time set " + hour);
            box(o);
            for (int i = 0; i < fires; i++) l.setBlock(o.offset(6, 1, 1 + i), Blocks.CAMPFIRE.defaultBlockState(), 3);
            put(unit, id, Direction.EAST);
            for (int x = 1; x < 3; x++) put(unit.west(x), UraniumClimate.LINE, null);
            put(out, UraniumClimate.OUTDOOR, Direction.WEST);
        }
        static void box(BlockPos o) {
            for (BlockPos p : BlockPos.betweenClosed(o, o.offset(8, 5, 8))) {
                BlockPos q = p.subtract(o);
                boolean wall = q.getX() % 8 == 0 || q.getY() % 5 == 0 || q.getZ() % 8 == 0;
                l.setBlock(p, (wall ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            }
        }
        Lab go(double seconds) {
            for (int i = 0; i < seconds * 20; i++) { if (power && i % 10 == 0) for (Outdoor x : List.copyOf(s.outdoors.values())) if (x.pos.distSqr(o) < 400) x.supply(l).forEach(UraniumClimateCheck::charge); s.tick(); }
            return this;
        }
        Indoor u() { return s.indoors.get(unit); }
        Room r() { return u().room; }
        Circuit c() { return u().circuit; }
        Outdoor x() { return s.outdoors.get(out); }
        Lab set(int mode, int t) { Indoor u = u(); u.mode = mode; u.setpoint = t; u.heating = mode == UraniumClimate.HEAT; return this; }
        Lab start(int mode, int t, double temp, double rh) { go(2); set(mode, t); r().temp = temp; r().vapor = rh * UraniumClimateR32.saturation(temp); return this; }
        boolean alarm(String text) { return s.alerts.values().stream().anyMatch(a -> a.text().contains(text)); }
    }
    private static Lab plains(int fires) { return new Lab("plains", 9000, fires, UraniumClimate.INDOOR); }

    private static void tests() {
        TESTS.add(() -> {
            in("humid air, g/kg at 25 C saturated", UraniumClimateR32.saturation(25), 19.5, 20.5);
            in("R32 pressure at 45 C, bar", UraniumClimateR32.pressure(45), 27.5, 28.5);
        });
        TESTS.add(() -> {
            Lab a = plains(4).start(UraniumClimate.COOL, 16, 27, 0.5);
            for (int i = 0; i < 60; i++) { a.r().temp = 27; a.r().vapor = 0.5 * UraniumClimateR32.saturation(27); a.go(1); } // 27 C et 50 % : conditions des essais normalises

            in("full load: outdoor air, C", a.c().ambient, 18, 28);
            in("full load: blown air minus room, K", a.r().temp - a.u().supply, 8, 15);
            in("full load: share of cold that dries the air", a.u().latent / a.u().cool, 0.1, 0.45);
            in("full load: evaporation, C", a.c().te, 2, 15);
            in("full load: condensation above outdoor air, K", a.c().tc - a.c().ambient, 6, 20);
            in("full load: COP", a.c().cop(), 3, 6);
            in("full load: water drained, L/h", a.u().drained(), 1, 9);
            in("energy paid against heat moved, first law", a.c().heat - a.c().cool - a.c().compressorKw, -0.01, 0.01);
            a.set(UraniumClimate.COOL, 22);
            double min = 99, max = -99, duty = 0;
            a.go(400);
            for (int i = 0; i < 300; i++) { a.go(1); min = Math.min(min, a.r().temp); max = Math.max(max, a.r().temp); duty += a.c().cop() / 300; }
            in("steady: lowest temperature for 22", min, 20.5, 22.5);
            in("steady: highest temperature for 22", max, 21.5, 23.5);
            in("steady: mean COP", duty, 3, 8);
            in("steady: humidity", a.r().humidity(), 0.3, 0.65);
        });
        TESTS.add(() -> {
            Lab a = new Lab("desert", 9000, 2, UraniumClimate.INDOOR).start(UraniumClimate.COOL, 22, 32, 0.3);
            a.go(60);
            in("desert: outdoor air, C", a.c().ambient, 36, 46);
            in("desert: COP", a.c().cop(), 2, 4);
            a.go(300);
            in("desert: room for 22", a.r().temp, 21, 23.5);
        });
        for (String b : new String[] { "plains", "snowy_plains" }) TESTS.add(() -> {
            l.setRainLevel(b.equals("plains") ? 0 : 1); // il neige : le givre se forme
            Lab a = new Lab(b, 21000, 0, UraniumClimate.INDOOR).start(UraniumClimate.HEAT, 24, 8, 0.6);
            boolean draft = false, ice = false;
            double hot = 0, n = 0, cop = 0, melt = 0;
            int count = 0;
            for (int i = 0; i < 1500; i++) {
                a.go(1);
                if (a.u().fanSpeed > 0.3 && a.u().supply < a.r().temp - 1) draft = true;
                if (a.c().defrost && !ice) count++;
                ice = a.c().defrost;
                if (ice) melt++;
                if (a.c().speed > 0.3 && !ice) { hot = Math.max(hot, a.u().supply); n++; cop += a.c().cop(); }
            }
            l.setRainLevel(0);
            in(b + " at night: outdoor air, C", a.c().ambient, b.equals("plains") ? 12 : -5, b.equals("plains") ? 18 : 4);
            in(b + " heating: room for 24", a.r().temp, 22, 25);
            in(b + " heating: hottest blown air, C", hot, 30, 50);
            in(b + " heating: COP", cop / Math.max(1, n), 2, b.equals("plains") ? 6 : 4.5);
            is(b + " heating: no cold draft", !draft);
            in(b + " heating: defrosts in " + 1500 * 16 / 3600 + " h", count, b.equals("plains") ? 0 : 1, b.equals("plains") ? 0 : 12);
            if (count > 0) in(b + " heating: minutes per defrost", melt * 16 / 60 / count, 2, 10);
        });
        TESTS.add(() -> {
            Lab a = new Lab("jungle", 9000, 0, UraniumClimate.INDOOR).start(UraniumClimate.DRY, 24, 25, 0.8);
            double low = 99;
            for (int i = 0; i < 600; i++) { a.go(1); low = Math.min(low, a.r().temp); }
            in("dry mode: humidity from 80%", a.r().humidity(), 0.4, 0.56);
            in("dry mode: lowest temperature, set 24", low, 20.5, 25);
            a.u().heating = true;
            a.go(1);
            is("dry mode never heats", !a.u().heating);
        });
        TESTS.add(() -> {
            Lab a = plains(0).start(UraniumClimate.FAN, 16, 28, 0.5);
            a.go(30);
            is("fan mode: air moves, compressor stopped", a.u().fanSpeed > 0.5 && a.c().speed == 0 && a.u().cool == 0);
            double[] sup = new double[4];
            a.set(UraniumClimate.COOL, 16);
            for (int f = 1; f < 4; f++) { a.u().fan = f; a.r().temp = 30; a.go(25); sup[f] = a.r().temp - a.u().supply; }
            say(sup[1] > sup[2] && sup[2] > sup[3], "slow fan blows colder air, K under the room", String.format(Locale.ROOT, "%.1f %.1f %.1f", sup[1], sup[2], sup[3]));
            a.u().fan = 3;
            a.u().filter = 0; a.r().temp = 30; a.go(30);
            double clean = a.c().cool;
            a.u().filter = 1; a.r().temp = 30; a.go(30);
            in("clogged filter: cold left", a.c().cool / clean, 0.75, 0.98);
            is("clogged filter: alarm", a.alarm("clean its filter"));
        });
        TESTS.add(() -> {
            Lab a = plains(4).start(UraniumClimate.AUTO, 22, 30, 0.5);
            a.go(300);
            is("auto: cools a hot room", a.r().temp < 24);
            for (int i = 0; i < 4; i++) l.setBlock(a.o.offset(6, 1, 1 + i), Blocks.AIR.defaultBlockState(), 3);
            a.r().temp = 12;
            a.go(300);
            say(a.c().reverse && a.r().temp > 20, "auto: heats a cold room", String.format(Locale.ROOT, "%.1f", a.r().temp));
            a.u().on = false;
            a.go(30);
            is("switched off: all stopped", a.c().speed == 0 && a.u().fanSpeed == 0);
            a.u().on = true; a.r().temp = 30; a.set(UraniumClimate.COOL, 20); a.go(40);
            a.power = false;
            l.setBlock(a.out, Blocks.AIR.defaultBlockState(), 3);
            a.go(3);
            is("no outdoor unit: unit stops, alarm", !a.u().running() && a.alarm("not linked"));
            put(a.out, UraniumClimate.OUTDOOR, Direction.WEST);
            a.go(20);
            is("no electricity: stops, alarm", !a.u().running() && a.alarm("no power"));
            a.power = true; a.r().temp = 30; a.go(40);
            is("electricity back: starts again", a.c().speed > 0);
            l.setBlock(a.o.offset(8, 2, 4), Blocks.AIR.defaultBlockState(), 3);
            a.go(12);
            is("open wall: alarm", a.r().open && a.alarm("not closed"));
        });
        TESTS.add(() -> { // eco, turbo, sauvegarde
            Lab a = plains(4).start(UraniumClimate.COOL, 20, 24, 0.5);
            a.u().eco = true;
            a.go(700);
            in("eco, empty room: settles near 20 + 3", a.r().temp, 22, 24.2);
            a.u().eco = false; a.r().temp = 32; a.u().boost = UraniumClimate.BOOST_TIME; a.go(20);
            double t = a.u().demand;
            in("turbo: demand", t, 1.5, 1.5);
            a.go(500);
            is("turbo: ends by itself", a.u().boost == 0);
            var tag = new net.minecraft.nbt.CompoundTag();
            a.u().filter = 0.4; a.u().eco = true; a.u().mode = UraniumClimate.DRY;
            a.u().write(tag);
            Indoor copy = new Indoor(a.unit, l.getBlockState(a.unit));
            copy.read(tag);
            is("settings and filter are saved", copy.filter == 0.4 && copy.eco && copy.mode == UraniumClimate.DRY);
        });
        for (int f : new int[] { UraniumClimate.F_FAN, UraniumClimate.F_PROBE, UraniumClimate.F_UNIT, UraniumClimate.F_COMM }) TESTS.add(() -> {
            Lab a = plains(4).start(UraniumClimate.COOL, 20, 28, 0.5).go(40);
            double before = a.u().cool;
            a.u().faults = f;
            a.r().temp = 28; a.go(60);
            double left = a.u().cool / before;
            String n = "fault, " + UraniumClimate.faultName(f, false);
            if (f == UraniumClimate.F_UNIT) is(n + ": stops", left == 0);
            else in(n + ": cold left", left, 0.02, 0.85);
            is(n + ": alarm", a.alarm(UraniumClimate.faultName(f, false)));
            a.u().faults = 0; a.r().temp = 28; a.go(60);
            in(n + ": repaired", a.u().cool / before, 0.8, 1.2);
        });
        for (int f : UraniumClimate.OUTDOOR_FAULTS) TESTS.add(() -> {
            Lab a = plains(4).start(UraniumClimate.COOL, 20, 28, 0.5).go(40);
            double before = a.u().cool, sum = 0, speed = a.c().speed;
            a.x().faults = f;
            a.go(20);
            for (int i = 0; i < 60; i++) { a.r().temp = 28; a.go(1); sum += a.u().cool / before / 60; }
            String n = "fault, " + UraniumClimate.faultName(f, true);
            if (f == UraniumClimate.F_COMPRESSOR) is(n + ": no cold", sum == 0);
            else if (f == UraniumClimate.F_LEAK) in(n + ": compressor works harder, times", a.c().speed / speed, 1.5, 3); // un groupe a moitie charge compense
            else in(n + ": cold left", sum, 0.02, 0.85);
            is(n + ": alarm", a.alarm(UraniumClimate.faultName(f, true)));
        });
        TESTS.add(() -> { // salle chaude a cote d'une salle froide, sur le meme circuit
            Lab a = plains(4).start(UraniumClimate.COOL, 20, 24, 0.5);
            BlockPos b = a.o.offset(-14, 0, 0), u = b.offset(8, 3, 4);
            Lab.box(b);
            put(u, UraniumClimate.INDOOR, Direction.WEST);
            for (int x = u.getX() + 1; x < a.out.getX(); x++) put(new BlockPos(x, u.getY(), u.getZ()), UraniumClimate.LINE, null);
            a.go(3);
            Indoor v = s.indoors.get(u);
            is("one circuit, two rooms", v.circuit == a.c() && v.room != a.r());
            v.mode = UraniumClimate.HEAT; v.setpoint = 26; v.heating = true; v.room.temp = 18;
            for (int i = 0; i < 60; i++) { a.r().temp = 24; v.room.temp = 18; a.go(1); }
            in("heat recovered from the cooled room, kW", a.c().recovered, 2, 15);
            in("heat recovery: COP", a.c().cop(), 5, 12);
        });
        TESTS.add(() -> {
            Lab a = plains(0).start(UraniumClimate.COOL, 16, 28, 0.5).go(40);
            double near = a.c().flow / a.c().speed;
            for (int z = 1; z < 30; z++) for (int x = 1; x < 3; x++) put(a.unit.offset(-x, 0, z), UraniumClimate.LINE, null);
            a.r().temp = 28; a.go(40);
            in("58 more pipes: refrigerant flow left", a.c().flow / a.c().speed / near, 0.85, 0.97);
        });
        TESTS.add(() -> {
            Lab a = new Lab("plains", 9000, 6, UraniumClimate.CEILING).start(UraniumClimate.COOL, 20, 32, 0.5);
            put(a.out.west(), UraniumClimate.OUTDOOR, Direction.WEST);
            a.go(40);
            in("ceiling unit, two outdoor units: kW", a.u().cool, 30, 55);
            in("ceiling unit: blown air minus room, K", a.r().temp - a.u().supply, 8, 16);
            a.go(400);
            in("ceiling unit: room for 20", a.r().temp, 18.5, 21.5);
        });
        TESTS.add(() -> { // centrale : on la batit, et six unites de plafond
            Lab a = new Lab("plains", 9000, 6, UraniumClimate.CEILING);
            l.setBlock(a.out, Blocks.AIR.defaultBlockState(), 3);
            for (int i = 1; i < 6; i++) { put(a.o.offset(i, 5, 2), UraniumClimate.CEILING, Direction.EAST); put(a.o.offset(i, 6, 2), UraniumClimate.LINE, null); }
            for (int z = 2; z < 5; z++) put(a.o.offset(0, 6, z), UraniumClimate.LINE, null);
            put(a.out, UraniumClimate.LINE, null);
            for (int y = 4; y < 7; y++) put(a.unit.west().atY(a.o.getY() + y), UraniumClimate.LINE, null);
            BlockPos c = a.out.offset(-1, 0, 0);
            Direction f = Direction.WEST;
            c = a.unit.offset(-8, 0, 0);
            put(c, UraniumClimate.PLANT, f);
            var k = UraniumMultiblocks.Kind.of(UraniumClimate.PLANT);
            for (int u = k.u0(); u < k.u1(); u++) for (int i = 0; i < k.depth(); i++) for (int r = k.r0(); r < k.r1(); r++) {
                if (i == 0 && u == 0 && r == 0) continue;
                String w = k.want(i, r, u);
                if (!w.isEmpty()) put(UraniumReactor.part(c, f, i, r, u), w.equals("shell") ? i == 0 && u == 1 ? k.port : k.casing() : w, null);
            }
            var m = UraniumMultiblocks.machine(l, c);
            UraniumMultiblocks.check(l, c, k, m);
            say(m.formed, "climate plant built", m.missing.toString());
            a.go(4);
            Outdoor x = s.outdoors.get(c);
            is("climate plant linked to the units", x != null && x.circuit == a.c() && a.c() != null);
            if (x == null || a.c() == null) return;
            for (Indoor v : x.circuit.indoors) { v.mode = UraniumClimate.COOL; v.setpoint = 16; }
            for (int i = 0; i < 40; i++) { a.r().temp = 30; a.go(1); }
            in("climate plant, " + x.circuit.indoors.size() + " ceiling units: kW", x.circuit.cool, 180, 300);
            in("climate plant: COP", x.circuit.cop(), 2.5, 6);
        });
        TESTS.add(() -> { // groupe enferme : il rend la chaleur a sa salle
            Lab a = plains(0);
            BlockPos b = a.o.offset(-11, 0, 0);
            Lab.box(b);
            l.setBlock(a.out, Blocks.AIR.defaultBlockState(), 3);
            BlockPos x = b.offset(7, 3, 4);
            put(x, UraniumClimate.OUTDOOR, Direction.WEST);
            put(x.east(), UraniumClimate.LINE, null);
            a.start(UraniumClimate.COOL, 16, 28, 0.5);
            a.go(3);
            double amb = s.outdoors.get(x).ambient;
            Indoor in = a.u();
            for (int i = 0; i < 60; i++) { a.r().temp = 28; a.go(1); }
            say(in.circuit != null && s.outdoors.get(x).ambient > amb + 5, "outdoor unit in a closed room heats it", String.format(Locale.ROOT, "air around it %.1f, then %.1f", amb, s.outdoors.get(x).ambient));
        });
        TESTS.add(() -> {
            Lab a = plains(0).start(UraniumClimate.FAN, 22, 60, 0.1);
            a.go(1);
            is("60 C: servers stopped, alarm", a.r().stage == 2 && a.alarm("overheated"));
            a.r().temp = 30; a.go(1);
            is("30 C: servers back", a.r().stage == 0);
        });
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        if (!RUN) return;
        l = e.getServer().overworld();
        time++;
        if (time == 20) {
            s = UraniumClimate.site(l);
            tests();
            run("weather clear");
            for (int x = -2; x < 2; x++) for (int z = -1; z < TESTS.size() * GAP / 16 + 3; z++) l.setChunkForced(x, z, true);
        }
        int n = time - 200;
        if (n < 0 || n % 5 != 0) return;
        if (n / 5 < TESTS.size()) try { TESTS.get(n / 5).run(); } catch (Exception x) { bad++; UraniumMod.LOGGER.error("CLIM CHECK FAIL", x); }
        else {
            UraniumMod.LOGGER.info("CLIM CHECK finished, {} failure(s)", bad);
            e.getServer().halt(false);
            time = Integer.MIN_VALUE;
        }
    }
}
