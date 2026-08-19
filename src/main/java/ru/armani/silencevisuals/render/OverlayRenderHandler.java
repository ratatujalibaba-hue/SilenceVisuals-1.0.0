package ru.armani.silencevisuals.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import ru.armani.silencevisuals.module.ModuleManager;
import ru.armani.silencevisuals.utils.AimHelper;
import ru.armani.silencevisuals.utils.TotemTracker;
import ru.armani.silencevisuals.visual.Crosshair;
import ru.armani.silencevisuals.visual.HitColor;
import ru.armani.silencevisuals.visual.MotionBlur;

/** Screen-space visuals that are not HUD elements but still draw over the game. */
public final class OverlayRenderHandler {
	private OverlayRenderHandler() {
	}

	public static void render(DrawContext context, float tickDelta) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null || mc.options.hudHidden) {
			return;
		}
		int width = context.getScaledWindowWidth();
		int height = context.getScaledWindowHeight();
		ModuleManager modules = ModuleManager.get();

		MotionBlur blur = modules.get(MotionBlur.class);
		if (blur != null && blur.isEnabled()) {
			blur.renderOverlay(context, width, height);
		}
		HitColor hitColor = modules.get(HitColor.class);
		if (hitColor != null && hitColor.isEnabled()) {
			hitColor.renderOverlay(context, width, height);
		}
		Crosshair crosshair = modules.get(Crosshair.class);
		if (crosshair != null && crosshair.isEnabled()) {
			crosshair.render(context, width, height, tickDelta);
		}
		AimHelper aim = modules.get(AimHelper.class);
		if (aim != null && aim.isEnabled()) {
			aim.render(context, width, height);
		}
		TotemTracker totems = modules.get(TotemTracker.class);
		if (totems != null && totems.isEnabled()) {
			totems.render(context, 4, height / 2);
		}
	}
}
