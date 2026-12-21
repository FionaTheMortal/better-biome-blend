package fionathemortal.betterbiomeblend.common.compat.sodium.mixin;

import fionathemortal.betterbiomeblend.BetterBiomeBlendClient;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import org.embeddedt.embeddium.api.options.control.ControlValueFormatter;
import org.embeddedt.embeddium.api.options.control.SliderControl;
import org.embeddedt.embeddium.api.options.storage.MinecraftOptionsStorage;
import org.embeddedt.embeddium.api.options.structure.*;
import org.embeddedt.embeddium.impl.gui.EmbeddiumGameOptionPages;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = EmbeddiumGameOptionPages.class, remap = false)
public class MixinEmbeddiumGameOptionPages
{
    @Unique
    private static final ResourceLocation BETTER_BIOME_BLEND = ResourceLocation.fromNamespaceAndPath("minecraft", "better_biome_blend");

    @Shadow
    @Final
    private static MinecraftOptionsStorage vanillaOpts;

    @ModifyArg(
        method = "quality",
        at = @At(
            value = "INVOKE",
            target = "Lorg/embeddedt/embeddium/api/options/structure/OptionGroup$Builder;add(Lorg/embeddedt/embeddium/api/options/structure/Option;)Lorg/embeddedt/embeddium/api/options/structure/OptionGroup$Builder;"),
        remap = false)
    private static Option<?>
    bbb$replaceBiomeBlend(Option<?> option)
    {
        if (!bbb$isVanillaBiomeBlend(option.getName()))
        {
            return option;
        }

        return OptionImpl.createBuilder(int.class, vanillaOpts)
            .setId(BETTER_BIOME_BLEND)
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
