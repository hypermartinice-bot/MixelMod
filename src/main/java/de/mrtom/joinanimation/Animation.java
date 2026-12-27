package de.mrtom.joinanimation;

/** Zeichnet die Animation. t = Millisekunden seit Start. */
public final class Animation {
	public enum Kind { ONLINE, OFFLINE, GREETING }

	public static final long DURATION = 4000;
	public static final int W = 204;
	private static final int H = 136;
	private static final float U = 2.25f; // Einheiten pro Skin-Pixel
	private static final int DOOR_X = 10, DOOR_Y = 44, DOOR_W = 37, DOOR_H = 78;
	private static final int FEET = 128, STAND = 88, GREETER = 162;

	private enum Head { FRONT, LEFT, BACK }

	private final Canvas c;
	private int originX, originY;
	private int clipX1, clipY1, clipX2, clipY2;

	private Animation(Canvas c) {
		this.c = c;
		noClip();
	}

	/** greeter wird nur bei GREETING gebraucht, sonst null. screenWidth in Einheiten. */
	public static void draw(Canvas canvas, Kind kind, Skin skin, Skin greeter, String name, long t, int screenWidth) {
		if (t < 0 || t >= DURATION) return;
		new Animation(canvas).render(kind, skin, greeter, name, t, screenWidth);
	}

	private void render(Kind kind, Skin skin, Skin greeter, String name, long t, int screenWidth) {
		float slide = ease(range(t, 0, 300)) * (1 - ease(range(t, 3650, DURATION)));
		originX = (screenWidth - W) / 2;
		originY = Math.round(-H - 4 + slide * (H + 10));
		int accent = kind == Kind.ONLINE ? 0xFF3CE06A : kind == Kind.OFFLINE ? 0xFFFF4F4F : 0xFFFFCD46;
		boolean leaving = kind == Kind.OFFLINE;

		rect(0, 0, W, H, 0xE0141620);
		rect(0, 0, W, 3, accent);
		String status = switch (kind) {
			case ONLINE -> "ist ONLINE";
			case OFFLINE -> "ist OFFLINE";
			case GREETING -> "begrüßt dich!";
		};
		c.text(name, originX + 8, originY + 8, 0xFFFFFFFF, 1.6f);
		c.text(status, originX + 8, originY + 25, accent, 1.4f);

		float open = leaving
				? ease(range(t, 800, 1300)) * (1 - ease(range(t, 2600, 3100)))
				: ease(range(t, 300, 800)) * (1 - ease(range(t, 2000, 2500)));
		rect(DOOR_X - 4, DOOR_Y - 4, DOOR_W + 8, DOOR_H + 4, 0xFF6B4A2B);
		rect(DOOR_X, DOOR_Y, DOOR_W, DOOR_H, 0xFF05050A);

		// depth: 0 = in der Tür, 1 = davor. side: 0 = bei der Tür, 1 = am Stehplatz
		float depth, side;
		boolean walking, visible;
		Head head = Head.FRONT;
		if (leaving) {
			side = 1 - ease(range(t, 950, 1800));
			depth = 1 - ease(range(t, 1800, 2600));
			walking = t > 950 && t < 2600;
			visible = t < 2650;
			if (t >= 700) head = t < 950 ? Head.LEFT : Head.BACK;
		} else {
			depth = ease(range(t, 700, 1300));
			side = ease(range(t, 1300, 1900));
			walking = t > 700 && t < 1900;
			visible = t >= 700;
		}

		boolean inFront = depth >= 0.95f;
		if (inFront) door(open);
		if (visible) {
			float unit = U * (0.82f + 0.18f * depth);
			float centerX = DOOR_X + DOOR_W / 2f + side * (STAND - DOOR_X - DOOR_W / 2f);
			float feet = DOOR_Y + DOOR_H - 3 + depth * (FEET - DOOR_Y - DOOR_H + 3);
			if (!inFront) clip(DOOR_X, DOOR_Y, DOOR_X + DOOR_W, DOOR_Y + DOOR_H);
			float arm = kind == Kind.ONLINE ? waveAngle(t, 2000) : 0;
			figure(skin, centerX, feet, unit, 0.4f + 0.6f * depth, t, walking, arm, head);
			noClip();
		}
		if (!inFront) door(open);

		if (kind == Kind.GREETING && greeter != null) {
			// schaut erst dich an, dann kurz in die Kamera
			Head look = t >= 2600 && t < 3300 ? Head.FRONT : Head.LEFT;
			figure(greeter, GREETER, FEET, U, 1, t, false, waveAngle(t, 1500), look);
		}
	}

	/** Winkel des Arms: 0 = hängt, dann seitlich nach oben, dann winken. */
	private static float waveAngle(long t, long start) {
		if (t < start) return 0;
		float raise = ease(range(t, start, start + 500)) * 150;
		if (t < start + 500) return raise;
		return 150 + (float) Math.sin((t - start - 500) / 100.0) * 20;
	}

	private void door(float open) {
		int width = Math.round(DOOR_W - open * (DOOR_W - 5));
		rect(DOOR_X, DOOR_Y, width, DOOR_H, 0xFF9C6B3C);
		rect(DOOR_X + width - 1, DOOR_Y, 1, DOOR_H, 0xFF5A3B20);
		if (width > 14) {
			rect(DOOR_X + 4, DOOR_Y + 6, width - 8, 27, 0xFF85592F);
			rect(DOOR_X + 4, DOOR_Y + 40, width - 8, 31, 0xFF85592F);
			rect(DOOR_X + width - 8, DOOR_Y + 37, 4, 4, 0xFFFFD84A);
		}
	}

