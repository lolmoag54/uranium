package net.mcreator.uranium;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Carnet de recettes de la Faconneuse (client uniquement).
 *
 * - Ajoute un bouton "Recipes" dans l'ecran de la Faconneuse (ShaperguiScreen, reconnu par son nom de classe
 *   pour ne pas dependre du code genere par MCreator).
 * - Le bouton ouvre un ecran qui liste les recettes de ShaperLogic.shapes() et dessine la grille 5x5,
 *   la sortie, la duree et le cout en FE. Echap revient a la Faconneuse.
 *
 * Le dessin reutilise UraniumTechTree.Draw (meme style que l'arbre technologique).
 */
@EventBusSubscriber(modid = ShaperLogic.MODID, value = Dist.CLIENT)
public final class ShaperRecipeBook {
    // Taille du GUI Shapergui (Shapergui.mod.json : 200 x 212) : sert a placer le bouton.
    private static final int GUI_W = 200;
    private static final int GUI_H = 212;

    private ShaperRecipeBook() {}

    @SubscribeEvent
    public static void screenInit(ScreenEvent.Init.Post e) {
        Screen s = e.getScreen();
        if (!"ShaperguiScreen".equals(s.getClass().getSimpleName())) return;
        int left = (s.width - GUI_W) / 2;
        int top = (s.height - GUI_H) / 2;
        Button b = Button.builder(Component.literal("Recipes"), btn -> Minecraft.getInstance().setScreen(new RecipeScreen(s)))
                .bounds(left + 143, top + 24, 44, 14)
                .tooltip(Tooltip.create(Component.literal("Shaper recipe book")))
                .build(UraniumReactorClient.Steel::new);
        e.addListener(b);
    }

    // ============================================================ ecran du carnet

    static final class RecipeScreen extends Screen {
        private static final int PW = 290, PH = 176, PER_PAGE = 9;
        private static final int BG = 0xFF161C21, EDGE = 0xFF34404B, ACCENT = 0xFFFF5FA2;

        private record Hit(int x0, int y0, int x1, int y1, Runnable run) {
            boolean has(int x, int y) { return x >= x0 && x < x1 && y >= y0 && y < y1; }
        }

        private final Screen parent;
        private final List<ShaperLogic.Shape> shapes = ShaperLogic.shapes();
        private final List<Hit> hits = new ArrayList<>();
        private int selected = 0;
        private int page = 0;
        private int lastMx, lastMy;

        RecipeScreen(Screen parent) {
            super(Component.literal("Shaper recipes"));
            this.parent = parent;
        }

        @Override
        public void onClose() {
            Minecraft.getInstance().setScreen(parent);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
            if (e.button() == 0) {
                for (int i = hits.size() - 1; i >= 0; i--) {
                    Hit h = hits.get(i);
                    if (h.has(lastMx, lastMy)) {
                        h.run().run();
                        return true;
                    }
                }
            }
            return super.mouseClicked(e, doubleClick);
        }

        private static ItemStack stack(String id, int count) {
            Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
            return new ItemStack(item, count);
        }

        private String fit(String s, int maxWidth) {
            while (s.length() > 1 && this.font.width(s) > maxWidth) s = s.substring(0, s.length() - 1);
            return s;
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
            lastMx = mx;
            lastMy = my;
            hits.clear();
            Font f = this.font;
            UraniumTechTree.Draw.rect(g, 0, 0, this.width, this.height, 0xB0000000);

            int px = (this.width - PW) / 2;
            int py = Math.max(4, (this.height - PH) / 2);
            UraniumTechTree.Draw.round(g, px - 1, py - 1, px + PW + 1, py + PH + 1, EDGE);
            UraniumTechTree.Draw.rect(g, px, py, px + PW, py + PH, BG);
            UraniumTechTree.Draw.rect(g, px, py, px + PW, py + 2, ACCENT);
            UraniumTechTree.Draw.text(g, f, "Shaper recipes", px + 8, py + 7, 0xFFFFFFFF);
            UraniumTechTree.Draw.text(g, f, shapes.size() + " recipes, mirrored patterns OK", px + 90, py + 7, 0xFF7F8E9B);

            // liste (gauche)
            int pages = Math.max(1, (shapes.size() + PER_PAGE - 1) / PER_PAGE);
            page = Math.max(0, Math.min(page, pages - 1));
            int start = page * PER_PAGE;
            for (int i = start; i < Math.min(shapes.size(), start + PER_PAGE); i++) {
                final int index = i;
                int y = py + 22 + (i - start) * 15;
                String label = fit(stack(shapes.get(i).output(), 1).getHoverName().getString(), 108);
                boolean hover = mx >= px + 8 && mx < px + 126 && my >= y && my < y + 14;
                UraniumTechTree.Draw.button(g, f, label, px + 8, y, 118, 14, hover || i == selected, 1f);
                hits.add(new Hit(px + 8, y, px + 126, y + 14, () -> selected = index));
            }
            int navY = py + 158;
            final int prevPage = page - 1, nextPage = page + 1;
            UraniumTechTree.Draw.button(g, f, "<", px + 8, navY, 36, 14,
                    mx >= px + 8 && mx < px + 44 && my >= navY && my < navY + 14, 1f);
            if (page > 0) hits.add(new Hit(px + 8, navY, px + 44, navY + 14, () -> page = prevPage));
            UraniumTechTree.Draw.button(g, f, ">", px + 90, navY, 36, 14,
                    mx >= px + 90 && mx < px + 126 && my >= navY && my < navY + 14, 1f);
            if (page < pages - 1) hits.add(new Hit(px + 90, navY, px + 126, navY + 14, () -> page = nextPage));
            String pageText = (page + 1) + "/" + pages;
            UraniumTechTree.Draw.text(g, f, pageText, px + 67 - f.width(pageText) / 2, navY + 3, 0xFFB8C4CF);

            // detail (droite)
            if (!shapes.isEmpty()) {
                ShaperLogic.Shape sh = shapes.get(Math.max(0, Math.min(selected, shapes.size() - 1)));
                int gx = px + 146, gy = py + 26;
                ItemStack hovered = null;
                for (int yy = 0; yy < 5; yy++) {
                    for (int xx = 0; xx < 5; xx++) {
                        int cx = gx + xx * 18, cy = gy + yy * 18;
                        UraniumTechTree.Draw.rect(g, cx, cy, cx + 17, cy + 17, 0xFF0C1014);
                        UraniumTechTree.Draw.frame1(g, cx, cy, cx + 17, cy + 17, 0xFF252E37);
                        String id = sh.cells()[yy * 5 + xx];
                        if (id == null || id.isEmpty()) continue;
                        ItemStack st = stack(id, 1);
                        UraniumTechTree.Draw.item(g, st, cx + 1, cy + 1);
                        if (mx >= cx && mx < cx + 17 && my >= cy && my < cy + 17) hovered = st;
                    }
                }
                // fleche et sortie
                UraniumTechTree.Draw.rect(g, gx + 94, gy + 44, gx + 106, gy + 46, ACCENT);
                UraniumTechTree.Draw.arrow(g, gx + 111, gy + 45, ACCENT);
                int ox = gx + 118, oy = gy + 36;
                UraniumTechTree.Draw.rect(g, ox - 1, oy - 1, ox + 19, oy + 19, 0xFF3A2030);
                UraniumTechTree.Draw.rect(g, ox, oy, ox + 18, oy + 18, 0xFF0C1014);
                UraniumTechTree.Draw.frame1(g, ox, oy, ox + 18, oy + 18, ACCENT);
                ItemStack out = stack(sh.output(), sh.count());
                UraniumTechTree.Draw.item(g, out, ox + 1, oy + 1);
                if (sh.count() > 1) UraniumTechTree.Draw.text(g, f, "x" + sh.count(), ox + 1, oy + 21, 0xFFFFFFFF);
                if (mx >= ox && mx < ox + 18 && my >= oy && my < oy + 18) hovered = out;

                // infos
                double seconds = Math.round(sh.ticks() / 2.0) / 10.0;
                UraniumTechTree.Draw.text(g, f, fit(out.getHoverName().getString(), 138), gx, py + 122, 0xFFFFFFFF);
                UraniumTechTree.Draw.text(g, f, sh.fePerTick() + " FE/tick, " + seconds + " s", gx, py + 132, 0xFFB8C4CF);
                UraniumTechTree.Draw.text(g, f, sh.fePerCycle() + " FE per craft", gx, py + 142, 0xFF7F8E9B);

                if (hovered != null) {
                    List<Component> lines = new ArrayList<>();
                    lines.add(hovered.getHoverName());
                    UraniumTechTree.Draw.tooltip(g, f, lines, mx, my);
                }
            }

            // fermer
            int cxb = px + PW - 52, cyb = py + PH - 20;
            UraniumTechTree.Draw.button(g, f, "Close", cxb, cyb, 44, 14,
                    mx >= cxb && mx < cxb + 44 && my >= cyb && my < cyb + 14, 1f);
            hits.add(new Hit(cxb, cyb, cxb + 44, cyb + 14, this::onClose));
        }
    }
}
