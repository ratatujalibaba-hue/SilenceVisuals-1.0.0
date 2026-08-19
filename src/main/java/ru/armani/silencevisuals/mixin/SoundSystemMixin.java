package ru.armani.silencevisuals.mixin;

import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.armani.silencevisuals.module.ModuleManager;
import ru.armani.silencevisuals.utils.SoundController;

@Mixin(SoundSystem.class)
public class SoundSystemMixin {
	@Inject(method = "play(Lnet/minecraft/client/sound/SoundInstance;)V", at = @At("HEAD"), cancellable = true)
	private void silencevisuals$filterSounds(SoundInstance instance, CallbackInfo info) {
		SoundController controller = ModuleManager.get().get(SoundController.class);
		if (controller != null && controller.shouldMute(instance)) {
			info.cancel();
		}
	}
}
