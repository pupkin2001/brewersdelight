package pupkin.brewersdelight.block;

import com.mojang.datafixers.util.Pair;
//? if >=1.21
import com.mojang.serialization.MapCodec;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SnowFungusBlock extends Block implements BonemealableBlock
{
	public static final DirectionProperty FACING = BlockStateProperties.FACING;
	//? if >=1.21
	public static final MapCodec<SnowFungusBlock> CODEC = simpleCodec(SnowFungusBlock::new);
	
	private static final int SPREAD_RADIUS = 2, SPREAD_HEIGHT = 1;
	
	private static final Map<Direction, VoxelShape> SHAPES = Map.of(
			Direction.UP, Block.box(2, 0, 2, 14, 7, 14),
			Direction.DOWN, Block.box(2, 9, 2, 14, 16, 14),
			Direction.NORTH, Block.box(2, 2, 9, 14, 14, 16),
			Direction.SOUTH, Block.box(2, 2, 0, 14, 14, 7),
			Direction.EAST, Block.box(0, 2, 2, 7, 14, 14),
			Direction.WEST, Block.box(9, 2, 2, 16, 14, 14));
	
	public SnowFungusBlock(Properties props)
	{
		super(props);
		this.registerDefaultState(this.stateDefinition.any()
		                                              .setValue(FACING, Direction.UP));
	}
	
	//? if >=1.21 {
	@Override
	public @NotNull MapCodec<SnowFungusBlock> codec()
	{
		return CODEC;
	}
	//?}
	
	@Override
	protected void createBlockStateDefinition(StateDefinition.@NotNull Builder<Block, BlockState> builder)
	{
		super.createBlockStateDefinition(builder);
		builder.add(FACING);
	}
	
	@Override
	public @NotNull VoxelShape getShape(@NotNull BlockState state, @NotNull BlockGetter level, @NotNull BlockPos pos, @NotNull CollisionContext context)
	{
		return SHAPES.get(state.getValue(FACING));
	}
	
	// The mushroom properties make it tick randomly, but it has nothing to do
	@Override
	public boolean isRandomlyTicking(@NotNull BlockState state)
	{
		return false;
	}
	
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context)
	{
		return this.defaultBlockState().setValue(FACING, context.getClickedFace());
	}
	
	@Override
	public boolean canSurvive(@NotNull BlockState state, @NotNull LevelReader level, @NotNull BlockPos pos)
	{
		Direction facing = state.getValue(FACING);
		return level.getBlockState(pos.relative(facing.getOpposite())).is(BlockTags.LOGS);
	}
	
	@Override
	public @NotNull BlockState updateShape(@NotNull BlockState state, @NotNull Direction direction,
	                                       @NotNull BlockState neighborState, @NotNull LevelAccessor level,
	                                       @NotNull BlockPos pos, @NotNull BlockPos neighborPos)
	{
		return state.canSurvive(level, pos)
				? state
				: Blocks.AIR.defaultBlockState();
	}
	
	@Override
	public @NotNull BlockState rotate(@NotNull BlockState state, @NotNull Rotation rotation)
	{
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}
	
	@Override
	public @NotNull BlockState mirror(@NotNull BlockState state, @NotNull Mirror mirror)
	{
		return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
	}
	
	@Override
	public boolean isValidBonemealTarget(@NotNull LevelReader level,
	                                     @NotNull BlockPos pos,
	                                     //~ if <1.21 'state)' -> 'state, boolean isClient)'
	                                     @NotNull BlockState state)
	{
		return !findSpreadSpots(level, pos).isEmpty();
	}
	
	@Override
	public boolean isBonemealSuccess(@NotNull Level level,
	                                 @NotNull RandomSource random,
	                                 @NotNull BlockPos pos,
	                                 @NotNull BlockState state)
	{
		return true;
	}
	
	@Override
	public void performBonemeal(@NotNull ServerLevel level,
	                            @NotNull RandomSource random,
	                            @NotNull BlockPos pos,
	                            @NotNull BlockState state)
	{
		Util.getRandomSafe(findSpreadSpots(level, pos), random)
		    .ifPresent(spot -> level.setBlockAndUpdate(spot.getFirst(), spot.getSecond()));
	}
	
	// Every way to place a fungus on the log faces around the position
	private List<Pair<BlockPos, BlockState>> findSpreadSpots(LevelReader level, BlockPos origin)
	{
		List<Pair<BlockPos, BlockState>> spots = new ArrayList<>();
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-SPREAD_RADIUS, -SPREAD_HEIGHT, -SPREAD_RADIUS),
		                                           origin.offset(SPREAD_RADIUS, SPREAD_HEIGHT, SPREAD_RADIUS))) {
			if (!level.getBlockState(pos).isAir() || level.isOutsideBuildHeight(pos)) continue;
			
			for (Direction facing : Direction.values()) {
				BlockState state = this.defaultBlockState().setValue(FACING, facing);
				if (state.canSurvive(level, pos)) {
					spots.add(Pair.of(pos.immutable(), state));
				}
			}
		}
		return spots;
	}
}
