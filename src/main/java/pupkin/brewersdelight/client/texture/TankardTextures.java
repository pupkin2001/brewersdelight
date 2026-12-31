package pupkin.brewersdelight.client.texture;

import pupkin.brewersdelight.BrewersDelight;

import java.util.function.BooleanSupplier;

/**
 * Drink textures only contain pixels for its liquid
 * When loading textures, Brewin' and Chewin' tankard is drawn under them
 */
public final class TankardTextures
{
	public static final String LOADER = "tankard";
	public static final String DIRECTORY_FIELD = "directory", PREFIX_FIELD = "prefix", TANKARD_FIELD = "tankard";
	
	private TankardTextures() {}
	
	/**
	 * @param namespace        Of the texture found
	 * @param name             Its path inside the directory, without .png
	 * @param spriteHasTexture Whether textures/(prefix)(name).png exists
	 */
	public static boolean drawsTankard(String namespace, String name, BooleanSupplier spriteHasTexture) {
		return namespace.equals(BrewersDelight.MOD_ID) && !name.contains("/") && !spriteHasTexture.getAsBoolean();
	}
	
	/**
	 * Draws the drink over the tankard
	 */
	public static Result combine(Image tankard, int tankardFrameWidth, int tankardFrameHeight,
	                             Image drink, int frameWidth, int frameHeight) {
		boolean animated = drink.width() > frameWidth || drink.height() > frameHeight;
		int scale = !animated
				&& tankardFrameWidth % frameWidth == 0
				&& tankardFrameHeight % frameHeight == 0
				&& tankardFrameWidth / frameWidth == tankardFrameHeight / frameHeight
				? tankardFrameWidth / frameWidth : 1;
		
		int width = drink.width() * scale, height = drink.height() * scale;
		int frameW = frameWidth * scale, frameH = frameHeight * scale;
		
		int[] tankardTile = new int[frameW * frameH];
		for (int y = 0; y < frameH; y++) {
			int ty = y * tankardFrameHeight / frameH;
			for (int x = 0; x < frameW; x++) {
				tankardTile[y * frameW + x] =
						tankard.pixels()[ty * tankard.width() + x * tankardFrameWidth / frameW];
			}
		}
		
		int[] pixels = new int[width * height];
		int[] drinkPixels = drink.pixels();
		int drinkWidth = drink.width();
		for (int y = 0; y < height; y++) {
			int dRow = y / scale * drinkWidth;
			int tRow = y % frameH * frameW;
			for (int x = 0; x < width; x++) {
				pixels[y * width + x] = paint(drinkPixels[dRow + x / scale], tankardTile[tRow + x % frameW]);
			}
		}
		return new Result(new Image(pixels, width, height), frameW, frameH, scale);
	}
	
	/**
	 * One pixel painted over another ("alpha over").
	 */
	private static int paint(int over, int under) {
		int a = over >>> 24;
		if (a == 0) return under;
		if (a == 255) return over;
		int wOver = a * 255, wUnder = (under >>> 24) * (255 - a), w = wOver + wUnder;
		int pixel = (w + 127) / 255 << 24;
		for (int s = 0; s < 24; s += 8)
			pixel |= ((over >>> s & 0xFF) * wOver + (under >>> s & 0xFF) * wUnder + w / 2) / w << s;
		return pixel;
	}
	
	public record Image(int[] pixels, int width, int height) {}
	
	public record Result(Image image, int frameWidth, int frameHeight, int scale) {}
}
