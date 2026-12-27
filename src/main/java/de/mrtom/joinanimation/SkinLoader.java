package de.mrtom.joinanimation;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/** Lädt Skins über die offizielle Mojang-API, im Hintergrund. */
public final class SkinLoader {
	private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
	private static final Map<String, CompletableFuture<Skin>> CACHE = new ConcurrentHashMap<>();

	public static CompletableFuture<Skin> load(String name) {
		String key = name.toLowerCase(Locale.ROOT);
		return CACHE.computeIfAbsent(key, k -> CompletableFuture.supplyAsync(() -> {
			try {
				return download(name);
			} catch (Exception e) {
				JoinAnimationClient.LOG.warn("Skin von {} nicht geladen: {}", name, e.toString());
				CACHE.remove(k);
				return Skin.fallback();
			}
		}));
	}

	private static Skin download(String name) throws IOException, InterruptedException {
		String id = json("https://api.mojang.com/users/profiles/minecraft/" + name).get("id").getAsString();
		JsonObject profile = json("https://sessionserver.mojang.com/session/minecraft/profile/" + id);
		String value = profile.getAsJsonArray("properties").get(0).getAsJsonObject().get("value").getAsString();
		JsonObject skin = JsonParser.parseString(new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8))
				.getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN");
		String url = skin.get("url").getAsString().replace("http://", "https://");
		boolean slim = skin.has("metadata") && "slim".equals(skin.getAsJsonObject("metadata").get("model").getAsString());
		var image = ImageIO.read(new ByteArrayInputStream(get(url)));
		if (image == null) throw new IOException("kein Bild");
		return new Skin(image, slim);
	}

	private static JsonObject json(String url) throws IOException, InterruptedException {
		return JsonParser.parseString(new String(get(url), StandardCharsets.UTF_8)).getAsJsonObject();
	}

	private static byte[] get(String url) throws IOException, InterruptedException {
		HttpRequest request = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(4)).build();
		HttpResponse<byte[]> response = HTTP.send(request, HttpResponse.BodyHandlers.ofByteArray());
		if (response.statusCode() != 200) throw new IOException("HTTP " + response.statusCode());
		return response.body();
	}
}
