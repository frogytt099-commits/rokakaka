package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.matrix.MatrixStack;

import fun.rockstarity.Rockstar;
import fun.rockstarity.api.IAccess;
import fun.rockstarity.api.events.list.render.entity.EventRenderTag;
import fun.rockstarity.api.helpers.game.Chat;
import fun.rockstarity.api.helpers.game.Server;
import fun.rockstarity.api.helpers.math.MathUtility;
import fun.rockstarity.api.helpers.render.PositionTracker;
import fun.rockstarity.api.render.color.FixColor;
import fun.rockstarity.client.modules.render.GlowESP;
import fun.rockstarity.client.modules.render.NoRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.culling.ClippingHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.item.ExperienceBottleEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.item.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.scoreboard.Score;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.LightType;
import net.optifine.reflect.Reflector;
import net.optifine.reflect.ReflectorForge;
import net.optifine.util.Either;

public abstract class EntityRenderer<T extends Entity> implements net.optifine.entity.model.IEntityRenderer, IAccess
{
    protected final EntityRendererManager renderManager;
    public float shadowSize;
    protected float shadowOpaque = 1.0F;
    private EntityType entityType = null;
    private ResourceLocation locationTextureCustom = null;

    protected EntityRenderer(EntityRendererManager renderManager)
    {
        this.renderManager = renderManager;
    }

    public final int getPackedLight(T entityIn, float partialTicks)
    {
        BlockPos blockpos = new BlockPos(entityIn.func_241842_k(partialTicks));
        return LightTexture.packLight(this.getBlockLight(entityIn, blockpos), this.func_239381_b_(entityIn, blockpos));
    }

    protected int func_239381_b_(T p_239381_1_, BlockPos p_239381_2_)
    {
        return p_239381_1_.world.getLightFor(LightType.SKY, p_239381_2_);
    }

    protected int getBlockLight(T entityIn, BlockPos partialTicks)
    {
        return entityIn.isBurning() ? 15 : entityIn.world.getLightFor(LightType.BLOCK, partialTicks);
    }

    public boolean shouldRender(T entityIn, ClippingHelper camera, double camX, double camY, double camZ)
    {
    	NoRender noRender = rock.getModules().get(NoRender.class);
    	
    	if (noRender.get() && !noRender.canRender(entityIn) && !rock.isPanic()) return false;
    	
    	if (!PositionTracker.isInView(entityIn) && noRender.get() && noRender.getOffScreen().get()) return false;
    	if (Rockstar.getInstance().getModules().get(NoRender.class).get() && Rockstar.getInstance().getModules().get(NoRender.class).getItems().get() && entityIn instanceof ExperienceBottleEntity) return false;

        if (!entityIn.isInRangeToRender3d(camX, camY, camZ))
        {
            return false;
        }
        else if (entityIn.ignoreFrustumCheck)
        {
            return true;
        } else if (entityIn instanceof PlayerEntity player && !rock.isPanic() && player.getDeathAnim().finished(false)) {
        	return false;
        }
        else
        {
            AxisAlignedBB axisalignedbb = entityIn.getRenderBoundingBox().grow(0.5D);

            if (axisalignedbb.hasNaN() || axisalignedbb.getAverageEdgeLength() == 0.0D)
            {
                axisalignedbb = new AxisAlignedBB(entityIn.getPosX() - 2.0D, entityIn.getPosY() - 2.0D, entityIn.getPosZ() - 2.0D, entityIn.getPosX() + 2.0D, entityIn.getPosY() + 2.0D, entityIn.getPosZ() + 2.0D);
            }

            return camera.isBoundingBoxInFrustum(axisalignedbb);
        }
    }

    public Vector3d getRenderOffset(T entityIn, float partialTicks)
    {
        return Vector3d.ZERO;
    }

    public void render(T entityIn, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn)
    {
    	if (GlowESP.SILENT_RENDERING) return;
        if (!Reflector.RenderNameplateEvent_Constructor.exists())
        {
            if (this.canRenderName(entityIn))
            {
                this.renderName(entityIn, entityIn.getDisplayName(), matrixStackIn, bufferIn, packedLightIn);
            }
        }
        else
        {
            Object object = Reflector.newInstance(Reflector.RenderNameplateEvent_Constructor, entityIn, entityIn.getDisplayName(), this, matrixStackIn, bufferIn, packedLightIn, partialTicks);
            Reflector.postForgeBusEvent(object);
            Object object1 = Reflector.call(object, Reflector.Event_getResult);

            if (object1 != ReflectorForge.EVENT_RESULT_DENY && (object1 == ReflectorForge.EVENT_RESULT_ALLOW || this.canRenderName(entityIn)))
            {
                ITextComponent itextcomponent = (ITextComponent)Reflector.call(object, Reflector.RenderNameplateEvent_getContent);
                this.renderName(entityIn, itextcomponent, matrixStackIn, bufferIn, packedLightIn);
            }
        }
    }

