package pupkin.brewersdelight.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import pupkin.brewersdelight.BrewersDelight;

import java.util.concurrent.CompletableFuture;

//~ if <1.21 'MOD_ID' -> 'MOD_ID, bus = EventBusSubscriber.Bus.MOD'
@EventBusSubscriber(modid = BrewersDelight.MOD_ID)
public class DataGenerators
{
	@SubscribeEvent
	public static void gatherData(GatherDataEvent event)
	{
		DataGenerator generator = event.getGenerator();
		PackOutput packOutput = generator.getPackOutput();
		CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
		ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
		
		BDBlockTagProvider blockTags = new BDBlockTagProvider(packOutput, lookupProvider, existingFileHelper);
		generator.addProvider(event.includeServer(), blockTags);
		generator.addProvider(event.includeClient(), new BDItemModelProvider(packOutput, existingFileHelper));
		//? if <1.21
		//generator.addProvider(event.includeClient(), new BDTextureMetadataProvider(packOutput));
		generator.addProvider(event.includeServer(), new BDItemTagProvider(packOutput, lookupProvider, blockTags.contentsGetter(), existingFileHelper));
		generator.addProvider(event.includeServer(), new BDAdvancementProvider(packOutput, lookupProvider, existingFileHelper));
		//~ if <1.21 '(packOutput, lookupProvider)' -> '(packOutput)'
		generator.addProvider(event.includeServer(), new BDRecipeProvider(packOutput, lookupProvider));
		generator.addProvider(event.includeServer(), new BDFluidDisplayProvider(packOutput));
	}
}
