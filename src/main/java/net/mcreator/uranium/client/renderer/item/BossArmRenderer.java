package net.mcreator.uranium.client.renderer.item;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.joml.Vector3f;
import org.joml.Vector3fc;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.mcreator.uranium.client.MeshFile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.ItemStack;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;

/**
 * Les dix armes de boss : en volume, avec leurs pieces mobiles. Code personnalise verrouille.
 *
 * Maillages : gun_meshes/boss_arms.mesh, objets « <arme> », « <arme>.<piece> » et leurs « _glow », ecrits par tools/atelier/boss_armes.js. Meme repere que MeleeRenderer : l'arme suit la diagonale de l'icone.
 * Mouvements : « parts » dans items/<arme>.json (axe u : le long de l'arme, v : en travers, x : epaisseur ; angles en degres, longueurs en trente-deuxiemes de bloc, rate en radians par seconde).
 * La lueur sert de jauge : eteinte apres la competence, elle remonte de la poignee a la pointe pendant la recharge.
 */
@EventBusSubscriber(Dist.CLIENT)
public final class BossArmRenderer implements SpecialModelRenderer<Float> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("uranium", "textures/entities/boss_arms.png");
	private static final int FULL_BRIGHT = 0xF000F0;

	private final String mesh;
	private final List<Part> parts;
	/** Lu au premier affichage, commun aux dix armes ; vide quand le jeu recharge ses ressources (bake). */
	private static Map<String, float[]> meshes;

	private BossArmRenderer(String mesh, List<Part> parts) {
		this.mesh = mesh;
		this.parts = parts;
	}

	@SubscribeEvent
	public static void register(RegisterSpecialModelRendererEvent event) {
		event.register(Identifier.fromNamespaceAndPath("uranium", "boss_arm"), Unbaked.MAP_CODEC);
	}

	/** Part de la recharge deja faite, de 0 a 1. shortcut: celle du joueur local, meme pour l'arme tenue par un autre ; a revoir si le jeu envoie un jour les recharges de tous. */
	@Override
	public Float extractArgument(ItemStack stack) {
		Minecraft mc = Minecraft.getInstance();
		return mc.player == null ? 1f : 1 - mc.player.getCooldowns().getCooldownPercent(stack, mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
	}

	@Override
	public void submit(Float ready, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean glint, int outline) {
		if (meshes == null)
			meshes = MeshFile.read("gun_meshes/boss_arms");
		float full = ready == null ? 1 : ready;
		double t = Util.getMillis() / 1000.0;
		poseStack.pushPose();
		poseStack.translate(0.125f, 0.125f, 0.5f);
		poseStack.mulPose(Axis.ZP.rotationDegrees(-45));
		draw(mesh, full, t, 1, poseStack, collector, light, overlay, glint);
		for (Part p : parts) {
			if (!p.flick.isEmpty() && (full < 1 || (int) (t * 16) % p.flick.get(0) != p.flick.get(1)))
				continue; // etincelles : une image de temps en temps, jamais pendant la recharge
			poseStack.pushPose();
			p.move(poseStack, t);
			draw(mesh + "." + p.id, p.at.y() / 1.3f < full ? 1 : 0, t + p.phase, p.alpha, poseStack, collector, light, overlay, glint);
			poseStack.popPose();
		}
		poseStack.popPose();
	}

	private static void draw(String name, float full, double t, float alpha, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean glint) {
		float[] solid = meshes.get(name), glow = meshes.get(name + "_glow");
		MeshFile.draw(solid, RenderTypes.entityCutout(TEXTURE), poseStack, collector, light, overlay, -1);
		if (full < 1)
			MeshFile.draw(glow, RenderTypes.entityTranslucentEmissive(TEXTURE), poseStack, collector, light, overlay, 0xFF4A4A52);
		int k = (int) (255 * (0.87 + 0.13 * Math.sin(t * 3.1)));
		MeshFile.draw(glow, full, RenderTypes.entityTranslucentEmissive(TEXTURE), poseStack, collector, FULL_BRIGHT, overlay, (int) (255 * alpha) << 24 | k << 16 | k << 8 | k);
		if (glint)
			MeshFile.draw(solid, RenderTypes.entityGlint(), poseStack, collector, light, overlay, -1);
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		for (int i = 0; i < 8; i++)
			output.accept(new Vector3f(i & 1, i >> 1 & 1, (i >> 2 & 1) == 0 ? 0.35f : 0.65f));
	}

	/** Une piece mobile : elle tourne sans fin (spin), balance (swing), glisse (bob) ou avance d'un cran par seconde (tick). */
	private record Part(String id, Vector3fc at, String axis, float spin, float swing, float bob, float rate, float phase, float tick, List<Integer> flick, float alpha) {
		static final Codec<Part> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("id").forGetter(Part::id), ExtraCodecs.VECTOR3F.fieldOf("at").forGetter(Part::at), Codec.STRING.fieldOf("axis").forGetter(Part::axis),
				Codec.FLOAT.optionalFieldOf("spin", 0f).forGetter(Part::spin), Codec.FLOAT.optionalFieldOf("swing", 0f).forGetter(Part::swing), Codec.FLOAT.optionalFieldOf("bob", 0f).forGetter(Part::bob), Codec.FLOAT.optionalFieldOf("rate", 0f).forGetter(Part::rate),
				Codec.FLOAT.optionalFieldOf("phase", 0f).forGetter(Part::phase), Codec.FLOAT.optionalFieldOf("tick", 0f).forGetter(Part::tick), Codec.INT.listOf().optionalFieldOf("flick", List.of()).forGetter(Part::flick), Codec.FLOAT.optionalFieldOf("alpha", 1f).forGetter(Part::alpha)).apply(i, Part::new));

		void move(PoseStack poseStack, double t) {
			double wave = Math.sin(t * rate + phase), step = Math.floor(t) + Mth.clamp((t - Math.floor(t)) * 7, 0, 1); // l'aiguille saute, puis attend
			float slide = (float) (bob * wave / 32), angle = (float) ((spin * t + swing * wave + tick * step) % 360);
			poseStack.translate(at.x() - (axis.equals("v") ? slide : 0), at.y() + (axis.equals("v") ? 0 : slide), at.z());
			if (angle != 0)
				poseStack.mulPose((axis.equals("u") ? Axis.YP : axis.equals("v") ? Axis.XP : Axis.ZP).rotationDegrees(angle));
		}
	}

	public record Unbaked(String mesh, List<Part> parts) implements SpecialModelRenderer.Unbaked<Float> {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.STRING.fieldOf("mesh").forGetter(Unbaked::mesh), Part.CODEC.listOf().optionalFieldOf("parts", List.of()).forGetter(Unbaked::parts)).apply(i, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public BossArmRenderer bake(SpecialModelRenderer.BakingContext context) {
			meshes = null;
			return new BossArmRenderer(mesh, parts);
		}
	}
}
