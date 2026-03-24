package net.minecraft.client.renderer.entity.model;

import java.util.function.Function;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.IVertexBuilder;

import fun.rockstarity.api.IAccess;
import fun.rockstarity.api.events.list.render.player.EventModels;
import fun.rockstarity.client.modules.render.Cosmetics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.model.ModelHelper;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.HandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;

public class BipedModel<T extends LivingEntity> extends AgeableModel<T> implements IHasArm, IHasHead, IAccess
{
    public ModelRenderer bipedHead;

    /** The Biped's Headwear. Used for the outer layer of player skins. */
    public ModelRenderer bipedHeadwear;
    public ModelRenderer bipedBody;

    /** The Biped's Right Arm */
    public ModelRenderer bipedRightArm;

    /** The Biped's Left Arm */
    public ModelRenderer bipedLeftArm;

    /** The Biped's Right Leg */
    public ModelRenderer bipedRightLeg;

    /** The Biped's Left Leg */
    public ModelRenderer bipedLeftLeg;
    public BipedModel.ArmPose leftArmPose = BipedModel.ArmPose.EMPTY;
    public BipedModel.ArmPose rightArmPose = BipedModel.ArmPose.EMPTY;
    public boolean isSneak;
    public float swimAnimation;

    
    // Шалопай
    private final ModelRenderer rabbitBone;
	private final ModelRenderer rabbitRleg;
	private final ModelRenderer rabbitLarm;
	private final ModelRenderer rabbitRarm;
	private final ModelRenderer rabbitLleg;
	private final ModelRenderer rabbitHead;
	
	// Алёна
	private final ModelRenderer sonicBone;
	private final ModelRenderer sonicRleg;
	private final ModelRenderer sonicLleg;
	private final ModelRenderer sonicLarm;
	private final ModelRenderer sonicRarm;
	private final ModelRenderer sonicHead;
	
	// Демон
	private final ModelRenderer bone;
	private final ModelRenderer cube_r1;
	private final ModelRenderer cube_r2;
	private final ModelRenderer cube_r3;
	private final ModelRenderer cube_r4;
	private final ModelRenderer head7;
	private final ModelRenderer left_horn;
	private final ModelRenderer right_horn;
	private final ModelRenderer body7;
	private final ModelRenderer left_wing;
	private final ModelRenderer right_wing;
	private final ModelRenderer left_arm7;
	private final ModelRenderer right_arm7;
	private final ModelRenderer left_leg7;
	private final ModelRenderer left_leg1;
	private final ModelRenderer bone2;
	private final ModelRenderer bone3;
	private final ModelRenderer bone7;
	private final ModelRenderer right_leg7;
	private final ModelRenderer right_leg3;
	private final ModelRenderer bone4;
	private final ModelRenderer bone5;
	private final ModelRenderer bone6;
	
    public BipedModel(float modelSize)
    {
        this(RenderType::getEntityCutoutNoCull, modelSize, 0.0F, 64, 32);
    }

    protected BipedModel(float modelSize, float yOffsetIn, int textureWidthIn, int textureHeightIn)
    {
        this(RenderType::getEntityCutoutNoCull, modelSize, yOffsetIn, textureWidthIn, textureHeightIn);
    }

