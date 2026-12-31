package pupkin.brewersdelight;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import pupkin.brewersdelight.block.BrewersBlocks;
import pupkin.brewersdelight.item.BrewersItems;
import pupkin.brewersdelight.misc.BrewersDelightTab;
import pupkin.brewersdelight.misc.BrewersFluids;
import pupkin.brewersdelight.misc.BrewersRecipes;

@Mod(BrewersDelight.MOD_ID)
@Mod.EventBusSubscriber(modid = BrewersDelight.MOD_ID)
public class BrewersDelight
{
	public static final String MOD_ID = "brewersdelight";
	
	public static final Logger LOGGER = LogUtils.getLogger();
	
	public BrewersDelight(FMLJavaModLoadingContext context)
	{
		IEventBus eventBus = context.getModEventBus();
		
		BrewersBlocks.register(eventBus);
		BrewersFluids.register(eventBus);
		BrewersItems.register(eventBus);
		BrewersRecipes.register(eventBus);
		BrewersDelightTab.CREATIVE_TABS.register(eventBus);
		eventBus.addListener(BrewersDelight::commonSetup);
		
		MinecraftForge.EVENT_BUS.register(this);
	}
	
	private static void commonSetup(FMLCommonSetupEvent event)
	{
		event.enqueueWork(() -> {
			ComposterBlock.COMPOSTABLES.put(BrewersItems.CATTAIL_ITEM.get(), 0.65F);
			ComposterBlock.COMPOSTABLES.put(BrewersItems.SNOW_FUNGUS_ITEM.get(), 0.65F);
		});
	}
}
