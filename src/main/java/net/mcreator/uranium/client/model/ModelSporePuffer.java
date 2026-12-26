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
public class ModelSporePuffer extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_spore_puffer"), "main");
	public final ModelPart puffer;
	public final ModelPart body;
	public final ModelPart spine0;
	public final ModelPart spine1;
	public final ModelPart spine2;
	public final ModelPart spine3;
	public final ModelPart spine4;
	public final ModelPart spine5;
	public final ModelPart spine6;
	public final ModelPart spine7;
	public final ModelPart spine8;
	public final ModelPart spine9;
	public final ModelPart spine10;
	public final ModelPart spine11;
	public final ModelPart fin_r;
	public final ModelPart fin_l;
	public final ModelPart tail;

	public ModelSporePuffer(ModelPart root) {
		super(root);
		this.puffer = root.getChild("puffer");
		this.body = this.puffer.getChild("body");
		this.spine0 = this.body.getChild("spine0");
		this.spine1 = this.body.getChild("spine1");
		this.spine2 = this.body.getChild("spine2");
		this.spine3 = this.body.getChild("spine3");
		this.spine4 = this.body.getChild("spine4");
		this.spine5 = this.body.getChild("spine5");
		this.spine6 = this.body.getChild("spine6");
		this.spine7 = this.body.getChild("spine7");
		this.spine8 = this.body.getChild("spine8");
		this.spine9 = this.body.getChild("spine9");
		this.spine10 = this.body.getChild("spine10");
		this.spine11 = this.body.getChild("spine11");
		this.fin_r = this.body.getChild("fin_r");
		this.fin_l = this.body.getChild("fin_l");
		this.tail = this.body.getChild("tail");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition puffer = partdefinition.addOrReplaceChild("puffer", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = puffer.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -7.0F, -7.0F, 14.0F, 14.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(40, 28).addBox(-8.0F, -5.0F, -5.0F, 16.0F, 10.0F, 10.0F, new CubeDeformation(0.056F)).texOffs(56, 0)
						.addBox(-5.0F, -5.0F, -8.0F, 10.0F, 10.0F, 16.0F, new CubeDeformation(0.021F)).texOffs(0, 28).addBox(-5.0F, -8.0F, -5.0F, 10.0F, 16.0F, 10.0F, new CubeDeformation(0.077F)).texOffs(4, 63)
						.addBox(2.0F, -4.0F, -8.8F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(16, 63).addBox(-6.0F, -4.0F, -8.8F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.008F)).texOffs(76, 63)
						.addBox(3.0F, -3.0F, -9.4F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.064F)).texOffs(82, 63).addBox(-5.0F, -3.0F, -9.4F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.029F)).texOffs(28, 63)
						.addBox(-3.0F, 2.0F, -8.8F, 6.0F, 3.0F, 2.0F, new CubeDeformation(0.085F)).texOffs(88, 63).addBox(-2.5F, 1.6F, -9.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.051F)).texOffs(92, 63)
						.addBox(-0.5F, 1.6F, -9.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(96, 63).addBox(1.5F, 1.6F, -9.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.072F)).texOffs(88, 54)
						.addBox(-4.0F, 7.0F, -2.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.037F)).texOffs(44, 63).addBox(-4.5F, 13.0F, -2.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(112, 28)
						.addBox(3.0F, 7.0F, 2.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.059F)).texOffs(52, 63).addBox(2.5F, 16.0F, 1.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(116, 28)
						.addBox(-1.0F, 7.0F, 4.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.08F)).texOffs(60, 63).addBox(-1.5F, 14.0F, 3.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.046F)).texOffs(0, 63)
						.addBox(1.0F, 7.0F, -4.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(68, 63).addBox(0.5F, 12.0F, -4.5F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.067F)),
				PartPose.offset(0.0F, -11.0F, 0.0F));
		PartDefinition spine0 = body.addOrReplaceChild("spine0",
				CubeListBuilder.create().texOffs(120, 28).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.032F)).texOffs(100, 63).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.088F)),
				PartPose.offset(0.0F, -7.0F, 0.0F));
		PartDefinition spine1 = body.addOrReplaceChild("spine1",
				CubeListBuilder.create().texOffs(0, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.054F)).texOffs(104, 63).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.019F)),
				PartPose.offsetAndRotation(5.0F, -6.0F, 3.0F, -0.4189F, 0.0F, 0.6632F));
		PartDefinition spine2 = body.addOrReplaceChild("spine2",
				CubeListBuilder.create().texOffs(8, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.075F)).texOffs(108, 63).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.04F)),
				PartPose.offsetAndRotation(-5.0F, -6.0F, 3.0F, -0.4189F, 0.0F, -0.6632F));
		PartDefinition spine3 = body.addOrReplaceChild("spine3",
				CubeListBuilder.create().texOffs(16, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(112, 63).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.062F)),
				PartPose.offsetAndRotation(4.0F, -6.0F, -4.0F, 0.4887F, 0.0F, 0.5585F));
		PartDefinition spine4 = body.addOrReplaceChild("spine4",
				CubeListBuilder.create().texOffs(24, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.027F)).texOffs(116, 63).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.083F)),
				PartPose.offsetAndRotation(-4.0F, -6.0F, -4.0F, 0.4887F, 0.0F, -0.5585F));
		PartDefinition spine5 = body.addOrReplaceChild("spine5",
				CubeListBuilder.create().texOffs(32, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.049F)).texOffs(120, 63).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.014F)),
				PartPose.offsetAndRotation(7.0F, -1.0F, 0.0F, 0.0F, 0.0F, 1.4661F));
		PartDefinition spine6 = body.addOrReplaceChild("spine6",
				CubeListBuilder.create().texOffs(40, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.07F)).texOffs(124, 63).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.035F)),
				PartPose.offsetAndRotation(-7.0F, -1.0F, 0.0F, 0.0F, 0.0F, -1.4661F));
		PartDefinition spine7 = body.addOrReplaceChild("spine7",
				CubeListBuilder.create().texOffs(48, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(0, 70).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.057F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, 5.0F, -1.0472F, 0.0F, 1.2217F));
		PartDefinition spine8 = body.addOrReplaceChild("spine8",
				CubeListBuilder.create().texOffs(56, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.022F)).texOffs(4, 70).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.078F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, 5.0F, -1.0472F, 0.0F, -1.2217F));
		PartDefinition spine9 = body.addOrReplaceChild("spine9",
				CubeListBuilder.create().texOffs(64, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(8, 70).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.009F)),
				PartPose.offsetAndRotation(0.0F, -3.0F, 7.0F, -1.501F, 0.0F, 0.0F));
		PartDefinition spine10 = body.addOrReplaceChild("spine10",
				CubeListBuilder.create().texOffs(72, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.065F)).texOffs(12, 70).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.03F)),
				PartPose.offsetAndRotation(3.0F, 3.0F, 7.0F, -1.8151F, 0.0F, 0.3491F));
		PartDefinition spine11 = body.addOrReplaceChild("spine11",
				CubeListBuilder.create().texOffs(80, 54).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.086F)).texOffs(16, 70).addBox(-0.5F, -9.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.052F)),
				PartPose.offsetAndRotation(-3.0F, 3.0F, 7.0F, -1.8151F, 0.0F, -0.3491F));
		PartDefinition fin_r = body.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(92, 54).addBox(-8.0F, -4.0F, -0.5F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.017F)), PartPose.offsetAndRotation(-8.0F, 1.0F, 0.0F, 0.0F, 0.3491F, 0.0F));
		PartDefinition fin_l = body.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(110, 54).addBox(0.0F, -4.0F, -0.5F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.073F)), PartPose.offsetAndRotation(8.0F, 1.0F, 0.0F, 0.0F, -0.3491F, 0.0F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(92, 28).addBox(-0.5F, -4.0F, 0.0F, 1.0F, 8.0F, 9.0F, new CubeDeformation(0.039F)), PartPose.offset(0.0F, 0.0F, 8.0F));
		return LayerDefinition.create(meshdefinition, 128, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}