package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Ce que fabriquent les quatre usines (2026-12-29, demande de Frivolus). Code personnalise verrouille ; construction et interface : UraniumMultiblocks ; grands modeles et animation :
 * UraniumStructures et tools/atelier/structures.js ; blocs : tools/atelier/usines.js.
 *
 *  - ORE, Ore Processing Plant : broie, lave et trie jusqu'a ORE_BATCH minerais a la fois. Trois lingots par minerai, et parfois une pepite de plomb.
 *  - REFINERY, Oil Refinery : sable bitumineux ou bitume -> plastique et jerricans, d'un coup. Un catalyseur augmente le rendement.
 *  - ACCELERATOR, Particle Accelerator : change une matiere en une autre, avec une energie enorme.
 *  - ARMS, Arms Factory : n'importe quelle recette de l'etabli d'armurier, choisie a l'ecran. Munitions doublees.
 *
 * Pour equilibrer : ORES, OILS, BEAMS et les constantes. Une ligne ajoutee suffit.
 */
public final class UraniumFactory {
    static final int ORE_BATCH = 8, ORE_FE = 300, ORE_TICKS = 100, OIL_FE = 400, OIL_TICKS = 200, BEAM_FE = 20000, ARMS_FE = 500, ARMS_TICKS = 80, GUN_TICKS = 200;
    static final float LEAD_CHANCE = 0.25f;

    /** Un minerai et ce qu'il donne. */
    record Ore(String in, String out, int count) {}
    static final List<Ore> ORES = List.of(
            new Ore("minecraft:raw_iron", "minecraft:iron_ingot", 3), new Ore("minecraft:iron_ore", "minecraft:iron_ingot", 3), new Ore("minecraft:deepslate_iron_ore", "minecraft:iron_ingot", 3),
            new Ore("minecraft:raw_gold", "minecraft:gold_ingot", 3), new Ore("minecraft:gold_ore", "minecraft:gold_ingot", 3), new Ore("minecraft:deepslate_gold_ore", "minecraft:gold_ingot", 3), new Ore("minecraft:nether_gold_ore", "minecraft:gold_ingot", 2),
            new Ore("minecraft:raw_copper", "minecraft:copper_ingot", 3), new Ore("minecraft:copper_ore", "minecraft:copper_ingot", 9), new Ore("minecraft:deepslate_copper_ore", "minecraft:copper_ingot", 9),
            new Ore("minecraft:coal_ore", "minecraft:coal", 4), new Ore("minecraft:deepslate_coal_ore", "minecraft:coal", 4),
            new Ore("minecraft:redstone_ore", "minecraft:redstone", 12), new Ore("minecraft:deepslate_redstone_ore", "minecraft:redstone", 12),
            new Ore("minecraft:lapis_ore", "minecraft:lapis_lazuli", 18), new Ore("minecraft:deepslate_lapis_ore", "minecraft:lapis_lazuli", 18),
            new Ore("minecraft:diamond_ore", "minecraft:diamond", 3), new Ore("minecraft:deepslate_diamond_ore", "minecraft:diamond", 3),
            new Ore("minecraft:emerald_ore", "minecraft:emerald", 3), new Ore("minecraft:deepslate_emerald_ore", "minecraft:emerald", 3),
            new Ore("minecraft:nether_quartz_ore", "minecraft:quartz", 6), new Ore("minecraft:ancient_debris", "minecraft:netherite_scrap", 2),
            new Ore("uranium:leadore", "uranium:lingotdeplomb", 3), new Ore("uranium:rawbismuth", "uranium:bismuthingot", 3),
            new Ore("uranium:rawthorium", "uranium:thoriumconcentrate", 3), new Ore("uranium:monazitesand", "uranium:thoriumconcentrate", 3),
            new Ore("uranium:rawuranium", "uranium:cruched_rawuranium", 6), new Ore("uranium:rawuranium_deepslate", "uranium:cruched_rawuranium", 6));

