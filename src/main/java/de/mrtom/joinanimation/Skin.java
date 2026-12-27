package de.mrtom.joinanimation;

import java.awt.image.BufferedImage;

/** Skin-Pixel im 64x64- oder 64x32-Format. */
public final class Skin {
	private final BufferedImage image;
	public final boolean slim;

	public Skin(BufferedImage image, boolean slim) {
		this.image = image;
		this.slim = slim;
	}

	public boolean legacy() {
		return image.getHeight() < 64;
	}

	public int pixel(int x, int y) {
		if (x < 0 || y < 0 || x >= image.getWidth() || y >= image.getHeight()) return 0;
		return image.getRGB(x, y);
	}

	/** Ersatz-Skin, falls der echte nicht geladen werden kann. */
	public static Skin fallback() {
		BufferedImage img = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
		rect(img, 8, 8, 8, 8, 0xFFC68E6F);
		rect(img, 8, 8, 8, 2, 0xFF3B2716);
		rect(img, 9, 12, 2, 1, 0xFF3A4FA0);
		rect(img, 13, 12, 2, 1, 0xFF3A4FA0);
		rect(img, 20, 20, 8, 12, 0xFF10A0A8);
		rect(img, 44, 20, 4, 12, 0xFFC68E6F);
		rect(img, 36, 52, 4, 12, 0xFFC68E6F);
		rect(img, 44, 20, 4, 4, 0xFF10A0A8);
		rect(img, 36, 52, 4, 4, 0xFF10A0A8);
		rect(img, 4, 20, 4, 12, 0xFF3C3C9C);
		rect(img, 20, 52, 4, 12, 0xFF34348A);
		// Seite, Rücken: Kopf, Körper, Arme, Beine
		rect(img, 16, 8, 8, 8, 0xFFC68E6F);
		rect(img, 16, 8, 8, 2, 0xFF3B2716);
		rect(img, 20, 10, 4, 4, 0xFF3B2716);
		rect(img, 17, 12, 1, 1, 0xFF3A4FA0);
		rect(img, 24, 8, 8, 8, 0xFF3B2716);
		rect(img, 32, 20, 8, 12, 0xFF10A0A8);
		rect(img, 52, 20, 4, 12, 0xFFC68E6F);
		rect(img, 44, 52, 4, 12, 0xFFC68E6F);
		rect(img, 52, 20, 4, 4, 0xFF10A0A8);
		rect(img, 44, 52, 4, 4, 0xFF10A0A8);
		rect(img, 12, 20, 4, 12, 0xFF3C3C9C);
		rect(img, 28, 52, 4, 12, 0xFF34348A);
		return new Skin(img, false);
	}

	private static void rect(BufferedImage img, int x, int y, int w, int h, int argb) {
		for (int i = x; i < x + w; i++) {
			for (int j = y; j < y + h; j++) img.setRGB(i, j, argb);
		}
	}
}
