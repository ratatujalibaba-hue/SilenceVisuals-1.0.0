package ru.armani.silencevisuals.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** Prefixed client side chat output. */
public final class ChatUtils {
	private ChatUtils() {
	}

	public static void send(String message) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player == null) {
			return;
		}
		MutableText prefix = Text.literal("[").formatted(Formatting.DARK_GRAY)
				.append(Text.literal("SV").styled(style -> style.withColor(ColorUtils.ACCENT & 0xFFFFFF)))
				.append(Text.literal("] ").formatted(Formatting.DARK_GRAY));
		mc.player.sendMessage(prefix.append(Text.literal(message).formatted(Formatting.GRAY)), false);
	}
}
