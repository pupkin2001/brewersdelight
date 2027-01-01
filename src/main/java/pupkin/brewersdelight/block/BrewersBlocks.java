package pupkin.brewersdelight.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
//~ if <1.21 'neoforged.neoforge.registries.DeferredBlock' -> 'minecraftforge.registries.RegistryObject'
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
//? if <1.21
//import net.minecraftforge.registries.ForgeRegistries;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.item.BrewersItems;
import umpaz.brewinandchewin.common.block.CheeseWheelBlock;
import umpaz.brewinandchewin.common.block.UnripeCheeseWheelBlock;

public class BrewersBlocks
{
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(BrewersDelight.MOD_ID);
	
	public static final DeferredBlock<Block>
			CATTAIL = BLOCKS.register("cattail",
			                          () -> new CattailBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TALL_GRASS)
			                                                                          .offsetType(BlockBehaviour.OffsetType.XYZ))),
	
	SNOW_FUNGUS = BLOCKS.register("snow_fungus",
	                              () -> new SnowFungusBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_MUSHROOM)
	                                                                                 .offsetType(BlockBehaviour.OffsetType.NONE))),
	
	FROSTSTONE_CHEESE_WHEEL = BLOCKS.register("froststone_cheese_wheel", () -> new
			CheeseWheelBlock(BrewersItems.FROSTSTONE_CHEESE_WEDGE, BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE))),
	
	UNRIPE_FROSTSTONE_CHEESE_WHEEL = BLOCKS.register("unripe_froststone_cheese_wheel", () -> new
			UnripeCheeseWheelBlock(BrewersBlocks.FROSTSTONE_CHEESE_WHEEL, BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE)));
	
	public static void register(IEventBus eventBus)
	{
		BLOCKS.register(eventBus);
	}
}
