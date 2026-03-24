package net.optifine.render;

import java.util.Random;

import net.optifine.util.IntExpiringCache;

public class BoxVertexPositions extends IntExpiringCache<VertexPosition[][]>
{
	
	private static final Random fast = new Random();
	
    public BoxVertexPositions()
    {
        super(60000 + fast.nextInt(10000));
    }

    protected VertexPosition[][] make()
    {
        VertexPosition[][] avertexposition = new VertexPosition[6][4];

        for (int i = 0; i < avertexposition.length; ++i)
        {
            VertexPosition[] avertexposition1 = avertexposition[i];

            for (int j = 0; j < avertexposition1.length; ++j)
            {
                avertexposition1[j] = new VertexPosition();
            }
        }

        return avertexposition;
    }
}
