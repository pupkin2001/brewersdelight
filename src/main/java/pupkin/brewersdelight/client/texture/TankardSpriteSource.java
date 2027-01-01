//? if >=1.21 {
package pupkin.brewersdelight.client.texture;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.client.resources.metadata.animation.AnimationMetadataSection;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceMetadata;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;
import org.jetbrains.annotations.NotNull;
import pupkin.brewersdelight.BrewersDelight;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

/**
 * Atlas source that loads drink textures drawn over B&C tankard texture.
 * Used in assets/minecraft/atlases/blocks.json, see {@link TankardTextures}.
 * @param directory Where the drink textures are, inside textures/, direct contents only
 * @param prefix    What the sprite names start with, for example item/drink/
 * @param tankard   The texture to draw on top of
 */
@EventBusSubscriber(modid = BrewersDelight.MOD_ID, value = Dist.CLIENT)
public record TankardSpriteSource(String directory, String prefix, ResourceLocation tankard) implements SpriteSource
{
	public static final MapCodec<TankardSpriteSource> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
			Codec.STRING.fieldOf(TankardTextures.DIRECTORY_FIELD).forGetter(TankardSpriteSource::directory),
			Codec.STRING.fieldOf(TankardTextures.PREFIX_FIELD).forGetter(TankardSpriteSource::prefix),
			ResourceLocation.CODEC.fieldOf(TankardTextures.TANKARD_FIELD).forGetter(TankardSpriteSource::tankard)
	                                                                                                                ).apply(instance, TankardSpriteSource::new));
	public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);
	
	@SubscribeEvent
	public static void register(RegisterSpriteSourceTypesEvent event)
	{
		event.register(ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, TankardTextures.LOADER), TYPE);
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
	public void run(@NotNull ResourceManager resourceManager, @NotNull Output output)
	{
		FileToIdConverter files = new FileToIdConverter("textures/" + directory, ".png");
		files.listMatchingResources(resourceManager).forEach((file, resource) -> {
			ResourceLocation name = files.fileToId(file), id = name.withPrefix(prefix);
			if (!TankardTextures.drawsTankard(name.getNamespace(), name.getPath(),
			                                  () -> resourceManager.getResource(TEXTURE_ID_CONVERTER.idToFile(id)).isPresent())) { return; }
			output.add(id, loader -> loader.loadSprite(id, resource,
			                                           (spriteId, frameSize, image, metadata) -> combine(resourceManager, spriteId, frameSize, image, metadata)));
		});
	}
	
	private SpriteContents combine(ResourceManager resourceManager, ResourceLocation id, FrameSize frameSize, NativeImage image,
	                               ResourceMetadata metadata)
	{
		Optional<Resource> tankardResource = resourceManager.getResource(TEXTURE_ID_CONVERTER.idToFile(tankard));
		if (tankardResource.isEmpty()) {
			BrewersDelight.LOGGER.warn("No {} to draw {} in", tankard, id);
			return new SpriteContents(id, frameSize, image, metadata);
		}
		
		try (InputStream input = tankardResource.get().open(); NativeImage tankardImage = NativeImage.read(input)) {
			FrameSize tankardFrame = tankardResource.get().metadata().getSection(AnimationMetadataSection.SERIALIZER)
			                                        .orElse(AnimationMetadataSection.EMPTY)
			                                        .calculateFrameSize(tankardImage.getWidth(), tankardImage.getHeight());
			TankardTextures.Result result = TankardTextures.combine(pixels(tankardImage), tankardFrame.width(), tankardFrame.height(),
			                                                        pixels(image), frameSize.width(), frameSize.height());
			
			TankardTextures.Image drawn = result.image();
			NativeImage combined = new NativeImage(drawn.width(), drawn.height(), false);
			for (int y = 0; y < drawn.height(); y++) {
				for (int x = 0; x < drawn.width(); x++) {
					combined.setPixelRGBA(x, y, drawn.pixels()[y * drawn.width() + x]);
				}
			}
			SpriteContents contents = new SpriteContents(id, new FrameSize(result.frameWidth(), result.frameHeight()), combined, metadata);
			image.close();
			return contents;
		} catch (IOException | RuntimeException e) {
			BrewersDelight.LOGGER.warn("Could not read {} to draw {} in", tankard, id, e);
			return new SpriteContents(id, frameSize, image, metadata);
		}
	}
	
	@Override
	public @NotNull SpriteSourceType type()
	{
		return TYPE;
	}
}
//?}
