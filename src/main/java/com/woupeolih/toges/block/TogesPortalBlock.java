package com.woupeolih.toges.block;

import com.woupeolih.toges.init.TogesDimensions;
import com.woupeolih.toges.world.teleporter.TogesPortalShape;
import com.woupeolih.toges.world.teleporter.TogesWorldTeleporter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Objects;
import java.util.Optional;

public class TogesPortalBlock extends NetherPortalBlock {

    public TogesPortalBlock() {
        super(Properties.of().noCollission().randomTicks().pushReaction(PushReaction.BLOCK).strength(-1.0F).sound(SoundType.GLASS).lightLevel(s -> 15).noLootTable());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
    }


    @Override
    public void randomTick(BlockState blockState, ServerLevel level, BlockPos pos, RandomSource randomSource) {
        level.scheduleTick(pos, this, 1);
    }

    @Override
    public void tick(BlockState blockState, ServerLevel level, BlockPos pos, RandomSource randomSource) {
        super.tick(blockState, level, pos, randomSource);
        level.scheduleTick(pos, this, 1);
    }

    @Override
    public void onPlace(BlockState blockstate, Level world, BlockPos pos, BlockState oldState, boolean moving) {
        super.onPlace(blockstate, world, pos, oldState, moving);
        world.scheduleTick(pos, this, 1);
    }

    public static boolean portalSpawn(Level world, BlockPos pos) {
        Optional<TogesPortalShape> optional = TogesPortalShape.findEmptyPortalShape(world, pos, Direction.Axis.X);
        if (optional.isPresent()) {
            optional.get().createPortalBlocks();
            return true;
        }
        return false;
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState1, LevelAccessor levelAccessor, BlockPos blockPos, BlockPos blockPos1) {
        Direction.Axis axis = direction.getAxis();
        Direction.Axis axis1 = blockState.getValue(AXIS);
        boolean flag = axis1 != axis && axis.isHorizontal();
        return !flag && !blockState1.is(this) && !(new TogesPortalShape(levelAccessor, blockPos, axis1)).isComplete() ? Blocks.AIR.defaultBlockState() : super.updateShape(blockState, direction, blockState1, levelAccessor, blockPos, blockPos1);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        if (random.nextInt(110) == 1) {
            world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.5f, random.nextFloat() * 0.4f + 0.8f);
        }
    }

    @Override
    public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
        if (entity.canChangeDimensions() && !entity.level().isClientSide()) {
            if (entity.isOnPortalCooldown()) {
                entity.setPortalCooldown();
            }
            else if (entity.level().dimension() == Level.OVERWORLD) {
                entity.setPortalCooldown();
                teleportToDimension0(entity, pos, TogesDimensions.TOGES);
            }
            else if (entity.level().dimension() == TogesDimensions.TOGES) {
                entity.setPortalCooldown();
                teleportToDimension1(entity, pos, Level.OVERWORLD);
            }
        }
    }

    private void teleportToDimension0(Entity entity, BlockPos pos, ResourceKey<Level> destinationType) {
        entity.changeDimension(Objects.requireNonNull(Objects.requireNonNull(entity.getServer()).getLevel(destinationType)),
                new TogesWorldTeleporter(entity.getServer().getLevel(destinationType), pos));
    }

    private void teleportToDimension1(Entity entity, BlockPos pos, ResourceKey<Level> destinationType) {
        entity.changeDimension(Objects.requireNonNull(Objects.requireNonNull(entity.getServer()).getLevel(destinationType)),
                new TogesWorldTeleporter(entity.getServer().getLevel(destinationType), pos));
    }
}