    public BipedModel(Function<ResourceLocation, RenderType> renderTypeIn, float modelSizeIn, float yOffsetIn, int textureWidthIn, int textureHeightIn)
    {
    	// Дефолт
        super(renderTypeIn, true, 16.0F, 0.0F, 2.0F, 2.0F, 24.0F);
        this.textureWidth = textureWidthIn;
        this.textureHeight = textureHeightIn;
        this.bipedHead = new ModelRenderer(this, 0, 0);
        this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, modelSizeIn);
        this.bipedHead.setRotationPoint(0.0F, 0.0F + yOffsetIn, 0.0F);
        this.bipedHeadwear = new ModelRenderer(this, 32, 0);
        this.bipedHeadwear.addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, modelSizeIn + 0.5F);
        this.bipedHeadwear.setRotationPoint(0.0F, 0.0F + yOffsetIn, 0.0F);
        this.bipedBody = new ModelRenderer(this, 16, 16);
        this.bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, modelSizeIn);
        this.bipedBody.setRotationPoint(0.0F, 0.0F + yOffsetIn, 0.0F);
        this.bipedRightArm = new ModelRenderer(this, 40, 16);
        this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, modelSizeIn);
        this.bipedRightArm.setRotationPoint(-5.0F, 2.0F + yOffsetIn, 0.0F);
        this.bipedLeftArm = new ModelRenderer(this, 40, 16);
        this.bipedLeftArm.mirror = true;
        this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, modelSizeIn);
        this.bipedLeftArm.setRotationPoint(5.0F, 2.0F + yOffsetIn, 0.0F);
        this.bipedRightLeg = new ModelRenderer(this, 0, 16);
        this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, modelSizeIn);
        this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F + yOffsetIn, 0.0F);
        this.bipedLeftLeg = new ModelRenderer(this, 0, 16);
        this.bipedLeftLeg.mirror = true;
        this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, modelSizeIn);
        this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F + yOffsetIn, 0.0F);
        
        
        // Шалопай
        (this.rabbitBone = new ModelRenderer(this)).setRotationPoint(0.0f, 24.0f, 0.0f);
		this.rabbitBone.addBox(28, 45, -5.0f, -13.0f, -5.0f, 10, 11, 8, 0.0f, false);
		(this.rabbitRleg = new ModelRenderer(this)).setRotationPoint(-3.0f, -2.0f, -1.0f);
		this.rabbitBone.addChild(this.rabbitRleg);
		this.rabbitRleg.addBox(0, 0, -2.0f, 0.0f, -2.0f, 4, 2, 4, 0.0f, false);
		(this.rabbitLarm = new ModelRenderer(this)).setRotationPoint(5.0f, -13.0f, -1.0f);
		this.setRotationAngle(this.rabbitLarm, 0.0f, 0.0f, -0.0873f);
		this.rabbitBone.addChild(this.rabbitLarm);
		this.rabbitLarm.addBox(0, 0, 0.0f, 0.0f, -2.0f, 2, 8, 4, 0.0f, false);
		(this.rabbitRarm = new ModelRenderer(this)).setRotationPoint(-5.0f, -13.0f, -1.0f);
		this.setRotationAngle(this.rabbitRarm, 0.0f, 0.0f, 0.0873f);
		this.rabbitBone.addChild(this.rabbitRarm);
		this.rabbitRarm.addBox(0, 0, -2.0f, 0.0f, -2.0f, 2, 8, 4, 0.0f, false);
		(this.rabbitLleg = new ModelRenderer(this)).setRotationPoint(3.0f, -2.0f, -1.0f);
		this.rabbitBone.addChild(this.rabbitLleg);
		this.rabbitLleg.addBox(0, 0, -2.0f, 0.0f, -2.0f, 4, 2, 4, 0.0f, false);
		(this.rabbitHead = new ModelRenderer(this)).setRotationPoint(0.0f, -14.0f, -1.0f);
		this.rabbitBone.addChild(this.rabbitHead);
		this.rabbitHead.addBox(0, 0, -3.0f, 0.0f, -4.0f, 6, 1, 6, 0.0f, false);
		this.rabbitHead.addBox(56, 0, -5.0f, -9.0f, -5.0f, 2, 3, 2, 0.0f, false);
		this.rabbitHead.addBox(56, 0, 3.0f, -9.0f, -5.0f, 2, 3, 2, 0.0f, true);
		this.rabbitHead.addBox(0, 45, -4.0f, -11.0f, -4.0f, 8, 11, 8, 0.0f, false);
		this.rabbitHead.addBox(46, 0, 1.0f, -20.0f, 0.0f, 3, 9, 1, 0.0f, false);
		this.rabbitHead.addBox(46, 0, -4.0f, -20.0f, 0.0f, 3, 9, 1, 0.0f, false);
		
		
		// Алёна 
		float off = 24;
		(this.sonicBone = new ModelRenderer(this)).setRotationPoint(0.0f, 24.0f, 0.0f);
		this.sonicBone.addBox(0, 0, -3.0f, -17.0f, -2.0f, 5, 7, 5, 0.0f, false);
		this.sonicBone.addBox(0, 22, -3.0f, -16.0f, -3.0f, 5, 5, 1, 0.0f, false);
		this.sonicBone.addBox(0, 0, -3.0f, -16.0f, 3.0f, 5, 5, 1, 0.0f, false);
		this.sonicBone.addBox(0, 0, 0.0f, -15.0f, 3.0f, 1, 1, 3, 0.0f, false);
		this.sonicBone.addBox(0, 0, -3.0f, -14.0f, 4.0f, 1, 1, 2, 0.0f, false);
		this.sonicBone.addBox(0, 0, -1.0f, -11.0f, 3.0f, 1, 1, 2, 0.0f, false);
		this.sonicBone.addBox(0, 0, 0.0f, -14.0f, 6.0f, 1, 1, 1, 0.0f, false);
		this.sonicBone.addBox(0, 0, -3.0f, -13.0f, 6.0f, 1, 1, 1, 0.0f, false);
		this.sonicBone.addBox(0, 0, -1.0f, -12.0f, 5.0f, 1, 1, 1, 0.0f, false);
		this.sonicBone.addBox(0, 0, -4.0f, -16.0f, -2.0f, 1, 5, 5, 0.0f, false);
		this.sonicBone.addBox(0, 0, 2.0f, -16.0f, -2.0f, 1, 5, 5, 0.0f, false);
		(this.sonicRleg = new ModelRenderer(this)).setRotationPoint(-3.0f, 14.0f - off, 0.5f);
		sonicBone.addChild(sonicRleg);
		this.sonicRleg.addBox(53, 54, -1.5f, 7.0f, -1.0f, 2, 1, 2, 0.0f, false);
		this.sonicRleg.addBox(0, 0, -1.0f, -1.0f, -0.5f, 1, 8, 1, 0.0f, false);
		this.sonicRleg.addBox(52, 58, -1.5f, 8.0f, -3.0f, 2, 2, 4, 0.0f, true);
		this.sonicRleg.addBox(52, 58, -2.0f, 9.0f, -2.0f, 0, 1, 1, 0.0f, false);
		(this.sonicLleg = new ModelRenderer(this)).setRotationPoint(2.0f, 14.0f - off, 0.5f);
		sonicBone.addChild(sonicLleg);
		this.sonicLleg.addBox(53, 54, -0.5f, 7.0f, -1.0f, 2, 1, 2, 0.0f, false);
		this.sonicLleg.addBox(0, 0, 0.0f, -1.0f, -0.5f, 1, 8, 1, 0.0f, false);
		this.sonicLleg.addBox(52, 58, -0.5f, 8.0f, -3.0f, 2, 2, 4, 0.0f, false);
		this.sonicLleg.addBox(52, 58, 1.5f, 9.0f, -2.0f, 0, 1, 1, 0.0f, false);
		(this.sonicLarm = new ModelRenderer(this)).setRotationPoint(3.0f, 9.0f - off, 0.5f);
		sonicBone.addChild(sonicLarm);
		this.setRotationAngle(sonicLarm, 0.0f, 0.0f, -0.0873f);
		this.sonicLarm.addBox(0, 60, -0.5f, 8.0f, -1.0f, 2, 2, 2, 0.0f, false);
		this.sonicLarm.addBox(60, 17, 0.0f, 0.0f, -0.5f, 1, 8, 1, 0.0f, false);
		(this.sonicRarm = new ModelRenderer(this)).setRotationPoint(-4.0f, 9.0f - off, 0.5f);
		sonicBone.addChild(sonicRarm);
		this.setRotationAngle(sonicRarm, 0.0f, 0.0f, 0.0873f);
		this.sonicRarm.addBox(60, 17, -1.0f, 0.0f, -0.5f, 1, 8, 1, 0.0f, false);
		this.sonicRarm.addBox(0, 60, -1.5f, 8.0f, -1.0f, 2, 2, 2, 0.0f, false);
		(this.sonicHead = new ModelRenderer(this)).setRotationPoint(-0.5f, 7.0f - off, 0.0f);
		sonicBone.addChild(sonicHead);
		this.sonicHead.addBox(36, 3, -3.5f, -7.0f, -3.0f, 7, 7, 7, 0.0f, false);
		this.sonicHead.addBox(60, 0, -0.5f, -3.0f, -4.0f, 1, 1, 1, 0.0f, false);
		this.sonicHead.addBox(0, 0, -3.5f, -4.0f, 6.0f, 3, 3, 3, 0.0f, false);
		this.sonicHead.addBox(0, 0, -3.5f, -5.0f, 4.0f, 3, 3, 2, 0.0f, false);
		this.sonicHead.addBox(0, 0, 0.5f, -6.0f, 6.0f, 3, 3, 3, 0.0f, false);
		this.sonicHead.addBox(0, 0, 0.5f, -7.0f, 4.0f, 3, 3, 2, 0.0f, false);
		this.sonicHead.addBox(0, 0, -2.5f, -9.0f, 3.0f, 3, 3, 2, 0.0f, false);
		this.sonicHead.addBox(0, 0, -2.5f, -10.0f, 5.0f, 3, 3, 3, 0.0f, false);
		
		
		// Демон
		(this.bone = new ModelRenderer(this)).setRotationPoint(0.0f, 24.0f, 0.0f);
		this.bone.setTextureOffset(0, 0).addBox(-8.0f, -12.0f, -6.0f, 16.0f, 7.0f, 12.0f, 0.0f, false);
		this.bone.setTextureOffset(44, 0).addBox(7.0f, -8.0f, -13.0f, 2.0f, 3.0f, 7.0f, 0.0f, false);
		this.bone.setTextureOffset(40, 40).addBox(-9.0f, -8.0f, -13.0f, 2.0f, 3.0f, 7.0f, 0.0f, false);
		this.bone.setTextureOffset(44, 27).addBox(-10.0f, -9.0f, -16.0f, 6.0f, 5.0f, 3.0f, 0.0f, false);
		this.bone.setTextureOffset(44, 19).addBox(4.0f, -9.0f, -16.0f, 6.0f, 5.0f, 3.0f, 0.0f, false);
		this.bone.setTextureOffset(32, 55).addBox(2.0f, -5.0f, -16.0f, 2.0f, 1.0f, 3.0f, 0.0f, false);
		this.bone.setTextureOffset(31, 19).addBox(-4.0f, -5.0f, -16.0f, 2.0f, 1.0f, 3.0f, 0.0f, false);
		this.bone.setTextureOffset(0, 41).addBox(-4.0f, -9.0f, -16.0f, 3.0f, 2.0f, 3.0f, 0.0f, false);
		this.bone.setTextureOffset(20, 39).addBox(1.0f, -9.0f, -16.0f, 3.0f, 2.0f, 3.0f, 0.0f, false);
		this.bone.setTextureOffset(0, 35).addBox(-6.0f, -8.0f, -9.0f, 3.0f, 3.0f, 3.0f, 0.0f, false);
		this.bone.setTextureOffset(22, 22).addBox(3.0f, -8.0f, -9.0f, 3.0f, 3.0f, 3.0f, 0.0f, false);
		(this.cube_r1 = new ModelRenderer(this)).setRotationPoint(0.0f, 0.0f, 0.0f);
		this.bone.addChild(this.cube_r1);
		this.setRotationAngle(this.cube_r1, 0.0f, 0.0f, 0.3491f);
		this.cube_r1.setTextureOffset(51, 39).addBox(-11.5f, -1.8f, 4.0f, 2.0f, 6.0f, 2.0f, 0.0f, false);
		this.cube_r1.setTextureOffset(8, 51).addBox(-11.5f, -1.8f, 0.0f, 2.0f, 6.0f, 2.0f, 0.0f, false);
		this.cube_r1.setTextureOffset(24, 55).addBox(-11.5f, -1.8f, -6.0f, 2.0f, 6.0f, 2.0f, 0.0f, false);
		this.cube_r1.setTextureOffset(0, 35).addBox(-12.5f, -5.8f, -6.0f, 4.0f, 4.0f, 12.0f, 0.0f, false);
		this.cube_r1.setTextureOffset(22, 23).addBox(3.3f, -13.6f, -6.0f, 5.0f, 4.0f, 12.0f, 0.0f, false);
		(this.cube_r2 = new ModelRenderer(this)).setRotationPoint(0.0f, 0.0f, 0.0f);
		this.bone.addChild(this.cube_r2);
		this.setRotationAngle(this.cube_r2, 0.0f, 0.0f, -0.3491f);
		this.cube_r2.setTextureOffset(52, 52).addBox(9.5f, -1.8f, 4.0f, 2.0f, 6.0f, 2.0f, 0.0f, false);
		this.cube_r2.setTextureOffset(16, 55).addBox(9.5f, -1.8f, 0.0f, 2.0f, 6.0f, 2.0f, 0.0f, false);
		this.cube_r2.setTextureOffset(0, 51).addBox(9.5f, -1.8f, -6.0f, 2.0f, 6.0f, 2.0f, 0.0f, false);
		this.cube_r2.setTextureOffset(20, 39).addBox(8.5f, -5.8f, -6.0f, 4.0f, 4.0f, 12.0f, 0.0f, false);
		this.cube_r2.setTextureOffset(0, 19).addBox(-8.3f, -13.6f, -6.0f, 5.0f, 4.0f, 12.0f, 0.0f, false);
		(this.cube_r3 = new ModelRenderer(this)).setRotationPoint(0.0f, 0.0f, 0.0f);
		this.bone.addChild(this.cube_r3);
		this.setRotationAngle(this.cube_r3, 0.0f, 0.0f, 0.1309f);
		this.cube_r3.setTextureOffset(0, 0).addBox(1.3f, -18.0f, -6.7f, 3.0f, 6.0f, 3.0f, 0.0f, false);
		(this.cube_r4 = new ModelRenderer(this)).setRotationPoint(0.0f, 0.0f, 0.0f);
		this.bone.addChild(this.cube_r4);
		this.setRotationAngle(this.cube_r4, 0.0f, 0.0f, -0.1309f);
		this.cube_r4.setTextureOffset(0, 19).addBox(-4.3f, -18.0f, -6.7f, 3.0f, 6.0f, 3.0f, 0.0f, false);
		(this.head7 = new ModelRenderer(this)).setRotationPoint(0.0f, -6.0f, -1.0f);
		this.head7.setTextureOffset(0, 0).addBox(-4.0f, -4.0f, -3.0f, 8.0f, 8.0f, 8.0f, 0.3f, false);
		(this.left_horn = new ModelRenderer(this)).setRotationPoint(-8.0f, 8.0f, 0.0f);
		this.head7.addChild(this.left_horn);
		this.setRotationAngle(this.left_horn, -0.3927f, 0.3927f, -0.5236f);
		this.left_horn.setTextureOffset(32, 8).addBox(13.4346f, -5.2071f, 2.7071f, 6.0f, 2.0f, 2.0f, 0.1f, false);
		this.left_horn.setTextureOffset(0, 0).addBox(17.4346f, -10.4071f, 2.7071f, 2.0f, 5.0f, 2.0f, 0.1f, false);
		(this.right_horn = new ModelRenderer(this)).setRotationPoint(8.0f, 8.0f, 0.0f);
		this.head7.addChild(this.right_horn);
		this.setRotationAngle(this.right_horn, -0.3927f, -0.3927f, 0.5236f);
		this.right_horn.setTextureOffset(32, 8).addBox(-19.4346f, -5.2071f, 2.7071f, 6.0f, 2.0f, 2.0f, 0.1f, true);
		this.right_horn.setTextureOffset(0, 0).addBox(-19.4346f, -10.4071f, 2.7071f, 2.0f, 5.0f, 2.0f, 0.1f, true);
		(this.body7 = new ModelRenderer(this)).setRotationPoint(0.5f, -0.1f, -3.5f);
		this.setRotationAngle(this.body7, 0.1745f, 0.0f, 0.0f);
		this.body7.setTextureOffset(0, 16).addBox(-4.5f, -1.7028f, 1.4696f, 8.0f, 12.0f, 4.0f, 0.0f, false);
		(this.left_wing = new ModelRenderer(this)).setRotationPoint(8.25f, -2.0f, 10.0f);
		this.body7.addChild(this.left_wing);
		this.setRotationAngle(this.left_wing, 0.0873f, -0.829f, 0.1745f);
		this.left_wing.setTextureOffset(40, 12).addBox(-7.0072f, -0.5972f, 0.7515f, 12.0f, 13.0f, 0.0f, 0.0f, false);
		(this.right_wing = new ModelRenderer(this)).setRotationPoint(-9.25f, -2.0f, 10.0f);
		this.body7.addChild(this.right_wing);
		this.setRotationAngle(this.right_wing, 0.0873f, 0.829f, -0.1745f);
		this.right_wing.setTextureOffset(40, 12).addBox(-4.9928f, -0.5972f, 0.7515f, 12.0f, 13.0f, 0.0f, 0.0f, true);
		(this.left_arm7 = new ModelRenderer(this)).setRotationPoint(5.4f, -1.25f, -2.0f);
		this.setRotationAngle(this.left_arm7, 0.0f, 0.0f, -0.2182f);
		this.left_arm7.setTextureOffset(24, 16).addBox(-1.1f, -1.05f, 0.0f, 4.0f, 14.0f, 4.0f, 0.0f, false);
		(this.right_arm7 = new ModelRenderer(this)).setRotationPoint(-5.4f, -1.25f, -2.0f);
		this.setRotationAngle(this.right_arm7, 0.0f, 0.0f, 0.2182f);
		this.right_arm7.setTextureOffset(24, 16).addBox(-2.9f, -1.05f, 0.0f, 4.0f, 14.0f, 4.0f, 0.0f, true);
		(this.left_leg7 = new ModelRenderer(this)).setRotationPoint(3.0f, 10.0f, 0.0f);
		this.left_leg7.setTextureOffset(48, 22).addBox(-3.25f, -2.25f, -1.0f, 4.0f, 9.0f, 4.0f, 0.0f, false);
		(this.left_leg1 = new ModelRenderer(this)).setRotationPoint(-1.7f, -0.1f, -3.55f);
		this.left_leg7.addChild(this.left_leg1);
		this.setRotationAngle(this.left_leg1, -0.5236f, 0.0f, 0.0f);
		this.left_leg1.setTextureOffset(34, 34).addBox(0.95f, 4.6f, 8.0511f, 3.0f, 5.0f, 3.0f, 0.0f, false);
		(this.bone2 = new ModelRenderer(this)).setRotationPoint(1.4f, 15.0f, 0.25f);
		this.left_leg1.addChild(this.bone2);
		this.setRotationAngle(this.bone2, 0.5236f, 0.0f, 0.0f);
		this.bone2.setTextureOffset(26, 0).addBox(-0.7f, -1.15f, 9.3f, 4.0f, 2.0f, 4.0f, 0.0f, false);
		this.bone2.setTextureOffset(40, 0).addBox(-0.7f, -1.15f, 7.3f, 4.0f, 2.0f, 2.0f, 0.0f, false);
		(this.bone3 = new ModelRenderer(this)).setRotationPoint(-1.0f, 0.0f, -2.0f);
		this.left_leg1.addChild(this.bone3);
		this.setRotationAngle(this.bone3, 0.0f, -0.0873f, -0.2618f);
		(this.bone7 = new ModelRenderer(this)).setRotationPoint(1.9f, 12.0f, 0.25f);
		this.bone3.addChild(this.bone7);
		this.bone7.setTextureOffset(16, 34).addBox(-0.7911f, -10.1159f, 8.0029f, 4.0f, 4.0f, 5.0f, 0.0f, false);
		this.bone7.setTextureOffset(0, 32).addBox(-0.7911f, -15.1159f, 4.0029f, 4.0f, 9.0f, 4.0f, 0.0f, false);
		(this.right_leg7 = new ModelRenderer(this)).setRotationPoint(-3.0f, 10.0f, 0.0f);
		this.right_leg7.setTextureOffset(48, 22).addBox(-0.75f, -2.25f, -1.0f, 4.0f, 9.0f, 4.0f, 0.0f, true);
		(this.right_leg3 = new ModelRenderer(this)).setRotationPoint(1.7f, -0.1f, -3.55f);
		this.right_leg7.addChild(this.right_leg3);
		this.setRotationAngle(this.right_leg3, -0.5236f, 0.0f, 0.0f);
		this.right_leg3.setTextureOffset(34, 34).addBox(-3.95f, 4.6f, 8.0511f, 3.0f, 5.0f, 3.0f, 0.0f, true);
		(this.bone4 = new ModelRenderer(this)).setRotationPoint(-1.4f, 15.0f, 0.25f);
		this.right_leg3.addChild(this.bone4);
		this.setRotationAngle(this.bone4, 0.5236f, 0.0f, 0.0f);
		this.bone4.setTextureOffset(26, 0).addBox(-3.3f, -1.15f, 9.3f, 4.0f, 2.0f, 4.0f, 0.0f, true);
		this.bone4.setTextureOffset(40, 0).addBox(-3.3f, -1.15f, 7.3f, 4.0f, 2.0f, 2.0f, 0.0f, true);
		(this.bone5 = new ModelRenderer(this)).setRotationPoint(1.0f, 0.0f, -2.0f);
		this.right_leg3.addChild(this.bone5);
		this.setRotationAngle(this.bone5, 0.0f, 0.0873f, 0.2618f);
		(this.bone6 = new ModelRenderer(this)).setRotationPoint(-1.9f, 12.0f, 0.25f);
		this.bone5.addChild(this.bone6);
		this.bone6.setTextureOffset(16, 34).addBox(-3.2089f, -10.1159f, 8.0029f, 4.0f, 4.0f, 5.0f, 0.0f, true);
		this.bone6.setTextureOffset(0, 32).addBox(-3.2089f, -15.1159f, 4.0029f, 4.0f, 9.0f, 4.0f, 0.0f, true);
		
		
    }
    
    protected Iterable<ModelRenderer> getHeadParts()
    {
        return ImmutableList.of(this.bipedHead);
    }

    protected Iterable<ModelRenderer> getBodyParts()
    {
        return ImmutableList.of(this.bipedBody, this.bipedRightArm, this.bipedLeftArm, this.bipedRightLeg, this.bipedLeftLeg, this.bipedHeadwear);
    }

    public void setLivingAnimations(T entityIn, float limbSwing, float limbSwingAmount, float partialTick)
    {
        this.swimAnimation = entityIn.getSwimAnimation(partialTick);
        super.setLivingAnimations(entityIn, limbSwing, limbSwingAmount, partialTick);
    }

    private int model;
    
    /**
     * Sets this entity's model rotation angles
     */
    public void setRotationAngles(T entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch)
    {
    	this.bipedBody.rotateAngleZ = 0;
    	this.bipedRightLeg.rotationPointX = -2;
    	this.bipedLeftLeg.rotationPointX = 2;
    	this.bipedHead.rotateAngleZ = 0;
    	
    	boolean flag = entityIn.getTicksElytraFlying() > 4;
        boolean flag1 = entityIn.isActualySwimming();
        
        this.bipedHead.rotateAngleY = netHeadYaw * ((float)Math.PI / 180F);

        if (flag)
        {
            this.bipedHead.rotateAngleX = (-(float)Math.PI / 4F);
        }
        else if (this.swimAnimation > 0.0F)
        {
            if (flag1)
            {
                this.bipedHead.rotateAngleX = this.rotLerpRad(this.swimAnimation, this.bipedHead.rotateAngleX, (-(float)Math.PI / 4F));
            }
            else
            {
                this.bipedHead.rotateAngleX = this.rotLerpRad(this.swimAnimation, this.bipedHead.rotateAngleX, headPitch * ((float)Math.PI / 180F));
            }
        }
        else
        {
            this.bipedHead.rotateAngleX = headPitch * ((float)Math.PI / 180F);
        }

        this.bipedBody.rotateAngleY = 0.0F;
        this.bipedRightArm.rotationPointZ = 0.0F;
        this.bipedRightArm.rotationPointX = -5.0F;
        this.bipedLeftArm.rotationPointZ = 0.0F;
        this.bipedLeftArm.rotationPointX = 5.0F;
        float f = 1.0F;
        if (flag)
        {
            f = (float)entityIn.getMotion().lengthSquared();
            f = f / 0.2F;
            f = f * f * f;
        }

        if (f < 1.0F)
        {
            f = 1.0F;
        }

        this.bipedRightArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F / f;
        this.bipedLeftArm.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F / f;
        this.bipedRightArm.rotateAngleZ = 0.0F;
        this.bipedLeftArm.rotateAngleZ = 0.0F;
        this.bipedRightLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount / f;
        this.bipedLeftLeg.rotateAngleX = MathHelper.cos(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount / f;
        this.bipedRightLeg.rotateAngleY = 0.0F;
        this.bipedLeftLeg.rotateAngleY = 0.0F;
        this.bipedRightLeg.rotateAngleZ = 0.0F;
        this.bipedLeftLeg.rotateAngleZ = 0.0F;

        if (this.isSitting)
        {
            this.bipedRightArm.rotateAngleX += (-(float)Math.PI / 5F);
            this.bipedLeftArm.rotateAngleX += (-(float)Math.PI / 5F);
            this.bipedRightLeg.rotateAngleX = -1.4137167F;
            this.bipedRightLeg.rotateAngleY = ((float)Math.PI / 10F);
            this.bipedRightLeg.rotateAngleZ = 0.07853982F;
            this.bipedLeftLeg.rotateAngleX = -1.4137167F;
            this.bipedLeftLeg.rotateAngleY = (-(float)Math.PI / 10F);
            this.bipedLeftLeg.rotateAngleZ = -0.07853982F;
        }

        this.bipedRightArm.rotateAngleY = 0.0F;
        this.bipedLeftArm.rotateAngleY = 0.0F;
        boolean flag2 = entityIn.getPrimaryHand() == HandSide.RIGHT;
        boolean flag3 = flag2 ? this.leftArmPose.func_241657_a_() : this.rightArmPose.func_241657_a_();

        if (flag2 != flag3)
        {
            this.func_241655_c_(entityIn);
            this.func_241654_b_(entityIn);
        }
        else
        {
            this.func_241654_b_(entityIn);
            this.func_241655_c_(entityIn);
        }

        this.func_230486_a_(entityIn, ageInTicks);

        if (this.isSneak)
        {
            this.bipedBody.rotateAngleX = 0.5F;
            this.bipedRightArm.rotateAngleX += 0.4F;
            this.bipedLeftArm.rotateAngleX += 0.4F;
            this.bipedRightLeg.rotationPointZ = 4.0F;
            this.bipedLeftLeg.rotationPointZ = 4.0F;
            this.bipedRightLeg.rotationPointY = 12.2F;
            this.bipedLeftLeg.rotationPointY = 12.2F;
            this.bipedHead.rotationPointY = 4.2F;
            this.bipedBody.rotationPointY = 3.2F;
            this.bipedLeftArm.rotationPointY = 5.2F;
            this.bipedRightArm.rotationPointY = 5.2F;
        }
        else
        {
            this.bipedBody.rotateAngleX = 0.0F;
            this.bipedRightLeg.rotationPointZ = 0.1F;
            this.bipedLeftLeg.rotationPointZ = 0.1F;
            this.bipedRightLeg.rotationPointY = 12.0F;
            this.bipedLeftLeg.rotationPointY = 12.0F;
            this.bipedHead.rotationPointY = 0.0F;
            this.bipedBody.rotationPointY = 0.0F;
            this.bipedLeftArm.rotationPointY = 2.0F;
            this.bipedRightArm.rotationPointY = 2.0F;
        }

        ModelHelper.func_239101_a_(this.bipedRightArm, this.bipedLeftArm, ageInTicks);

        if (this.swimAnimation > 0.0F)
        {
            float f1 = limbSwing % 26.0F;
            HandSide handside = this.getMainHand(entityIn);
            float f2 = handside == HandSide.RIGHT && this.swingProgress > 0.0F ? 0.0F : this.swimAnimation;
            float f3 = handside == HandSide.LEFT && this.swingProgress > 0.0F ? 0.0F : this.swimAnimation;

            if (f1 < 14.0F)
            {
                this.bipedLeftArm.rotateAngleX = this.rotLerpRad(f3, this.bipedLeftArm.rotateAngleX, 0.0F);
                this.bipedRightArm.rotateAngleX = MathHelper.lerp(f2, this.bipedRightArm.rotateAngleX, 0.0F);
                this.bipedLeftArm.rotateAngleY = this.rotLerpRad(f3, this.bipedLeftArm.rotateAngleY, (float)Math.PI);
                this.bipedRightArm.rotateAngleY = MathHelper.lerp(f2, this.bipedRightArm.rotateAngleY, (float)Math.PI);
                this.bipedLeftArm.rotateAngleZ = this.rotLerpRad(f3, this.bipedLeftArm.rotateAngleZ, (float)Math.PI + 1.8707964F * this.getArmAngleSq(f1) / this.getArmAngleSq(14.0F));
                this.bipedRightArm.rotateAngleZ = MathHelper.lerp(f2, this.bipedRightArm.rotateAngleZ, (float)Math.PI - 1.8707964F * this.getArmAngleSq(f1) / this.getArmAngleSq(14.0F));
            }
            else if (f1 >= 14.0F && f1 < 22.0F)
            {
                float f6 = (f1 - 14.0F) / 8.0F;
                this.bipedLeftArm.rotateAngleX = this.rotLerpRad(f3, this.bipedLeftArm.rotateAngleX, ((float)Math.PI / 2F) * f6);
                this.bipedRightArm.rotateAngleX = MathHelper.lerp(f2, this.bipedRightArm.rotateAngleX, ((float)Math.PI / 2F) * f6);
                this.bipedLeftArm.rotateAngleY = this.rotLerpRad(f3, this.bipedLeftArm.rotateAngleY, (float)Math.PI);
                this.bipedRightArm.rotateAngleY = MathHelper.lerp(f2, this.bipedRightArm.rotateAngleY, (float)Math.PI);
                this.bipedLeftArm.rotateAngleZ = this.rotLerpRad(f3, this.bipedLeftArm.rotateAngleZ, 5.012389F - 1.8707964F * f6);
                this.bipedRightArm.rotateAngleZ = MathHelper.lerp(f2, this.bipedRightArm.rotateAngleZ, 1.2707963F + 1.8707964F * f6);
            }
            else if (f1 >= 22.0F && f1 < 26.0F)
            {
                float f4 = (f1 - 22.0F) / 4.0F;
                this.bipedLeftArm.rotateAngleX = this.rotLerpRad(f3, this.bipedLeftArm.rotateAngleX, ((float)Math.PI / 2F) - ((float)Math.PI / 2F) * f4);
                this.bipedRightArm.rotateAngleX = MathHelper.lerp(f2, this.bipedRightArm.rotateAngleX, ((float)Math.PI / 2F) - ((float)Math.PI / 2F) * f4);
                this.bipedLeftArm.rotateAngleY = this.rotLerpRad(f3, this.bipedLeftArm.rotateAngleY, (float)Math.PI);
                this.bipedRightArm.rotateAngleY = MathHelper.lerp(f2, this.bipedRightArm.rotateAngleY, (float)Math.PI);
                this.bipedLeftArm.rotateAngleZ = this.rotLerpRad(f3, this.bipedLeftArm.rotateAngleZ, (float)Math.PI);
                this.bipedRightArm.rotateAngleZ = MathHelper.lerp(f2, this.bipedRightArm.rotateAngleZ, (float)Math.PI);
            }

            float f7 = 0.3F;
            float f5 = 0.33333334F;
            this.bipedLeftLeg.rotateAngleX = MathHelper.lerp(this.swimAnimation, this.bipedLeftLeg.rotateAngleX, 0.3F * MathHelper.cos(limbSwing * 0.33333334F + (float)Math.PI));
            this.bipedRightLeg.rotateAngleX = MathHelper.lerp(this.swimAnimation, this.bipedRightLeg.rotateAngleX, 0.3F * MathHelper.cos(limbSwing * 0.33333334F));
        }

        this.bipedHeadwear.copyModelAngles(this.bipedHead);
        
        EventModels eventModels = new EventModels(entityIn, bipedHead, bipedHeadwear, bipedBody, bipedRightArm, bipedLeftArm, bipedRightLeg, bipedLeftLeg, limbSwingAmount).hook();
        
        model = rock.getModules().get(Cosmetics.class).getModel(entityIn);
        		
        if (model == 1) {
    		GlStateManager.pushMatrix();
			GlStateManager.scaled(1.25, 1.25, 1.25);
			GlStateManager.translated(0.0, -0.3, 0.0);
			this.rabbitHead.copyModelRotation(this.bipedHead);
			this.rabbitLarm.copyModelRotation(this.bipedLeftArm);
			this.rabbitRarm.copyModelRotation(this.bipedRightArm);
			this.rabbitRleg.copyModelRotation(this.bipedRightLeg);
			this.rabbitLleg.copyModelRotation(this.bipedLeftLeg);
			GlStateManager.popMatrix();
    	} else if (model == 2) {
			this.head7.copyModelRotation(this.bipedHead);
			this.left_arm7.copyModelRotation(this.bipedLeftArm);
			this.right_arm7.copyModelRotation(this.bipedRightArm);
			this.right_leg7.copyModelRotation(this.bipedRightLeg);
			this.left_leg7.copyModelRotation(this.bipedLeftLeg);
    	} else if (model == 3) {
    		GlStateManager.pushMatrix();
			GlStateManager.scaled(1.3, 1.3, 1.3);
			GlStateManager.translated(0.0, -0.35, 0.0);
			this.sonicHead.copyModelRotation(this.bipedHead);
			this.sonicLarm.copyModelRotation(this.bipedLeftArm);
			this.sonicRarm.copyModelRotation(this.bipedRightArm);
			this.sonicRleg.copyModelRotation(this.bipedRightLeg);
			this.sonicLleg.copyModelRotation(this.bipedLeftLeg);
			GlStateManager.popMatrix();

    	}
    }
    
    @Override
    public void render(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
    	if (model == 1)
    		this.rabbitBone.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
    	else if (model == 2) {
            this.head7.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
            this.body7.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
            this.left_wing.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
            this.right_wing.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
            this.left_arm7.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
            this.right_arm7.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
            this.left_leg7.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
            this.right_leg7.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
    	} else if (model == 3) {
			matrixStackIn.push();
			matrixStackIn.scale(1.3f, 1.3f, 1.3f);
			matrixStackIn.translate(0.0, -0.35, 0.0);
    		this.sonicBone.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn);
    		matrixStackIn.pop();
    	} else
    		super.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
    }

    private void func_241654_b_(T p_241654_1_)
    {
        switch (this.rightArmPose)
        {
            case EMPTY:
                this.bipedRightArm.rotateAngleY = 0.0F;
                break;

            case BLOCK:
                this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX * 0.5F - 0.9424779F;
                this.bipedRightArm.rotateAngleY = (-(float)Math.PI / 6F);
                break;

            case ITEM:
                this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX * 0.5F - ((float)Math.PI / 10F);
                this.bipedRightArm.rotateAngleY = 0.0F;
                break;

            case THROW_SPEAR:
                this.bipedRightArm.rotateAngleX = this.bipedRightArm.rotateAngleX * 0.5F - (float)Math.PI;
                this.bipedRightArm.rotateAngleY = 0.0F;
                break;

            case BOW_AND_ARROW:
                this.bipedRightArm.rotateAngleY = -0.1F + this.bipedHead.rotateAngleY;
                this.bipedLeftArm.rotateAngleY = 0.1F + this.bipedHead.rotateAngleY + 0.4F;
                this.bipedRightArm.rotateAngleX = (-(float)Math.PI / 2F) + this.bipedHead.rotateAngleX;
                this.bipedLeftArm.rotateAngleX = (-(float)Math.PI / 2F) + this.bipedHead.rotateAngleX;
                break;

            case CROSSBOW_CHARGE:
                ModelHelper.func_239102_a_(this.bipedRightArm, this.bipedLeftArm, p_241654_1_, true);
                break;

            case CROSSBOW_HOLD:
                ModelHelper.func_239104_a_(this.bipedRightArm, this.bipedLeftArm, this.bipedHead, true);
        }
    }

    private void func_241655_c_(T p_241655_1_)
    {
        switch (this.leftArmPose)
        {
            case EMPTY:
                this.bipedLeftArm.rotateAngleY = 0.0F;
                break;

            case BLOCK:
                this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX * 0.5F - 0.9424779F;
                this.bipedLeftArm.rotateAngleY = ((float)Math.PI / 6F);
                break;

            case ITEM:
                this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX * 0.5F - ((float)Math.PI / 10F);
                this.bipedLeftArm.rotateAngleY = 0.0F;
                break;

            case THROW_SPEAR:
                this.bipedLeftArm.rotateAngleX = this.bipedLeftArm.rotateAngleX * 0.5F - (float)Math.PI;
                this.bipedLeftArm.rotateAngleY = 0.0F;
                break;

            case BOW_AND_ARROW:
                this.bipedRightArm.rotateAngleY = -0.1F + this.bipedHead.rotateAngleY - 0.4F;
                this.bipedLeftArm.rotateAngleY = 0.1F + this.bipedHead.rotateAngleY;
                this.bipedRightArm.rotateAngleX = (-(float)Math.PI / 2F) + this.bipedHead.rotateAngleX;
                this.bipedLeftArm.rotateAngleX = (-(float)Math.PI / 2F) + this.bipedHead.rotateAngleX;
                break;

            case CROSSBOW_CHARGE:
                ModelHelper.func_239102_a_(this.bipedRightArm, this.bipedLeftArm, p_241655_1_, false);
                break;

            case CROSSBOW_HOLD:
                ModelHelper.func_239104_a_(this.bipedRightArm, this.bipedLeftArm, this.bipedHead, false);
        }
    }

    protected void func_230486_a_(T p_230486_1_, float p_230486_2_)
    {
        if (!(this.swingProgress <= 0.0F))
        {
            HandSide handside = this.getMainHand(p_230486_1_);
            ModelRenderer modelrenderer = this.getArmForSide(handside);
            float f = this.swingProgress;
            this.bipedBody.rotateAngleY = MathHelper.sin(MathHelper.sqrt(f) * ((float)Math.PI * 2F)) * 0.2F;

            if (handside == HandSide.LEFT)
            {
                this.bipedBody.rotateAngleY *= -1.0F;
            }

            this.bipedRightArm.rotationPointZ = MathHelper.sin(this.bipedBody.rotateAngleY) * 5.0F;
            this.bipedRightArm.rotationPointX = -MathHelper.cos(this.bipedBody.rotateAngleY) * 5.0F;
            this.bipedLeftArm.rotationPointZ = -MathHelper.sin(this.bipedBody.rotateAngleY) * 5.0F;
            this.bipedLeftArm.rotationPointX = MathHelper.cos(this.bipedBody.rotateAngleY) * 5.0F;
            this.bipedRightArm.rotateAngleY += this.bipedBody.rotateAngleY;
            this.bipedLeftArm.rotateAngleY += this.bipedBody.rotateAngleY;
            this.bipedLeftArm.rotateAngleX += this.bipedBody.rotateAngleY;
            f = 1.0F - this.swingProgress;
            f = f * f;
            f = f * f;
            f = 1.0F - f;
            float f1 = MathHelper.sin(f * (float)Math.PI);
            float f2 = MathHelper.sin(this.swingProgress * (float)Math.PI) * -(this.bipedHead.rotateAngleX - 0.7F) * 0.75F;
            modelrenderer.rotateAngleX = (float)((double)modelrenderer.rotateAngleX - ((double)f1 * 1.2D + (double)f2));
            modelrenderer.rotateAngleY += this.bipedBody.rotateAngleY * 2.0F;
            modelrenderer.rotateAngleZ += MathHelper.sin(this.swingProgress * (float)Math.PI) * -0.4F;
        }
    }

    protected float rotLerpRad(float angleIn, float maxAngleIn, float mulIn)
    {
        float f = (mulIn - maxAngleIn) % ((float)Math.PI * 2F);

        if (f < -(float)Math.PI)
        {
            f += ((float)Math.PI * 2F);
        }

        if (f >= (float)Math.PI)
        {
            f -= ((float)Math.PI * 2F);
        }

        return maxAngleIn + angleIn * f;
    }

    private float getArmAngleSq(float limbSwing)
    {
        return -65.0F * limbSwing + limbSwing * limbSwing;
    }

    public void setModelAttributes(BipedModel<T> modelIn)
    {
        super.copyModelAttributesTo(modelIn);
        modelIn.leftArmPose = this.leftArmPose;
        modelIn.rightArmPose = this.rightArmPose;
        modelIn.isSneak = this.isSneak;
        modelIn.bipedHead.copyModelAngles(this.bipedHead);
        modelIn.bipedHeadwear.copyModelAngles(this.bipedHeadwear);
        modelIn.bipedBody.copyModelAngles(this.bipedBody);
        modelIn.bipedRightArm.copyModelAngles(this.bipedRightArm);
        modelIn.bipedLeftArm.copyModelAngles(this.bipedLeftArm);
        modelIn.bipedRightLeg.copyModelAngles(this.bipedRightLeg);
        modelIn.bipedLeftLeg.copyModelAngles(this.bipedLeftLeg);
    }

    public void setVisible(boolean visible)
    {
        this.bipedHead.showModel = visible;
        this.bipedHeadwear.showModel = visible;
        this.bipedBody.showModel = visible;
        this.bipedRightArm.showModel = visible;
        this.bipedLeftArm.showModel = visible;
        this.bipedRightLeg.showModel = visible;
        this.bipedLeftLeg.showModel = visible;
    }

    public void translateHand(HandSide sideIn, MatrixStack matrixStackIn)
    {
        this.getArmForSide(sideIn).translateRotate(matrixStackIn);
    }

    protected ModelRenderer getArmForSide(HandSide side)
    {
    	if (model == 1)
    		return side == HandSide.LEFT ? this.rabbitLarm : this.rabbitRarm;
    	else if (model == 3)
    		return side == HandSide.LEFT ? this.sonicLarm : this.sonicRarm;
    	else
    		return side == HandSide.LEFT ? this.bipedLeftArm : this.bipedRightArm;
    }

    public ModelRenderer getModelHead()
    {
        return this.bipedHead;
    }

    protected HandSide getMainHand(T entityIn)
    {
        HandSide handside = entityIn.getPrimaryHand();
        return entityIn.swingingHand == Hand.MAIN_HAND ? handside : handside.opposite();
    }

    public void setRotationAngle(final ModelRenderer modelRenderer, final float x, final float y, final float z) {
		modelRenderer.rotateAngleX = x;
		modelRenderer.rotateAngleY = y;
		modelRenderer.rotateAngleZ = z;
	}
    
    public static enum ArmPose
    {
        EMPTY(false),
        ITEM(false),
        BLOCK(false),
        BOW_AND_ARROW(true),
        THROW_SPEAR(false),
        CROSSBOW_CHARGE(true),
        CROSSBOW_HOLD(true);

        private final boolean field_241656_h_;

        private ArmPose(boolean p_i241257_3_)
        {
            this.field_241656_h_ = p_i241257_3_;
        }

        public boolean func_241657_a_()
        {
            return this.field_241656_h_;
        }
    }
}
