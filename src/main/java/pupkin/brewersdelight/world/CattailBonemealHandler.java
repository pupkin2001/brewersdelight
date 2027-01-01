package pupkin.brewersdelight.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//? if >=1.21
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.level.block.Blocks;
//? if <1.21
//import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
//? if <1.21
//import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.block.CattailBlock;

/**
 * Bone mealing ground or seagrass in one block deep water in swamps sometimes grows a cattail.
 */
@EventBusSubscriber(modid = BrewersDelight.MOD_ID)
public class CattailBonemealHandler
{
	public static final int GROUND_BONEMEAL_CHANCE = 8;
	
	@SubscribeEvent
	public static void onBonemeal(BonemealEvent event)
	{
		if (!(event.getLevel() instanceof ServerLevel level)) return;
		BlockPos pos = event.getPos();
		//~ if <1.21 'getState()' -> 'getBlock()'
		BlockState state = event.getState();
		BlockPos water = state.is(Blocks.SEAGRASS) ? pos : pos.above();
		if (!(CattailBlock.isSoil(level.getBlockState(water.below()))
				&& CattailBlock.isOpenWater(level.getBlockState(water))
				&& level.getBlockState(water.above()).is(Blocks.AIR)) || !level.getBiome(water.below()).is(Tags.Biomes.IS_SWAMP)) { return; }
		
		RandomSource random = level.getRandom();
		boolean grown = random.nextInt(GROUND_BONEMEAL_CHANCE) == 0 && CattailBlock.trySpreadNearby(level, random, water);
		
		// Leave blocks that take bone meal themselves to vanilla
		//? if >=1.21 {
		if (!grown && event.isValidBonemealTarget()) return;
		//?} else
		//if (!grown && state.getBlock() instanceof BonemealableBlock block && block.isValidBonemealTarget(level, pos, state, false)) return;
		
		BlockPos ground = water.below();
		if (!grown && level.getBlockState(water).is(Blocks.WATER) && level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)) {
			// Vanilla bone meal on the ground grows seagrass at the same time too.
			// Copy prevents using two bone meal
			BoneMealItem.growWaterPlant(event.getStack().copy(), level, water, Direction.UP);
		}
		
		//? if >=1.21 {
		// Bone meal only shows particles on plants and water, but this was used on the ground
		level.sendParticles(ParticleTypes.HAPPY_VILLAGER, water.getX() + 0.5, water.getY() + 0.5, water.getZ() + 0.5, 45, 1.5, 0.5, 1.5, 0);
		
		event.getStack().shrink(1);
		event.setSuccessful(true);
		//?} else {
		/*// Also uses up the bone meal
		event.setResult(Event.Result.ALLOW);
		*///?}
	}
}