    /** Raffinerie : quatre de « in », et un catalyseur s'il y en a un. */
    record Oil(String in, int plastic, int fuel, int residue) {}
    static final List<Oil> OILS = List.of(new Oil("uranium:oilsand", 16, 1, 3), new Oil("uranium:bitumen", 16, 1, 3), new Oil(UraniumOil.CRUDE, 20, 2, 2)); // le brut vient de la cuve (UraniumOil.CYCLE par cycle)
    static final String CATALYST = "uranium:polymerizationcatalyst";

    /** Accelerateur : n de « in » (et m de « add ») -> count de « out », en « ticks » a BEAM_FE par tick. */
    record Shot(String in, int n, String add, int m, String out, int count, int ticks) {}
    static final List<Shot> BEAMS = List.of(
            new Shot("uranium:spentfuelrod", 2, "", 0, "uranium:fuelrod", 2, 400), // les neutrons rendent sa force a un barreau use
            new Shot("uranium:fissionwaste", 8, "", 0, "uranium:enricheduranium", 2, 500),
            new Shot("uranium:high_voltage_wire", 8, "uranium:bismuthingot", 1, "uranium:superconducting_wire", 8, 600),
            new Shot("uranium:thoriumingot", 2, "", 0, "uranium:enricheduranium", 2, 500),
            new Shot("uranium:lingotdeplomb", 8, "uranium:thoriumingot", 1, "uranium:radiumingot", 1, 700),
            new Shot("uranium:bismuthingot", 4, "", 0, "uranium:poloniumingot", 1, 800),
            new Shot("minecraft:gold_ingot", 4, "uranium:lingotdeplomb", 4, "minecraft:netherite_scrap", 2, 900),
            new Shot("uranium:enricheduranium", 4, "", 0, "uranium:plutoniumingot", 1, 1200),
            new Shot("uranium:plutoniumingot", 2, "minecraft:diamond", 4, "minecraft:nether_star", 1, 2400));

    private UraniumFactory() {}

    private static ItemStack of(String id, int n) { return new ItemStack(UraniumArmory.item(id), n); }

    /** Range ces piles dans les cases a..b ; sans « real », dit seulement si tout tient. */
    static boolean give(Container inv, int a, int b, boolean real, ItemStack... what) {
        ItemStack[] box = new ItemStack[b - a + 1];
        for (int i = a; i <= b; i++) box[i - a] = inv.getItem(i).copy();
        for (ItemStack w : what) {
            ItemStack s = w.copy();
            for (int pass = 0; pass < 2 && !s.isEmpty(); pass++) for (int i = 0; i < box.length && !s.isEmpty(); i++) {
                if (pass == 0 ? box[i].isEmpty() || !ItemStack.isSameItemSameComponents(box[i], s) : !box[i].isEmpty()) continue;
                int n = Math.min(s.getCount(), s.getMaxStackSize() - (box[i].isEmpty() ? 0 : box[i].getCount()));
                if (n <= 0) continue;
                if (box[i].isEmpty()) box[i] = s.copyWithCount(n); else box[i].grow(n);
                s.shrink(n);
            }
            if (!s.isEmpty()) return false;
        }
        if (real) for (int i = a; i <= b; i++) inv.setItem(i, box[i - a]);
        return true;
    }

    /** Combien il y en a dans les cases 0..n-1. */
    private static int count(Container inv, int n, String id) { int k = 0; for (int i = 0; i < n; i++) if (UraniumArmory.matches(inv.getItem(i), id)) k += inv.getItem(i).getCount(); return k; }
    private static void take(Container inv, int n, String id, int k) { for (int i = 0; i < n && k > 0; i++) if (UraniumArmory.matches(inv.getItem(i), id)) { int q = Math.min(k, inv.getItem(i).getCount()); inv.getItem(i).shrink(q); k -= q; } }

    static UraniumArmory.Craft pick(CompoundTag d) { return UraniumArmory.RECIPES.get(Math.floorMod(d.getIntOr("faPick", 0), UraniumArmory.RECIPES.size())); }
    private static int made(UraniumArmory.Craft c) { return c.group() == UraniumArmory.Group.AMMO ? c.count() * 2 : c.count(); }

