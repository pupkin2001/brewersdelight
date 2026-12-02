package pupkin.brewersdelight.datagen;

import net.minecraft.advancements.*;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.conditions.IConditionBuilder;
import net.neoforged.neoforge.common.conditions.WithConditions;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.NotNull;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.item.BrewersItems;
import umpaz.brewinandchewin.common.item.BoozeItem;
import umpaz.brewinandchewin.common.registry.BnCItems;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Works like {@link AdvancementProvider}, except that advancements can carry load conditions, which that provider
 * cannot write. Advancements for drinks that need ingredients from other mods use them to only load when a mod adds
 * those ingredients.
 */
public class BDAdvancementProvider implements DataProvider
{
	private final PackOutput.PathProvider pathProvider;
	private final CompletableFuture<HolderLookup.Provider> registries;
	private final ExistingFileHelper existingFileHelper;

	public BDAdvancementProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper)
	{
		this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "advancement");
		this.registries = lookupProvider;
		this.existingFileHelper = existingFileHelper;
	}

	@Override
	public @NotNull CompletableFuture<?> run(@NotNull CachedOutput output)
	{
		return registries.thenCompose(lookup -> {
			Set<ResourceLocation> ids = new HashSet<>();
			List<CompletableFuture<?>> futures = new ArrayList<>();
			new BDAdvancementGenerator().generate(lookup, (advancement, conditions) -> {
				if (!ids.add(advancement.id())) {
					throw new IllegalStateException("Duplicate advancement " + advancement.id());
				}
				// Without conditions, the conditional codec writes the plain advancement
				futures.add(DataProvider.saveStable(output, lookup, Advancement.CONDITIONAL_CODEC,
				                                    Optional.of(new WithConditions<>(conditions, advancement.value())),
				                                    pathProvider.json(advancement.id())));
			}, existingFileHelper);
			return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
		});
	}

	@Override
	public @NotNull String getName()
	{
		return "Advancements";
	}

	@FunctionalInterface
	public interface AdvancementSaver
	{
		/**
		 * @param conditions Conditions that all have to pass for the advancement to load. Empty to always load it.
		 */
		void save(AdvancementHolder advancement, List<ICondition> conditions);
	}

	public static class BDAdvancementGenerator implements IConditionBuilder
	{
		// Ingredient tags as BDRecipeProvider spells them. Neither this mod nor its required dependencies fill them.
		private static final String[]
				GRAPE_TAGS = { "c:fruits/grape", "c:crops/grape", "c:grapes" },
				GINGER_TAGS = { "c:crops/ginger", "c:vegetables/ginger", "c:gingers" };
		private static final String
				CORN_TAG = "c:crops/corn",
				CINNAMON_TAG = "c:crops/cinnamon",
				RAISINS_TAG = "c:raisins";

		/**
		 * Drinks whose every recipe needs one of the tags above. "Every drink" leaves them out, and each group gets
		 * its own advancement that only loads when its tags have items.
		 */
		private static final List<DeferredItem<Item>>
				GRAPE_DRINKS = List.of(BrewersItems.VERMOUTH_GLOW, BrewersItems.VERMOUTH_MUSHROOM, BrewersItems.CAHORS, BrewersItems.COGNAC),
				CORN_DRINKS = List.of(BrewersItems.CORN_WHISKY, BrewersItems.MOONSHINE, BrewersItems.BOURBON),
				SPICED_DRINKS = List.of(BrewersItems.TODDY, BrewersItems.BITTER, BrewersItems.OLD_FASHIONED, BrewersItems.VZVAR);

		/**
		 * Brewin' and Chewin' drinks whose only recipe needs a mod that is not a dependency of either mod
		 * (kombucha needs Farmer's Respite). Leaving them in "every drink" would make it impossible.
		 */
		private static final Set<String> BNC_DRINKS_NEEDING_OTHER_MODS = Set.of("kombucha");

		private static ResourceLocation getNameId(String id)
		{
			return ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, id);
		}

		private static Set<String> idsOf(List<DeferredItem<Item>> drinks)
		{
			return drinks.stream().map(drink -> drink.getId().getPath()).collect(Collectors.toSet());
		}

		// Brewin' and Chewin' registers its items directly now, so there is no DeferredRegister to walk
		private static List<Item> bncDrinks()
		{
			return BuiltInRegistries.ITEM.stream()
			                             .filter(item -> BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("brewinandchewin"))
			                             .toList();
		}

		/**
		 * Brewin' and Chewin's own challenge drinks, the counterpart of {@link BrewersItems#CHALLENGE_DRINKS}.
		 */
		private static List<Item> bncChallengeDrinks()
		{
			return List.of(BnCItems.DREAD_NOG, BnCItems.STEEL_TOE_STOUT, BnCItems.WITHERING_DROSS);
		}

		/**
		 * @return A condition that passes when at least one of the item tags has an item.
		 */
		private ICondition anyTagHasItems(String... tags)
		{
			ICondition[] hasItems = Arrays.stream(tags)
			                              .map(tag -> not(tagEmpty(ItemTags.create(ResourceLocation.parse(tag)))))
			                              .toArray(ICondition[]::new);
			return hasItems.length == 1 ? hasItems[0] : or(hasItems);
		}

		/**
		 * A helper function that generates an advancement.
		 *
		 * @param saver              The saver to save the advancement.
		 * @param existingFileHelper The file helper.
		 * @param advancementId      The advancement’s id.
		 * @param parent             The parent advancement. This advancement is a root advancement if null.
		 * @param icon               The item to display as the icon.
		 * @param name               Advancement name.
		 * @param criteriaAdder      A lambda which adds criteria and requirements to the builder.
		 * @param background         Background for use in this advancement. Only used if parent is null.
		 * @param frame              The frame type for this advancement.
		 * @param rewards            Rewards for completing this advancement.
		 * @param conditions         Conditions that all have to pass for the advancement to load.
		 * @return The built advancement.
		 */
		private AdvancementHolder generateAdvancement(AdvancementSaver saver,
		                                              ExistingFileHelper existingFileHelper,
		                                              ResourceLocation advancementId,
		                                              AdvancementHolder parent,
		                                              Item icon,
		                                              String name,
		                                              Consumer<Advancement.Builder> criteriaAdder,
		                                              ResourceLocation background,
		                                              AdvancementType frame,
		                                              AdvancementRewards rewards,
		                                              ICondition... conditions)
		{
			BrewersDelight.LOGGER.info("Generating advancement with id: {}", advancementId);
			Advancement.Builder builder = Advancement.Builder.advancement();
			if (parent != null) {
				builder.parent(parent);
			}
			builder.display(icon,
			                Component.translatable("advancements." + name + ".title"),
			                Component.translatable("advancements." + name + ".description"),
			                parent == null ? background : null,
			                frame, true, true, false);
			criteriaAdder.accept(builder);
			builder.rewards(rewards);
			BrewersDelight.LOGGER.info("Saving advancement with id: {}", advancementId);
			return builder.save(advancement -> saver.save(advancement, List.of(conditions)), advancementId, existingFileHelper);
		}

		/**
		 * Generates an advancement for brewing every drink of a group that needs ingredients from other mods.
		 */
		private void generateDrinkGroupAdvancement(AdvancementSaver saver,
		                                           ExistingFileHelper existingFileHelper,
		                                           AdvancementHolder parent,
		                                           String name,
		                                           DeferredItem<Item> icon,
		                                           List<DeferredItem<Item>> drinks,
		                                           ICondition... conditions)
		{
			Set<String> drinkIds = idsOf(drinks);
			generateAdvancement(
					saver,
					existingFileHelper,
					getNameId(name),
					parent,
					icon.get(),
					name,
					builder -> List.of(BrewersItems.DRINKS, BrewersItems.VINTAGE_DRINKS)
					               .forEach(reg -> addCriteriaFromRegistry(reg, builder, null, drinkIds::contains)),
					null,
					AdvancementType.GOAL,
					AdvancementRewards.Builder.experience(100).build(),
					conditions
			                   );
		}

		public void generate(HolderLookup.@NotNull Provider registries, @NotNull AdvancementSaver saver, @NotNull ExistingFileHelper existingFileHelper)
		{
			// root
			AdvancementHolder root = generateAdvancement(
					saver,
					existingFileHelper,
					getNameId("root"),
					null,
					BrewersItems.BRAGA.get(),
					"root",
					builder -> {
						List<String> criteria = new ArrayList<>();
						addCriteria(bncDrinks(), builder, criteria, "bc_");

						List.of(BrewersItems.DRINKS).forEach(reg -> addCriteriaFromRegistry(reg, builder, criteria));
						List.of(BrewersItems.CHALLENGE_DRINKS).forEach(reg -> addCriteriaFromRegistry(reg, builder, criteria));
						List.of(BrewersItems.VINTAGE_DRINKS).forEach(reg -> addCriteriaFromRegistry(reg, builder, criteria));
						builder.requirements(AdvancementRequirements.anyOf(criteria));
					},
					ResourceLocation.withDefaultNamespace("textures/block/oak_planks.png"),
					AdvancementType.TASK,
					AdvancementRewards.Builder.experience(100).build()
			                                            );

			// every_drink
			Set<String> drinksNeedingOtherMods = Stream.of(GRAPE_DRINKS, CORN_DRINKS, SPICED_DRINKS)
			                                           .flatMap(drinks -> idsOf(drinks).stream())
			                                           .collect(Collectors.toSet());
			AdvancementHolder everyDrink = generateAdvancement(
					saver,
					existingFileHelper,
					getNameId("every_drink"),
					root,
					BrewersItems.WHISKY.get(),
					"every_drink",
					builder -> {
						addCriteria(bncDrinks(), builder, null, "bc_", id -> !BNC_DRINKS_NEEDING_OTHER_MODS.contains(id));
						List.of(BrewersItems.DRINKS, BrewersItems.VINTAGE_DRINKS)
						    .forEach(reg -> addCriteriaFromRegistry(reg, builder, null, id -> !drinksNeedingOtherMods.contains(id)));
					},
					null,
					AdvancementType.GOAL,
					AdvancementRewards.Builder.experience(100).build()
			                                                  );

			// every_grape_drink, every_corn_drink, every_spiced_drink
			generateDrinkGroupAdvancement(saver, existingFileHelper, everyDrink, "every_grape_drink", BrewersItems.CAHORS, GRAPE_DRINKS,
			                              anyTagHasItems(GRAPE_TAGS));
			generateDrinkGroupAdvancement(saver, existingFileHelper, everyDrink, "every_corn_drink", BrewersItems.CORN_WHISKY, CORN_DRINKS,
			                              anyTagHasItems(CORN_TAG));
			generateDrinkGroupAdvancement(saver, existingFileHelper, everyDrink, "every_spiced_drink", BrewersItems.OLD_FASHIONED, SPICED_DRINKS,
			                              anyTagHasItems(CINNAMON_TAG), anyTagHasItems(GINGER_TAGS), anyTagHasItems(RAISINS_TAG));

			// any_vintage_drink
			AdvancementHolder anyVintageDrink = generateAdvancement(
					saver,
					existingFileHelper,
					getNameId("any_vintage_drink"),
					root,
					BrewersItems.SBITEN.get(),
					"any_vintage_drink",
					builder -> {
						List<String> criteria = new ArrayList<>();
						addCriteriaFromRegistry(BrewersItems.VINTAGE_DRINKS, builder, criteria);
						builder.requirements(AdvancementRequirements.anyOf(criteria));
					},
					null,
					AdvancementType.CHALLENGE,
					AdvancementRewards.Builder.experience(100).build()
			                                                       );

			// every_vintage_drink, only loads when vzvar can be brewed
			generateAdvancement(
					saver,
					existingFileHelper,
					getNameId("every_vintage_drink"),
					anyVintageDrink,
					BrewersItems.VZVAR.get(),
					"every_vintage_drink",
					builder -> {
						addCriteriaFromRegistry(BrewersItems.VINTAGE_DRINKS, builder, null);
					},
					null,
					AdvancementType.GOAL,
					AdvancementRewards.Builder.experience(100).build(),
					anyTagHasItems(RAISINS_TAG)
			                   );

			// any_challenge_drink
			AdvancementHolder anyChallengeDrink = generateAdvancement(
					saver,
					existingFileHelper,
					getNameId("any_challenge_drink"),
					root,
					BrewersItems.FLAXEN_CHEESE_STOUT.get(),
					"any_challenge_drink",
					builder -> {
						List<String> criteria = new ArrayList<>();
						bncChallengeDrinks().forEach(drink -> criteria.add(addCriterion(builder, drink, "bc_")));
						List.of(BrewersItems.CHALLENGE_DRINKS).forEach(reg -> addCriteriaFromRegistry(reg, builder, criteria));
						builder.requirements(AdvancementRequirements.anyOf(criteria));
					},
					null,
					AdvancementType.CHALLENGE,
					AdvancementRewards.Builder.experience(100).build()
			                                                         );

			// every_challenge_drink
			generateAdvancement(
					saver,
					existingFileHelper,
					getNameId("every_challenge_drink"),
					anyChallengeDrink,
					BrewersItems.GUT_WRECKER.get(),
					"every_challenge_drink",
					builder -> {
						bncChallengeDrinks().forEach(drink -> addCriterion(builder, drink, "bc_"));
						addCriteriaFromRegistry(BrewersItems.CHALLENGE_DRINKS, builder, null);
					},
					null,
					AdvancementType.GOAL,
					AdvancementRewards.Builder.experience(100).build()
			                   );
		}

		private void addCriteriaFromRegistry(DeferredRegister.Items registry, Advancement.Builder builder, List<String> criteriaList)
		{
			addCriteriaFromRegistry(registry, builder, criteriaList, id -> true);
		}

		private void addCriteriaFromRegistry(DeferredRegister.Items registry, Advancement.Builder builder, List<String> criteriaList,
		                                     Predicate<String> includeId)
		{
			addCriteria(registry.getEntries().stream().<Item>map(DeferredHolder::get).toList(), builder, criteriaList, "", includeId);
		}

		private void addCriteria(Collection<Item> items, Advancement.Builder builder,
		                         List<String> criteriaList, String prefix)
		{
			addCriteria(items, builder, criteriaList, prefix, id -> true);
		}

		/**
		 * @param includeId Which drinks to add, by item id path without the "_glass" suffix.
		 */
		private void addCriteria(Collection<Item> items, Advancement.Builder builder,
		                         List<String> criteriaList, String prefix, Predicate<String> includeId)
		{
			// Merge "<name>" and "<name>_glass" into one criterion
			Map<String, List<ItemLike>> byBaseName = new LinkedHashMap<>();

			items.forEach(item -> {
				if (!(item instanceof BoozeItem)) {
					BrewersDelight.LOGGER.debug("Skipping adding criterion for non-drink item : {}",
					                            item.getName(item.getDefaultInstance()));
					return;
				}
				String path = BuiltInRegistries.ITEM.getKey(item).getPath();
				String base = path.endsWith("_glass")
						? path.substring(0, path.length() - "_glass".length())
						: path;
				if (includeId.test(base)) {
					byBaseName.computeIfAbsent(base, k -> new ArrayList<>()).add(item);
				}
			});

			byBaseName.forEach((base, variants) -> {
				String key = prefix + base;
				BrewersDelight.LOGGER.debug("Adding criterion : {} matching {} variant(s)", key, variants.size());
				builder.addCriterion(key, InventoryChangeTrigger.TriggerInstance.hasItems(
						ItemPredicate.Builder.item().of(variants.toArray(new ItemLike[0])).build()
				                                                                         ));
				if (criteriaList != null) {
					criteriaList.add(key);
				}
			});
		}

		private void addCriterion(Advancement.Builder builder, Item item)
		{
			addCriterion(builder, item, "");
		}

		private String addCriterion(Advancement.Builder builder, Item item, String prefix)
		{
			String key = prefix + BuiltInRegistries.ITEM.getKey(item).getPath();
			BrewersDelight.LOGGER.debug("Adding criterion for item : {} with id : {} to advancement builder : {}", item, key, builder);
			builder.addCriterion(key, InventoryChangeTrigger.TriggerInstance.hasItems(item));
			return key;
		}
	}
}
