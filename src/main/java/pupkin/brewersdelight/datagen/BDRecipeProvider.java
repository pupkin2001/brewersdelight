package pupkin.brewersdelight.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.RequirementsStrategy;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.common.crafting.conditions.IConditionBuilder;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.item.BrewersItems;
import pupkin.brewersdelight.misc.BrewersFluids;
import pupkin.brewersdelight.misc.BrewersRecipes;
import umpaz.brewinandchewin.common.item.BoozeItem;
import umpaz.brewinandchewin.common.registry.BnCFluids;
import umpaz.brewinandchewin.common.registry.BnCItems;
import vectorwing.farmersdelight.common.registry.ModItems;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static net.minecraft.data.recipes.RecipeBuilder.ROOT_RECIPE_ADVANCEMENT;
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
	
	public BDRecipeProvider(PackOutput output)
	{
		super(output);
	}
	
	private static Consumer<FinishedRecipe> withConditions(Consumer<FinishedRecipe> consumer, ICondition... conditions)
	{
		JsonArray conditionsJson = new JsonArray();
		for (ICondition condition : conditions) {
			conditionsJson.add(CraftingHelper.serialize(condition));
		}
		return recipe -> consumer.accept(new ModifiedRecipe(recipe, recipe.getType(), conditionsJson));
	}
	
	private ICondition hasItems(TagKey<Item> tag)
	{
		return not(tagEmpty(tag));
	}
	
	@SuppressWarnings("unchecked")
	private static Ingredient toIngredient(Object ingredient)
	{
		if (ingredient instanceof ItemLike item) {
			// Regular item
			return Ingredient.of(item);
		} else if (ingredient instanceof TagKey<?> tagKey) {
			// Item tag
			return Ingredient.of((TagKey<Item>) tagKey);
		} else if (ingredient instanceof String s) {
			// String representation of a tag
			return Ingredient.of(ItemTags.create(ResourceLocation.parse(s)));
		} else if (ingredient instanceof RegistryObject<?> regObj) {
			// RegistryObject for Item
			return Ingredient.of((Item) regObj.get());
		} else {
			throw new IllegalArgumentException("Ingredient must be an Item, TagKey<Item>, String tag representation, or RegistryObject<Item>: " + ingredient);
		}
	}
	
	private static JsonArray ingredientsToJson(Object... ingredients)
	{
		JsonArray ingredientsJson = new JsonArray();
		for (Object ingredient : ingredients) {
			ingredientsJson.add(toIngredient(ingredient).toJson());
		}
		return ingredientsJson;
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
		if (ingredient instanceof Item item) {
			return ItemPredicate.Builder.item().of(item).build();
		} else if (ingredient instanceof net.minecraft.tags.TagKey<?> tagKey) {
			return ItemPredicate.Builder.item().of((net.minecraft.tags.TagKey<Item>) tagKey).build();
		} else if (ingredient instanceof String s) {
			// "namespace:path"
			String[] parts = s.split(":", 2);
			ResourceLocation tagId = parts.length == 2
					? ResourceLocation.fromNamespaceAndPath(parts[0], parts[1])
					: ResourceLocation.fromNamespaceAndPath("minecraft", parts[0]);
			return ItemPredicate.Builder.item().of(net.minecraft.tags.TagKey.create(Registries.ITEM, tagId)).build();
		} else if (ingredient instanceof RegistryObject<?> regObj) {
			return ItemPredicate.Builder.item().of((Item) regObj.get()).build();
		} else {
			throw new IllegalArgumentException(
					"Criterion item must be an Item, TagKey<Item>, String tag representation, or RegistryObject<Item>: " + ingredient);
		}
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
		return ResourceLocation.fromNamespaceAndPath("brewersdelight", "recipes/" + category + "/" + recipeName);
	}
	
	@Override
	protected void buildRecipes(@NotNull Consumer<FinishedRecipe> consumer)
	{
		generateFermentingRecipes(consumer);
		generatePouringRecipes(consumer);
		generateCookingRecipes(consumer);
		generateCraftingRecipes(consumer);
	}
	
	private void generateFermentingRecipes(Consumer<FinishedRecipe> consumer)
	{
		// Fermenting drinks
		// Bases / fillers
		createFermentingRecipe(consumer, "braga", "drinks",
		                       Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.BRAGA.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "forge:bread", "forge:bread", "forge:bread", "forge:bread");
		createFermentingRecipe(consumer, "grog", "drinks",
		                       Fluids.WATER, 1000, // watered-down rum
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.GROG.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BrewersItems.RUM, BrewersItems.RUM, Items.SUGAR);
		createFermentingRecipe(consumer, "punch", "drinks",
		                       Fluids.WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.PUNCH.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       FRUITS, FRUITS, FRUITS, Items.SUGAR);
		createFermentingRecipe(withConditions(consumer, hasItems(CINNAMON)), "toddy", "drinks",
		                       BnCFluids.MEAD, 1000,
		                       FAST_FERMENTING, WARM_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.TODDY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CINNAMON, CINNAMON, Items.HONEY_BOTTLE, Items.HONEY_BOTTLE);
		createFermentingRecipe(withConditions(consumer, hasItems(GRAPES)), "wine", "drinks",
		                       Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.WINE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       GRAPES, GRAPES, GRAPES, GRAPES);
		//		createFermentingRecipe(consumer, "red_wine", "drinks", // TODO
		//		                       Fluids.WATER, 1000,
		//		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		//		                       BrewersFluids.RED_WINE.id(), 1000,
		//		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		//		                       "forge:fruits/grape");
		//		createFermentingRecipe(consumer, "white_wine", "drinks", // TODO
		//		                       Fluids.WATER, 1000,
		//		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		//		                       BrewersFluids.WHITE_WINE.id(), 1000,
		//		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		//		                       "forge:fruits/grape");
		
		// Utility
		createFermentingRecipe(consumer, "kvass", "drinks",
		                       Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.KVASS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "forge:grain/wheat", "forge:grain/wheat", Items.HONEYCOMB);
		createFermentingRecipe(consumer, "melon_schnapps_from_melon_juice", "drinks",
		                       BrewersFluids.MELON_JUICE.id(), 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.MELON_SCHNAPPS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "forge:grain/wheat", "forge:grain/wheat");
		createFermentingRecipe(consumer, "melon_schnapps_from_water", "drinks",
		                       Fluids.WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.MELON_SCHNAPPS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       // Vanilla melon slices only, like Farmer's Delight's melon juice
		                       Items.MELON_SLICE, Items.MELON_SLICE, Items.MELON_SLICE, "forge:grain/wheat");
		
		// Cheap convenience
		createFermentingRecipe(consumer, "brandy", "drinks",
		                       BrewersFluids.CIDER.id(), 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.BRANDY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "forge:berries", "forge:berries", Items.APPLE, Items.APPLE);
		createFermentingRecipe(consumer, "cider", "drinks",
		                       Fluids.WATER, 1000,
		                       LONG_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.CIDER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.APPLE, Items.APPLE, Items.APPLE, Items.APPLE);
		createFermentingRecipe(withConditions(consumer, hasItems(CORN)), "corn_whisky", "drinks",
		                       Fluids.WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.CORN_WHISKY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CORN, CORN, CORN, CORN);
		createFermentingRecipe(consumer, "elderflower", "drinks",
		                       Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.ELDERFLOWER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "minecraft:flowers", "minecraft:flowers", Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(consumer, "gin", "drinks",
		                       BnCFluids.VODKA, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.GIN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "forge:seeds/wheat", "forge:seeds/wheat", "forge:berries", "forge:berries");
		createFermentingRecipe(withConditions(consumer, hasItems(GRAPES)), "vermouth_glow_berries", "drinks",
		                       BrewersFluids.WINE.id(), 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VERMOUTH_GLOW_BERRIES.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.GLOW_BERRIES, Items.GLOW_BERRIES, Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(withConditions(consumer, hasItems(GRAPES)), "vermouth_mushroom", "drinks",
		                       BrewersFluids.WINE.id(), 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VERMOUTH_MUSHROOM.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "forge:mushrooms", "forge:mushrooms", Items.SUGAR, Items.SUGAR);
		
		// Tradeoff
		createFermentingRecipe(consumer, "absinthe", "drinks",
		                       BnCFluids.VODKA, 1000,
		                       LONG_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.ABSINTHE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.FERN, Items.FERN, Items.GRASS, Items.GRASS);
		createFermentingRecipe(withConditions(consumer, hasItems(CORN)), "moonshine", "drinks",
		                       BrewersFluids.BRAGA.id(), 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.MOONSHINE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CORN, CORN, Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(consumer, "tequila", "drinks",
		                       Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.TEQUILA.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.CACTUS, Items.CACTUS, Items.CACTUS, Items.CACTUS);
		
		// Clean buff
		createFermentingRecipe(withConditions(consumer, hasItems(GINGER), hasItems(RAISINS)), "bitter", "drinks",
		                       BrewersFluids.LIQUEUR.id(), 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.BITTER.source().getId(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       GINGER, GINGER, RAISINS, RAISINS);
		createFermentingRecipe(withConditions(consumer, hasItems(CORN)), "bourbon", "drinks",
		                       Fluids.WATER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE,
		                       MEDIUM_EXP, // the cellar/oak abstraction as the only thing separating bourbon from corn whiskey is aging in charred oak
		                       BrewersFluids.BOURBON.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       // Charcoal stands in for the charred oak, and keeps the inputs distinct from corn whisky
		                       CORN, CORN, CORN, Items.CHARCOAL);
		createFermentingRecipe(withConditions(consumer, hasItems(GRAPES)), "cahors", "drinks",
		                       BrewersFluids.WINE.id(), 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.CAHORS.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       GRAPES, GRAPES, Items.SUGAR, Items.SUGAR);
		createFermentingRecipe(withConditions(consumer, hasItems(GRAPES)), "cognac", "drinks",
		                       BrewersFluids.WINE.id(), 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP, // oak aging abstractions, see bourbon comment
		                       BrewersFluids.COGNAC.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       // Charcoal stands in for the oak barrel, and keeps the inputs distinct from cahors
		                       GRAPES, GRAPES, GRAPES, Items.CHARCOAL);
		createFermentingRecipe(consumer, "liqueur", "drinks",
		                       BnCFluids.HONEY_FLUID, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.LIQUEUR.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       ModItems.MELON_JUICE, ModItems.MELON_JUICE, "forge:berries", "forge:berries");
		createFermentingRecipe(consumer, "rum", "drinks",
		                       Fluids.WATER, 1000,
		                       LONG_FERMENTING, HOT_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.RUM.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.SUGAR_CANE, Items.SUGAR_CANE, Items.SUGAR_CANE, Items.SUGAR_CANE);
		createFermentingRecipe(withConditions(consumer, hasItems(MOLASSES)), "rum_from_molasses", "drinks",
		                       Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, WARM_TEMPERATURE, SMALL_EXP, // Croptopia molasses is produced by cooking sugar cane, so molasses doesn't need as high temp
		                       BrewersFluids.RUM.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       MOLASSES, MOLASSES, MOLASSES);
		createFermentingRecipe(consumer, "sake", "drinks",
		                       Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.SAKE.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "forge:grain/rice", "forge:grain/rice", "forge:grain/rice", "forge:grain/rice");
		createFermentingRecipe(consumer, "whisky", "drinks",
		                       Fluids.WATER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.WHISKY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "forge:grain/wheat", "forge:grain/wheat", "forge:grain/wheat", "forge:grain/wheat");
		createFermentingRecipe(withConditions(consumer, hasItems(BARLEY)), "whisky_from_barley", "drinks",
		                       Fluids.WATER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.WHISKY.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BARLEY, BARLEY, BARLEY);
		
		// Vintage
		createFermentingRecipe(consumer, "sbiten", "drinks",
		                       BnCFluids.BEER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.SBITEN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.HONEY_BLOCK, "forge:grain/wheat");
		createFermentingRecipe(withConditions(consumer, hasItems(CINNAMON), hasItems(GINGER)), "sbiten_from_cinnamon", "drinks",
		                       BnCFluids.BEER, 1000,
		                       LONG_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.SBITEN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       CINNAMON, GINGER);
		createFermentingRecipe(consumer, "syta", "drinks",
		                       Fluids.WATER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, SMALL_EXP,
		                       BrewersFluids.SYTA.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.HONEY_BOTTLE, Items.HONEY_BOTTLE);
		createFermentingRecipe(withConditions(consumer, hasItems(RAISINS)), "vzvar_from_beer", "drinks",
		                       BnCFluids.BEER, 1000,
		                       FAST_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VZVAR.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       VZVAR_FRUITS, RAISINS);
		createFermentingRecipe(withConditions(consumer, hasItems(RAISINS)), "vzvar_from_water", "drinks",
		                       Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, NORMAL_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.VZVAR.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       VZVAR_FRUITS, VZVAR_FRUITS, RAISINS, Items.HONEY_BOTTLE);
		
		// Challenge
		createFermentingRecipe(consumer, "flaxen_cheese_stout", "drinks",
		                       BnCFluids.VODKA, 1000,
		                       NORMAL_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.FLAXEN_CHEESE_STOUT.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BnCItems.FLAXEN_CHEESE_WHEEL, BnCItems.FLAXEN_CHEESE_WHEEL, "forge:grain", "forge:mushrooms");
		createFermentingRecipe(consumer, "scarlet_cheese_stout", "drinks",
		                       BnCFluids.BEER, 1000,
		                       NORMAL_FERMENTING, HOT_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.SCARLET_CHEESE_STOUT.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BnCItems.SCARLET_CHEESE_WHEEL, BnCItems.SCARLET_CHEESE_WHEEL, Items.NETHER_WART, "forge:mushrooms");
		createFermentingRecipe(consumer, "froststone_cheese_stout", "drinks",
		                       Fluids.WATER, 1000,
		                       LONG_FERMENTING, FRIGID_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.FROSTSTONE_CHEESE_STOUT.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       BrewersItems.FROSTSTONE_CHEESE_WHEEL, BrewersItems.FROSTSTONE_CHEESE_WHEEL, Items.CHARCOAL, BrewersItems.SNOW_FUNGUS_ITEM);
		createFermentingRecipe(consumer, "flying_dutchman", "drinks",
		                       Fluids.WATER, 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.FLYING_DUTCHMAN.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       Items.APPLE, Items.SUGAR, Items.GLOW_INK_SAC, Items.KELP);
		createFermentingRecipe(consumer, "gut_wrecker", "drinks",
		                       ForgeMod.MILK.get(), 1000,
		                       NORMAL_FERMENTING, WARM_TEMPERATURE, LARGE_EXP,
		                       BrewersFluids.GUT_WRECKER.id(), 1000,
		                       List.of(unlock("has_tankard", BnCItems.TANKARD)),
		                       "forge:raw_fishes", "forge:cattail", Items.SPIDER_EYE, "forge:vegetables");
		
		// Fermenting meals
		createFermentingRecipe(consumer, "froststone_cheese_from_milk", "meals",
		                       ForgeMod.MILK.get(), 1000,
		                       NORMAL_FERMENTING, COLD_TEMPERATURE, MEDIUM_EXP,
		                       BrewersFluids.FROSTSTONE_CHEESE.id(), 1000,
		                       List.of(unlock("has_snow_fungus", BrewersItems.SNOW_FUNGUS_ITEM)),
		                       BrewersItems.SNOW_FUNGUS_ITEM, Items.PUMPKIN_SEEDS, Items.SUGAR);
	}
	
	// Every drink, pouring into the container that drinking it leaves behind.
	// The pouring recipes that differ from this, for other mods' items and cheese, are hand-written.
	private void generatePouringRecipes(Consumer<FinishedRecipe> consumer)
	{
		Stream.of(BrewersItems.DRINKS, BrewersItems.VINTAGE_DRINKS, BrewersItems.CHALLENGE_DRINKS)
		      .flatMap(registry -> registry.getEntries().stream())
		      .forEach(drink -> {
			      if (!(drink.get() instanceof BoozeItem booze)) return;
			      createPouringRecipe(consumer, drink.getId().getPath(),
			                          ForgeRegistries.FLUIDS.getKey(booze.getFluid()), 250,
			                          ForgeRegistries.ITEMS.getKey(booze.getCraftingRemainingItem()), drink.getId(),
			                          true, false);
		      });
	}
	
	private void generateCookingRecipes(Consumer<FinishedRecipe> consumer)
	{
		createCookingRecipe(consumer, "compote", "drinks",
		                    null, 200, MEDIUM_EXP,
		                    BrewersItems.COMPOTE, 4,
		                    List.of(unlock("has_fruit", FRUITS)),
		                    FRUITS, FRUITS, FRUITS, FRUITS, Items.SUGAR);
		createCookingRecipe(withConditions(consumer, hasItems(GRAPES), hasItems(CINNAMON)), "gluhwein", "drinks",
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
	
	private void generateCraftingRecipes(Consumer<FinishedRecipe> consumer)
	{
		ShapedRecipeBuilder.shaped(RecipeCategory.FOOD, BrewersItems.FROSTSTONE_CHEESE_WHEEL.get())
		                   .pattern("pp")
		                   .pattern("pp")
		                   .define('p', BrewersItems.FROSTSTONE_CHEESE_WEDGE.get())
		                   .unlockedBy("has_cheese", has(BrewersItems.FROSTSTONE_CHEESE_WEDGE.get()))
		                   .save(consumer, ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, "froststone_cheese_wheel_from_wedges"));
		ShapedRecipeBuilder.shaped(RecipeCategory.DECORATIONS, BnCItems.KEG.get())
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
		                      .save(asCocktail(withConditions(consumer, hasItems(GINGER), hasItems(RAISINS))),
		                            ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, "old_fashioned"));
	}
	
	// Cocktails have the same format as shapeless crafting recipes
	private static Consumer<FinishedRecipe> asCocktail(Consumer<FinishedRecipe> consumer)
	{
		return recipe -> consumer.accept(new ModifiedRecipe(recipe, BrewersRecipes.COCKTAIL.get(), new JsonArray()));
	}
	
	private void createFermentingRecipe(@NotNull Consumer<FinishedRecipe> consumer, String recipeName, String recipeBookTab,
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
				
				if (baseFluid instanceof Fluid) {
					// Regular fluid
					baseFluidJson.addProperty("fluid", Objects.requireNonNull(ForgeRegistries.FLUIDS.getKey((Fluid) baseFluid)).toString());
				} else if (baseFluid instanceof net.minecraft.tags.TagKey) {
					// Fluid tag
					net.minecraft.tags.TagKey<Fluid> tagKey = (net.minecraft.tags.TagKey<Fluid>) baseFluid;
					baseFluidJson.addProperty("tag", tagKey.location().toString());
				} else if (baseFluid instanceof String) {
					// String representation of fluid tag
					baseFluidJson.addProperty("tag", (String) baseFluid);
				} else if (baseFluid instanceof ResourceLocation) {
					// Direct ResourceLocation for fluid
					baseFluidJson.addProperty("fluid", baseFluid.toString());
				} else if (baseFluid instanceof RegistryObject<?> regObj) {
					// RegistryObject for Fluid or FlowingFluid
					Fluid fluid = (Fluid) regObj.get();
					baseFluidJson.addProperty("fluid", Objects.requireNonNull(ForgeRegistries.FLUIDS.getKey(fluid)).toString());
				} else {
					throw new IllegalArgumentException(
							"Unable to serialize recipe for " + recipeName + ". Base fluid must be a Fluid, TagKey<Fluid>, String tag representation, ResourceLocation, or "
									+ "RegistryObject<Fluid>: " + baseFluid.toString());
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
				return ResourceLocation.fromNamespaceAndPath("brewersdelight", "fermenting/" + recipeName);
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
	
	// Wrapper
	private void createFermentingRecipe(Consumer<FinishedRecipe> consumer, String recipeName, String recipeBookTab,
	                                    Object baseFluid, int baseFluidCount,
	                                    int fermentingTime, int temperature, float experience,
	                                    Fluid resultFluid, int resultFluidCount,
	                                    List<UnlockCriterion> unlocks,
	                                    Object... ingredients)
	{
		ResourceLocation resultFluidId = ForgeRegistries.FLUIDS.getKey(resultFluid);
		if (resultFluidId == null) {
			throw new IllegalStateException("Unable to create fermenting recipe for fluid " + resultFluid + " as it does not exist.");
		}
		
		createFermentingRecipe(consumer, recipeName, recipeBookTab,
		                       baseFluid, baseFluidCount,
		                       fermentingTime, temperature, experience,
		                       resultFluidId, resultFluidCount,
		                       unlocks,
		                       ingredients);
	}
	
	// Wrapper
	private void createFermentingRecipe(Consumer<FinishedRecipe> consumer, String recipeName, String recipeBookTab,
	                                    Object baseFluid, int baseFluidCount,
	                                    int fermentingTime, int temperature, float experience,
	                                    RegistryObject<? extends Fluid> resultFluid, int resultFluidCount,
	                                    List<UnlockCriterion> unlocks,
	                                    Object... ingredients)
	{
		ResourceLocation resultFluidId = ForgeRegistries.FLUIDS.getKey(resultFluid.get());
		if (resultFluidId == null) {
			throw new IllegalStateException("Unable to create fermenting recipe for fluid " + resultFluid + " as it does not exist.");
		}
		
		createFermentingRecipe(consumer, recipeName, recipeBookTab,
		                       baseFluid, baseFluidCount,
		                       fermentingTime, temperature, experience,
		                       resultFluidId, resultFluidCount,
		                       unlocks,
		                       ingredients);
	}
	
	private void createPouringRecipe(@NotNull Consumer<FinishedRecipe> consumer, String recipeName,
	                                 ResourceLocation fluid, int fluidAmount,
	                                 ResourceLocation container, ResourceLocation output,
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
				containerJson.addProperty("item", container.toString());
				json.add("container", containerJson);
				
				json.addProperty("filling", filling);
				json.addProperty("fluid", fluid.toString());
				
				// Output
				JsonObject outputJson = new JsonObject();
				outputJson.addProperty("item", output.toString());
				json.add("output", outputJson);
				
				json.addProperty("strict", strict);
			}
			
			@Override
			public @NotNull ResourceLocation getId()
			{
				return ResourceLocation.fromNamespaceAndPath("brewersdelight", "pouring/" + recipeName);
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
	
	private void createCookingRecipe(@NotNull Consumer<FinishedRecipe> consumer, String recipeName, String recipeBookTab,
	                                 ResourceLocation container, int cookingTime, float experience,
	                                 ResourceLocation result, int resultCount,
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
					containerJson.addProperty("item", container.toString());
					json.add("container", containerJson);
				}
				
				json.addProperty("cookingtime", cookingTime);
				json.addProperty("experience", experience);
				
				json.add("ingredients", ingredientsToJson(ingredients));
				
				json.addProperty("recipe_book_tab", recipeBookTab);
				
				JsonObject resultJson = new JsonObject();
				resultJson.addProperty("item", result.toString());
				if (resultCount > 1) {
					resultJson.addProperty("count", resultCount);
				}
				json.add("result", resultJson);
			}
			
			@Override
			public @NotNull ResourceLocation getId()
			{
				return ResourceLocation.fromNamespaceAndPath("brewersdelight", "cooking/" + recipeName);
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
	
	// Wrapper
	private void createCookingRecipe(Consumer<FinishedRecipe> consumer, String recipeName, String recipeBookTab,
	                                 RegistryObject<Item> container, int cookingTime, float experience,
	                                 RegistryObject<Item> result, int resultCount,
	                                 List<UnlockCriterion> unlocks,
	                                 Object... ingredients)
	{
		createCookingRecipe(consumer, recipeName, recipeBookTab,
		                    container == null ? null : container.getId(), cookingTime, experience,
		                    result.getId(), resultCount,
		                    unlocks,
		                    ingredients);
	}
	
	private record UnlockCriterion(String name, CriterionTriggerInstance trigger) {}
	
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
}