    /** Prend les ingredients et lance un cycle ; faux s'il manque quelque chose ou si la sortie est pleine. */
    static boolean start(UraniumMultiblocks.Kind k, Container inv, CompoundTag d) {
        int n = k.in.length, z = n + k.out.length - 1, fe, ticks, out = 0, times = 1;
        switch (k) {
            case ORE -> {
                Ore o = null;
                for (int i = 0; i < n && o == null; i++) for (int j = 0; j < ORES.size(); j++) if (UraniumArmory.matches(inv.getItem(i), ORES.get(j).in)) {
                    int q = Math.min(ORE_BATCH, inv.getItem(i).getCount());
                    while (q > 0 && !give(inv, n, z, false, of(ORES.get(j).out, ORES.get(j).count * q), of("pepitedeplomb", 1))) q--;
                    if (q == 0) break;
                    o = ORES.get(j); out = j; times = q;
                    inv.getItem(i).shrink(q);
                    break;
                }
                if (o == null) return false;
                fe = ORE_FE; ticks = ORE_TICKS;
            }
            case REFINERY -> {
                int j = 0, crude = d.getIntOr("oil", 0);
                for (int i = 0; i < n; i++) if (UraniumArmory.matches(inv.getItem(i), UraniumOil.CRUDE) && crude + 1000 <= UraniumOil.TANK) { crude += 1000; d.putInt("oil", crude); inv.setItem(i, of("minecraft:bucket", 1)); } // un seau se vide dans la cuve
                while (j < OILS.size() && (OILS.get(j).in.equals(UraniumOil.CRUDE) ? crude < UraniumOil.CYCLE : count(inv, n, OILS.get(j).in) < 4)) j++;
                if (j == OILS.size()) return false;
                Oil o = OILS.get(j);
                boolean more = count(inv, n, CATALYST) > 0;
                if (!give(inv, n, z, false, oil(o, more))) return false;
                if (o.in.equals(UraniumOil.CRUDE)) d.putInt("oil", crude - UraniumOil.CYCLE); else take(inv, n, o.in, 4);
                if (more) take(inv, n, CATALYST, 1);
                out = j; times = more ? 2 : 1; fe = OIL_FE; ticks = OIL_TICKS;
            }
            case ACCELERATOR -> {
                Shot s = null;
                for (int j = 0; j < BEAMS.size() && s == null; j++) { Shot q = BEAMS.get(j); if (count(inv, n, q.in) >= q.n && (q.m == 0 || count(inv, n, q.add) >= q.m) && give(inv, n, z, false, of(q.out, q.count))) { s = q; out = j; } }
                if (s == null) return false;
                take(inv, n, s.in, s.n);
                if (s.m > 0) take(inv, n, s.add, s.m);
                fe = BEAM_FE; ticks = s.ticks;
            }
            default -> { // ARMS
                UraniumArmory.Craft c = pick(d);
                if (!d.getBooleanOr("faChosen", false)) return false;
                for (UraniumTechTree.Ing i : c.in()) if (count(inv, n, i.itemId()) < i.count()) return false;
                if (!give(inv, n, z, false, of(c.item(), made(c)))) return false;
                for (UraniumTechTree.Ing i : c.in()) take(inv, n, i.itemId(), i.count());
                out = Math.floorMod(d.getIntOr("faPick", 0), UraniumArmory.RECIPES.size());
                fe = ARMS_FE; ticks = c.group() == UraniumArmory.Group.WEAPONS ? GUN_TICKS : ARMS_TICKS;
            }
        }
        d.putInt("mbFe", fe);
        d.putInt("mbTotal", ticks);
        d.putInt("mbLeft", ticks);
        d.putInt("mbOut", out);
        d.putInt("mbTimes", times);
        return true;
    }

    private static ItemStack[] oil(Oil o, boolean more) { return new ItemStack[]{of("plasticsheet", more ? o.plastic * 3 / 2 : o.plastic), of("jerrycan", more ? o.fuel * 2 : o.fuel), of("heavyresidue", o.residue)}; }

