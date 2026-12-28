package net.mcreator.uranium;

import static net.mcreator.uranium.UraniumTechTree.TechTree.*;

/** Genere par tools/atelier/arsenal.js : ne pas modifier a la main. Noeuds de l'arbre et recettes des armes et boucliers par metal (UraniumArsenal). */
final class UraniumArsenalTree {
    static final String[] RECIPES = {
            "arsenal_steel_dagger", "arsenal_steel_parrying_dagger", "arsenal_steel_longsword", "arsenal_steel_greatsword", "arsenal_steel_katana", "arsenal_steel_rapier",
            "arsenal_steel_saber", "arsenal_steel_battleaxe", "arsenal_steel_war_axe", "arsenal_steel_warhammer", "arsenal_steel_mace", "arsenal_steel_halberd",
            "arsenal_steel_glaive", "arsenal_steel_pike", "arsenal_steel_lance", "arsenal_steel_quarterstaff", "arsenal_steel_scythe", "arsenal_steel_javelin",
            "arsenal_steel_throwing_knife", "arsenal_steel_tomahawk", "arsenal_steel_cestus", "arsenal_steel_shield", "arsenal_steel_tower_shield", "arsenal_lead_dagger",
            "arsenal_lead_parrying_dagger", "arsenal_lead_longsword", "arsenal_lead_greatsword", "arsenal_lead_katana", "arsenal_lead_rapier", "arsenal_lead_saber",
            "arsenal_lead_battleaxe", "arsenal_lead_war_axe", "arsenal_lead_warhammer", "arsenal_lead_mace", "arsenal_lead_halberd", "arsenal_lead_glaive",
            "arsenal_lead_pike", "arsenal_lead_lance", "arsenal_lead_quarterstaff", "arsenal_lead_scythe", "arsenal_lead_javelin", "arsenal_lead_throwing_knife",
            "arsenal_lead_tomahawk", "arsenal_lead_cestus", "arsenal_lead_shield", "arsenal_lead_tower_shield", "arsenal_thorium_dagger", "arsenal_thorium_parrying_dagger",
            "arsenal_thorium_longsword", "arsenal_thorium_greatsword", "arsenal_thorium_katana", "arsenal_thorium_rapier", "arsenal_thorium_saber", "arsenal_thorium_battleaxe",
            "arsenal_thorium_war_axe", "arsenal_thorium_warhammer", "arsenal_thorium_mace", "arsenal_thorium_halberd", "arsenal_thorium_glaive", "arsenal_thorium_pike",
            "arsenal_thorium_lance", "arsenal_thorium_quarterstaff", "arsenal_thorium_scythe", "arsenal_thorium_javelin", "arsenal_thorium_throwing_knife", "arsenal_thorium_tomahawk",
            "arsenal_thorium_cestus", "arsenal_thorium_shield", "arsenal_thorium_tower_shield", "arsenal_uranium_dagger", "arsenal_uranium_parrying_dagger", "arsenal_uranium_longsword",
            "arsenal_uranium_greatsword", "arsenal_uranium_katana", "arsenal_uranium_rapier", "arsenal_uranium_saber", "arsenal_uranium_battleaxe", "arsenal_uranium_war_axe",
            "arsenal_uranium_warhammer", "arsenal_uranium_mace", "arsenal_uranium_halberd", "arsenal_uranium_glaive", "arsenal_uranium_pike", "arsenal_uranium_lance",
            "arsenal_uranium_quarterstaff", "arsenal_uranium_scythe", "arsenal_uranium_javelin", "arsenal_uranium_throwing_knife", "arsenal_uranium_tomahawk", "arsenal_uranium_cestus",
            "arsenal_uranium_shield", "arsenal_uranium_tower_shield", "arsenal_radium_dagger", "arsenal_radium_parrying_dagger", "arsenal_radium_longsword", "arsenal_radium_greatsword",
            "arsenal_radium_katana", "arsenal_radium_rapier", "arsenal_radium_saber", "arsenal_radium_battleaxe", "arsenal_radium_war_axe", "arsenal_radium_warhammer",
            "arsenal_radium_mace", "arsenal_radium_halberd", "arsenal_radium_glaive", "arsenal_radium_pike", "arsenal_radium_lance", "arsenal_radium_quarterstaff",
            "arsenal_radium_scythe", "arsenal_radium_javelin", "arsenal_radium_throwing_knife", "arsenal_radium_tomahawk", "arsenal_radium_cestus", "arsenal_radium_shield",
            "arsenal_radium_tower_shield", "arsenal_bismuth_dagger", "arsenal_bismuth_parrying_dagger", "arsenal_bismuth_longsword", "arsenal_bismuth_greatsword", "arsenal_bismuth_katana",
            "arsenal_bismuth_rapier", "arsenal_bismuth_saber", "arsenal_bismuth_battleaxe", "arsenal_bismuth_war_axe", "arsenal_bismuth_warhammer", "arsenal_bismuth_mace",
            "arsenal_bismuth_halberd", "arsenal_bismuth_glaive", "arsenal_bismuth_pike", "arsenal_bismuth_lance", "arsenal_bismuth_quarterstaff", "arsenal_bismuth_scythe",
            "arsenal_bismuth_javelin", "arsenal_bismuth_throwing_knife", "arsenal_bismuth_tomahawk", "arsenal_bismuth_cestus", "arsenal_bismuth_shield", "arsenal_bismuth_tower_shield",
            "arsenal_polonium_dagger", "arsenal_polonium_parrying_dagger", "arsenal_polonium_longsword", "arsenal_polonium_greatsword", "arsenal_polonium_katana", "arsenal_polonium_rapier",
            "arsenal_polonium_saber", "arsenal_polonium_battleaxe", "arsenal_polonium_war_axe", "arsenal_polonium_warhammer", "arsenal_polonium_mace", "arsenal_polonium_halberd",
            "arsenal_polonium_glaive", "arsenal_polonium_pike", "arsenal_polonium_lance", "arsenal_polonium_quarterstaff", "arsenal_polonium_scythe", "arsenal_polonium_javelin",
            "arsenal_polonium_throwing_knife", "arsenal_polonium_tomahawk", "arsenal_polonium_cestus", "arsenal_polonium_shield", "arsenal_polonium_tower_shield", "arsenal_plutonium_dagger",
            "arsenal_plutonium_parrying_dagger", "arsenal_plutonium_longsword", "arsenal_plutonium_greatsword", "arsenal_plutonium_katana", "arsenal_plutonium_rapier", "arsenal_plutonium_saber",
            "arsenal_plutonium_battleaxe", "arsenal_plutonium_war_axe", "arsenal_plutonium_warhammer", "arsenal_plutonium_mace", "arsenal_plutonium_halberd", "arsenal_plutonium_glaive",
            "arsenal_plutonium_pike", "arsenal_plutonium_lance", "arsenal_plutonium_quarterstaff", "arsenal_plutonium_scythe", "arsenal_plutonium_javelin", "arsenal_plutonium_throwing_knife",
            "arsenal_plutonium_tomahawk", "arsenal_plutonium_cestus", "arsenal_plutonium_shield", "arsenal_plutonium_tower_shield",
    };

