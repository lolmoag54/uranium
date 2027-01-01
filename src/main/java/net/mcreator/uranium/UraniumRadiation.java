package net.mcreator.uranium;

import com.mojang.serialization.Codec;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Radiation (ticket UM-8 « Plastique », 2026-12-14). Element MCreator « Code personnalise » verrouille.
 *
 * Chaque seconde, pour chaque joueur : debit (rad/s) = somme sur l'inventaire de poids x racine(nombre),
 * + reacteur qui tourne a moins de 4 blocs, + dimension « radioactive wasteland ».
 * Chaque piece de la combinaison anti-radiation (hazmat_suit_*) bloque 25 % ; la combinaison complete bloque tout.
 * La dose (0..1000) monte du debit recu et redescend de 2 par seconde sans exposition ; elle est remise a 0 a la mort.
 * Effets : faim des 100, faiblesse des 250, nausee des 450, poison des 650, wither des 850 (jamais en creatif).
 * Le compteur Geiger (geigercounter) affiche debit et dose quand on le tient ; clic droit = rapport complet.
 * Pour equilibrer : modifier SOURCES et les seuils ci-dessous, rien d'autre.
 */
@EventBusSubscriber(modid = UraniumRadiation.MODID)
public final class UraniumRadiation {
    public static final String MODID = "uranium";

    // ----------------------------------------------------------------- reglages
    /** rad/s par objet (nom de registre du mod) ; une pile de n objets compte poids x racine(n). */
    public static final Map<String, Double> SOURCES = new HashMap<>();
    static {
        // minerais et premieres etapes : faibles
        src(0.02, "rawuranium", "rawuranium_deepslate");
        src(0.03, "cruched_rawuranium", "penchblende", "powderedfertilizedsoil");
        src(0.05, "yellowcake", "uraniumdioxide", "depleteduranium", "uraniumhexafluoride");
        src(0.10, "pitchblendeconcentrate", "rdiderouscapsule", "radiferouscapsuleanalysed", "invalidradiferouscapsule");
        // uranium enrichi et combustible
        src(0.30, "enricheduranium", "radiferousconcentrate", "liquified_radiferouscencentrate", "rawradiumore");
        src(0.20, "uraniumpellet");
        src(1.00, "fuelrod", "irradiatedtarget");
        src(0.70, "moxpellet");
        src(0.30, "vitrified_waste");
        src(1.50, "moxfuelrod", "purifiedplutonium", "cooledspentfuelrod", "plutoniumnitrate");
        src(0.80, "radiferouscrystal", "poloniumnitrate");
        src(0.50, "poloniumplatedcopper", "poloniumingot");
        src(2.00, "plutoniumdioxide", "plutoniumcomponent", "plutoniumingot");
        src(3.00, "fissionwaste", "plutoniumcore");
        src(4.00, "spentfuelrod");
        src(4.50, "poloniumblock");
        src(6.00, "plutoniumblock");
    }
    static final double REACTOR_NEARBY = 2.0;      // reacteur en marche a moins de 4 blocs
    static final double WASTELAND = 1.5;           // dimension radioactive
    static final double MAX_DOSE = 1000, DECAY = 2;
    static final double HUNGER = 100, WEAKNESS = 250, NAUSEA = 450, POISON = 650, WITHER = 850;
    static final String[] SUIT = { "hazmat_suit_helmet", "hazmat_suit_chestplate", "hazmat_suit_leggings", "hazmat_suit_boots" };
    static final String GEIGER = "geigercounter";

    // ----------------------------------------------------------------- donnees
    public static final AttachmentType<Double> DOSE =
            AttachmentType.<Double>builder(() -> 0.0).serialize(Codec.DOUBLE.fieldOf("dose")).build();
    static final Map<UUID, double[]> LAST = new HashMap<>(); // {debit brut, debit recu, protection}

