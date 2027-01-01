package net.mcreator.uranium;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.jspecify.annotations.Nullable;

/**
 * Objets des geants ajoutes le 2027-01-01 : pieces d'Arctos et d'Empusa, oeufs d'apparition des kaijus, organes de kaiju, sismographe.
 * Enregistres ici et pas par MCreator ; noms et infobulles ecrits ici. Images, modeles, recettes et arbre : tools/atelier/geants_plus.js.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumGiants {
    private UraniumGiants() {}

    static final String SEISMOGRAPH = "seismograph";
    /** Un organe par espece, dans l'ordre de UraniumKaiju.Species. Effets : UraniumColossus.Colossus.organ. */
    static final String[] ORGANS = {"testudon_plate", "ardevor_crest", "pagurok_gland", "voltigar_coil", "mycodon_heart"};
    static final String[] ORGAN_NAMES = {"Testudon Plate", "Ardevor Crest", "Pagurok Gland", "Voltigar Coil", "Mycodon Heart"};
    static final String[] ORGAN_TIPS = {"damage taken -15%", "ability recharge -30%", "speed and jump +12%", "resonance +50%", "the hull repairs itself"};

    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    /** L'espece dont cet organe vient, ou null. */
    static UraniumKaiju.@Nullable Species organ(ItemStack s) {
        for (int i = 0; i < ORGANS.length; i++) if (UraniumBosses.holds(s, ORGANS[i])) return UraniumKaiju.Species.values()[i];
        return null;
    }

    static class Thing extends Item {
        private final String name;
        private final String[] tips;
        Thing(Properties p, String name, String... tips) { super(p); this.name = name; this.tips = tips; }
        @Override public Component getName(ItemStack s) { return Component.literal(name); }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { super.appendHoverText(s, c, d, out, f); for (String t : tips) out.accept(Component.literal(t).withStyle(ChatFormatting.GRAY)); }
    }

    /** Dit ou se trouvent le kaiju et le colosse les plus proches, parmi les zones chargees. */
    static final class Seismograph extends Thing {
        Seismograph(Properties p) { super(p, "Seismograph", "Use it to find the nearest kaiju and the nearest colossus.", "It only hears what walks in loaded land."); }

        @Override
        public InteractionResult use(Level level, Player who, InteractionHand hand) {
            if (!(level instanceof ServerLevel l) || !(who instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
            Entity k = null, c = null;
            for (Entity e : l.getAllEntities()) {
                if (e instanceof UraniumKaiju.Kaiju q && q.isAlive() && (k == null || e.distanceToSqr(p) < k.distanceToSqr(p))) k = e;
                if (e instanceof UraniumColossus.Colossus && e != p.getVehicle() && (c == null || e.distanceToSqr(p) < c.distanceToSqr(p))) c = e;
            }
            UraniumColossus.say(p, "Kaiju: " + where(p, k) + "   Colossus: " + where(p, c), k == null ? ChatFormatting.AQUA : ChatFormatting.RED);
            UraniumBosses.sound(l, p.position(), "block.note_block.bit", 1, k == null ? 0.8f : 1.6f);
            p.getCooldowns().addCooldown(p.getItemInHand(hand), 20);
            return InteractionResult.SUCCESS;
        }

        private static String where(Player p, @Nullable Entity e) {
            if (e == null) return "none";
            Vec3 d = e.position().subtract(p.position());
            String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            return Math.round(d.horizontalDistance()) + " m " + names[Mth.floor(Mth.atan2(-d.x, d.z) * 4 / Math.PI + 8.5) & 7];
        }
    }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.ITEM, h -> {
            for (UraniumColossus.Frame f : new UraniumColossus.Frame[]{UraniumColossus.Frame.ARCTOS, UraniumColossus.Frame.EMPUSA}) for (String part : UraniumColossus.PARTS)
                add(h, f.id + "_" + part, q -> q.stacksTo(1).rarity(Rarity.UNCOMMON), q -> new Thing(q, f.title + " " + title(part), part.equals("torso") ? "Right-click an assembly bay with it: every colossus starts with its torso." : "Right-click the assembly bay with it, once the " + f.title + " torso is in place."));
            for (int i = 0; i < ORGANS.length; i++) {
                String name = ORGAN_NAMES[i], tip = ORGAN_TIPS[i], from = UraniumKaiju.Species.values()[i].title;
                add(h, ORGANS[i], q -> q.stacksTo(1).rarity(Rarity.EPIC).fireResistant(), q -> new Thing(q, name, "Dropped by " + from + ".", "Right-click a colossus with it: " + tip + ".", "One organ per colossus. The old one comes back to you.", "In your other hand, it makes a seismic lure call " + from + "."));
            }
            add(h, SEISMOGRAPH, q -> q.stacksTo(1).rarity(Rarity.UNCOMMON), Seismograph::new);
            for (UraniumKaiju.Species s : UraniumKaiju.Species.values()) add(h, s.id + "_spawn_egg", q -> q.spawnEgg(UraniumKaiju.TYPES.get(s)), q -> new SpawnEggItem(q) { @Override public Component getName(ItemStack i) { return Component.literal(s.title + " Spawn Egg"); } });
        });
    }

    private static String title(String id) {
        StringBuilder o = new StringBuilder();
        for (String w : id.split("_")) o.append(o.isEmpty() ? "" : " ").append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        return o.toString();
    }

    private static void add(RegisterEvent.RegisterHelper<Item> h, String id, UnaryOperator<Item.Properties> more, java.util.function.Function<Item.Properties, Item> make) {
        Identifier key = UraniumReactor.id(id);
        Item i = make.apply(more.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, key))));
        ITEMS.put(id, i);
        h.register(key, i);
    }

    @SubscribeEvent
    public static void tab(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().identifier().equals(UraniumReactor.id("colossuscreativetab"))) ITEMS.values().forEach(e::accept); }
}
