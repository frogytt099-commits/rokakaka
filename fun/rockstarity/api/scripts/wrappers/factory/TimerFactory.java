package fun.rockstarity.api.scripts.wrappers.factory;

import fun.rockstarity.api.scripts.wrappers.base.AnimBase;
import fun.rockstarity.api.scripts.wrappers.base.DragBase;
import fun.rockstarity.api.scripts.wrappers.base.TimerBase;

/**
 * @author ConeTin
 * @since 11 янв. 2025 г.
 */

public class TimerFactory {

	public static TimerBase create() {
		return new TimerBase();
	}
	
}
