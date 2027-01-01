package pupkin.brewersdelight.datagen;

import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.item.BrewersItems;
import pupkin.brewersdelight.misc.BrewersFluids;
import umpaz.brewinandchewin.common.item.BoozeItem;
import umpaz.brewinandchewin.common.registry.BnCItems;
import vectorwing.farmersdelight.common.registry.ModItems;
//? if >=1.21 {
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Criterion;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import pupkin.brewersdelight.misc.CocktailRecipe;
import umpaz.brewinandchewin.client.recipebook.FermentingBookCategory;
import umpaz.brewinandchewin.common.tag.BnCTags;
import umpaz.brewinandchewin.data.builder.KegFermentingRecipeBuilder;
import umpaz.brewinandchewin.data.builder.KegPouringRecipeBuilder;
import vectorwing.farmersdelight.client.recipebook.CookingPotRecipeBookTab;
import vectorwing.farmersdelight.data.builder.CookingPotRecipeBuilder;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
//?} else {
/*import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.registries.ForgeRegistries;
import pupkin.brewersdelight.misc.BrewersRecipes;
import umpaz.brewinandchewin.common.registry.BnCFluids;

import java.util.Objects;
import java.util.function.Consumer;

import static net.minecraft.data.recipes.RecipeBuilder.ROOT_RECIPE_ADVANCEMENT;
*///?}

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static pupkin.brewersdelight.tag.BrewersTags.*;

// The recipes are shared, only their ingredients from other mods (at the top) and how they are written (at the bottom) differ.
//~ if <1.21 'RecipeOutput' -> 'Consumer<FinishedRecipe>', 'consumer.withConditions(' -> 'withConditions(consumer, ' as _
//~ if <1.21 'Criterion<?>' -> 'CriterionTriggerInstance' as _
public class BDRecipeProvider extends RecipeProvider implements IConditionBuilder
{
	public static final int
			// Duration
			FAST_FERMENTING = 4800,      // 4 minutes
			NORMAL_FERMENTING = 9600,    // 8 minutes
			LONG_FERMENTING = 19200,     // 16 minutes
	
	// Temperature
	HOT_TEMPERATURE = 5,
			WARM_TEMPERATURE = 4,
			NORMAL_TEMPERATURE = 3,
			COLD_TEMPERATURE = 2,
			FRIGID_TEMPERATURE = 1;
	
	// Experience
	public static final float
			SMALL_EXP = 0.5F,
			MEDIUM_EXP = 1.0F,
			LARGE_EXP = 2.0F;
	
	//? if >=1.21 {
	private static final TagKey<Fluid>
			WATER = Tags.Fluids.WATER,
			MILK = Tags.Fluids.MILK,
			HONEY = Tags.Fluids.HONEY,
			BEER = BnCTags.Fluids.BEER,
			MEAD = BnCTags.Fluids.MEAD,
			VODKA = BnCTags.Fluids.VODKA;
	
	private static final String
			BREAD = "c:foods/bread",
			BERRIES = "c:foods/berry",
			RAW_FISH = "c:foods/raw_fish",
			VEGETABLES = "c:foods/vegetable",
			RICE = "c:crops/rice",
			WHEAT = "c:crops/wheat",
			WHEAT_SEEDS = "c:seeds/wheat",
			CATTAIL = "c:cattail",
			MUSHROOMS = "c:mushrooms";
	
	private static final TagKey<Item> ANY_GRAIN = GRAIN;
	//?} else {
	/*private static final Supplier<? extends Fluid>
			WATER = () -> Fluids.WATER,
			MILK = ForgeMod.MILK,
			HONEY = BnCFluids.HONEY_FLUID,
			BEER = BnCFluids.BEER,
			MEAD = BnCFluids.MEAD,
			VODKA = BnCFluids.VODKA;
	
	private static final String
			BREAD = "forge:bread",
			BERRIES = "forge:berries",
			RAW_FISH = "forge:raw_fishes",
			VEGETABLES = "forge:vegetables",
			RICE = "forge:grain/rice",
			WHEAT = "forge:grain/wheat",
			WHEAT_SEEDS = "forge:seeds/wheat",
			CATTAIL = "forge:cattail",
			MUSHROOMS = "forge:mushrooms",
			ANY_GRAIN = "forge:grain";
	*///?}
	
	//? if >=1.21 {
	public BDRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
	{
		super(output, registries);
	}
	//?} else {
	/*public BDRecipeProvider(PackOutput output)
	{
		super(output);
	}
	*///?}
	
	private static TagKey<Item> itemTag(String id)
	{
		return TagKey.create(Registries.ITEM, ResourceLocation.parse(id));
	}
	
