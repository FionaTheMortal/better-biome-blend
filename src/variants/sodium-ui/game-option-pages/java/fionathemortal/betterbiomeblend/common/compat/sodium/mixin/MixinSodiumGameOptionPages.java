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
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = SodiumGameOptionPages.class, remap = false)
public class MixinSodiumGameOptionPages
{
    @Shadow
    @Final
    private static MinecraftOptionsStorage vanillaOpts;

    @Inject(
        method = "quality",
        at = @At(
            value = "INVOKE",
            //? if >=1.21.1 {
            target = "Lnet/caffeinemc/mods/sodium/client/gui/options/OptionGroup;createBuilder()Lnet/caffeinemc/mods/sodium/client/gui/options/OptionGroup$Builder;",
            //?} else {
            /*target = "Lme/jellysquid/mods/sodium/client/gui/options/OptionGroup;createBuilder()Lme/jellysquid/mods/sodium/client/gui/options/OptionGroup$Builder;",
            *///?}
            ordinal = 2,
            shift = At.Shift.AFTER),
        locals = LocalCapture.CAPTURE_FAILSOFT,
        remap = false)
    private static void
    bbb$onQuality(CallbackInfoReturnable<OptionPage> cir, List<OptionGroup> groups)
    {
        groups.add(OptionGroup.createBuilder()
            .add(OptionImpl.createBuilder(int.class, vanillaOpts)
                .setName(Component.translatable("bbb.biomeBlendRadius"))
                .setTooltip(Component.translatable("bbb.biomeBlendRadius.tooltip"))
                .setControl(option -> new SliderControl(option, 0, 14, 1, ControlValueFormatter.biomeBlend()))
                .setBinding((opts, value) -> BetterBiomeBlendClient.setBlendRadiusSetting(value), opts -> BetterBiomeBlendClient.getBlendRadiusSetting())
                .setImpact(OptionImpact.LOW)
                .setFlags(OptionFlag.REQUIRES_RENDERER_RELOAD)
                .build())
            .build());
    }
}
