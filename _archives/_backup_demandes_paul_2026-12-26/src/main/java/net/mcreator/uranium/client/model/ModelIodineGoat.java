package net.mcreator.uranium.client.model;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.EntityModel;

// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
public class ModelIodineGoat extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_iodine_goat"), "main");
	public final ModelPart goat;
	public final ModelPart body;
	public final ModelPart neck;
	public final ModelPart head;
	public final ModelPart horn0r;
	public final ModelPart horn1r;
	public final ModelPart horn2r;
	public final ModelPart horn3r;
	public final ModelPart horn0l;
	public final ModelPart horn1l;
	public final ModelPart horn2l;
	public final ModelPart horn3l;
	public final ModelPart fr;
	public final ModelPart fr2;
	public final ModelPart fr3;
	public final ModelPart fl;
	public final ModelPart fl2;
	public final ModelPart fl3;
	public final ModelPart br;
	public final ModelPart br2;
	public final ModelPart br3;
	public final ModelPart bl;
	public final ModelPart bl2;
	public final ModelPart bl3;

	public ModelIodineGoat(ModelPart root) {
		super(root);
		this.goat = root.getChild("goat");
		this.body = this.goat.getChild("body");
		this.neck = this.body.getChild("neck");
		this.head = this.neck.getChild("head");
		this.horn0r = this.head.getChild("horn0r");
		this.horn1r = this.horn0r.getChild("horn1r");
		this.horn2r = this.horn1r.getChild("horn2r");
		this.horn3r = this.horn2r.getChild("horn3r");
		this.horn0l = this.head.getChild("horn0l");
		this.horn1l = this.horn0l.getChild("horn1l");
		this.horn2l = this.horn1l.getChild("horn2l");
		this.horn3l = this.horn2l.getChild("horn3l");
		this.fr = this.goat.getChild("fr");
		this.fr2 = this.fr.getChild("fr2");
		this.fr3 = this.fr2.getChild("fr3");
		this.fl = this.goat.getChild("fl");
		this.fl2 = this.fl.getChild("fl2");
		this.fl3 = this.fl2.getChild("fl3");
		this.br = this.goat.getChild("br");
		this.br2 = this.br.getChild("br2");
		this.br3 = this.br2.getChild("br3");
		this.bl = this.goat.getChild("bl");
		this.bl2 = this.bl.getChild("bl2");
		this.bl3 = this.bl2.getChild("bl3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition goat = partdefinition.addOrReplaceChild("goat", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = goat.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -5.0F, -7.0F, 8.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(32, 0).addBox(-3.5F, -4.4F, 0.6F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(84, 17)
						.addBox(-2.0F, 2.6F, 3.0F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(122, 29).addBox(-1.6F, 5.0F, 3.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 35)
						.addBox(0.6F, 5.0F, 3.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -13.0F, 0.0F));
		PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(72, 29).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -4.0F, 7.0F, 0.5236F, 0.0F, 0.0F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(60, 0).addBox(-2.0F, -3.0F, -6.0F, 4.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, -6.0F, -0.6283F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(14, 17).addBox(-2.5F, -3.0F, -4.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(36, 17).addBox(-2.0F, -1.4F, -7.6F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(114, 29)
						.addBox(-1.5F, -1.8F, -8.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 17).addBox(-1.0F, 2.0F, -5.4F, 2.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(102, 29)
						.addBox(-2.9F, -1.4F, -3.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(108, 29).addBox(1.9F, -1.4F, -3.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -5.4F, 0.8029F, 0.0F, 0.0F));
		PartDefinition head_r2 = head.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(82, 29).addBox(-2.5F, 0.0F, 0.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(-2.4F, -2.0F, 0.0F, 0.0F, 0.0F, -0.384F));
		PartDefinition head_r3 = head.addOrReplaceChild("head_r3", CubeListBuilder.create().texOffs(92, 29).addBox(-0.5F, 0.0F, 0.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(2.4F, -2.0F, 0.0F, 0.0F, 0.0F, 0.384F));
		PartDefinition horn0r = head.addOrReplaceChild("horn0r", CubeListBuilder.create().texOffs(98, 17).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.6F, -2.6F, -1.0F, 0.4189F, -0.1745F, -0.1745F));
		PartDefinition horn1r = horn0r.addOrReplaceChild("horn1r", CubeListBuilder.create().texOffs(106, 17).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.5934F, 0.0F, -0.1047F));
		PartDefinition horn2r = horn1r.addOrReplaceChild("horn2r", CubeListBuilder.create().texOffs(56, 29).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.5934F, 0.0F, -0.1047F));
		PartDefinition horn3r = horn2r.addOrReplaceChild("horn3r", CubeListBuilder.create().texOffs(60, 29).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.4538F, 0.0F, -0.1047F));
		PartDefinition horn0l = head.addOrReplaceChild("horn0l", CubeListBuilder.create().texOffs(114, 17).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.6F, -2.6F, -1.0F, 0.4189F, 0.1745F, 0.1745F));
		PartDefinition horn1l = horn0l.addOrReplaceChild("horn1l", CubeListBuilder.create().texOffs(0, 29).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.5934F, 0.0F, 0.1047F));
		PartDefinition horn2l = horn1l.addOrReplaceChild("horn2l", CubeListBuilder.create().texOffs(64, 29).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.5934F, 0.0F, 0.1047F));
		PartDefinition horn3l = horn2l.addOrReplaceChild("horn3l", CubeListBuilder.create().texOffs(68, 29).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.6F, 0.0F, -0.4538F, 0.0F, 0.1047F));
		PartDefinition fr = goat.addOrReplaceChild("fr", CubeListBuilder.create().texOffs(84, 0).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.6F, -10.6F, -4.6F, 0.2838F, 0.0F, 0.0F));
		PartDefinition fr2 = fr.addOrReplaceChild("fr2", CubeListBuilder.create().texOffs(52, 17).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.5676F, 0.0F, 0.0F));
		PartDefinition fr3 = fr2.addOrReplaceChild("fr3", CubeListBuilder.create().texOffs(8, 29).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.2838F, 0.0F, 0.0F));
		PartDefinition fl = goat.addOrReplaceChild("fl", CubeListBuilder.create().texOffs(98, 0).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.6F, -10.6F, -4.6F, 0.2838F, 0.0F, 0.0F));
		PartDefinition fl2 = fl.addOrReplaceChild("fl2", CubeListBuilder.create().texOffs(60, 17).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.5676F, 0.0F, 0.0F));
		PartDefinition fl3 = fl2.addOrReplaceChild("fl3", CubeListBuilder.create().texOffs(20, 29).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.2838F, 0.0F, 0.0F));
		PartDefinition br = goat.addOrReplaceChild("br", CubeListBuilder.create().texOffs(112, 0).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.6F, -10.6F, 5.4F, -0.2838F, 0.0F, 0.0F));
		PartDefinition br2 = br.addOrReplaceChild("br2", CubeListBuilder.create().texOffs(68, 17).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.5676F, 0.0F, 0.0F));
		PartDefinition br3 = br2.addOrReplaceChild("br3", CubeListBuilder.create().texOffs(32, 29).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.2838F, 0.0F, 0.0F));
		PartDefinition bl = goat.addOrReplaceChild("bl", CubeListBuilder.create().texOffs(0, 17).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.6F, -10.6F, 5.4F, -0.2838F, 0.0F, 0.0F));
		PartDefinition bl2 = bl.addOrReplaceChild("bl2", CubeListBuilder.create().texOffs(76, 17).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 0.5676F, 0.0F, 0.0F));
		PartDefinition bl3 = bl2.addOrReplaceChild("bl3", CubeListBuilder.create().texOffs(44, 29).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.2838F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.neck.yRot += netHeadYaw * 0.00524F;
		this.neck.xRot += headPitch * 0.00524F;
		this.head.yRot += netHeadYaw * 0.00524F;
		this.head.xRot += headPitch * 0.00524F;
	}

}