	/** Spieler, 16 x 32 Skin-Pixel. Von hinten sind links und rechts vertauscht. */
	private void figure(Skin s, float centerX, float feetY, float unit, float light, long t, boolean walking, float armAngle, Head head) {
		int step = walking ? (int) ((t / 150) % 2) : -1;
		float left = centerX - 8 * unit;
		float top = feetY - 32 * unit;
		float legY = top + 20 * unit;
		float liftA = step == 0 ? 1.5f * unit : 0;
		float liftB = step == 1 ? 1.5f * unit : 0;
		boolean old = s.legacy();
		boolean back = head == Head.BACK;
		int arm = s.slim ? 3 : 4;

		Box rightLeg = new Box(back ? 12 : 4, 20, back ? 12 : 4, old ? -1 : 36, 4, false);
		Box leftLeg = old ? new Box(back ? 12 : 4, 20, -1, -1, 4, true)
				: new Box(back ? 28 : 20, 52, back ? 12 : 4, 52, 4, false);
		Box body = new Box(back ? 32 : 20, 20, old ? -1 : back ? 32 : 20, 36, 8, false);
		Box rightArm = new Box(back ? 48 + arm : 44, 20, old ? -1 : back ? 48 + arm : 44, 36, arm, false);
		Box leftArm = old ? new Box(back ? 48 + arm : 44, 20, -1, -1, arm, true)
				: new Box(back ? 40 + arm : 36, 52, back ? 56 + arm : 52, 52, arm, false);

		// Vorne steht das rechte Bein / der rechte Arm links im Bild
		part(s, back ? leftLeg : rightLeg, 12, left + 4 * unit, legY - liftA, unit, light);
		part(s, back ? rightLeg : leftLeg, 12, left + 8 * unit, legY - liftB, unit, light);
		part(s, body, 12, left + 4 * unit, top + 8 * unit, unit, light);
		part(s, back ? leftArm : rightArm, 12, left + (4 - arm) * unit, top + 8 * unit, unit, light);
		Box other = back ? rightArm : leftArm;
		if (armAngle > 0) raisedArm(s, other, left + 13 * unit, top + 9 * unit, unit, light, armAngle);
		else part(s, other, 12, left + 12 * unit, top + 8 * unit, unit, light);

		int u = head == Head.FRONT ? 8 : head == Head.LEFT ? 16 : 24;
		part(s, new Box(u, 8, u + 32, 8, 8, false), 8, left + 4 * unit, top, unit, light);
	}

	/** Ausschnitt aus dem Skin: Grundebene (u, v) und zweite Ebene (ou, ov), ou < 0 = keine. */
	private record Box(int u, int v, int ou, int ov, int w, boolean mirror) {}

	private void part(Skin s, Box b, int h, float x, float y, float unit, float light) {
		for (int row = 0; row < h; row++) {
			for (int col = 0; col < b.w(); col++) {
				int x1 = Math.round(x + col * unit);
				int y1 = Math.round(y + row * unit);
				rect(x1, y1, Math.round(x + (col + 1) * unit) - x1, Math.round(y + (row + 1) * unit) - y1,
						shade(color(s, b, col, row), light));
			}
		}
	}

	/** Dreht den Arm um die Schulter, Einheit für Einheit, damit keine Löcher entstehen. */
	private void raisedArm(Skin s, Box b, float pivotX, float pivotY, float unit, float light, float degrees) {
		double sin = Math.sin(Math.toRadians(degrees));
		double cos = Math.cos(Math.toRadians(degrees));
		int reach = (int) Math.ceil(12 * unit);
		for (int y = (int) pivotY - reach; y <= pivotY + reach; y++) {
			for (int x = (int) pivotX - reach; x <= pivotX + reach; x++) {
				double dx = (x + 0.5 - pivotX) / unit;
				double dy = (y + 0.5 - pivotY) / unit;
				int col = (int) Math.floor(dx * cos - dy * sin + 1);
				int row = (int) Math.floor(dx * sin + dy * cos + 1);
				if (col >= 0 && col < b.w() && row >= 0 && row < 12) rect(x, y, 1, 1, shade(color(s, b, col, row), light));
			}
		}
	}

	private int color(Skin s, Box b, int col, int row) {
		if (b.mirror()) col = b.w() - 1 - col;
		int base = s.pixel(b.u() + col, b.v() + row) | 0xFF000000;
		if (b.ou() < 0) return base;
		int over = s.pixel(b.ou() + col, b.ov() + row);
		// Alte Skins haben beim Hut oft eine deckende schwarze Fläche
		if ((over >>> 24) < 128 || (s.legacy() && over == 0xFF000000)) return base;
		return over | 0xFF000000;
	}

	private static int shade(int argb, float light) {
		int r = (int) ((argb >> 16 & 255) * light);
		int g = (int) ((argb >> 8 & 255) * light);
		int b = (int) ((argb & 255) * light);
		return 0xFF000000 | r << 16 | g << 8 | b;
	}

	private void rect(int x, int y, int w, int h, int argb) {
		int x1 = Math.max(x, clipX1);
		int y1 = Math.max(y, clipY1);
		int x2 = Math.min(x + w, clipX2);
		int y2 = Math.min(y + h, clipY2);
		if (x2 > x1 && y2 > y1) c.fill(originX + x1, originY + y1, originX + x2, originY + y2, argb);
	}

	private void clip(int x1, int y1, int x2, int y2) {
		clipX1 = x1;
		clipY1 = y1;
		clipX2 = x2;
		clipY2 = y2;
	}

	private void noClip() {
		clip(-10000, -10000, 10000, 10000);
	}

	private static float range(long t, long from, long to) {
		return Math.max(0, Math.min(1, (t - from) / (float) (to - from)));
	}

	private static float ease(float p) {
		return p * p * (3 - 2 * p);
	}
}
