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
public class Modelglock17 extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "modelglock_17"), "main");
	public final ModelPart glock17;
	public final ModelPart frame;
	public final ModelPart slide;
	public final ModelPart barrel;
	public final ModelPart trigger;
	public final ModelPart magazine;
	public final ModelPart arm_right;
	public final ModelPart arm_left;

	public Modelglock17(ModelPart root) {
		super(root);
		this.glock17 = root.getChild("glock17");
		this.frame = this.glock17.getChild("frame");
		this.slide = this.glock17.getChild("slide");
		this.barrel = this.glock17.getChild("barrel");
		this.trigger = this.glock17.getChild("trigger");
		this.magazine = this.glock17.getChild("magazine");
		this.arm_right = this.glock17.getChild("arm_right");
		this.arm_left = this.glock17.getChild("arm_left");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition glock17 = partdefinition.addOrReplaceChild("glock17", CubeListBuilder.create(), PartPose.offset(0.0F, 28.0F, 5.0F));
		PartDefinition frame = glock17.addOrReplaceChild("frame",
				CubeListBuilder.create().texOffs(84, 0).addBox(-1.25F, 0.03F, -10.6F, 2.5F, 1.02F, 18.7F, new CubeDeformation(0.0F)).texOffs(47, 66).addBox(-1.2F, 0.12F, 8.1F, 2.4F, 0.68F, 0.4F, new CubeDeformation(0.0F)).texOffs(62, 22)
						.addBox(-1.2F, 1.05F, -5.0F, 2.4F, 0.75F, 12.0F, new CubeDeformation(0.0F)).texOffs(37, 51).addBox(-0.9F, 1.05F, -10.4F, 1.8F, 0.35F, 5.4F, new CubeDeformation(0.0F)).texOffs(56, 60)
						.addBox(-1.1F, 1.4F, -10.4F, 2.2F, 0.45F, 2.65F, new CubeDeformation(0.0F)).texOffs(93, 60).addBox(-1.1F, 1.4F, -7.2F, 2.2F, 0.45F, 2.3F, new CubeDeformation(0.0F)).texOffs(123, 51)
						.addBox(-0.5F, 1.8F, -5.3F, 1.0F, 2.4F, 0.5F, new CubeDeformation(0.0F)).texOffs(60, 39).addBox(-0.5F, 4.2F, -4.9F, 1.0F, 0.45F, 7.8F, new CubeDeformation(0.0F)).texOffs(85, 60)
						.addBox(1.24F, 0.2F, 0.2F, 0.18F, 0.35F, 3.2F, new CubeDeformation(0.0F)).texOffs(38, 66).addBox(-1.34F, 0.45F, -3.6F, 2.68F, 0.33F, 0.9F, new CubeDeformation(0.0F)).texOffs(75, 66)
						.addBox(1.3F, 2.9F, 2.5F, 0.35F, 0.5F, 0.7F, new CubeDeformation(0.0F)).texOffs(86, 66).addBox(-1.28F, 1.17F, -0.73F, 2.56F, 0.26F, 0.26F, new CubeDeformation(0.0F)).texOffs(93, 66)
						.addBox(-1.28F, 0.67F, 1.07F, 2.56F, 0.26F, 0.26F, new CubeDeformation(0.0F)).texOffs(100, 66).addBox(-1.28F, 0.67F, 5.87F, 2.56F, 0.26F, 0.26F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -4.0F, -5.0F));
		PartDefinition backstrap_r1 = frame.addOrReplaceChild("backstrap_r1",
				CubeListBuilder.create().texOffs(50, 60).addBox(-1.0F, 3.2F, 2.35F, 2.0F, 3.8F, 0.25F, new CubeDeformation(0.0F)).texOffs(53, 51).addBox(-1.2F, -0.5F, -1.95F, 2.4F, 1.2F, 3.9F, new CubeDeformation(0.0F)).texOffs(104, 39)
						.addBox(-1.2F, 0.0F, 1.95F, 2.4F, 8.4F, 0.4F, new CubeDeformation(0.0F)).texOffs(97, 39).addBox(-1.2F, -0.2F, -2.35F, 2.4F, 8.6F, 0.4F, new CubeDeformation(0.0F)).texOffs(115, 22)
						.addBox(-1.5F, 0.7F, -1.95F, 0.35F, 7.7F, 3.9F, new CubeDeformation(0.0F)).texOffs(105, 22).addBox(1.15F, 0.7F, -1.95F, 0.35F, 7.7F, 3.9F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 2.0F, 4.0F, 0.3665F, 0.0F, 0.0F));
		PartDefinition slide = glock17.addOrReplaceChild("slide",
				CubeListBuilder.create().texOffs(0, 39).addBox(0.8F, -2.3F, -11.0F, 0.5F, 2.3F, 8.1F, new CubeDeformation(0.0F)).texOffs(19, 39).addBox(-1.3F, -2.3F, -11.0F, 0.5F, 2.3F, 8.1F, new CubeDeformation(0.0F)).texOffs(38, 39)
						.addBox(-1.0F, -2.6F, -11.0F, 2.0F, 0.3F, 8.1F, new CubeDeformation(0.0F)).texOffs(125, 22).addBox(-0.8F, -2.3F, -10.95F, 0.14F, 1.5F, 0.55F, new CubeDeformation(0.0F)).texOffs(35, 66)
						.addBox(0.66F, -2.3F, -10.95F, 0.14F, 1.5F, 0.55F, new CubeDeformation(0.0F)).texOffs(59, 66).addBox(-0.8F, -0.8F, -10.95F, 0.48F, 0.8F, 0.55F, new CubeDeformation(0.0F)).texOffs(63, 66)
						.addBox(0.32F, -0.8F, -10.95F, 0.48F, 0.8F, 0.55F, new CubeDeformation(0.0F)).texOffs(113, 66).addBox(-0.32F, -1.0F, -10.9F, 0.64F, 0.22F, 0.5F, new CubeDeformation(0.0F)).texOffs(102, 51)
						.addBox(0.8F, -2.3F, -2.9F, 0.5F, 2.3F, 3.3F, new CubeDeformation(0.0F)).texOffs(67, 60).addBox(0.76F, -2.6F, -2.9F, 0.24F, 0.3F, 3.3F, new CubeDeformation(0.0F)).texOffs(32, 60)
						.addBox(-1.3F, -1.25F, -2.9F, 0.45F, 1.25F, 3.3F, new CubeDeformation(0.0F)).texOffs(111, 39).addBox(-1.3F, -2.3F, 0.4F, 2.6F, 2.3F, 4.0F, new CubeDeformation(0.0F)).texOffs(67, 51)
						.addBox(-1.18F, -2.3F, 4.4F, 2.36F, 2.3F, 2.9F, new CubeDeformation(0.0F)).texOffs(103, 60).addBox(-1.3F, -2.3F, 4.6F, 2.6F, 2.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(110, 60)
						.addBox(-1.3F, -2.3F, 5.0F, 2.6F, 2.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(117, 60).addBox(-1.3F, -2.3F, 5.4F, 2.6F, 2.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(0, 66)
						.addBox(-1.3F, -2.3F, 5.8F, 2.6F, 2.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(7, 66).addBox(-1.3F, -2.3F, 6.2F, 2.6F, 2.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(14, 66)
						.addBox(-1.3F, -2.3F, 6.6F, 2.6F, 2.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(21, 66).addBox(-1.3F, -2.3F, 7.0F, 2.6F, 2.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(28, 66)
						.addBox(-1.3F, -2.3F, 7.3F, 2.6F, 2.3F, 0.3F, new CubeDeformation(0.0F)).texOffs(0, 51).addBox(-1.0F, -2.6F, 0.4F, 2.0F, 0.3F, 7.2F, new CubeDeformation(0.0F)).texOffs(54, 66)
						.addBox(-1.36F, -1.6F, 0.45F, 0.16F, 0.3F, 1.65F, new CubeDeformation(0.0F)).texOffs(83, 66).addBox(-0.2F, -3.05F, -10.2F, 0.4F, 0.45F, 0.6F, new CubeDeformation(0.0F)).texOffs(117, 66)
						.addBox(-0.1F, -2.94F, -9.62F, 0.2F, 0.2F, 0.05F, new CubeDeformation(0.0F)).texOffs(107, 66).addBox(-0.9F, -2.78F, 6.3F, 1.8F, 0.18F, 0.7F, new CubeDeformation(0.0F)).texOffs(67, 66)
						.addBox(-0.9F, -3.1F, 6.3F, 0.66F, 0.32F, 0.7F, new CubeDeformation(0.0F)).texOffs(71, 66).addBox(0.24F, -3.1F, 6.3F, 0.66F, 0.32F, 0.7F, new CubeDeformation(0.0F)).texOffs(119, 66)
						.addBox(-0.6F, -3.0F, 6.98F, 0.2F, 0.2F, 0.05F, new CubeDeformation(0.0F)).texOffs(121, 66).addBox(0.4F, -3.0F, 6.98F, 0.2F, 0.2F, 0.05F, new CubeDeformation(0.0F)).texOffs(79, 39)
						.addBox(-0.28F, -0.74F, -10.85F, 0.56F, 0.56F, 7.85F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -4.0F, -5.0F));
		PartDefinition barrel = glock17.addOrReplaceChild("barrel",
				CubeListBuilder.create().texOffs(111, 51).addBox(-0.65F, -0.64F, -0.45F, 1.3F, 0.29F, 4.15F, new CubeDeformation(0.0F)).texOffs(0, 60).addBox(-0.65F, 0.35F, -0.45F, 1.3F, 0.29F, 4.15F, new CubeDeformation(0.0F)).texOffs(12, 60)
						.addBox(-0.65F, -0.35F, -0.45F, 0.3F, 0.7F, 4.15F, new CubeDeformation(0.0F)).texOffs(22, 60).addBox(0.35F, -0.35F, -0.45F, 0.3F, 0.7F, 4.15F, new CubeDeformation(0.0F)).texOffs(76, 60)
						.addBox(-0.35F, -0.35F, 0.5F, 0.7F, 0.7F, 3.2F, new CubeDeformation(0.0F)).texOffs(79, 51).addBox(-0.65F, -0.64F, 3.7F, 1.3F, 1.28F, 4.12F, new CubeDeformation(0.0F)).texOffs(91, 51)
						.addBox(-0.98F, -0.92F, 7.82F, 1.72F, 2.07F, 3.25F, new CubeDeformation(0.0F)).texOffs(41, 60).addBox(-1.27F, -0.63F, 7.82F, 0.29F, 1.0F, 3.25F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -5.65F, -15.7F));
		PartDefinition trigger = glock17.addOrReplaceChild("trigger",
				CubeListBuilder.create().texOffs(124, 60).addBox(-0.36F, 0.05F, -0.65F, 0.72F, 1.6F, 0.6F, new CubeDeformation(0.0F)).texOffs(126, 39).addBox(-0.12F, 0.65F, -0.76F, 0.24F, 1.2F, 0.16F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -2.75F, -5.6F));
		PartDefinition trigger_tip_r1 = trigger.addOrReplaceChild("trigger_tip_r1", CubeListBuilder.create().texOffs(79, 66).addBox(-0.36F, -0.05F, -0.25F, 0.72F, 1.05F, 0.5F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.55F, -0.4F, -0.384F, 0.0F, 0.0F));
		PartDefinition magazine = glock17.addOrReplaceChild("magazine", CubeListBuilder.create(), PartPose.offset(0.0F, -2.0F, -1.0F));
		PartDefinition magazine_base_r1 = magazine.addOrReplaceChild("magazine_base_r1",
				CubeListBuilder.create().texOffs(20, 51).addBox(-1.42F, 8.45F, -2.6F, 2.84F, 0.55F, 5.1F, new CubeDeformation(0.0F)).texOffs(92, 22).addBox(-1.08F, 0.75F, -1.88F, 2.16F, 7.7F, 3.76F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3665F, 0.0F, 0.0F));
		PartDefinition arm_right = glock17.addOrReplaceChild("arm_right", CubeListBuilder.create(), PartPose.offset(-0.35F, 1.5F, -1.0F));
		PartDefinition sleeve_right_r1 = arm_right.addOrReplaceChild("sleeve_right_r1",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -2.95F, 5.5F, 6.0F, 6.0F, 14.5F, new CubeDeformation(0.0F)).texOffs(33, 22).addBox(-2.75F, -2.7F, -3.0F, 5.5F, 5.5F, 8.5F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1745F, -0.2094F, 0.0F));
		PartDefinition arm_left = glock17.addOrReplaceChild("arm_left", CubeListBuilder.create(), PartPose.offset(2.0F, 3.0F, -3.0F));
		PartDefinition sleeve_left_r1 = arm_left.addOrReplaceChild("sleeve_left_r1",
				CubeListBuilder.create().texOffs(42, 0).addBox(-3.0F, -3.0F, 7.5F, 6.0F, 6.0F, 14.5F, new CubeDeformation(0.0F)).texOffs(0, 22).addBox(-2.75F, -2.75F, -2.7F, 5.5F, 5.5F, 10.2F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2443F, 0.4887F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}