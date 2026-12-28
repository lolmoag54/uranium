package net.mcreator.uranium;

import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.IntConsumer;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Difficulte des six boss selon le nombre de joueurs (2026-12-26). Code personnalise verrouille.
 * L'objet d'invocation (ou l'assemblage de Rufus) ouvre un menu ; le choix devient Fight.squad, garde sur le boss par une etiquette.
 * Un boss appele sans menu (/summon) compte les joueurs autour de lui. Ylem garde ses propres reglages.
 * La vie d'une entite est plafonnee a 1024 par le jeu : c'est donc la RESISTANCE qui monte, pas la vie.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumSquad {
    private UraniumSquad() {}

    static final int MAX = 5;
    static final String TAG = "uranium_squad_";
    static final String[] NAMES = {"", "Solo", "Duo", "Trio", "Squad", "Raid"};
    /** Reglages, par taille de groupe : resistance, degats, temps de repos entre deux attaques. */
    static final float[] TOUGH = {1, 1, 2.4f, 4, 5.6f, 7.2f}, HIT = {1, 1, 1.35f, 1.7f, 2, 2.3f}, REST = {1, 1, 0.85f, 0.7f, 0.6f, 0.5f};

    static int clamp(int n) { return Mth.clamp(n, 1, MAX); }

    static void mark(Entity e, int n) { if (n <= 0) return; for (int i = 1; i <= MAX; i++) e.removeTag(TAG + i); e.addTag(TAG + clamp(n)); }
    static int marked(Entity e) { for (int i = 1; i <= MAX; i++) if (e.entityTags().contains(TAG + i)) return i; return 0; }

    // ------------------------------------------------------------------ question et reponse
    private static final Map<ServerPlayer, IntConsumer> WAITING = new WeakHashMap<>();

    /** Ouvre le menu ; then est appele avec 1 a 5 si le joueur valide. Il doit tout reverifier : le joueur a pu bouger ou jeter l'objet. */
    static void ask(ServerPlayer p, String boss, int color, double radius, IntConsumer then) {
        Vec3 c = p.position();
        int n = 0;
        for (ServerPlayer q : p.level().players()) if (q.isAlive() && !q.isSpectator() && q.position().distanceTo(c) <= radius) n++;
        WAITING.put(p, then);
        PacketDistributor.sendToPlayer(p, new Ask(boss, clamp(n), color));
    }

    static void answer(ServerPlayer p, int n) {
        IntConsumer then = WAITING.remove(p);
        if (then != null && n >= 1 && n <= MAX && p.isAlive() && !p.isSpectator()) then.accept(n);
    }

    public record Ask(String boss, int near, int color) implements CustomPacketPayload {
        public static final Type<Ask> TYPE = new Type<>(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "squad_ask"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ask> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Ask::boss, ByteBufCodecs.VAR_INT, Ask::near, ByteBufCodecs.INT, Ask::color, Ask::new);
        @Override public Type<Ask> type() { return TYPE; }
    }

    public record Pick(int n) implements CustomPacketPayload {
        public static final Type<Pick> TYPE = new Type<>(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "squad_pick"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Pick> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Pick::n, Pick::new);
        @Override public Type<Pick> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("squad1");
        r.playToClient(Ask.TYPE, Ask.CODEC, (m, c) -> c.enqueueWork(() -> Client.open(m)));
        r.playToServer(Pick.TYPE, Pick.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p) answer(p, m.n); }));
    }

    // ------------------------------------------------------------------ ecran
    public static final class Client {
        static void open(Ask a) { Minecraft.getInstance().setScreen(new Menu(a)); }

        static final class Menu extends Screen {
            static final int W = 330, H = 178, CARD = 58, TALL = 88, BG = 0xFF14171C, EDGE = 0xFF3A444E, INNER = 0xFF0D1013, GREY = 0xFF9AA3AC, WHITE = 0xFFF1F3F5;
            private final Ask ask;
            private int left, top, chosen;

            Menu(Ask a) { super(Component.literal("Choose the difficulty")); ask = a; chosen = clamp(a.near); }

            @Override protected void init() { left = (width - W) / 2; top = (height - H) / 2; }
            @Override public boolean isPauseScreen() { return false; }
            @Override public void tick() { if (!minecraft.player.isAlive()) onClose(); }

            private int cardX(int n) { return left + 12 + (n - 1) * (CARD + 4); }
            private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
            private static String times(float v) { return "x" + (v == (int) v ? String.valueOf((int) v) : String.valueOf(v)); }

            @Override
            public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
                super.extractRenderState(g, mx, my, partial);
                int hue = 0xFF000000 | ask.color;
                g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF07090B);
                g.fill(left, top, left + W, top + H, BG);
                g.outline(left, top, W, H, EDGE);
                g.fill(left + 1, top + 1, left + W - 1, top + 3, hue);
                g.centeredText(font, ask.boss.toUpperCase(java.util.Locale.ROOT), left + W / 2, top + 10, hue);
                g.centeredText(font, "How many of you are fighting?", left + W / 2, top + 23, WHITE);
                for (int n = 1; n <= MAX; n++) {
                    int x = cardX(n), y = top + 40;
                    boolean on = n == chosen, over = in(mx, my, x, y, CARD, TALL);
                    g.fill(x, y, x + CARD, y + TALL, on ? 0xFF252C34 : over ? 0xFF1D232A : INNER);
                    g.outline(x, y, CARD, TALL, on ? hue : over ? 0xFF6A757F : EDGE);
                    if (on) g.outline(x + 1, y + 1, CARD - 2, TALL - 2, hue);
                    for (int i = 0; i < n; i++) { // une silhouette par joueur
                        int px = x + CARD / 2 - n * 5 + i * 10 + 1, c = on ? hue : GREY;
                        g.fill(px + 2, y + 9, px + 6, y + 13, c);
                        g.fill(px + 1, y + 14, px + 7, y + 22, c);
                    }
                    g.centeredText(font, NAMES[n], x + CARD / 2, y + 28, on ? WHITE : GREY);
                    g.centeredText(font, n == MAX ? n + "+ players" : n == 1 ? "1 player" : n + " players", x + CARD / 2, y + 39, GREY);
                    g.text(font, "Life", x + 5, y + 56, GREY);
                    g.text(font, times(TOUGH[n]), x + CARD - 5 - font.width(times(TOUGH[n])), y + 56, WHITE);
                    g.text(font, "Dmg", x + 5, y + 69, GREY);
                    g.text(font, times(HIT[n]), x + CARD - 5 - font.width(times(HIT[n])), y + 69, WHITE);
                }
                g.centeredText(font, (ask.near >= MAX ? MAX + "+ players" : ask.near == 1 ? "1 player" : ask.near + " players") + " in the circle", left + W / 2, top + 133, chosen < ask.near ? 0xFFE0A03A : GREY);
                button(g, "Fight", left + W / 2 - 84, hue, mx, my);
                button(g, "Not now", left + W / 2 + 4, EDGE, mx, my);
            }

            private void button(GuiGraphicsExtractor g, String s, int x, int edge, int mx, int my) {
                int y = top + H - 28;
                g.fill(x, y, x + 80, y + 18, in(mx, my, x, y, 80, 18) ? 0xFF303943 : 0xFF20272E);
                g.outline(x, y, 80, 18, edge);
                g.centeredText(font, s, x + 40, y + 5, WHITE);
            }

            private void choose(int n) { chosen = clamp(n); minecraft.player.playSound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.25f, 0.8f + chosen * 0.1f); }
            private void fight() { ClientPacketDistributor.sendToServer(new Pick(chosen)); onClose(); }

            @Override
            public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
                double mx = e.x(), my = e.y();
                if (e.button() == 0) {
                    for (int n = 1; n <= MAX; n++) if (in(mx, my, cardX(n), top + 40, CARD, TALL)) { choose(n); if (twice) fight(); return true; }
                    if (in(mx, my, left + W / 2 - 84, top + H - 28, 80, 18)) { fight(); return true; }
                    if (in(mx, my, left + W / 2 + 4, top + H - 28, 80, 18)) { onClose(); return true; }
                }
                return super.mouseClicked(e, twice);
            }

            @Override
            public boolean keyPressed(KeyEvent e) {
                int n = UraniumKeys.digit(e); // memes chiffres que la barre d'objets
                if (n >= 1 && n <= MAX) { choose(n); return true; }
                if (UraniumKeys.M_LEFT.hit(e) || UraniumKeys.M_RIGHT.hit(e)) { choose(chosen + (UraniumKeys.M_RIGHT.hit(e) ? 1 : -1)); return true; }
                if (UraniumKeys.M_OK.hit(e) || e.key() == 335 && UraniumKeys.M_OK.isDefault()) { fight(); return true; } // Entree, et celle du pave numerique
                if (UraniumKeys.closes(e)) { onClose(); return true; }
                return super.keyPressed(e);
            }
        }
    }

    /** Rappel au debut du combat. */
    static void announce(UraniumBosses.Fight f) {
        for (ServerPlayer p : f.l.players()) if (p.distanceToSqr(f.b) < 90 * 90) p.sendOverlayMessage(Component.literal("Difficulty: " + NAMES[f.squad]).withStyle(ChatFormatting.GRAY));
    }
}
