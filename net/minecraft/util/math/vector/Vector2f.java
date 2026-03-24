package net.minecraft.util.math.vector;

import lombok.With;

public class Vector2f
{
    public static final Vector2f ZERO = new Vector2f(0.0F, 0.0F);
    public static final Vector2f ONE = new Vector2f(1.0F, 1.0F);
    public static final Vector2f UNIT_X = new Vector2f(1.0F, 0.0F);
    public static final Vector2f NEGATIVE_UNIT_X = new Vector2f(-1.0F, 0.0F);
    public static final Vector2f UNIT_Y = new Vector2f(0.0F, 1.0F);
    public static final Vector2f NEGATIVE_UNIT_Y = new Vector2f(0.0F, -1.0F);
    public static final Vector2f MAX = new Vector2f(Float.MAX_VALUE, Float.MAX_VALUE);
    public static final Vector2f MIN = new Vector2f(Float.MIN_VALUE, Float.MIN_VALUE);
    @With public float x;
    @With public float y;

    public Vector2f(float xIn, float yIn)
    {
        this.x = xIn;
        this.y = yIn;
    }

    public boolean equals(Vector2f other)
    {
        return this.x == other.x && this.y == other.y;
    }
    
    public float distance(Vector2f other) {
        float dx = this.x - other.x;
        float dy = this.y - other.y;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }
    
    public Vector2f copy() {
    	return new Vector2f(x, y);
    }
}
