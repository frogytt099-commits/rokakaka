package fun.rockstarity.api.scripts.wrappers.factory;

import fun.rockstarity.api.scripts.wrappers.base.ModuleBase;

/**
 * @author ConeTin
 * @since 11 янв. 2025 г.
 */

public class ModuleFactory {
	
	public static ModuleBase create(String name, String desc) {
		return new ModuleBase(name, desc);
	}
	
}
