package dev.aurora.mixin;

import dev.aurora.AuroraClient;
import dev.aurora.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Подменяет плащ только у локального игрока. */
@Mixin(AbstractClientPlayerEntity.class)
public abstract class PlayerSkinMixin {
    @Unique private static String aurora$cachedName;
    @Unique private static AssetInfo.TextureAssetInfo aurora$cachedAsset;

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void aurora$cape(CallbackInfoReturnable<SkinTextures> cir) {
        String name = Config.cape;
        if (name.equals("off")) return;
        if (MinecraftClient.getInstance().player != (Object) this) return;

        if (!name.equals(aurora$cachedName)) {
            aurora$cachedAsset = new AssetInfo.TextureAssetInfo(
                    Identifier.of(AuroraClient.ID, "capes/" + name),
                    Identifier.of(AuroraClient.ID, "textures/capes/" + name + ".png"));
            aurora$cachedName = name;
        }
        SkinTextures o = cir.getReturnValue();
        cir.setReturnValue(new SkinTextures(o.body(), aurora$cachedAsset, o.elytra(), o.model(), o.secure()));
    }
}
