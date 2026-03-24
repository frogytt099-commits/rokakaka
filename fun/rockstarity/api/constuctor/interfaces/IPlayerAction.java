package fun.rockstarity.api.constuctor.interfaces;

/**
 * @author ConeTin
 * @since 8 дек. 2023 г.
 */

@FunctionalInterface
public interface IPlayerAction {
	
    void performAction(Object... args);
    
}