package com.woupeolih.toges.block;

import com.woupeolih.toges.entity.boss.LightningstoneEastBeastEntity;
import com.woupeolih.toges.init.TogesEntityType;
import com.woupeolih.toges.init.TogesItems;
import com.woupeolih.toges.init.TogesParticleTypes;
import com.woupeolih.toges.init.TogesSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class LightningstoneBuzzerBlock extends Block {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public LightningstoneBuzzerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(POWERED, false));
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide() && stack.is(TogesItems.LIGHTNINGSTONE.get())) {
            AABB checkArea = AABB.ofSize(Vec3.atCenterOf(pos), 127, 127, 127);
            boolean hasNearbyBeast = !level.getEntitiesOfClass(
                    LightningstoneEastBeastEntity.class, checkArea, Entity::isAlive).isEmpty();
            if (hasNearbyBeast) {
                level.playSound(null, pos, TogesSoundEvents.LIGHTNINGSTONE_BUZZER_BUZZ,
                        SoundSource.BLOCKS, 1.0F, 1.0F);
                player.sendOverlayMessage(
                        Component.translatable("message.toges.lightningstone_east_beast_summon_lose")
                                .withStyle(ChatFormatting.RED));
                return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
            }

            LightningstoneEastBeastEntity beast =
                    TogesEntityType.LIGHTNINGSTONE_EAST_BEAST.get().create(level, EntitySpawnReason.MOB_SUMMONED);
            if (beast != null) {
                level.playSound(null, pos, TogesSoundEvents.LIGHTNINGSTONE_BUZZER_BUZZ,
                        SoundSource.BLOCKS, 2.0F, 1.0F);
                if (player.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(TogesParticleTypes.LIGHTNINGSTONE_SUMMON.get(), beast.getX(), beast.getY(), beast.getZ(), 0, 0, 0, 0, 0);
                }
                player.sendOverlayMessage(
                        Component.translatable("message.toges.lightningstone_east_beast_summon")
                                .withStyle(ChatFormatting.DARK_AQUA));
                beast.setSleeping(true);
                beast.setToSleepCooldown(0);
                beast.snapTo(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                        level.getRandom().nextFloat() * 360F, 0F);
                level.addFreshEntity(beast);

                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
        }

        return InteractionResult.PASS;
    }
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos,
                                   Block block, Orientation orientation, boolean isMoving) {
        if (level.isClientSide()) {
            return;
        }
        updatePowered(state, level, pos);
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos,
                        BlockState oldState, boolean isMoving) {
        if (level.isClientSide()) {
            return;
        }
        updatePowered(state, level, pos);
    }

    private static void updatePowered(BlockState state, Level level, BlockPos pos) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED)) {
            return;
        }
        level.setBlock(pos, state.setValue(POWERED, powered), 3);
        if (powered) {

            level.playSound(null, pos, TogesSoundEvents.LIGHTNINGSTONE_BUZZER_BUZZ,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }
}
