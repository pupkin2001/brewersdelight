package pupkin.brewersdelight.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
//~ if <1.21 'neoforged.neoforge.registries.DeferredItem' -> 'minecraftforge.registries.RegistryObject'
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.item.BrewersItems;
import pupkin.brewersdelight.tag.BrewersTags;
import umpaz.brewinandchewin.common.item.BoozeItem;
import umpaz.brewinandchewin.common.registry.BnCItems;
import umpaz.brewinandchewin.common.tag.BnCTags;
import vectorwing.farmersdelight.common.tag.CompatibilityTags;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class BDItemTagProvider extends ItemTagsProvider
{
	static final List<DeferredItem<Item>> COOKED_DRINKS = List.of(BrewersItems.COMPOTE, BrewersItems.GLUHWEIN);
	
	private static final TagKey<Item> ORIGINS_IGNORE_DIET = ItemTags.create(ResourceLocation.fromNamespaceAndPath("origins", "ignore_diet"));
	
	public BDItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider,
	                         CompletableFuture<TagsProvider.TagLookup<Block>> blockTagProvider,
	                         @Nullable ExistingFileHelper existingFileHelper)
	{
		super(output, provider, blockTagProvider, BrewersDelight.MOD_ID, existingFileHelper);
	}
	
	/**
	 * {@link BrewersItems#CHALLENGE_DRINKS} but for Brewin' and Chewin's drinks
	 */
	static List<Item> bncChallengeDrinks()
	{
		return List.of(BnCItems.DREAD_NOG, BnCItems.STEEL_TOE_STOUT, BnCItems.WITHERING_DROSS);
	}
	
	@Override
	protected void addTags(HolderLookup.@NotNull Provider provider)
	{
		List<DeferredRegister.Items> drinkRegistries = List.of(
				BrewersItems.DRINKS,
				BrewersItems.VINTAGE_DRINKS,
				BrewersItems.CHALLENGE_DRINKS
		                                                      );
		
		drinkRegistries.forEach(registry -> registry.getEntries().forEach(item -> {
			if (item.get() instanceof BoozeItem) {
				//~ if <1.21 'BnCTags.Items.' -> 'BnCTags.'
				tag(COOKED_DRINKS.contains(item) ? ORIGINS_IGNORE_DIET : BnCTags.Items.FERMENTED_DRINKS).add(item.get());
			}
		}));
		
		addBoozeItems(BrewersItems.VINTAGE_DRINKS, BrewersTags.VINTAGE_DRINKS);
		bncChallengeDrinks().forEach(drink -> tag(BrewersTags.CHALLENGE_DRINKS).addOptional(BuiltInRegistries.ITEM.getKey(drink)));
		addBoozeItems(BrewersItems.CHALLENGE_DRINKS, BrewersTags.CHALLENGE_DRINKS);
		
		//? if >=1.21 {
		tag(BnCTags.Items.FOOD_CHEESE_WEDGE).add(BrewersItems.FROSTSTONE_CHEESE_WEDGE.get());
		tag(BnCTags.Items.CHEESE_WHEELS_RIPE).add(BrewersItems.FROSTSTONE_CHEESE_WHEEL.get());
		tag(BnCTags.Items.CHEESE_WHEELS_UNRIPE).add(BrewersItems.UNRIPE_FROSTSTONE_CHEESE_WHEEL.get());
		//?} else
		//tag(BnCTags.CHEESE_WEDGES).add(BrewersItems.FROSTSTONE_CHEESE_WEDGE.get());
		
		addIngredientTags();
		addSeasonTags();
	}
	
	private void addSeasonTags()
	{
		tag(CompatibilityTags.SERENE_SEASONS_SPRING_CROPS).add(BrewersItems.CATTAIL_ITEM.get());
		tag(CompatibilityTags.SERENE_SEASONS_SUMMER_CROPS).add(BrewersItems.CATTAIL_ITEM.get());
		tag(CompatibilityTags.SERENE_SEASONS_WINTER_CROPS).add(BrewersItems.SNOW_FUNGUS_ITEM.get());
	}
	
	private void addIngredientTags()
	{
		tag(BrewersTags.APPLES).add(Items.APPLE);
		addOptionalTags(BrewersTags.APPLES, "fruits/apple");
		//? if >=1.21 {
		addOptionalTags(BrewersTags.FRUITS, "foods/fruit", "fruits");
		//?} else {
		/*tag(BrewersTags.FRUITS).add(Items.APPLE, Items.MELON_SLICE);
		addOptionalTags(BrewersTags.FRUITS, "fruits");
		*///?}
		// Other mods fruit tags are too broad for drink recipes
		for (Item item : List.of(Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.CHORUS_FRUIT)) {
			tag(BrewersTags.FRUITS).getInternalBuilder().remove(TagEntry.element(BuiltInRegistries.ITEM.getKey(item)));
		}
		removeOptionalTags(BrewersTags.FRUITS, "nuts", "bellpeppers", "olives");
		//? if >=1.21
		removeOptionalTags(BrewersTags.FRUITS, "seeds/honeydew");
		tag(BrewersTags.VZVAR_FRUITS).addTag(BrewersTags.APPLES);
		addOptionalTags(BrewersTags.VZVAR_FRUITS, "fruits/cherry", "crops/cherry", "cherries");
		//? if >=1.21 {
		addOptionalTags(BrewersTags.GRAIN, "crops/grain", "grain");
		// Not all seeds, as Farmer's Delight rice also counts as seeds
		removeOptionalTags(BrewersTags.GRAIN, "seeds/barley", "seeds/corn", "seeds/oat", "seeds/rice");
		//?}
		addOptionalTags(BrewersTags.BARLEY, "crops/barley", "grain/barley");
		addOptionalTags(BrewersTags.GINGER, "crops/ginger", "vegetables/ginger", "gingers");
		addOptionalTags(BrewersTags.GRAPES, "fruits/grape", "crops/grape", "grapes");
	}
	
	private void removeOptionalTags(TagKey<Item> tagKey, String... commonTags)
	{
		for (String commonTag : commonTags) {
			tag(tagKey).getInternalBuilder().remove(TagEntry.optionalTag(ResourceLocation.fromNamespaceAndPath(BrewersTags.COMMON_NAMESPACE, commonTag)));
		}
	}
	
	// Tags that may not exist
	private void addOptionalTags(TagKey<Item> tagKey, String... commonTags)
	{
		for (String commonTag : commonTags) {
			tag(tagKey).addOptionalTag(ResourceLocation.fromNamespaceAndPath(BrewersTags.COMMON_NAMESPACE, commonTag));
		}
	}
	
	private void addBoozeItems(DeferredRegister.Items registry, TagKey<Item> tagKey)
	{
		registry.getEntries().forEach(item -> {
			if (item.get() instanceof BoozeItem) {
				tag(tagKey).add(item.getKey());
			}
		});
	}
}