    static void src(double w, String... ids) { for (String id : ids) SOURCES.put(id, w); }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, h -> h.register(Identifier.fromNamespaceAndPath(MODID, "radiation_dose"), DOSE));
    }

    static String modPath(ItemStack st) {
        if (st.isEmpty()) return null;
        Identifier id = BuiltInRegistries.ITEM.getKey(st.getItem());
        return MODID.equals(id.getNamespace()) ? id.getPath() : null;
    }

    static int suitPieces(ServerPlayer sp) {
        int n = 0;
        EquipmentSlot[] slots = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
        for (int i = 0; i < 4; i++) if (SUIT[i].equals(modPath(sp.getItemBySlot(slots[i])))) n++;
        return n;
    }

    static double inventoryRate(ServerPlayer sp) {
        Inventory inv = sp.getInventory();
        double r = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            String p = modPath(st);
            if (p == null) continue;
            r += UraniumGear.leak(st);
            Double w = SOURCES.get(p);
            if (w != null) r += w * Math.sqrt(st.getCount());
        }
        return r;
    }

    static boolean reactorNearby(Level level, BlockPos c) {
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-4, -3, -4), c.offset(4, 3, 4))) {
            if (!level.isLoaded(p)) continue;
            BlockState s = level.getBlockState(p);
            if (UraniumStructures.PART != null && s.is(UraniumStructures.PART)) { // une piece du grand reacteur : c'est le pupitre qui sait s'il tourne
                BlockPos r = UraniumStructures.reactor(level, p);
                if (r == null || !level.isLoaded(r)) continue;
                s = level.getBlockState(r);
            }
            Property<?> prop = s.getBlock().getStateDefinition().getProperty("burn");
            if (!(prop instanceof IntegerProperty ip) || s.getValue(ip) <= 0) continue;
            Identifier id = BuiltInRegistries.BLOCK.getKey(s.getBlock());
            if (MODID.equals(id.getNamespace()) && "reactor".equals(id.getPath())) return true;
        }
        return false;
    }

    static boolean holdsGeiger(ServerPlayer sp) {
        return GEIGER.equals(modPath(sp.getMainHandItem())) || GEIGER.equals(modPath(sp.getOffhandItem()));
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 0) return;
        Level level = sp.level();
        double raw = inventoryRate(sp);
        if (reactorNearby(level, sp.blockPosition())) raw += REACTOR_NEARBY;
        if (level.dimension().toString().contains("radioactivewasteland") && !UraniumClimate.filtered(sp)) raw += WASTELAND; // l'air d'une salle climatisee est filtre
        raw += UraniumEnchantments.contamination(sp);
        raw += UraniumMeltdown.radiation((net.minecraft.server.level.ServerLevel) level, sp.blockPosition()); // retombees
        raw += UraniumNuclear.storage((net.minecraft.server.level.ServerLevel) level, sp.blockPosition());    // dechets mal ranges
        int pieces = suitPieces(sp);
        double rate = raw * (1.0 - 0.25 * pieces) * (1.0 - UraniumEnchantments.lining(sp)) * UraniumNuclear.iodine(sp);
        if (raw > 0.001) UraniumEnchantments.stride(sp);
        LAST.put(sp.getUUID(), new double[] { raw, rate, pieces });

        boolean exempt = sp.isCreative() || sp.isSpectator();
        double dose = sp.getData(DOSE);
        double before = dose;
        if (!exempt) {
            dose = rate > 0.001 ? Math.min(MAX_DOSE, dose + rate) : Math.max(0, dose - DECAY - UraniumEnchantments.extraDecay(sp));
            if (dose != before) sp.setData(DOSE, dose);
            if (dose >= HUNGER) sp.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0, false, true));
            if (dose >= WEAKNESS) sp.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, true));
            if (dose >= NAUSEA) sp.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120, 0, false, true));
            if (dose >= POISON) sp.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0, false, true));
            if (dose >= WITHER) sp.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0, false, true));
            if (before < HUNGER && dose >= HUNGER && !holdsGeiger(sp) && !UraniumEnchantments.geigerSense(sp))
                sp.sendOverlayMessage(Component.literal("§eYou feel sick: radiation exposure (☢ " + (int) dose + ")"));
        }

        UraniumNuclear.report(sp, rate, dose);
        boolean counter = holdsGeiger(sp);
        if (counter || (UraniumEnchantments.geigerSense(sp) && (rate > 0.001 || dose > 0))) {
            String col = rate <= 0.001 ? "§a" : rate < 1 ? "§e" : rate < 3 ? "§6" : "§c";
            sp.sendOverlayMessage(Component.literal(col + "☢ " + String.format("%.2f", rate) + " rad/s §7| dose §f" + (int) dose + "§7/1000"
                    + (pieces > 0 ? " §7| suit §f" + (pieces * 25) + "%" : "")));
            int clicks = !counter || rate <= 0.001 ? 0 : (int) Math.min(4, Math.ceil(rate));
            for (int i = 0; i < clicks; i++)
                level.playSound(null, sp.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.35f, 1.6f + 0.2f * i);
        }
    }

    @SubscribeEvent
    public static void geigerReport(PlayerInteractEvent.RightClickItem e) {
        if (!(e.getEntity() instanceof ServerPlayer sp) || !GEIGER.equals(modPath(e.getItemStack()))) return;
        double[] l = LAST.getOrDefault(sp.getUUID(), new double[] { 0, 0, 0 });
        double dose = sp.getData(DOSE);
        String state = dose >= WITHER ? "§4lethal" : dose >= POISON ? "§cpoisoned" : dose >= NAUSEA ? "§6nauseous" : dose >= WEAKNESS ? "§eweak"
                : dose >= HUNGER ? "§ehungry" : "§ahealthy";
        sp.sendSystemMessage(Component.literal("§6☢ Geiger counter §7- around you: §f" + String.format("%.2f", l[0]) + " rad/s§7, received: §f"
                + String.format("%.2f", l[1]) + " rad/s §7(suit " + (int) (l[2] * 25) + "%)"));
        sp.sendSystemMessage(Component.literal("§7Dose: §f" + (int) dose + "§7/1000 - " + state + "§7. Thresholds: hunger 100, weakness 250, nausea 450, poison 650, wither 850."));
    }
}
