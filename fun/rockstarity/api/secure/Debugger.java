package fun.rockstarity.api.secure;

import fun.rockstarity.api.IAccess;
import lombok.experimental.UtilityClass;
import net.minecraft.util.text.TranslationTextComponent;

/**
 * @author ConeTin
 * @since 5 июн. 2024 г.
 */

@UtilityClass
public class Debugger implements IAccess {

	public void print(Exception e) {
		if (rock.isDebugging()) {
			System.out.println("Debug error: ");
			e.printStackTrace();
		}
	}
	
	public void overlay(Object msg) {
		if (rock.isDebugging())
			mc.ingameGUI.setOverlayMessage(new TranslationTextComponent(msg.toString()), false);
	}
	
}
