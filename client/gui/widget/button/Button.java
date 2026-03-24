package net.minecraft.client.gui.widget.button;

import com.mojang.blaze3d.matrix.MatrixStack;

import fun.rockstarity.api.IAccess;
import fun.rockstarity.api.render.animation.Animation;
import fun.rockstarity.api.render.animation.Easing;
import fun.rockstarity.api.render.ui.widgets.CustomButtonRenderer;
import lombok.Getter;
import net.minecraft.util.text.ITextComponent;

public class Button extends AbstractButton implements IAccess
{
	@Getter final Animation hoverAnim = new Animation().setEasing(Easing.EASE_OUT_BACK).setSpeed(300).setForward(false).finish();
	
    public static final Button.ITooltip field_238486_s_ = (button, matrixStack, mouseX, mouseY) ->
    {
    };
    protected final Button.IPressable onPress;
    protected final Button.ITooltip onTooltip;

    public Button(int x, int y, int width, int height, ITextComponent title, Button.IPressable pressedAction)
    {
        this(x, y, width, height, title, pressedAction, field_238486_s_);
    }

    public Button(int x, int y, int width, int height, ITextComponent title, Button.IPressable pressedAction, Button.ITooltip onTooltip)
    {
        super(x, y, width, height, title);
        this.onPress = pressedAction;
        this.onTooltip = onTooltip;
    }

    public void onPress()
    {
        this.onPress.onPress(this);
    }

    public void renderButton(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks)
    {
    	if (rock.isPanic())
    		super.renderButton(matrixStack, mouseX, mouseY, partialTicks);
    	else
    		CustomButtonRenderer.renderButton(this, matrixStack, mouseX, mouseY, partialTicks);

        if (this.isHovered())
        {
            this.renderToolTip(matrixStack, mouseX, mouseY);
        }
    }

    public void renderToolTip(MatrixStack matrixStack, int mouseX, int mouseY)
    {
        this.onTooltip.onTooltip(this, matrixStack, mouseX, mouseY);
    }

    public interface IPressable
    {
        void onPress(Button p_onPress_1_);
    }

    public interface ITooltip
    {
        void onTooltip(Button p_onTooltip_1_, MatrixStack p_onTooltip_2_, int p_onTooltip_3_, int p_onTooltip_4_);
    }
}
