package net.mirrorloong.chineseweapons.client.model;

// Made with Blockbench 5.2.1
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.mirrorloong.chineseweapons.ChineseweaponsMod;
import net.mirrorloong.chineseweapons.client.animation.traction_trebuchetAnimation;
import net.mirrorloong.chineseweapons.entity.TractionTrebuchetEntity;

public class Modeltraction_trebuchet<T extends Entity> extends HierarchicalModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(new ResourceLocation(ChineseweaponsMod.MODID, "traction_trebuchet"), "main");
	private final ModelPart root;
	private final ModelPart throw_arm;
	private final ModelPart stone_pouch;
	private final ModelPart pouch_2;
	private final ModelPart pouch_3;
	private final ModelPart rope_main;
	private final ModelPart rope;
	private final ModelPart rope2;
	private final ModelPart rope3;
	private final ModelPart wheel_front;
	private final ModelPart wheel_behind;

	public Modeltraction_trebuchet(ModelPart root) {
		this.root = root.getChild("root");
		this.throw_arm = this.root.getChild("throw_arm");
		this.stone_pouch = this.throw_arm.getChild("stone_pouch");
		this.pouch_2 = this.stone_pouch.getChild("pouch_2");
		this.pouch_3 = this.pouch_2.getChild("pouch_3");
		this.rope_main = this.throw_arm.getChild("rope_main");
		this.rope = this.rope_main.getChild("rope");
		this.rope2 = this.rope.getChild("rope2");
		this.rope3 = this.rope2.getChild("rope3");
		this.wheel_front = this.root.getChild("wheel_front");
		this.wheel_behind = this.root.getChild("wheel_behind");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create().texOffs(0, 91).addBox(-38.0F, -8.0F, 11.0F, 38.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(0, 91).addBox(-38.0F, -8.0F, 26.0F, 38.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(0, 91).addBox(-38.0F, -8.0F, -4.0F, 38.0F, 2.0F, 10.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).addBox(-40.0F, -9.0F, -20.0F, 2.0F, 9.0F, 74.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).mirror().addBox(0.0F, -9.0F, -20.0F, 2.0F, 9.0F, 74.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 0).addBox(-33.0F, -24.0F, 14.0F, 5.0F, 16.0F, 4.0F, new CubeDeformation(0.0F))
		.texOffs(36, 17).addBox(-32.0F, -87.0F, 12.0F, 5.0F, 22.0F, 8.0F, new CubeDeformation(0.0F))
		.texOffs(36, 17).mirror().addBox(-11.0F, -87.0F, 12.0F, 5.0F, 22.0F, 8.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 54).addBox(-28.0F, -22.0F, 15.0F, 6.0F, 14.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(0, 0).mirror().addBox(-10.0F, -24.0F, 14.0F, 5.0F, 16.0F, 4.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 54).mirror().addBox(-16.0F, -22.0F, 15.0F, 6.0F, 14.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 54).mirror().addBox(-17.0F, -80.0F, 15.0F, 6.0F, 14.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 54).addBox(-27.0F, -80.0F, 15.0F, 6.0F, 14.0F, 2.0F, new CubeDeformation(0.0F))
		.texOffs(28, 103).addBox(-22.0F, -81.0F, 13.0F, 6.0F, 73.0F, 6.0F, new CubeDeformation(0.0F))
		.texOffs(0, 48).addBox(-35.6F, -86.0F, 14.6F, 33.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(19.0F, 24.0F, -18.0F));

		PartDefinition throw_arm = root.addOrReplaceChild("throw_arm", CubeListBuilder.create(), PartPose.offsetAndRotation(-19.68F, -85.1536F, 16.2243F, -0.3054F, 0.0F, 0.0F));

		PartDefinition cube_r1 = throw_arm.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 35).addBox(-5.5F, -4.5F, -1.6F, 11.0F, 9.0F, 4.0F, new CubeDeformation(0.45F)), PartPose.offsetAndRotation(0.43F, -30.1533F, 19.3757F, -1.5708F, 1.0036F, -1.5708F));

		PartDefinition cube_r2 = throw_arm.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 35).addBox(-4.8F, -41.0954F, -2.6805F, 11.0F, 9.0F, 4.0F, new CubeDeformation(0.4F))
		.texOffs(0, 103).addBox(-1.3F, -45.0954F, -2.6805F, 4.0F, 80.0F, 4.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-0.02F, 1.0767F, 0.3656F, -0.5672F, 0.0F, 0.0F));

		PartDefinition cube_r3 = throw_arm.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(40, 0).addBox(-2.5F, -1.5F, -1.5F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.18F, 67.106F, -42.3414F, 0.2182F, 0.0F, 0.0F));

		PartDefinition cube_r4 = throw_arm.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(106, 0).addBox(-1.4F, -45.0954F, -2.0805F, 3.0F, 50.0F, 3.0F, new CubeDeformation(0.2F)), PartPose.offsetAndRotation(0.08F, 67.0767F, -41.6344F, -0.5672F, 0.0F, 0.0F));

		PartDefinition stone_pouch = throw_arm.addOrReplaceChild("stone_pouch", CubeListBuilder.create(), PartPose.offset(0.18F, 67.0476F, -42.1344F));

		PartDefinition cube_r5 = stone_pouch.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(67, 2).addBox(-0.5F, -11.5F, -1.0F, 0.0F, 17.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, 9.529F, 0.5F, 0.0F, 0.0F, 0.1745F));

		PartDefinition pouch_2 = stone_pouch.addOrReplaceChild("pouch_2", CubeListBuilder.create().texOffs(18, 0).addBox(1.4571F, 0.351F, -5.0F, 6.0F, 1.0F, 10.0F, new CubeDeformation(0.01F)), PartPose.offset(-4.4571F, 14.578F, 0.0F));

		PartDefinition cube_r6 = pouch_2.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(40, 6).mirror().addBox(-2.0F, -0.5F, -5.0F, 3.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(8.9571F, -0.049F, 0.0F, 0.0F, 0.0F, -0.5672F));

		PartDefinition cube_r7 = pouch_2.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(40, 6).addBox(-1.0F, -0.5F, -5.0F, 3.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-0.0429F, -0.049F, 0.0F, 0.0F, 0.0F, 0.5672F));

		PartDefinition pouch_3 = pouch_2.addOrReplaceChild("pouch_3", CubeListBuilder.create(), PartPose.offset(9.0F, 0.0F, 0.0F));

		PartDefinition cube_r8 = pouch_3.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(67, 2).mirror().addBox(-2.4544F, -12.0209F, -1.0F, 0.0F, 17.0F, 1.0F, new CubeDeformation(0.0F)).mirror(false), PartPose.offsetAndRotation(1.4571F, -5.049F, 0.5F, 0.0F, 0.0F, -0.1745F));

		PartDefinition rope_main = throw_arm.addOrReplaceChild("rope_main", CubeListBuilder.create(), PartPose.offsetAndRotation(0.43F, -27.9406F, 21.6947F, 0.3491F, 0.0F, 0.0F));

		PartDefinition rope = rope_main.addOrReplaceChild("rope", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3054F, 0.0F, 0.0F));

		PartDefinition cube_r9 = rope.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(78, 0).addBox(-3.0F, -47.5F, 15.0F, 7.0F, 38.0F, 7.0F, new CubeDeformation(0.45F))
		.texOffs(16, 54).addBox(-3.0F, -52.5F, 15.0F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.5F)), PartPose.offsetAndRotation(-0.25F, 54.5442F, -0.3707F, 0.3491F, 0.0F, 0.0F));

		PartDefinition rope2 = rope.addOrReplaceChild("rope2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 36.9085F, 12.2594F, 0.0873F, 0.0F, 0.0F));

		PartDefinition cube_r10 = rope2.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(78, 0).addBox(-3.0F, -47.5F, 15.0F, 7.0F, 36.0F, 7.0F, new CubeDeformation(0.4F)), PartPose.offsetAndRotation(-0.25F, 52.4357F, 0.0698F, 0.3491F, 0.0F, 0.0F));

		PartDefinition rope3 = rope2.addOrReplaceChild("rope3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 33.0F, 12.0F, 0.1309F, 0.0F, 0.0F));

		PartDefinition cube_r11 = rope3.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(78, 0).addBox(-3.0F, -47.5F, 15.0F, 7.0F, 32.0F, 7.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(-0.25F, 52.4357F, 0.0698F, 0.3491F, 0.0F, 0.0F));

		PartDefinition wheel_front = root.addOrReplaceChild("wheel_front", CubeListBuilder.create().texOffs(6, 11).addBox(-25.25F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F, new CubeDeformation(0.0F))
		.texOffs(6, 11).mirror().addBox(20.75F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(0, 83).addBox(-25.75F, -2.0F, -2.0F, 50.0F, 4.0F, 4.0F, new CubeDeformation(0.1F)), PartPose.offset(-18.25F, -4.0F, -11.0F));

		PartDefinition wheel_behind = root.addOrReplaceChild("wheel_behind", CubeListBuilder.create().texOffs(0, 83).addBox(-25.0F, -2.0F, -2.0F, 50.0F, 4.0F, 4.0F, new CubeDeformation(0.1F))
		.texOffs(6, 11).mirror().addBox(21.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)).mirror(false)
		.texOffs(6, 11).addBox(-24.5F, -6.0F, -6.0F, 3.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(-19.0F, -4.0F, 44.0F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.root.getAllParts().forEach(ModelPart::resetPose);
		if (!(entity instanceof TractionTrebuchetEntity trebuchet)) {
			return;
		}
		if (trebuchet.getState() == TractionTrebuchetEntity.STATE_TOWED
				&& trebuchet.isTowMoving()) {
			this.animate(trebuchet.goAnimation, traction_trebuchetAnimation.go, ageInTicks);
		} else if (trebuchet.getState() == TractionTrebuchetEntity.STATE_FIRING) {
			this.animate(trebuchet.releaseAnimation, traction_trebuchetAnimation.release, ageInTicks);
		} else if (trebuchet.loadAnimation.isStarted()) {
			this.animate(trebuchet.loadAnimation, traction_trebuchetAnimation.putboom, ageInTicks);
		} else if (trebuchet.getState() == TractionTrebuchetEntity.STATE_LOADING) {
			this.animate(trebuchet.chargeAnimation, traction_trebuchetAnimation.charge, ageInTicks);
		} else if (trebuchet.isLoaded() || !trebuchet.getPassengers().isEmpty()) {
			this.animate(trebuchet.okChargeAnimation, traction_trebuchetAnimation.ok_charge, ageInTicks);
		} else {
			this.animate(trebuchet.chargeAnimation, traction_trebuchetAnimation.charge, ageInTicks);
		}
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}