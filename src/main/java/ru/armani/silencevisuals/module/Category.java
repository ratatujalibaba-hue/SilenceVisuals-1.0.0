package ru.armani.silencevisuals.module;

public enum Category {
	VISUALS("VISUALS"),
	HUD("HUD"),
	UTILITIES("UTILITIES");

	private final String title;

	Category(String title) {
		this.title = title;
	}

	public String getTitle() {
		return title;
	}
}
