//? if <1.21 {
/*package pupkin.brewersdelight.datagen;

import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import org.jetbrains.annotations.NotNull;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.client.texture.TankardTextures;
import pupkin.brewersdelight.item.BrewersItems;
import umpaz.brewinandchewin.common.item.BoozeItem;

import java.util.concurrent.CompletableFuture;

/^^
 * Gives every drink texture a .png.mcmeta, see TankardSpriteLoader.
 ^/
public class BDTextureMetadataProvider implements DataProvider
{
	private final PackOutput output;

	public BDTextureMetadataProvider(PackOutput output)
	{
		this.output = output;
	}

	@Override
	public @NotNull CompletableFuture<?> run(@NotNull CachedOutput cache)
	{
		JsonObject loader = new JsonObject();
		loader.addProperty("loader", BrewersDelight.MOD_ID + ":" + TankardTextures.LOADER);
		JsonObject metadata = new JsonObject();
		metadata.add("forge", loader);

		return CompletableFuture.allOf(
				BrewersItems.DRINK_REGISTRIES.stream()
				      .flatMap(registry -> registry.getEntries().stream())
				      // Glass variants don't have a tankard layer
				      .filter(drink -> drink.get() instanceof BoozeItem && !drink.getId().getPath().endsWith("_glass"))
				      .map(drink -> DataProvider.saveStable(cache, metadata, output.getOutputFolder(PackOutput.Target.RESOURCE_PACK)
				                                                                   .resolve(BrewersDelight.MOD_ID)
				                                                                   .resolve("textures/item/drink/" + drink.getId().getPath() + ".png.mcmeta")))
				      .toArray(CompletableFuture[]::new));
	}

	@Override
	public @NotNull String getName()
	{
		return "Drink texture metadata";
	}
}
*///?}
