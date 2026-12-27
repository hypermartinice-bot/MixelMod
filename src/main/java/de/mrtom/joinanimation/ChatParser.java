package de.mrtom.joinanimation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ChatParser {
	public record Status(String name, boolean online) {}

	// Nur Symbole vor dem Namen erlaubt, damit Spieler die Meldung nicht im Chat nachmachen können
	private static final Pattern LINE = Pattern.compile(
			"^[^A-Za-z0-9_]*([A-Za-z0-9_]{3,16})\\s*[►▶➤➜→▸»›>]\\s*(Online|Offline)[^A-Za-z0-9_]*$");

	public static Status parse(String message) {
		Matcher m = LINE.matcher(message.replaceAll("§.", "").trim());
		return m.matches() ? new Status(m.group(1), m.group(2).equals("Online")) : null;
	}

	public static boolean isMixelPixel(String address) {
		if (address == null) return false;
		String host = address.trim().toLowerCase(java.util.Locale.ROOT).split(":")[0];
		if (host.endsWith(".")) host = host.substring(0, host.length() - 1);
		return host.equals("mixelpixel.net") || host.endsWith(".mixelpixel.net");
	}
}
