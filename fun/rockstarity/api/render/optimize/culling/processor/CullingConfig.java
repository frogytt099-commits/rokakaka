package fun.rockstarity.api.render.optimize.culling.processor;

import lombok.experimental.UtilityClass;

/**
 * @author ConeTin
 * @since 20 янв. 2025 г.
 */

@UtilityClass
public class CullingConfig {
	public int tracingDistance = 128;
    public boolean debugMode = false;
    public int sleepDelay = 10;
    public int hitboxLimit = 50;
}
