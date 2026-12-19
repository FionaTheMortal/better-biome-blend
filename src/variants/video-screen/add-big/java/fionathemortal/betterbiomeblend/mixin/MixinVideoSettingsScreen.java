package fionathemortal.betterbiomeblend.mixin;

import fionathemortal.betterbiomeblend.BetterBiomeBlendClient;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.1 {
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.VideoSettingsScreen;
//?} else {
/*import net.minecraft.client.gui.screens.OptionsSubScreen;
import net.minecraft.client.gui.screens.VideoSettingsScreen;
*///?}
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@SuppressWarnings("unused")
@Mixin(value = VideoSettingsScreen.class)
public abstract class MixinVideoSettingsScreen extends OptionsSubScreen
{
    public
    MixinVideoSettingsScreen(Screen screen, Options options, Component component)
    {
        super(screen, options, component);
    }

    @ModifyArg(
        //? if >=1.21.1 {
        method = "addOptions()V",
        //?} else {
        /*method = "init",
        *///?}
        at = @At(
            value = "INVOKE",
            //? if >=1.20.6 {
            target = "Lnet/minecraft/client/gui/components/OptionsList;addBig(Lnet/minecraft/client/OptionInstance;)V"),
            //?} else {
            /*target = "Lnet/minecraft/client/gui/components/OptionsList;addBig(Lnet/minecraft/client/OptionInstance;)I"),
            *///?}
            index = 0)
    private OptionInstance<?>
    bbb$modifyAddBig(OptionInstance<?> argument)
    {
        OptionInstance<?> result = argument;

        if (argument == this.options.biomeBlendRadius())
        {
            result = BetterBiomeBlendClient.getBlendRadiusOption(this.options);
        }

        return result;
    }
}
