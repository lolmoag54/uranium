package net.mcreator.uranium;

import java.util.List;
import java.util.UUID;
import com.mojang.authlib.GameProfile;
import net.mcreator.uranium.UraniumStorage.CellSpec;
import net.mcreator.uranium.UraniumStorage.Key;
import net.mcreator.uranium.UraniumStorage.Network;
import net.mcreator.uranium.UraniumStorage.Networks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Controle automatique du datacenter : ne fait rien sans la variable d'environnement URANIUM_DC_CHECK.
 * A lancer sur un monde jetable : URANIUM_DC_CHECK=1 ./gradlew runServer ; il batit deux sites dans le ciel, verifie, ecrit « DC CHECK » dans le journal et arrete le serveur.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumDatacenterCheck {
    private UraniumDatacenterCheck() {}
    private static final boolean RUN = System.getenv("URANIUM_DC_CHECK") != null;
    private static final BlockPos A = new BlockPos(8, 200, 8), B = new BlockPos(1000, 200, 8);
    private static Key STONE; // cree au premier tick : les objets ne sont pas prets au chargement du mod
    private static int time, bad;

    private static void is(String what, Object got, Object want) {
        boolean ok = want.equals(got);
        if (!ok) bad++;
        UraniumMod.LOGGER.info("DC CHECK {} {}: {}{}", ok ? "ok  " : "FAIL", what, got, ok ? "" : ", expected " + want);
    }

    private static void put(ServerLevel l, BlockPos p, String id) { l.setBlock(p, UraniumReactor.block(id).defaultBlockState(), 3); }
    private static ItemStack thing(String id) { return new ItemStack(UraniumReactor.item(id)); }
    private static void use(ServerLevel l, FakePlayer p, ItemStack s, BlockPos at, net.minecraft.core.Direction side) {
        p.setItemInHand(InteractionHand.MAIN_HAND, s);
        p.gameMode.useItemOn(p, l, s, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at), side, at, false));
    }
    private static long stock(ServerLevel l, BlockPos p) { return Networks.get(l, p).contents().getOrDefault(STONE, 0L); }

    private static void site(ServerLevel l, BlockPos o) {
        for (int x = 0; x < 9; x++) { l.setChunkForced(o.getX() + x >> 4, o.getZ() >> 4, true); put(l, o.offset(x, -1, 0), "raised_floor"); }
        String[] row = {"storage_controller", "server_cabinet", "power_distribution_unit", "ops_console", "tape_library", "datacenter_link", "storage_terminal", "backup_generator"};
        for (int x = 0; x < row.length; x++) put(l, o.offset(x, 0, 0), row[x]);
        put(l, o.offset(1, 1, 0), UraniumDatacenter.FLUIDS);
        Container w = (Container) l.getBlockEntity(o.offset(1, 1, 0));
        for (int i = 0; i < 2; i++) w.setItem(i, thing("fluid_cell_1k"));
        Container c = (Container) l.getBlockEntity(o.east());
        String[] in = {"item_cell_1k", "item_cell_1k", "item_cell_1k", "raid_controller", "compression_module", "ups_module", "switch_module"};
        for (int i = 0; i < in.length; i++) c.setItem(i, thing(in[i]));
        ((Container) l.getBlockEntity(o.east(4))).setItem(0, thing("tape_cartridge"));
        UraniumDatacenter.push(l, o, 100_000);
        UraniumDatacenter.push(l, o.east(2), 400_000);
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        if (!RUN) return;
        ServerLevel l = e.getServer().overworld();
        time++;
        if (time == 20) { STONE = new Key(new ItemStack(Items.COBBLESTONE)); l.getChunk(A); l.getChunk(B); site(l, A); site(l, B); }
        if (time == 20) { lab(l); turbine(l); }
        if (time == 20) states();
        if (time == 120) try { turbineOn(l); } catch (Exception x) { bad++; UraniumMod.LOGGER.error("DC CHECK FAIL", x); }
        if (time == 60) try { order(l); } catch (Exception x) { bad++; UraniumMod.LOGGER.error("DC CHECK FAIL", x); }
        if (time == 100) try { first(l); } catch (Exception x) { bad++; UraniumMod.LOGGER.error("DC CHECK FAIL", x); }
        if (time == 180) try { second(l); } catch (Exception x) { bad++; UraniumMod.LOGGER.error("DC CHECK FAIL", x); }
        if (time == 280) {
            is("turbine rebuilt after a repair", part(l, T.offset(1, 0, 1)), "structure_part");
            is("generator drinks the stored crude oil", oil == 20_000 && Networks.get(l, A).liquids().getOrDefault("uranium:crude_oil", 0L) < oil, true);
            is("generator refills the PDU", UraniumDatacenter.fe(l, A.east(2)) > 1000, true);
            UraniumMod.LOGGER.info("DC CHECK finished, {} failure(s)", bad);
            e.getServer().halt(false);
        }
    }

    /** Un disque par etat : vide, entame, plus de place pour un type, plein, en panne. */
    static ItemStack[] disks() {
        ItemStack[] d = new ItemStack[5];
        long[][] fill = {{0, 0}, {3, 64}, {63, 1}, {1, 1_000_000}, {1, 64}}; // types, objets par type
        for (int i = 0; i < d.length; i++) {
            d[i] = thing("item_cell_1k");
            CellSpec x = UraniumStorage.cellSpec(d[i]);
            List<UraniumStorage.StoredItem> in = new java.util.ArrayList<>();
            for (var it : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                if (in.size() >= fill[i][0]) break;
                if (it != Items.AIR) in.add(new UraniumStorage.StoredItem(net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(new ItemStack(it)), Math.min(fill[i][1], (x.bytes() - x.bytesPerType()) * 8)));
            }
            if (!in.isEmpty()) d[i].set(UraniumStorage.CELL, new UraniumStorage.CellData(in, List.of(), List.of(), false, false));
        }
        UraniumDatacenter.mark(d[4], true);
        return d;
    }

    private static void states() {
        StringBuilder s = new StringBuilder();
        for (ItemStack d : disks()) s.append(UraniumDatacenter.state(d, 1));
        is("disk lights: empty, in use, types full, full, failed", s.toString(), "eonfx");
        is("a full disk has room again with compression", UraniumDatacenter.state(disks()[3], 1.5), 'o');
        is("a module is not a disk", UraniumDatacenter.state(thing("raid_controller"), 1), '.');
    }

    /** Turbine a vapeur : elle se ferme en un seul modele, garde ses ports, tourne, et rend ses blocs quand on en casse un. */
    private static final BlockPos T = new BlockPos(8, 200, 120);
    private static String part(ServerLevel l, BlockPos p) { return UraniumReactor.path(l.getBlockState(p)); }

    private static void turbine(ServerLevel l) {
        for (int z = 0; z < 6; z++) for (int x = -1; x <= 1; x++) l.setChunkForced(T.getX() + x * 16 >> 4, T.getZ() + z * 16 - 32 >> 4, true);
        for (int z = 0; z < 5; z++) for (int y = -1; y <= 1; y++) for (int x = -1; x <= 1; x++)
            put(l, T.offset(x, y, z), x != 0 || y != 0 ? z == 4 && y == 0 ? x < 0 ? "turbine_condenser" : "turbine_power_port" : "turbine_casing" : z == 0 ? "turbine_controller" : z == 4 ? "turbine_inlet" : "turbine_rotor");
        put(l, T.south(5), "reactor");
        l.getBlockEntity(T.south(5)).getPersistentData().putDouble("rcTank", 16_000);
    }

    private static void turbineOn(ServerLevel l) {
        UraniumReactor.Turbine t = UraniumReactor.turbine(l, T);
        is("turbine complete: one model, real ports", t.formed + " " + part(l, T.offset(1, 0, 1)) + " " + part(l, T.south(2)) + " " + part(l, T.offset(-1, 0, 4)) + " " + part(l, T.offset(1, 0, 4)) + " " + part(l, T.south(4)), "true structure_part structure_part turbine_condenser turbine_power_port turbine_inlet");
        is("turbine: every block kept in memory", UraniumReactor.path(UraniumStructures.real(l, T.south(2))) + " " + UraniumReactor.path(UraniumStructures.real(l, T.offset(1, 1, 1))), "turbine_rotor turbine_casing");
        is("turbine turns and gives power", t.rpm > 60 && UraniumDatacenter.fe(l, T.offset(1, 0, 4)) > 0, true);
        l.destroyBlock(T.offset(1, 1, 2), true);
        UraniumBosses.later(30, () -> {
            is("turbine broken: its blocks come back", part(l, T.south(2)) + " " + UraniumReactor.is(l.getBlockState(T.south(2)), "formed") + " " + part(l, T.offset(-1, -1, 0)) + " " + UraniumReactor.turbine(l, T).formed, "turbine_rotor false turbine_casing false");
            is("one casing dropped", l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(T.offset(1, 1, 2)).inflate(3).expandTowards(0, -60, 0)).size(), 1); // elle tombe dans le vide
            put(l, T.offset(1, 1, 2), "turbine_glass");
        });
    }

    /** Baie de calcul sur la PDU du site A, et une petite salle fermee avec une baie et une machine. */
    private static final BlockPos R = A.offset(2, 1, 0), LAB = new BlockPos(8, 200, 60);

    private static void lab(ServerLevel l) {
        put(l, R, "server_rack");
        Container c = (Container) l.getBlockEntity(R);
        for (int i = 0; i < 8; i++) c.setItem(i, thing(i < 2 ? "plutonium_cpu" : i < 4 ? "uranium_gpu" : "thorium_ram"));
        ItemStack pattern = thing("encoded_pattern");
        pattern.set(UraniumStorage.PATTERN, new UraniumStorage.PatternData(List.of(new UraniumStorage.FilterEntry(0, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(new ItemStack(Items.OAK_LOG)))),
                net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(new ItemStack(Items.OAK_PLANKS, 4))));
        c.setItem(UraniumRack.PATTERNS, pattern);
        ItemStack acid = thing("encoded_pattern"); // une recette au seau d'eau
        acid.set(UraniumStorage.PATTERN, new UraniumStorage.PatternData(List.of(entry(0, Items.WATER_BUCKET), entry(1, Items.GUNPOWDER), entry(2, Items.GUNPOWDER)), net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(thing("sulfuricacid_bucket"))));
        c.setItem(UraniumRack.PATTERNS + 1, acid);
        for (BlockPos p : BlockPos.betweenClosed(LAB.offset(-3, -1, -3), LAB.offset(3, 3, 3))) {
            l.setChunkForced(p.getX() >> 4, p.getZ() >> 4, true);
            boolean wall = Math.abs(p.getX() - LAB.getX()) == 3 || Math.abs(p.getZ() - LAB.getZ()) == 3 || p.getY() == LAB.getY() - 1 || p.getY() == LAB.getY() + 3;
            if (wall) l.setBlock(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        }
        put(l, LAB, "server_rack");
        put(l, LAB.east(2), "crusher");
        put(l, LAB.offset(2, 1, 0), "crusher_drum"); // sa coque complete
        UraniumDatacenter.push(l, LAB, 4000);
    }

    private static UraniumStorage.FilterEntry entry(int slot, net.minecraft.world.item.Item i) { return new UraniumStorage.FilterEntry(slot, net.minecraft.world.item.ItemStackTemplate.fromNonEmptyStack(new ItemStack(i))); }

    private static void order(ServerLevel l) {
        Network n = Networks.get(l, A);
        Container fc = (Container) l.getBlockEntity(A.offset(1, 1, 0));
        is("a fluid cell only fits the fluid cabinet", UraniumDatacenter.fits(fc, 12, UraniumDatacenter.wet(fc), thing("fluid_cell_1k")) && !UraniumDatacenter.fits(fc, 12, false, thing("fluid_cell_1k")) && !UraniumDatacenter.fits(fc, 12, true, thing("item_cell_1k")), true);
        is("water stored", n.insertFluid("minecraft:water", 500_000, false), 500_000L);
        Networks.get(l, B).insertFluid("minecraft:water", 1000, false);
        n.insert(new Key(new ItemStack(Items.GUNPOWDER)), 8, false);
        is("bucket recipe accepted without any bucket", UraniumStorage.Crafting.request(new UUID(0, 1), n, new Key(thing("sulfuricacid_bucket")), 4).getString().startsWith("Crafting 4x"), true);
        UraniumClimate.Rack k = UraniumRack.at(l, R), w = UraniumRack.at(l, LAB);
        is("rack on the network, fed by the PDU", n.racks.contains(R) && UraniumDatacenter.fe(l, R) > 10_000 && k.running(), true);
        is("controller fed by the PDU", UraniumDatacenter.fe(l, A) > 5000, true);
        is("tiers of its parts", k.cpus + " " + k.gpus + " " + k.rams, "10 4 4");
        is("speed with its CPUs", UraniumRack.speed(k, UraniumRack.CRAFT), 6);
        is("makers without any assembler", UraniumRack.makers(n).size(), 6);
        is("pattern of the rack known", n.patterns().containsKey(new Key(new ItemStack(Items.OAK_PLANKS))), true);
        n.insert(new Key(new ItemStack(Items.OAK_LOG)), 100, false);
        is("virtual crafting accepted", UraniumStorage.Crafting.request(new UUID(0, 0), n, new Key(new ItemStack(Items.OAK_PLANKS)), 400).getString().startsWith("Crafting 400x"), true);
        w.task = UraniumRack.OVERCLOCK;
        is("bare rack does the minimum", UraniumRack.speed(w, UraniumRack.OVERCLOCK), 1);
        is("a part only fits its own slot", UraniumRack.fits(0, thing("plutonium_gpu")) || UraniumRack.fits(UraniumRack.PATTERNS, thing("blank_pattern")), false);
    }

    /** Le reste des taches, avant la coupure de courant. */
    private static void racks(ServerLevel l) {
        Network n = Networks.get(l, A);
        Container c = (Container) l.getBlockEntity(A.east());
        UraniumClimate.Rack k = UraniumRack.at(l, R);
        is("400 planks crafted by the rack alone in 2 s", n.extract(new Key(new ItemStack(Items.OAK_PLANKS)), 1000, false), 400L);
        is("logs used", n.extract(new Key(new ItemStack(Items.OAK_LOG)), 1000, true), 0L);
        long drunk = 500_000 - n.extractFluid("minecraft:water", 1_000_000, true);
        is("4 buckets of acid poured from the cells", n.extract(new Key(thing("sulfuricacid_bucket")), 100, false), 4L);
        is("no empty bucket appeared", n.extract(new Key(new ItemStack(Items.BUCKET)), 100, true), 0L);
        is("water: 4 buckets, plus the cooling", drunk > 4000 && n.wet >= l.getGameTime() && n.flow > 0, true);
        is("cooling leaves a lone bucket alone", Networks.get(l, B).liquids().get("minecraft:water"), 1000L);
        double cold = UraniumDatacenter.chill(l, A.east());
        n.wet = 0;
        is("6 C cooler with water", cold - UraniumDatacenter.chill(l, A.east()), 6.0);
        k.task = UraniumRack.REPAIR;
        is("no job left for autocrafting", UraniumRack.canCraft(n), false);
        UraniumDatacenter.fail(l, A.east(), l.getBlockEntity(A.east()), 2, "check");
        int steps = 0;
        while (UraniumDatacenter.failed(c.getItem(2)) && steps++ < 1000) UraniumRack.work(l, k);
        is("disk repaired by the rack, half seconds", steps, 200);
        k.task = UraniumRack.REBUILD;
        is("faster rebuild", UraniumRack.speed(n, UraniumRack.REBUILD, 12), 3);
        k.task = UraniumRack.CRAFT;
        is("machine overclocked in its room", UraniumReactor.data(l, LAB.east(2)).getIntOr("mbOver", 0), 1);
        k.load = 100;
        is("a fixed load works for nobody", UraniumRack.makers(n).size() + UraniumRack.rounds(null, n), 0);
        k.load = -1;
        l.destroyBlock(LAB, true);
        is("a bare rack is gone from its room", UraniumRack.at(l, LAB) == null, true);
    }

    private static void first(ServerLevel l) {
        racks(l);
        BlockEntity be = l.getBlockEntity(A.east());
        Container c = (Container) be;
        Network n = Networks.get(l, A);
        is("network online", n.online(), true);
        is("cabinet lit by the PDU", UraniumDatacenter.on(be), true);
        is("UPS charged", UraniumDatacenter.fe(l, A.east()) > 90_000, true);
        is("capacity, RAID and compression", n.totals()[1], 3 * (long) (1024 * 0.75 * 1.5) + 2 * 1024);
        is("bus budget with a switch", UraniumDatacenter.budget(n, A), 32);
        is("insert", n.insert(STONE, 5000, false), 5000L);
        is("stored on disk 1", CellSpec.data(c.getItem(0)).items().size(), 1);
        UraniumDatacenter.fail(l, A.east(), be, 0, "check");
        is("RAID hides one failure", stock(l, A), 5000L);
        c.setItem(3, ItemStack.EMPTY);
        is("offline without RAID", stock(l, A), 0L);
        c.setItem(3, thing("raid_controller"));
        for (int i = 0; i < UraniumDatacenter.REBUILD; i++) UraniumDatacenter.rebuild(l, A.east(), be, n);
        is("rebuilt, nothing lost", stock(l, A), 5000L);
        is("old disk empty, still failed", UraniumDatacenter.blank(c.getItem(0)) && UraniumDatacenter.failed(c.getItem(0)), true);
        UraniumDatacenter.mark(c.getItem(0), false);
        is("repaired disk is like new", ItemStack.isSameItemSameComponents(c.getItem(0), thing("item_cell_1k")), true);
        BlockEntity lib = l.getBlockEntity(A.east(4));
        is("archive", UraniumDatacenter.archive(n, lib, STONE, 3000), 3000L);
        is("disks after archive", stock(l, A), 2000L);
        is("recall", UraniumDatacenter.recall(n, lib, STONE, 512), 512L);
        is("disks and tape", stock(l, A) + UraniumDatacenter.archived(n).get(STONE), 5000L);

        FakePlayer p = new FakePlayer(l, new GameProfile(UUID.fromString("00000000-0000-0000-0000-00000000dc01"), "DcCheck"));
        CompoundTag conf = UraniumDatacenter.edit(n);
        conf.putBoolean("locked", true);
        long[] got = new long[1];
        for (int lv = 0; lv <= 3; lv++) {
            UraniumDatacenter.grant(conf, p.getUUID().toString(), "DcCheck", lv);
            UraniumDatacenter.as(p, () -> got[0] = n.extract(STONE, 10, false));
            is("take at level " + lv, got[0], lv >= 3 ? 10L : 0L);
            UraniumDatacenter.as(p, () -> got[0] = n.insert(STONE, 10, false));
            is("store at level " + lv, got[0], lv >= 2 ? 10L : 0L);
        }
        is("buses are not limited", n.extract(STONE, 1, true), 1L);
        is("history lines", UraniumDatacenter.conf(n).getListOrEmpty("log").size(), 2);
        put(l, A.west(), "storage_controller");
        is("a second controller does not unlock", UraniumDatacenter.access(Networks.get(l, A), p), 3);
        l.removeBlock(A.west(), false);
        // de vrais clics, par le meme chemin qu'un joueur
        p.setData(UraniumTechTree.TechTreeCommon.UNLOCKED, new java.util.HashSet<>(UraniumTechTree.TechTree.BY_ID.keySet()));
        UraniumDatacenter.grant(conf, p.getUUID().toString(), "DcCheck", 1);
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        p.snapTo(A.getX() + 4.5, A.getY(), A.getZ() + 2.5);
        is("a reader cannot break the cabinet", p.gameMode.destroyBlock(A.east()) || l.getBlockState(A.east()).isAir(), false);
        use(l, p, new ItemStack(UraniumReactor.item("export_bus")), A.east().below(), net.minecraft.core.Direction.SOUTH);
        is("a reader cannot plug a bus", l.getBlockState(A.east().below().south()).isAir(), true);
        UraniumDatacenter.grant(conf, p.getUUID().toString(), "DcCheck", 4);
        use(l, p, new ItemStack(UraniumReactor.item("export_bus")), A.east().below(), net.minecraft.core.Direction.SOUTH);
        is("an administrator plugs it", l.getBlockState(A.east().below().south()).isAir(), false);
        is("and removes it", p.gameMode.destroyBlock(A.east().below().south()), true);
        security(l, p, n);
        conf.putBoolean("locked", false);
        UraniumDatacenter.fail(l, A.east(), be, 1, "check");
        use(l, p, thing("disk_repair_kit"), A.east(), net.minecraft.core.Direction.SOUTH);
        is("repair kit", UraniumDatacenter.failed(c.getItem(1)), false);
        use(l, p, new ItemStack(Items.DIAMOND), A.east(3), net.minecraft.core.Direction.SOUTH);
        is("console watches the item", UraniumDatacenter.conf(n).getListOrEmpty("rules").size(), 1);
        ItemStack key = thing("site_link_key");
        use(l, p, key, B.east(5), net.minecraft.core.Direction.SOUTH);
        use(l, p, key, A.east(5), net.minecraft.core.Direction.SOUTH);
        is("site link key pairs both ends", UraniumDatacenter.joined(l, A.east(5)) != null && UraniumDatacenter.joined(l, B.east(5)) != null, true);

        is("site link reads the other base", stock(l, B), stock(l, A));
        is("take through the link", Networks.get(l, B).extract(STONE, 100, false), 100L);
        is("both sites agree", stock(l, B), stock(l, A));
        // coupure : la PDU et la baie du site A tombent a zero
        UraniumDatacenter.pull(l, A.east(2), 400_000);
        UraniumDatacenter.pull(l, A.east(), 400_000);
        got[0] = stock(l, A);
        kept = got[0];
    }

    private static long kept;

    // ------------------------------------------------------------------ securite : une salle a part, son proprietaire et un voleur
    private static final BlockPos S = new BlockPos(8, 200, 40), DOOR = S.offset(1, 0, 1), VAULT = S.offset(-1, 0, 1), LASER = S.offset(0, 0, 6);
    private static boolean open(ServerLevel l, BlockPos p) { return UraniumReactor.is(l.getBlockState(p), "open") && UraniumReactor.is(l.getBlockState(p.above()), "open"); }
    private static boolean lit(ServerLevel l, BlockPos p) { return UraniumReactor.is(l.getBlockState(p), "lit"); }

    private static ItemStack signed(ServerLevel l, FakePlayer p) {
        ItemStack b = thing("access_badge");
        p.setItemInHand(InteractionHand.MAIN_HAND, b);
        p.gameMode.useItem(p, l, b, InteractionHand.MAIN_HAND);
        return b;
    }

    private static void security(ServerLevel l, FakePlayer p, Network n) {
        var up = net.minecraft.core.Direction.UP;
        var south = net.minecraft.core.Direction.SOUTH;
        FakePlayer thief = new FakePlayer(l, new GameProfile(UUID.fromString("00000000-0000-0000-0000-00000000dc02"), "Thief"));
        thief.setData(UraniumTechTree.TechTreeCommon.UNLOCKED, new java.util.HashSet<>(UraniumTechTree.TechTree.BY_ID.keySet()));
        for (FakePlayer q : List.of(p, thief)) { q.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); q.snapTo(S.getX() + 0.5, S.getY(), S.getZ() + 3.5); }
        for (BlockPos q : BlockPos.betweenClosed(S.offset(-4, -1, -1), S.offset(4, -1, 7))) { l.setChunkForced(q.getX() >> 4, q.getZ() >> 4, true); l.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3); }
        ItemStack badge = signed(l, p), stolen = signed(l, thief);
        is("badge signed", UraniumDatacenter.tag(badge).getStringOr("dcName", ""), "DcCheck");

        use(l, p, thing("badge_door"), DOOR.below(), up);
        is("a real door, two halves", UraniumReactor.path(l.getBlockState(DOOR)).equals("badge_door") && UraniumReactor.path(l.getBlockState(DOOR.above())).equals("badge_door"), true);
        use(l, p, ItemStack.EMPTY, DOOR, south);
        is("shut without badge", open(l, DOOR), false);
        use(l, thief, stolen, DOOR, south);
        is("shut for a stranger", open(l, DOOR), false);
        thief.setShiftKeyDown(true);
        use(l, thief, stolen, DOOR.above(), south);
        thief.setShiftKeyDown(false);
        use(l, thief, stolen, DOOR, south);
        is("a stranger cannot add himself", open(l, DOOR), false);
        use(l, p, badge, DOOR, south);
        is("open for its owner", open(l, DOOR), true);
        use(l, p, badge, DOOR, south);
        p.setShiftKeyDown(true);
        use(l, p, stolen, DOOR.above(), south);
        p.setShiftKeyDown(false);
        use(l, thief, stolen, DOOR.above(), south);
        is("open for an accepted badge", open(l, DOOR), true);
        thief.gameMode.destroyBlock(DOOR.above());
        is("only the owner breaks it", l.getBlockState(DOOR.above()).isAir(), false);

        for (int y = 0; y < 2; y++) use(l, p, thing("armored_wall"), S.above(y - 1), up);
        is("armored wall placed", UraniumReactor.path(l.getBlockState(S.above())), "armored_wall");
        thief.gameMode.destroyBlock(S);
        is("wall keeps the thief out", UraniumReactor.path(l.getBlockState(S)), "armored_wall");
        use(l, p, thing("badge_reader"), S.above(), south);
        use(l, p, thing("keypad"), S, south);
        use(l, p, thing("armored_door"), VAULT.below(), up);
        BlockPos reader = S.offset(0, 1, 1), pad = S.offset(0, 0, 1);
        l.setBlock(VAULT.west(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        is("armored door deaf to redstone", open(l, VAULT), false);
        use(l, thief, stolen, reader, south);
        is("reader refuses", lit(l, reader), false);
        use(l, p, badge, reader, south);
        is("reader: signal, and the armored door opens", lit(l, reader) && l.hasNeighborSignal(reader.east()) && open(l, VAULT), true);
        UraniumSecurity.lit(l, reader, false);
        is("then closes", open(l, VAULT), false);
        use(l, thief, ItemStack.EMPTY, pad, south);
        UraniumSecurity.typed(thief, new UraniumSecurity.Code(pad.asLong(), "9999"));
        is("a stranger does not choose the code", UraniumSecurity.card(l, pad).getStringOr("c", ""), "");
        use(l, p, ItemStack.EMPTY, pad, south);
        UraniumSecurity.typed(p, new UraniumSecurity.Code(pad.asLong(), "4821"));
        UraniumSecurity.typed(thief, new UraniumSecurity.Code(pad.asLong(), "4821"));
        is("right code: signal, and the armored door opens", lit(l, pad) && open(l, VAULT), true);
        UraniumSecurity.lit(l, pad, false);
        for (int i = 0; i < 3; i++) UraniumSecurity.typed(thief, new UraniumSecurity.Code(pad.asLong(), "000" + i));
        UraniumSecurity.typed(thief, new UraniumSecurity.Code(pad.asLong(), "4821"));
        is("three mistakes lock the keypad", lit(l, pad), false);

        for (int x : new int[] {-3, 3}) l.setBlock(LASER.offset(x, 0, 0), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        use(l, p, thing("laser_emitter"), LASER.west(3), net.minecraft.core.Direction.EAST);
        use(l, p, thing("laser_emitter"), LASER.east(3), net.minecraft.core.Direction.WEST);
        use(l, p, thing("security_siren"), LASER.east(3), south);
        use(l, p, thing("security_camera"), LASER.west(3), south);
        is("beam between two emitters", LASER.east(2).equals(UraniumSecurity.mate(l, LASER.west(2), net.minecraft.core.Direction.EAST)), true);
        is("camera on the console, for its owner only", UraniumSecurity.cameras(l, A.east(3), n, p).size(), 1);
        CompoundTag conf = UraniumDatacenter.edit(n);
        conf.putBoolean("locked", false);
        is("not for a stranger", UraniumSecurity.cameras(l, A.east(3), n, thief).size(), 0);
        conf.putBoolean("locked", true);
        thief.snapTo(LASER.getX() + 0.5, LASER.getY(), LASER.getZ() + 0.5);
        thief.setInvulnerable(true);
        l.addNewPlayer(thief); // le faisceau cherche de vrais joueurs dans le monde
        intruder = thief;
        well(l);
        liquids(l);

        l.setBlock(FACE.north(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        use(l, p, thing("face_reader"), FACE.north(), south);
        guest = new FakePlayer(l, new GameProfile(UUID.fromString("00000000-0000-0000-0000-00000000dc03"), "Guest"));
        guest.setData(UraniumTechTree.TechTreeCommon.UNLOCKED, new java.util.HashSet<>(UraniumTechTree.TechTree.BY_ID.keySet()));
        guest.snapTo(FACE.getX() + 0.5, FACE.getY() - 1, FACE.getZ() + 1.8, 0, 0);
        is("face reader: back turned", UraniumSecurity.facing(l, FACE, l.getBlockState(FACE), guest), false);
        guest.snapTo(FACE.getX() + 0.5, FACE.getY() - 1, FACE.getZ() + 1.8, 180, 0);
        is("face reader: looking at it", UraniumSecurity.facing(l, FACE, l.getBlockState(FACE), guest), true);
        ItemStack face = signed(l, guest);
        is("face reader: unknown face", UraniumSecurity.knows(l, FACE, guest.getUUID().toString()), false);
        p.setShiftKeyDown(true);
        use(l, p, face, FACE, south);
        p.setShiftKeyDown(false);
        is("face reader: added by its owner", UraniumSecurity.knows(l, FACE, guest.getUUID().toString()), true);
        guest.setInvulnerable(true);
        guest.setNoGravity(true);
        l.addNewPlayer(guest);

        BlockPos tray = S.offset(-3, 0, 3);
        for (BlockPos q : List.of(tray, tray.east())) put(l, q, q.equals(tray) ? "cable_tray" : "raised_floor");
        ItemStack bricks = new ItemStack(net.minecraft.world.item.Items.BRICKS, 5);
        use(l, p, bricks, tray, south);
        use(l, p, bricks, tray.east(), south);
        var brick = net.minecraft.world.level.block.Blocks.BRICKS.defaultBlockState();
        is("camouflage: looks like bricks, none spent", brick.equals(UraniumCamo.worn(l, tray)) && brick.equals(UraniumCamo.worn(l, tray.east())) && bricks.getCount() == 5, true);
        is("camouflaged tray is a full cube", l.getBlockState(tray).getShape(l, tray).bounds().minY, 0.0);
        use(l, p, bricks, tray, south);
        is("same block again: placed", l.getBlockState(tray.south()).is(net.minecraft.world.level.block.Blocks.BRICKS), true);
        use(l, p, thing("server_cabinet"), tray.east(), up);
        is("a machine is placed, never worn", UraniumReactor.path(l.getBlockState(tray.east().above())) + " " + brick.equals(UraniumCamo.worn(l, tray.east())), "server_cabinet true");
        var saved = l.getBlockEntity(tray).saveWithFullMetadata(l.registryAccess());
        is("camouflage saved", net.minecraft.world.level.block.entity.BlockEntity.loadStatic(tray, l.getBlockState(tray), saved, l.registryAccess()) instanceof UraniumCamo.Skin k && brick.equals(k.look), true);
        p.setShiftKeyDown(true);
        use(l, p, ItemStack.EMPTY, tray, south);
        p.setShiftKeyDown(false);
        is("sneak, empty hand: own look back", UraniumCamo.worn(l, tray) == null, true);
    }

    /** Pompe hors gisement : le petrole verse a 14 blocs sous la gaine se vide, un seau par source. */
    private static void well(ServerLevel l) {
        BlockPos w = S.offset(0, 60, 0), deep = w.below(14);
        for (BlockPos q : BlockPos.betweenClosed(deep.offset(-2, -1, -2), deep.offset(2, 0, 2))) l.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        for (int x = 0; x < 2; x++) put(l, deep.east(x), "crude_oil");
        UraniumOil.Net net = new UraniumOil.Net();
        net.pool = UraniumOil.pool(l, w);
        is("pumpjack finds oil 14 blocks below", net.pool.size(), 2);
        CompoundTag d = new CompoundTag();
        int mb = 0;
        while (mb < 9000 && UraniumOil.draw(l, net, d, 20)) mb += 20;
        is("one bucket per oil block, then dry", mb + " " + l.getBlockState(deep).isAir() + " " + UraniumOil.pool(l, w).size(), "2000 true 0");
    }

    /** Tous les liquides du jeu entrent dans une cellule, et le brut d'un pumpjack arrive par pipeline a la baie. */
    private static void liquids(ServerLevel l) {
        ItemStack cell = thing("fluid_cell_1m");
        CellSpec spec = UraniumStorage.cellSpec(cell);
        int all = 0, kept = 0;
        for (var f : net.minecraft.core.registries.BuiltInRegistries.FLUID) {
            if (f == net.minecraft.world.level.material.Fluids.EMPTY || !f.defaultFluidState().isSource()) continue;
            all++;
            String id = UraniumStorage.fluidId(f);
            if (spec.insertFluid(cell, id, 1000, false) == 1000 && spec.extractFluid(cell, id, 1000, true) == 1000) kept++;
        }
        is("every liquid fits in a fluid cell (water, lava, crude oil, acid)", all >= 4 && kept == all, true);
        BlockPos cab = null;
        for (BlockPos q : BlockPos.betweenClosed(A.offset(-6, -2, -6), A.offset(8, 3, 8))) if (UraniumReactor.path(l.getBlockState(q)).equals("fluid_cabinet")) cab = q.immutable();
        is("fluid cabinet on the site", cab != null, true);
        if (cab == null) return;
        BlockPos up = cab.above();
        var was = l.getBlockState(up);
        var was2 = l.getBlockState(up.above());
        for (int y = 0; y < 2; y++) put(l, up.above(y), "oil_pipeline");
        UraniumOil.Net way = new UraniumOil.Net();
        UraniumOil.follow(l, way, java.util.Set.of(up.above()));
        long before = Networks.get(l, A).liquids().getOrDefault("uranium:crude_oil", 0L);
        int sent = UraniumOil.store(l, way, 3000);
        is("pumpjack oil reaches the cells by pipeline", sent + " " + (Networks.get(l, A).liquids().getOrDefault("uranium:crude_oil", 0L) - before), "3000 3000");
        Networks.get(l, A).extractFluid("uranium:crude_oil", 3000, false);
        var north = net.minecraft.core.Direction.NORTH;
        l.setBlock(cab.south(), UraniumReactor.face(UraniumReactor.block("import_bus").defaultBlockState(), north), 3);
        put(l, cab.south(2), "oil_pipeline");
        l.setBlock(cab.north(), UraniumReactor.face(UraniumReactor.block("export_bus").defaultBlockState(), north.getOpposite()), 3);
        put(l, cab.north(2), "oil_generator");
        way = new UraniumOil.Net();
        UraniumOil.follow(l, way, java.util.Set.of(cab.south(2)));
        is("or through an import bus", UraniumOil.store(l, way, 2000), 2000);
        var bus = l.getBlockEntity(cab.north());
        UraniumStorage.savePart(bus, UraniumStorage.partOf(bus).withFilter(List.of(entry(0, net.mcreator.uranium.init.UraniumModItems.CRUDE_OIL_BUCKET.get()))));
        UraniumStorage.Pipes.tick(l, Networks.get(l, A), new UraniumStorage.Bus(bus), cab.north());
        is("export bus: stored oil into a generator", l.getBlockEntity(cab.north(2)).getPersistentData().getIntOr("pwOil", 0), 1000);
        for (int z : new int[] {-2, -1, 1, 2}) l.removeBlock(cab.south(z), false);
        Networks.get(l, A).extractFluid("uranium:crude_oil", 1000, false);
        l.setBlock(up.above(), was2, 3);
        l.setBlock(up, was, 3);
    }

    private static final BlockPos FACE = S.offset(3, 1, 1);
    private static FakePlayer guest;

    private static FakePlayer intruder;
    private static long oil;

    private static void second(ServerLevel l) {
        is("cabinet dark after the cut", UraniumDatacenter.on(l.getBlockEntity(A.east())), false);
        is("its disks are offline, the two fluid cells live on their own reserve", Networks.get(l, A).local().size(), 2);
        List<String> al = UraniumDatacenter.alerts(l, Networks.get(l, A));
        is("alert raised", al.stream().anyMatch(s -> s.startsWith("2Cabinet without power")), true);
        Container c = (Container) l.getBlockEntity(A.east());
        long sum = 0;
        for (int i = 0; i < 3; i++) for (var s : CellSpec.data(c.getItem(i)).items()) sum += s.count();
        is("content still on the disks", sum, kept);
        is("door closed by itself", open(l, DOOR), false);
        is("laser cut: redstone, siren and console alert", lit(l, LASER.west(2)) + " " + lit(l, LASER.offset(3, 0, 1)) + " " + al.stream().anyMatch(s -> s.startsWith("2Intruder: Thief")), "true true true");
        is("face reader: signal for a known face", lit(l, FACE), true);
        guest.discard();
        intruder.discard();
        l.explode(null, S.getX() + 0.5, S.getY() + 1, S.getZ() + 3.5, 8, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
        is("armor survives a blast", UraniumReactor.path(l.getBlockState(S)) + " " + UraniumReactor.path(l.getBlockState(VAULT)) + " " + UraniumReactor.path(l.getBlockState(DOOR)), "armored_wall armored_door badge_door");
        is("the rack keeps running on its own reserve", UraniumRack.at(l, R).running(), true);
        l.destroyBlock(R, true);
        is("a broken rack drops its parts and patterns", l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(R).inflate(2)).stream().mapToInt(x -> x.getItem().getCount()).sum(), 11);
        l.destroyBlock(B.east(), true);
        is("a broken cabinet drops its modules", l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(B.east()).inflate(3)).stream().mapToInt(x -> x.getItem().getCount()).sum(), 8);
        oil = Networks.get(l, A).insertFluid("uranium:crude_oil", 20_000, false); // rien dans le groupe : il doit puiser dans les cellules
    }
}
