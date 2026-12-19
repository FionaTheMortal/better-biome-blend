package fionathemortal.betterbiomeblend.common.util;

public final class Array2c
{
    public static final int ELEMENT_SIZE = 3;

    public static int
    getArrayIndex(int dimX, int x, int y)
    {
        int result = ELEMENT_SIZE * (x + y * dimX);

        return result;
    }

    public static int
    getSize(int dimX, int dimY)
    {
        int result = ELEMENT_SIZE * dimX * dimY;

        return result;
    }

    public static float[]
    ensureCapacity(float[] value, int dimX, int dimY)
    {
        float[] result = value;

        int requiredSize = getSize(dimX, dimY);

        if (value == null || value.length < requiredSize)
        {
            result = new float[requiredSize];
        }

        return result;
    }
}
