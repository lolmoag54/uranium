package net.mcreator.uranium;

import static net.mcreator.uranium.UraniumArmory.add;
import static net.mcreator.uranium.UraniumTechTree.TechTree.*;

import net.mcreator.uranium.UraniumArmory.Group;

/** Genere par « node tools/atelier/guns.js plus » : ne pas modifier a la main. Objets, recettes d'etabli et noeuds de la deuxieme serie d'armes. */
public final class UraniumFirearms {
    /** Munitions et accessoires : objets simples, enregistres par item/GunContent. Les armes, elles, viennent de l'enumeration Gun. */
    public static final String[] ITEMS = {
            "ammo_9mm_ap", "ammo_9mm_he", "ammo_9mm_inc", "ammo_9mm_op", "ammo_9mm_sub", "ammo_45", "ammo_45_ap", "ammo_45_he",
            "ammo_45_inc", "ammo_45_op", "ammo_45_sub", "ammo_357", "ammo_357_ap", "ammo_357_he", "ammo_357_inc", "ammo_357_op",
            "ammo_57", "ammo_57_ap", "ammo_57_he", "ammo_57_inc", "ammo_57_op", "ammo_57_sub", "ammo_545", "ammo_545_ap",
            "ammo_545_he", "ammo_545_inc", "ammo_545_op", "ammo_545_sub", "ammo_556", "ammo_556_ap", "ammo_556_he", "ammo_556_inc",
            "ammo_556_op", "ammo_556_sub", "ammo_556_du", "ammo_762_ap", "ammo_762_he", "ammo_762_inc", "ammo_762_op", "ammo_762_sub",
            "ammo_762_du", "ammo_308", "ammo_308_ap", "ammo_308_he", "ammo_308_inc", "ammo_308_op", "ammo_308_du", "ammo_127",
            "ammo_127_ap", "ammo_127_he", "ammo_127_inc", "ammo_127_op", "ammo_127_du", "ammo_12g_ap", "ammo_12g_he", "ammo_12g_inc",
            "ammo_12g_op", "ammo_12g_du", "grenade_40", "grenade_40_inc", "grenade_40_op", "rocket", "rocket_ap", "rocket_inc",
            "rocket_op", "energy_cell_op", "autocannon_round", "autocannon_round_ap", "autocannon_round_inc", "tank_shell_ap", "tank_shell_inc", "precision_scope",
            "thermal_optic", "compensator", "rifle_silencer", "match_barrel", "heavy_barrel", "extended_magazine", "quick_magazine", "tactical_stock",
            "laser_grip", "overclock_module", "kit_ap", "kit_he", "kit_inc", "kit_sub", "kit_op",
    };

