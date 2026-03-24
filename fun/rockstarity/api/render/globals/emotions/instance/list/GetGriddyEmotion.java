package fun.rockstarity.api.render.globals.emotions.instance.list;

import fun.rockstarity.api.events.Event;
import fun.rockstarity.api.events.list.render.player.EventModels;
import fun.rockstarity.api.helpers.math.TimerUtility;
import fun.rockstarity.api.render.animation.Animation;
import fun.rockstarity.api.render.animation.Easing;
import fun.rockstarity.api.render.globals.emotions.instance.ActionEmotion;
import net.minecraft.entity.LivingEntity;

/**
 * @author ConeTin
 * @since 6 авг. 2024 г.
 */

public class GetGriddyEmotion extends ActionEmotion {
	
	final Animation legAnim = new Animation().setEasing(Easing.BOTH_SINE).setSpeed(200); // Анимка ног для гет гридди
	final Animation toEyeAnim = new Animation().setEasing(Easing.BOTH_SINE).setSpeed(500); // Анимка, когда руки тянутся к глазам
	final TimerUtility eyeTimer = new TimerUtility(); // Таймер - сколько руки будут держаться у глаз
	int armSwings; // Кол-во взмахов рукой

	public GetGriddyEmotion(LivingEntity player) {
		super(player, 5500L);
	}
	
	@Override
	public void onEvent(Event event) {
		if (event instanceof EventModels model) {
			this.actionAnim.setSpeed(350); // Оптимальная взмаха рук
			
			if (this.toEyeAnim.finished(false)) {
				if (this.actionAnim.finished()) {
					this.actionAnim.setForward(false);
					this.armSwings++;
				} else if (this.actionAnim.finished(false)) {
                    this.actionAnim.setForward(true);
				}
			}
			
			this.legAnim.setSpeed(300); // TODO убрать
			if (this.legAnim.finished())
				this.legAnim.setForward(false);
			else if (this.legAnim.finished(false))
                this.legAnim.setForward(true);
			
			if (this.armSwings > 2) {
				this.toEyeAnim.setForward(true);
				this.eyeTimer.reset();
				this.armSwings = 0;
			}
			
			if (this.eyeTimer.passed(1000)) {
				this.toEyeAnim.setForward(false);
			}
			
			if (this.canAnimateHands()) {
				// Правая рука
				model.bipedRightArm.rotateAngleX = moveProp(model.bipedRightArm.rotateAngleX,  1 - 1.5f * this.actionAnim.get() - 3.5f * this.toEyeAnim.get());
				model.bipedRightArm.rotateAngleZ = moveProp(model.bipedRightArm.rotateAngleZ, 0.5f-0.75f * this.actionAnim.get());
				
				// Левая рука
				model.bipedLeftArm.rotateAngleX = moveProp(model.bipedRightArm.rotateAngleX,  1 - 1.5f * this.actionAnim.get() - 3.5f * this.toEyeAnim.get());
				model.bipedLeftArm.rotateAngleZ = moveProp(model.bipedRightArm.rotateAngleZ, -0.5f+0.75f * this.actionAnim.get());
			}
			
			// Тело
			model.bipedBody.rotateAngleX = moveProp(model.bipedBody.rotateAngleX, 0.2f - 0.05f * this.actionAnim.get());
			
			// Права нога
			model.bipedRightLeg.rotationPointZ = moveProp(0, 2f - 0.5f * this.actionAnim.get());
			model.bipedRightLeg.rotateAngleX = moveProp(model.bipedRightLeg.rotateAngleZ, 0.3f * this.legAnim.get() - 0.3f);
			
			// Левая нога
			model.bipedLeftLeg.rotationPointZ = moveProp(0, 2f - 0.5f * this.actionAnim.get());
			model.bipedLeftLeg.rotateAngleX = moveProp(model.bipedLeftLeg.rotateAngleZ, -0.3f * this.legAnim.get() - 0.1f);
			
			// Голова
			model.bipedHead.rotateAngleY = moveProp(model.bipedHead.rotateAngleZ, -0.4f+0.4f * this.toEyeAnim.get());
			model.bipedHead.rotateAngleX = moveProp(model.bipedHead.rotateAngleX, -0.3f * this.toEyeAnim.get());
			model.bipedHead.rotateAngleZ = moveProp(model.bipedHead.rotateAngleZ, 0);
			
			model.bipedHeadwear.rotateAngleY = moveProp(model.bipedHead.rotateAngleZ, -0.4f+0.4f * this.toEyeAnim.get());
			model.bipedHeadwear.rotateAngleX = moveProp(model.bipedHead.rotateAngleX, -0.3f * this.toEyeAnim.get());
			model.bipedHeadwear.rotateAngleZ = moveProp(model.bipedHead.rotateAngleZ, 0);
		}
		
		super.onEvent(event);
	}
	
}
