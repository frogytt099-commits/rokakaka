package fun.rockstarity.api.scripts.wrappers.factory;

import fun.rockstarity.api.scripts.wrappers.base.AnimBase;
import fun.rockstarity.api.scripts.wrappers.base.DragBase;

/**
 * @author ConeTin
 * @since 11 янв. 2025 г.
 */

public class AnimFactory {

	public static AnimBase create() {
		return new AnimBase();
	}
	
}
