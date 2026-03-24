package fun.rockstarity.api.render.globals.emotions.instance.list;

import fun.rockstarity.api.events.Event;
import fun.rockstarity.api.events.list.render.player.EventModels;
import fun.rockstarity.api.render.globals.emotions.instance.ActionEmotion;
import net.minecraft.entity.LivingEntity;

/**
 * @author ConeTin
 * @since 6 авг. 2024 г.
 */

public class HelloEmotion extends ActionEmotion {

	public HelloEmotion(LivingEntity player) {
		super(player, 2500L);
	}
	
	@Override
	public void onEvent(Event event) {
		if (event instanceof EventModels model) {
			this.actionAnim.setSpeed(250); // Скорость взмаха руки
			// Анимка приветствия чтобы чел двигал рукой туда сюда
			if (this.actionAnim.finished())
				this.actionAnim.setForward(false);
			else if (this.actionAnim.finished(false))
                this.actionAnim.setForward(true);
			
			if (this.canAnimateHands()) {
				// Анимка на руку
				model.bipedRightArm.rotateAngleX = moveProp(model.bipedRightArm.rotateAngleX, - 0.2f);
				model.bipedRightArm.rotateAngleZ = moveProp(model.bipedRightArm.rotateAngleZ, 2.75f - 0.25f * this.actionAnim.get());
			}
		}
		
		super.onEvent(event);
	}
	
}
