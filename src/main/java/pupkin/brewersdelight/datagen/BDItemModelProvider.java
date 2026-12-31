package pupkin.brewersdelight.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredRegister;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.item.BrewersItems;

public class BDItemModelProvider extends ItemModelProvider
{
	public BDItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper)
	{
		super(output, BrewersDelight.MOD_ID, existingFileHelper);
	}
	
	@Override
	protected void registerModels()
	{
		BrewersItems.DRINK_REGISTRIES.forEach(this::processRegistry);
	}
	
	private void processRegistry(DeferredRegister.Items registry)
	{
		registry.getEntries().forEach(item -> {
			String itemName = item.getId().getPath();
			
			if (itemName.endsWith("_glass")) {
				String baseName = itemName.substring(0, itemName.length() - 6); // Remove "_glass"
				withExistingParent(itemName, "farmersdelight:item/mug")
						.texture("layer0", modLoc("item/drink/glass/" + baseName));
			} else {
				// TankardSpriteSource makes this texture from textures/drink
				if (!existingFileHelper.exists(modLoc("drink/" + itemName), TEXTURE)) {
					throw new IllegalStateException("Drink texture textures/drink/" + itemName + ".png does not exist");
				}
				existingFileHelper.trackGenerated(modLoc("item/drink/" + itemName), TEXTURE);
				withExistingParent(itemName, "farmersdelight:item/mug")
						.texture("layer0", modLoc("item/drink/" + itemName));
			}
		});
	}
}