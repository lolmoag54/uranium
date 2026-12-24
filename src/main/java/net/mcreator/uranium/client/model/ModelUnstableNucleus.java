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
public class ModelUnstableNucleus extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_unstable_nucleus"), "main");
	public final ModelPart nucleus;
	public final ModelPart core;
	public final ModelPart half_a;
	public final ModelPart half_b;
	public final ModelPart n0;
	public final ModelPart n1;
	public final ModelPart n2;
	public final ModelPart n3;
	public final ModelPart n4;
	public final ModelPart n5;
	public final ModelPart n6;
	public final ModelPart n7;
	public final ModelPart n8;
	public final ModelPart n9;
	public final ModelPart n10;
	public final ModelPart n11;
	public final ModelPart n12;
	public final ModelPart n13;
	public final ModelPart n14;
	public final ModelPart n15;
	public final ModelPart orbit0;
	public final ModelPart orbit0e;
	public final ModelPart orbit1;
	public final ModelPart orbit1e;
	public final ModelPart orbit2;
	public final ModelPart orbit2e;

	public ModelUnstableNucleus(ModelPart root) {
		super(root);
		this.nucleus = root.getChild("nucleus");
		this.core = this.nucleus.getChild("core");
		this.half_a = this.core.getChild("half_a");
		this.half_b = this.core.getChild("half_b");
		this.n0 = this.half_a.getChild("n0");
		this.n1 = this.half_b.getChild("n1");
		this.n2 = this.half_a.getChild("n2");
		this.n3 = this.half_a.getChild("n3");
		this.n4 = this.half_b.getChild("n4");
		this.n5 = this.half_a.getChild("n5");
		this.n6 = this.half_b.getChild("n6");
		this.n7 = this.half_b.getChild("n7");
		this.n8 = this.half_a.getChild("n8");
		this.n9 = this.half_b.getChild("n9");
		this.n10 = this.half_a.getChild("n10");
		this.n11 = this.half_a.getChild("n11");
		this.n12 = this.half_b.getChild("n12");
		this.n13 = this.half_a.getChild("n13");
		this.n14 = this.half_b.getChild("n14");
		this.n15 = this.half_b.getChild("n15");
		this.orbit0 = this.core.getChild("orbit0");
		this.orbit0e = this.orbit0.getChild("orbit0e");
		this.orbit1 = this.core.getChild("orbit1");
		this.orbit1e = this.orbit1.getChild("orbit1e");
		this.orbit2 = this.core.getChild("orbit2");
		this.orbit2e = this.orbit2.getChild("orbit2e");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition nucleus = partdefinition.addOrReplaceChild("nucleus", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition core = nucleus.addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(-0.4F)), PartPose.offset(0.0F, -11.0F, 0.0F));
		PartDefinition half_a = core.addOrReplaceChild("half_a", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition half_b = core.addOrReplaceChild("half_b", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition n0 = half_a.addOrReplaceChild("n0",
				CubeListBuilder.create().texOffs(96, 44).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(32, 36).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(24, 0)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(40, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offset(1.6007F, 4.3125F, 0.0F));
		PartDefinition n1 = half_b.addOrReplaceChild("n1",
				CubeListBuilder.create().texOffs(112, 44).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(44, 36).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(56, 0)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(72, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-1.9773F, 3.7375F, 1.8114F, 0.1047F, 1.3613F, 0.0F));
		PartDefinition n2 = half_a.addOrReplaceChild("n2",
				CubeListBuilder.create().texOffs(0, 52).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(56, 36).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(88, 0)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(104, 0).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(0.292F, 3.1625F, -3.3277F, 0.2094F, 1.1518F, 0.0F));
		PartDefinition n3 = half_a.addOrReplaceChild("n3",
				CubeListBuilder.create().texOffs(16, 52).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(68, 36).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(0, 12)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(16, 12).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(2.3141F, 2.5875F, 3.0183F, 0.3141F, 0.9423F, 0.0F));
		PartDefinition n4 = half_b.addOrReplaceChild("n4",
				CubeListBuilder.create().texOffs(32, 52).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(80, 36).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(32, 12)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(48, 12).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-4.0732F, 2.0125F, -0.7204F, 0.4188F, 0.7328F, 0.0F));
		PartDefinition n5 = half_a.addOrReplaceChild("n5",
				CubeListBuilder.create().texOffs(48, 52).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(92, 36).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(64, 12)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(80, 12).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(3.6869F, 1.4375F, -2.3454F, 0.5235F, 0.5234F, 0.0F));
		PartDefinition n6 = half_b.addOrReplaceChild("n6",
				CubeListBuilder.create().texOffs(64, 52).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(104, 36).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(96, 12)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(112, 12).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-1.1729F, 0.8625F, 4.3635F, 0.6282F, 0.3139F, 0.0F));
		PartDefinition n7 = half_b.addOrReplaceChild("n7",
				CubeListBuilder.create().texOffs(80, 52).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(116, 36).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(0, 20)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(16, 20).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-2.1161F, 0.2875F, -4.0742F, 0.7328F, 0.1044F, 0.0F));
		PartDefinition n8 = half_a.addOrReplaceChild("n8",
				CubeListBuilder.create().texOffs(96, 52).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 44).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(32, 20)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(48, 20).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(4.3125F, -0.2875F, 1.5748F, 0.8375F, 1.4657F, 0.0F));
		PartDefinition n9 = half_b.addOrReplaceChild("n9",
				CubeListBuilder.create().texOffs(112, 52).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(12, 44).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(64, 20)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(80, 20).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-4.1765F, -0.8625F, 1.7242F, 0.9422F, 1.2562F, 0.0F));
		PartDefinition n10 = half_a.addOrReplaceChild("n10",
				CubeListBuilder.create().texOffs(0, 58).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(24, 44).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(96, 20)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(112, 20).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(1.8519F, -1.4375F, -3.9578F, 1.0469F, 1.0467F, 0.0F));
		PartDefinition n11 = half_a.addOrReplaceChild("n11",
				CubeListBuilder.create().texOffs(16, 58).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(36, 44).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(0, 28)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(16, 28).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(1.2381F, -2.0125F, 3.9468F, 1.1516F, 0.8372F, 0.0F));
		PartDefinition n12 = half_b.addOrReplaceChild("n12",
				CubeListBuilder.create().texOffs(32, 58).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(48, 44).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(32, 28)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(48, 28).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-3.2907F, -2.5875F, -1.9069F, 1.2563F, 0.6277F, 0.0F));
		PartDefinition n13 = half_a.addOrReplaceChild("n13",
				CubeListBuilder.create().texOffs(48, 58).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(60, 44).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(64, 28)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(80, 28).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(3.2625F, -3.1625F, -0.7174F, 1.361F, 0.4182F, 0.0F));
		PartDefinition n14 = half_b.addOrReplaceChild("n14",
				CubeListBuilder.create().texOffs(64, 58).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(72, 44).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(96, 28)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(112, 28).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-1.5422F, -3.7375F, 2.1938F, 1.4657F, 0.2088F, 0.0F));
		PartDefinition n15 = half_b.addOrReplaceChild("n15",
				CubeListBuilder.create().texOffs(80, 58).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(84, 44).addBox(-1.5F, -2.5F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(0, 36)
						.addBox(-1.5F, -1.5F, -2.5F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(16, 36).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-0.2058F, -4.3125F, -1.5874F, 1.5704F, 1.5701F, 0.0F));
		PartDefinition orbit0 = core.addOrReplaceChild("orbit0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3142F));
		PartDefinition orbit0_r1 = orbit0.addOrReplaceChild("orbit0_r1", CubeListBuilder.create().texOffs(72, 66).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)), PartPose.offset(0.0F, 0.0F, 10.0F));
		PartDefinition orbit0_r2 = orbit0.addOrReplaceChild("orbit0_r2", CubeListBuilder.create().texOffs(82, 66).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(3.8268F, 0.0F, 9.2388F, 0.0F, 0.3927F, 0.0F));
		PartDefinition orbit0_r3 = orbit0.addOrReplaceChild("orbit0_r3", CubeListBuilder.create().texOffs(92, 66).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(7.0711F, 0.0F, 7.0711F, 0.0F, 0.7854F, 0.0F));
		PartDefinition orbit0_r4 = orbit0.addOrReplaceChild("orbit0_r4", CubeListBuilder.create().texOffs(102, 66).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(9.2388F, 0.0F, 3.8268F, 0.0F, 1.1781F, 0.0F));
		PartDefinition orbit0_r5 = orbit0.addOrReplaceChild("orbit0_r5", CubeListBuilder.create().texOffs(112, 66).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition orbit0_r6 = orbit0.addOrReplaceChild("orbit0_r6", CubeListBuilder.create().texOffs(0, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(9.2388F, 0.0F, -3.8268F, 0.0F, 1.9635F, 0.0F));
		PartDefinition orbit0_r7 = orbit0.addOrReplaceChild("orbit0_r7", CubeListBuilder.create().texOffs(10, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(7.0711F, 0.0F, -7.0711F, 0.0F, 2.3562F, 0.0F));
		PartDefinition orbit0_r8 = orbit0.addOrReplaceChild("orbit0_r8", CubeListBuilder.create().texOffs(20, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(3.8268F, 0.0F, -9.2388F, 0.0F, 2.7489F, 0.0F));
		PartDefinition orbit0_r9 = orbit0.addOrReplaceChild("orbit0_r9", CubeListBuilder.create().texOffs(30, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -10.0F, 0.0F, 3.1416F, 0.0F));
		PartDefinition orbit0_r10 = orbit0.addOrReplaceChild("orbit0_r10", CubeListBuilder.create().texOffs(40, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-3.8268F, 0.0F, -9.2388F, 0.0F, 3.5343F, 0.0F));
		PartDefinition orbit0_r11 = orbit0.addOrReplaceChild("orbit0_r11", CubeListBuilder.create().texOffs(50, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-7.0711F, 0.0F, -7.0711F, 0.0F, 3.927F, 0.0F));
		PartDefinition orbit0_r12 = orbit0.addOrReplaceChild("orbit0_r12", CubeListBuilder.create().texOffs(60, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-9.2388F, 0.0F, -3.8268F, 0.0F, 4.3197F, 0.0F));
		PartDefinition orbit0_r13 = orbit0.addOrReplaceChild("orbit0_r13", CubeListBuilder.create().texOffs(70, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition orbit0_r14 = orbit0.addOrReplaceChild("orbit0_r14", CubeListBuilder.create().texOffs(80, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-9.2388F, 0.0F, 3.8268F, 0.0F, 5.1051F, 0.0F));
		PartDefinition orbit0_r15 = orbit0.addOrReplaceChild("orbit0_r15", CubeListBuilder.create().texOffs(90, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-7.0711F, 0.0F, 7.0711F, 0.0F, 5.4978F, 0.0F));
		PartDefinition orbit0_r16 = orbit0.addOrReplaceChild("orbit0_r16", CubeListBuilder.create().texOffs(100, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-3.8268F, 0.0F, 9.2388F, 0.0F, 5.8905F, 0.0F));
		PartDefinition orbit0e = orbit0.addOrReplaceChild("orbit0e",
				CubeListBuilder.create().texOffs(120, 0).addBox(-1.0F, -1.0F, 9.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(96, 58).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition orbit1 = core.addOrReplaceChild("orbit1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.117F, 0.0F, -0.3491F));
		PartDefinition orbit1_r17 = orbit1.addOrReplaceChild("orbit1_r17", CubeListBuilder.create().texOffs(110, 68).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)), PartPose.offset(0.0F, 0.0F, 11.0F));
		PartDefinition orbit1_r18 = orbit1.addOrReplaceChild("orbit1_r18", CubeListBuilder.create().texOffs(0, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(4.2095F, 0.0F, 10.1627F, 0.0F, 0.3927F, 0.0F));
		PartDefinition orbit1_r19 = orbit1.addOrReplaceChild("orbit1_r19", CubeListBuilder.create().texOffs(10, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(7.7782F, 0.0F, 7.7782F, 0.0F, 0.7854F, 0.0F));
		PartDefinition orbit1_r20 = orbit1.addOrReplaceChild("orbit1_r20", CubeListBuilder.create().texOffs(20, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(10.1627F, 0.0F, 4.2095F, 0.0F, 1.1781F, 0.0F));
		PartDefinition orbit1_r21 = orbit1.addOrReplaceChild("orbit1_r21", CubeListBuilder.create().texOffs(30, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(11.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition orbit1_r22 = orbit1.addOrReplaceChild("orbit1_r22", CubeListBuilder.create().texOffs(40, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(10.1627F, 0.0F, -4.2095F, 0.0F, 1.9635F, 0.0F));
		PartDefinition orbit1_r23 = orbit1.addOrReplaceChild("orbit1_r23", CubeListBuilder.create().texOffs(50, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(7.7782F, 0.0F, -7.7782F, 0.0F, 2.3562F, 0.0F));
		PartDefinition orbit1_r24 = orbit1.addOrReplaceChild("orbit1_r24", CubeListBuilder.create().texOffs(60, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(4.2095F, 0.0F, -10.1627F, 0.0F, 2.7489F, 0.0F));
		PartDefinition orbit1_r25 = orbit1.addOrReplaceChild("orbit1_r25", CubeListBuilder.create().texOffs(70, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -11.0F, 0.0F, 3.1416F, 0.0F));
		PartDefinition orbit1_r26 = orbit1.addOrReplaceChild("orbit1_r26", CubeListBuilder.create().texOffs(80, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-4.2095F, 0.0F, -10.1627F, 0.0F, 3.5343F, 0.0F));
		PartDefinition orbit1_r27 = orbit1.addOrReplaceChild("orbit1_r27", CubeListBuilder.create().texOffs(90, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-7.7782F, 0.0F, -7.7782F, 0.0F, 3.927F, 0.0F));
		PartDefinition orbit1_r28 = orbit1.addOrReplaceChild("orbit1_r28", CubeListBuilder.create().texOffs(100, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-10.1627F, 0.0F, -4.2095F, 0.0F, 4.3197F, 0.0F));
		PartDefinition orbit1_r29 = orbit1.addOrReplaceChild("orbit1_r29", CubeListBuilder.create().texOffs(110, 70).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-11.0F, 0.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition orbit1_r30 = orbit1.addOrReplaceChild("orbit1_r30", CubeListBuilder.create().texOffs(0, 72).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-10.1627F, 0.0F, 4.2095F, 0.0F, 5.1051F, 0.0F));
		PartDefinition orbit1_r31 = orbit1.addOrReplaceChild("orbit1_r31", CubeListBuilder.create().texOffs(10, 72).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-7.7782F, 0.0F, 7.7782F, 0.0F, 5.4978F, 0.0F));
		PartDefinition orbit1_r32 = orbit1.addOrReplaceChild("orbit1_r32", CubeListBuilder.create().texOffs(20, 72).addBox(-2.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-4.2095F, 0.0F, 10.1627F, 0.0F, 5.8905F, 0.0F));
		PartDefinition orbit1e = orbit1.addOrReplaceChild("orbit1e",
				CubeListBuilder.create().texOffs(104, 58).addBox(-1.0F, -1.0F, 10.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(112, 58).addBox(-1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition orbit2 = core.addOrReplaceChild("orbit2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -1.0123F, 0.0F, 0.5236F));
		PartDefinition orbit2_r33 = orbit2.addOrReplaceChild("orbit2_r33", CubeListBuilder.create().texOffs(0, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)), PartPose.offset(0.0F, 0.0F, 12.0F));
		PartDefinition orbit2_r34 = orbit2.addOrReplaceChild("orbit2_r34", CubeListBuilder.create().texOffs(12, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(4.5922F, 0.0F, 11.0866F, 0.0F, 0.3927F, 0.0F));
		PartDefinition orbit2_r35 = orbit2.addOrReplaceChild("orbit2_r35", CubeListBuilder.create().texOffs(24, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(8.4853F, 0.0F, 8.4853F, 0.0F, 0.7854F, 0.0F));
		PartDefinition orbit2_r36 = orbit2.addOrReplaceChild("orbit2_r36", CubeListBuilder.create().texOffs(36, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(11.0866F, 0.0F, 4.5922F, 0.0F, 1.1781F, 0.0F));
		PartDefinition orbit2_r37 = orbit2.addOrReplaceChild("orbit2_r37", CubeListBuilder.create().texOffs(48, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition orbit2_r38 = orbit2.addOrReplaceChild("orbit2_r38", CubeListBuilder.create().texOffs(60, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(11.0866F, 0.0F, -4.5922F, 0.0F, 1.9635F, 0.0F));
		PartDefinition orbit2_r39 = orbit2.addOrReplaceChild("orbit2_r39", CubeListBuilder.create().texOffs(72, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(8.4853F, 0.0F, -8.4853F, 0.0F, 2.3562F, 0.0F));
		PartDefinition orbit2_r40 = orbit2.addOrReplaceChild("orbit2_r40", CubeListBuilder.create().texOffs(84, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(4.5922F, 0.0F, -11.0866F, 0.0F, 2.7489F, 0.0F));
		PartDefinition orbit2_r41 = orbit2.addOrReplaceChild("orbit2_r41", CubeListBuilder.create().texOffs(96, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -12.0F, 0.0F, 3.1416F, 0.0F));
		PartDefinition orbit2_r42 = orbit2.addOrReplaceChild("orbit2_r42", CubeListBuilder.create().texOffs(108, 64).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-4.5922F, 0.0F, -11.0866F, 0.0F, 3.5343F, 0.0F));
		PartDefinition orbit2_r43 = orbit2.addOrReplaceChild("orbit2_r43", CubeListBuilder.create().texOffs(0, 66).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-8.4853F, 0.0F, -8.4853F, 0.0F, 3.927F, 0.0F));
		PartDefinition orbit2_r44 = orbit2.addOrReplaceChild("orbit2_r44", CubeListBuilder.create().texOffs(12, 66).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-11.0866F, 0.0F, -4.5922F, 0.0F, 4.3197F, 0.0F));
		PartDefinition orbit2_r45 = orbit2.addOrReplaceChild("orbit2_r45", CubeListBuilder.create().texOffs(24, 66).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition orbit2_r46 = orbit2.addOrReplaceChild("orbit2_r46", CubeListBuilder.create().texOffs(36, 66).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-11.0866F, 0.0F, 4.5922F, 0.0F, 5.1051F, 0.0F));
		PartDefinition orbit2_r47 = orbit2.addOrReplaceChild("orbit2_r47", CubeListBuilder.create().texOffs(48, 66).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-8.4853F, 0.0F, 8.4853F, 0.0F, 5.4978F, 0.0F));
		PartDefinition orbit2_r48 = orbit2.addOrReplaceChild("orbit2_r48", CubeListBuilder.create().texOffs(60, 66).addBox(-2.5F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(-0.38F)),
				PartPose.offsetAndRotation(-4.5922F, 0.0F, 11.0866F, 0.0F, 5.8905F, 0.0F));
		PartDefinition orbit2e = orbit2.addOrReplaceChild("orbit2e", CubeListBuilder.create().texOffs(120, 58).addBox(-1.0F, -1.0F, 11.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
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