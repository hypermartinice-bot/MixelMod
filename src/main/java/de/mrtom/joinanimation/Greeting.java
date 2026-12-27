package de.mrtom.joinanimation;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Erkennt "Absender: ... DeinName ..." in einer Chatzeile. */
public final class Greeting {
	private static final Pattern SEPARATOR = Pattern.compile("[:»›>➜➤►▶→|]");
	private static final Pattern LAST_NAME = Pattern.compile("([A-Za-z0-9_]{3,16})[^A-Za-z0-9_]*$");

	/** online = Namen aus der Tabliste. Gibt den Grüßenden zurück oder null. */
	public static String sender(String line, String self, Set<String> online) {
		String text = line.replaceAll("§.", "");
		Pattern own = Pattern.compile("(?<![A-Za-z0-9_])" + Pattern.quote(self) + "(?![A-Za-z0-9_])",
				Pattern.CASE_INSENSITIVE);
		Matcher separator = SEPARATOR.matcher(text);
		while (separator.find()) {
			Matcher name = LAST_NAME.matcher(text.substring(0, separator.start()));
			if (!name.find() || !online.contains(name.group(1))) continue;
			String sender = name.group(1);
			if (sender.equalsIgnoreCase(self)) return null;
			return own.matcher(text.substring(separator.end())).find() ? sender : null;
		}
		return null;
	}
}
