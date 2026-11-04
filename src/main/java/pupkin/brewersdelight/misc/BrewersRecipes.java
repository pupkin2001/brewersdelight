package pupkin.brewersdelight.misc;

import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import pupkin.brewersdelight.BrewersDelight;

public class BrewersRecipes
{
	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
			DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, BrewersDelight.MOD_ID);

	public static final RegistryObject<RecipeSerializer<CocktailRecipe>>
			COCKTAIL = RECIPE_SERIALIZERS.register("cocktail", CocktailRecipe.Serializer::new);

	public static void register(IEventBus eventBus)
	{
		RECIPE_SERIALIZERS.register(eventBus);
	}
}
