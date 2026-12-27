package de.mrtom.joinanimation;

/** Zeichenfläche in "Einheiten": 1 Einheit = halber GUI-Pixel. */
public interface Canvas {
	void fill(int x1, int y1, int x2, int y2, int argb);

	/** size = Vergrößerung der Schrift in Einheiten */
	void text(String text, int x, int y, int argb, float size);
}
