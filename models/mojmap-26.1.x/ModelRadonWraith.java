// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

public class ModelRadonWraith<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			new ResourceLocation("modid", "radonwraith"), "main");
	private final ModelPart wraith;
	private final ModelPart body;
	private final ModelPart robe;
	private final ModelPart robe2;
	private final ModelPart robe3;
	private final ModelPart head;
	private final ModelPart hood;
	private final ModelPart arm_r;
	private final ModelPart arm_r2;
	private final ModelPart arm_l;
	private final ModelPart arm_l2;

	public ModelRadonWraith(ModelPart root) {
		this.wraith = root.getChild("wraith");
		this.body = this.wraith.getChild("body");
		this.robe = this.body.getChild("robe");
		this.robe2 = this.robe.getChild("robe2");
		this.robe3 = this.robe2.getChild("robe3");
		this.head = this.body.getChild("head");
		this.hood = this.head.getChild("hood");
		this.arm_r = this.body.getChild("arm_r");
		this.arm_r2 = this.arm_r.getChild("arm_r2");
		this.arm_l = this.body.getChild("arm_l");
		this.arm_l2 = this.arm_l.getChild("arm_l2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition wraith = partdefinition.addOrReplaceChild("wraith", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = wraith.addOrReplaceChild("body", CubeListBuilder.create().texOffs(68, 0).addBox(-4.0F, -9.0F, -3.0F, 8.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 28).addBox(-5.0F, -10.0F, -3.5F, 10.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(116, 28).addBox(-1.5F, -7.0F, -3.6F, 3.0F, 3.0F, 1.0F, new CubeDeformation(-0.3F)).texOffs(12, 39).addBox(-3.5F, -5.0F, -3.4F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)).texOffs(28, 39).addBox(-3.5F, -2.6F, -3.4F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)).texOffs(44, 39).addBox(-3.5F, -0.4F, -3.4F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)), PartPose.offsetAndRotation(0.0F, -16.0F, 0.0F, 0.1396F, 0.0F, 0.0F));

		PartDefinition robe = body.addOrReplaceChild("robe", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -4.0F, 10.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1047F, 0.0F, 0.0F));

		PartDefinition robe2 = robe.addOrReplaceChild("robe2", CubeListBuilder.create().texOffs(96, 0).addBox(-4.0F, 0.0F, -3.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.5F, 0.1396F, 0.0F, 0.0F));

		PartDefinition robe3 = robe2.addOrReplaceChild("robe3", CubeListBuilder.create().texOffs(96, 16).addBox(-2.5F, 0.0F, -2.0F, 5.0F, 7.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 1.0F, 0.1745F, 0.0F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 16).addBox(-3.0F, -6.6F, -4.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(0, 39).addBox(-2.4F, -5.0F, -4.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(6, 39).addBox(0.4F, -5.0F, -4.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(34, 28).addBox(-4.5F, -9.0F, -3.0F, 9.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, -1.0F));

		PartDefinition hood = head.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(68, 28).addBox(-3.0F, -1.0F, 0.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.12F)).texOffs(92, 28).addBox(-2.0F, 0.0F, 5.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(0.0F, -8.0F, 3.0F, -0.5236F, 0.0F, 0.0F));

		PartDefinition arm_r = body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(64, 16).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.0F, -8.0F, 0.0F, -0.6981F, 0.0F, 0.1745F));

		PartDefinition arm_r2 = arm_r.addOrReplaceChild("arm_r2", CubeListBuilder.create().texOffs(24, 16).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.5934F, 0.0F, 0.0F));

		PartDefinition arm_r2_r1 = arm_r2.addOrReplaceChild("arm_r2_r1", CubeListBuilder.create().texOffs(124, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-1.3F, 5.0F, 0.0F, -0.1745F, 0.0F, 0.1571F));

		PartDefinition arm_r2_r2 = arm_r2.addOrReplaceChild("arm_r2_r2", CubeListBuilder.create().texOffs(114, 16).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.1745F, 0.0F, 0.0F));

		PartDefinition arm_r2_r3 = arm_r2.addOrReplaceChild("arm_r2_r3", CubeListBuilder.create().texOffs(118, 16).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(1.3F, 5.0F, 0.0F, -0.1745F, 0.0F, -0.1571F));

		PartDefinition arm_l = body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(80, 16).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.0F, -8.0F, 0.0F, -0.6981F, 0.0F, -0.1745F));

		PartDefinition arm_l2 = arm_l.addOrReplaceChild("arm_l2", CubeListBuilder.create().texOffs(44, 16).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.5934F, 0.0F, 0.0F));

		PartDefinition arm_l2_r4 = arm_l2.addOrReplaceChild("arm_l2_r4", CubeListBuilder.create().texOffs(122, 16).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-1.3F, 5.0F, 0.0F, -0.1745F, 0.0F, 0.1571F));

		PartDefinition arm_l2_r5 = arm_l2.addOrReplaceChild("arm_l2_r5", CubeListBuilder.create().texOffs(108, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.1745F, 0.0F, 0.0F));

		PartDefinition arm_l2_r6 = arm_l2.addOrReplaceChild("arm_l2_r6", CubeListBuilder.create().texOffs(112, 28).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(1.3F, 5.0F, 0.0F, -0.1745F, 0.0F, -0.1571F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
			float headPitch) {
		this.head.yRot += netHeadYaw * 0.01222F;
		this.head.xRot += headPitch * 0.01222F;
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
			float red, float green, float blue, float alpha) {
		wraith.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}