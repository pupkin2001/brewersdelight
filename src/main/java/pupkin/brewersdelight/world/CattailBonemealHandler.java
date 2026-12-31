package pupkin.brewersdelight.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.player.BonemealEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.block.CattailBlock;

/**
 * Bone mealing ground or seagrass in one block deep water in swamps sometimes grows a cattail.
 */
@Mod.EventBusSubscriber(modid = BrewersDelight.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class CattailBonemealHandler
{
	public static final int GROUND_BONEMEAL_CHANCE = 8;

	@SubscribeEvent
	public static void onBonemeal(BonemealEvent event)
	{
		if (!(event.getLevel() instanceof ServerLevel level)) return;
		BlockPos pos = event.getPos();
		BlockPos water1 = event.getBlock().is(Blocks.SEAGRASS) ? pos : pos.above();
		boolean pool = CattailBlock.isSoil(level.getBlockState(water1.below()))
				&& CattailBlock.isOpenWater(level.getBlockState(water1))
				&& level.getBlockState(water1.above()).is(Blocks.AIR);
		BlockPos water = pool ? water1 : null;
		if (water == null || !level.getBiome(water.below()).is(Tags.Biomes.IS_SWAMP)) return;

		RandomSource random = level.getRandom();
		if (random.nextInt(GROUND_BONEMEAL_CHANCE) == 0 && CattailBlock.trySpreadNearby(level, random, water)) {
			event.setResult(Event.Result.ALLOW);
			return;
		}

		BlockState state = event.getBlock();
		if (state.getBlock() instanceof BonemealableBlock block && block.isValidBonemealTarget(level, event.getPos(), state, false)) return;

		event.setResult(Event.Result.ALLOW);
		
		BlockPos ground = water.below();
		if (level.getBlockState(water).is(Blocks.WATER) && level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)) {
			BoneMealItem.growWaterPlant(event.getStack().copy(), level, water, Direction.UP);
		}
	}
}
