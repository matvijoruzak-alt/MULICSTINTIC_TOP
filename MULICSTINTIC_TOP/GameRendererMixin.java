package top.mulicstintic.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.mulicstintic.Feature;
import top.mulicstintic.Mulicstintic;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Unique
    private float mulicstintic$zoom = 1f;
    @Unique
    private long mulicstintic$last;

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void mulicstintic$applyZoom(Camera camera, float tickDelta, boolean changingFov,
                                   CallbackInfoReturnable<Float> cir) {
        if (!changingFov) return;
        boolean zooming = Feature.ZOOM.active() && Mulicstintic.zoomKey != null && Mulicstintic.zoomKey.isPressed();
        long now = System.currentTimeMillis();
        float step = Math.min(1f, (now - mulicstintic$last) / 80f);
        mulicstintic$last = now;
        mulicstintic$zoom += ((zooming ? 4f : 1f) - mulicstintic$zoom) * step;
        cir.setReturnValue(cir.getReturnValueF() / mulicstintic$zoom);
    }
}
