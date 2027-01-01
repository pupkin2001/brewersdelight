package pupkin.brewersdelight.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.NotNull;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.block.BrewersBlocks;
//? if >=1.21
import umpaz.brewinandchewin.common.tag.BnCTags;
import vectorwing.farmersdelight.common.tag.CompatibilityTags;
import vectorwing.farmersdelight.common.tag.ModTags;

import javax.annotation.Nullable;
import java.util.concurrent.CompletableFuture;

public class BDBlockTagProvider extends BlockTagsProvider
{
	public BDBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper)
	{
		super(output, lookupProvider, BrewersDelight.MOD_ID, existingFileHelper);
	}
	
	@Override
	protected void addTags(HolderLookup.@NotNull Provider provider)
	{
		//? if >=1.21 {
		tag(BnCTags.Blocks.CHEESE_WHEELS_RIPE).add(BrewersBlocks.FROSTSTONE_CHEESE_WHEEL.get());
		tag(BnCTags.Blocks.CHEESE_WHEELS_UNRIPE).add(BrewersBlocks.UNRIPE_FROSTSTONE_CHEESE_WHEEL.get());
		//?}
		//~ if <1.21 'ModTags.Blocks.' -> 'ModTags.'
		tag(ModTags.Blocks.MINEABLE_WITH_KNIFE).add(BrewersBlocks.UNRIPE_FROSTSTONE_CHEESE_WHEEL.get(),
		                                            BrewersBlocks.FROSTSTONE_CHEESE_WHEEL.get());
		
		addSeasonTags();
	}
	
	private void addSeasonTags()
	{
		tag(CompatibilityTags.SERENE_SEASONS_SPRING_CROPS_BLOCK).add(BrewersBlocks.CATTAIL.get());
		tag(CompatibilityTags.SERENE_SEASONS_SUMMER_CROPS_BLOCK).add(BrewersBlocks.CATTAIL.get());
		// Only winter crops grow in snowy biomes
		tag(CompatibilityTags.SERENE_SEASONS_WINTER_CROPS_BLOCK).add(BrewersBlocks.SNOW_FUNGUS.get());
		// Serene Seasons can be set to break crops out of season, without drops
		tag(CompatibilityTags.SERENE_SEASONS_UNBREAKABLE_FERTILE_CROPS).add(BrewersBlocks.CATTAIL.get(), BrewersBlocks.SNOW_FUNGUS.get());
	}
}
