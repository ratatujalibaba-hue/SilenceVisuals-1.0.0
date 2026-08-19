package ru.armani.silencevisuals.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.armani.silencevisuals.module.ModuleManager;
import ru.armani.silencevisuals.utils.Zoom;
import ru.armani.silencevisuals.visual.NoHurtCam;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void silencevisuals$zoom(Camera camera, float tickDelta, boolean changingFov,
			CallbackInfoReturnable<Float> info) {
		Zoom zoom = ModuleManager.get().get(Zoom.class);
		if (zoom != null && zoom.isEnabled()) {
			info.setReturnValue((float) (info.getReturnValue() * zoom.getFovMultiplier()));
		}
	}

	@Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
	private void silencevisuals$noHurtCam(MatrixStack matrices, float tickDelta, CallbackInfo info) {
		NoHurtCam noHurtCam = ModuleManager.get().get(NoHurtCam.class);
		if (noHurtCam != null && noHurtCam.isEnabled() && noHurtCam.cancelTilt()) {
			info.cancel();
		}
	}
}