    static void recipes() {
        add(Group.WEAPONS, "service_pistol", 1, "3 steel, 1 steel_gear, 1 #minecraft:planks");
        add(Group.WEAPONS, "heavy_pistol", 1, "1 receiver, 1 rifled_barrel, 1 steel_plate, 1 #minecraft:planks");
        add(Group.WEAPONS, "snub_revolver", 1, "1 receiver, 2 steel_plate, 1 #minecraft:planks");
        add(Group.WEAPONS, "magnum_revolver", 1, "1 receiver, 1 rifled_barrel, 1 ordnance_steel, 1 depleteduranium");
        add(Group.WEAPONS, "machine_pistol", 1, "1 receiver, 1 rifled_barrel, 1 steel_gear, 1 steel_plate");
        add(Group.WEAPONS, "stamped_smg", 1, "1 receiver, 3 steel_plate, 1 steel_gear");
        add(Group.WEAPONS, "compact_smg", 1, "1 receiver, 1 rifled_barrel, 1 ordnance_steel, 1 steel_plate");
        add(Group.WEAPONS, "bullpup_pdw", 1, "1 receiver, 1 rifled_barrel, 2 polymer_furniture, 1 precision_optics");
        add(Group.WEAPONS, "marsh_rifle", 1, "1 receiver, 1 rifled_barrel, 2 steel_plate, 2 #minecraft:planks");
        add(Group.WEAPONS, "field_carbine", 1, "1 receiver, 1 rifled_barrel, 2 polymer_furniture, 1 steel_plate");
        add(Group.WEAPONS, "burst_rifle", 1, "1 receiver, 2 rifled_barrel, 2 polymer_furniture");
        add(Group.WEAPONS, "battle_rifle", 1, "1 receiver, 2 rifled_barrel, 2 ordnance_steel, 1 polymer_furniture");
        add(Group.WEAPONS, "bullpup_rifle", 1, "1 receiver, 2 rifled_barrel, 3 polymer_furniture, 1 radiumingot");
        add(Group.WEAPONS, "lever_rifle", 1, "4 steel, 2 #minecraft:planks, 1 steel_gear, 1 minecraft:copper_ingot");
        add(Group.WEAPONS, "hunting_rifle", 1, "1 receiver, 2 rifled_barrel, 3 #minecraft:planks");
        add(Group.WEAPONS, "marksman_rifle", 1, "1 receiver, 2 rifled_barrel, 1 precision_optics, 1 radiumingot, 2 #minecraft:planks");
        add(Group.WEAPONS, "anti_materiel_rifle", 1, "2 receiver, 4 rifled_barrel, 1 precision_optics, 2 poloniumingot, 1 hydraulic_piston");
        add(Group.WEAPONS, "sawed_off", 1, "4 steel, 2 #minecraft:planks, 1 minecraft:copper_ingot");
        add(Group.WEAPONS, "combat_shotgun", 1, "1 receiver, 2 rifled_barrel, 1 ordnance_steel, 2 polymer_furniture");
        add(Group.WEAPONS, "drum_shotgun", 1, "1 receiver, 2 rifled_barrel, 1 drum_magazine, 2 poloniumingot, 1 hydraulic_piston");
        add(Group.WEAPONS, "squad_lmg", 1, "1 receiver, 2 rifled_barrel, 2 steel_plate, 1 polymer_furniture, 1 machine_casing");
        add(Group.WEAPONS, "general_mg", 1, "1 receiver, 3 rifled_barrel, 3 ordnance_steel, 1 machine_casing, 1 radiumingot");
        add(Group.WEAPONS, "heavy_mg", 1, "2 receiver, 4 rifled_barrel, 2 machine_casing, 2 poloniumingot, 1 electric_motor");
        add(Group.WEAPONS, "grenade_launcher", 1, "1 receiver, 1 rifled_barrel, 1 ordnance_steel, 3 #minecraft:planks");
        add(Group.WEAPONS, "revolving_launcher", 1, "1 receiver, 1 rifled_barrel, 2 machine_casing, 1 hydraulic_piston, 1 radiumingot");
        add(Group.WEAPONS, "rocket_launcher", 1, "1 receiver, 3 rifled_barrel, 1 machine_casing, 1 circuit_board, 2 #minecraft:planks");
        add(Group.WEAPONS, "arc_smg", 1, "1 receiver, 3 copper_coil, 1 capacitor, 1 thoriumingot");
        add(Group.WEAPONS, "gamma_rifle", 1, "1 receiver, 1 precision_optics, 2 copper_coil, 2 poloniumingot, 3 lead_plate, 1 circuit_board");
        add(Group.WEAPONS, "fission_lance", 1, "1 polonium_railgun, 1 receiver, 1 plutoniumcomponent, 2 heat_sink, 1 motherboard");
        add(Group.AMMO, "ammo_9mm_ap", 8, "8 ammo_9mm, 1 steel");
        add(Group.AMMO, "ammo_9mm_he", 8, "8 ammo_9mm, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_9mm_inc", 8, "8 ammo_9mm, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_9mm_op", 8, "8 ammo_9mm, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_9mm_sub", 8, "8 ammo_9mm, 1 pepitedeplomb, 1 minecraft:paper");
        add(Group.AMMO, "ammo_45", 14, "1 pepitedeplomb, 1 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "ammo_45_ap", 8, "8 ammo_45, 1 steel");
        add(Group.AMMO, "ammo_45_he", 8, "8 ammo_45, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_45_inc", 8, "8 ammo_45, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_45_op", 8, "8 ammo_45, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_45_sub", 8, "8 ammo_45, 1 pepitedeplomb, 1 minecraft:paper");
        add(Group.AMMO, "ammo_357", 12, "1 pepitedeplomb, 1 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "ammo_357_ap", 8, "8 ammo_357, 1 steel");
        add(Group.AMMO, "ammo_357_he", 8, "8 ammo_357, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_357_inc", 8, "8 ammo_357, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_357_op", 8, "8 ammo_357, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_57", 20, "1 pepitedeplomb, 1 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "ammo_57_ap", 8, "8 ammo_57, 1 steel");
        add(Group.AMMO, "ammo_57_he", 8, "8 ammo_57, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_57_inc", 8, "8 ammo_57, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_57_op", 8, "8 ammo_57, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_57_sub", 8, "8 ammo_57, 1 pepitedeplomb, 1 minecraft:paper");
        add(Group.AMMO, "ammo_545", 20, "1 pepitedeplomb, 2 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "ammo_545_ap", 8, "8 ammo_545, 1 steel");
        add(Group.AMMO, "ammo_545_he", 8, "8 ammo_545, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_545_inc", 8, "8 ammo_545, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_545_op", 8, "8 ammo_545, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_545_sub", 8, "8 ammo_545, 1 pepitedeplomb, 1 minecraft:paper");
        add(Group.AMMO, "ammo_556", 20, "1 pepitedeplomb, 2 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "ammo_556_ap", 8, "8 ammo_556, 1 steel");
        add(Group.AMMO, "ammo_556_he", 8, "8 ammo_556, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_556_inc", 8, "8 ammo_556, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_556_op", 8, "8 ammo_556, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_556_sub", 8, "8 ammo_556, 1 pepitedeplomb, 1 minecraft:paper");
        add(Group.AMMO, "ammo_556_du", 8, "8 ammo_556, 1 depleteduranium");
        add(Group.AMMO, "ammo_762_ap", 8, "8 ammo_762, 1 steel");
        add(Group.AMMO, "ammo_762_he", 8, "8 ammo_762, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_762_inc", 8, "8 ammo_762, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_762_op", 8, "8 ammo_762, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_762_sub", 8, "8 ammo_762, 1 pepitedeplomb, 1 minecraft:paper");
        add(Group.AMMO, "ammo_762_du", 8, "8 ammo_762, 1 depleteduranium");
        add(Group.AMMO, "ammo_308", 16, "2 pepitedeplomb, 2 minecraft:gunpowder, 2 minecraft:copper_ingot");
        add(Group.AMMO, "ammo_308_ap", 8, "8 ammo_308, 1 steel");
        add(Group.AMMO, "ammo_308_he", 8, "8 ammo_308, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_308_inc", 8, "8 ammo_308, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_308_op", 8, "8 ammo_308, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_308_du", 8, "8 ammo_308, 1 depleteduranium");
        add(Group.AMMO, "ammo_127", 8, "3 pepitedeplomb, 3 minecraft:gunpowder, 2 minecraft:copper_ingot");
        add(Group.AMMO, "ammo_127_ap", 8, "8 ammo_127, 1 steel");
        add(Group.AMMO, "ammo_127_he", 8, "8 ammo_127, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_127_inc", 8, "8 ammo_127, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_127_op", 8, "8 ammo_127, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_127_du", 8, "8 ammo_127, 1 depleteduranium");
        add(Group.AMMO, "ammo_12g_ap", 8, "8 ammo_12g, 1 steel");
        add(Group.AMMO, "ammo_12g_he", 8, "8 ammo_12g, 2 minecraft:gunpowder, 1 minecraft:redstone");
        add(Group.AMMO, "ammo_12g_inc", 8, "8 ammo_12g, 1 minecraft:blaze_powder");
        add(Group.AMMO, "ammo_12g_op", 8, "8 ammo_12g, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "ammo_12g_du", 8, "8 ammo_12g, 1 depleteduranium");
        add(Group.AMMO, "grenade_40", 4, "2 steel_plate, 3 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "grenade_40_inc", 2, "2 grenade_40, 1 minecraft:blaze_powder");
        add(Group.AMMO, "grenade_40_op", 2, "2 grenade_40, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "rocket", 2, "3 steel_plate, 4 minecraft:gunpowder, 1 minecraft:copper_ingot");
        add(Group.AMMO, "rocket_ap", 2, "2 rocket, 1 steel");
        add(Group.AMMO, "rocket_inc", 2, "2 rocket, 1 minecraft:blaze_powder");
        add(Group.AMMO, "rocket_op", 2, "2 rocket, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "energy_cell_op", 2, "2 energy_cell, 2 minecraft:gunpowder, 1 minecraft:glowstone_dust");
        add(Group.AMMO, "autocannon_round", 8, "1 steel, 2 minecraft:gunpowder, 2 minecraft:copper_ingot");
        add(Group.AMMO, "autocannon_round_ap", 8, "8 autocannon_round, 1 steel");
        add(Group.AMMO, "autocannon_round_inc", 8, "8 autocannon_round, 1 minecraft:blaze_powder");
        add(Group.AMMO, "tank_shell_ap", 2, "2 tank_shell, 1 steel");
        add(Group.AMMO, "tank_shell_inc", 2, "2 tank_shell, 1 minecraft:blaze_powder");
        add(Group.PARTS, "precision_scope", 1, "1 marksman_scope, 2 precision_optics");
        add(Group.PARTS, "thermal_optic", 1, "1 vitrified_optic, 1 radiumingot, 1 circuit_board");
        add(Group.PARTS, "compensator", 1, "1 ordnance_steel, 1 steel_gear");
        add(Group.PARTS, "rifle_silencer", 1, "3 ordnance_steel, 4 #minecraft:wool");
        add(Group.PARTS, "match_barrel", 1, "2 rifled_barrel, 1 minecraft:quartz");
        add(Group.PARTS, "heavy_barrel", 1, "1 rifled_barrel, 3 ordnance_steel");
        add(Group.PARTS, "extended_magazine", 1, "4 steel_plate, 1 ordnance_steel");
        add(Group.PARTS, "quick_magazine", 1, "2 steel_plate, 1 minecraft:leather, 1 steel_gear");
        add(Group.PARTS, "tactical_stock", 1, "1 polymer_furniture, 2 steel_plate, 1 steel_gear");
        add(Group.PARTS, "laser_grip", 1, "1 polymer_furniture, 1 circuit_board, 1 minecraft:redstone");
        add(Group.PARTS, "overclock_module", 1, "1 electric_motor, 1 heat_sink, 1 circuit_board");
        add(Group.PARTS, "kit_ap", 1, "2 ordnance_steel, 1 steel_gear");
        add(Group.PARTS, "kit_he", 1, "2 minecraft:gunpowder, 1 ordnance_steel, 1 circuit_board");
        add(Group.PARTS, "kit_inc", 1, "1 minecraft:blaze_powder, 1 ordnance_steel, 1 steel_gear");
        add(Group.PARTS, "kit_sub", 1, "1 ordnance_steel, 2 #minecraft:wool");
        add(Group.PARTS, "kit_op", 1, "1 rifled_barrel, 1 heat_sink");
    }

    static void nodes() {
        bonus("fa_service_pistol", "service_pistol", "Service Pistol", "Stamped steel, twelve rounds, no surprises.", 0, 39, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_lever_rifle", "lever_rifle", "Lever Rifle", "Eight .357 rounds under the barrel, loaded one by one.", 1, 39, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_sawed_off", "sawed_off", "Sawed-off", "Two shells, no manners. Point it at whatever is touching you.", 2, 39, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_9mm_ap", "ammo_9mm_ap", "9 mm AP", "Armor-piercing: ignores half the armor and goes through one more target.", 3, 39, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_9mm_he", "ammo_9mm_he", "9 mm HE", "Explosive: bursts on impact. Never breaks blocks.", 4, 39, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_9mm_op", "ammo_9mm_op", "9 mm Overcharged", "Damage +25%, range +15%, recoil +30%.", 5, 39, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_9mm_sub", "ammo_9mm_sub", "9 mm Subsonic", "Heard at a third of the distance. Range -25%, damage -8%.", 0, 40, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_45", "ammo_45", ".45 rounds", "Ammunition. Special variants are made from these at the gunsmith bench.", 1, 40, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_45_ap", "ammo_45_ap", ".45 AP", "Armor-piercing: ignores half the armor and goes through one more target.", 2, 40, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_45_he", "ammo_45_he", ".45 HE", "Explosive: bursts on impact. Never breaks blocks.", 3, 40, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_45_op", "ammo_45_op", ".45 Overcharged", "Damage +25%, range +15%, recoil +30%.", 4, 40, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_45_sub", "ammo_45_sub", ".45 Subsonic", "Heard at a third of the distance. Range -25%, damage -8%.", 5, 40, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_357", "ammo_357", ".357 rounds", "Ammunition. Special variants are made from these at the gunsmith bench.", 0, 41, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_357_ap", "ammo_357_ap", ".357 AP", "Armor-piercing: ignores half the armor and goes through one more target.", 1, 41, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_357_he", "ammo_357_he", ".357 HE", "Explosive: bursts on impact. Never breaks blocks.", 2, 41, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_357_op", "ammo_357_op", ".357 Overcharged", "Damage +25%, range +15%, recoil +30%.", 3, 41, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_762_ap", "ammo_762_ap", "7.62 AP", "Armor-piercing: ignores half the armor and goes through one more target.", 4, 41, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_762_he", "ammo_762_he", "7.62 HE", "Explosive: bursts on impact. Never breaks blocks.", 5, 41, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_762_op", "ammo_762_op", "7.62 Overcharged", "Damage +25%, range +15%, recoil +30%.", 0, 42, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_762_sub", "ammo_762_sub", "7.62 Subsonic", "Heard at a third of the distance. Range -25%, damage -8%.", 1, 42, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_12g_ap", "ammo_12g_ap", "12 Gauge Slug", "Armor-piercing: ignores half the armor and goes through one more target.", 2, 42, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_12g_he", "ammo_12g_he", "12 Gauge HE", "Explosive: bursts on impact. Never breaks blocks.", 3, 42, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_ammo_12g_op", "ammo_12g_op", "12 Gauge Overcharged", "Damage +25%, range +15%, recoil +30%.", 4, 42, EQUIPEMENT, SYS_METALS, "ar_bench");
        bonus("fa_heavy_pistol", "heavy_pistol", ".45 Heavy Pistol", "Few rounds, each one felt.", 2, 39, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_snub_revolver", "snub_revolver", "Snub Revolver", "Five rounds of .357 in a coat pocket.", 3, 39, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_machine_pistol", "machine_pistol", "Machine Pistol", "Empties itself before you have finished aiming.", 4, 39, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_stamped_smg", "stamped_smg", "Stamped SMG", "Pressed sheet, a wire stock, .45 rounds. Slow and steady.", 5, 39, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_compact_smg", "compact_smg", "Compact SMG", "Closed bolt and a light stock: the calm way to spend 9 mm.", 6, 39, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_marsh_rifle", "marsh_rifle", "5.45 Assault Rifle", "Light rounds, a big brake: it barely climbs.", 7, 39, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_hunting_rifle", "hunting_rifle", "Hunting Rifle", "Bolt action, .308, five rounds. Accurate from the first one.", 8, 39, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_grenade_launcher", "grenade_launcher", "Break Grenade Launcher", "One 40 mm grenade, lobbed. Never breaks blocks.", 9, 39, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_arc_smg", "arc_smg", "Arc SMG", "A stream of small arcs that jump between targets.", 2, 40, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_9mm_inc", "ammo_9mm_inc", "9 mm Incendiary", "Sets the target on fire for five seconds.", 3, 40, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_45_inc", "ammo_45_inc", ".45 Incendiary", "Sets the target on fire for five seconds.", 4, 40, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_357_inc", "ammo_357_inc", ".357 Incendiary", "Sets the target on fire for five seconds.", 5, 40, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_545", "ammo_545", "5.45 rounds", "Ammunition. Special variants are made from these at the gunsmith bench.", 6, 40, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_545_ap", "ammo_545_ap", "5.45 AP", "Armor-piercing: ignores half the armor and goes through one more target.", 7, 40, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_545_he", "ammo_545_he", "5.45 HE", "Explosive: bursts on impact. Never breaks blocks.", 8, 40, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_545_inc", "ammo_545_inc", "5.45 Incendiary", "Sets the target on fire for five seconds.", 9, 40, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_545_op", "ammo_545_op", "5.45 Overcharged", "Damage +25%, range +15%, recoil +30%.", 2, 41, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_545_sub", "ammo_545_sub", "5.45 Subsonic", "Heard at a third of the distance. Range -25%, damage -8%.", 3, 41, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_762_inc", "ammo_762_inc", "7.62 Incendiary", "Sets the target on fire for five seconds.", 4, 41, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_308", "ammo_308", ".308 rounds", "Ammunition. Special variants are made from these at the gunsmith bench.", 5, 41, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_308_ap", "ammo_308_ap", ".308 AP", "Armor-piercing: ignores half the armor and goes through one more target.", 6, 41, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_308_he", "ammo_308_he", ".308 HE", "Explosive: bursts on impact. Never breaks blocks.", 7, 41, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_308_inc", "ammo_308_inc", ".308 Incendiary", "Sets the target on fire for five seconds.", 8, 41, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_308_op", "ammo_308_op", ".308 Overcharged", "Damage +25%, range +15%, recoil +30%.", 9, 41, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_ammo_12g_inc", "ammo_12g_inc", "12 Gauge Dragon", "Sets the target on fire for five seconds.", 2, 42, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_grenade_40", "grenade_40", "40 mm Grenade", "Ammunition. Special variants are made from these at the gunsmith bench.", 3, 42, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_grenade_40_inc", "grenade_40_inc", "40 mm Grenade Incendiary", "Sets the target on fire for five seconds.", 4, 42, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_grenade_40_op", "grenade_40_op", "40 mm Grenade Overcharged", "Damage +25%, range +15%, recoil +30%.", 5, 42, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_compensator", "compensator", "Compensator", "Attachment. Muzzle. Recoil -20%, and almost no sideways drift.", 6, 42, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_rifle_silencer", "rifle_silencer", "Rifle Silencer", "Attachment. Muzzle. Heard at a quarter of the distance. Damage -5%.", 7, 42, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_match_barrel", "match_barrel", "Match Barrel", "Attachment. Barrel. Aimed spread -40%, range +15%.", 8, 42, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_heavy_barrel", "heavy_barrel", "Heavy Barrel", "Attachment. Barrel. Recoil -25%, damage +5%, but slower to swing: wider hip fire.", 9, 42, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_extended_magazine", "extended_magazine", "Extended Magazine", "Attachment. Magazine. +40% rounds.", 2, 43, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_quick_magazine", "quick_magazine", "Quick-Pull Magazine", "Attachment. Magazine. A pull loop: reload 35% faster.", 3, 43, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_kit_ap", "kit_ap", "Penetrator Kit", "Attachment. Converter. Plain rounds pierce armor and one more target.", 4, 43, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_kit_inc", "kit_inc", "Incendiary Kit", "Attachment. Converter. Plain rounds set targets on fire.", 5, 43, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_kit_sub", "kit_sub", "Subsonic Kit", "Attachment. Converter. Plain rounds are heard at a third of the distance. Less range.", 6, 43, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_kit_op", "kit_op", "Overpressure Kit", "Attachment. Converter. Plain rounds hit 25% harder and kick 30% more.", 7, 43, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
        bonus("fa_magnum_revolver", "magnum_revolver", "Magnum Revolver", "Long ribbed barrel, six rounds, a kick to remember.", 0, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_rocket_launcher", "rocket_launcher", "Rocket Launcher", "A tube, a grip, a very bad day for a tank. Never breaks blocks.", 1, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_57", "ammo_57", "5.7 rounds", "Ammunition. Special variants are made from these at the gunsmith bench.", 2, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_57_ap", "ammo_57_ap", "5.7 AP", "Armor-piercing: ignores half the armor and goes through one more target.", 3, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_57_he", "ammo_57_he", "5.7 HE", "Explosive: bursts on impact. Never breaks blocks.", 4, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_57_inc", "ammo_57_inc", "5.7 Incendiary", "Sets the target on fire for five seconds.", 5, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_57_op", "ammo_57_op", "5.7 Overcharged", "Damage +25%, range +15%, recoil +30%.", 6, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_57_sub", "ammo_57_sub", "5.7 Subsonic", "Heard at a third of the distance. Range -25%, damage -8%.", 7, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_556", "ammo_556", "5.56 rounds", "Ammunition. Special variants are made from these at the gunsmith bench.", 8, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_556_ap", "ammo_556_ap", "5.56 AP", "Armor-piercing: ignores half the armor and goes through one more target.", 9, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_556_he", "ammo_556_he", "5.56 HE", "Explosive: bursts on impact. Never breaks blocks.", 10, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_556_inc", "ammo_556_inc", "5.56 Incendiary", "Sets the target on fire for five seconds.", 11, 39, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_556_op", "ammo_556_op", "5.56 Overcharged", "Damage +25%, range +15%, recoil +30%.", 0, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_556_sub", "ammo_556_sub", "5.56 Subsonic", "Heard at a third of the distance. Range -25%, damage -8%.", 1, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_556_du", "ammo_556_du", "5.56 Depleted Uranium", "Damage +12%, ignores half the armor, and the wound keeps radiating.", 2, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_762_du", "ammo_762_du", "7.62 Depleted Uranium", "Damage +12%, ignores half the armor, and the wound keeps radiating.", 3, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_308_du", "ammo_308_du", ".308 Depleted Uranium", "Damage +12%, ignores half the armor, and the wound keeps radiating.", 4, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_ammo_12g_du", "ammo_12g_du", "12 Gauge Depleted Uranium", "Damage +12%, ignores half the armor, and the wound keeps radiating.", 5, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_rocket", "rocket", "Rocket", "Ammunition. Special variants are made from these at the gunsmith bench.", 6, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_rocket_ap", "rocket_ap", "Rocket AP", "Armor-piercing: ignores half the armor and goes through one more target.", 7, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_rocket_inc", "rocket_inc", "Rocket Incendiary", "Sets the target on fire for five seconds.", 8, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_rocket_op", "rocket_op", "Rocket Overcharged", "Damage +25%, range +15%, recoil +30%.", 9, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_energy_cell_op", "energy_cell_op", "Energy Cell Overcharged", "Damage +25%, range +15%, recoil +30%.", 10, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_autocannon_round", "autocannon_round", "20 mm Autocannon rounds", "For the autocannons of vehicles. Special variants are made from these at the gunsmith bench.", 11, 40, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_autocannon_round_ap", "autocannon_round_ap", "20 mm Autocannon AP", "Armor-piercing: ignores half the armor and goes through one more target.", 0, 41, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_autocannon_round_inc", "autocannon_round_inc", "20 mm Autocannon Incendiary", "Sets the target on fire for five seconds.", 1, 41, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_kit_he", "kit_he", "Explosive Kit", "Attachment. Converter. Plain rounds burst on impact. Never breaks blocks.", 2, 41, EQUIPEMENT, SYS_URANIUM, "enriched");
        bonus("fa_bullpup_pdw", "bullpup_pdw", "Bullpup PDW", "Fifty thin 5.7 rounds lie flat along the top.", 0, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_field_carbine", "field_carbine", "5.56 Field Carbine", "Rails everywhere: made to be customised.", 1, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_burst_rifle", "burst_rifle", "5.56 Burst Rifle", "Long barrel, carry handle, three rounds per pull.", 2, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_battle_rifle", "battle_rifle", ".308 Battle Rifle", "Full power rounds, one at a time. Goes through light armor.", 3, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_combat_shotgun", "combat_shotgun", "Combat Shotgun", "Self-loading: seven shells as fast as you can pull.", 4, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_squad_lmg", "squad_lmg", "5.56 Squad LMG", "A hundred rounds in a box and legs to rest on.", 5, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_precision_scope", "precision_scope", "Precision Scope", "Attachment. Optic. The strongest zoom, for real rifles. Slower to steady.", 6, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_tactical_stock", "tactical_stock", "Tactical Stock", "Attachment. Stock. Recoil -20%, tighter aim and hip fire.", 7, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_laser_grip", "laser_grip", "Laser Grip", "Attachment. Grip. Hip fire spread halved.", 8, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_overclock_module", "overclock_module", "Overclock Module", "Attachment. Module. Fires 35% faster, damage -20%, and heats up. Too hot, the weapon locks for three seconds.", 9, 39, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
        bonus("fa_bullpup_rifle", "bullpup_rifle", "Bullpup Rifle", "Full length barrel in a short body. The magazine sits behind the grip.", 0, 39, EQUIPEMENT, SYS_RADIUM, "gate_radium");
        bonus("fa_marksman_rifle", "marksman_rifle", "Marksman Rifle", "Self-loading .308 with a skeleton stock. Wants a scope.", 1, 39, EQUIPEMENT, SYS_RADIUM, "gate_radium");
        bonus("fa_general_mg", "general_mg", ".308 General MG", "Belt fed and heavy. It holds a street by itself.", 2, 39, EQUIPEMENT, SYS_RADIUM, "gate_radium");
        bonus("fa_revolving_launcher", "revolving_launcher", "Revolving Launcher", "Six 40 mm grenades, loaded one by one.", 3, 39, EQUIPEMENT, SYS_RADIUM, "gate_radium");
        bonus("fa_thermal_optic", "thermal_optic", "Isotopic Optic", "Attachment. Optic. Every living thing in front of you glows, up to 40 blocks, even in the dark.", 4, 39, EQUIPEMENT, SYS_RADIUM, "gate_radium");
        bonus("fa_anti_materiel_rifle", "anti_materiel_rifle", "Anti-Materiel Rifle", "A 12.7 bolt gun made for vehicles. Goes through four creatures.", 0, 39, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_drum_shotgun", "drum_shotgun", "Drum Shotgun", "Automatic, twenty shells. A door opener for armies.", 1, 39, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_heavy_mg", "heavy_mg", "12.7 Heavy MG", "It belongs on a truck. You carry it anyway.", 2, 39, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_gamma_rifle", "gamma_rifle", "Gamma Rifle", "A lead-lined emitter. The beam goes through four bodies and irradiates them all.", 3, 39, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_ammo_127", "ammo_127", "12.7 rounds", "Ammunition. Special variants are made from these at the gunsmith bench.", 4, 39, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_ammo_127_ap", "ammo_127_ap", "12.7 AP", "Armor-piercing: ignores half the armor and goes through one more target.", 5, 39, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_ammo_127_he", "ammo_127_he", "12.7 HE", "Explosive: bursts on impact. Never breaks blocks.", 0, 40, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_ammo_127_inc", "ammo_127_inc", "12.7 Incendiary", "Sets the target on fire for five seconds.", 1, 40, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_ammo_127_op", "ammo_127_op", "12.7 Overcharged", "Damage +25%, range +15%, recoil +30%.", 2, 40, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_ammo_127_du", "ammo_127_du", "12.7 Depleted Uranium", "Damage +12%, ignores half the armor, and the wound keeps radiating.", 3, 40, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_tank_shell_ap", "tank_shell_ap", "Tank Shell AP", "Armor-piercing: ignores half the armor and goes through one more target.", 4, 40, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_tank_shell_inc", "tank_shell_inc", "Tank Shell Incendiary", "Sets the target on fire for five seconds.", 5, 40, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
        bonus("fa_fission_lance", "fission_lance", "Fission Lance", "A spark of plutonium per shot. The beam ends in a blast. Never breaks blocks.", 6, 39, EQUIPEMENT, SYS_PLUTONIUM, "pu_component");
    }

    private UraniumFirearms() {}
}