    static void finish(ServerLevel l, UraniumMultiblocks.Kind k, Container inv, CompoundTag d) {
        int a = k.in.length, z = a + k.out.length - 1, i = Math.max(0, d.getIntOr("mbOut", 0)), n = Math.max(1, d.getIntOr("mbTimes", 1));
        switch (k) {
            case ORE -> { Ore o = ORES.get(Math.min(i, ORES.size() - 1)); give(inv, a, z, true, of(o.out, o.count * n)); if (l.getRandom().nextFloat() < LEAD_CHANCE) give(inv, a, z, true, of("pepitedeplomb", 1)); }
            case REFINERY -> give(inv, a, z, true, oil(OILS.get(Math.min(i, OILS.size() - 1)), n > 1));
            case ACCELERATOR -> { Shot s = BEAMS.get(Math.min(i, BEAMS.size() - 1)); give(inv, a, z, true, of(s.out, s.count)); }
            default -> { UraniumArmory.Craft c = UraniumArmory.RECIPES.get(Math.min(i, UraniumArmory.RECIPES.size() - 1)); give(inv, a, z, true, of(c.item(), made(c))); }
        }
    }

    /** Bouton de l'usine d'armes : 1 et 2, recette precedente et suivante ; 3 et 4, famille precedente et suivante. Seulement ce que le joueur a debloque. */
    static boolean choose(ServerPlayer p, CompoundTag d, int button) {
        List<UraniumArmory.Craft> all = UraniumArmory.RECIPES;
        int n = all.size(), at = Math.floorMod(d.getIntOr("faPick", 0), n), way = button % 2 == 1 ? -1 : 1;
        var group = all.get(at).group();
        for (int i = 1; i <= n; i++) {
            int j = Math.floorMod(at + way * i, n);
            if (button > 2 && all.get(j).group() == group || !UraniumTechTree.TechTreeCommon.allowed(p, new ItemStack(UraniumArmory.item(all.get(j).item())))) continue;
            if (button == 3) while (j > 0 && all.get(j - 1).group() == all.get(j).group()) j--; // la premiere de la famille
            if (!UraniumTechTree.TechTreeCommon.allowed(p, new ItemStack(UraniumArmory.item(all.get(j).item())))) continue;
            d.putInt("faPick", j);
            d.putBoolean("faChosen", true);
            return true;
        }
        return false;
    }

    // ================================================================== bruits et particules ; le mouvement est dans UraniumStructures
    static void effects(ServerLevel l, BlockPos c, Direction f, UraniumMultiblocks.Kind k, long now) {
        BlockPos o = k.origin(c, f);
        Vec3 m = Vec3.atCenterOf(o);
        switch (k) {
            case ORE -> {
                if (now % 8 == 0) UraniumReactor.sound(l, o, "minecraft:block.gravel.break", SoundSource.BLOCKS, 0.7f, 0.6f);
                if (now % 26 == 0) UraniumReactor.sound(l, o, "minecraft:block.grindstone.use", SoundSource.BLOCKS, 0.5f, 0.5f);
                if (now % 5 == 0) { BlockPos h = UraniumReactor.part(c, f, 5, 0, 2); UraniumVfx.fx(l, "machine/" + k.id, Vec3.atCenterOf(h).add(0, 0.2, 0)); }
                if (now % 7 == 0) { BlockPos h = UraniumReactor.part(c, f, 4, 2, 3); UraniumVfx.puffs(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, h.getX() + 0.5, h.getY() + 0.1, h.getZ() + 0.5, 0, 0, 0.05, 0, 1); }
            }
            case REFINERY -> {
                if (now % 40 == 0) UraniumReactor.sound(l, o, "minecraft:block.brewing_stand.brew", SoundSource.BLOCKS, 0.9f, 0.5f);
                if (now % 30 == 0) UraniumReactor.sound(l, o, "minecraft:block.fire.ambient", SoundSource.BLOCKS, 0.9f, 0.7f);
                if (now % 5 == 0) { BlockPos h = UraniumReactor.part(c, f, 4, 2, 6); UraniumVfx.fx(l, "machine/" + k.id, Vec3.atCenterOf(h)); }
            }
            case ACCELERATOR -> {
                if (now % 40 == 0) UraniumReactor.sound(l, o, "minecraft:block.beacon.ambient", SoundSource.BLOCKS, 1.6f, 1.8f);
                if (now % 40 == 20) { UraniumReactor.sound(l, o, "minecraft:entity.lightning_bolt.impact", SoundSource.BLOCKS, 0.35f, 1.9f); UraniumVfx.fx(l, "machine/" + k.id, m.add(0, 0.4, 0)); }
            }
            default -> {
                if (now % 20 == 0) UraniumReactor.sound(l, o, "minecraft:block.anvil.use", SoundSource.BLOCKS, 0.25f, 1.7f);
                if (now % 14 == 0) UraniumReactor.sound(l, o, "minecraft:block.piston.extend", SoundSource.BLOCKS, 0.35f, 1.5f);
                if (now % 10 == 0) { BlockPos h = UraniumReactor.part(c, f, 2, Mth.floor(now / 10 % 3) * 2 - 2, 0); UraniumVfx.fx(l, "machine/" + k.id, Vec3.atCenterOf(h).add(0, 0.05, 0)); }
            }
        }
    }

