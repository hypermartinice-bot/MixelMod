package de.mrtom.joinanimation;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Config {
	public static final class Entry {
		public String name;
		public boolean online = true;
		public boolean offline = true;

		Entry(String name) {
			this.name = name;
		}
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config instance;

	public List<Entry> players = new ArrayList<>();

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("joinanimation.json");
	}

	public static Config get() {
		if (instance == null) {
			try {
				if (Files.exists(file())) instance = GSON.fromJson(Files.readString(file()), Config.class);
			} catch (IOException | RuntimeException e) {
				JoinAnimationClient.LOG.warn("Config konnte nicht gelesen werden", e);
			}
			if (instance == null || instance.players == null) instance = new Config();
		}
		return instance;
	}

	public void save() {
		try {
			Files.writeString(file(), GSON.toJson(this));
		} catch (IOException e) {
			JoinAnimationClient.LOG.warn("Config konnte nicht gespeichert werden", e);
		}
	}

	public Entry find(String name) {
		for (Entry e : players) {
			if (e.name.equalsIgnoreCase(name)) return e;
		}
		return null;
	}

	public void add(String name) {
		if (name.matches("[A-Za-z0-9_]{3,16}") && find(name) == null) {
			players.add(new Entry(name));
			save();
		}
	}
}
