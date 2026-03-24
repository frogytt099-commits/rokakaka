package net.optifine.render;

import java.util.Random;

import net.optifine.util.IntExpiringCache;

public class QuadVertexPositions extends IntExpiringCache<VertexPosition[]>
{
	private static final Random fast = new Random();
	
    public QuadVertexPositions()
    {
        super(60000 + fast.nextInt(10000));
    }

    protected VertexPosition[] make()
    {
        return new VertexPosition[] {new VertexPosition(), new VertexPosition(), new VertexPosition(), new VertexPosition()};
    }
}
