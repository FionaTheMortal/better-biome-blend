package fionathemortal.betterbiomeblend;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;

public final class BetterBiomeBlendClient
{
    public static int
    getBlendRadiusSetting()
    {
        return ((BetterBiomeBlendOptions) Minecraft.getInstance().options).betterBiomeBlendRadius().get();
    }

    public static void
    setBlendRadiusSetting(int blendRadius)
    {
        ((BetterBiomeBlendOptions) Minecraft.getInstance().options).betterBiomeBlendRadius().set(blendRadius);
    }

    public static OptionInstance<Integer>
    getBlendRadiusOption(Options options)
    {
        return ((BetterBiomeBlendOptions) options).betterBiomeBlendRadius();
    }
}
