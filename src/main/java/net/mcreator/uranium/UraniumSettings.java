package net.mcreator.uranium;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * Reglages du joueur (2027-01-01), gardes sur son ordinateur dans config/uranium_settings.properties. Ecran : bouton Config de la liste des mods, ou UraniumKeys.SETTINGS.
 * Un reglage de plus : une ligne ici, et X.on() la ou il sert (cote client seulement).
 */
enum UraniumSettings {
    LOOK("Machine panel", "Look at a machine: its energy, its progress, what is inside and why it stopped."),
    REFILL("Refill the hand", "When a stack runs out or a tool breaks, the same item comes from your inventory."),
    DIG("Digging outline", "Shows the blocks a hammer or the drill is about to dig."),
    WAYPOINTS("Waypoints on screen", "Shows your waypoints and how far they are."),
    DEATHS("Death waypoint", "Shows where you died last, until you go back there."),
    DOSIMETER("Dosimeter on screen", "The dose at the top left, when you carry a dosimeter."),
    HINTS("Recipe hint in tooltips", "Reminds you of the key that opens the recipe of an item.");

    final String title, text;
    private boolean on = true;
    UraniumSettings(String title, String text) { this.title = title; this.text = text; }

    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("uranium_settings.properties");
    static {
        if (Files.exists(FILE)) try (Reader r = Files.newBufferedReader(FILE)) {
            Properties p = new Properties();
            p.load(r);
            for (UraniumSettings s : values()) s.on = !"false".equals(p.getProperty(s.name()));
        } catch (IOException | IllegalArgumentException e) { UraniumMod.LOGGER.warn("uranium_settings.properties : {}", e.toString()); }
    }

    boolean on() { return on; }

    private void flip() {
        on = !on;
        Properties p = new Properties();
        for (UraniumSettings s : values()) p.setProperty(s.name(), "" + s.on);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, null); } catch (IOException e) { UraniumMod.LOGGER.warn("uranium_settings.properties : {}", e.toString()); }
    }

    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    static final class Client {
        @SubscribeEvent
        public static void setup(FMLClientSetupEvent e) { ModList.get().getModContainerById(UraniumBosses.MODID).ifPresent(c -> c.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new Panel(parent))); }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) { while (UraniumKeys.SETTINGS.consumeClick()) if (Minecraft.getInstance().player != null) Minecraft.getInstance().setScreen(new Panel(null)); }
    }

    static final class Panel extends Screen {
        private static final int W = 300, ROW = 22;
        private final Screen parent;
        Panel(Screen parent) { super(Component.literal("Uranium: settings")); this.parent = parent; }

        private int top() { return Math.max(24, (height - ROW * (values().length + 3)) / 2); }
        private static Component state(boolean on) { return Component.literal(on ? "On" : "Off").withColor(on ? 0x7BE83A : 0x8A939C); }

        @Override
        protected void init() {
            int x = (width + W) / 2 - 86, y = top();
            for (UraniumSettings s : values()) {
                addRenderableWidget(Button.builder(state(s.on), b -> { s.flip(); b.setMessage(state(s.on)); }).bounds(x, y, 80, 18).tooltip(Tooltip.create(Component.literal(s.text))).build(UraniumReactorClient.Steel::new));
                y += ROW;
            }
            addRenderableWidget(Button.builder(effects(), b -> { var q = UraniumVfx.Client.Quality.values(); UraniumVfx.Client.quality(q[(UraniumVfx.Client.quality().ordinal() + 1) % q.length]); b.setMessage(effects()); })
                    .bounds(x, y, 80, 18).tooltip(Tooltip.create(Component.literal("How many particles the weapons, the bosses and the machines make."))).build(UraniumReactorClient.Steel::new));
            y += ROW + 6;
            addRenderableWidget(Button.builder(Component.literal("Keys"), b -> minecraft.setScreen(new KeyBindsScreen(this, minecraft.options))).bounds(width / 2 - 104, y, 100, 20).build(UraniumReactorClient.Steel::new));
            addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose()).bounds(width / 2 + 4, y, 100, 20).build(UraniumReactorClient.Steel::new));
        }

        private static Component effects() { return Component.literal(UraniumVfx.Client.quality().label); }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            int x = (width - W) / 2, y = top(), n = values().length + 1;
            g.fill(x - 1, y - 21, x + W + 1, y + ROW * n + 33, 0xFF566877);
            g.fill(x, y - 20, x + W, y + ROW * n + 32, 0xF010151A);
            g.fill(x, y - 5, x + W, y - 4, 0xFFFFC25A);
            g.centeredText(font, title, width / 2, y - 16, 0xFFE8EDF1);
            for (int i = 0; i < n; i++) {
                if (i % 2 == 0) g.fill(x + 4, y + i * ROW - 2, x + W - 4, y + i * ROW + ROW - 2, 0x18FFFFFF);
                g.text(font, i < values().length ? values()[i].title : "Visual effects", x + 12, y + i * ROW + 5, 0xFFC9D3DA, false);
            }
            super.extractRenderState(g, mx, my, a);
        }

        @Override public void onClose() { minecraft.setScreen(parent); }
        @Override public boolean isPauseScreen() { return false; }
    }
}
