package fun.rockstarity.api.autobuy.fake;

import lombok.experimental.UtilityClass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.inventory.ChestScreen;

/**
 * @author ConeTin
 * @since 21 апр. 2024 г.
 */


@UtilityClass
public class ScreenTransformer {

	public Screen transform(Screen screen) {
		if (screen instanceof ChestScreen chest) {
			/*
			ChestContainer container = (ChestContainer) chest.getContainer();
			
			// Получаем количество слотов в контейнере
	        int containerSize = chest.getContainer().getLowerChestInventory().getSizeInventory();

	        // Определяем начало инвентарных слотов (обычно после слотов сундука)
	        int inventoryStart = containerSize - 27; // Предполагаем, что 27 слотов - инвентарь

	        // Заменяем содержимое инвентарных слотов на золотое яблоко
	        ItemStack goldenApple = new ItemStack(Items.GOLDEN_APPLE); // Создаем золотое яблоко
	        for (int i = inventoryStart; i < containerSize; i++) {
	            // Устанавливаем золотое яблоко в каждый инвентарный слот
	        	chest.getContainer().getLowerChestInventory().setInventorySlotContents(i, goldenApple.copy());
	        }
	        */
		}
		
		// TODO Доделать скрытие слотов в ContainerScreen
		Minecraft.getInstance().displayGuiScreen(screen);
		
		return screen;
	}
	
}
