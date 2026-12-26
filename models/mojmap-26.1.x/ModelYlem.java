// Made with the mod's workshop script (tools/atelier)
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

public class ModelYlem<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			new ResourceLocation("modid", "ylem"), "main");
	private final ModelPart ylem;
	private final ModelPart hips;
	private final ModelPart chest;
	private final ModelPart head;
	private final ModelPart arm_l;
	private final ModelPart fore_l;
	private final ModelPart arm_r;
	private final ModelPart fore_r;

	public ModelYlem(ModelPart root) {
		this.ylem = root.getChild("ylem");
		this.hips = this.ylem.getChild("hips");
		this.chest = this.hips.getChild("chest");
		this.head = this.chest.getChild("head");
		this.arm_l = this.chest.getChild("arm_l");
		this.fore_l = this.arm_l.getChild("fore_l");
		this.arm_r = this.chest.getChild("arm_r");
		this.fore_r = this.arm_r.getChild("fore_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition ylem = partdefinition.addOrReplaceChild("ylem", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hips = ylem.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(126, 110).addBox(-11.0F, -4.0F, -8.0F, 22.0F, 10.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(24, 0).addBox(-9.0F, 6.0F, -6.0F, 18.0F, 44.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-3.0F, 6.0F, -3.0F, 6.0F, 60.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -78.0F, 0.0F));
		PartDefinition chest = hips.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 110).addBox(-23.0F, -28.0F, -13.0F, 46.0F, 12.0F, 17.0F, new CubeDeformation(0.0F)).texOffs(56, 66).addBox(-16.0F, -18.0F, -14.0F, 32.0F, 26.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(202, 110).addBox(-7.0F, -15.0F, -14.0F, 14.0F, 14.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -26.0F, 0.0F));
		PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create().texOffs(136, 66).addBox(-6.0F, -20.0F, -8.0F, 12.0F, 20.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(246, 110).addBox(-1.0F, -20.0F, -8.6F, 2.0F, 20.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 139).addBox(-7.0F, -26.0F, -6.0F, 14.0F, 6.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -30.0F, 0.0F));
		PartDefinition arm_l = chest.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(176, 0).addBox(-7.0F, -4.0F, -7.0F, 14.0F, 30.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(31.0F, -20.0F, 0.0F));
		PartDefinition fore_l = arm_l.addOrReplaceChild("fore_l", CubeListBuilder.create().texOffs(64, 0).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 32.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, 26.0F, 0.0F));
		PartDefinition arm_r = chest.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 66).addBox(-7.0F, -4.0F, -7.0F, 14.0F, 30.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(-31.0F, -20.0F, 0.0F));
		PartDefinition fore_r = arm_r.addOrReplaceChild("fore_r", CubeListBuilder.create().texOffs(120, 0).addBox(-7.0F, 0.0F, -7.0F, 14.0F, 32.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, 26.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 256, 160);
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
			float headPitch) {
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
			float red, float green, float blue, float alpha) {
		ylem.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}
