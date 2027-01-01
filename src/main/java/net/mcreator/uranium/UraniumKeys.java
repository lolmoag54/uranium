package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

/**
 * TOUTES les touches du mod (2026-12-28, demande de Paul : « que chaque touche que le mod utilise soit changeable, dans leurs categories »). Code personnalise verrouille.
 *
 * Une touche nouvelle : une ligne ici, son nom dans tools/atelier/touches.js (anglais et francais), et jamais de lettre ecrite en dur ailleurs :
 *  - en jeu : UraniumKeys.X.consumeClick() ou isDown() ;
 *  - dans un ecran : UraniumKeys.X.hit(evenement) ;
 *  - a l'affichage : UraniumKeys.X.shown(), ou text("... {id} ...") pour les phrases gardees avec les donnees (voir WORDS).
 * Les chiffres 1 a 9 des ecrans suivent les cases de la barre d'objets, fermer suit la touche d'inventaire : ces touches-la sont deja dans les reglages du jeu.
 * Les lettres qui changent de place entre AZERTY et QWERTY (A, Q, Z, W, M) ne servent jamais de reglage de depart.
 * Les dix premieres touches ont garde leur ancien nom interne : les reglages deja faits par les joueurs restent.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
public final class UraniumKeys {
    /** Ou la touche sert. Deux touches ne se genent que si elles servent au meme endroit ; ANY sert partout. */
    enum Where implements IKeyConflictContext {
        ANY, GAME, WEAPON, VEHICLE, TREE, RECIPE, GUIDE, MENU, CASTING;

        @Override public boolean isActive() {
            Minecraft m = Minecraft.getInstance();
            Screen s = m.screen;
            boolean ride = m.player != null && (m.player.getVehicle() instanceof UraniumVehicles.Vehicle || m.player.getVehicle() instanceof UraniumColossus.Colossus);
            return switch (this) {
                case ANY -> true;
                case GAME, WEAPON -> s == null;
                case VEHICLE -> s == null && ride;
                case CASTING -> s == null && UraniumCasting.Client.active();
                default -> s != null;
            };
        }

        @Override public boolean conflicts(IKeyConflictContext o) { return o == this || this == ANY || o == ANY || this == GAME && (o == WEAPON || o == VEHICLE) || o == GAME && (this == WEAPON || this == VEHICLE); }
    }

    static final List<Key> ALL = new ArrayList<>();

    public static final class Key extends KeyMapping {
        final Where where;

        Key(String name, Where where, KeyModifier mod, int code, Category cat) {
            super(name, where, mod, code < 0 ? InputConstants.UNKNOWN : InputConstants.Type.KEYSYM.getOrCreate(code), cat);
            this.where = where;
            ALL.add(this);
        }

        /** Dans un ecran : la bonne touche, avec son Maj/Ctrl/Alt s'il y en a un. */
        public boolean hit(KeyEvent e) { return !isUnbound() && matches(e) && (getKeyModifier() == KeyModifier.NONE || getKeyModifier().isActive(where)); }

        /** Le nom de la touche, tel que le clavier du joueur la nomme. */
        public String shown() {
            if (isUnbound()) return "-";
            String s = getTranslatedKeyMessage().getString();
            return s.length() == 1 ? s.toUpperCase(java.util.Locale.ROOT) : s;
        }

        /** Entre deux touches du mod, le jeu ne signale un conflit que si elles servent vraiment au meme endroit. */
        @Override public boolean same(KeyMapping o) { return o instanceof Key k ? where.conflicts(k.where) && getKey().equals(k.getKey()) && getKeyModifier() == k.getKeyModifier() : super.same(o); }
    }

    // ------------------------------------------------------------------ categories, dans l'ordre d'affichage
    private static KeyMapping.Category cat(String id) { return new KeyMapping.Category(UraniumReactor.id(id)); }
    static final KeyMapping.Category GENERAL = cat("k1_general"), WEAPONS = cat("k2_weapons"), VEHICLES = cat("k3_vehicles"), TREES = cat("k4_tree"), RECIPES = cat("k5_recipe"), GUIDES = cat("k6_guide"), MENUS = cat("k7_menus");

    private static Key key(String name, Where w, int code, KeyMapping.Category c) { return new Key(name, w, KeyModifier.NONE, code, c); }
    private static Key tree(String id, int code) { return key("key.uranium.tree." + id, Where.TREE, code, TREES); }
    private static Key recipe(String id, int code) { return key("key.uranium.recipe." + id, Where.RECIPE, code, RECIPES); }
    private static Key guide(String id, int code) { return key("key.uranium.guide." + id, Where.GUIDE, code, GUIDES); }
    private static Key menu(String id, int code) { return key("key.uranium.menu." + id, Where.MENU, code, MENUS); }

    // ------------------------------------------------------------------ general
    public static final Key TREE = key("key.uranium.techtreekey", Where.ANY, GLFW.GLFW_KEY_K, GENERAL), RELICS = key("Relics", Where.ANY, GLFW.GLFW_KEY_H, GENERAL), BUILD = key("Structure guide", Where.ANY, GLFW.GLFW_KEY_G, GENERAL),
            QUENCH = key("key.uranium.quench", Where.CASTING, GLFW.GLFW_KEY_R, GENERAL), SKIP = key("key.uranium.skip", Where.GAME, GLFW.GLFW_KEY_SPACE, GENERAL), EFFECTS = key("key.uranium.effects", Where.GAME, -1, GENERAL),
            BACKPACK = key("Open backpack", Where.GAME, GLFW.GLFW_KEY_U, GENERAL), MAGNET = key("Electric magnet on/off", Where.GAME, GLFW.GLFW_KEY_I, GENERAL), DIG = key("Hammer and drill: digging size", Where.WEAPON, GLFW.GLFW_KEY_Y, GENERAL),
            WAYPOINTS = key("Map and waypoints", Where.GAME, GLFW.GLFW_KEY_F7, GENERAL), SETTINGS = key("Mod settings", Where.GAME, GLFW.GLFW_KEY_F8, GENERAL);
    // ------------------------------------------------------------------ armes a feu
    public static final Key RELOAD = key("Reload weapon", Where.WEAPON, GLFW.GLFW_KEY_R, WEAPONS), NEXT_ROUND = new Key("key.uranium.next_round", Where.WEAPON, KeyModifier.SHIFT, GLFW.GLFW_KEY_R, WEAPONS), SELECT = key("Weapon fire mode", Where.WEAPON, GLFW.GLFW_KEY_B, WEAPONS),
            ATTACH = key("Weapon attachments", Where.WEAPON, GLFW.GLFW_KEY_V, WEAPONS), INSPECT = key("Inspect weapon", Where.WEAPON, GLFW.GLFW_KEY_X, WEAPONS);
    // ------------------------------------------------------------------ vehicules
    public static final Key SEAT = key("Vehicle: change seat", Where.VEHICLE, GLFW.GLFW_KEY_N, VEHICLES), SHELL = key("Vehicle: change ammo", Where.VEHICLE, GLFW.GLFW_KEY_B, VEHICLES), HORN = key("Vehicle: horn", Where.VEHICLE, GLFW.GLFW_KEY_J, VEHICLES), LIGHTS = key("Vehicle: headlights", Where.VEHICLE, GLFW.GLFW_KEY_O, VEHICLES), VIEW = key("Colossus: change view", Where.VEHICLE, GLFW.GLFW_KEY_V, VEHICLES),
            ABILITY = key("key.uranium.colossus_ability", Where.VEHICLE, GLFW.GLFW_KEY_R, VEHICLES), ULTIMATE = key("key.uranium.colossus_ultimate", Where.VEHICLE, GLFW.GLFW_KEY_X, VEHICLES),
            GUARD = key("Colossus: guard", Where.VEHICLE, GLFW.GLFW_KEY_C, VEHICLES), BLADES = key("Colossus: arm blades", Where.VEHICLE, GLFW.GLFW_KEY_Y, VEHICLES);
    /** Sans touche au depart : ce sont alors les boutons attaquer et utiliser du jeu. */
    public static final Key FIRE = key("Vehicle: fire", Where.VEHICLE, -1, VEHICLES), PUNCH_LEFT = key("Colossus: left punch", Where.VEHICLE, -1, VEHICLES), PUNCH_RIGHT = key("Colossus: right punch", Where.VEHICLE, -1, VEHICLES);
    // ------------------------------------------------------------------ arbre technologique
    public static final Key T_SEARCH = tree("search", GLFW.GLFW_KEY_F), T_NEXT = tree("next", GLFW.GLFW_KEY_N), T_CENTER = tree("center", GLFW.GLFW_KEY_R), T_LINKS = tree("links", GLFW.GLFW_KEY_B), T_ALMANAC = tree("almanac", GLFW.GLFW_KEY_J), T_OVER = tree("overview", GLFW.GLFW_KEY_O),
            T_BACK = tree("back", GLFW.GLFW_KEY_BACKSPACE), T_RECIPE = tree("recipe", GLFW.GLFW_KEY_C), T_GUIDE = tree("guide", GLFW.GLFW_KEY_P), T_LEFT = tree("previous_page", GLFW.GLFW_KEY_LEFT), T_RIGHT = tree("next_page", GLFW.GLFW_KEY_RIGHT), T_FILTER = tree("filter", GLFW.GLFW_KEY_TAB), T_ALL = tree("all", GLFW.GLFW_KEY_0);
    // ------------------------------------------------------------------ fiche de fabrication
    public static final Key R_LEFT = recipe("previous", GLFW.GLFW_KEY_LEFT), R_RIGHT = recipe("next", GLFW.GLFW_KEY_RIGHT), R_MORE = recipe("more", GLFW.GLFW_KEY_UP), R_LESS = recipe("less", GLFW.GLFW_KEY_DOWN), R_SCRATCH = recipe("scratch", GLFW.GLFW_KEY_V), R_TREE = recipe("tree", GLFW.GLFW_KEY_U);
    // ------------------------------------------------------------------ guides animes et plans de montage
    public static final Key G_PREV = guide("previous", GLFW.GLFW_KEY_LEFT), G_NEXT = guide("next", GLFW.GLFW_KEY_RIGHT), G_PLAY = guide("play", GLFW.GLFW_KEY_SPACE), G_REPLAY = guide("replay", GLFW.GLFW_KEY_R), G_TURN_LEFT = guide("turn_left", GLFW.GLFW_KEY_U), G_TURN_RIGHT = guide("turn_right", GLFW.GLFW_KEY_I),
            G_UP = guide("tilt_up", GLFW.GLFW_KEY_UP), G_DOWN = guide("tilt_down", GLFW.GLFW_KEY_DOWN), G_BEFORE = guide("previous_guide", GLFW.GLFW_KEY_PAGE_UP), G_AFTER = guide("next_guide", GLFW.GLFW_KEY_PAGE_DOWN), G_MODE = guide("mode", GLFW.GLFW_KEY_TAB), G_SIZE = guide("size", GLFW.GLFW_KEY_V);
    // ------------------------------------------------------------------ autres ecrans : equipe de boss, almanach
    public static final Key M_UP = menu("up", GLFW.GLFW_KEY_UP), M_DOWN = menu("down", GLFW.GLFW_KEY_DOWN), M_LEFT = menu("left", GLFW.GLFW_KEY_LEFT), M_RIGHT = menu("right", GLFW.GLFW_KEY_RIGHT), M_OK = menu("confirm", GLFW.GLFW_KEY_ENTER);
    public static final Key S_GRID = key("Storage: place recipe (hold and click)", Where.MENU, GLFW.GLFW_KEY_LEFT_ALT, MENUS), S_CRAFT = key("Storage: autocraft (hold and click)", Where.MENU, GLFW.GLFW_KEY_LEFT_CONTROL, MENUS);
    public static final Key SORT = key("Sort items", Where.MENU, GLFW.GLFW_KEY_R, MENUS), STASH = key("Store items in nearby chests", Where.MENU, GLFW.GLFW_KEY_V, MENUS), LOOKUP = key("Recipe of the item under the mouse", Where.MENU, GLFW.GLFW_KEY_U, MENUS);

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent e) {
        for (KeyMapping.Category c : new KeyMapping.Category[]{GENERAL, WEAPONS, VEHICLES, TREES, RECIPES, GUIDES, MENUS}) e.registerCategory(c);
        for (Key k : ALL) e.register(k);
    }

    /** Dans un ecran : la touche est tenue enfoncee. */
    static boolean held(Key k) { return !k.isUnbound() && k.getKey().getType() == InputConstants.Type.KEYSYM && InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), k.getKey().getValue()); }

    /** 1 a 9 : le numero de case de la barre d'objets appuye, 0 sinon. */
    static int digit(KeyEvent e) {
        KeyMapping[] k = Minecraft.getInstance().options.keyHotbarSlots;
        for (int i = 0; i < k.length; i++) if (k[i].matches(e)) return i + 1;
        return 0;
    }

    static boolean closes(KeyEvent e) { return Minecraft.getInstance().options.keyInventory.matches(e); }

    /** Mots entre accolades des textes du mod, remplaces par la touche du joueur au moment de l'affichage. */
    private static Key word(String w) {
        return switch (w) {
            case "tree" -> TREE; case "relics" -> RELICS; case "build" -> BUILD; case "attach" -> ATTACH; case "inspect" -> INSPECT; case "reload" -> RELOAD; case "select" -> SELECT;
            case "seat" -> SEAT; case "shell" -> SHELL; case "horn" -> HORN; case "lights" -> LIGHTS; case "view" -> VIEW; case "recipe" -> T_RECIPE; case "almanac" -> T_ALMANAC; case "next" -> T_NEXT;
            case "grid" -> S_GRID; case "craft" -> S_CRAFT; case "dig" -> DIG; case "magnet" -> MAGNET; case "pack" -> BACKPACK; case "map" -> WAYPOINTS;
            default -> null;
        };
    }

    static String text(String s) {
        int a = s.indexOf('{');
        if (a < 0) return s;
        StringBuilder o = new StringBuilder();
        int from = 0;
        while (a >= 0) {
            int b = s.indexOf('}', a);
            Key k = b < 0 ? null : word(s.substring(a + 1, b));
            if (k == null) { a = s.indexOf('{', a + 1); continue; }
            o.append(s, from, a).append(k.shown());
            from = b + 1;
            a = s.indexOf('{', from);
        }
        return o.append(s.substring(from)).toString();
    }

    /** « Next size (V) » */
    static String tip(String s, Key k) { return k.isUnbound() ? s : s + " (" + k.shown() + ")"; }

    private UraniumKeys() {}
}
