package net.mcreator.uranium;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import static net.mcreator.uranium.UraniumReactorClient.*;

/** Securite, cote client : clavier du digicode et image des cameras. */
@EventBusSubscriber(modid = "uranium", value = Dist.CLIENT)
public final class UraniumSecurityClient {
    private UraniumSecurityClient() {}

    static void pad(UraniumSecurity.Pad p) { Minecraft.getInstance().setScreen(new Keys(p)); }

    // ================================================================== digicode
    static final class Keys extends Screen {
        static final int W = 112, H = 142;
        final Board b = new Board();
        final UraniumSecurity.Pad pad;
        String code = "";

        Keys(UraniumSecurity.Pad pad) { super(Component.literal("Keypad")); this.pad = pad; }

        void type(int d) { if (code.length() < 8) code += d; }
        void enter() {
            if (code.length() < 4) return;
            ClientPacketDistributor.sendToServer(new UraniumSecurity.Code(pad.pos(), code));
            onClose();
        }

        @Override public boolean isPauseScreen() { return false; }
        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return b.click(e) || super.mouseClicked(e, dbl); }

        @Override
        public boolean keyPressed(KeyEvent e) {
            int k = e.key(); // la touche et non le caractere : la rangee du haut marche aussi sans Maj sur un clavier AZERTY
            if (k >= GLFW.GLFW_KEY_0 && k <= GLFW.GLFW_KEY_9) { type(k - GLFW.GLFW_KEY_0); return true; }
            if (k >= GLFW.GLFW_KEY_KP_0 && k <= GLFW.GLFW_KEY_KP_9) { type(k - GLFW.GLFW_KEY_KP_0); return true; }
            if (k == GLFW.GLFW_KEY_BACKSPACE) { if (!code.isEmpty()) code = code.substring(0, code.length() - 1); return true; }
            if (k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER) { enter(); return true; }
            return super.keyPressed(e);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractRenderState(g, mx, my, a);
            b.frameTime();
            int x = (width - W) / 2, y = (height - H) / 2;
            b.shell(g, x, y, W, H, pad.set() ? "NEW CODE" : "KEYPAD", pad.set() ? WARN : BAD);
            g.fill(x + 8, y + 21, x + W - 8, y + 37, 0xFF0B0D10);
            g.centeredText(b.font, code.isEmpty() ? pad.set() ? "4 to 8 digits" : "- - - -" : pad.set() ? code : "*".repeat(code.length()), x + W / 2, y + 25, code.isEmpty() ? DIM : COLD);
            for (int i = 0; i < 12; i++) {
                int bx = x + 8 + i % 3 * 33, by = y + 42 + i / 3 * 23, d = i == 10 ? 0 : i + 1;
                if (i == 9) b.button(g, mx, my, bx, by, 30, 20, "C", false, BAD, null, () -> code = "");
                else if (i == 11) b.button(g, mx, my, bx, by, 30, 20, "OK", code.length() >= 4, GOOD, null, code.length() >= 4 ? this::enter : null);
                else b.button(g, mx, my, bx, by, 30, 20, Integer.toString(d), false, COLD, null, () -> type(d));
            }
            b.tips(g, mx, my);
        }
    }

    // ================================================================== image d'une camera
    /**
     * Le regard du joueur part dans la camera, son corps ne bouge pas : rien ne change cote serveur.
     * shortcut: la camera doit etre dans la zone chargee chez le joueur ; pour voir plus loin, il faudrait que le serveur envoie les troncons autour d'elle.
     */
    static final class Feed extends Screen {
        final Screen back;
        final List<CompoundTag> cams;
        final Board b = new Board();
        int at;
        float yaw, pitch;
        @Nullable Marker eye;

        Feed(Screen back, List<CompoundTag> cams, int at) { super(Component.literal("Security Camera")); this.back = back; this.cams = cams; this.at = at; }

        BlockPos pos() { return BlockPos.of(cams.get(at).getLongOr("p", 0)); }

        void turn(int step) { at = Math.floorMod(at + step, cams.size()); yaw = 0; pitch = 12; aim(); }

        /** Place l'oeil. Sans signal (trop loin, camera cassee), la vue revient au joueur, cachee sous l'ecran noir. */
        void aim() {
            BlockState s = minecraft.level.getBlockState(pos());
            if (!UraniumReactor.path(s).equals(UraniumSecurity.CAMERA)) { if (eye != null) { eye = null; minecraft.setCameraEntity(minecraft.player); } return; }
            Direction d = s.getValue(UraniumSecurity.Panel.FACING);
            if (eye == null) eye = new Marker(EntityType.MARKER, minecraft.level);
            eye.setPos(pos().getX() + 0.5 + d.getStepX() * 0.47, pos().getY() + 0.42, pos().getZ() + 0.5 + d.getStepZ() * 0.47);
            eye.setYRot(d.toYRot() + yaw);
            eye.setXRot(pitch);
            eye.setOldPosAndRot();
            if (minecraft.getCameraEntity() != eye) minecraft.setCameraEntity(eye);
        }

        @Override protected void init() { if (eye == null) turn(0); }
        @Override public void tick() { aim(); }
        @Override public void removed() { eye = null; minecraft.setCameraEntity(minecraft.player); }
        @Override public void onClose() { minecraft.setScreen(back); }
        @Override public boolean isPauseScreen() { return false; }
        @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) { }
        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return b.click(e) || super.mouseClicked(e, dbl); }

        @Override
        public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
            yaw = Math.clamp(yaw - (float) dx * 0.4f, -70, 70);
            pitch = Math.clamp(pitch - (float) dy * 0.4f, -25, 65);
            aim();
            return true;
        }

        @Override
        public boolean keyPressed(KeyEvent e) {
            if (e.key() == GLFW.GLFW_KEY_LEFT || e.key() == GLFW.GLFW_KEY_RIGHT) { turn(e.key() == GLFW.GLFW_KEY_LEFT ? -1 : 1); return true; }
            return super.keyPressed(e);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractRenderState(g, mx, my, a);
            b.frameTime();
            if (eye == null) { g.fill(0, 0, width, height, 0xFF0B0D10); g.centeredText(b.font, "NO SIGNAL", width / 2, height / 2 - 4, BAD); }
            else { g.fill(0, 0, width, height, 0x14306048); for (int y = 0; y < height; y += 3) g.fill(0, y, width, y + 1, 0x16000000); }
            for (int i = 0; i < 4; i++) { // coins du viseur
                int x = i % 2 == 0 ? 12 : width - 13, y = i < 2 ? 12 : height - 13, sx = i % 2 == 0 ? 1 : -1, sy = i < 2 ? 1 : -1;
                g.fill(Math.min(x, x + sx * 18), y, Math.max(x, x + sx * 18) + 1, y + 1, 0xC0E0F0E8);
                g.fill(x, Math.min(y, y + sy * 18), x + 1, Math.max(y, y + sy * 18) + 1, 0xC0E0F0E8);
            }
            if (eye != null && b.time % 1 < 0.6) g.fill(20, 21, 26, 27, BAD);
            g.text(b.font, String.format(Locale.ROOT, "CAM %02d", at + 1) + "   " + pos().toShortString(), 31, 20, 0xFFFFFFFF, true);
            long t = minecraft.level.getOverworldClockTime() + 6000;
            String h = String.format(Locale.ROOT, "%02d:%02d", t / 1000 % 24, t % 1000 * 60 / 1000);
            g.text(b.font, h, width - 20 - b.font.width(h), 20, 0xFFFFFFFF, true);
            int y = height - 34;
            Runnable l = cams.size() > 1 ? () -> turn(-1) : null, r = cams.size() > 1 ? () -> turn(1) : null;
            b.button(g, mx, my, width / 2 - 82, y, 24, 16, "<", false, COLD, null, l);
            b.button(g, mx, my, width / 2 - 55, y, 110, 16, "BACK TO CONSOLE", false, COLD, null, this::onClose);
            b.button(g, mx, my, width / 2 + 58, y, 24, 16, ">", false, COLD, null, r);
            small(g, b.font, "Drag to turn the camera", width / 2f - b.font.width("Drag to turn the camera") * 0.4f, y - 11, 0xC0FFFFFF, 0.8f);
        }
    }

    private static boolean watching() { return Minecraft.getInstance().screen instanceof Feed; }
    @SubscribeEvent public static void hand(RenderHandEvent e) { if (watching()) e.setCanceled(true); }
    @SubscribeEvent public static void layer(RenderGuiLayerEvent.Pre e) { if (watching()) e.setCanceled(true); }
}
