package net.minecraft.client.renderer.entity.model;

import com.google.common.collect.ImmutableList;

import fun.rockstarity.api.waveycapes.elytra.ElytraPhysicsTransformations;
import net.minecraft.client.entity.player.AbstractClientPlayerEntity;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.vector.Vector3d;

public class ElytraModel<T extends LivingEntity> extends AgeableModel<T> {
    private final ModelRenderer rightWing;
    private final ModelRenderer leftWing = new ModelRenderer(this, 22, 0);

    public ElytraModel() {
        this.leftWing.addBox(-10.0F, 0.0F, 0.0F, 10.0F, 20.0F, 2.0F, 1.0F);
        this.rightWing = new ModelRenderer(this, 22, 0);
        this.rightWing.mirror = true;
        this.rightWing.addBox(0.0F, 0.0F, 0.0F, 10.0F, 20.0F, 2.0F, 1.0F);
    }

    protected Iterable<ModelRenderer> getHeadParts() {
        return ImmutableList.of();
    }

    protected Iterable<ModelRenderer> getBodyParts() {
        return ImmutableList.of(this.leftWing, this.rightWing);
    }

    public void setRotationAngles(T entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float f = 0.2617994F;
        float f1 = -0.2617994F;
        float f2 = 0.0F;
        float f3 = 0.0F;

        if (entityIn.isElytraFlying()) {
            float f4 = 1.0F;
            Vector3d motion = entityIn.getMotion();

            if (motion.y < 0.0D) {
                Vector3d normalizedMotion = motion.normalize();
                f4 = 1.0F - (float) Math.pow(-normalizedMotion.y, 1.5D);
            }

            f = f4 * 0.34906584F + (1.0F - f4) * f;
            f1 = f4 * (-(float) Math.PI / 2F) + (1.0F - f4) * f1;
        } else if (entityIn.isCrouching()) {
            f = ((float) Math.PI * 2F / 9F);
            f1 = (-(float) Math.PI / 4F);
            f2 = 3.0F;
            f3 = 0.08726646F;
        }

        this.leftWing.rotationPointX = 5.0F;
        this.leftWing.rotationPointY = f2;

        if (entityIn instanceof AbstractClientPlayerEntity) {
            AbstractClientPlayerEntity player = (AbstractClientPlayerEntity) entityIn;
            player.rotateElytraX = (float) ((double) player.rotateElytraX + (double) (f - player.rotateElytraX) * 0.1D);
            player.rotateElytraY = (float) ((double) player.rotateElytraY + (double) (f3 - player.rotateElytraY) * 0.1D);
            player.rotateElytraZ = (float) ((double) player.rotateElytraZ + (double) (f1 - player.rotateElytraZ) * 0.1D);
            this.leftWing.rotateAngleX = player.rotateElytraX;
            this.leftWing.rotateAngleY = player.rotateElytraY;
            this.leftWing.rotateAngleZ = player.rotateElytraZ;

        } else {
            this.leftWing.rotateAngleX = f;
            this.leftWing.rotateAngleZ = f1;
            this.leftWing.rotateAngleY = f3;
        }

        this.rightWing.rotationPointX = -this.leftWing.rotationPointX;
        this.rightWing.rotateAngleY = -this.leftWing.rotateAngleY;
        this.rightWing.rotationPointY = this.leftWing.rotationPointY;
        this.rightWing.rotateAngleX = this.leftWing.rotateAngleX;
        this.rightWing.rotateAngleZ = -this.leftWing.rotateAngleZ;
    }
}

