package fionathemortal.betterbiomeblend.common.compat.sodium.mixin;

import fionathemortal.betterbiomeblend.common.compat.sodium.BiomeSliceGather;
import fionathemortal.betterbiomeblend.common.compat.sodium.SodiumColorCache;
import net.minecraft.world.level.ColorResolver;
//? if >=1.21.1 {
import org.embeddedt.embeddium.impl.world.biome.BiomeColorCache;
import org.embeddedt.embeddium.impl.world.biome.BiomeSlice;
import org.embeddedt.embeddium.impl.world.cloned.ChunkRenderContext;
//?} else {
/*import me.jellysquid.mods.sodium.client.world.biome.BiomeColorCache;
import me.jellysquid.mods.sodium.client.world.biome.BiomeSlice;
import me.jellysquid.mods.sodium.client.world.cloned.ChunkRenderContext;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BiomeColorCache.class)
public class MixinBiomeColorCache
{
    @Shadow(remap = false)
    private BiomeSlice biomeData;

    @Unique
    private SodiumColorCache bbb$cache;

    @Inject(
        method = "<init>",
        at = @At("TAIL"),
        remap = false)
    private void
    bbb$onInit(CallbackInfo ci)
    {
        bbb$cache = new SodiumColorCache(
            (resolver, context) ->
            {
                BiomeSliceGather.gatherColors(biomeData, resolver, context);
            });
    }

    @Inject(
        method = "update",
        at = @At("TAIL"),
        remap = false)
    private void
    bbb$onUpdate(ChunkRenderContext context, CallbackInfo ci)
    {
        bbb$cache.update(
            context.getOrigin().minBlockX(),
            context.getOrigin().minBlockY(),
            context.getOrigin().minBlockZ());
    }

    @Overwrite(remap = false)
    public int
    getColor(ColorResolver resolver, int blockX, int blockY, int blockZ)
    {
        return bbb$cache.getColor(resolver, blockX, blockY, blockZ);
    }
}
