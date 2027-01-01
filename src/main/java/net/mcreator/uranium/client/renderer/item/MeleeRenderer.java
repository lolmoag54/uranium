package net.mcreator.uranium.client.renderer.item;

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

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.mcreator.uranium.UraniumCasting;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;

/**
 * Armes de melee en volume. Code personnalise verrouille.
 *
 * Maillages : gun_meshes/melee.mesh, objets « <metal>_<type> » et « <metal>_<type>_glow », ecrits par tools/atelier/arsenal.js (dessin dans melee_fines.js). L'arme suit la diagonale de l'ancienne image : les poses « display » des modeles arsenal_<type> servent telles quelles.
 * Boucliers : meme fichier, « upright » dans items/<bouclier>.json, visibles en volume partout.
 * Pour les armes, dans l'inventaire, c'est l'icone qui s'affiche (items/<arme>.json).
 */
@EventBusSubscriber(Dist.CLIENT)
public final class MeleeRenderer implements SpecialModelRenderer<Integer> {
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("uranium", "textures/entities/melee_fines.png");
	/** Par qualite de coulee (UraniumCasting) : rien, fissuree, normale, maitresse. Images : tools/atelier/trempe.js. */
	private static final Identifier[] CAST = {TEXTURE, Identifier.fromNamespaceAndPath("uranium", "textures/entities/melee_fines_cracked.png"), TEXTURE, Identifier.fromNamespaceAndPath("uranium", "textures/entities/melee_fines_masterwork.png")};
	private static final int FULL_BRIGHT = 0xF000F0;

	private final String mesh;
	/** Boucliers : poses debout, autour de l'origine. Les armes, elles, suivent la diagonale de l'icone. */
	private final boolean upright;
	/** Lu au premier affichage, commun a toutes les armes ; vide quand le jeu recharge ses ressources (bake). */
	private static Map<String, float[]> parts;

	private MeleeRenderer(String mesh, boolean upright) {
		this.mesh = mesh;
		this.upright = upright;
	}

	@SubscribeEvent
	public static void register(RegisterSpecialModelRendererEvent event) {
		event.register(Identifier.fromNamespaceAndPath("uranium", "melee"), Unbaked.MAP_CODEC);
	}

	@Override
	public Integer extractArgument(ItemStack stack) {
		return UraniumCasting.quality(stack);
	}

	@Override
	public void submit(Integer quality, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean glint, int outline) {
		if (parts == null) {
			Map<String, float[]> all = new java.util.HashMap<>(MeshFile.read("gun_meshes/melee"));
			all.putAll(MeshFile.read("gun_meshes/tools")); // tools/atelier/outils_fins.js
			parts = all;
		}
		poseStack.pushPose();
		if (!upright) {
			poseStack.translate(0.125f, 0.125f, 0.5f);
			poseStack.mulPose(Axis.ZP.rotationDegrees(-45));
		}
		MeshFile.draw(parts.get(mesh), RenderTypes.entityCutout(CAST[quality & 3]), poseStack, collector, light, overlay, -1);
		MeshFile.draw(parts.get(mesh + "_glow"), RenderTypes.entityTranslucentEmissive(TEXTURE), poseStack, collector, FULL_BRIGHT, overlay, quality == 1 ? 0xFF6A5A50 : -1); // fissuree : la lueur s'eteint
		if (glint)
			MeshFile.draw(parts.get(mesh), RenderTypes.entityGlint(), poseStack, collector, light, overlay, -1);
		poseStack.popPose();
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		for (int i = 0; i < 8; i++)
			if (upright)
				output.accept(new Vector3f((i & 1) - 0.5f, (i >> 1 & 1) * 2 - 1, (i >> 2 & 1) == 0 ? -0.25f : 0.2f));
			else
				output.accept(new Vector3f(i & 1, i >> 1 & 1, (i >> 2 & 1) == 0 ? 0.4f : 0.6f));
	}

	public record Unbaked(String mesh, boolean upright) implements SpecialModelRenderer.Unbaked<Integer> {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.STRING.fieldOf("mesh").forGetter(Unbaked::mesh), Codec.BOOL.optionalFieldOf("upright", false).forGetter(Unbaked::upright)).apply(i, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public MeleeRenderer bake(SpecialModelRenderer.BakingContext context) {
			parts = null;
			return new MeleeRenderer(mesh, upright);
		}
	}
}
