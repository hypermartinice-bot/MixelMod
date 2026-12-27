package de.mrtom.joinanimation;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

public class JoinAnimationClient implements ClientModInitializer {
	public static final Logger LOG = LoggerFactory.getLogger("joinanimation");

	private record Event(Animation.Kind kind, String name, Skin skin, Skin greeter) {}

	private static final long GREETING_WINDOW = 60_000;
	private static final Set<String> GREETED = new HashSet<>();
	private static long joinedAt = -GREETING_WINDOW;

	private static final Deque<Event> QUEUE = new ArrayDeque<>();
	private static Event current;
	private static long started;
	private static boolean openMenu;

	@Override
	public void onInitializeClient() {
		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (!overlay) onMessage(message);
		});
		// decorate: ganze Zeile samt Absender, so wie sie im Chat steht
		ClientReceiveMessageEvents.CHAT.register((message, signed, sender, type, time) -> onMessage(type.decorate(message)));

		ClientPlayConnectionEvents.JOIN.register((listener, packets, client) -> {
			joinedAt = Util.getMillis();
			GREETED.clear();
			QUEUE.clear();
			current = null;
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) ->
				dispatcher.register(ClientCommands.literal("joinanimation").executes(command -> {
					if (onMixelPixel()) openMenu = true;
					else command.getSource().sendFeedback(Component.literal("Join Animation geht nur auf MixelPixel.net"));
					return Command.SINGLE_SUCCESS;
				})));

		// Erst im nächsten Tick öffnen, sonst schließt der Chat das Menü sofort wieder
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (openMenu) {
				openMenu = false;
				client.gui.setScreen(new MenuScreen());
			}
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("joinanimation", "overlay"), JoinAnimationClient::draw);
	}

	private static boolean onMixelPixel() {
		ServerData server = Minecraft.getInstance().getCurrentServer();
		return server != null && ChatParser.isMixelPixel(server.ip);
	}

	private static void onMessage(Component message) {
		if (!onMixelPixel()) return;
		String line = message.getString();
		ChatParser.Status status = ChatParser.parse(line);
		if (status == null) {
			onGreeting(line);
			return;
		}
		Config.Entry entry = Config.get().find(status.name());
		if (entry == null || !(status.online() ? entry.online : entry.offline)) return;
		play(status.name(), status.online());
	}

	private static void onGreeting(String line) {
		Minecraft client = Minecraft.getInstance();
		if (Util.getMillis() - joinedAt > GREETING_WINDOW || client.getConnection() == null) return;
		Set<String> online = new HashSet<>();
		client.getConnection().getOnlinePlayers().forEach(info -> online.add(info.getProfile().name()));
		String sender = Greeting.sender(line, client.getUser().getName(), online);
		if (sender != null && GREETED.add(sender.toLowerCase(Locale.ROOT))) greet(sender);
	}

	static void play(String name, boolean online) {
		Animation.Kind kind = online ? Animation.Kind.ONLINE : Animation.Kind.OFFLINE;
		SkinLoader.load(name).thenAccept(skin -> enqueue(new Event(kind, name, skin, null)));
	}

	static void greet(String sender) {
		CompletableFuture<Skin> own = SkinLoader.load(Minecraft.getInstance().getUser().getName());
		own.thenAcceptBoth(SkinLoader.load(sender),
				(skin, greeter) -> enqueue(new Event(Animation.Kind.GREETING, sender, skin, greeter)));
	}

	private static void enqueue(Event event) {
		Minecraft.getInstance().execute(() -> {
			if (QUEUE.size() < 10) QUEUE.add(event);
		});
	}

	private static void draw(GuiGraphicsExtractor graphics) {
		long now = Util.getMillis();
		if (current != null && now - started >= Animation.DURATION) current = null;
		if (current == null) {
			current = QUEUE.poll();
			if (current == null) return;
			started = now;
		}
		var font = Minecraft.getInstance().font;
		var pose = graphics.pose();
		Canvas canvas = new Canvas() {
			public void fill(int x1, int y1, int x2, int y2, int argb) {
				graphics.fill(x1, y1, x2, y2, argb);
			}

			public void text(String text, int x, int y, int argb, float size) {
				pose.pushMatrix();
				pose.translate(x, y);
				pose.scale(size, size);
				graphics.text(font, text, 0, 0, argb, true);
				pose.popMatrix();
			}
		};
		// Halbe Größe: doppelt so feine Schritte und eine kleine Anzeige
		pose.pushMatrix();
		pose.scale(0.5f, 0.5f);
		Animation.draw(canvas, current.kind(), current.skin(), current.greeter(), current.name(), now - started, graphics.guiWidth() * 2);
		pose.popMatrix();
	}
}
