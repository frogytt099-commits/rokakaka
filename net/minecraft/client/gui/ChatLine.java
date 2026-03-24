package net.minecraft.client.gui;

import fun.rockstarity.api.render.animation.Animation;
import fun.rockstarity.api.render.animation.Easing;
import lombok.Getter;

public class ChatLine<T>
{
	
	@Getter
	private final Animation anim = new Animation().setEasing(Easing.BOTH_SINE).setSpeed(300);

    private final int updateCounterCreated;
    private final T lineString;
    private final int chatLineID;

    public ChatLine(int updatedCounterCreated, T lineString, int chatLineID)
    {
        this.lineString = lineString;
        this.updateCounterCreated = updatedCounterCreated;
        this.chatLineID = chatLineID;
    }

    public T getLineString()
    {
        return this.lineString;
    }

    public int getUpdatedCounter()
    {
        return this.updateCounterCreated;
    }

    public int getChatLineID()
    {
        return this.chatLineID;
    }
}