    protected boolean canRenderName(T entity)
    {
        return entity.getAlwaysRenderNameTagForRender() && entity.hasCustomName();
    }

    /**
     * Returns the location of an entity's texture.
     */
    public abstract ResourceLocation getEntityTexture(T entity);

    /**
     * Returns the font renderer from the set render manager
     */
    public FontRenderer getFontRendererFromRenderManager()
    {
        return this.renderManager.getFontRenderer();
    }

    protected void renderName(T entityIn, ITextComponent displayNameIn, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn)
    {
        double d0 = this.renderManager.squareDistanceTo(entityIn);
        boolean flag = !(d0 > 4096.0D);

        if (flag)
        {
            boolean flag1 = !entityIn.isSneaking();
            float f = entityIn.getHeight() + 0.5F;
            int i = "deadmau5".equals(displayNameIn.getString()) ? -10 : 0;
            matrixStackIn.push();
            matrixStackIn.translate(0.0D, (double)f, 0.0D);
            matrixStackIn.rotate(this.renderManager.getCameraOrientation());
            matrixStackIn.scale(-0.025F, -0.025F, 0.025F);
            Matrix4f matrix4f = matrixStackIn.getLast().getMatrix();
            float f1 = Minecraft.getInstance().getGameSettings().getTextBackgroundOpacity(entityIn instanceof LivingEntity living && !rock.isPanic() ? living.getDeathAnim().get() * 0.25f : 0.25F);
            int j = (int)(f1 * 255.0F) << 24;
            FontRenderer fontrenderer = this.getFontRendererFromRenderManager();

            if (!rock.isPanic()) {
            	  if (displayNameIn.getString().contains("Я раздаю донат")) {
              		displayNameIn = new StringTextComponent("Я просто");
              	}
              	
              	if (displayNameIn.getString().contains("и токены")) {
              		displayNameIn = new StringTextComponent("ебаный пидорас");
              	}
            }
        	
            float f2 = (float)(-fontrenderer.getStringPropertyWidth(displayNameIn) / 2);
            
            if (!(entityIn instanceof PlayerEntity) || !new EventRenderTag(displayNameIn.getString(), entityIn).hook().isCancel()) {
            	fontrenderer.func_243247_a(displayNameIn, f2, (float)i, 553648127, false, matrix4f, bufferIn, flag1, j, packedLightIn);

                if (flag1)
                {
                    fontrenderer.func_243247_a(displayNameIn, f2, (float)i, new FixColor(-1).alpha(entityIn instanceof LivingEntity living && !rock.isPanic() ?
                    		Math.max(living.getDeathAnim().get(), 0.02) : 1).getRGB(), false, matrix4f, bufferIn, false, 0, packedLightIn);
                }
            }
            
            if (Server.isServerForHPFix()) {
                Score score = mc.world.getScoreboard().getOrCreateScore(entityIn.getScoreboardName(), mc.world.getScoreboard().getObjectiveInDisplaySlot(2));
            	entityIn.setRealHealth(score.getScorePoints());
            }
            
            if (Server.isRW() && displayNameIn.getString().contains("§c❤")) {
            	entityIn.setRealHealth(Float.parseFloat(displayNameIn.getString().replace("§r", "").replace("§c❤", "")));
            }
            
            matrixStackIn.pop();
        }
    }

    public EntityRendererManager getRenderManager()
    {
        return this.renderManager;
    }

    public Either<EntityType, TileEntityType> getType()
    {
        return this.entityType == null ? null : Either.makeLeft(this.entityType);
    }

    public void setType(Either<EntityType, TileEntityType> p_setType_1_)
    {
        this.entityType = p_setType_1_.getLeft().get();
    }

    public ResourceLocation getLocationTextureCustom()
    {
        return this.locationTextureCustom;
    }

    public void setLocationTextureCustom(ResourceLocation p_setLocationTextureCustom_1_)
    {
        this.locationTextureCustom = p_setLocationTextureCustom_1_;
    }
}
