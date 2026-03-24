package fun.rockstarity.api.render.globals.emotions.instance.list;

import fun.rockstarity.api.events.Event;
import fun.rockstarity.api.events.list.render.player.EventModels;
import fun.rockstarity.api.render.animation.Animation;
import fun.rockstarity.api.render.animation.Easing;
import fun.rockstarity.api.render.globals.emotions.instance.ActionEmotion;
import net.minecraft.entity.LivingEntity;

public class ClapEmotion extends ActionEmotion {
	
	private final Animation clapAnim = new Animation().setEasing(Easing.BOTH_SINE).setSpeed(300);
	
    public ClapEmotion(LivingEntity player) {
        super(player, 2500L);
        this.clapAnim.setForward(true);
    }
    
    @Override
    public void onEvent(Event event) {
        if (event instanceof EventModels model) {

            // Анимация повторяется туда-сюда
            if (this.clapAnim.finished()) {
                this.clapAnim.setForward(false);
            } else if (this.clapAnim.finished(false)) {
                this.clapAnim.setForward(true);
            }

            if (this.canAnimateHands()) {
                float t = this.clapAnim.get();

                float xBend = moveProp(0, -0.8f * t); // немного согнуть
                float yInward = moveProp(0, 0.8f * t); // руки внутрь
                float zFlat = moveProp(0, 0.4f * t); // чуть прижать ладонь

                // Правая рука
                model.bipedRightArm.rotateAngleX = xBend;
                model.bipedRightArm.rotateAngleY = -yInward;
                model.bipedRightArm.rotateAngleZ = zFlat;

                // Левая рука
                model.bipedLeftArm.rotateAngleX = xBend;
                model.bipedLeftArm.rotateAngleY = yInward;
                model.bipedLeftArm.rotateAngleZ = -zFlat;
            }
        }
        super.onEvent(event);
    }
}
