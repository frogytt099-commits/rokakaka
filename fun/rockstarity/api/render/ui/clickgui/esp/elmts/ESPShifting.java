package fun.rockstarity.api.render.ui.clickgui.esp.elmts;

import com.mojang.blaze3d.matrix.MatrixStack;

import fun.rockstarity.api.render.ui.clickgui.esp.ESPTextElement;
import net.minecraft.entity.LivingEntity;

/**
 * @author ConeTin
 * @since 28 окт. 2024 г.
 */

public class ESPShifting extends ESPTextElement {

	public ESPShifting() {
		super("Шифт");
	}

	@Override
	public void drawOnEntity(MatrixStack matrixStack, LivingEntity entity, float x, float y, float width, float height, float anim) {
		String name = entity.getName().getString();
		String item = entity.isSneaking() ? "С шифтом" : "Без шифта";
		
		setText(item);
		
		super.drawOnEntity(matrixStack, entity, x, y, width, height, anim);
	}
	
}