    // ================================================================== ce que chaque machine sait faire, pour l'ecran
    /** out vide : la machine rend de l'energie. fe : par tick. */
    record Show(List<ItemStack> in, ItemStack out, int ticks, int fe, String note) {
        List<net.minecraft.network.chat.Component> tip() {
            List<net.minecraft.network.chat.Component> o = new ArrayList<>();
            for (ItemStack s : in) o.add(net.minecraft.network.chat.Component.literal(s.getCount() + " x ").append(s.getHoverName()).withStyle(net.minecraft.ChatFormatting.GRAY));
            if (!out.isEmpty()) o.add(net.minecraft.network.chat.Component.literal("= " + out.getCount() + " x ").append(out.getHoverName()).withStyle(net.minecraft.ChatFormatting.GOLD));
            o.add(net.minecraft.network.chat.Component.literal(ticks / 20 + " s, " + (fe < 0 ? "gives " : "uses ") + UraniumWires.num(Math.abs(fe)) + " FE/t").withStyle(net.minecraft.ChatFormatting.AQUA));
            if (!note.isEmpty()) o.add(net.minecraft.network.chat.Component.literal(note).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            return o;
        }
    }
    private static Show show(String a, int n, String b, int m, String out, int count, int ticks, int fe, String note) { return new Show(m > 0 ? List.of(of(a, n), of(b, m)) : List.of(of(a, n)), out.isEmpty() ? ItemStack.EMPTY : of(out, count), ticks, fe, note); }

    static List<Show> shows(UraniumMultiblocks.Kind k) {
        List<Show> o = new ArrayList<>();
        switch (k) {
            case ACCELERATOR -> { for (Shot s : BEAMS) o.add(show(s.in, s.n, s.add, s.m, s.out, s.count, s.ticks, BEAM_FE, "")); }
            case ORE -> { for (Ore r : ORES) o.add(show(r.in, 1, "", 0, r.out, r.count, ORE_TICKS, ORE_FE, "Up to " + ORE_BATCH + " at once.")); }
            case REFINERY -> { for (Oil r : OILS) { ItemStack[] a = oil(r, false), b = oil(r, true); o.add(new Show(List.of(of(r.in, 4)), a[0], OIL_TICKS, OIL_FE, extra(a))); o.add(new Show(List.of(of(r.in, 4), of(CATALYST, 1)), b[0], OIL_TICKS, OIL_FE, extra(b))); } }
            case FOUNDRY -> { for (UraniumMultiblocks.Smelt s : UraniumMultiblocks.SMELTS) o.add(show(s.in(), s.n(), s.add(), s.m(), s.out(), s.count(), s.ticks(), s.fe(), "")); }
            case CASCADE -> o.add(show("uranium:uraniumhexafluoride", 1, "", 0, "uranium:enricheduranium", 1, UraniumMultiblocks.CASCADE_TICKS, UraniumMultiblocks.CASCADE_FE, Math.round(100 * UraniumMultiblocks.CASCADE_CHANCE) + "% chance, plus 1 depleted uranium each time."));
            case VAULT -> UraniumMultiblocks.FUELS.forEach((id, u) -> o.add(show("uranium:" + id, 1, "", 0, "", 0, u.ticks(), -u.fe(), "Leaves " + u.count() + " x " + of("uranium:" + u.ash(), 1).getHoverName().getString() + ".")));
            case FUSION -> o.add(show("uranium:plutoniumingot", 1, "", 0, "", 0, UraniumMultiblocks.FU_BURN, -UraniumMultiblocks.FU_FE, "Lights up with " + UraniumWires.num(UraniumMultiblocks.FU_IGNITE) + " FE first."));
            default -> { }
        }
        return o;
    }
    private static String extra(ItemStack[] a) { StringBuilder s = new StringBuilder(); for (int i = 1; i < a.length; i++) if (!a[i].isEmpty()) s.append(s.isEmpty() ? "Also " : ", ").append(a[i].getCount()).append(" x ").append(a[i].getHoverName().getString()); return s.isEmpty() ? "" : s + "."; }

