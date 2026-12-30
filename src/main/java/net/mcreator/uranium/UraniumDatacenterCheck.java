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
        put(l, o.offset(8, 0, 0), "badge_door");
        put(l, o.offset(8, 1, 0), "badge_door");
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
        if (time == 20) lab(l);
        if (time == 60) try { order(l); } catch (Exception x) { bad++; UraniumMod.LOGGER.error("DC CHECK FAIL", x); }
        if (time == 100) try { first(l); } catch (Exception x) { bad++; UraniumMod.LOGGER.error("DC CHECK FAIL", x); }
        if (time == 180) try { second(l); } catch (Exception x) { bad++; UraniumMod.LOGGER.error("DC CHECK FAIL", x); }
        if (time == 280) {
            is("generator refills the PDU", UraniumDatacenter.fe(l, A.east(2)) > 1000, true);
            UraniumMod.LOGGER.info("DC CHECK finished, {} failure(s)", bad);
            e.getServer().halt(false);
        }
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

    private static void order(ServerLevel l) {
        Network n = Networks.get(l, A);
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
        is("capacity, RAID and compression", n.totals()[1], 3 * (long) (1024 * 0.75 * 1.5));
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
        use(l, p, ItemStack.EMPTY, A.east(8), net.minecraft.core.Direction.SOUTH);
        is("door shut without badge", UraniumReactor.is(l.getBlockState(A.east(8)), "open"), false);
        ItemStack badge = thing("access_badge");
        p.setItemInHand(InteractionHand.MAIN_HAND, badge);
        p.gameMode.useItem(p, l, badge, InteractionHand.MAIN_HAND);
        is("badge signed", UraniumDatacenter.tag(badge).getStringOr("dcName", ""), "DcCheck");
        use(l, p, badge, A.east(8), net.minecraft.core.Direction.SOUTH);
        is("door open with badge, both halves", UraniumReactor.is(l.getBlockState(A.east(8)), "open") && UraniumReactor.is(l.getBlockState(A.east(8).above()), "open"), true);
        UraniumDatacenter.grant(conf, p.getUUID().toString(), "DcCheck", 4);
        use(l, p, new ItemStack(UraniumReactor.item("export_bus")), A.east().below(), net.minecraft.core.Direction.SOUTH);
        is("an administrator plugs it", l.getBlockState(A.east().below().south()).isAir(), false);
        is("and removes it", p.gameMode.destroyBlock(A.east().below().south()), true);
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

    private static void second(ServerLevel l) {
        is("cabinet dark after the cut", UraniumDatacenter.on(l.getBlockEntity(A.east())), false);
        is("its disks are offline", Networks.get(l, A).local().size(), 0);
        List<String> al = UraniumDatacenter.alerts(l, Networks.get(l, A));
        is("alert raised", al.stream().anyMatch(s -> s.startsWith("2Cabinet without power")), true);
        Container c = (Container) l.getBlockEntity(A.east());
        long sum = 0;
        for (int i = 0; i < 3; i++) for (var s : CellSpec.data(c.getItem(i)).items()) sum += s.count();
        is("content still on the disks", sum, kept);
        is("door closed by itself", UraniumReactor.is(l.getBlockState(A.east(8)), "open"), false);
        is("the rack keeps running on its own reserve", UraniumRack.at(l, R).running(), true);
        l.destroyBlock(R, true);
        is("a broken rack drops its parts and patterns", l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(R).inflate(2)).stream().mapToInt(x -> x.getItem().getCount()).sum(), 10);
        l.destroyBlock(B.east(), true);
        is("a broken cabinet drops its modules", l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(B.east()).inflate(3)).stream().mapToInt(x -> x.getItem().getCount()).sum(), 8);
        ((Container) l.getBlockEntity(A.east(7))).setItem(0, new ItemStack(UraniumReactor.item("naphtha"), 8));
    }
}
