package de.mrtom.joinanimation;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
	private static final int ROW = 24;
	private EditBox nameBox;
	private String typed = "";
	private int page;

	public MenuScreen() {
		super(Component.literal("Join Animation"));
	}

	@Override
	protected void init() {
		Config config = Config.get();
		int left = width / 2 - 155;
		nameBox = new EditBox(font, left, 32, 200, 20, Component.literal("Spielername"));
		nameBox.setMaxLength(16);
		nameBox.setValue(typed);
		nameBox.setResponder(value -> typed = value);
		addRenderableWidget(nameBox);
		button("Hinzufügen", left + 205, 32, 105, () -> {
			config.add(typed.trim());
			typed = "";
			page = Integer.MAX_VALUE;
			rebuildWidgets();
		});

		int perPage = Math.max(1, (height - 120) / ROW);
		int pages = Math.max(1, (config.players.size() + perPage - 1) / perPage);
		page = Math.max(0, Math.min(page, pages - 1));
		for (int i = 0; i < perPage && page * perPage + i < config.players.size(); i++) {
			Config.Entry entry = config.players.get(page * perPage + i);
			int y = 60 + i * ROW;
			button("Online: " + onOff(entry.online), left + 100, y, 65, () -> {
				entry.online = !entry.online;
				config.save();
				rebuildWidgets();
			});
			button("Offline: " + onOff(entry.offline), left + 168, y, 65, () -> {
				entry.offline = !entry.offline;
				config.save();
				rebuildWidgets();
			});
			button("Gruß", left + 254, y, 32, () -> {
				JoinAnimationClient.greet(entry.name);
				onClose();
			});
			button("▶", left + 235, y, 18, () -> {
				JoinAnimationClient.play(entry.name, true);
				JoinAnimationClient.play(entry.name, false);
				onClose();
			});
			button("X", left + 289, y, 20, () -> {
				config.players.remove(entry);
				config.save();
				rebuildWidgets();
			});
		}

		button("<", width / 2 - 125, height - 28, 20, () -> {
			page--;
			rebuildWidgets();
		});
		button("Fertig", width / 2 - 100, height - 28, 200, this::onClose);
		button(">", width / 2 + 105, height - 28, 20, () -> {
			page++;
			rebuildWidgets();
		});
	}

	private static String onOff(boolean value) {
		return value ? "§aAN" : "§cAUS";
	}

	private void button(String label, int x, int y, int w, Runnable action) {
		addRenderableWidget(Button.builder(Component.literal(label), b -> action.run()).bounds(x, y, w, 20).build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);
		graphics.text(font, "Join Animation - Spieler auswählen", width / 2 - 155, 16, 0xFFFFFFFF, true);
		Config config = Config.get();
		int perPage = Math.max(1, (height - 120) / ROW);
		for (int i = 0; i < perPage && page * perPage + i < config.players.size(); i++) {
			graphics.text(font, config.players.get(page * perPage + i).name, width / 2 - 155, 66 + i * ROW, 0xFFFFFFFF, true);
		}
	}
}
