package ru.armani.silencevisuals.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.armani.silencevisuals.module.ModuleManager;
import ru.armani.silencevisuals.utils.ExtraTweaks;
import ru.armani.silencevisuals.visual.Crosshair;

@Mixin(InGameHud.class)
public class InGameHudMixin {
	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void silencevisuals$customCrosshair(DrawContext context, RenderTickCounter counter, CallbackInfo info) {
		Crosshair crosshair = ModuleManager.get().get(Crosshair.class);
		if (crosshair != null && crosshair.isEnabled() && crosshair.hidesVanilla()) {
			info.cancel();
		}
	}

	@Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
			at = @At("HEAD"), cancellable = true)
	private void silencevisuals$noScoreboard(DrawContext context, RenderTickCounter counter, CallbackInfo info) {
		ExtraTweaks tweaks = ModuleManager.get().get(ExtraTweaks.class);
		if (tweaks != null && tweaks.isNoScoreboard()) {
			info.cancel();
		}
	}
}
