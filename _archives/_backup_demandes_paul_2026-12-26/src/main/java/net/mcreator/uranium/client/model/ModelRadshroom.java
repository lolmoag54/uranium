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
public class ModelRadshroom extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_radshroom"), "main");
	public final ModelPart shroom;
	public final ModelPart stem;
	public final ModelPart mouth;
	public final ModelPart cap;
	public final ModelPart drip0;
	public final ModelPart drip1;
	public final ModelPart drip2;
	public final ModelPart drip3;
	public final ModelPart baby;
	public final ModelPart baby2;
	public final ModelPart arm_r;
	public final ModelPart arm_l;
	public final ModelPart leg_r;
	public final ModelPart leg_l;

	public ModelRadshroom(ModelPart root) {
		super(root);
		this.shroom = root.getChild("shroom");
		this.stem = this.shroom.getChild("stem");
		this.mouth = this.stem.getChild("mouth");
		this.cap = this.stem.getChild("cap");
		this.drip0 = this.cap.getChild("drip0");
		this.drip1 = this.cap.getChild("drip1");
		this.drip2 = this.cap.getChild("drip2");
		this.drip3 = this.cap.getChild("drip3");
		this.baby = this.cap.getChild("baby");
		this.baby2 = this.stem.getChild("baby2");
		this.arm_r = this.stem.getChild("arm_r");
		this.arm_l = this.stem.getChild("arm_l");
		this.leg_r = this.shroom.getChild("leg_r");
		this.leg_l = this.shroom.getChild("leg_l");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition shroom = partdefinition.addOrReplaceChild("shroom", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition stem = shroom.addOrReplaceChild("stem",
				CubeListBuilder.create().texOffs(0, 42).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(70, 58).addBox(-3.5F, -9.0F, -3.5F, 7.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(92, 42)
						.addBox(-4.5F, -2.4F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(-0.05F)).texOffs(0, 58).addBox(-4.5F, -9.4F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.1F)).texOffs(32, 75)
						.addBox(-2.5F, -5.4F, -4.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(54, 75).addBox(-3.4F, -3.6F, -4.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(36, 75)
						.addBox(1.5F, -5.4F, -4.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(58, 75).addBox(2.4F, -3.6F, -4.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, -3.0F, 0.0F));
		PartDefinition mouth = stem.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(48, 75).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)), PartPose.offset(0.0F, -3.2F, -4.1F));
		PartDefinition cap = stem.addOrReplaceChild("cap",
				CubeListBuilder.create().texOffs(0, 22).addBox(-9.0F, -4.0F, -8.0F, 18.0F, 4.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-8.0F, -4.0F, -9.0F, 16.0F, 4.0F, 18.0F, new CubeDeformation(0.06F)).texOffs(68, 22)
						.addBox(-7.0F, -7.0F, -7.0F, 14.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(36, 58).addBox(-4.0F, -9.0F, -5.0F, 8.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(32, 42)
						.addBox(-8.0F, -0.4F, -7.0F, 16.0F, 1.0F, 14.0F, new CubeDeformation(0.12F)).texOffs(68, 0).addBox(-7.0F, -0.4F, -8.0F, 14.0F, 1.0F, 16.0F, new CubeDeformation(-0.06F)).texOffs(76, 69)
						.addBox(-5.0F, -7.5F, -6.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(8, 75).addBox(3.0F, -7.4F, -7.6F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(88, 69)
						.addBox(5.0F, -7.4F, 2.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(16, 75).addBox(-6.6F, -7.4F, 3.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(100, 69)
						.addBox(-1.5F, -9.6F, -3.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.0873F, 0.0F, 0.0F));
		PartDefinition drip0 = cap.addOrReplaceChild("drip0", CubeListBuilder.create().texOffs(40, 75).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(-7.22F, 0.4F, -7.22F));
		PartDefinition drip1 = cap.addOrReplaceChild("drip1", CubeListBuilder.create().texOffs(124, 22).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(6.65F, 0.4F, -6.65F));
		PartDefinition drip2 = cap.addOrReplaceChild("drip2", CubeListBuilder.create().texOffs(44, 75).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(7.6F, 0.4F, 2.85F));
		PartDefinition drip3 = cap.addOrReplaceChild("drip3", CubeListBuilder.create().texOffs(0, 75).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offset(-7.6F, 0.4F, 3.8F));
		PartDefinition baby = cap.addOrReplaceChild("baby", CubeListBuilder.create().texOffs(68, 69).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(98, 58)
				.addBox(-2.0F, -5.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(24, 75).addBox(-1.0F, -5.6F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.6F, -7.0F, -3.0F, 0.1047F, 0.0F, 0.2443F));
		PartDefinition baby2 = stem.addOrReplaceChild("baby2",
				CubeListBuilder.create().texOffs(4, 75).addBox(-1.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(56, 69).addBox(-2.5F, -4.6F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.0F, -1.0F, 2.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition arm_r = stem.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(12, 69).addBox(-1.4F, -0.4F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(112, 69).addBox(-1.4F, 3.0F, -1.2F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-4.0F, -5.0F, -1.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition arm_l = stem.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(20, 69).addBox(-0.6F, -0.4F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(120, 69).addBox(-0.6F, 3.0F, -1.2F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(4.0F, -5.0F, -1.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition leg_r = shroom.addOrReplaceChild("leg_r",
				CubeListBuilder.create().texOffs(114, 58).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(28, 69).addBox(-1.5F, 2.4F, -2.6F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.16F)),
				PartPose.offset(-2.2F, -3.4F, 0.0F));
		PartDefinition leg_l = shroom.addOrReplaceChild("leg_l",
				CubeListBuilder.create().texOffs(0, 69).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(42, 69).addBox(-1.5F, 2.4F, -2.6F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.16F)),
				PartPose.offset(2.2F, -3.4F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 160);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.stem.yRot += netHeadYaw * 0.00436F;
		this.stem.xRot += headPitch * 0.00436F;
	}

}