	// Shared ingredient conversion used by fermenting and cooking recipes
	@SuppressWarnings("unchecked")
	private static Ingredient toIngredient(Object ingredient)
	{
		if (ingredient instanceof ItemLike item) {
			// Regular item, or a DeferredItem
			return Ingredient.of(item);
		} else if (ingredient instanceof TagKey<?> tagKey) {
			// Item tag
			return Ingredient.of((TagKey<Item>) tagKey);
		} else if (ingredient instanceof String s) {
			// String representation of a tag
			return Ingredient.of(itemTag(s));
		} else if (ingredient instanceof Supplier<?> supplier && supplier.get() instanceof ItemLike item) {
			// Supplier<Item>, e.g. Farmer's Delight items
			return Ingredient.of(item);
		} else {
			throw new IllegalArgumentException("Ingredient must be an Item, TagKey<Item>, String tag representation, or Supplier<Item>: " + ingredient);
		}
	}
	
	private static UnlockCriterion unlock(String name, Object... items)
	{
		ItemPredicate[] predicates = new ItemPredicate[items.length];
		for (int i = 0; i < items.length; i++) {
			predicates[i] = toItemPredicate(items[i]);
		}
		return new UnlockCriterion(name, InventoryChangeTrigger.TriggerInstance.hasItems(predicates));
	}
	
	@SuppressWarnings("unchecked")
	private static ItemPredicate toItemPredicate(Object ingredient)
	{
		if (ingredient instanceof ItemLike item) {
			return ItemPredicate.Builder.item().of(item).build();
		} else if (ingredient instanceof TagKey<?> tagKey) {
			return ItemPredicate.Builder.item().of((TagKey<Item>) tagKey).build();
		} else if (ingredient instanceof String s) {
			// "namespace:path"
			return ItemPredicate.Builder.item().of(itemTag(s)).build();
		} else if (ingredient instanceof Supplier<?> supplier && supplier.get() instanceof ItemLike item) {
			return ItemPredicate.Builder.item().of(item).build();
		} else {
			throw new IllegalArgumentException(
					"Criterion item must be an Item, TagKey<Item>, String tag representation, or Supplier<Item>: " + ingredient);
		}
	}
	
