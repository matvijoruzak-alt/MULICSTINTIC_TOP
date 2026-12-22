package top.mulicstintic.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.mulicstintic.Feature;
import top.mulicstintic.Mulicstintic;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void mulicstintic$zoom(Camera camera, float tickDelta, boolean changingFov,
                                   CallbackInfoReturnable<Float> cir) {
        if (changingFov && Feature.ZOOM.enabled && Mulicstintic.zoomKey != null && Mulicstintic.zoomKey.isPressed()) {
            cir.setReturnValue(cir.getReturnValueF() / 4f);
        }
    }
}
