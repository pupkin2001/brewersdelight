package pupkin.brewersdelight.block;

//? if >=1.21
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class CattailBlock extends DoublePlantBlock implements SimpleWaterloggedBlock, BonemealableBlock
{
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	//? if >=1.21
	public static final MapCodec<CattailBlock> CODEC = simpleCodec(CattailBlock::new);
	
	private static final int SPREAD_ATTEMPTS = 32, SPREAD_RADIUS = 2, SPREAD_HEIGHT = 1;
	
	public CattailBlock(Properties props)
	{
		super(props);
		this.registerDefaultState(this.stateDefinition.any()
		                                              .setValue(HALF, DoubleBlockHalf.LOWER)
		                                              .setValue(WATERLOGGED, false));
	}
	
	// What cattails can be planted on, shared with CattailBonemealHandler
	public static boolean isSoil(BlockState state)
	{
		return state.is(BlockTags.DIRT) || state.is(Blocks.SAND)
				|| state.is(Blocks.CLAY) || state.is(Blocks.GRAVEL) || state.is(Blocks.MUD)
				|| state.getBlock() instanceof FarmBlock;
	}
	
	private static BlockState spreadState()
	{
		return BrewersBlocks.CATTAIL.get().defaultBlockState()
		                            .setValue(HALF, DoubleBlockHalf.LOWER)
		                            .setValue(WATERLOGGED, true);
	}
	
	/**
	 * Water a cattail can grow in. Full water block or seagrass. Shared with CattailBonemealHandler.
	 */
	public static boolean isOpenWater(BlockState state)
	{
		return state.is(Blocks.WATER) && state.getFluidState().isSource() || state.is(Blocks.SEAGRASS);
	}
	
	private static boolean canSpreadTo(LevelReader level, BlockPos pos)
	{
		return isOpenWater(level.getBlockState(pos))
				&& level.getBlockState(pos.above()).getBlock() == Blocks.AIR
				&& spreadState().canSurvive(level, pos);
	}
	
	private static Optional<BlockPos> findSpreadSpot(LevelReader level, BlockPos origin)
	{
		return BlockPos.findClosestMatch(origin, SPREAD_RADIUS, SPREAD_HEIGHT, pos -> canSpreadTo(level, pos)).map(BlockPos::immutable);
	}
	
	/**
	 * Shared with CattailBonemealHandler.
	 *
	 * @return Whether any cattail was placed.
	 */
	public static boolean trySpreadNearby(ServerLevel level, RandomSource random, BlockPos origin)
	{
		boolean placed = false;
		BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
		for (int i = 0; i < SPREAD_ATTEMPTS; i++) {
			mutable.set(origin).move(random.nextInt(SPREAD_RADIUS * 2 + 1) - SPREAD_RADIUS,
			                         random.nextInt(SPREAD_HEIGHT * 2 + 1) - SPREAD_HEIGHT,
			                         random.nextInt(SPREAD_RADIUS * 2 + 1) - SPREAD_RADIUS);
			
			if (canSpreadTo(level, mutable)) {
				DoublePlantBlock.placeAt(level, spreadState(), mutable, 2);
				placed = true;
			}
		}
		if (placed) return true;
		
		// The random attempts can miss when there are only a few spots
		Optional<BlockPos> spot = findSpreadSpot(level, origin);
		spot.ifPresent(pos -> DoublePlantBlock.placeAt(level, spreadState(), pos, 2));
		return spot.isPresent();
	}
	
	private static BlockPos lowerPos(BlockPos pos, BlockState state)
	{
		return state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
	}
	
	//? if >=1.21 {
	@Override
	public @NotNull MapCodec<CattailBlock> codec()
	{
		return CODEC;
	}
	//?}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder)
	{
		super.createBlockStateDefinition(builder);
		builder.add(WATERLOGGED);
	}
	
	// No water here to restrict gen to 1 block deep water
	@Override
	protected boolean mayPlaceOn(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos)
	{
		return isSoil(state);
	}
	
	@Override
	public boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, @NotNull BlockPos pos)
	{
		if (!super.canSurvive(state, level, pos)) return false;
		if (state.getValue(HALF) != DoubleBlockHalf.LOWER) return true;
		
		FluidState here = level.getFluidState(pos);
		FluidState above = level.getFluidState(pos.above());
		return here.getType() == Fluids.WATER && above.getType() != Fluids.WATER;
	}
	
	// The tall grass properties make it replaceable, which would delete the cattail (and its drop)
	// whenever a block is placed into it
	@Override
	public boolean canBeReplaced(@NotNull BlockState state, @NotNull BlockPlaceContext context)
	{
		return false;
	}
	
	@Override
	public @NotNull FluidState getFluidState(BlockState state)
	{
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}
	
	@Override
	@Nullable
	public BlockState getStateForPlacement(@NotNull BlockPlaceContext ctx)
	{
		BlockState state = super.getStateForPlacement(ctx); // null if no room above
		if (state == null) return null;
		boolean water = ctx.getLevel().getFluidState(ctx.getClickedPos()).getType() == Fluids.WATER;
		return state.setValue(WATERLOGGED, water);
	}
	
	// DoublePlantBlock.setPlacedBy waterlogs the upper half in any water. Only source water should do that,
	// as flowing water would turn into a source, and the lower half can't survive under it.
	@Override
	public void setPlacedBy(Level level, @NotNull BlockPos pos, @NotNull BlockState state, @NotNull LivingEntity placer, @NotNull ItemStack stack)
	{
		BlockPos above = pos.above();
		boolean water = level.getFluidState(above).getType() == Fluids.WATER;
		level.setBlock(above, this.defaultBlockState()
		                          .setValue(HALF, DoubleBlockHalf.UPPER)
		                          .setValue(WATERLOGGED, water), 3);
	}
	
	@Override
	public @NotNull BlockState updateShape(BlockState state, @NotNull Direction dir, @NotNull BlockState neighbor,
	                                       @NotNull LevelAccessor level, @NotNull BlockPos pos, @NotNull BlockPos neighborPos)
	{
		if (state.getValue(WATERLOGGED)) {
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
		}
		return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
	}
	
	@Override
	//~ if <1.21 'state)' -> 'state, boolean isClient)'
	public boolean isValidBonemealTarget(@NotNull LevelReader level, @NotNull BlockPos pos, @NotNull BlockState state)
	{
		return findSpreadSpot(level, lowerPos(pos, state)).isPresent();
	}
	
	@Override
	public boolean isBonemealSuccess(@NotNull Level level, @NotNull RandomSource random, @NotNull BlockPos pos, @NotNull BlockState state)
	{
		return true;
	}
	
	@Override
	public void performBonemeal(@NotNull ServerLevel level, @NotNull RandomSource random, @NotNull BlockPos pos, @NotNull BlockState state)
	{
		trySpreadNearby(level, random, lowerPos(pos, state));
	}
	
	//? if >=1.21 {
	// Shows the particles around the cattail, where it spreads
	@Override
	public @NotNull Type getType()
	{
		return Type.NEIGHBOR_SPREADER;
	}
	//?}
}
