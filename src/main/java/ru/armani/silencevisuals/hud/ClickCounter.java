package ru.armani.silencevisuals.hud;

import java.util.ArrayDeque;
import java.util.Deque;

/** Rolling one second click counter feeding the keystrokes overlay. */
public final class ClickCounter {
	private static final Deque<Long> LEFT = new ArrayDeque<>();
	private static final Deque<Long> RIGHT = new ArrayDeque<>();

	private ClickCounter() {
	}

	public static void onLeftClick() {
		LEFT.add(System.currentTimeMillis());
	}

	public static void onRightClick() {
		RIGHT.add(System.currentTimeMillis());
	}

	public static int getLeftCps() {
		return count(LEFT);
	}

	public static int getRightCps() {
		return count(RIGHT);
	}

	private static int count(Deque<Long> clicks) {
		long threshold = System.currentTimeMillis() - 1000L;
		while (!clicks.isEmpty() && clicks.peekFirst() < threshold) {
			clicks.pollFirst();
		}
		return clicks.size();
	}
}
