package fionathemortal.betterbiomeblend;

import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;

public final class BetterBiomeBlendClient
{
    public static OptionInstance<Integer> betterBiomeBlendRadius = new OptionInstance<>(
        "options.biomeBlendRadius",
        OptionInstance.noTooltip(),
        (component, integer) -> {
            int diameter = integer * 2 + 1;
            return Options.genericValueLabel(component, Component.translatable("options.biomeBlendRadius." + diameter));
        },
        new OptionInstance.IntRange(0, 14),
        14,
        (integer) -> {
            Minecraft.getInstance().levelRenderer.allChanged();
        });

    public static int
    getBlendRadiusSetting()
    {
        return betterBiomeBlendRadius.get();
    }

    public static void
    setBlendRadiusSetting(int blendRadius)
    {
        betterBiomeBlendRadius.set(blendRadius);
    }

    public static OptionInstance<Integer>
    getBlendRadiusOption(Options options)
    {
        return betterBiomeBlendRadius;
    }
}
