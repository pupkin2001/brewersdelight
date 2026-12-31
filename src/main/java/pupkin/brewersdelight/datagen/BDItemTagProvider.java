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
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.item.BrewersItems;
import pupkin.brewersdelight.tag.BrewersTags;
import umpaz.brewinandchewin.common.item.BoozeItem;
import umpaz.brewinandchewin.common.registry.BnCItems;
import umpaz.brewinandchewin.common.tag.BnCTags;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class BDItemTagProvider extends ItemTagsProvider
{
	static final List<RegistryObject<Item>> COOKED_DRINKS = List.of(BrewersItems.COMPOTE, BrewersItems.GLUHWEIN);
	
	/**
	 * {@link BrewersItems#CHALLENGE_DRINKS} but for Brewin' and Chewin's drinks
	 */
	static final List<RegistryObject<Item>> BNC_CHALLENGE_DRINKS = List.of(BnCItems.DREAD_NOG, BnCItems.STEEL_TOE_STOUT, BnCItems.WITHERING_DROSS);
	
	private static final TagKey<Item> ORIGINS_IGNORE_DIET = ItemTags.create(ResourceLocation.fromNamespaceAndPath("origins", "ignore_diet"));
	
	public BDItemTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> provider,
	                         CompletableFuture<TagsProvider.TagLookup<Block>> blockTagProvider,
	                         @Nullable ExistingFileHelper existingFileHelper)
	{
		super(output, provider, blockTagProvider, BrewersDelight.MOD_ID, existingFileHelper);
	}
	
	@Override
	protected void addTags(HolderLookup.@NotNull Provider provider)
	{
		List<DeferredRegister<Item>> drinkRegistries = List.of(
				BrewersItems.DRINKS,
				BrewersItems.VINTAGE_DRINKS,
				BrewersItems.CHALLENGE_DRINKS
		                                                      );
		
		drinkRegistries.forEach(registry -> registry.getEntries().forEach(item -> {
			if (item.get() instanceof BoozeItem) {
				tag(COOKED_DRINKS.contains(item) ? ORIGINS_IGNORE_DIET : BnCTags.FERMENTED_DRINKS).add(item.get());
			}
		}));
		
		addBoozeItems(BrewersItems.VINTAGE_DRINKS, BrewersTags.VINTAGE_DRINKS);
		BNC_CHALLENGE_DRINKS.forEach(drink -> tag(BrewersTags.CHALLENGE_DRINKS).addOptional(drink.getId()));
		addBoozeItems(BrewersItems.CHALLENGE_DRINKS, BrewersTags.CHALLENGE_DRINKS);

		tag(BnCTags.CHEESE_WEDGES).add(BrewersItems.FROSTSTONE_CHEESE_WEDGE.get());
		
		addIngredientTags();
	}
	
	private void addIngredientTags()
	{
		tag(BrewersTags.APPLES).add(Items.APPLE);
		addOptionalTags(BrewersTags.APPLES, "fruits/apple");
		tag(BrewersTags.FRUITS).add(Items.APPLE, Items.MELON_SLICE);
		addOptionalTags(BrewersTags.FRUITS, "fruits");
		// Other mods fruit tags are too broad for drink recipes
		for (Item item : List.of(Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.CHORUS_FRUIT)) {
			tag(BrewersTags.FRUITS).getInternalBuilder().remove(TagEntry.element(BuiltInRegistries.ITEM.getKey(item)));
		}
		for (String commonTag : new String[] { "nuts", "bellpeppers", "olives" }) {
			tag(BrewersTags.FRUITS).getInternalBuilder().remove(TagEntry.optionalTag(ResourceLocation.fromNamespaceAndPath("forge", commonTag)));
		}
		tag(BrewersTags.VZVAR_FRUITS).addTag(BrewersTags.APPLES);
		addOptionalTags(BrewersTags.VZVAR_FRUITS, "fruits/cherry", "crops/cherry", "cherries");
		// Not all seeds, as Farmer's Delight rice also counts as seeds
		addOptionalTags(BrewersTags.BARLEY, "crops/barley", "grain/barley");
		addOptionalTags(BrewersTags.GINGER, "crops/ginger", "vegetables/ginger", "gingers");
		addOptionalTags(BrewersTags.GRAPES, "fruits/grape", "crops/grape", "grapes");
	}
	
	// Tags that may not exist
	private void addOptionalTags(TagKey<Item> tagKey, String... commonTags)
	{
		for (String commonTag : commonTags) {
			tag(tagKey).addOptionalTag(ResourceLocation.fromNamespaceAndPath("forge", commonTag));
		}
	}
	
	private void addBoozeItems(DeferredRegister<Item> registry, TagKey<Item> tagKey)
	{
		registry.getEntries().forEach(item -> {
			assert item.getKey() != null;
			if (item.get() instanceof BoozeItem) {
				tag(tagKey).add(item.getKey());
			}
		});
	}
}
