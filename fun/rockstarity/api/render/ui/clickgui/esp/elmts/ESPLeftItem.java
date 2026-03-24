package fun.rockstarity.api.render.ui.clickgui.esp.elmts;

import com.mojang.blaze3d.matrix.MatrixStack;

import fun.rockstarity.api.helpers.game.Server;
import fun.rockstarity.api.modules.settings.list.CheckBox;
import fun.rockstarity.api.render.ui.clickgui.esp.ESPTextElement;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;

/**
 * @author ConeTin
 * @since 28 окт. 2024 г.
 */

public class ESPLeftItem extends ESPTextElement {
	
	private final CheckBox hideIfEmpty = new CheckBox(this, "Не отображать если пусто");

	public ESPLeftItem() {
		super("Левая рука");
	}

	@Override
	public void drawOnEntity(MatrixStack matrixStack, LivingEntity entity, float x, float y, float width, float height, float anim) {
		String name = entity.getName().getString();
		String item = entity.getHeldItemOffhand().getItem() != Items.AIR ? (Server.isHW() ? entity.getHeldItemOffhand().getItem().getName().getString() : entity.getHeldItemOffhand().getDisplayName().getString()) : "Пусто";
		
        if (hideIfEmpty.get() && (entity.getHeldItemOffhand().isEmpty() || entity.getHeldItemOffhand().getItem() == Items.AIR)) {
            return;
        }
		
		setText(item);
		
		super.drawOnEntity(matrixStack, entity, x, y, width, height, anim);
	}
	
}