    /** Mode d'emploi, sur le bouton « ? ». */
    static String how(UraniumMultiblocks.Kind k) {
        return "Click: show or hide the list.\n" + switch (k) {
            case ACCELERATOR -> "1. Link its energy port with high voltage wire: it draws 20,000 FE/t at 2,400 V, about 84 A.\n2. Put the matter in the left slots.\n3. The beam starts by itself. If the power drops, it waits and loses nothing.";
            case ORE -> "Ores in the left slots, 300 FE/t at 2,400 V. Hoppers work on any side.";
            case REFINERY -> "Oil sand or bitumen on the left, a catalyst if you have one. 400 FE/t at 2,400 V.\nCrude oil: an oil pipeline from a pumpjack against any side, or a bucket in hand and right-click. 4,000 mB make one batch.";
            case FUSION -> "1. Plutonium ingots in the fuel slot.\n2. 4,000,000 FE at 2,400 V on the energy port to light it.\n3. Water: a coolant pipe against any side, or a water bucket in hand and right-click.\n4. Keep the heat in the green, 45 to 75%: 15% more power. The AUTO valve does it alone.\n5. High voltage wire on the power port.";
            case WATER -> "1. Build it against water: 8 source blocks touching it give 400 mB/t.\n2. 60 FE/t at 2,400 V on the energy port.\n3. Coolant pipes against any side.";
            case OIL -> "1. Find a field with a seismic prospector.\n2. The drill pipe must stand within 14 blocks of its center.\n3. 80 FE/t at 2,400 V on the energy port.\n4. Oil pipelines against any side, up to a refinery or an oil generator.";
            case VAULT -> "Spent fuel and waste give a weak, steady current. High voltage wire on the power port.";
            default -> "Ingredients on the left, 2,400 V on the energy port.";
        };
    }

    /** Ce que la recette choisie demande, pour l'infobulle. */
    static List<net.minecraft.network.chat.Component> tip(int pick) {
        UraniumArmory.Craft c = UraniumArmory.RECIPES.get(Math.floorMod(pick, UraniumArmory.RECIPES.size()));
        List<net.minecraft.network.chat.Component> o = new ArrayList<>();
        ItemStack s = of(c.item(), made(c));
        o.add(net.minecraft.network.chat.Component.empty().append(made(c) > 1 ? made(c) + " x " : "").append(s.getHoverName()).withStyle(net.minecraft.ChatFormatting.GOLD));
        for (UraniumTechTree.Ing i : c.in()) o.add(net.minecraft.network.chat.Component.literal(i.count() + " x ").append(i.itemId().contains("#") ? net.minecraft.network.chat.Component.literal(i.itemId().substring(i.itemId().indexOf(':') + 1).replace('_', ' ')) : of(i.itemId(), 1).getHoverName()).withStyle(net.minecraft.ChatFormatting.GRAY));
        return o;
    }
}
