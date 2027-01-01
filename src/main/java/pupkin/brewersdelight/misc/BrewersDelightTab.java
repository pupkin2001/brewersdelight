package pupkin.brewersdelight.misc;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
//~ if <1.21 'neoforged.neoforge.registries.DeferredHolder' -> 'minecraftforge.registries.RegistryObject'
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.item.BrewersItems;

import java.util.Arrays;

public class BrewersDelightTab
{
	public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
			DeferredRegister.create(Registries.CREATIVE_MODE_TAB, BrewersDelight.MOD_ID);
	
	@SuppressWarnings("unused")
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB_BREWERSDELIGHT =
			CREATIVE_TABS.register("brewers_delight_tab", () ->
					                       CreativeModeTab.builder()
					                                      .title(Component.translatable("itemgroup." + BrewersDelight.MOD_ID + ".BrewersDelightTab"))
					                                      .icon(() -> new ItemStack(BrewersItems.BRAGA.get()))
					                                      .displayItems((displayParams, output) -> {
						                                      Arrays.asList(
								                                      BrewersItems.ITEMS,
								                                      BrewersItems.DRINKS,
								                                      BrewersItems.VINTAGE_DRINKS,
								                                      BrewersItems.CHALLENGE_DRINKS
						                                                   ).forEach(registry ->
								                                                             registry.getEntries().forEach(item -> output.accept(item.get()))
						                                                            );
					                                      })
					                                      .build()
			                      );
}
