package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.mcreator.uranium.init.UraniumModBlockEntities;

/**
 * La coulee (2026-12-31) : fabriquer en direct, par le geste. Code personnalise verrouille. Modeles et recettes : tools/atelier/coulee.js.
 *  - casting_booth : le joueur entre, les moules se ferment sur lui et l'armure est coulee piece par piece sur son corps ;
 *  - weapon_foundry : une presse coule n'importe quelle arme ou bouclier d'UraniumArsenal, les outils (TOOLS) et les pieces d'acier des armes a feu.
 * Meme deroule aux deux : attente, coulee, refroidissement (le joueur trempe au bon moment), ouverture. La trempe fait la qualite : maitresse, normale ou fissuree.
 * Tout l'etat est dans les donnees de l'entite de bloc : elles sont sauvees et envoyees aux clients telles quelles. Le metal n'est retire qu'a la trempe : une coulee interrompue ne perd rien.
 * Plutonium : chaque coulee ajoute CRIT de criticite, qui redescend avec le temps. Au-dela de 100, le creuset saute.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumCasting {
    static final String BOOTH = "casting_booth", FOUNDRY = "weapon_foundry", LINER = "casting_liner";
    static final int IDLE = 0, READY = 1, POUR = 2, COOL = 3, OPEN = 4;
    static final int WAIT = 40, POURING = 54, OPENING = 28, TANK = 32, CRIT = 50, LEAVE = -1;
    static final double DECAY = 0.2;
    static final int CRACKED = 1, SOUND = 2, MASTER = 3;
    /** Ecart accepte autour du point de trempe, en part du refroidissement. */
    static final float PERFECT = 0.035f, GOOD = 0.12f;

    /** pace : duree du refroidissement en ticks ; armor : la cabine sait en faire une armure. */
    record Metal(String id, String name, String ingot, int color, int pace, boolean armor) {}
    static final Map<String, Metal> METALS = new java.util.LinkedHashMap<>();
    static {
        int[] color = {UraniumVfx.STEEL, 0x7D8794, UraniumVfx.THORIUM, UraniumVfx.URANIUM, UraniumVfx.RADIUM, 0xE08AC8, UraniumVfx.POLONIUM, UraniumVfx.PLUTONIUM}, pace = {90, 110, 100, 84, 84, 90, 74, 66};
        int i = 0;
        for (UraniumArsenal.Metal m : UraniumArsenal.METALS.values()) { METALS.put(m.id(), new Metal(m.id(), m.name(), m.ingot(), color[i], pace[i], i > 1 && i != 5)); i++; }
        METALS.put("ordnance", new Metal("ordnance", "Ordnance Steel", "ordnance_steel", 0xC8CDD2, 80, false));
    }
    static final String[] PARTS = {"boots", "leggings", "chestplate", "helmet"}, TITLES = {"Boots", "Leggings", "Chest", "Helmet"};
    static final int[] COST = {4, 7, 8, 5};
    /** Outils coules a la fonderie (lingots), pour les metaux qui en ont. Ils n'ont plus de recette d'etabli. */
    static final Map<String, Integer> TOOLS = new java.util.LinkedHashMap<>();
    static { TOOLS.put("sword", 2); TOOLS.put("pickaxe", 3); TOOLS.put("axe", 3); TOOLS.put("shovel", 1); TOOLS.put("hoe", 2); }
    /** Lingots pour chaque arme et bouclier de l'arsenal, qui ne se font plus qu'ici. */
    static final Map<String, Integer> ARMS = Map.ofEntries(Map.entry("dagger", 1), Map.entry("parrying_dagger", 2), Map.entry("longsword", 2), Map.entry("greatsword", 4), Map.entry("katana", 2), Map.entry("rapier", 4),
            Map.entry("saber", 2), Map.entry("battleaxe", 5), Map.entry("war_axe", 3), Map.entry("warhammer", 6), Map.entry("mace", 4), Map.entry("halberd", 4), Map.entry("glaive", 2), Map.entry("pike", 1), Map.entry("lance", 2),
            Map.entry("quarterstaff", 1), Map.entry("scythe", 3), Map.entry("javelin", 1), Map.entry("throwing_knife", 1), Map.entry("tomahawk", 1), Map.entry("cestus", 3), Map.entry("shield", 1), Map.entry("tower_shield", 8));
    /** Marteau de mine (UraniumGear) : tous les metaux en ont un, le prix monte avec la taille du trou. */
    static final String HAMMER = "mining_hammer";
    static final Map<String, Integer> HAMMERS = Map.of("steel", 6, "lead", 6, "bismuth", 6, "thorium", 8, "uranium", 10, "radium", 14, "polonium", 16, "plutonium", 24);
    static final List<String> TOOL_METALS = List.of("uranium", "radium", "polonium", "plutonium");
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

    /** Moules de la fonderie pour ce metal, dans l'ordre ou la console les fait defiler. */
    static List<String> shapes(String metal) {
        if (metal.equals("ordnance")) return List.of("rifled_barrel", "receiver");
        List<String> l = new ArrayList<>(UraniumArsenal.TYPES.keySet());
        l.addAll(UraniumArsenal.GUARDS.keySet());
        if (TOOL_METALS.contains(metal)) l.addAll(TOOLS.keySet());
        l.add(HAMMER);
        return l;
    }
    private static String shape(CompoundTag d, String metal) { List<String> l = shapes(metal); return l.get(Math.floorMod(d.getIntOr("shape", 0), l.size())); }
    static String product(CompoundTag d) {
        String m = d.getStringOr("metal", "");
        if (!METALS.containsKey(m)) return "";
        return product(m, shape(d, m));
    }
    static String product(String metal, String shape) { return metal.equals("ordnance") ? shape : metal + "_" + shape; }
    /** Lingots pour un moule. */
    static int cost(String metal, String shape) { return shape.equals(HAMMER) ? HAMMERS.getOrDefault(metal, 6) : TOOLS.getOrDefault(shape, ARMS.getOrDefault(shape, 2)); }
    /** Objets sortis d'une seule coulee : les armes de jet viennent par lots. */
    static int count(String shape) { return shape.equals("throwing_knife") ? 4 : shape.equals("javelin") ? 2 : 1; }

    static double crit(CompoundTag d, long now) { return Math.max(0, d.getDoubleOr("crit", 0) - DECAY * Math.max(0, now - d.getLongOr("critAt", 0))); }
    static boolean station(String path) { return path.equals(BOOTH) || path.equals(FOUNDRY); }
    /** Le centre de la machine, derriere sa console. */
    static Vec3 center(BlockPos q, BlockState s) { return Vec3.atBottomCenterOf(q.relative(UraniumReactor.facing(s).getOpposite(), UraniumReactor.path(s).equals(BOOTH) ? 4 : 2)); }
    private static void say(Player p, String s, ChatFormatting c) { UraniumColossus.say(p, s, c); }

    /** L'armure en uranium a disparu le 2027-01-01 : celles des mondes existants deviennent la combinaison isolee. */
    @SubscribeEvent
    public static void alias(RegisterEvent e) {
        e.register(Registries.ITEM, h -> { for (int i = 0; i < 4; i++) BuiltInRegistries.ITEM.addAlias(UraniumReactor.id("uranium_armor_" + PARTS[i]), UraniumReactor.id(armor("uranium", i))); });
    }

    /** Outils en volume (tools/atelier/outils_fins.js) : leur modele est pris dans items/tool, MCreator reecrit le sien. */
    @SubscribeEvent
    public static void toolModels(ModifyDefaultComponentsEvent e) { for (String m : TOOL_METALS) for (String t : TOOLS.keySet()) e.modify(UraniumBosses.item(m + "_" + t), (b, c, i) -> b.set(DataComponents.ITEM_MODEL, UraniumReactor.id("tool/" + m + "_" + t))); }

    // ================================================================== paquet : la touche de trempe. elapsed : ticks de refroidissement vus par le client
    public record Press(BlockPos pos, int elapsed) implements CustomPacketPayload {
        public static final Type<Press> TYPE = new Type<>(UraniumReactor.id("casting_press"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Press> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Press::pos, ByteBufCodecs.VAR_INT, Press::elapsed, Press::new);
        @Override public Type<Press> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) { e.registrar("casting1").playToServer(Press.TYPE, Press.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p) press(p, m); })); }

    private static void press(ServerPlayer p, Press m) {
        ServerLevel l = p.level();
        if (!p.isAlive() || p.isSpectator() || p.distanceToSqr(Vec3.atCenterOf(m.pos)) > 64) return;
        CompoundTag d = UraniumReactor.data(l, m.pos);
        BlockState s = l.getBlockState(m.pos);
        String path = UraniumReactor.path(s);
        if (d == null || !station(path)) return;
        int phase = d.getIntOr("phase", IDLE);
        boolean mine = d.getStringOr("who", "").equals(p.getUUID().toString());
        if (m.elapsed == LEAVE) { if (path.equals(BOOTH) && mine && phase != OPEN) stop(l, m.pos, d, p, "Casting stopped. The metal stays in the crucible."); return; }
        if (phase == IDLE && path.equals(FOUNDRY)) begin(l, m.pos, d, p);
        else if (phase == READY && mine && d.getStringOr("metal", "").equals("plutonium")) phase(l, m.pos, d, POUR);
        else if (phase == COOL && mine) {
            int now = (int) (l.getGameTime() - d.getLongOr("at", 0));
            quench(l, m.pos, d, p, Mth.clamp(m.elapsed, now - 10, now)); // le retard du reseau ne coute pas la trempe
        }
    }

    // ================================================================== console
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        BlockState s = e.getLevel().getBlockState(e.getPos());
        String path = UraniumReactor.path(s);
        if (e.isCanceled() || !station(path)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        CompoundTag d = UraniumReactor.data(l, e.getPos());
        if (d == null) return;
        if (d.getIntOr("phase", IDLE) != IDLE) { say(p, "Casting in progress", ChatFormatting.YELLOW); return; }
        ItemStack held = p.getMainHandItem();
        int tank = d.getIntOr("tank", 0);
        String in = d.getStringOr("metal", "");
        CompoundTag cast = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        boolean scrap = cast.getIntOr("castQuality", 0) == CRACKED;
        Metal m = scrap ? METALS.get(cast.getStringOr("castMetal", "")) : METALS.values().stream().filter(x -> UraniumBosses.holds(held, x.ingot)).findFirst().orElse(null);
        if (m != null) {
            int n = scrap ? cast.getIntOr("castCost", 0) / 2 : Math.min(held.getCount(), TANK - tank);
            if (path.equals(BOOTH) && !m.armor) say(p, m.name + " makes no armor", ChatFormatting.RED);
            else if (tank > 0 && !in.equals(m.id)) say(p, "The crucible still holds " + METALS.get(in).name + ". Sneak and right-click to empty it.", ChatFormatting.RED);
            else if (n <= 0 && !scrap || tank + n > TANK) say(p, "The crucible is full", ChatFormatting.YELLOW);
            else {
                if (scrap) held.shrink(1); else held.consume(n, p);
                d.putString("metal", m.id);
                d.putInt("tank", tank + n);
                if (path.equals(FOUNDRY)) price(d);
                sync(l, e.getPos());
                Vec3 c = center(e.getPos(), s).add(0, path.equals(BOOTH) ? 5 : 3.8, 0);
                UraniumVfx.play(l, UraniumVfx.EMBERS, c, new Vec3(0, 1, 0), 1.2, UraniumVfx.FIRE);
                UraniumBosses.sound(l, c, "item.bucket.empty_lava", 0.8f, 1.1f);
                say(p, m.name + ": " + (tank + n) + " / " + TANK + " ingots in the crucible", ChatFormatting.GOLD);
            }
            return;
        }
        if (p.isSecondaryUseActive()) {
            if (tank <= 0) { say(p, "The crucible is empty", ChatFormatting.YELLOW); return; }
            p.getInventory().placeItemBackInInventory(new ItemStack(UraniumBosses.item(METALS.get(in).ingot), tank));
            d.putInt("tank", 0);
            sync(l, e.getPos());
            UraniumBosses.sound(l, Vec3.atCenterOf(e.getPos()), "item.bucket.fill_lava", 0.8f, 1);
            return;
        }
        if (tank <= 0) { say(p, "Put ingots in: right-click the console with them", ChatFormatting.YELLOW); return; }
        if (path.equals(BOOTH)) { say(p, "Take your armor off, carry a casting liner, and step into the booth", ChatFormatting.AQUA); return; }
        // moitie gauche de la console : moule precedent, moitie droite : moule suivant
        Vec3 hit = e.getHitVec().getLocation().subtract(Vec3.atCenterOf(e.getPos()));
        Direction left = UraniumReactor.facing(s).getClockWise();
        boolean back = hit.x * left.getStepX() + hit.z * left.getStepZ() > 0;
        d.putInt("shape", Math.floorMod(d.getIntOr("shape", 0) + (back ? -1 : 1), shapes(in).size()));
        price(d);
        sync(l, e.getPos());
        UraniumBosses.sound(l, Vec3.atCenterOf(e.getPos()), "block.iron_trapdoor.close", 0.5f, 1.5f);
    }

    /** Armure coulee par la cabine. L'uranium isole donne la combinaison isolee. */
    static String armor(String metal, int i) { return (metal.equals("uranium") ? "enriched_uranium_armor" : metal) + "_armor_" + PARTS[i]; }

    private static void price(CompoundTag d) { d.putInt("cost", cost(d.getStringOr("metal", ""), shape(d, d.getStringOr("metal", "")))); }

    // ================================================================== deroule
    private static void sync(ServerLevel l, BlockPos q) {
        BlockEntity be = l.getBlockEntity(q);
        if (be == null) return;
        be.setChanged();
        l.sendBlockUpdated(q, be.getBlockState(), be.getBlockState(), 2);
    }

    private static void phase(ServerLevel l, BlockPos q, CompoundTag d, int phase) {
        Metal m = METALS.get(d.getStringOr("metal", ""));
        long now = l.getGameTime();
        d.putInt("phase", phase);
        d.putLong("at", now);
        if (phase == POUR) {
            if (m.id.equals("plutonium")) { d.putDouble("crit", crit(d, now) + CRIT); d.putLong("critAt", now); }
            UraniumBosses.sound(l, center(q, l.getBlockState(q)), "block.piston.extend", 1, 0.6f);
        }
        if (phase == COOL) {
            int done = Integer.bitCount(d.getIntOr("marks", 0) & 0x1111 | d.getIntOr("marks", 0) >> 1 & 0x1111);
            d.putInt("pace", m.id.equals("uranium") ? Math.round(m.pace * (1 - 0.12f * done)) : m.pace); // uranium : chaque piece chauffe la suivante
            d.putFloat("zone", 0.45f + l.getRandom().nextFloat() * 0.35f);
        }
        UraniumReactor.set(l, q, "formed", phase != IDLE);
        sync(l, q);
    }

    private static void begin(ServerLevel l, BlockPos q, CompoundTag d, ServerPlayer p) {
        if (d.getIntOr("tank", 0) <= 0) { say(p, "Put ingots in first: right-click the console with them", ChatFormatting.YELLOW); return; }
        price(d);
        if (d.getIntOr("tank", 0) < d.getIntOr("cost", 1)) { say(p, "Not enough metal: " + d.getIntOr("cost", 1) + " ingots needed", ChatFormatting.RED); return; }
        if (!UraniumTechTree.TechTreeCommon.allowed(p, new ItemStack(UraniumBosses.item(product(d))))) { say(p, "Locked: discover the previous technologies first", ChatFormatting.RED); return; }
        d.putString("who", p.getUUID().toString());
        d.putInt("marks", 0);
        phase(l, q, d, POUR);
    }

    private static ItemStack piece(CompoundTag d, int i) { return new ItemStack(UraniumBosses.item(armor(d.getStringOr("metal", ""), i))); }

    /** Premiere piece a couler a partir de from : case vide, technologie connue. -1 : il n'y en a plus. */
    private static int next(ServerPlayer p, CompoundTag d, int from) {
        for (int i = from; i < 4; i++) if (p.getItemBySlot(SLOTS[i]).isEmpty() && UraniumTechTree.TechTreeCommon.allowed(p, piece(d, i))) return i;
        return -1;
    }

    private static void stop(ServerLevel l, BlockPos q, CompoundTag d, @Nullable ServerPlayer p, @Nullable String why) {
        d.putString("off", d.getStringOr("who", "")); // il faut sortir avant de recommencer
        d.putString("who", "");
        phase(l, q, d, IDLE);
        if (p != null && why != null) say(p, why, ChatFormatting.YELLOW);
    }

    private static boolean on(Player p, Vec3 c) { return Mth.square(p.getX() - c.x) + Mth.square(p.getZ() - c.z) < 0.8 && Math.abs(p.getY() - c.y) < 0.6; }

    /** Un joueur sur la grille d'une cabine chargee : la coulee commence. */
    private static void enter(ServerLevel l, BlockPos q, CompoundTag d, Vec3 c) {
        String off = d.getStringOr("off", "");
        ServerPlayer p = null;
        boolean gone = true;
        for (ServerPlayer o : l.players()) {
            boolean same = o.getUUID().toString().equals(off);
            if (same && Math.hypot(o.getX() - c.x, o.getZ() - c.z) < 1.2) gone = false; // meme en l'air : l'explosion le projette
            else if (on(o, c) && o.isAlive() && !o.isSpectator()) p = o;
        }
        if (gone && !off.isEmpty()) d.putString("off", "");
        if (p == null || d.getIntOr("tank", 0) <= 0) return;
        int i = next(p, d, 0);
        ServerPlayer who = p;
        if (i < 0) { say(p, java.util.Arrays.stream(SLOTS).anyMatch(x -> who.getItemBySlot(x).isEmpty()) ? "Locked: discover this armor first" : "Take off the armor you want to replace", ChatFormatting.YELLOW); return; }
        if (d.getIntOr("tank", 0) < COST[i]) { say(p, TITLES[i] + ": " + COST[i] + " ingots needed", ChatFormatting.YELLOW); return; }
        if (!l.noCollision(new AABB(c, c).inflate(2.4, 0, 1.4).expandTowards(0, 4.2, 0).move(0, 0.01, 0))) { say(p, "The booth is blocked: it needs 5 x 3 blocks, 5 high", ChatFormatting.RED); return; }
        if (!p.hasInfiniteMaterials()) {
            ItemStack liner = ItemStack.EMPTY;
            for (int k = 0; k < p.getInventory().getContainerSize(); k++) if (UraniumBosses.holds(p.getInventory().getItem(k), LINER)) liner = p.getInventory().getItem(k);
            if (liner.isEmpty()) { say(p, "Without a casting liner you would burn alive", ChatFormatting.RED); return; }
            liner.shrink(1);
        }
        d.putString("who", p.getUUID().toString());
        d.putInt("piece", i);
        d.putInt("marks", 0);
        // face a la console, un peu vers le haut : la camera passe au-dessus d'elle
        p.teleportTo(l, c.x, c.y, c.z, java.util.Set.of(), UraniumReactor.facing(l.getBlockState(q)).toYRot(), -14, true);
        UraniumBosses.sound(l, c, "block.beacon.activate", 1, 0.7f);
        phase(l, q, d, READY);
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        for (String id : new String[]{BOOTH, FOUNDRY}) for (BlockPos q : UraniumReactor.live(l, id)) {
            CompoundTag d = UraniumReactor.data(l, q);
            if (d == null) continue;
            BlockState s = l.getBlockState(q);
            boolean booth = id.equals(BOOTH);
            Vec3 c = center(q, s);
            int phase = d.getIntOr("phase", IDLE), t = (int) (l.getGameTime() - d.getLongOr("at", 0));
            Metal m = METALS.get(d.getStringOr("metal", ""));
            if (phase == IDLE || m == null) { if (booth && m != null && l.getGameTime() % 10 == 0) enter(l, q, d, c); continue; }
            String who = d.getStringOr("who", "");
            ServerPlayer p = who.isEmpty() ? null : l.getServer().getPlayerList().getPlayer(UUID.fromString(who));
            if (p != null && p.level() != l) p = null;
            if (booth) {
                if (p == null || !p.isAlive() || p.distanceToSqr(c) > 9) { stop(l, q, d, p, "Casting stopped"); continue; }
                if (!on(p, c)) p.teleportTo(c.x, c.y, c.z);
            }
            int piece = d.getIntOr("piece", 0), cost = booth ? COST[piece] : d.getIntOr("cost", 1);
            double top = booth ? new double[]{0.7, 1.2, 1.8, 2.4}[piece] : 1.35;
            boolean pu = m.id.equals("plutonium");
            if (m.id.equals("polonium") && t % 60 == 59 && phase != OPEN && d.getIntOr("tank", 0) > cost) { // il bout : ce qui attend s'evapore
                d.putInt("tank", d.getIntOr("tank", 0) - 1);
                UraniumVfx.play(l, UraniumVfx.VAPOR, c.add(0, booth ? 5.2 : 4, 0), new Vec3(0, 0.1, 0), 1.6, m.color);
                sync(l, q);
            }
            switch (phase) {
                case READY -> { if (!pu && t >= WAIT) phase(l, q, d, POUR); }
                case POUR -> {
                    if (t == 10) UraniumBosses.sound(l, c, "block.anvil.land", 0.5f, 0.6f);
                    if (t == 14) UraniumBosses.sound(l, c, "item.bucket.empty_lava", 1.2f, 0.7f);
                    if (t > 16 && t < 48 && t % 4 == 0) for (int k = -1; k <= 1; k += 2) {
                        Vec3 side = Vec3.atLowerCornerOf(UraniumReactor.facing(s).getClockWise().getUnitVec3i()).scale(k * (booth ? 0.84 : 0.62));
                        UraniumVfx.play(l, UraniumVfx.METAL, c.add(side).add(0, top + 0.1, 0), new Vec3(0, 1, 0), 0.7, UraniumVfx.FIRE);
                    }
                    if (t < POURING) break;
                    if (d.getDoubleOr("crit", 0) > 100) { burst(l, q, d, c, p, cost); break; }
                    phase(l, q, d, COOL);
                }
                case COOL -> {
                    if (t % 10 == 0) UraniumVfx.play(l, UraniumVfx.EMBERS, c.add(0, top, 0), new Vec3(0, 1, 0), 0.5, UraniumVfx.FIRE);
                    if (t >= d.getIntOr("pace", 80)) quench(l, q, d, p, t); // trop tard : le metal a fige tout seul
                }
                case OPEN -> {
                    if (t < OPENING) break;
                    int n = booth ? next(p, d, piece + 1) : -1;
                    if (n >= 0 && d.getIntOr("tank", 0) >= COST[n]) { d.putInt("piece", n); phase(l, q, d, READY); break; }
                    stop(l, q, d, p, !booth ? null : n >= 0 ? "Crucible empty: " + TITLES[n] + " needs " + COST[n] + " ingots" : "Casting finished. Step out.");
                }
                default -> {}
            }
        }
        HOT.entrySet().removeIf(h -> { // l'armure sort encore brulante : elle fume quelques secondes
            if (!(l.getPlayerByUUID(h.getKey()) instanceof ServerPlayer p)) return h.getValue() < l.getGameTime();
            if (l.getGameTime() % 6 == 0) UraniumVfx.play(l, l.getGameTime() % 12 == 0 ? UraniumVfx.EMBERS : UraniumVfx.VAPOR, p.position().add(0, 1.1, 0), new Vec3(0, 0.06, 0), 0.5, UraniumVfx.FIRE);
            return h.getValue() < l.getGameTime();
        });
    }
    private static final Map<UUID, Long> HOT = new HashMap<>();
    @SubscribeEvent public static void stopped(ServerStoppedEvent e) { HOT.clear(); }

    static int quality(float at, float zone) { float x = Math.abs(at - zone); return x <= PERFECT ? MASTER : x <= GOOD ? SOUND : CRACKED; }

    private static void quench(ServerLevel l, BlockPos q, CompoundTag d, @Nullable ServerPlayer p, int t) {
        BlockState s = l.getBlockState(q);
        boolean booth = UraniumReactor.path(s).equals(BOOTH);
        int pace = d.getIntOr("pace", 80), piece = d.getIntOr("piece", 0), cost = booth ? COST[piece] : d.getIntOr("cost", 1), quality = t >= pace ? CRACKED : quality(t / (float) pace, d.getFloatOr("zone", 0.6f));
        Metal m = METALS.get(d.getStringOr("metal", ""));
        Vec3 c = center(q, s), at = c.add(0, booth ? new double[]{0.4, 0.8, 1.3, 1.9}[piece] : 1.3, 0);
        d.putInt("tank", Math.max(0, d.getIntOr("tank", 0) - cost));
        d.putInt("marks", d.getIntOr("marks", 0) & ~(15 << piece * 4) | quality << piece * 4);
        if (booth) {
            ItemStack out = forged(piece(d, piece), m, cost, quality);
            if (p.getItemBySlot(SLOTS[piece]).isEmpty()) p.setItemSlot(SLOTS[piece], out); else p.getInventory().placeItemBackInInventory(out);
            HOT.put(p.getUUID(), l.getGameTime() + 160);
        } else {
            String id = product(d);
            ItemStack out;
            if (m.id.equals("ordnance")) out = quality == CRACKED ? new ItemStack(UraniumBosses.item(m.ingot), cost / 2) : new ItemStack(UraniumBosses.item(id), quality == MASTER ? 2 : 1); // une piece ne garde pas sa qualite : la belle coulee en donne deux
            else out = forged(new ItemStack(UraniumBosses.item(id), count(shape(d, m.id))), m, cost, quality);
            if (p != null && p.isAlive() && p.level() == l && p.distanceToSqr(c) < 100) p.getInventory().placeItemBackInInventory(out);
            else l.addFreshEntity(new ItemEntity(l, at.x, at.y, at.z, out, 0, 0.12, 0));
        }
        phase(l, q, d, OPEN);
        for (int k = 0; k < 4; k++) UraniumVfx.play(l, UraniumVfx.VAPOR, at.add(l.getRandom().nextGaussian() * 0.5, k * 0.15, l.getRandom().nextGaussian() * 0.4), new Vec3(l.getRandom().nextGaussian() * 0.06, 0.08, l.getRandom().nextGaussian() * 0.06), 1.8, 0xE8F2F6);
        UraniumBosses.sound(l, at, "block.fire.extinguish", 1.2f, 0.7f);
        UraniumBosses.sound(l, at, quality == MASTER ? "block.beacon.power_select" : quality == SOUND ? "block.anvil.use" : "block.glass.break", 0.9f, quality == MASTER ? 1.5f : 1);
        if (quality == MASTER) { UraniumBosses.fx(l, UraniumBosses.RING, at, 0.4, booth ? 3 : 1.6, 0, 14, m.color); UraniumVfx.play(l, UraniumVfx.FLARE, at, new Vec3(0, 1, 0), 1.6, m.color); }
        if (p != null) say(p, quality == MASTER ? "MASTERWORK" : quality == SOUND ? "Good quench" : t >= pace ? "Too late: the metal cracked" : "Bad quench: the metal cracked", quality == MASTER ? ChatFormatting.GOLD : quality == SOUND ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    /** Qualite notee sur une piece coulee ; 0 : piece ordinaire. */
    public static int quality(ItemStack s) { CustomData d = s.get(DataComponents.CUSTOM_DATA); return d == null ? 0 : d.copyTag().getIntOr("castQuality", 0); }

    /**
     * Marque la piece. Maitresse / fissuree : usure x 2 / x 0,4 ; degats x 1,25 / x 0,7 ; vitesse de minage x 1,3 / x 0,6 ; armures : protection x 1,25 / x 0,6 ; armures et boucliers : un coeur de plus / de moins.
     * L'armure du jeu plafonne a 30, bien en dessous des notres : la protection seule ne se sentirait pas, d'ou les degats recus (onIncoming). Une piece fissuree ne compte pas dans une armure complete (UraniumArmorSets),
     * et la console la refond contre la moitie du metal. Aspect : tools/atelier/trempe.js, MeleeRenderer, teinte des armures portees.
     */
    static ItemStack forged(ItemStack s, Metal m, int cost, int quality) {
        if (quality == SOUND) return s;
        boolean master = quality == MASTER;
        int color = master ? 0xFFD44A : 0xC8553D;
        String id = BuiltInRegistries.ITEM.getKey(s.getItem()).getPath();
        List<String> lore = new ArrayList<>();
        lore.add(master ? "Quenched at the perfect heat" : "Quenched at the wrong heat");
        if (s.isDamageableItem()) s.set(DataComponents.MAX_DAMAGE, Math.max(1, Math.round(s.getMaxDamage() * (master ? 2 : 0.4f))));
        ItemAttributeModifiers a = s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        if (a.modifiers().stream().anyMatch(x -> x.attribute().equals(Attributes.ATTACK_DAMAGE))) {
            s.set(DataComponents.ATTRIBUTE_MODIFIERS, new ItemAttributeModifiers(a.modifiers().stream().map(x -> !x.attribute().equals(Attributes.ATTACK_DAMAGE) ? x
                    : new ItemAttributeModifiers.Entry(x.attribute(), new AttributeModifier(x.modifier().id(), Math.round((x.modifier().amount() + 1) * (master ? 1.25 : 0.7) * 2) / 2.0 - 1, x.modifier().operation()), x.slot(), x.display())).toList()));
            if (!UraniumArsenal.ITEMS.containsKey(id)) { // outils
                Tool t = s.get(DataComponents.TOOL);
                if (t != null) s.set(DataComponents.TOOL, new Tool(t.rules().stream().map(r -> new Tool.Rule(r.blocks(), r.speed().map(v -> v * (master ? 1.3f : 0.6f)), r.correctForDrops())).toList(), t.defaultMiningSpeed(), t.damagePerBlock(), t.canDestroyBlocksInCreative()));
            }
        } else {
            Equippable e = s.get(DataComponents.EQUIPPABLE);
            boolean armor = e != null && e.slot().isArmor();
            a = new ItemAttributeModifiers(a.modifiers().stream().map(x -> !x.attribute().equals(Attributes.ARMOR) && !x.attribute().equals(Attributes.ARMOR_TOUGHNESS) ? x
                    : new ItemAttributeModifiers.Entry(x.attribute(), new AttributeModifier(x.modifier().id(), Math.round(x.modifier().amount() * (master ? 1.25 : 0.6)), x.modifier().operation()), x.slot(), x.display())).toList());
            s.set(DataComponents.ATTRIBUTE_MODIFIERS, a.withModifierAdded(Attributes.MAX_HEALTH, new AttributeModifier(UraniumReactor.id("cast_" + (armor ? e.slot().getName() : "shield")), master ? 2 : -2, AttributeModifier.Operation.ADD_VALUE), armor ? EquipmentSlotGroup.bySlot(e.slot()) : EquipmentSlotGroup.HAND));
            if (armor) {
                s.set(DataComponents.EQUIPPABLE, new Equippable(e.slot(), e.equipSound(), Optional.of(ResourceKey.create(EquipmentAssets.ROOT_ID, UraniumReactor.id("cast_armor"))), e.cameraOverlay(), e.allowedEntities(), e.dispensable(), e.swappable(), e.damageOnHurt(), e.equipOnInteract(), e.canBeSheared(), e.shearingSound()));
                s.set(DataComponents.DYED_COLOR, new DyedItemColor(master ? 0xFFE9B0 : 0x77645A));
                s.set(DataComponents.TOOLTIP_DISPLAY, s.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT).withHidden(DataComponents.DYED_COLOR, true));
                if (!master) lore.add("Does not count toward the full set");
            }
        }
        boolean scrap = !master && s.getCount() == 1 && cost > 1;
        if (scrap) lore.add("Melt it down at a casting console: half the metal back");
        s.set(DataComponents.ITEM_NAME, Component.literal(master ? "Masterwork " : "Cracked ").append(s.getItem().getName(s)).withColor(color));
        s.set(DataComponents.LORE, new ItemLore(lore.stream().<Component>map(x -> Component.literal(x).withStyle(y -> y.withItalic(false).withColor(color))).toList()));
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { t.putInt("castQuality", quality); if (scrap) { t.putString("castMetal", m.id); t.putInt("castCost", cost); } });
        return s;
    }

    /** Degats recus en plus ou en moins pour chaque piece d'armure coulee, en part. */
    static final float GUARD = -0.05f, LEAK = 0.08f;
    @SubscribeEvent
    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (e.getSource().is(DamageTypeTags.BYPASSES_ARMOR)) return;
        float k = 1;
        for (EquipmentSlot slot : SLOTS) { int q = quality(e.getEntity().getItemBySlot(slot)); k += q == MASTER ? GUARD : q == CRACKED ? LEAK : 0; }
        if (k != 1) e.setAmount(e.getAmount() * k);
    }

    /** Masse critique : un eclair bleu, et le creuset se vide sur tout le monde. Aucun bloc casse. */
    private static void burst(ServerLevel l, BlockPos q, CompoundTag d, Vec3 c, @Nullable ServerPlayer p, int cost) {
        Vec3 at = c.add(0, 1.4, 0);
        d.putInt("tank", Math.max(0, d.getIntOr("tank", 0) - cost));
        d.putDouble("crit", 0);
        UraniumBosses.fx(l, UraniumBosses.SPHERE, at, 0.5, 6, 0, 16, 0x5AB4FF);
        UraniumVfx.play(l, UraniumVfx.BLAST, at, new Vec3(0, 1, 0), 3.2, 0x5AB4FF);
        UraniumBosses.sound(l, at, "entity.generic.explode", 2, 0.7f);
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(6), LivingEntity::isAlive)) {
            Vec3 away = x.position().subtract(c);
            x.hurtServer(l, l.damageSources().explosion(null, null), (float) (22 * (1 - Math.min(0.8, away.length() / 7))));
            x.push(away.multiply(1, 0, 1).normalize().scale(0.8).add(0, 0.4, 0));
            x.hurtMarked = true;
            if (x instanceof ServerPlayer sp && !sp.isCreative()) sp.setData(UraniumRadiation.DOSE, Math.min(UraniumRadiation.MAX_DOSE, sp.getData(UraniumRadiation.DOSE) + 300 * (1 - UraniumRadiation.suitPieces(sp) * 0.25)));
        }
        stop(l, q, d, p, "PROMPT CRITICAL: let the plutonium settle between two castings");
    }

    /** Console cassee : le metal est rendu. */
    @SubscribeEvent
    public static void broken(BlockDropsEvent e) {
        if (!station(UraniumReactor.path(e.getState())) || e.getBlockEntity() == null) return;
        CompoundTag d = e.getBlockEntity().getPersistentData();
        Metal m = METALS.get(d.getStringOr("metal", ""));
        if (m != null && d.getIntOr("tank", 0) > 0) e.getDrops().add(new ItemEntity(e.getLevel(), e.getPos().getX() + 0.5, e.getPos().getY() + 0.5, e.getPos().getZ() + 0.5, new ItemStack(UraniumBosses.item(m.ingot), d.getIntOr("tank", 0))));
    }

    private UraniumCasting() {}

    // ================================================================== client : machines, camera, jauge
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        /** Tous les objets qui sortent d'une coulee. */
        private static List<String> castable() {
            List<String> ids = new ArrayList<>();
            for (Metal m : METALS.values()) {
                if (!m.id.equals("ordnance")) for (String s : shapes(m.id)) ids.add(product(m.id, s));
                if (m.armor) for (int i = 0; i < 4; i++) ids.add(armor(m.id, i));
            }
            return ids;
        }

        private static double attribute(ItemStack s, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a) { double v = 0; for (ItemAttributeModifiers.Entry x : s.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY).modifiers()) if (x.attribute().equals(a)) v += x.modifier().amount(); return v; }
        private static double mining(ItemStack s) { Tool t = s.get(DataComponents.TOOL); return t == null ? 0 : t.rules().stream().mapToDouble(r -> r.speed().orElse(0f)).max().orElse(0); }

        private static void stat(List<Component> out, String name, double now, double base) {
            if (now == 0) return;
            long gap = Math.round((now / base - 1) * 100);
            var line = Component.literal(" " + name + ": ").withStyle(ChatFormatting.GRAY).append(Component.literal(now == Math.rint(now) ? "" + (long) now : String.format(Locale.ROOT, "%.1f", now)).withStyle(ChatFormatting.WHITE));
            if (gap != 0) line.append(Component.literal((gap > 0 ? "  +" : "  ") + gap + "%").withColor(gap > 0 ? 0xFFD44A : 0xFF5A3C));
            out.add(line);
        }

        /** Chiffres de la piece, et leur ecart avec une piece ordinaire. */
        @SubscribeEvent
        public static void stats(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) {
            ItemStack s = e.getItemStack();
            var key = BuiltInRegistries.ITEM.getKey(s.getItem());
            if (!key.getNamespace().equals(UraniumBosses.MODID) || !castable().contains(key.getPath())) return;
            ItemStack base = new ItemStack(s.getItem());
            int q = quality(s);
            List<Component> out = new ArrayList<>();
            out.add(Component.literal(q == MASTER ? "Stats (masterwork)" : q == CRACKED ? "Stats (cracked)" : "Stats").withColor(q == MASTER ? 0xFFD44A : q == CRACKED ? 0xFF5A3C : 0xA0A8B0));
            double hit = attribute(s, Attributes.ATTACK_DAMAGE);
            if (hit != 0) stat(out, "Damage", hit + 1, attribute(base, Attributes.ATTACK_DAMAGE) + 1);
            if (!UraniumArsenal.ITEMS.containsKey(key.getPath()) && !key.getPath().endsWith("_sword")) stat(out, "Mining speed", mining(s), mining(base));
            double armor = attribute(s, Attributes.ARMOR);
            stat(out, "Armor", armor, attribute(base, Attributes.ARMOR));
            stat(out, "Toughness", attribute(s, Attributes.ARMOR_TOUGHNESS), attribute(base, Attributes.ARMOR_TOUGHNESS));
            if (s.isDamageableItem()) stat(out, "Durability", s.getMaxDamage(), base.getMaxDamage());
            double hearts = attribute(s, Attributes.MAX_HEALTH) / 2;
            if (hearts != 0) out.add(Component.literal(" Hearts: ").withStyle(ChatFormatting.GRAY).append(Component.literal((hearts > 0 ? "+" : "") + (long) hearts).withColor(hearts > 0 ? 0xFFD44A : 0xFF5A3C)));
            if (armor != 0 && (q == MASTER || q == CRACKED)) out.add(Component.literal(" Damage taken: ").withStyle(ChatFormatting.GRAY).append(Component.literal(q == MASTER ? "-5%" : "+8%").withColor(q == MASTER ? 0xFFD44A : 0xFF5A3C)));
            e.getToolTip().addAll(1, out);
        }

        private static final String[] STAR = {"...#...", "...#...", "..###..", "#######", "..###..", "...#...", "...#..."}, CRACK = {"...#...", "..##...", ".##....", "..###..", "....##.", "...##..", "...#..."};

        /** Dans l'inventaire : une etoile doree sur les pieces maitresses, une fissure rouge sur les pieces ratees. */
        @SubscribeEvent
        public static void badges(RegisterItemDecorationsEvent e) {
            for (String id : castable()) e.register(UraniumBosses.item(id), (g, font, s, x, y) -> {
                int q = quality(s);
                if (q != MASTER && q != CRACKED) return false;
                String[] p = q == MASTER ? STAR : CRACK;
                for (int shadow = 1; shadow >= 0; shadow--) for (int j = 0; j < 7; j++) for (int i = 0; i < 7; i++)
                    if (p[j].charAt(i) == '#') g.fill(x + i + shadow, y + j + shadow, x + i + 1 + shadow, y + j + 1 + shadow, shadow == 1 ? 0xE0100C08 : q == MASTER ? 0xFFFFD44A : 0xFFFF5A3C);
                return false;
            });
        }

        private Client() {}
        private static final int BACK = 0xC0101820, EDGE = 0xFF3A444E, WHITE = 0xFFE8ECEF, GREY = 0xFF8A97A3, GOLD = 0xFFFFD44A, OK = 0xFF7BE83A, RED = 0xFFFF5A4A, AMBER = 0xFFFFC25A;
        /** Sommet de chaque moule de la cabine, en unites (tools/atelier/coulee.js, MOLDS). */
        private static final float[] TOPS = {9, 17, 26.5f, 37};

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerBlockEntityRenderer(UraniumModBlockEntities.CASTING_BOOTH.get(), c -> new Draw(c, true));
            e.registerBlockEntityRenderer(UraniumModBlockEntities.WEAPON_FOUNDRY.get(), c -> new Draw(c, false));
        }

        static final class State extends BlockEntityRenderState { Direction facing = Direction.NORTH; int phase, piece, tank; float t, now; double crit, distance; final ItemStackRenderState item = new ItemStackRenderState(); boolean hologram; }

        static final class Draw implements BlockEntityRenderer<BlockEntity, State> {
            private final ItemModelResolver models;
            private final String mesh;
            private final boolean booth;
            Draw(BlockEntityRendererProvider.Context c, boolean booth) { models = c.itemModelResolver(); this.booth = booth; mesh = booth ? BOOTH : FOUNDRY; UraniumColossus.Client.forget(mesh); }

            @Override public State createRenderState() { return new State(); }
            @Override public boolean shouldRenderOffScreen() { return true; }
            @Override public int getViewDistance() { return 96; }
            @Override public AABB getRenderBoundingBox(BlockEntity be) { return new AABB(be.getBlockPos()).inflate(7, 7, 7); }

            @Override
            public void extractRenderState(BlockEntity be, State s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                Level l = be.getLevel();
                if (l == null) return;
                CompoundTag d = be.getPersistentData();
                Vec3 c = center(be.getBlockPos(), be.getBlockState());
                s.facing = UraniumReactor.facing(be.getBlockState());
                s.lightCoords = LevelRenderer.getLightCoords(l, BlockPos.containing(c.add(0, 1, 0)));
                s.distance = cam.distanceToSqr(c);
                s.phase = d.getIntOr("phase", IDLE);
                s.piece = d.getIntOr("piece", 0);
                s.tank = d.getIntOr("tank", 0);
                s.t = Math.max(0, l.getGameTime() - d.getLongOr("at", 0) + part);
                s.now = l.getGameTime() % 72000 + part;
                s.crit = crit(d, l.getGameTime());
                s.hologram = !booth && (s.phase == IDLE && s.tank > 0 || s.phase == OPEN && s.t > 8);
                s.item.clear();
                if (s.hologram) models.updateForTopItem(s.item, new ItemStack(UraniumReactor.item(product(d))), ItemDisplayContext.FIXED, l, null, 0);
            }

            /** 1 : moule ferme. */
            private static float shut(State s) { return (float) switch (s.phase) { case POUR -> UraniumColossus.ease(s.t / 10); case COOL -> 1; case OPEN -> 1 - UraniumColossus.ease((s.t - 3) / 12); default -> 0; }; }

            @Override
            public void submit(State s, PoseStack ps, SubmitNodeCollector out, CameraRenderState camera) {
                UraniumColossus.Client.Rig r = UraniumColossus.Client.rig(mesh);
                r.reset();
                float shut = shut(s), flow = s.phase == POUR ? Math.min(Mth.clamp((s.t - 12) / 5, 0, 1), Mth.clamp((POURING - 3 - s.t) / 4, 0, 1)) : 0, low = booth ? TOPS[s.piece] + 2 : 22.6f, high = booth ? 51 : 38.5f;
                boolean hot = s.phase == POUR && s.t > 22 || s.phase == COOL;
                r.get("bath").visible = s.tank > 0;
                r.shift("bath", new Vec3(0, s.tank * (booth ? 13.5 : 9) / TANK, 0));
                r.get("bath").xScale = r.get("bath").zScale = 1 + 0.32f * Math.min(1, s.tank / (float) TANK); // la cuve s'evase
                r.get("beacon").visible = s.crit > 55 && s.now % 10 < 5;
                for (String k : new String[]{"_l", "_r"}) {
                    r.get("stream" + k).visible = flow > 0;
                    r.get("stream" + k).yScale = Math.max(0.01f, (high - low) * Mth.clamp((s.t - 12) / 5, 0, 1));
                    r.get("stream" + k).xScale = r.get("stream" + k).zScale = Math.max(0.05f, flow * (1 + 0.12f * Mth.sin(s.now * 1.7f)));
                }
                if (booth) {
                    float reach = s.phase == OPEN ? (float) (UraniumColossus.ease(s.t / 4) * (1 - UraniumColossus.ease((s.t - 18) / 9))) : 0;
                    for (int i = 0; i < 2; i++) {
                        String k = i == 0 ? "_l" : "_r";
                        for (int p = 0; p < 4; p++) {
                            r.shift("mold" + p + k, new Vec3((i == 0 ? -15 : 15) * (1 - (p == s.piece ? shut : 0)), 0, 0));
                            r.get("hot" + p + k).visible = hot && p == s.piece;
                        }
                        r.get("arm" + k).xRot = Mth.lerp(reach, -0.15f, 0.35f) + 0.03f * Mth.sin(s.now * 0.05f + i);
                        r.get("fore" + k).xRot = Mth.lerp(reach, 0.35f, 0.1f + (3 - s.piece) * 0.16f) + reach * 0.06f * Mth.sin(s.now * 0.9f + i * 2);
                    }
                } else {
                    r.shift("lid", new Vec3(0, 13 * (1 - shut), 0));
                    r.get("hot").visible = hot;
                }
                if (s.phase == POUR) r.get("crucible").zRot = 0.015f * Mth.sin(s.now * 1.3f);
                ps.pushPose();
                ps.translate(0.5, 0, 0.5);
                ps.mulPose(Axis.YP.rotationDegrees(180 - s.facing.toYRot()));
                ps.translate(0, 0, booth ? 4 : 2);
                if (s.hologram) { // l'arme choisie flotte au-dessus du moule
                    ps.pushPose();
                    ps.translate(0, 1.55 + 0.03 * Mth.sin(s.now * 0.08f), 0.06);
                    ps.mulPose(Axis.YP.rotationDegrees(s.now * 1.6f % 360));
                    ps.scale(0.8f, 0.8f, 0.8f);
                    s.item.submit(ps, out, 0xF000F0, OverlayTexture.NO_OVERLAY, 0);
                    ps.popPose();
                }
                ps.scale(-1, -1, 1);
                ps.translate(0, -1.5, 0);
                UraniumColossus.Client.draw(r, r.hull, new UraniumColossus.Client.Look(s.lightCoords, true, 0, -1, false, false, UraniumColossus.Client.share(s.distance)), ps, out);
                ps.popPose();
            }
        }

        // -------------------------------------------------------------- ma machine : celle ou je coule, sinon la fonderie que je regarde
        private static @Nullable BlockEntity near;
        private static @Nullable CameraType before;
        private static boolean wasDown;

        private static boolean mine(BlockEntity be) { var p = Minecraft.getInstance().player; return p != null && be.getPersistentData().getIntOr("phase", IDLE) != IDLE && be.getPersistentData().getStringOr("who", "").equals(p.getUUID().toString()); }
        private static boolean inBooth() { return near != null && !near.isRemoved() && UraniumReactor.path(near.getBlockState()).equals(BOOTH) && mine(near); }
        /** Pour UraniumKeys : la touche ne sert que devant une machine de coulee. */
        static boolean active() { return near != null; }

        private static @Nullable BlockEntity find(Minecraft m) {
            if (m.player == null || m.level == null) return null;
            int x = m.player.chunkPosition().x(), z = m.player.chunkPosition().z();
            for (int i = -1; i < 2; i++) for (int j = -1; j < 2; j++) {
                LevelChunk c = m.level.getChunkSource().getChunkNow(x + i, z + j);
                if (c != null) for (BlockEntity be : c.getBlockEntities().values()) if (station(UraniumReactor.path(be.getBlockState())) && be.getBlockPos().distToCenterSqr(m.player.position()) < 64 && mine(be)) return be;
            }
            return m.hitResult instanceof BlockHitResult h && UraniumReactor.path(m.level.getBlockState(h.getBlockPos())).equals(FOUNDRY) ? m.level.getBlockEntity(h.getBlockPos()) : null;
        }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft m = Minecraft.getInstance();
            near = find(m);
            boolean in = inBooth();
            if (in && before == null) { before = m.options.getCameraType(); m.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }
            if (!in && before != null) { m.options.setCameraType(before); before = null; }
            boolean down = m.options.keyShift.isDown();
            if (in && down && !wasDown) ClientPacketDistributor.sendToServer(new Press(near.getBlockPos(), LEAVE));
            wasDown = down;
            while (UraniumKeys.QUENCH.consumeClick()) if (near != null) ClientPacketDistributor.sendToServer(new Press(near.getBlockPos(), (int) Mth.clamp(m.level.getGameTime() - near.getPersistentData().getLongOr("at", 0), 0, 1000)));
        }

        /** Dans la cabine, on ne bouge plus. */
        @SubscribeEvent
        public static void input(MovementInputUpdateEvent e) { if (inBooth()) UraniumCinema.Client.freeze(e.getInput()); }

        @SubscribeEvent
        public static void hud(RegisterGuiLayersEvent e) { e.registerAboveAll(UraniumReactor.id("casting_hud"), Client::panel); }

        /** Couleur d'un metal qui refroidit : blanc, jaune, orange, rouge, noir. */
        static int heat(float k) {
            float x = Mth.clamp(k, 0, 1) * 4;
            int[] c = {0xFFF6DC, 0xFFD24A, 0xFF8A1E, 0xC02A12, 0x2A1412};
            int i = Math.min(3, (int) x);
            float f = x - i;
            int o = 0xFF;
            for (int b = 16; b >= 0; b -= 8) o = o << 8 | (int) Mth.lerp(f, c[i] >> b & 255, c[i + 1] >> b & 255);
            return o;
        }

        private static void panel(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft m = Minecraft.getInstance();
            if (near == null || near.isRemoved() || m.level == null || m.options.hideGui) return;
            CompoundTag d = near.getPersistentData();
            Metal metal = METALS.get(d.getStringOr("metal", ""));
            boolean booth = UraniumReactor.path(near.getBlockState()).equals(BOOTH);
            int phase = d.getIntOr("phase", IDLE), tank = d.getIntOr("tank", 0);
            if (metal == null || tank <= 0 && phase == IDLE || phase != IDLE && !mine(near) || booth && phase == IDLE) return;
            long now = m.level.getGameTime();
            float t = now - d.getLongOr("at", 0) + dt.getGameTimeDeltaPartialTick(false);
            int color = 0xFF000000 | metal.color, w = 220, x = booth ? g.guiWidth() / 2 - w / 2 : 8, h = metal.id.equals("plutonium") ? 74 : 62, y = booth ? 6 : g.guiHeight() - h - 8, piece = d.getIntOr("piece", 0), marks = d.getIntOr("marks", 0);
            String key = "[" + UraniumKeys.QUENCH.shown() + "] ";
            g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xE007090B);
            g.fill(x, y, x + w, y + h, BACK);
            g.outline(x, y, w, h, EDGE);
            g.fill(x + 1, y + 1, x + w - 1, y + 13, 0xFF20272E);
            g.fill(x + 1, y + 13, x + w - 1, y + 14, color);
            g.text(m.font, booth ? "CASTING BOOTH" : "WEAPON FOUNDRY", x + 5, y + 3, WHITE);
            String stock = metal.name.toUpperCase(Locale.ROOT) + "  " + tank + " / " + TANK;
            g.text(m.font, stock, x + w - 5 - m.font.width(stock), y + 3, color);

            // les pieces, ou le moule choisi
            if (booth) for (int i = 0; i < 4; i++) {
                int q = marks >> i * 4 & 15, a = x + 5 + i * 53, c = q == MASTER ? GOLD : q == SOUND ? OK : q == CRACKED ? RED : i == piece ? WHITE : GREY;
                g.fill(a, y + 17, a + 51, y + 28, i == piece ? 0xFF2C353E : 0xFF0F1215);
                g.fill(a, y + 27, a + 51, y + 28, c);
                g.centeredText(m.font, TITLES[i], a + 25, y + 18, c);
            } else {
                String name = new ItemStack(UraniumReactor.item(product(d))).getHoverName().getString(), cost = d.getIntOr("cost", 1) + " ingots";
                g.text(m.font, m.font.plainSubstrByWidth(name, 140), x + 5, y + 18, WHITE);
                g.text(m.font, cost, x + w - 5 - m.font.width(cost), y + 18, tank >= d.getIntOr("cost", 1) || phase != IDLE ? OK : RED);
            }

            // jauge : la temperature du metal. Le radium ne montre sa zone qu'au debut : ensuite, il faut lire sa couleur
            int gx = x + 5, gy = y + 33, gw = w - 10;
            float pace = Math.max(1, d.getIntOr("pace", 80)), k = phase == COOL ? Mth.clamp(t / pace, 0, 1) : 0, zone = d.getFloatOr("zone", 0.6f);
            g.fill(gx - 1, gy - 1, gx + gw + 1, gy + 9, 0xFF07090B);
            if (phase == COOL) {
                for (int i = 0; i < gw; i += 2) g.fill(gx + i, gy, gx + i + 2, gy + 8, heat(i / (float) gw));
                if (!metal.id.equals("radium") || k < 0.35f) {
                    int a = gx + Math.round((zone - GOOD) * gw), b = gx + Math.round((zone + GOOD) * gw), p0 = gx + Math.round((zone - PERFECT) * gw), p1 = gx + Math.round((zone + PERFECT) * gw);
                    g.outline(a, gy - 1, b - a, 10, OK);
                    g.outline(p0, gy - 2, p1 - p0, 12, GOLD);
                }
                int n = gx + Math.round(k * gw);
                g.fill(n - 1, gy - 4, n + 1, gy + 12, 0xFFFFFFFF);
            } else if (phase == POUR) g.fill(gx, gy, gx + Math.round(gw * Mth.clamp((t - 12) / (POURING - 12f), 0, 1)), gy + 8, 0xFFFF8A1E);
            boolean pu = metal.id.equals("plutonium"), blink = m.player.tickCount / 4 % 2 == 0;
            double crit = crit(d, now);
            String line = switch (phase) {
                case IDLE -> key + "Pour    Right-click: change mould";
                case READY -> pu ? key + "Pour    Sneak: leave" : "Hold still...    Sneak: leave";
                case POUR -> crit > 100 ? "SUPERCRITICAL" : "Pouring";
                case COOL -> key + "QUENCH";
                default -> { int q = marks >> (booth ? piece * 4 : 0) & 15; yield q == MASTER ? "MASTERWORK" : q == SOUND ? "Good quench" : "Cracked"; }
            };
            int q = quality(k, zone), tone = phase == COOL ? q == MASTER ? GOLD : q == SOUND ? OK : WHITE : phase == POUR ? crit > 100 && blink ? RED : AMBER : phase == OPEN ? line.startsWith("M") ? GOLD : line.startsWith("G") ? OK : RED : WHITE;
            if (phase == COOL && metal.id.equals("radium") && k >= 0.35f) tone = WHITE;
            g.centeredText(m.font, line, x + w / 2, y + 48, tone);
            if (pu) { // criticite : trait plein maintenant, trait pale apres la prochaine coulee
                int by = y + 61, a = gx + 62, bw = gw - 62;
                g.text(m.font, "CRITICALITY", gx, by, crit + CRIT > 100 ? RED : GREY);
                g.fill(a, by, a + bw, by + 7, 0xFF07090B);
                if (phase == READY || phase == IDLE) g.fill(a, by, a + (int) (bw * Math.min(1, (crit + CRIT) / 100)), by + 7, crit + CRIT > 100 ? blink ? 0xFF7A1F1A : 0xFF4A1512 : 0xFF274A5E);
                g.fill(a, by, a + (int) (bw * Math.min(1, crit / 100)), by + 7, 0xFF5AB4FF);
            }
        }
    }
}