	private static ResourceLocation recipeId(String category, String recipeName)
	{
		return ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, category + "/" + recipeName);
	}
	
	// For tags that may not have any items (ingredients added by other mods)
	private ICondition hasItems(TagKey<Item> tag)
	{
		return not(tagEmpty(tag));
	}
	
	@Override
	protected void buildRecipes(@NotNull RecipeOutput consumer)
	{
		generateFermentingRecipes(consumer);
		generatePouringRecipes(consumer);
		generateCookingRecipes(consumer);
		generateCraftingRecipes(consumer);
	}
	
	private void generateFermentingRecipes(RecipeOutput consumer)
	{
		// Fermenting drinks
		// Bases / fillers
		createFermentingRecipe(consumer, "braga", "drinks",
		                       WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.BRAGA.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BREAD, BREAD, BREAD, BREAD);
		createFermentingRecipe(consumer, "grog", "drinks",
		                       WATER, 1000, // watered-down rum
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.GROG.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BrewersItems.RUM, BrewersItems.RUM, Items.SUGAR);
		createFermentingRecipe(consumer, "punch", "drinks",
		                       WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.PUNCH.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       FRUITS, FRUITS, FRUITS, Items.SUGAR);
		createFermentingRecipe(consumer.withConditions(hasItems(CINNAMON)), "toddy", "drinks",
		                       MEAD, 1000,
		                       FAST_FERMENTING, WARM_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.TODDY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CINNAMON, CINNAMON, Items.HONEY_BOTTLE, Items.HONEY_BOTTLE);
		createFermentingRecipe(consumer.withConditions(hasItems(GRAPES)), "wine", "drinks",
		                       WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.WINE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       GRAPES, GRAPES, GRAPES, GRAPES);
		//		createFermentingRecipe(consumer, "red_wine", "drinks", // TODO
		//		                       WATER, 1000,
		//		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		//		                       BrewersFluids.RED_WINE.id(), 1000,
		//		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		//		                       GRAPES);
		//		createFermentingRecipe(consumer, "white_wine", "drinks", // TODO
		//		                       WATER, 1000,
		//		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		//		                       BrewersFluids.WHITE_WINE.id(), 1000,
		//		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		//		                       GRAPES);
		
		// Utility
		createFermentingRecipe(consumer, "kvass", "drinks",
		                       WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.KVASS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       WHEAT, WHEAT, Items.HONEYCOMB);
		createFermentingRecipe(consumer, "melon_schnapps_from_melon_juice", "drinks",
		                       BrewersFluids.MELON_JUICE.id(), 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.MELON_SCHNAPPS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       WHEAT, WHEAT);
		createFermentingRecipe(consumer, "melon_schnapps_from_water", "drinks",
		                       WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.MELON_SCHNAPPS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       // Vanilla melon slices only, like Farmer's Delight's melon juice
		                       Items.MELON_SLICE, Items.MELON_SLICE, Items.MELON_SLICE, WHEAT);
		
		// Cheap convenience
		createFermentingRecipe(consumer, "brandy", "drinks",
		                       BrewersFluids.CIDER.id(), 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.BRANDY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BERRIES, BERRIES, Items.APPLE, Items.APPLE);
		createFermentingRecipe(consumer, "cider", "drinks",
		                       WATER, 1000,
		                       LONG_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.CIDER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.APPLE, Items.APPLE, Items.APPLE, Items.APPLE);
		createFermentingRecipe(consumer.withConditions(hasItems(CORN)), "corn_whisky", "drinks",
		                       WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.CORN_WHISKY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CORN, CORN, CORN, CORN);
		createFermentingRecipe(consumer, "elderflower", "drinks",
		                       WATER, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.ELDERFLOWER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "minecraft:flowers", "minecraft:flowers", Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(consumer, "gin", "drinks",
		                       VODKA, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.GIN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       WHEAT_SEEDS, WHEAT_SEEDS, BERRIES, BERRIES);
		createFermentingRecipe(consumer.withConditions(hasItems(GRAPES)), "vermouth_glow_berries", "drinks",
		                       BrewersFluids.WINE.id(), 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VERMOUTH_GLOW_BERRIES.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.GLOW_BERRIES, Items.GLOW_BERRIES, Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(consumer.withConditions(hasItems(GRAPES)), "vermouth_mushroom", "drinks",
		                       BrewersFluids.WINE.id(), 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VERMOUTH_MUSHROOM.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       MUSHROOMS, MUSHROOMS, Items.SUGAR, Items.SUGAR);
		
		// Tradeoff
		createFermentingRecipe(consumer, "absinthe", "drinks",
		                       VODKA, 1000,
		                       LONG_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.ABSINTHE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       //~ if <1.21 'Items.SHORT_GRASS' -> 'Items.GRASS'
		                       Items.FERN, Items.FERN, Items.SHORT_GRASS, Items.SHORT_GRASS);
		createFermentingRecipe(consumer.withConditions(hasItems(CORN)), "moonshine", "drinks",
		                       BrewersFluids.BRAGA.id(), 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.MOONSHINE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CORN, CORN, Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(consumer, "tequila", "drinks",
		                       WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.TEQUILA.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.CACTUS, Items.CACTUS, Items.CACTUS, Items.CACTUS);
		
		// Clean buff
		createFermentingRecipe(consumer.withConditions(hasItems(GINGER), hasItems(RAISINS)), "bitter", "drinks",
		                       BrewersFluids.LIQUEUR.id(), 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.BITTER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       GINGER, GINGER, RAISINS, RAISINS);
		createFermentingRecipe(consumer.withConditions(hasItems(CORN)), "bourbon", "drinks",
		                       WATER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE,
		                       MEDIUM_EXP, // the cellar/oak abstraction as the only thing separating bourbon from corn whiskey is aging in charred oak
		                       BrewersFluids.BOURBON.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       // Charcoal stands in for the charred oak, and keeps the inputs distinct from corn whisky
				               CORN, CORN, CORN, Items.CHARCOAL);
		createFermentingRecipe(consumer.withConditions(hasItems(GRAPES)), "cahors", "drinks",
		                       BrewersFluids.WINE.id(), 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.CAHORS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       GRAPES, GRAPES, Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(consumer.withConditions(hasItems(GRAPES)), "cognac", "drinks",
		                       BrewersFluids.WINE.id(), 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP, // oak aging abstractions, see bourbon comment
		                       BrewersFluids.COGNAC.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       // Charcoal stands in for the oak barrel, and keeps the inputs distinct from cahors
				               GRAPES, GRAPES, GRAPES, Items.CHARCOAL);
		createFermentingRecipe(consumer, "liqueur", "drinks",
		                       HONEY, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.LIQUEUR.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       ModItems.MELON_JUICE, ModItems.MELON_JUICE, BERRIES, BERRIES);
		createFermentingRecipe(consumer, "rum", "drinks",
		                       WATER, 1000,
		                       LONG_FERMENTING, HOT_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.RUM.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.SUGAR_CANE, Items.SUGAR_CANE, Items.SUGAR_CANE, Items.SUGAR_CANE);
		createFermentingRecipe(consumer.withConditions(hasItems(MOLASSES)), "rum_from_molasses", "drinks",
		                       WATER, 1000,
		                       NORMAL_FERMENTING, WARM_TEMPERATURE, SMALL_EXP, // Croptopia molasses is produced by cooking sugar cane, so molasses doesn't need as high temp
		                       BrewersFluids.RUM.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       MOLASSES, MOLASSES, MOLASSES);
		createFermentingRecipe(consumer, "sake", "drinks",
		                       WATER, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.SAKE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       RICE, RICE, RICE, RICE);
		createFermentingRecipe(consumer, "whisky", "drinks",
		                       WATER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.WHISKY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       WHEAT, WHEAT, WHEAT, WHEAT);
		createFermentingRecipe(consumer.withConditions(hasItems(BARLEY)), "whisky_from_barley", "drinks",
		                       WATER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.WHISKY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BARLEY, BARLEY, BARLEY);
		
		// Vintage
		createFermentingRecipe(consumer, "sbiten", "drinks",
		                       BEER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.SBITEN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.HONEY_BLOCK, WHEAT);
		createFermentingRecipe(consumer.withConditions(hasItems(CINNAMON), hasItems(GINGER)), "sbiten_from_cinnamon", "drinks",
		                       BEER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.SBITEN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CINNAMON, GINGER);
		createFermentingRecipe(consumer, "syta", "drinks",
		                       WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.SYTA.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.HONEY_BOTTLE, Items.HONEY_BOTTLE);
		createFermentingRecipe(consumer.withConditions(hasItems(RAISINS)), "vzvar_from_beer", "drinks",
		                       BEER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VZVAR.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       VZVAR_FRUITS, RAISINS);
		createFermentingRecipe(consumer.withConditions(hasItems(RAISINS)), "vzvar_from_water", "drinks",
		                       WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VZVAR.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       VZVAR_FRUITS, VZVAR_FRUITS, RAISINS, Items.HONEY_BOTTLE);
		
		// Challenge
		createFermentingRecipe(consumer, "flaxen_cheese_stout", "drinks",
		                       VODKA, 1000,
		                       NORMAL_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.FLAXEN_CHEESE_STOUT.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BnCItems.FLAXEN_CHEESE_WHEEL, BnCItems.FLAXEN_CHEESE_WHEEL, ANY_GRAIN, MUSHROOMS);
		createFermentingRecipe(consumer, "scarlet_cheese_stout", "drinks",
		                       BEER, 1000,
		                       NORMAL_FERMENTING, HOT_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.SCARLET_CHEESE_STOUT.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BnCItems.SCARLET_CHEESE_WHEEL, BnCItems.SCARLET_CHEESE_WHEEL, Items.NETHER_WART, MUSHROOMS);
		createFermentingRecipe(consumer, "froststone_cheese_stout", "drinks",
		                       WATER, 1000,
		                       LONG_FERMENTING, FRIGID_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.FROSTSTONE_CHEESE_STOUT.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BrewersItems.FROSTSTONE_CHEESE_WHEEL, BrewersItems.FROSTSTONE_CHEESE_WHEEL, Items.CHARCOAL, BrewersItems.SNOW_FUNGUS_ITEM);
		createFermentingRecipe(consumer, "flying_dutchman", "drinks",
		                       WATER, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.FLYING_DUTCHMAN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.APPLE, Items.SUGAR, Items.GLOW_INK_SAC, Items.KELP);
		createFermentingRecipe(consumer, "gut_wrecker", "drinks",
		                       MILK, 1000,
		                       NORMAL_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.GUT_WRECKER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       RAW_FISH, CATTAIL, Items.SPIDER_EYE, VEGETABLES);
		
		// Fermenting meals
		createFermentingRecipe(consumer, "froststone_cheese_from_milk", "meals",
		                       MILK, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.FROSTSTONE_CHEESE.id(), 1000,
		                       List.of(unlock("has_snow_fungus", BrewersItems.SNOW_FUNGUS_ITEM)),
		                       BrewersItems.SNOW_FUNGUS_ITEM, Items.PUMPKIN_SEEDS, Items.SUGAR);
	}
	
	// Every drink, pouring into the container that drinking it leaves behind.
	// The pouring recipes that differ from this, for other mods' items and cheese, are hand-written.
	private void generatePouringRecipes(RecipeOutput consumer)
	{
		Stream.of(BrewersItems.DRINKS, BrewersItems.VINTAGE_DRINKS, BrewersItems.CHALLENGE_DRINKS)
		      .flatMap(registry -> registry.getEntries().stream())
		      .forEach(drink -> {
			      if (!(drink.get() instanceof BoozeItem booze)) return;
			      
			      ItemStack remainder = booze.getDefaultInstance().getCraftingRemainingItem();
			      if (remainder.isEmpty()) return;
			      
			      createPouringRecipe(consumer, drink.getId().getPath(),
			                          booze.getFluid(), 250,
			                          remainder.getItem(), booze,
			                          true, false);
		      });
	}
	
	private void generateCookingRecipes(RecipeOutput consumer)
	{
		createCookingRecipe(consumer, "compote", "drinks",
		                    null, 200, MEDIUM_EXP,
		                    BrewersItems.COMPOTE.get(), 4,
		                    List.of(unlock("has_fruit", FRUITS)),
		                    FRUITS, FRUITS, FRUITS, FRUITS, Items.SUGAR);
		createCookingRecipe(consumer.withConditions(hasItems(GRAPES), hasItems(CINNAMON)), "gluhwein", "drinks",
		                    null, 200, MEDIUM_EXP,
		                    BrewersItems.GLUHWEIN.get(), 4,
		                    List.of(unlock("has_grapes", GRAPES)),
		                    GRAPES, CINNAMON, Items.SUGAR, Items.HONEY_BOTTLE);
		createCookingRecipe(consumer, "gluhwein_from_apples", "drinks",
		                    null, 200, MEDIUM_EXP,
		                    BrewersItems.GLUHWEIN.get(), 2,
		                    List.of(unlock("has_apple", APPLES)),
		                    APPLES, APPLES, Items.SUGAR, Items.HONEY_BOTTLE);
	}
	
	private void generateCraftingRecipes(RecipeOutput consumer)
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, BrewersItems.FROSTSTONE_CHEESE_WHEEL.get())
		                   .pattern("pp")
		                   .pattern("pp")
		                   .define('p', BrewersItems.FROSTSTONE_CHEESE_WEDGE.get())
		                   .unlockedBy("has_cheese", has(BrewersItems.FROSTSTONE_CHEESE_WEDGE.get()))
		                   .save(consumer, ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, "froststone_cheese_wheel_from_wedges"));
		ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BnCItems.KEG)
		                   .pattern("ihi")
		                   .pattern("ibi")
		                   .define('i', Tags.Items.INGOTS_IRON)
		                   .define('h', Items.HONEYCOMB)
		                   .define('b', Tags.Items.BARRELS_WOODEN)
		                   .unlockedBy("has_honeycomb", has(Items.HONEYCOMB))
		                   .save(consumer, ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, "keg_from_barrel"));
		
		// Cocktails
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, BrewersItems.OLD_FASHIONED.get(), 2)
		                      .requires(Ingredient.of(BrewersItems.BOURBON.get(), BrewersItems.WHISKY.get()))
		                      .requires(Items.SUGAR)
		                      .requires(BrewersItems.BITTER.get())
		                      .unlockedBy("has_bitter", has(BrewersItems.BITTER.get()))
		                      .save(asCocktail(consumer.withConditions(hasItems(GINGER), hasItems(RAISINS))),
		                            ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, "old_fashioned"));
	}
	
	// Wrapper
	private void createFermentingRecipe(RecipeOutput consumer, String recipeName, String recipeBookTab,
	                                    Object baseFluid, int baseFluidCount,
	                                    int fermentingTime, int temperature, float experience,
	                                    Fluid resultFluid, int resultFluidCount,
	                                    List<UnlockCriterion> unlocks,
	                                    Object... ingredients)
	{
		createFermentingRecipe(consumer, recipeName, recipeBookTab,
		                       baseFluid, baseFluidCount,
		                       fermentingTime, temperature, experience,
		                       BuiltInRegistries.FLUID.getKey(resultFluid), resultFluidCount,
		                       unlocks,
		                       ingredients);
	}
	
	// Wrapper
	private void createFermentingRecipe(RecipeOutput consumer, String recipeName, String recipeBookTab,
	                                    Object baseFluid, int baseFluidCount,
	                                    int fermentingTime, int temperature, float experience,
	                                    Supplier<? extends Fluid> resultFluid, int resultFluidCount,
	                                    List<UnlockCriterion> unlocks,
	                                    Object... ingredients)
	{
		createFermentingRecipe(consumer, recipeName, recipeBookTab,
		                       baseFluid, baseFluidCount,
		                       fermentingTime, temperature, experience,
		                       resultFluid.get(), resultFluidCount,
		                       unlocks,
		                       ingredients);
	}
	
	private record UnlockCriterion(String name, Criterion<?> trigger) {}
	
	//? if >=1.21 {
	// Cocktails have the same format as shapeless crafting recipes
	private static RecipeOutput asCocktail(RecipeOutput consumer)
	{
		return new RecipeOutput()
		{
			@Override
			public Advancement.@NotNull Builder advancement()
			{
				return consumer.advancement();
			}
			
			@Override
			public void accept(@NotNull ResourceLocation id, @NotNull Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition @NotNull ... conditions)
			{
				consumer.accept(id, new CocktailRecipe((ShapelessRecipe) recipe), advancement, conditions);
			}
		};
	}
	
	@SuppressWarnings("unchecked")
	private void createFermentingRecipe(@NotNull RecipeOutput consumer, String recipeName, String recipeBookTab,
	                                    Object baseFluid, int baseFluidCount,
	                                    int fermentingTime, int temperature, float experience,
	                                    ResourceLocation resultFluid, int resultFluidCount,
	                                    List<UnlockCriterion> unlocks,
	                                    Object... ingredients)
	{
		Fluid result = BuiltInRegistries.FLUID.getOptional(resultFluid).orElseThrow(
				() -> new IllegalStateException("Unable to create fermenting recipe " + recipeName + " for fluid " + resultFluid + " as it does not exist."));
		FermentingBookCategory tab = Arrays.stream(FermentingBookCategory.values())
		                                   .filter(category -> category.getSerializedName().equals(recipeBookTab))
		                                   .findFirst()
		                                   .orElseThrow(() -> new IllegalArgumentException("Unknown recipe book tab " + recipeBookTab + " for recipe " + recipeName));
		
		KegFermentingRecipeBuilder builder = KegFermentingRecipeBuilder.kegFermentingRecipe(tab, result, resultFluidCount,
		                                                                                    fermentingTime, experience, temperature);
		
		if (baseFluid instanceof Fluid fluid) {
			// Regular fluid
			builder.addFluidIngredient(fluid, baseFluidCount);
		} else if (baseFluid instanceof TagKey<?> tagKey) {
			// Fluid tag
			builder.addFluidIngredient((TagKey<Fluid>) tagKey, baseFluidCount);
		} else if (baseFluid instanceof String s) {
			// String representation of fluid tag
			builder.addFluidIngredient(TagKey.create(Registries.FLUID, ResourceLocation.parse(s)), baseFluidCount);
		} else if (baseFluid instanceof ResourceLocation id) {
			// Direct ResourceLocation for fluid
			Fluid fluid = BuiltInRegistries.FLUID.getOptional(id).orElseThrow(
					() -> new IllegalStateException("Unable to create fermenting recipe " + recipeName + " for base fluid " + id + " as it does not exist."));
			builder.addFluidIngredient(fluid, baseFluidCount);
		} else if (baseFluid instanceof Supplier<?> supplier && supplier.get() instanceof Fluid fluid) {
			// DeferredHolder for Fluid or FlowingFluid
			builder.addFluidIngredient(fluid, baseFluidCount);
		} else {
			throw new IllegalArgumentException(
					"Unable to serialize recipe for " + recipeName + ". Base fluid must be a Fluid, TagKey<Fluid>, String tag representation, ResourceLocation, or "
							+ "Supplier<Fluid>: " + baseFluid);
		}
		
		for (Object ingredient : ingredients) {
			builder.addIngredient(toIngredient(ingredient));
		}
		
		if (unlocks != null) {
			for (UnlockCriterion unlock : unlocks) {
				builder.unlockedBy(unlock.name(), unlock.trigger());
			}
		}
		
		// The builder saves the advancement as brewersdelight:recipes/fermenting/<name>
		builder.build(consumer, recipeId("fermenting", recipeName));
	}
	
	private void createPouringRecipe(@NotNull RecipeOutput consumer, String recipeName,
	                                 Fluid fluid, int fluidAmount,
	                                 ItemLike container, ItemLike output,
	                                 boolean filling, boolean strict)
	{
		KegPouringRecipeBuilder.kegPouringRecipe(fluid, fluidAmount, new ItemStack(output), strict, filling)
		                       .withContainer(container)
		                       .build(consumer, recipeId("pouring", recipeName));
	}
	
	private void createCookingRecipe(@NotNull RecipeOutput consumer, String recipeName, String recipeBookTab,
	                                 @Nullable ItemLike container, int cookingTime, float experience,
	                                 ItemLike result, int resultCount,
	                                 List<UnlockCriterion> unlocks,
	                                 Object... ingredients)
	{
		// container is optional in Farmer's Delight cooking recipes
		CookingPotRecipeBuilder builder = CookingPotRecipeBuilder.cookingPotRecipe(result, resultCount, cookingTime, experience, container);
		for (Object ingredient : ingredients) {
			builder.addIngredient(toIngredient(ingredient));
		}
		builder.setRecipeBookTab(CookingPotRecipeBookTab.findByName(recipeBookTab));
		if (unlocks != null) {
			for (UnlockCriterion unlock : unlocks) {
				builder.unlockedBy(unlock.name(), unlock.trigger());
			}
		}
		builder.save(consumer, recipeId("cooking", recipeName));
	}
	//?} else {
	/*private static RecipeOutput withConditions(RecipeOutput consumer, ICondition... conditions)
	{
		JsonArray conditionsJson = new JsonArray();
		for (ICondition condition : conditions) {
			conditionsJson.add(CraftingHelper.serialize(condition));
		}
		return recipe -> consumer.accept(new ModifiedRecipe(recipe, recipe.getType(), conditionsJson));
	}
	
	// Cocktails have the same format as shapeless crafting recipes
	private static RecipeOutput asCocktail(RecipeOutput consumer)
	{
		return recipe -> consumer.accept(new ModifiedRecipe(recipe, BrewersRecipes.COCKTAIL.get(), new JsonArray()));
	}
	
	private void createFermentingRecipe(@NotNull RecipeOutput consumer, String recipeName, String recipeBookTab,
	                                    Object baseFluid, int baseFluidCount,
	                                    int fermentingTime, int temperature, float experience,
	                                    ResourceLocation resultFluid, int resultFluidCount,
	                                    List<UnlockCriterion> unlocks,
	                                    Object... ingredients)
	{
		consumer.accept(new FinishedRecipe()
		{
			@Override
			public void serializeRecipeData(@NotNull JsonObject json)
			{
				JsonObject baseFluidJson = new JsonObject();
				baseFluidJson.addProperty("count", baseFluidCount);
				
				if (baseFluid instanceof Fluid fluid) {
					// Regular fluid
					baseFluidJson.addProperty("fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
				} else if (baseFluid instanceof TagKey<?> tagKey) {
					// Fluid tag
					baseFluidJson.addProperty("tag", tagKey.location().toString());
				} else if (baseFluid instanceof String tag) {
					// String representation of fluid tag
					baseFluidJson.addProperty("tag", tag);
				} else if (baseFluid instanceof ResourceLocation) {
					// Direct ResourceLocation for fluid
					baseFluidJson.addProperty("fluid", baseFluid.toString());
				} else if (baseFluid instanceof Supplier<?> supplier && supplier.get() instanceof Fluid fluid) {
					// RegistryObject for Fluid or FlowingFluid
					baseFluidJson.addProperty("fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
				} else {
					throw new IllegalArgumentException(
							"Unable to serialize recipe for " + recipeName + ". Base fluid must be a Fluid, TagKey<Fluid>, String tag representation, ResourceLocation, or "
									+ "Supplier<Fluid>: " + baseFluid);
				}
				
				json.add("basefluid", baseFluidJson);
				
				json.add("ingredients", ingredientsToJson(ingredients));
				
				json.addProperty("fermentingtime", fermentingTime);
				json.addProperty("temperature", temperature);
				
				JsonObject resultJson = new JsonObject();
				resultJson.addProperty("count", resultFluidCount);
				resultJson.addProperty("fluid", resultFluid.toString());
				json.add("result", resultJson);
				
				json.addProperty("experience", experience);
				json.addProperty("recipe_book_tab", recipeBookTab);
			}
			
			@Override
			public @NotNull ResourceLocation getId()
			{
				return recipeId("fermenting", recipeName);
			}
			
			@Override
			public @NotNull RecipeSerializer<?> getType()
			{
				return Objects.requireNonNull(ForgeRegistries.RECIPE_SERIALIZERS.getValue(
						ResourceLocation.fromNamespaceAndPath("brewinandchewin", "fermenting")));
			}
			
			@Override
			public JsonObject serializeAdvancement()
			{
				if (unlocks == null || unlocks.isEmpty()) {
					return null; // No advancement
				}
				return buildAdvancement(getId(), unlocks).serializeToJson();
			}
			
			@Override
			public ResourceLocation getAdvancementId()
			{
				if (unlocks == null || unlocks.isEmpty()) {
					return null; // No advancement
				}
				return recipeAdvancementId("fermenting", recipeName);
			}
		});
	}
	
	private void createPouringRecipe(@NotNull RecipeOutput consumer, String recipeName,
	                                 Fluid fluid, int fluidAmount,
	                                 ItemLike container, ItemLike output,
	                                 boolean filling, boolean strict)
	{
		consumer.accept(new FinishedRecipe()
		{
			@Override
			public void serializeRecipeData(@NotNull JsonObject json)
			{
				json.addProperty("type", "brewinandchewin:keg_pouring");
				json.addProperty("amount", fluidAmount);
				
				// Container
				JsonObject containerJson = new JsonObject();
				containerJson.addProperty("item", BuiltInRegistries.ITEM.getKey(container.asItem()).toString());
				json.add("container", containerJson);
				
				json.addProperty("filling", filling);
				json.addProperty("fluid", BuiltInRegistries.FLUID.getKey(fluid).toString());
				
				// Output
				JsonObject outputJson = new JsonObject();
				outputJson.addProperty("item", BuiltInRegistries.ITEM.getKey(output.asItem()).toString());
				json.add("output", outputJson);
				
				json.addProperty("strict", strict);
			}
			
			@Override
			public @NotNull ResourceLocation getId()
			{
				return recipeId("pouring", recipeName);
			}
			
			@Override
			public @NotNull RecipeSerializer<?> getType()
			{
				return Objects.requireNonNull(ForgeRegistries.RECIPE_SERIALIZERS.getValue(
						ResourceLocation.fromNamespaceAndPath("brewinandchewin", "keg_pouring")));
			}
			
			@Override
			public JsonObject serializeAdvancement()
			{
				return null; // No advancement
			}
			
			@Override
			public ResourceLocation getAdvancementId()
			{
				return null; // No advancement
			}
		});
	}
	
	private void createCookingRecipe(@NotNull RecipeOutput consumer, String recipeName, String recipeBookTab,
	                                 @Nullable ItemLike container, int cookingTime, float experience,
	                                 ItemLike result, int resultCount,
	                                 List<UnlockCriterion> unlocks,
	                                 Object... ingredients)
	{
		consumer.accept(new FinishedRecipe()
		{
			@Override
			public void serializeRecipeData(@NotNull JsonObject json)
			{
				// container is optional in Farmer's Delight cooking recipes
				if (container != null) {
					JsonObject containerJson = new JsonObject();
					containerJson.addProperty("item", BuiltInRegistries.ITEM.getKey(container.asItem()).toString());
					json.add("container", containerJson);
				}
				
				json.addProperty("cookingtime", cookingTime);
				json.addProperty("experience", experience);
				
				json.add("ingredients", ingredientsToJson(ingredients));
				
				json.addProperty("recipe_book_tab", recipeBookTab);
				
				JsonObject resultJson = new JsonObject();
				resultJson.addProperty("item", BuiltInRegistries.ITEM.getKey(result.asItem()).toString());
				if (resultCount > 1) {
					resultJson.addProperty("count", resultCount);
				}
				json.add("result", resultJson);
			}
			
			@Override
			public @NotNull ResourceLocation getId()
			{
				return recipeId("cooking", recipeName);
			}
			
			@Override
			public @NotNull RecipeSerializer<?> getType()
			{
				return Objects.requireNonNull(ForgeRegistries.RECIPE_SERIALIZERS.getValue(
						ResourceLocation.fromNamespaceAndPath("farmersdelight", "cooking")));
			}
			
			@Override
			public JsonObject serializeAdvancement()
			{
				if (unlocks == null || unlocks.isEmpty()) {
					return null; // No advancement
				}
				return buildAdvancement(getId(), unlocks).serializeToJson();
			}
			
			@Override
			public ResourceLocation getAdvancementId()
			{
				if (unlocks == null || unlocks.isEmpty()) {
					return null; // No advancement
				}
				return recipeAdvancementId("cooking", recipeName);
			}
		});
	}
	
	private static JsonArray ingredientsToJson(Object... ingredients)
	{
		JsonArray ingredientsJson = new JsonArray();
		for (Object ingredient : ingredients) {
			ingredientsJson.add(toIngredient(ingredient).toJson());
		}
		return ingredientsJson;
	}
	
	private static Advancement.Builder buildAdvancement(ResourceLocation recipeId, List<UnlockCriterion> unlocks)
	{
		Advancement.Builder advancement = Advancement.Builder.recipeAdvancement()
		                                                     .parent(ROOT_RECIPE_ADVANCEMENT)
		                                                     .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
		                                                     .rewards(AdvancementRewards.Builder.recipe(recipeId))
		                                                     .requirements(RequirementsStrategy.OR);
		for (UnlockCriterion unlock : unlocks) {
			advancement.addCriterion(unlock.name(), unlock.trigger());
		}
		return advancement;
	}
	
	private static ResourceLocation recipeAdvancementId(String category, String recipeName)
	{
		return ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, "recipes/" + category + "/" + recipeName);
	}
	
	// A recipe with another serializer or with load conditions
	private record ModifiedRecipe(FinishedRecipe recipe, RecipeSerializer<?> type, JsonArray conditions) implements FinishedRecipe
	{
		@Override
		public void serializeRecipeData(@NotNull JsonObject json)
		{
			recipe.serializeRecipeData(json);
			addConditions(json);
		}
		
		@Override
		public @NotNull ResourceLocation getId()
		{
			return recipe.getId();
		}
		
		@Override
		public @NotNull RecipeSerializer<?> getType()
		{
			return type;
		}
		
		@Override
		public @Nullable JsonObject serializeAdvancement()
		{
			JsonObject json = recipe.serializeAdvancement();
			if (json != null) {
				addConditions(json);
			}
			return json;
		}
		
		@Override
		public @Nullable ResourceLocation getAdvancementId()
		{
			return recipe.getAdvancementId();
		}
		
		private void addConditions(JsonObject json)
		{
			if (!conditions.isEmpty()) {
				json.add("conditions", conditions);
			}
		}
	}
	*///?}
}
