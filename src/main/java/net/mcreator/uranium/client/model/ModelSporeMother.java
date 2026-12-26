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

// Made with the mod's workshop script (tools/atelier)
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
public class ModelSporeMother extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_spore_mother"), "main");
	public final ModelPart mother;
	public final ModelPart body;
	public final ModelPart cap;
	public final ModelPart arm_l;
	public final ModelPart claw_l;
	public final ModelPart arm_r;
	public final ModelPart claw_r;
	public final ModelPart root0;
	public final ModelPart root1;
	public final ModelPart root2;
	public final ModelPart root3;
	public final ModelPart root4;

	public ModelSporeMother(ModelPart root) {
		super(root);
		this.mother = root.getChild("mother");
		this.body = this.mother.getChild("body");
		this.cap = this.body.getChild("cap");
		this.arm_l = this.body.getChild("arm_l");
		this.claw_l = this.arm_l.getChild("claw_l");
		this.arm_r = this.body.getChild("arm_r");
		this.claw_r = this.arm_r.getChild("claw_r");
		this.root0 = this.mother.getChild("root0");
		this.root1 = this.mother.getChild("root1");
		this.root2 = this.mother.getChild("root2");
		this.root3 = this.mother.getChild("root3");
		this.root4 = this.mother.getChild("root4");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition mother = partdefinition.addOrReplaceChild("mother", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = mother.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(128, 0).addBox(-6.0F, -20.0F, -6.0F, 12.0F, 22.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(96, 69).addBox(-7.0F, -6.0F, -7.0F, 14.0F, 8.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(108, 129)
						.addBox(-4.0F, -14.0F, -6.7F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(116, 129).addBox(1.0F, -14.0F, -6.7F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(94, 129)
						.addBox(-3.0F, -10.0F, -6.8F, 6.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(84, 115).addBox(-7.0F, -17.0F, -2.0F, 2.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(18, 129)
						.addBox(5.0F, -12.0F, -1.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -6.0F, 0.0F));
		PartDefinition cap = body.addOrReplaceChild("cap",
				CubeListBuilder.create().texOffs(0, 0).addBox(-16.0F, -5.0F, -16.0F, 32.0F, 6.0F, 32.0F, new CubeDeformation(0.0F)).texOffs(0, 69).addBox(-12.0F, -10.0F, -12.0F, 24.0F, 5.0F, 24.0F, new CubeDeformation(0.0F)).texOffs(0, 98)
						.addBox(-7.0F, -13.0F, -7.0F, 14.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(0, 38).addBox(-15.0F, 1.0F, -15.0F, 30.0F, 1.0F, 30.0F, new CubeDeformation(0.0F)).texOffs(70, 129)
						.addBox(-14.0F, 2.0F, -12.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(30, 129).addBox(11.0F, 2.0F, -13.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(98, 115)
						.addBox(-13.0F, 2.0F, 10.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(78, 129).addBox(12.0F, 2.0F, 9.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(38, 129)
						.addBox(0.0F, 2.0F, -15.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(106, 115).addBox(-15.0F, 2.0F, 0.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(86, 129)
						.addBox(13.0F, 2.0F, 0.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -19.0F, 0.0F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(56, 98).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition claw_l = arm_l.addOrReplaceChild("claw_l",
				CubeListBuilder.create().texOffs(88, 98).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(54, 129).addBox(-2.5F, 8.0F, -3.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(46, 129)
						.addBox(0.0F, 8.0F, -3.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(58, 129).addBox(2.0F, 8.0F, -3.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, 0.4538F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(72, 98).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition claw_r = arm_r.addOrReplaceChild("claw_r",
				CubeListBuilder.create().texOffs(108, 98).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(62, 129).addBox(-2.5F, 8.0F, -3.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(50, 129)
						.addBox(0.0F, 8.0F, -3.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(66, 129).addBox(2.0F, 8.0F, -3.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, 0.0F, 0.0F, -0.4538F));
		PartDefinition root0 = mother.addOrReplaceChild("root0",
				CubeListBuilder.create().texOffs(128, 98).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(114, 115).addBox(-1.5F, 3.0F, -13.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -6.0F, -5.0F, 0.3142F, 0.6981F, 0.0F));
		PartDefinition root1 = mother.addOrReplaceChild("root1",
				CubeListBuilder.create().texOffs(156, 98).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(132, 115).addBox(-1.5F, 3.0F, -13.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -6.0F, -5.0F, 0.3142F, -0.6981F, 0.0F));
		PartDefinition root2 = mother.addOrReplaceChild("root2",
				CubeListBuilder.create().texOffs(0, 115).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(150, 115).addBox(-1.5F, 3.0F, -13.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -6.0F, 6.0F, 0.3142F, 2.4435F, 0.0F));
		PartDefinition root3 = mother.addOrReplaceChild("root3",
				CubeListBuilder.create().texOffs(28, 115).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(168, 115).addBox(-1.5F, 3.0F, -13.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -6.0F, 6.0F, 0.3142F, -2.4435F, 0.0F));
		PartDefinition root4 = mother.addOrReplaceChild("root4",
				CubeListBuilder.create().texOffs(56, 115).addBox(-2.0F, 0.0F, -9.0F, 4.0F, 4.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 129).addBox(-1.5F, 3.0F, -13.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, 7.0F, 0.3142F, 3.1416F, 0.0F));
		return LayerDefinition.create(meshdefinition, 192, 160);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}