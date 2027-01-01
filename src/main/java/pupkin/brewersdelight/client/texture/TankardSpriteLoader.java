//? if <1.21 {
/*package pupkin.brewersdelight.client.texture;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterTextureAtlasSpriteLoadersEvent;
import net.neoforged.neoforge.client.textures.ForgeTextureMetadata;
import net.neoforged.neoforge.client.textures.ITextureAtlasSpriteLoader;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pupkin.brewersdelight.BrewersDelight;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

/^^
 * Draws Brewin' and Chewin's tankard under drink textures whose .png.mcmeta has
 * {@code {"forge": {"loader": "brewersdelight:tankard"}}}. See {@link TankardTextures}.
 ^/
@EventBusSubscriber(modid = BrewersDelight.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class TankardSpriteLoader implements ITextureAtlasSpriteLoader
{
	public static final ResourceLocation TANKARD = new ResourceLocation("brewinandchewin", "textures/item/tankard.png");

	@SubscribeEvent
	public static void register(RegisterTextureAtlasSpriteLoadersEvent event)
	{
		event.register(TankardTextures.LOADER, new TankardSpriteLoader());
	}

	@Override
	public @Nullable SpriteContents loadContents(ResourceLocation name, Resource resource, FrameSize frameSize, NativeImage image,
	                                             AnimationMetadataSection animationMeta, ForgeTextureMetadata forgeMeta)
	{
		// Textures load while resources reload
		Optional<Resource> tankardResource = Minecraft.getInstance().getResourceManager().getResource(TANKARD);
		if (tankardResource.isEmpty()) {
			BrewersDelight.LOGGER.warn("No {} to draw {} in", TANKARD, name);
			return null; // the drink texture as it is
		}

		try (InputStream input = tankardResource.get().open(); NativeImage tankard = NativeImage.read(input)) {
			FrameSize tankardFrame = tankardResource.get().metadata().getSection(AnimationMetadataSection.SERIALIZER)
			                                        .orElse(AnimationMetadataSection.EMPTY)
			                                        .calculateFrameSize(tankard.getWidth(), tankard.getHeight());
			TankardTextures.Result result = TankardTextures.combine(pixels(tankard), tankardFrame.width(), tankardFrame.height(),
			                                                        pixels(image), frameSize.width(), frameSize.height());

			TankardTextures.Image drawn = result.image();
			NativeImage combined = new NativeImage(drawn.width(), drawn.height(), false);
			for (int y = 0; y < drawn.height(); y++) {
				for (int x = 0; x < drawn.width(); x++) {
					combined.setPixelRGBA(x, y, drawn.pixels()[y * drawn.width() + x]);
				}
			}
			SpriteContents contents = new SpriteContents(name, new FrameSize(result.frameWidth(), result.frameHeight()), combined, animationMeta, forgeMeta);
			image.close();
			return contents;
		} catch (IOException | RuntimeException e) {
			BrewersDelight.LOGGER.warn("Could not read {} to draw {} in", TANKARD, name, e);
			return null;
		}
	}

	private static TankardTextures.Image pixels(NativeImage image)
	{
		int width = image.getWidth(), height = image.getHeight();
		int[] pixels = new int[width * height];
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				pixels[y * width + x] = image.getPixelRGBA(x, y);
			}
		}
		return new TankardTextures.Image(pixels, width, height);
	}

	@Override
	public @NotNull TextureAtlasSprite makeSprite(ResourceLocation atlasName, SpriteContents contents, int atlasWidth, int atlasHeight,
	                                              int spriteX, int spriteY, int mipmapLevel)
	{
		return new TextureAtlasSprite(atlasName, contents, atlasWidth, atlasHeight, spriteX, spriteY) {};
	}
}
*///?}
