package pupkin.brewersdelight.tag;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.NotNull;
import pupkin.brewersdelight.BrewersDelight;

public class BrewersTags
{
	// The namespace of tags shared between mods
	//~ if <1.21 '"c"' -> '"forge"'
	public static final String COMMON_NAMESPACE = "c";
	
	public static final TagKey<Item>
			VINTAGE_DRINKS = modItemTag("vintage_drinks"),
			CHALLENGE_DRINKS = modItemTag("challenge_drinks"),
	
	// Recipe ingredients added to by other mods
	APPLES = modItemTag("apples"),
			FRUITS = modItemTag("fruits"),
			VZVAR_FRUITS = modItemTag("vzvar_fruits"),
			GRAIN = modItemTag("grain"),
			BARLEY = modItemTag("barley"),
			GINGER = modItemTag("ginger"),
			GRAPES = modItemTag("grapes"),
			MELONS = commonItemTag("melons"),
			CINNAMON = commonItemTag("crops/cinnamon"),
			CORN = commonItemTag("crops/corn"),
			MOLASSES = commonItemTag("molasses"),
			RAISINS = commonItemTag("raisins");
	
	private static @NotNull TagKey<Item> modItemTag(String path)
	{
		return ItemTags.create(ResourceLocation.fromNamespaceAndPath(BrewersDelight.MOD_ID, path));
	}
	
	private static @NotNull TagKey<Item> commonItemTag(String path)
	{
		return ItemTags.create(ResourceLocation.fromNamespaceAndPath(COMMON_NAMESPACE, path));
	}
}
