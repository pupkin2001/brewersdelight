package pupkin.brewersdelight.misc;

import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class CocktailRecipe extends ShapelessRecipe
{
	public CocktailRecipe(ShapelessRecipe recipe)
	{
		super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getResultItem(RegistryAccess.EMPTY), recipe.getIngredients());
	}

	@Override
	public @NotNull NonNullList<ItemStack> getRemainingItems(@NotNull CraftingContainer container)
	{
		NonNullList<ItemStack> remainders = super.getRemainingItems(container);
		ItemStack result = getResultItem(RegistryAccess.EMPTY);
		ItemStack resultContainer = result.getCraftingRemainingItem();
		if (resultContainer.isEmpty()) {
			return remainders;
		}

		int toReuse = result.getCount();
		for (int i = 0; i < remainders.size() && toReuse > 0; i++) {
			ItemStack remainder = remainders.get(i);
			if (ItemStack.isSameItem(remainder, resultContainer)) {
				int reused = Math.min(remainder.getCount(), toReuse);
				remainder.shrink(reused);
				toReuse -= reused;
				if (remainder.isEmpty()) {
					remainders.set(i, ItemStack.EMPTY);
				}
			}
		}
		return remainders;
	}

	@Override
	public @NotNull RecipeSerializer<?> getSerializer()
	{
		return BrewersRecipes.COCKTAIL.get();
	}

	public static class Serializer implements RecipeSerializer<CocktailRecipe>
	{
		@Override
		public @NotNull CocktailRecipe fromJson(@NotNull ResourceLocation id, @NotNull JsonObject json)
		{
			return new CocktailRecipe(RecipeSerializer.SHAPELESS_RECIPE.fromJson(id, json));
		}

		@Override
		public @NotNull CocktailRecipe fromNetwork(@NotNull ResourceLocation id, @NotNull FriendlyByteBuf buffer)
		{
			return new CocktailRecipe(Objects.requireNonNull(RecipeSerializer.SHAPELESS_RECIPE.fromNetwork(id, buffer)));
		}

		@Override
		public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull CocktailRecipe recipe)
		{
			RecipeSerializer.SHAPELESS_RECIPE.toNetwork(buffer, recipe);
		}
	}
}
