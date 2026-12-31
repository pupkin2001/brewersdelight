package pupkin.brewersdelight.datagen;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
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
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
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
import pupkin.brewersdelight.misc.CocktailRecipe;
import umpaz.brewinandchewin.client.recipebook.FermentingBookCategory;
import umpaz.brewinandchewin.common.item.BoozeItem;
import umpaz.brewinandchewin.common.registry.BnCItems;
import umpaz.brewinandchewin.common.tag.BnCTags;
import umpaz.brewinandchewin.data.builder.KegFermentingRecipeBuilder;
import umpaz.brewinandchewin.data.builder.KegPouringRecipeBuilder;
import vectorwing.farmersdelight.client.recipebook.CookingPotRecipeBookTab;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.data.builder.CookingPotRecipeBuilder;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static pupkin.brewersdelight.tag.BrewersTags.*;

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
	
	public BDRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
	{
		super(output, registries);
	}
	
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
		                       Tags.Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.BRAGA.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "c:foods/bread", "c:foods/bread", "c:foods/bread", "c:foods/bread");
		createFermentingRecipe(consumer, "grog", "drinks",
		                       Tags.Fluids.WATER, 1000, // watered-down rum
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.GROG.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BrewersItems.RUM, BrewersItems.RUM, Items.SUGAR);
		createFermentingRecipe(consumer, "punch", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.PUNCH.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       FRUITS, FRUITS, FRUITS, Items.SUGAR);
		createFermentingRecipe(consumer.withConditions(hasItems(CINNAMON)), "toddy", "drinks",
		                       BnCTags.Fluids.MEAD, 1000,
		                       FAST_FERMENTING, WARM_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.TODDY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CINNAMON, CINNAMON, Items.HONEY_BOTTLE, Items.HONEY_BOTTLE);
		createFermentingRecipe(consumer.withConditions(hasItems(GRAPES)), "wine", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.WINE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       GRAPES, GRAPES, GRAPES, GRAPES);
		//		createFermentingRecipe(consumer, "red_wine", "drinks", // TODO
		//		                       Tags.Fluids.WATER, 1000,
		//		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		//		                       BrewersFluids.RED_WINE.id(), 1000,
		//		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		//		                       "c:fruits/grape");
		//		createFermentingRecipe(consumer, "white_wine", "drinks", // TODO
		//		                       Tags.Fluids.WATER, 1000,
		//		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		//		                       BrewersFluids.WHITE_WINE.id(), 1000,
		//		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		//		                       "c:fruits/grape");
		
		// Utility
		createFermentingRecipe(consumer, "kvass", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.KVASS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "c:crops/wheat", "c:crops/wheat", Items.HONEYCOMB);
		createFermentingRecipe(consumer, "melon_schnapps_from_melon_juice", "drinks",
		                       BrewersFluids.MELON_JUICE.id(), 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.MELON_SCHNAPPS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "c:crops/wheat", "c:crops/wheat");
		createFermentingRecipe(consumer, "melon_schnapps_from_water", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.MELON_SCHNAPPS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.MELON_SLICE, Items.MELON_SLICE, Items.MELON_SLICE, "c:crops/wheat");
		
		// Cheap convenience
		createFermentingRecipe(consumer, "brandy", "drinks",
		                       BrewersFluids.CIDER.id(), 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.BRANDY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "c:foods/berry", "c:foods/berry", Items.APPLE, Items.APPLE);
		createFermentingRecipe(consumer, "cider", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       LONG_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.CIDER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.APPLE, Items.APPLE, Items.APPLE, Items.APPLE);
		createFermentingRecipe(consumer.withConditions(hasItems(CORN)), "corn_whisky", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.CORN_WHISKY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CORN, CORN, CORN, CORN);
		createFermentingRecipe(consumer, "elderflower", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.ELDERFLOWER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "minecraft:flowers", "minecraft:flowers", Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(consumer, "gin", "drinks",
		                       BnCTags.Fluids.VODKA, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.GIN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "c:seeds/wheat", "c:seeds/wheat", "c:foods/berry", "c:foods/berry");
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
		                       "c:mushrooms", "c:mushrooms", Items.SUGAR, Items.SUGAR);
		
		// Tradeoff
		createFermentingRecipe(consumer, "absinthe", "drinks",
		                       BnCTags.Fluids.VODKA, 1000,
		                       LONG_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.ABSINTHE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.FERN, Items.FERN, Items.SHORT_GRASS, Items.SHORT_GRASS);
		createFermentingRecipe(consumer.withConditions(hasItems(CORN)), "moonshine", "drinks",
		                       BrewersFluids.BRAGA.id(), 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.MOONSHINE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CORN, CORN, Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(consumer, "tequila", "drinks",
		                       Tags.Fluids.WATER, 1000,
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
		                       Tags.Fluids.WATER, 1000,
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
		                       Tags.Fluids.HONEY, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.LIQUEUR.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       ModItems.MELON_JUICE, ModItems.MELON_JUICE, "c:foods/berry", "c:foods/berry");
		createFermentingRecipe(consumer, "rum", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       LONG_FERMENTING, HOT_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.RUM.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.SUGAR_CANE, Items.SUGAR_CANE, Items.SUGAR_CANE, Items.SUGAR_CANE);
		createFermentingRecipe(consumer.withConditions(hasItems(MOLASSES)), "rum_from_molasses", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, WARM_TEMPERATURE, SMALL_EXP, // Croptopia molasses is produced by cooking sugar cane, so molasses doesn't need as high temp
		                       BrewersFluids.RUM.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       MOLASSES, MOLASSES, MOLASSES);
		createFermentingRecipe(consumer, "sake", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.SAKE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "c:crops/rice", "c:crops/rice", "c:crops/rice", "c:crops/rice");
		createFermentingRecipe(consumer, "whisky", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.WHISKY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "c:crops/wheat", "c:crops/wheat", "c:crops/wheat", "c:crops/wheat");
		createFermentingRecipe(consumer.withConditions(hasItems(BARLEY)), "whisky_from_barley", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.WHISKY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BARLEY, BARLEY, BARLEY);
		
		// Vintage
		createFermentingRecipe(consumer, "sbiten", "drinks",
		                       BnCTags.Fluids.BEER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.SBITEN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.HONEY_BLOCK, "c:crops/wheat");
		createFermentingRecipe(consumer.withConditions(hasItems(CINNAMON), hasItems(GINGER)), "sbiten_from_cinnamon", "drinks",
		                       BnCTags.Fluids.BEER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.SBITEN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CINNAMON, GINGER);
		createFermentingRecipe(consumer, "syta", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.SYTA.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.HONEY_BOTTLE, Items.HONEY_BOTTLE);
		createFermentingRecipe(consumer.withConditions(hasItems(RAISINS)), "vzvar_from_beer", "drinks",
		                       BnCTags.Fluids.BEER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VZVAR.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       VZVAR_FRUITS, RAISINS);
		createFermentingRecipe(consumer.withConditions(hasItems(RAISINS)), "vzvar_from_water", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VZVAR.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       VZVAR_FRUITS, VZVAR_FRUITS, RAISINS, Items.HONEY_BOTTLE);
		
		// Challenge
		createFermentingRecipe(consumer, "flaxen_cheese_stout", "drinks",
		                       BnCTags.Fluids.VODKA, 1000,
		                       NORMAL_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.FLAXEN_CHEESE_STOUT.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BnCItems.FLAXEN_CHEESE_WHEEL, BnCItems.FLAXEN_CHEESE_WHEEL, GRAIN, "c:mushrooms");
		createFermentingRecipe(consumer, "scarlet_cheese_stout", "drinks",
		                       BnCTags.Fluids.BEER, 1000,
		                       NORMAL_FERMENTING, HOT_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.SCARLET_CHEESE_STOUT.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BnCItems.SCARLET_CHEESE_WHEEL, BnCItems.SCARLET_CHEESE_WHEEL, Items.NETHER_WART, "c:mushrooms");
		createFermentingRecipe(consumer, "froststone_cheese_stout", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       LONG_FERMENTING, FRIGID_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.FROSTSTONE_CHEESE_STOUT.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BrewersItems.FROSTSTONE_CHEESE_WHEEL, BrewersItems.FROSTSTONE_CHEESE_WHEEL, Items.CHARCOAL, BrewersItems.SNOW_FUNGUS_ITEM);
		createFermentingRecipe(consumer, "flying_dutchman", "drinks",
		                       Tags.Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.FLYING_DUTCHMAN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.APPLE, Items.SUGAR, Items.GLOW_INK_SAC, Items.KELP);
		createFermentingRecipe(consumer, "gut_wrecker", "drinks",
		                       Tags.Fluids.MILK, 1000,
		                       NORMAL_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.GUT_WRECKER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "c:foods/raw_fish", "c:cattail", Items.SPIDER_EYE, "c:foods/vegetable");
		
		// Fermenting meals
		createFermentingRecipe(consumer, "froststone_cheese_from_milk", "meals",
		                       Tags.Fluids.MILK, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.FROSTSTONE_CHEESE.id(), 1000,
		                       List.of(unlock("has_snow_fungus", BrewersItems.SNOW_FUNGUS_ITEM)),
		                       BrewersItems.SNOW_FUNGUS_ITEM, Items.PUMPKIN_SEEDS, Items.SUGAR);
	}
	
	// Every drink pouring into its use remainder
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
		                    BrewersItems.COMPOTE, 4,
		                    List.of(unlock("has_fruit", FRUITS)),
		                    FRUITS, FRUITS, FRUITS, FRUITS, Items.SUGAR);
		createCookingRecipe(consumer.withConditions(hasItems(GRAPES), hasItems(CINNAMON)), "gluhwein", "drinks",
		                    null, 200, MEDIUM_EXP,
		                    BrewersItems.GLUHWEIN, 4,
		                    List.of(unlock("has_grapes", GRAPES)),
		                    GRAPES, CINNAMON, Items.SUGAR, Items.HONEY_BOTTLE);
		createCookingRecipe(consumer, "gluhwein_from_apples", "drinks",
		                    null, 200, MEDIUM_EXP,
		                    BrewersItems.GLUHWEIN, 2,
		                    List.of(unlock("has_apple", APPLES)),
		                    APPLES, APPLES, Items.SUGAR, Items.HONEY_BOTTLE);
	}
	
	private void generateCraftingRecipes(RecipeOutput consumer)
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, BrewersItems.FROSTSTONE_CHEESE_WHEEL)
		                   .pattern("pp")
		                   .pattern("pp")
		                   .define('p', BrewersItems.FROSTSTONE_CHEESE_WEDGE)
		                   .unlockedBy("has_cheese", has(BrewersItems.FROSTSTONE_CHEESE_WEDGE))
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
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, BrewersItems.OLD_FASHIONED, 2)
		                      .requires(Ingredient.of(BrewersItems.BOURBON, BrewersItems.WHISKY))
		                      .requires(Items.SUGAR)
		                      .requires(BrewersItems.BITTER)
		                      .unlockedBy("has_bitter", has(BrewersItems.BITTER))
		                      .save(asCocktail(consumer.withConditions(hasItems(GINGER), hasItems(RAISINS))),
		                            ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, "old_fashioned"));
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
	
	private record UnlockCriterion(String name, Criterion<?> trigger) {}
}
