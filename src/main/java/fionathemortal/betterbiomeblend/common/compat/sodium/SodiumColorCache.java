package fionathemortal.betterbiomeblend.common.compat.sodium;

import fionathemortal.betterbiomeblend.common.ColorConfig;
import fionathemortal.betterbiomeblend.common.cache.Slice;
import fionathemortal.betterbiomeblend.common.util.Array3i;
import fionathemortal.betterbiomeblend.common.util.Util;
import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ColorResolver;

public final class SodiumColorCache
{
    private static final int MARGIN     = 2;
    private static final int SLICE_SIZE = Util.CHUNK_SIZE + 2 * MARGIN;

    private final SodiumColorGen.Gatherer gatherer;

    private final Reference2ReferenceOpenHashMap<ColorResolver, int[]> cachedColors;

    private int baseX;
    private int baseY;
    private int baseZ;

    public
    SodiumColorCache(SodiumColorGen.Gatherer gatherer)
    {
        this.gatherer = gatherer;

        cachedColors = new Reference2ReferenceOpenHashMap<>(3);
    }

    public void
    update(int baseX, int baseY, int baseZ)
    {
        this.baseX = baseX;
        this.baseY = baseY;
        this.baseZ = baseZ;

        for (int[] colors : cachedColors.values())
        {
            invalidate(colors);
        }
    }

    public int
    getColor(ColorResolver resolver, int blockX, int blockY, int blockZ)
    {
        int minX = baseX - MARGIN;
        int minY = baseY - MARGIN;
        int minZ = baseZ - MARGIN;

        int maxX = baseX + Util.CHUNK_SIZE + MARGIN;
        int maxY = baseY + Util.CHUNK_SIZE + MARGIN;
        int maxZ = baseZ + Util.CHUNK_SIZE + MARGIN;

        int clampedX = Mth.clamp(blockX, minX, maxX - 1);
        int clampedY = Mth.clamp(blockY, minY, maxY - 1);
        int clampedZ = Mth.clamp(blockZ, minZ, maxZ - 1);

        int relX = clampedX - minX;
        int relY = clampedY - minY;
        int relZ = clampedZ - minZ;

        int[] colors = cachedColors.get(resolver);

        if (colors == null)
        {
            colors = new int[SLICE_SIZE * SLICE_SIZE * SLICE_SIZE];

            cachedColors.put(resolver, colors);
        }

        if (!isValid(colors))
        {
            ColorConfig config = SodiumConfig.getCurrentConfig();

            SodiumColorGen.genColors(
                gatherer,
                resolver,
                config,
                minX,
                minY,
                minZ,
                SLICE_SIZE,
                SLICE_SIZE,
                SLICE_SIZE,
                colors,
                0,
                0,
                0,
                SLICE_SIZE,
                SLICE_SIZE);
        }

        int index = Array3i.getArrayIndex(SLICE_SIZE, SLICE_SIZE, relX, relY, relZ);

        int result = colors[index];

        return result;
    }

    private static boolean
    isValid(int[] colors)
    {
        boolean result = (colors[0] != Slice.INVALID_COLOR);

        return result;
    }

    private static void
    invalidate(int[] colors)
    {
        colors[0] = Slice.INVALID_COLOR;
    }
}
