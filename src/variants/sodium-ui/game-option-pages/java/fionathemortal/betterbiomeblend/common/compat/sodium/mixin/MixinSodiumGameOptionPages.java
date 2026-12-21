package fionathemortal.betterbiomeblend.common.compat.sodium.mixin;

import fionathemortal.betterbiomeblend.BetterBiomeBlendClient;
//? if >=1.21.1 {
import net.caffeinemc.mods.sodium.client.gui.SodiumGameOptionPages;
import net.caffeinemc.mods.sodium.client.gui.options.*;
import net.caffeinemc.mods.sodium.client.gui.options.control.ControlValueFormatter;
import net.caffeinemc.mods.sodium.client.gui.options.control.SliderControl;
import net.caffeinemc.mods.sodium.client.gui.options.storage.MinecraftOptionsStorage;
//?} else {
/*import me.jellysquid.mods.sodium.client.gui.SodiumGameOptionPages;
import me.jellysquid.mods.sodium.client.gui.options.*;
import me.jellysquid.mods.sodium.client.gui.options.control.ControlValueFormatter;
import me.jellysquid.mods.sodium.client.gui.options.control.SliderControl;
import me.jellysquid.mods.sodium.client.gui.options.storage.MinecraftOptionsStorage;
*///?}
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = SodiumGameOptionPages.class, remap = false)
public class MixinSodiumGameOptionPages
{
    @Shadow
    @Final
    private static MinecraftOptionsStorage vanillaOpts;

    @ModifyArg(
        method = "quality",
        at = @At(
            value = "INVOKE",
            //? if >=1.21.1 {
            target = "Lnet/caffeinemc/mods/sodium/client/gui/options/OptionGroup$Builder;add(Lnet/caffeinemc/mods/sodium/client/gui/options/Option;)Lnet/caffeinemc/mods/sodium/client/gui/options/OptionGroup$Builder;"
            //?} else {
            /*target = "Lme/jellysquid/mods/sodium/client/gui/options/OptionGroup$Builder;add(Lme/jellysquid/mods/sodium/client/gui/options/Option;)Lme/jellysquid/mods/sodium/client/gui/options/OptionGroup$Builder;"
            *///?}
        ),
        remap = false)
    private static Option<?>
    bbb$replaceBiomeBlend(Option<?> option)
    {
        if (!bbb$isVanillaBiomeBlend(option.getName()))
        {
            return option;
        }

        return OptionImpl.createBuilder(int.class, vanillaOpts)
            .setName(Component.translatable("bbb.biomeBlendRadius"))
            .setTooltip(Component.translatable("bbb.biomeBlendRadius.tooltip"))
            .setControl(control -> new SliderControl(control, 0, 14, 1, ControlValueFormatter.biomeBlend()))
            .setBinding((opts, value) -> BetterBiomeBlendClient.setBlendRadiusSetting(value), opts -> BetterBiomeBlendClient.getBlendRadiusSetting())
            .setImpact(OptionImpact.LOW)
            .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD)
            .build();
    }

    @Unique
    private static boolean
    bbb$isVanillaBiomeBlend(Component name)
    {
        return name.getContents() instanceof TranslatableContents contents && contents.getKey().equals("options.biomeBlendRadius");
    }
}
