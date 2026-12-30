package net.mcreator.uranium;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.Transparency;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.client.model.quad.BakedColors;
import net.neoforged.neoforge.client.model.quad.BakedNormals;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;
import net.neoforged.neoforge.registries.RegisterEvent;

import static net.mcreator.uranium.UraniumReactor.facing;
import static net.mcreator.uranium.UraniumReactor.path;

/**
 * Structures d'un seul tenant (2026-12-28, demande de Frivolus : « quand le stockage d'energie et le reacteur a fusion sont construits, ils sont detruits et remplaces par ces modeles »).
 * Code personnalise verrouille ; modeles : tools/atelier/structures.js.
 *
 * Une structure complete est « fermee » : chaque bloc de l'enveloppe devient un Part (structure_part), qui garde en memoire le bloc d'origine. Chaque Part dessine sa case du grand
 * modele et en a la forme ; les pieces mobiles sont dessinees par le controleur. Le controleur, les ports et les condenseurs de la fusion restent de vrais blocs, visibles a leur place.
 * Les tours et les coins debordent dans des cases vides : elles sont prises seulement s'il n'y a que de l'air, et rendues a l'air.
 *
 * Le reacteur a fission (demande du 2026-12-28 : « retire le reacteur existant et remplace-le par une structure entiere ») suit la meme regle ; ses pieces laissent passer cables,
 * conduites, tuyaux et entonnoirs vers le pupitre (UraniumReactor.Body).
 *
 * Rien ne se perd : casser une piece donne le bloc d'origine et « ouvre » tout le reste. Si le controleur disparait autrement (commande, explosion), chaque Part se rend toute seule.
 * Les verifications de UraniumPower et UraniumMultiblocks lisent real(...), donc le bloc d'origine : leurs regles n'ont pas change.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumStructures {
    static final String FUSION = "fusion_controller", CORE = "energy_core", FISSION = "fission_reactor", REACTOR = "reactor", TURBINE = "turbine_controller";
    /** Turbine : condenseurs, sorties et arrivee de vapeur restent de vrais blocs, a la place choisie par le joueur. */
    private static final Set<String> TURBINE_MINE = Set.of("turbine_casing", "turbine_glass", "turbine_rotor");
    private static final Set<String> MINE = Set.of("containment_shell", "core_stabilizer", "turbine_glass", "fusion_casing", "fusion_magnet", "industrial_casing", "crusher_drum", "refinery_tray", "accelerator_coil", "collision_chamber", "assembly_arm", "gate_frame", "waterpump", "drill_pipe", "walking_beam", "process_vessel", "heating_core", "glovebox_core", "scroll_compressor", "cascade_rotor", "arc_electrode"), PLAIN = Set.of("minecraft:bricks", "minecraft:iron_block", "minecraft:crafting_table"), REACTOR_MINE = Set.of("reinforcedconcrete", "reactor_casing", "turbine_glass", "fuel_channel", "control_rod_drive");
    /** Le pupitre du reacteur a fission : au sol, au milieu de la face avant. Sa case est dessinee par le controleur lui-meme. */
    static final Cell DESK = new Cell(0, -2, -2);
    static final int REACH = 6, WIDE = 9;

    static Block PART;
    static BlockEntityType<PartEntity> TYPE;
    /** Vrai pendant que le mod rend lui-meme les blocs : les retraits ne declenchent rien. */
    private static boolean busy;

    private UraniumStructures() {}

    /** Bloc qui commande une structure ; demi-largeur ; demi-hauteur. */
    static String chief(String id) { return kind(id) != null || id.equals(TURBINE) ? id : id.equals(FISSION) ? REACTOR : CORE; }
    /** Fusion et usines : le modele porte le nom de son controleur. */
    static UraniumMultiblocks.Kind kind(String id) { UraniumMultiblocks.Kind k = UraniumMultiblocks.Kind.of(id); return k != null && k.big() ? k : null; }
    private static int half(String id) { return kind(id) != null ? kind(id).width / 2 : id.equals(FISSION) ? 2 : id.equals(TURBINE) ? 1 : id.charAt(id.length() - 1) - '0'; }
    private static int deep(String id) { return kind(id) != null ? kind(id).depth() / 2 : id.equals(TURBINE) ? 2 : half(id); }
    private static int tall(String id) { return kind(id) != null ? kind(id).height / 2 : half(id); }

    // ================================================================== plan : cases occupees et formes
    record Cell(int x, int y, int z) {
        static Cell of(String s) { String[] a = s.split(","); return new Cell(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2])); }
        /** Quart de tour dans le sens des modeles : le devant (nord) va vers « f ». */
        BlockPos at(BlockPos c, Direction f) { return switch (f) { case EAST -> c.offset(-z, y, x); case SOUTH -> c.offset(-x, y, -z); case WEST -> c.offset(z, y, -x); default -> c.offset(x, y, z); }; }
    }

    static final class Layout {
        final Set<Cell> cells = new HashSet<>(), lit = new HashSet<>();
        final Map<Cell, VoxelShape[]> shapes = new HashMap<>();
        Cell lamp = new Cell(0, 0, 0);
    }
    private static final Map<String, Layout> LAYOUTS = new HashMap<>();

    static JsonObject read(String where, String id) throws IOException {
        try (var in = UraniumMod.class.getResourceAsStream("/" + where + "/uranium/structures/" + id + ".json")) {
            if (in == null) throw new IOException("missing file: " + where + "/" + id);
            try (Reader r = new InputStreamReader(in, StandardCharsets.UTF_8)) { return JsonParser.parseReader(r).getAsJsonObject(); }
        }
    }

    static synchronized Layout layout(String id) {
        return LAYOUTS.computeIfAbsent(id, k -> {
            Layout y = new Layout();
            try {
                JsonObject o = read("data", id);
                for (JsonElement e : o.getAsJsonArray("cells")) y.cells.add(Cell.of(e.getAsString()));
                for (JsonElement e : o.getAsJsonArray("lit")) y.lit.add(Cell.of(e.getAsString()));
                for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("shapes").entrySet()) {
                    VoxelShape[] turned = new VoxelShape[4];
                    for (int t = 0; t < 4; t++) {
                        VoxelShape s = Shapes.empty();
                        for (JsonElement b : e.getValue().getAsJsonArray()) {
                            JsonArray a = b.getAsJsonArray();
                            double[] v = new double[6];
                            for (int i = 0; i < 6; i++) v[i] = a.get(i).getAsDouble();
                            double x0 = v[0], z0 = v[2], x1 = v[3], z1 = v[5];
                            for (int q = 0; q < t; q++) { double a0 = 16 - z1, a1 = 16 - z0, b0 = x0, b1 = x1; x0 = a0; x1 = a1; z0 = b0; z1 = b1; } // nord -> est -> sud -> ouest
                            s = Shapes.or(s, Block.box(x0, v[1], z0, x1, v[4], z1));
                        }
                        turned[t] = s.optimize();
                    }
                    y.shapes.put(Cell.of(e.getKey()), turned);
                }
                // une case toujours fermee, pour lire l'etat depuis le controleur : jamais une place de port
                y.lamp = y.lit.stream().filter(c -> y.cells.contains(c) && !id.equals(FISSION) && (id.equals(FUSION) ? Math.abs(c.x) < 3 && Math.abs(c.z) < 3 && (c.x != 0 || c.z != 0 || c.y != 0) : Math.max(Math.abs(c.x), Math.max(Math.abs(c.y), Math.abs(c.z))) == id.charAt(id.length() - 1) - '0'))
                        .min((a, b) -> Integer.compare(a.hashCode(), b.hashCode())).orElse(new Cell(id.equals(FUSION) ? 1 : 0, 1, 0));
                if (id.equals(FUSION)) y.lamp = new Cell(1, 0, 0); // un aimant du centre
                if (id.equals(FISSION) || id.equals(TURBINE) || kind(id) != null && kind(id).plant()) y.lamp = new Cell(0, 0, 0); // le coeur
                if (id.equals("wasteland_gate")) y.lamp = new Cell(0, 4, 0); // le milieu du linteau
            } catch (Exception e) { UraniumMod.LOGGER.error("unreadable structure: {}", id, e); }
            return y;
        });
    }

    static int turn(Direction f) { return switch (f) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; }; }
    static Direction front(int turn) { return switch (turn) { case 1 -> Direction.EAST; case 2 -> Direction.SOUTH; case 3 -> Direction.WEST; default -> Direction.NORTH; }; }

    // ================================================================== fermer et ouvrir
    /** Le bloc d'origine d'une case, qu'elle soit fermee ou non. */
    static BlockState real(BlockGetter l, BlockPos p) { BlockState s = l.getBlockState(p); return PART != null && s.is(PART) && l.getBlockEntity(p) instanceof PartEntity e ? e.was : s; }

    /** Vrai si tout ce que la structure peut toucher est charge ; sinon, ne rien conclure. */
    static boolean loaded(ServerLevel l, BlockPos c) { int n = path(l.getBlockState(c)).equals("accelerator_controller") ? WIDE : REACH; for (int x = -n; x <= n; x += n) for (int z = -n; z <= n; z += n) if (!l.isLoaded(c.offset(x, 0, z))) return false; return true; }

    /** home : le controleur ; c : le centre du modele. Peut etre rappele : ne touche que ce qui n'est pas encore ferme. */
    static void close(ServerLevel l, String id, BlockPos home, BlockPos c, Direction f, int power) {
        Layout y = layout(id);
        int n = 0, r = half(id), h = tall(id), w = deep(id);
        Set<String> mine = id.equals(FISSION) ? REACTOR_MINE : id.equals(TURBINE) ? TURBINE_MINE : MINE;
        Set<Cell> all = new HashSet<>(y.cells);
        UraniumMultiblocks.Kind shop = kind(id) != null && kind(id).work() ? kind(id) : null;
        if (shop != null) { for (int i = shop.r0(); i < shop.r1(); i++) for (int j = shop.u0(); j < shop.u1(); j++) for (int k = 0; k < shop.depth(); k++) all.add(new Cell(i, j, k)); }
        else for (int i = -r; i <= r; i++) for (int j = -h; j <= h; j++) for (int k = -w; k <= w; k++) all.add(new Cell(i, j, k));
        busy = true;
        try {
            for (Cell q : all) {
                BlockPos p = q.at(c, f);
                BlockState s = l.getBlockState(p);
                if (kind(id) != null && !inside(kind(id), q) && !(s.isAir() && y.cells.contains(q))) continue; // les blocs d'a cote ne font pas partie de la machine
                if (p.equals(home) || s.is(PART) || !(mine.contains(path(s)) || shop != null && PLAIN.contains(UraniumMultiblocks.Kind.name(s)) || s.isAir() && y.cells.contains(q))) continue;
                if (n++ % 9 == 0 && !s.isAir()) l.levelEvent(2001, p, Block.getId(s));
                l.setBlock(p, PART.defaultBlockState().setValue(POWER, power).setValue(LIT, y.lit.contains(q)), 2 | 16);
                if (l.getBlockEntity(p) instanceof PartEntity e) { e.set(id, home, q, turn(f), s); l.sendBlockUpdated(p, l.getBlockState(p), l.getBlockState(p), 2); }
            }
        } finally { busy = false; }
        if (n > 20) UraniumReactor.sound(l, home, "minecraft:block.anvil.land", net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 0.6f);
    }

    /** La case est-elle dans le plan de cette machine ? Repere du modele : x a droite, y en haut, z vers l'arriere, centre au milieu. */
    private static boolean inside(UraniumMultiblocks.Kind k, Cell q) {
        if (k.work()) return q.z >= 0 && q.z < k.depth() && q.x >= k.r0() && q.x < k.r1() && q.y >= k.u0() && q.y < k.u1(); // origine : la machine
        int i = q.z + k.depth() / 2, u = q.y + k.mid();
        return i >= 0 && i < k.depth() && Math.abs(q.x) <= k.width / 2 && u >= -1 && u < k.height - 1;
    }

    /** Rend tous les blocs d'origine de ce controleur. */
    static void open(ServerLevel l, BlockPos home) {
        busy = true;
        try {
            for (BlockPos p : BlockPos.betweenClosed(home.offset(-WIDE, -REACH, -WIDE), home.offset(WIDE, REACH + 2, WIDE)))
                if (l.isLoaded(p) && l.getBlockState(p).is(PART) && l.getBlockEntity(p) instanceof PartEntity e && home.equals(e.home)) l.setBlock(p.immutable(), e.was, 3);
        } finally { busy = false; }
    }

    /** Lumiere et animation : 0 eteint, 1 faible, 2 en marche, 3 plein (fusion : surchauffe). */
    static void power(ServerLevel l, String id, BlockPos c, Direction f, int power) {
        Layout y = layout(id);
        boolean shop = kind(id) != null && kind(id).work();
        BlockState s = l.getBlockState(y.lamp.at(c, f));
        if (!shop && (!s.is(PART) || s.getValue(POWER) == power)) return;
        Set<Cell> on = new HashSet<>(y.lit);
        on.add(y.lamp);
        for (Cell q : on) { BlockPos p = q.at(c, f); BlockState o = l.getBlockState(p); if (o.is(PART) && o.getValue(POWER) != power) l.setBlock(p, o.setValue(POWER, power), 2 | 16); }
    }

    /** Une piece vient de disparaitre : au tick suivant, tout le reste est rendu, puis la machine revoit son etat. */
    private static void broken(ServerLevel l, BlockPos home, BlockPos at) {
        UraniumBosses.later(1, () -> {
            open(l, home);
            if (l.isLoaded(home) && kind(path(l.getBlockState(home))) != null) UraniumMultiblocks.machine(l, home).checked = Long.MIN_VALUE / 2;
            if (l.isLoaded(home) && path(l.getBlockState(home)).equals(REACTOR)) UraniumReactor.recheck(l, home);
            if (l.isLoaded(home) && path(l.getBlockState(home)).equals(TURBINE)) UraniumReactor.turbine(l, home).checked = Long.MIN_VALUE / 2;
            UraniumVfx.fx(l, "build/broken", Vec3.atCenterOf(at), Vec3.ZERO, 1.6, 0xFFFFFF);
        });
    }

    // ================================================================== le bloc
    static final IntegerProperty POWER = IntegerProperty.create("power", 0, 3);
    static final BooleanProperty LIT = BooleanProperty.create("lit");

    public static final class Part extends Block implements EntityBlock {
        Part(BlockBehaviour.Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(POWER, 0).setValue(LIT, false)); }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(POWER, LIT); }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new PartEntity(p, s); }

        private static @Nullable PartEntity at(BlockGetter l, BlockPos p) { return l.getBlockEntity(p) instanceof PartEntity e ? e : null; }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            PartEntity e = at(l, p);
            if (e == null || e.cell == null) return Shapes.empty();
            VoxelShape[] v = layout(e.id).shapes.get(e.cell);
            return v == null ? Shapes.empty() : v[e.turn];
        }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
        @Override protected VoxelShape getVisualShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.empty(); }
        @Override protected boolean propagatesSkylightDown(BlockState s) { return true; }
        @Override protected int getLightDampening(BlockState s) { return 0; }
        @Override protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1; }

        // tout ce qui touche a la casse passe par le bloc d'origine
        @Override protected float getDestroyProgress(BlockState s, Player who, BlockGetter l, BlockPos p) { PartEntity e = at(l, p); return e == null || e.was.isAir() ? super.getDestroyProgress(s, who, l, p) : e.was.getDestroyProgress(who, l, p); }
        @Override public boolean canHarvestBlock(BlockState s, BlockGetter l, BlockPos p, Player who) { PartEntity e = at(l, p); return e == null || e.was.isAir() || e.was.canHarvestBlock(l, p, who); }
        @Override public float getExplosionResistance(BlockState s, BlockGetter l, BlockPos p, Explosion x) { PartEntity e = at(l, p); return e == null || e.was.isAir() ? 12 : e.was.getBlock().getExplosionResistance(); }
        @Override protected List<ItemStack> getDrops(BlockState s, LootParams.Builder b) { return b.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof PartEntity e && !e.was.isAir() ? e.was.getDrops(b.withParameter(LootContextParams.BLOCK_STATE, e.was)) : List.of(); }
        @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s, boolean data, Player who) { PartEntity e = at(l, p); return e == null || e.home == null ? ItemStack.EMPTY : new ItemStack(e.was.isAir() ? l.getBlockState(e.home).getBlock() : e.was.getBlock()); }

        @Override
        protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player who, BlockHitResult hit) {
            PartEntity e = at(l, p);
            if (e == null || e.home == null) return InteractionResult.PASS;
            if (who instanceof ServerPlayer sp && l instanceof ServerLevel sl && sl.isLoaded(e.home)) { if (kind(e.id) != null) UraniumMultiblocks.open(sp, sl, e.home); else switch (chief(e.id)) { case TURBINE -> UraniumReactor.openTurbine(sp, sl, e.home); case REACTOR -> { if (sl.getBlockEntity(e.home) instanceof net.minecraft.world.MenuProvider m) sp.openMenu(m, e.home); } default -> UraniumPower.open(sp, sl, e.home); } }
            return InteractionResult.SUCCESS;
        }

        @SuppressWarnings("unchecked")
        @Override public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide() || t != TYPE ? null : (BlockEntityTicker<T>) (BlockEntityTicker<PartEntity>) PartEntity::tick; }
    }

    public static final class PartEntity extends BlockEntity {
        String id = "";
        @Nullable BlockPos home;
        @Nullable Cell cell;
        int turn;
        BlockState was = Blocks.AIR.defaultBlockState();

        PartEntity(BlockPos p, BlockState s) { super(TYPE, p, s); }

        void set(String id, BlockPos home, Cell cell, int turn, BlockState was) { this.id = id; this.home = home.immutable(); this.cell = cell; this.turn = turn; this.was = was; setChanged(); if (level != null) level.invalidateCapabilities(worldPosition); }

        @Override protected void saveAdditional(ValueOutput o) {
            super.saveAdditional(o);
            o.store("was", BlockState.CODEC, was);
            if (home == null || cell == null) return;
            o.putString("plan", id); // surtout pas « id » : le jeu y ecrit le type de l'entite de bloc
            o.store("home", BlockPos.CODEC, home);
            o.store("cell", BlockPos.CODEC, new BlockPos(cell.x, cell.y, cell.z));
            o.putInt("turn", turn);
        }

        @Override protected void loadAdditional(ValueInput i) {
            super.loadAdditional(i);
            Where old = home == null ? null : new Where(id, cell, turn);
            was = i.read("was", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
            id = i.getStringOr("plan", "");
            home = i.read("home", BlockPos.CODEC).orElse(null);
            cell = i.read("cell", BlockPos.CODEC).map(p -> new Cell(p.getX(), p.getY(), p.getZ())).orElse(null);
            turn = i.getIntOr("turn", 0) & 3;
            // l'eau et l'energie qui passent renvoient la piece sans cesse : ne redessiner que si elle a change
            if (level != null && level.isClientSide() && !(cell != null && new Where(id, cell, turn).equals(old))) { requestModelDataUpdate(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 8); }
        }

        @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
        @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveCustomOnly(r); }
        @Override public ModelData getModelData() { return cell == null ? ModelData.EMPTY : ModelData.of(WHERE, new Where(id, cell, turn)); }
        @Override public void preRemoveSideEffects(BlockPos p, BlockState s) { if (!busy && home != null && level instanceof ServerLevel l) broken(l, home, p.immutable()); }

        /** Garde-fou : plus de controleur en marche, la piece se rend. */
        static void tick(Level l, BlockPos p, BlockState s, PartEntity e) {
            if (Math.floorMod(l.getGameTime() + p.hashCode(), 40L) != 0 || !(l instanceof ServerLevel sl)) return;
            if (e.home != null) {
                if (!sl.isLoaded(e.home)) return;
                BlockState h = sl.getBlockState(e.home);
                if (path(h).equals(chief(e.id)) && (UraniumReactor.is(h, "formed") || kind(e.id) != null && kind(e.id).work() && UraniumWorkshops.isFormed(sl, e.home))) return;
            }
            busy = true;
            try { sl.setBlock(p, e.was, 3); } finally { busy = false; }
        }
    }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        Identifier id = UraniumReactor.id("structure_part");
        e.register(Registries.BLOCK, h -> h.register(id, PART = new Part(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id)).strength(3.5f, 12).sound(SoundType.METAL).noOcclusion().dynamicShape().noLootTable().pushReaction(PushReaction.BLOCK)
                .lightLevel(s -> s.getValue(LIT) ? new int[]{3, 8, 12, 14}[s.getValue(POWER)] : 0).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false).isValidSpawn((s, l, p, t) -> false))));
        e.register(Registries.BLOCK_ENTITY_TYPE, h -> h.register(id, TYPE = new BlockEntityType<>(PartEntity::new, Set.of(PART))));
    }

    /** Une piece du reacteur a fission vaut son pupitre : combustible et eau par entonnoir, de n'importe quel cote. */
    @SubscribeEvent
    public static void capabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent e) {
        e.registerBlock(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, (l, p, s, be, side) -> be instanceof PartEntity x && (x.id.equals(FISSION) || kind(x.id) != null && kind(x.id).plant()) && x.home != null && l.isLoaded(x.home) ? l.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Item.BLOCK, x.home, side) : null, PART);
    }

    /** Le pupitre du reacteur dont ce bloc est une piece, ou null. */
    static @Nullable BlockPos reactor(BlockGetter l, BlockPos p) { return l.getBlockState(p).is(PART) && l.getBlockEntity(p) instanceof PartEntity e && e.id.equals(FISSION) ? e.home : null; }

    record Where(String id, Cell cell, int turn) {}
    static final ModelProperty<Where> WHERE = new ModelProperty<>();

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        /** 18 nombres par face : 4 coins (centiemes d'unite), u0 v0 u1 v1 (texels), normale x100, drapeaux. Voir pack(...) dans structures.js. */
        static final int STRIDE = 20;
        record Mesh(int size, int high, int glass, Map<Cell, int[]> cells, Map<String, int[]> parts) {}
        private static final Map<String, Mesh> MESHES = new HashMap<>();

        static synchronized Mesh mesh(String id) {
            return MESHES.computeIfAbsent(id, k -> {
                Map<Cell, int[]> c = new HashMap<>();
                Map<String, int[]> p = new HashMap<>();
                int size = 1, high = 1, glass = 1;
                try {
                    JsonObject o = read("assets", id);
                    size = o.get("size").getAsInt();
                    high = o.get("high").getAsInt();
                    glass = o.get("glass").getAsInt();
                    for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("cells").entrySet()) c.put(Cell.of(e.getKey()), ints(e.getValue().getAsJsonArray()));
                    for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("parts").entrySet()) p.put(e.getKey(), ints(e.getValue().getAsJsonArray()));
                } catch (Exception e) { UraniumMod.LOGGER.error("unreadable structure model: {}", id, e); }
                return new Mesh(size, high, glass, c, p);
            });
        }
        private static int[] ints(JsonArray a) { int[] o = new int[a.size()]; for (int i = 0; i < o.length; i++) o[i] = a.get(i).getAsInt(); return o; }

        // ------------------------------------------------------------------ le grand modele, case par case, dans le maillage du monde
        private record Slab(List<BakedQuad> quads, Material.Baked particleMaterial, int materialFlags) implements BlockStateModelPart {
            @Override public List<BakedQuad> getQuads(@Nullable Direction d) { return d == null ? quads : List.of(); }
            @Override public boolean useAmbientOcclusion() { return true; }
        }

        private static final class Big implements DynamicBlockStateModel {
            private final Material.Baked solid, glass;
            private final Map<Where, Slab> made = new java.util.concurrent.ConcurrentHashMap<>();
            Big(TextureAtlasSprite solid, TextureAtlasSprite glass) { this.solid = new Material.Baked(solid, false); this.glass = new Material.Baked(glass, true); }

            @Override public void collectParts(BlockAndTintGetter l, BlockPos p, BlockState s, RandomSource r, List<BlockStateModelPart> out) { Where w = l.getModelData(p).get(WHERE); if (w != null) { Slab b = made.computeIfAbsent(w, this::make); if (!b.quads.isEmpty()) out.add(b); } }
            @Override public Object createGeometryKey(BlockAndTintGetter l, BlockPos p, BlockState s, RandomSource r) { Where w = l.getModelData(p).get(WHERE); return w == null ? this : w; }
            @Override public Material.Baked particleMaterial() { return solid; }
            @Override public int materialFlags() { return BakedQuad.FLAG_TRANSLUCENT; }

            private Slab make(Where w) {
                Mesh m = mesh(w.id);
                int[] a = m.cells.getOrDefault(w.cell, new int[0]);
                List<BakedQuad> out = new ArrayList<>(a.length / STRIDE);
                int flags = 0;
                BakedQuad.MaterialInfo plain = BakedQuad.MaterialInfo.of(solid, Transparency.NONE, -1, true, 0, true), hot = BakedQuad.MaterialInfo.of(solid, Transparency.NONE, -1, false, 15, false), pane = BakedQuad.MaterialInfo.of(glass, Transparency.TRANSLUCENT, -1, false, 0, false);
                for (int i = 0; i + STRIDE <= a.length; i += STRIDE) {
                    boolean clear = (a[i + 19] & 2) != 0, lit = (a[i + 19] & 1) != 0;
                    Vector3fc[] v = new Vector3fc[4];
                    for (int k = 0; k < 4; k++) v[k] = turned(a[i + k * 3] / 1600f, a[i + k * 3 + 1] / 1600f, a[i + k * 3 + 2] / 1600f, w.turn).add(0.5f, 0.5f, 0.5f);
                    Vector3f n = turned(a[i + 16], a[i + 17], a[i + 18], w.turn).normalize();
                    TextureAtlasSprite t = (clear ? glass : solid).sprite();
                    float size = clear ? m.glass : m.size, high = clear ? m.glass : m.high, e = 0.04f;
                    float u0 = t.getU((a[i + 12] + e) / size), v0 = t.getV((a[i + 13] + e) / high), u1 = t.getU((a[i + 14] - e) / size), v1 = t.getV((a[i + 15] - e) / high);
                    // coins : haut gauche, haut droite, bas droite, bas gauche ; le jeu les veut dans l'autre sens
                    BakedQuad.MaterialInfo mat = clear ? pane : lit ? hot : plain;
                    out.add(new BakedQuad(v[0], v[3], v[2], v[1], UVPair.pack(u0, v0), UVPair.pack(u0, v1), UVPair.pack(u1, v1), UVPair.pack(u1, v0), Direction.getApproximateNearest(n.x, n.y, n.z), mat, BakedNormals.of(BakedNormals.pack(n)), BakedColors.DEFAULT));
                    flags |= mat.flags();
                }
                return new Slab(List.copyOf(out), solid, flags);
            }
        }

        /** Meme rotation que Cell.at. */
        private static Vector3f turned(float x, float y, float z, int t) { return switch (t) { case 1 -> new Vector3f(-z, y, x); case 2 -> new Vector3f(-x, y, -z); case 3 -> new Vector3f(z, y, -x); default -> new Vector3f(x, y, z); }; }

        @SubscribeEvent
        public static void models(ModelEvent.ModifyBakingResult e) {
            Map<BlockState, BlockStateModel> all = e.getBakingResult().blockStateModels();
            Big big = new Big(e.getTextureGetter().apply(UraniumReactor.id("block/structures")), e.getTextureGetter().apply(UraniumReactor.id("block/structures_glass")));
            for (BlockState s : PART.getStateDefinition().getPossibleStates()) all.put(s, big);
            // le coeur ferme est dans le grand modele
            Block core = BuiltInRegistries.BLOCK.getValue(UraniumReactor.id(CORE));
            for (BlockState s : core.getStateDefinition().getPossibleStates()) if (UraniumReactor.is(s, "formed")) all.put(s, new Hidden(big.solid));
            for (String id : new String[]{"solarpanel", UraniumWind.ROTOR}) for (BlockState s : BuiltInRegistries.BLOCK.getValue(UraniumReactor.id(id)).getStateDefinition().getPossibleStates()) all.put(s, new Hidden(big.solid)); // dessines par UraniumWindTurbineRenderer
            // le pupitre ferme dessine sa case du grand reacteur
            Desk[] desk = new Desk[4];
            for (int i = 0; i < 4; i++) desk[i] = new Desk(big.make(new Where(FISSION, DESK, i)));
            for (BlockState s : BuiltInRegistries.BLOCK.getValue(UraniumReactor.id(REACTOR)).getStateDefinition().getPossibleStates()) if (UraniumReactor.is(s, "formed")) all.put(s, desk[turn(facing(s))]);
        }
        private record Desk(Slab slab) implements BlockStateModel {
            @Override public void collectParts(RandomSource r, List<BlockStateModelPart> out) { out.add(slab); }
            @Override public Material.Baked particleMaterial() { return slab.particleMaterial; }
            @Override public int materialFlags() { return slab.materialFlags; }
        }
        record Hidden(Material.Baked particleMaterial) implements BlockStateModel {
            @Override public void collectParts(RandomSource r, List<BlockStateModelPart> out) {}
            @Override public int materialFlags() { return 0; }
        }

        // ------------------------------------------------------------------ pieces mobiles : coeur, anneaux, eclairs, plasma
        static final class State extends BlockEntityRenderState { String id = ""; int turn, power, light, seed; double t, spin, lift; BlockPos off = BlockPos.ZERO; boolean moving; }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        @SuppressWarnings("unchecked")
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            for (String id : new String[]{CORE, FUSION, REACTOR, TURBINE, "uplink_pylon", "downlink_pylon", "ore_plant_controller", "refinery_controller", "accelerator_controller", "arms_factory_controller", "water_pump_controller", "oil_pump_controller", "wasteland_gate", "climate_plant_controller", "irradiationchannel", "shaper", "metallurgicalfurnace", "teleporteur", "server_rack", "crafting_assembler", "gunsmith_bench", "decontamination_shower", "crusher", "centrifuge", "splitter", "closedindustrialprocessingunit", "crystallizer", "encapsulatingunit", "xr_fanalyser", "radiumelectrolyzer", "coolingpool", "reprocessingplant", "calcinationfurnace", "vitrifier", "plutoniumpurifier", "moxfabricator", "plutoniumfoundry", "poloniumdissolver", "depositioncell", "sublimationfurnace", "hotwaterextractor", "distillationcolumn", "steamcracker", "polymerizationreactor"}) if (BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(UraniumReactor.id(id)) instanceof BlockEntityType<?> t) e.registerBlockEntityRenderer((BlockEntityType<BlockEntity>) t, c -> new Draw());
        }

        static final class Draw implements BlockEntityRenderer<BlockEntity, State> {
            static final Identifier TEX = UraniumReactor.id("textures/block/structures.png"), PANES = UraniumReactor.id("textures/block/structures_glass.png"), HALO = UraniumReactor.id("textures/particle/mote_glow.png");
            private static final Map<BlockEntity, double[]> SPIN = new WeakHashMap<>(); // angle, vitesse, dernier instant
            private static final String[] CORES = {"energy_core3", "energy_core2", "energy_core1"};

            @Override public State createRenderState() { return new State(); }

            @Override
            public void extractRenderState(BlockEntity be, State s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                s.id = "";
                Level l = be.getLevel();
                if (l == null) return;
                String id = path(be.getBlockState());
                Direction f = facing(be.getBlockState());
                BlockPos c = be.getBlockPos();
                if (id.endsWith("_pylon")) { s.id = id; s.power = 2; f = Direction.NORTH; }
                else if (kind(id) != null && kind(id).work()) { // pas de propriete « formed », ni parfois de face avant : l'entite de bloc dit tout
                    if (UraniumWorkshops.isFormed(l, c)) { s.id = id; f = UraniumWorkshops.seen(l, c); s.power = UraniumWorkshops.running(be.getBlockState(), kind(id)) ? 2 : 0; }
                }
                else if (UraniumReactor.is(be.getBlockState(), "formed")) {
                    UraniumMultiblocks.Kind big = kind(id);
                    if (big != null) c = UraniumReactor.part(c, f, big.depth() / 2, 0, big.mid());
                    if (id.equals(REACTOR)) c = UraniumReactor.heart(c, f);
                    if (id.equals(TURBINE)) c = UraniumReactor.part(c, f, 2, 0, 0);
                    for (String k : big != null || id.equals(TURBINE) ? new String[]{id} : id.equals(REACTOR) ? new String[]{FISSION} : CORES) {
                        BlockPos p = layout(k).lamp.at(c, f);
                        if (l.getBlockEntity(p) instanceof PartEntity e && e.id.equals(k) && be.getBlockPos().equals(e.home)) { s.id = k; s.power = l.getBlockState(p).getValue(POWER); break; }
                    }
                }
                if (s.id.isEmpty()) return;
                s.turn = turn(f);
                s.off = c.subtract(be.getBlockPos());
                s.seed = be.getBlockPos().hashCode();
                s.t = l.getGameTime() % 72000 + part;
                s.light = LevelRenderer.getLightCoords(l, s.id.endsWith("_pylon") ? c.above() : kind(s.id) != null && kind(s.id).work() ? c.relative(f) : c); // atelier : devant la machine, qui est un bloc plein
                double[] q = SPIN.computeIfAbsent(be, k -> new double[]{0, 0, s.t});
                double dt = Mth.clamp(s.t - q[2], 0, 10);
                q[2] = s.t;
                boolean plant = kind(s.id) != null && kind(s.id).plant();
                q[1] += ((s.id.equals(TURBINE) ? be.getPersistentData().getDoubleOr("rpm", 0) / UraniumReactor.RPM * 1.7 : plant && s.power == 0 ? 0 : new double[]{0.25, 1, 1.7, 2.6}[s.power]) - q[1]) * (1 - Math.exp(-dt / 30));
                q[0] += q[1] * dt;
                s.spin = q[0];
                s.lift = q[1];
            }

            @Override
            public void submit(State s, PoseStack ps, SubmitNodeCollector out, @Nullable CameraRenderState cam) {
                if (s.id.isEmpty()) return;
                Mesh m = mesh(s.id);
                float t = (float) s.t, spin = (float) s.spin;
                ps.pushPose();
                ps.translate(s.off.getX() + 0.5, s.off.getY() + 0.5, s.off.getZ() + 0.5);
                if (s.id.equals(FUSION)) { ps.mulPose(Axis.YP.rotationDegrees(-90 * s.turn)); if (s.power == 1 || s.power == 2) out.submitCustomGeometry(ps, RenderTypes.lightning(), (p, v) -> plasma(p, v, t, s.power == 2)); }
                else if (kind(s.id) != null) { ps.mulPose(Axis.YP.rotationDegrees(-90 * s.turn)); plant(ps, out, cam, m, s, t, spin); }
                else if (s.id.endsWith("_pylon")) {
                    boolean up = s.id.startsWith("up");
                    ps.translate(0, up ? 1.19 : 1.12, 0);
                    piece(ps, out, m, "ring0", s, 1, () -> { ps.translate(0, Math.sin(t * 0.08) * (up ? 0.06 : 0.04), 0); ps.mulPose(Axis.YP.rotationDegrees(up ? spin * 3 : -spin * 3)); });
                    if (up) piece(ps, out, m, "core", s, 1, () -> { ps.translate(0, 0.42 + Math.sin(t * 0.1) * 0.05, 0); ps.mulPose(Axis.YP.rotationDegrees(spin * 4)); });
                    halo(ps, out, cam, up ? 0.42f : 0.3f, up ? 0x7DFF5A : 0x5AE8FF, 0.5f + 0.1f * Mth.sin(t * 0.15f));
                } else if (s.id.equals(TURBINE)) { // 1,3 tour par seconde a plein regime : au-dela, les aubes semblent reculer
                    ps.mulPose(Axis.YP.rotationDegrees(-90 * s.turn));
                    piece(ps, out, m, "shaft", s, 1, () -> ps.mulPose(Axis.ZP.rotationDegrees(spin * 14)));
                    piece(ps, out, m, "governor", s, 1, () -> { at(ps, 0, 14.4, -32); ps.mulPose(Axis.YP.rotationDegrees(spin * 9)); });
                } else if (s.id.equals(FISSION)) {
                    ps.mulPose(Axis.YP.rotationDegrees(-90 * s.turn));
                    // q[1] suit la puissance (0,25 a 2,6) : les barres montent, l'eau s'eclaire ; a 3, surchauffe
                    double up = Mth.clamp((s.lift - 0.25) / 1.45, 0, 1);
                    boolean hot = s.power == 3;
                    float beat = hot ? 0.8f + 0.2f * Mth.sin(t * 0.5f) : 0.96f + 0.04f * Mth.sin(t * 0.2f), glow = (float) (0.22 + 0.78 * up) * beat;
                    piece(ps, out, m, hot ? "boil" : "core", s, glow, () -> { ps.translate(0, 0, 3 / 16f); ps.mulPose(Axis.YP.rotationDegrees(spin * 0.12f)); });
                    piece(ps, out, m, "rods", s, 1, () -> ps.translate(0, (up - 1) * 8 / 16, 3 / 16f));
                    for (int side = -1; side <= 1; side += 2) { int k = side; piece(ps, out, m, "fan", s, 1, () -> { ps.translate(k * 15 / 16f, -13.4f / 16, 31 / 16f); ps.mulPose(Axis.YP.rotationDegrees(k * spin * 9)); }); }
                    if (s.power > 0) { ps.pushPose(); ps.translate(0, -0.8, 3 / 16f); halo(ps, out, cam, 2.1f, hot ? 0xFF6A2A : 0x4FB4FF, 0.42f * glow); ps.popPose(); }
                } else if (!s.id.equals("energy_core1")) {
                    boolean three = s.id.equals("energy_core3");
                    float glow = new float[]{0.4f, 0.75f, 1, 1}[s.power], size = (0.82f + 0.07f * s.power) * (1 + 0.02f * Mth.sin(t * 0.12f));
                    double bob = Math.sin(t * 0.05) * 0.08;
                    piece(ps, out, m, "core", s, glow, () -> { ps.translate(0, bob, 0); ps.mulPose(Axis.YP.rotationDegrees(spin)); ps.scale(size, size, size); });
                    piece(ps, out, m, "core2", s, glow, () -> { ps.translate(0, bob, 0); ps.mulPose(Axis.YP.rotationDegrees(-spin * 1.4f)); if (three) ps.mulPose(Axis.ZP.rotationDegrees(spin * 0.7f)); ps.scale(size, size, size); });
                    piece(ps, out, m, "ring0", s, 1, () -> { ps.translate(0, -bob * 0.5, 0); ps.mulPose(Axis.YP.rotationDegrees(-spin * 0.6f)); });
                    if (three) {
                        piece(ps, out, m, "ring1", s, 1, () -> { ps.mulPose(Axis.YP.rotationDegrees(spin * 0.25f)); ps.mulPose(Axis.XP.rotationDegrees(62)); ps.mulPose(Axis.YP.rotationDegrees(spin * 1.1f)); });
                        piece(ps, out, m, "ring2", s, 1, () -> { ps.mulPose(Axis.YP.rotationDegrees(-spin * 0.18f + 70)); ps.mulPose(Axis.XP.rotationDegrees(-58)); ps.mulPose(Axis.YP.rotationDegrees(-spin * 0.8f)); });
                        piece(ps, out, m, "shards", s, glow, () -> { ps.translate(0, bob, 0); ps.mulPose(Axis.YP.rotationDegrees(spin * 1.8f)); });
                    }
                    halo(ps, out, cam, (three ? 3.4f : 2.1f) * size, 0x6CFFB0, 0.32f * glow);
                    if (s.power > 0) out.submitCustomGeometry(ps, RenderTypes.lightning(), (p, v) -> storm(p, v, (int) (s.t / 2), s.seed, three, s.power));
                }
                ps.popPose();
            }

            // ------------------------------ les quatre usines ; unites : seiziemes de bloc, comme dans structures.js
            /**
             * Ateliers : le nom de la piece mobile dit comment elle bouge, « geste|x,y,z|vitesse|numero » (structures.js). rx, ry, rz : tourne ; up, sx : va et vient de « vitesse » unites ;
             * fall : tombe de « vitesse » unites, en marche ; glow : s'allume en marche ; swing : balance de « vitesse » degres.
             */
            private static void moving(PoseStack ps, SubmitNodeCollector out, Mesh m, String name, State s, float t, float spin, float run) {
                String[] a = name.split("\\|"), q = a[1].split(",");
                float v = Float.parseFloat(a[2]), n = a.length > 3 ? Float.parseFloat(a[3]) : 0;
                if (a[0].equals("fall") && s.power == 0) return;
                float light = a[0].equals("glow") ? 0.3f + run * (0.62f + 0.08f * Mth.sin(t * 0.3f + n)) : 1;
                piece(ps, out, m, name, s, light, () -> {
                    at(ps, Double.parseDouble(q[0]), Double.parseDouble(q[1]), Double.parseDouble(q[2]));
                    switch (a[0]) {
                        case "rx" -> ps.mulPose(Axis.XP.rotationDegrees(spin * v));
                        case "ry" -> ps.mulPose(Axis.YP.rotationDegrees(spin * v));
                        case "rz" -> ps.mulPose(Axis.ZP.rotationDegrees(spin * v));
                        case "up" -> at(ps, 0, v * (0.5 - 0.5 * Math.cos(spin * 0.12 + n * 1.7)), 0);
                        case "sx" -> at(ps, v * Math.sin(spin * 0.06 + n * 1.7), 0, 0);
                        case "fall" -> { float k = (t / 34 + n * 0.23f) % 1; at(ps, 0, -v * k * k, 0); ps.mulPose(Axis.XP.rotationDegrees(k * 200)); }
                        case "swing" -> ps.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(spin * 0.07 + n * 1.7) * v));
                        default -> { }
                    }
                });
            }
            private static void at(PoseStack ps, double x, double y, double z) { ps.translate(x / 16, y / 16, z / 16); }
            private static void plant(PoseStack ps, SubmitNodeCollector out, @Nullable CameraRenderState cam, Mesh m, State s, float t, float spin) {
                boolean on = s.power > 0;
                float run = (float) Mth.clamp(s.lift / 1.7, 0, 1);
                if (kind(s.id).work() || s.id.equals("climate_plant_controller")) { for (String k : m.parts.keySet()) moving(ps, out, m, k, s, t, spin, run); return; }
                switch (s.id) {
                    case "ore_plant_controller" -> {
                        for (int k = -1; k <= 1; k += 2) { int q = k; piece(ps, out, m, "roller", s, 1, () -> { at(ps, 0, 25.4, 36 + q * 7.4); ps.mulPose(Axis.XP.rotationDegrees(q * spin * 3)); }); }
                        piece(ps, out, m, "trommel", s, 1, () -> { at(ps, 0, 5, 0); ps.mulPose(Axis.ZP.rotationDegrees(spin * 2.4f)); });
                        if (!on) return;
                        for (int i = 0; i < 4; i++) { // les cailloux tombent de la tremie dans le tambour
                            float k = (t / 26 + i * 0.25f) % 1, x = (i - 1.5f) * 3;
                            piece(ps, out, m, "rock", s, 1, () -> { at(ps, x, 16 - 13 * k * k, 24 - 14 * k); ps.mulPose(Axis.XP.rotationDegrees(-k * 300)); });
                        }
                        for (int i = 0; i < 6; i++) { // et ce qui est trie descend le tapis
                            float k = (t / 60 + i / 6f) % 1, x = ((i * 5) % 7 - 3) * 1.8f;
                            piece(ps, out, m, "nugget", s, 1, () -> { at(ps, x, -7 - 5 * k, -8 - 20 * k); ps.mulPose(Axis.YP.rotationDegrees(k * 90)); });
                        }
                    }
                    case "refinery_controller" -> {
                        for (int k = 0; k < 2; k++) { int q = k; piece(ps, out, m, "fan", s, 1, () -> { at(ps, 31, -28.2, 4 + q * 14); ps.mulPose(Axis.YP.rotationDegrees((q == 0 ? spin : -spin) * 11)); }); }
                        piece(ps, out, m, "press", s, 1, () -> at(ps, -31.5, -30 + 2.4 * run * Math.abs(Math.sin(t * 0.09)), 3));
                        piece(ps, out, m, "pump", s, 1, () -> { at(ps, -10, -32, 34); ps.mulPose(Axis.XP.rotationDegrees((float) Math.sin(spin * 0.045) * 13)); });
                        ps.pushPose();
                        at(ps, 32, 62, 34);
                        out.submitCustomGeometry(ps, RenderTypes.lightning(), (p, v) -> flame(p, v, t, 0.35f + 0.65f * run));
                        ps.popPose();
                        ps.pushPose();
                        at(ps, 32, 70, 34);
                        halo(ps, out, cam, 0.7f + 1.1f * run, 0xFF8A2A, 0.35f + 0.35f * run + 0.06f * Mth.sin(t * 0.7f));
                        ps.popPose();
                    }
                    case "accelerator_controller" -> {
                        float beat = on ? 0.85f + 0.15f * Mth.sin(t * 0.4f) : 0.35f, hit = on ? Math.max(0, 1 - ((t + 20) % 40) / 9) : 0;
                        piece(ps, out, m, "core", s, beat, () -> { at(ps, 0, 6, 0); ps.mulPose(Axis.ZP.rotationDegrees(spin * 1.6f)); ps.mulPose(Axis.YP.rotationDegrees(spin)); float k = 0.62f + 0.38f * run + 0.35f * hit; ps.scale(k, k, k); });
                        for (int k = -1; k <= 1; k += 2) { int q = k; piece(ps, out, m, "ring0", s, beat, () -> { at(ps, 0, 6, q * 6.5); ps.mulPose(Axis.ZP.rotationDegrees(q * spin * 2)); ps.mulPose(Axis.XP.rotationDegrees(90)); }); }
                        ps.pushPose();
                        at(ps, 0, 6, 0);
                        halo(ps, out, cam, 0.8f + 1.2f * run + 2.4f * hit, 0xB88CFF, 0.25f + 0.4f * run + 0.35f * hit);
                        ps.popPose();
                        if (!on) return;
                        out.submitCustomGeometry(ps, RenderTypes.lightning(), (p, v) -> bunches(p, v, t, hit, s.seed));
                    }
                    case "water_pump_controller" -> {
                        for (int k = -1; k <= 1; k += 2) { int q = k; piece(ps, out, m, "fan", s, 1, () -> { at(ps, q * 24, 21.8, 0); ps.mulPose(Axis.YP.rotationDegrees(q * spin * 14)); }); }
                        if (on) for (int i = 0; i < 4; i++) { float x = (t * 1.1f + i * 20) % 80 - 40; if (Math.abs(x) < 37) piece(ps, out, m, "pulse", s, 1, () -> at(ps, x, 8, 17)); } // l'eau dans le collecteur
                    }
                    case "oil_pump_controller" -> { // la manivelle mene la bielle, la bielle mene le balancier ; mesures dans structures.js
                        double turn = Math.toRadians(spin * 2.4), py = -14 + 9 * Math.cos(turn), pz = -30 + 9 * Math.sin(turn), tilt = Math.asin(9 * Math.cos(turn) / 34);
                        double ty = 32 + 34 * Math.sin(tilt) - 1, tz = -34 * Math.cos(tilt), len = Math.hypot(ty - py, tz - pz), drop = 6 - 32 * Math.sin(tilt);
                        piece(ps, out, m, "beam", s, 1, () -> { at(ps, 0, 32, 0); ps.mulPose(Axis.XP.rotation((float) tilt)); });
                        piece(ps, out, m, "crank", s, 1, () -> { at(ps, 0, -14, -30); ps.mulPose(Axis.XP.rotation((float) turn)); });
                        for (int k = -1; k <= 1; k += 2) { int q = k; piece(ps, out, m, "pitman", s, 1, () -> { at(ps, q * 13, py, pz); ps.mulPose(Axis.XP.rotation((float) Math.atan2(tz - pz, ty - py))); ps.scale(1, (float) (len / 44), 1); }); }
                        piece(ps, out, m, "rod", s, 1, () -> at(ps, 0, drop, 32));
                        piece(ps, out, m, "cable", s, 1, () -> { at(ps, 0, drop + 1, 31.6); ps.scale(1, (float) ((31 - drop) / 16), 1); });
                    }
                    case "wasteland_gate" -> { // run : 0 fermee, 1 ouverte
                        float open = (float) Mth.clamp((s.lift - 0.25) / 1.45, 0, 1), beat = 0.82f + 0.18f * Mth.sin(t * 0.11f);
                        at(ps, 0, 16, 0);
                        piece(ps, out, m, "ring0", s, 0.35f + 0.65f * open * beat, () -> ps.mulPose(Axis.ZP.rotationDegrees(spin * 0.9f)));
                        piece(ps, out, m, "ring1", s, 0.35f + 0.65f * open, () -> ps.mulPose(Axis.ZP.rotationDegrees(-spin * 1.5f)));
                        for (int i = 0; i < 6; i++) { int q = i; piece(ps, out, m, "claw", s, 0.3f + 0.7f * open, () -> { ps.mulPose(Axis.ZP.rotationDegrees(q * 60)); at(ps, 0, 21 * open * open * (3 - 2 * open), 0); }); }
                        if (open < 0.02f) return;
                        float r = 36 / 16f * open;
                        for (int k = 0; k < 2; k++) { // deux disques : le fond peint, puis les bras de lumiere a contresens
                            boolean glow = k == 1;
                            ps.pushPose();
                            ps.mulPose(Axis.ZP.rotationDegrees(glow ? -t * 2.3f : t * 1.4f));
                            out.submitCustomGeometry(ps, glow ? RenderTypes.eyes(ARMS) : RenderTypes.entityCutout(VORTEX), (p, v) -> { for (int side = -1; side <= 1; side += 2) disc(p, v, r, side * (glow ? 0.05f : 0.01f), side); });
                            ps.popPose();
                        }
                        int frame = (int) (s.t / 3);
                        out.submitCustomGeometry(ps, RenderTypes.lightning(), (p, v) -> {
                            for (int i = 0; i < 4; i++) {
                                RandomSource w = RandomSource.create(frame * 341873L + s.seed + i * 7919L);
                                if (w.nextInt(3) == 0) continue;
                                double a = w.nextDouble() * 6.283, b = a + (w.nextDouble() - 0.5) * 2.4, z = (w.nextDouble() - 0.5) * 6;
                                bolt(p, v, new Vec3(Math.cos(a) * 36 * open, Math.sin(a) * 36 * open, z), new Vec3(Math.cos(b) * 12 * open, Math.sin(b) * 12 * open, 0), w, 0.7, i % 2 == 0 ? 0xA8FF3A : 0xFFD24A);
                            }
                        });
                        halo(ps, out, cam, 1.5f * open * beat, 0xE6FFA0, 0.5f * open);
                        halo(ps, out, cam, 3.6f * open, 0x7ED02A, 0.22f * open * beat);
                    }
                    default -> { // usine d'armes
                        for (int i = 0; i < 3; i++) {
                            int x = (i - 1) * 32;
                            float k = (t / 40 + i * 0.33f) % 1, dip = run * Mth.sin(Math.min(1, k * 2.2f) * Mth.PI), turn = run * Mth.sin((t / 40 + i * 0.33f) * Mth.TWO_PI) * 24;
                            float a = -8 - 16 * dip, b = 24 + 30 * dip;
                            piece(ps, out, m, "foot", s, 1, () -> { at(ps, x, -12, 17); ps.mulPose(Axis.YP.rotationDegrees(turn)); });
                            piece(ps, out, m, "arm", s, 1, () -> { at(ps, x, -12, 17); ps.mulPose(Axis.YP.rotationDegrees(turn)); at(ps, 0, 9.6, 0); ps.mulPose(Axis.XP.rotationDegrees(a)); });
                            piece(ps, out, m, "hand", s, 1, () -> { at(ps, x, -12, 17); ps.mulPose(Axis.YP.rotationDegrees(turn)); at(ps, 0, 9.6, 0); ps.mulPose(Axis.XP.rotationDegrees(a)); at(ps, 0, 15.4, 0); ps.mulPose(Axis.XP.rotationDegrees(-b)); });
                            if (on && dip > 0.8f && ((int) t + i) % 3 > 0) { ps.pushPose(); at(ps, x, -7, 1); halo(ps, out, cam, 0.35f + 0.2f * Mth.sin(t * 2.3f + i), 0x8AD8FF, 0.9f); ps.popPose(); }
                        }
                        for (int i = 0; i < 5; i++) { // brut a gauche, arme montee a droite ; une caisse de douilles sur cinq
                            float x = (float) ((spin * 0.35 + i * 20) % 100) - 50;
                            piece(ps, out, m, i == 2 ? "shells" : x < -16 ? "blank" : "rifle", s, 1, () -> at(ps, x, -9.4, 0));
                        }
                    }
                }
            }

            private static final Identifier VORTEX = UraniumReactor.id("textures/entity/gate_vortex.png"), ARMS = UraniumReactor.id("textures/entity/gate_vortex_glow.png");
            /** Un carre texture debout, vu d'un cote. */
            private static void disc(PoseStack.Pose p, VertexConsumer v, float r, float z, int side) {
                for (int i = 0; i < 4; i++) { float x = i == 0 || i == 3 ? -side : side, y = i < 2 ? -1 : 1; v.addVertex(p, x * r, y * r, z).setColor(-1).setUv((x + 1) / 2, (1 - y) / 2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 0, side); }
            }

            /** Flamme de la torchere : des langues croisees qui montent et se tordent. */
            private static void flame(PoseStack.Pose p, VertexConsumer v, float t, float k) {
                int[][] c = {{0xFF5A14, 120}, {0xFFA63A, 170}, {0xFFF0B0, 220}};
                for (int layer = 0; layer < 3; layer++) {
                    double w = (6.4 - layer * 1.8) * (0.6 + 0.4 * k), h = (26 - layer * 7) * k;
                    for (int i = 0; i < 4; i++) {
                        double a = i * Math.PI / 4 + layer, dx = Math.cos(a), dz = Math.sin(a);
                        Vec3 last = null;
                        double lw = 0;
                        for (int j = 0; j <= 6; j++) {
                            double q = j / 6.0, y = q * h * (1 + 0.12 * Math.sin(t * 0.9 + i)), r = w * Math.sin(Math.min(1, q * 1.5 + 0.25) * Math.PI) * (1 - q * 0.35), sx = Math.sin(t * 0.35 + q * 4 + layer) * q * 3 + q * 4, sz = Math.cos(t * 0.31 + q * 3) * q * 2;
                            Vec3 o = new Vec3(sx, y, sz);
                            if (last != null) {
                                int c0 = (int) (c[layer][1] * (1 - (j - 1) / 6.0)) << 24 | c[layer][0], c1 = (int) (c[layer][1] * (1 - q)) << 24 | c[layer][0];
                                Vec3 e0 = new Vec3(dx * lw, 0, dz * lw), e1 = new Vec3(dx * r, 0, dz * r);
                                quad(p, v, last.subtract(e0), last.add(e0), o.add(e1), o.subtract(e1), c0, c0, c1, c1);
                                quad(p, v, o.subtract(e1), o.add(e1), last.add(e0), last.subtract(e0), c1, c1, c0, c0);
                            }
                            last = o;
                            lw = r;
                        }
                    }
                }
            }

            /** Les paquets de particules : deux faisceaux qui tournent en sens contraire, et les gerbes quand ils se croisent au centre. */
            private static void bunches(PoseStack.Pose p, VertexConsumer v, float t, float hit, int seed) {
                for (int way = -1; way <= 1; way += 2) for (int i = 0; i < 3; i++) {
                    double head = way * t * 0.21 + i * Math.PI * 2 / 3;
                    for (int j = 0; j < 14; j++) {
                        double a0 = head - way * j * 0.045, a1 = a0 - way * 0.045, k = 1 - j / 14.0, r = 50 + way * 0.8;
                        int col = (int) (235 * k * k) << 24 | (way > 0 ? 0x6AC8FF : 0xFF7AD8);
                        ribbon(p, v, new Vec3(Math.sin(a0) * r, 0, Math.cos(a0) * r), new Vec3(Math.sin(a1) * r, 0, Math.cos(a1) * r), 1.2 + 3 * k, col & 0xFFFFFF, col >>> 24);
                    }
                }
                if (hit <= 0) return;
                RandomSource r = RandomSource.create((long) ((t + 20) / 40) * 341873L + seed);
                for (int i = 0; i < 22; i++) {
                    double a = r.nextDouble() * 6.283, b = (r.nextDouble() - 0.5) * 2.6, len = 10 + r.nextDouble() * 22, k = 1 - hit * 0.7;
                    Vec3 d = new Vec3(Math.cos(a) * Math.cos(b), Math.sin(b), Math.sin(a) * Math.cos(b)), o = new Vec3(0, 6, 0);
                    ribbon(p, v, o.add(d.scale(len * k * 0.4)), o.add(d.scale(len * k + 3)), 0.7, new int[]{0xFFFFFF, 0xFFD86A, 0x6AC8FF, 0xFF7AD8}[i % 4], (int) (240 * hit));
                }
            }

            static void piece(PoseStack ps, SubmitNodeCollector out, Mesh m, String name, State s, float glow, Runnable pose) {
                int[] a = m.parts.get(name);
                if (a == null) return;
                ps.pushPose();
                pose.run();
                int k = (int) (255 * Mth.clamp(glow, 0, 1)), hot = 0xFF000000 | k << 16 | k << 8 | k;
                out.submitCustomGeometry(ps, RenderTypes.entityCutout(TEX), (p, v) -> emit(p, v, a, m.size, m.high, 0, 0, 0, hot, s.light, false));
                ps.popPose();
            }

            /** Les faces d'une piece, ou d'une case posee en (x, y, z) ; glass : seulement les vitres, sinon tout le reste. */
            static void emit(PoseStack.Pose p, VertexConsumer v, int[] a, int size, int high, float x, float y, float z, int hot, int light, boolean glass) {
                for (int i = 0; i + STRIDE <= a.length; i += STRIDE) {
                    if ((a[i + 19] & 2) != 0 != glass) continue;
                    boolean lit = (a[i + 19] & 1) != 0;
                    for (int q = 0; q < 4; q++) {
                        int c = (4 - q) & 3; // haut gauche, bas gauche, bas droite, haut droite
                        v.addVertex(p, x + a[i + c * 3] / 1600f, y + a[i + c * 3 + 1] / 1600f, z + a[i + c * 3 + 2] / 1600f).setColor(lit ? hot : -1).setUv((float) a[i + (c == 0 || c == 3 ? 12 : 14)] / size, (float) a[i + (c < 2 ? 13 : 15)] / high)
                                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(lit ? 0xF000F0 : light).setNormal(p, a[i + 16] / 100f, a[i + 17] / 100f, a[i + 18] / 100f);
                    }
                }
            }

            /** La structure finie et en marche, pour la derniere image du plan de montage. ps : coin du bloc central ; keep : cases ou un vrai bloc reste visible (ports et controleur de la fusion). */
            static void preview(String id, Set<Cell> keep, float t, PoseStack ps, SubmitNodeCollector out) {
                Mesh m = mesh(id);
                ps.pushPose();
                ps.translate(0.5, 0.5, 0.5);
                for (boolean glass : new boolean[]{false, true}) out.submitCustomGeometry(ps, glass ? RenderTypes.entityTranslucent(PANES) : RenderTypes.entityCutout(TEX), (p, v) -> {
                    for (Map.Entry<Cell, int[]> e : m.cells.entrySet()) if (!keep.contains(e.getKey())) emit(p, v, e.getValue(), glass ? m.glass : m.size, glass ? m.glass : m.high, e.getKey().x, e.getKey().y, e.getKey().z, -1, 0xF000F0, glass);
                });
                ps.popPose();
                State s = new State();
                s.id = id;
                s.power = 2;
                s.lift = 1.7;
                s.t = t;
                s.spin = t * 1.7;
                s.light = 0xF000F0;
                s.seed = 7;
                new Draw().submit(s, ps, out, null);
            }

            /** Lueur face au joueur. */
            static void halo(PoseStack ps, SubmitNodeCollector out, @Nullable CameraRenderState cam, float size, int color, float a) {
                ps.pushPose();
                Matrix4f u = ps.last().pose();
                float r = cam == null ? size * u.getScale(new Vector3f()).y : size; // sans camera : un apercu dans un menu, vu a plat
                Vector3f at = u.transformPosition(new Vector3f());
                Vector3f n = cam == null ? new Vector3f(0, 0, 1) : new Vector3f(at).negate();
                if (n.lengthSquared() > 1e-4f) {
                    n.normalize();
                    Vector3f x = new Vector3f(0, 1, 0).cross(n).normalize(), y = new Vector3f(n).cross(x);
                    int c = 0xFF000000 | (int) ((color >> 16 & 255) * a) << 16 | (int) ((color >> 8 & 255) * a) << 8 | (int) ((color & 255) * a);
                    Matrix4f id = new Matrix4f(u).invert();
                    Vector3f[] v = new Vector3f[4];
                    for (int i = 0; i < 4; i++) { float sx = i == 0 || i == 3 ? -r : r, sy = i < 2 ? -r : r; v[i] = id.transformPosition(new Vector3f(at).add(new Vector3f(x).mul(sx)).add(new Vector3f(y).mul(sy))); }
                    out.submitCustomGeometry(ps, RenderTypes.eyes(HALO), (p, w) -> { for (int i = 0; i < 4; i++) w.addVertex(p, v[i].x, v[i].y, v[i].z).setColor(c).setUv(i == 0 || i == 3 ? 0 : 1, i < 2 ? 1 : 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, 0, 1, 0); });
                }
                ps.popPose();
            }

            // ------------------------------ eclairs : des pointes des tours vers le coeur, les arches et le sol
            private static void storm(PoseStack.Pose p, VertexConsumer v, int frame, int seed, boolean three, int power) {
                double tip = three ? 50.5 : 38.5, z = three ? -80 : -64;
                for (int i = 0; i < 4; i++) {
                    RandomSource r = RandomSource.create((frame / 2) * 341873L + seed + i * 7919L);
                    if (r.nextInt(4) >= power) continue;
                    double a = i * Math.PI / 2, sx = Math.sin(a), cz = Math.cos(a);
                    Vec3 from = new Vec3(z * sx, tip, z * cz), to = switch (r.nextInt(3)) { case 0 -> new Vec3((r.nextDouble() - 0.5) * 30, 44 * (three ? 1 : 0.8), (r.nextDouble() - 0.5) * 30); case 1 -> from.scale(0.55).add((r.nextDouble() - 0.5) * 30, -8, (r.nextDouble() - 0.5) * 30); default -> from.add((r.nextDouble() - 0.5) * 14, -20 - r.nextDouble() * 40, (r.nextDouble() - 0.5) * 14); };
                    bolt(p, v, from, to, r, 0.8, 0x6AE8FF);
                }
                for (int i = 0; i < power * (three ? 2 : 1); i++) { // du coeur vers l'anneau et le socle
                    RandomSource r = RandomSource.create((frame / 2) * 132897987L + seed + i * 104729L);
                    if (r.nextInt(3) == 0) continue;
                    double a = r.nextDouble() * 6.283, d = three ? 44 : 27;
                    bolt(p, v, new Vec3(Math.cos(a) * 12, (r.nextDouble() - 0.5) * 16, Math.sin(a) * 12), new Vec3(Math.cos(a) * d, three ? r.nextBoolean() ? -44 : 26 : r.nextBoolean() ? -34 : 30, Math.sin(a) * d), r, 0.7, r.nextBoolean() ? 0x9AFF6A : 0x6AE8FF);
                }
            }

            static void bolt(PoseStack.Pose p, VertexConsumer v, Vec3 a, Vec3 b, RandomSource r, double w, int color) {
                int n = Math.max(5, (int) (a.distanceTo(b) / 7));
                Vec3 prev = a;
                for (int i = 1; i <= n; i++) {
                    double k = (double) i / n, j = i == n ? 0 : a.distanceTo(b) * 0.09;
                    Vec3 q = a.lerp(b, k).add((r.nextDouble() - 0.5) * j, (r.nextDouble() - 0.5) * j, (r.nextDouble() - 0.5) * j);
                    ribbon(p, v, prev, q, w * 2.4, color, 60);
                    ribbon(p, v, prev, q, w * 0.8, 0xE8FFFF, 230);
                    if (i > 1 && i < n && r.nextInt(3) == 0) ribbon(p, v, q, q.add((r.nextDouble() - 0.5) * 14, (r.nextDouble() - 0.5) * 14, (r.nextDouble() - 0.5) * 14), w * 0.7, color, 150);
                    prev = q;
                }
            }

            /** Deux rubans croises, visibles de partout sans connaitre la camera. */
            static void ribbon(PoseStack.Pose p, VertexConsumer v, Vec3 a, Vec3 b, double w, int color, int al) {
                Vec3 d = b.subtract(a).normalize(), x = d.cross(Math.abs(d.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize().scale(w / 2), y = d.cross(x);
                int c = al << 24 | color;
                for (Vec3 o : new Vec3[]{x, y}) { quad(p, v, a.subtract(o), a.add(o), b.add(o), b.subtract(o), c, c, c, c); quad(p, v, b.subtract(o), b.add(o), a.add(o), a.subtract(o), c, c, c, c); }
            }

            static void quad(PoseStack.Pose p, VertexConsumer v, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int ca, int cb, int cc, int cd) {
                v.addVertex(p, (float) a.x / 16, (float) a.y / 16, (float) a.z / 16).setColor(ca);
                v.addVertex(p, (float) b.x / 16, (float) b.y / 16, (float) b.z / 16).setColor(cb);
                v.addVertex(p, (float) c.x / 16, (float) c.y / 16, (float) c.z / 16).setColor(cc);
                v.addVertex(p, (float) d.x / 16, (float) d.y / 16, (float) d.z / 16).setColor(cd);
            }

            // ------------------------------ plasma : un tore carre aux angles ronds, trois couches de lumiere
            private static final int AROUND = 64, TUBE = 10;
            private static Vec3 torus(double a, double b, double r, double t) {
                double c = Math.cos(a), s = Math.sin(a), k = Math.pow(c * c * c * c + s * s * s * s, -0.25), big = 42 * Math.pow(k, 0.55) + Math.sin(a * 6 + t * 0.21) * 0.5 + Math.cos(b) * r;
                return new Vec3(c * big, Math.sin(b) * r + Math.sin(a * 4 - t * 0.17) * 0.4, s * big);
            }
            private static void plasma(PoseStack.Pose p, VertexConsumer v, float t, boolean on) {
                double[][] coats = on ? new double[][]{{2.6, 235}, {5, 150}, {7.8, 105}} : new double[][]{{1.2 + 0.6 * Math.sin(t * 0.9), 190}, {3, 50}};
                int[][] tint = on ? new int[][]{{0xFFFFFF, 0xE8F4FF}, {0x7FD8FF, 0xC77DFF}, {0xFF5AE8, 0x5A6AFF}} : new int[][]{{0xC8B8FF, 0xFFFFFF}, {0x6A4DFF, 0x4A8AFF}};
                for (int k = 0; k < coats.length; k++) for (int i = 0; i < AROUND; i++) {
                    double a0 = i * Math.PI * 2 / AROUND, a1 = (i + 1) * Math.PI * 2 / AROUND, r = coats[k][0] * (1 + 0.07 * Math.sin(t * 0.5 + k));
                    for (int j = 0; j < TUBE; j++) {
                        double b0 = j * Math.PI * 2 / TUBE, b1 = (j + 1) * Math.PI * 2 / TUBE;
                        quad(p, v, torus(a0, b1, r, t), torus(a1, b1, r, t), torus(a1, b0, r, t), torus(a0, b0, r, t), heat(tint[k], coats[k][1], a0, b1, t), heat(tint[k], coats[k][1], a1, b1, t), heat(tint[k], coats[k][1], a1, b0, t), heat(tint[k], coats[k][1], a0, b0, t));
                    }
                }
            }
            private static int heat(int[] c, double al, double a, double b, float t) {
                double k = 0.5 + 0.5 * Math.sin(a * 9 - t * 0.6 + Math.sin(b * 2 + a * 3) * 1.4), q = 0.7 + 0.3 * Math.sin(a * 16 - t * 1.1 + b);
                return (int) Mth.clamp(al * q, 0, 255) << 24 | UraniumBosses.Client.mix(c[0], c[1], k) & 0xFFFFFF;
            }

            @Override public AABB getRenderBoundingBox(BlockEntity be) { return new AABB(be.getBlockPos()).inflate(12); }
            @Override public boolean shouldRenderOffScreen() { return true; }
            @Override public int getViewDistance() { return 128; }
        }
    }
}
