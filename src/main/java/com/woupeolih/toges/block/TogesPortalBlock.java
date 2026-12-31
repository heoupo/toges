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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.NetherPortalBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.portal.TeleportTransition;
import net.neoforged.api.distmarker.Dist;

import java.util.Optional;

public class TogesPortalBlock extends NetherPortalBlock {

    public TogesPortalBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    public TogesPortalBlock() {
        this(BlockBehaviour.Properties.of().noCollision().randomTicks().pushReaction(PushReaction.IMMOVEABLE).strength(-1.0F).sound(BlockSoundSets.GLASS).lightLevel(s -> 15).noLootTable());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
    }


    @Override
    protected void randomTick(BlockState blockState, ServerLevel level, BlockPos pos, RandomSource randomSource) {
        level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void tick(BlockState blockState, ServerLevel level, BlockPos pos, RandomSource randomSource) {
        super.tick(blockState, level, pos, randomSource);
        level.scheduleTick(pos, this, 1);
    }

    @Override
    protected void onPlace(BlockState blockstate, Level world, BlockPos pos, BlockState oldState, boolean moving) {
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
    protected BlockState updateShape(BlockState blockState, LevelReader level, ScheduledTickAccess ticks, BlockPos blockPos, Direction direction, BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        Direction.Axis axis = direction.getAxis();
        Direction.Axis axis1 = blockState.getValue(AXIS);
        boolean flag = axis1 != axis && axis.isHorizontal();
        return !flag && !neighbourState.is(this) && !(new TogesPortalShape(level, blockPos, axis1)).isComplete() ? Blocks.AIR.defaultBlockState() : super.updateShape(blockState, level, ticks, blockPos, direction, neighbourPos, neighbourState, random);
    }

    @Override
    public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        if (random.nextInt(110) == 1) {
            world.playSound(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.5f, random.nextFloat() * 0.4f + 0.8f);
        }
    }

    // 26.4.1: 传送改为 Portal/PortalProcessor 管线（NetherPortalBlock#entityInside 会调用 setAsInsidePortal）。
    // 保持旧 Toges 传送门“进入即传送”的手感（不等待 80 tick），由 Entity#handlePortal 负责冷却、乘客、音效与票据。
    @Override
    public int getPortalTransitionTime(ServerLevel level, Entity entity) {
        return 0;
    }

    @Override
    public TeleportTransition getPortalDestination(ServerLevel currentLevel, Entity entity, BlockPos portalEntryPos) {
        ResourceKey<Level> destinationKey;
        if (currentLevel.dimension() == Level.OVERWORLD) {
            destinationKey = TogesDimensions.TOGES;
        } else if (currentLevel.dimension() == TogesDimensions.TOGES) {
            destinationKey = Level.OVERWORLD;
        } else {
            return null;
        }
        ServerLevel destinationLevel = currentLevel.getServer().getLevel(destinationKey);
        if (destinationLevel == null) {
            return null;
        }
        return TogesWorldTeleporter.getPortalDestination(destinationLevel, entity, portalEntryPos);
    }
}
