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
public class ModelTowerStrider extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_tower_strider"), "main");
	public final ModelPart strider;
	public final ModelPart body;
	public final ModelPart grille;
	public final ModelPart pipe0;
	public final ModelPart pipe1;
	public final ModelPart pipe2;
	public final ModelPart pipe3;
	public final ModelPart fr;
	public final ModelPart fr2;
	public final ModelPart fl;
	public final ModelPart fl2;
	public final ModelPart br;
	public final ModelPart br2;
	public final ModelPart bl;
	public final ModelPart bl2;

	public ModelTowerStrider(ModelPart root) {
		super(root);
		this.strider = root.getChild("strider");
		this.body = this.strider.getChild("body");
		this.grille = this.body.getChild("grille");
		this.pipe0 = this.body.getChild("pipe0");
		this.pipe1 = this.body.getChild("pipe1");
		this.pipe2 = this.body.getChild("pipe2");
		this.pipe3 = this.body.getChild("pipe3");
		this.fr = this.strider.getChild("fr");
		this.fr2 = this.fr.getChild("fr2");
		this.fl = this.strider.getChild("fl");
		this.fl2 = this.fl.getChild("fl2");
		this.br = this.strider.getChild("br");
		this.br2 = this.br.getChild("br2");
		this.bl = this.strider.getChild("bl");
		this.bl2 = this.bl.getChild("bl2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition strider = partdefinition.addOrReplaceChild("strider", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = strider.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 30).addBox(-10.0F, -4.0F, -10.0F, 20.0F, 5.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(80, 30).addBox(-9.0F, -3.0F, -11.0F, 18.0F, 3.0F, 22.0F, new CubeDeformation(0.0F)).texOffs(68, 55)
						.addBox(-9.0F, -10.0F, -8.0F, 18.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(0, 55).addBox(-8.0F, -10.0F, -9.0F, 16.0F, 6.0F, 18.0F, new CubeDeformation(0.06F)).texOffs(0, 101)
						.addBox(-8.0F, -16.0F, -7.0F, 16.0F, 6.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(0, 79).addBox(-7.0F, -16.0F, -8.0F, 14.0F, 6.0F, 16.0F, new CubeDeformation(0.06F)).texOffs(0, 160)
						.addBox(-7.0F, -22.0F, -6.0F, 14.0F, 6.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(60, 101).addBox(-6.0F, -22.0F, -7.0F, 12.0F, 6.0F, 14.0F, new CubeDeformation(0.06F)).texOffs(112, 101)
						.addBox(-6.0F, -28.0F, -6.0F, 12.0F, 6.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(104, 160).addBox(-6.0F, -28.0F, -6.0F, 12.0F, 6.0F, 12.0F, new CubeDeformation(0.18F)).texOffs(52, 160)
						.addBox(-7.0F, -34.0F, -6.0F, 14.0F, 6.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(0, 121).addBox(-6.0F, -34.0F, -7.0F, 12.0F, 6.0F, 14.0F, new CubeDeformation(0.06F)).texOffs(64, 141)
						.addBox(-8.0F, -39.0F, -7.0F, 16.0F, 5.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(60, 79).addBox(-7.0F, -39.0F, -8.0F, 14.0F, 5.0F, 16.0F, new CubeDeformation(0.06F)).texOffs(0, 178)
						.addBox(-9.0F, -11.0F, -7.0F, 18.0F, 1.0F, 14.0F, new CubeDeformation(0.12F)).texOffs(52, 121).addBox(-7.0F, -11.0F, -9.0F, 14.0F, 1.0F, 18.0F, new CubeDeformation(0.18F)).texOffs(64, 178)
						.addBox(-9.0F, -39.6F, -7.0F, 18.0F, 1.0F, 14.0F, new CubeDeformation(0.06F)).texOffs(0, 141).addBox(-7.0F, -39.6F, -9.0F, 14.0F, 1.0F, 18.0F, new CubeDeformation(0.12F)).texOffs(0, 193)
						.addBox(-6.0F, -39.8F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(120, 206).addBox(-4.0F, -9.0F, -9.6F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(128, 206)
						.addBox(1.0F, -9.0F, -9.6F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(106, 206).addBox(-3.0F, -15.0F, -8.4F, 6.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(148, 121)
						.addBox(7.6F, -20.0F, -2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(-0.05F)).texOffs(40, 206).addBox(-8.0F, -14.0F, 2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(-0.05F)).texOffs(50, 206)
						.addBox(-6.8F, -26.0F, -3.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(-0.05F)),
				PartPose.offset(0.0F, -46.0F, 0.0F));
		PartDefinition grille = body.addOrReplaceChild("grille",
				CubeListBuilder.create().texOffs(84, 206).addBox(-5.0F, 0.0F, -1.0F, 10.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(156, 141).addBox(-3.5F, 0.6F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(136, 206)
						.addBox(-1.5F, 0.6F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(140, 206).addBox(0.5F, 0.6F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(144, 206)
						.addBox(2.5F, 0.6F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, -4.6F, -10.4F));
		PartDefinition pipe0 = body.addOrReplaceChild("pipe0", CubeListBuilder.create().texOffs(152, 79).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(4.2426F, 1.0F, 4.2426F));
		PartDefinition pipe1 = body.addOrReplaceChild("pipe1", CubeListBuilder.create().texOffs(144, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(4.2426F, 1.0F, -4.2426F));
		PartDefinition pipe2 = body.addOrReplaceChild("pipe2", CubeListBuilder.create().texOffs(152, 160).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.2426F, 1.0F, -4.2426F));
		PartDefinition pipe3 = body.addOrReplaceChild("pipe3", CubeListBuilder.create().texOffs(152, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.2426F, 1.0F, 4.2426F));
		PartDefinition fr = strider.addOrReplaceChild("fr",
				CubeListBuilder.create().texOffs(64, 0).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 24.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(136, 55).addBox(-3.0F, 16.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -44.0F, -8.0F, -0.4538F, 0.0F, 0.4538F));
		PartDefinition fr2 = fr.addOrReplaceChild("fr2",
				CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 26.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(120, 193).addBox(-2.5F, 8.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(120, 79)
						.addBox(-4.0F, 23.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(60, 206).addBox(-1.0F, 2.0F, -2.6F, 2.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.5236F, 0.0F, -0.5236F));
		PartDefinition fl = strider.addOrReplaceChild("fl",
				CubeListBuilder.create().texOffs(84, 0).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 24.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(48, 193).addBox(-3.0F, 16.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, -44.0F, -8.0F, -0.4538F, 0.0F, -0.4538F));
		PartDefinition fl2 = fl.addOrReplaceChild("fl2",
				CubeListBuilder.create().texOffs(16, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 26.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(140, 193).addBox(-2.5F, 8.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(116, 121)
						.addBox(-4.0F, 23.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(66, 206).addBox(-1.0F, 2.0F, -2.6F, 2.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, 0.5236F, 0.0F, 0.5236F));
		PartDefinition br = strider.addOrReplaceChild("br",
				CubeListBuilder.create().texOffs(104, 0).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 24.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(72, 193).addBox(-3.0F, 16.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -44.0F, 8.0F, 0.4538F, 0.0F, 0.4538F));
		PartDefinition br2 = br.addOrReplaceChild("br2",
				CubeListBuilder.create().texOffs(32, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 26.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 206).addBox(-2.5F, 8.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(124, 141)
						.addBox(-4.0F, 23.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(72, 206).addBox(-1.0F, 2.0F, -2.6F, 2.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, -0.5236F, 0.0F, -0.5236F));
		PartDefinition bl = strider.addOrReplaceChild("bl",
				CubeListBuilder.create().texOffs(124, 0).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 24.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(96, 193).addBox(-3.0F, 16.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, -44.0F, 8.0F, 0.4538F, 0.0F, -0.4538F));
		PartDefinition bl2 = bl.addOrReplaceChild("bl2",
				CubeListBuilder.create().texOffs(48, 0).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 26.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(20, 206).addBox(-2.5F, 8.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(128, 178)
						.addBox(-4.0F, 23.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(78, 206).addBox(-1.0F, 2.0F, -2.6F, 2.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 20.0F, 0.0F, -0.5236F, 0.0F, 0.5236F));
		return LayerDefinition.create(meshdefinition, 160, 352);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}