    static void nodes() {
        bonus("arms_steel", "steel_longsword", "Steel arms", "Every blade, polearm and shield made of steel. Craft any one of them to discover them all.", 2, 3, EQUIPEMENT, SYS_METALS, "steel");
        group("arms_steel", "steel_dagger", "steel_parrying_dagger", "steel_longsword", "steel_greatsword", "steel_katana", "steel_rapier", "steel_saber", "steel_battleaxe", "steel_war_axe", "steel_warhammer", "steel_mace", "steel_halberd", "steel_glaive", "steel_pike", "steel_lance", "steel_quarterstaff", "steel_scythe", "steel_javelin", "steel_throwing_knife", "steel_tomahawk", "steel_cestus", "steel_shield", "steel_tower_shield");
        bonus("arms_lead", "lead_longsword", "Lead arms", "Every blade, polearm and shield made of lead. Heavy: slows what it hits. Craft any one of them to discover them all.", 4, 0, EQUIPEMENT, SYS_METALS, "lead");
        group("arms_lead", "lead_dagger", "lead_parrying_dagger", "lead_longsword", "lead_greatsword", "lead_katana", "lead_rapier", "lead_saber", "lead_battleaxe", "lead_war_axe", "lead_warhammer", "lead_mace", "lead_halberd", "lead_glaive", "lead_pike", "lead_lance", "lead_quarterstaff", "lead_scythe", "lead_javelin", "lead_throwing_knife", "lead_tomahawk", "lead_cestus", "lead_shield", "lead_tower_shield");
        bonus("arms_thorium", "thorium_longsword", "Thorium arms", "Every blade, polearm and shield made of thorium. Solid. Nothing more, nothing less. Craft any one of them to discover them all.", 9, 4, EQUIPEMENT, SYS_THORIUM, "th_ingot");
        group("arms_thorium", "thorium_dagger", "thorium_parrying_dagger", "thorium_longsword", "thorium_greatsword", "thorium_katana", "thorium_rapier", "thorium_saber", "thorium_battleaxe", "thorium_war_axe", "thorium_warhammer", "thorium_mace", "thorium_halberd", "thorium_glaive", "thorium_pike", "thorium_lance", "thorium_quarterstaff", "thorium_scythe", "thorium_javelin", "thorium_throwing_knife", "thorium_tomahawk", "thorium_cestus", "thorium_shield", "thorium_tower_shield");
        group("u_sword", "uranium_sword", "uranium_dagger", "uranium_parrying_dagger", "uranium_longsword", "uranium_greatsword", "uranium_katana", "uranium_rapier", "uranium_saber", "uranium_battleaxe", "uranium_war_axe", "uranium_warhammer", "uranium_mace", "uranium_halberd", "uranium_glaive", "uranium_pike", "uranium_lance", "uranium_quarterstaff", "uranium_scythe", "uranium_javelin", "uranium_throwing_knife", "uranium_tomahawk", "uranium_cestus", "uranium_shield", "uranium_tower_shield");
        group("rt_sword", "radium_sword", "radium_dagger", "radium_parrying_dagger", "radium_longsword", "radium_greatsword", "radium_katana", "radium_rapier", "radium_saber", "radium_battleaxe", "radium_war_axe", "radium_warhammer", "radium_mace", "radium_halberd", "radium_glaive", "radium_pike", "radium_lance", "radium_quarterstaff", "radium_scythe", "radium_javelin", "radium_throwing_knife", "radium_tomahawk", "radium_cestus", "radium_shield", "radium_tower_shield");
        bonus("arms_bismuth", "bismuth_longsword", "Bismuth arms", "Every blade, polearm and shield made of bismuth. Brittle, but enchantments love it. Craft any one of them to discover them all.", 2, 3, EQUIPEMENT, SYS_POLONIUM, "po_bismuth");
        group("arms_bismuth", "bismuth_dagger", "bismuth_parrying_dagger", "bismuth_longsword", "bismuth_greatsword", "bismuth_katana", "bismuth_rapier", "bismuth_saber", "bismuth_battleaxe", "bismuth_war_axe", "bismuth_warhammer", "bismuth_mace", "bismuth_halberd", "bismuth_glaive", "bismuth_pike", "bismuth_lance", "bismuth_quarterstaff", "bismuth_scythe", "bismuth_javelin", "bismuth_throwing_knife", "bismuth_tomahawk", "bismuth_cestus", "bismuth_shield", "bismuth_tower_shield");
        group("pt_sword", "polonium_sword", "polonium_dagger", "polonium_parrying_dagger", "polonium_longsword", "polonium_greatsword", "polonium_katana", "polonium_rapier", "polonium_saber", "polonium_battleaxe", "polonium_war_axe", "polonium_warhammer", "polonium_mace", "polonium_halberd", "polonium_glaive", "polonium_pike", "polonium_lance", "polonium_quarterstaff", "polonium_scythe", "polonium_javelin", "polonium_throwing_knife", "polonium_tomahawk", "polonium_cestus", "polonium_shield", "polonium_tower_shield");
        group("put_sword", "plutonium_sword", "plutonium_dagger", "plutonium_parrying_dagger", "plutonium_longsword", "plutonium_greatsword", "plutonium_katana", "plutonium_rapier", "plutonium_saber", "plutonium_battleaxe", "plutonium_war_axe", "plutonium_warhammer", "plutonium_mace", "plutonium_halberd", "plutonium_glaive", "plutonium_pike", "plutonium_lance", "plutonium_quarterstaff", "plutonium_scythe", "plutonium_javelin", "plutonium_throwing_knife", "plutonium_tomahawk", "plutonium_cestus", "plutonium_shield", "plutonium_tower_shield");
    }

    private UraniumArsenalTree() {}
}
