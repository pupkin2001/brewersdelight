package pupkin.brewersdelight.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import pupkin.brewersdelight.BrewersDelight;
import pupkin.brewersdelight.block.CattailBlock;

@EventBusSubscriber(modid = BrewersDelight.MOD_ID)
public class CattailBonemealHandler
{
	
	private static final int GROUND_BONEMEAL_CHANCE = 8; // 1-in-8 per use
	
	@SubscribeEvent
	public static void onBonemeal(BonemealEvent event)
	{
		Level level = event.getLevel();
		if (level.isClientSide()) return;
		
		if (!CattailBlock.isSoil(event.getState())) return;
		
		BlockPos pos = event.getPos();
		if (!CattailBlock.isOpenWater(level.getBlockState(pos.above()))) return;
		if (level.getBlockState(pos.above(2)).getBlock() != Blocks.AIR) return;
		
		if (!level.getBiome(pos).is(Tags.Biomes.IS_SWAMP)) return;
		
		RandomSource random = level.getRandom();
		if (random.nextInt(GROUND_BONEMEAL_CHANCE) != 0) return;
		
		ServerLevel serverLevel = (ServerLevel) level;
		// Without a spot for a cattail, vanilla grows seagrass as usual
		if (!CattailBlock.trySpreadNearby(serverLevel, random, pos.above())) return;
		
		// Bone meal only shows particles on plants and water, but this was used on the ground
		serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 1.5, pos.getZ() + 0.5,
		                          45, 1.5, 0.5, 1.5, 0);
		// Cancelling skips vanilla handling, so consume the bone meal here like Forge's Result.ALLOW did
		event.getStack().shrink(1);
		event.setSuccessful(true);
	}
}