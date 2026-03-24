package net.minecraft.client.gui.screen;

import com.mojang.blaze3d.matrix.MatrixStack;

import fun.rockstarity.api.render.shaders.list.FrameFreeze;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public class DirtMessageScreen extends Screen
{
    public DirtMessageScreen(ITextComponent p_i51114_1_)
    {
        super(p_i51114_1_);
    }

    public boolean shouldCloseOnEsc()
    {
        return false;
    }

    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks)
    {
    	if (title.equals(new TranslationTextComponent("menu.savingLevel")) && !rock.isPanic()) {
    		FrameFreeze.draw(matrixStack, 0);
    	} else {
    		this.renderDirtBackground(0);
            drawCenteredString(matrixStack, this.font, this.title, this.width / 2, 70, 16777215);

            super.render(matrixStack, mouseX, mouseY, partialTicks);
    	}
    }
}
