package com.woupeolih.toges.block.BaseBlock;

import com.woupeolih.toges.init.TogesBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.WallSkullBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class ABaseBlock {
    public static class ABaseSkullBlock extends SkullBlock {
        private final SoundEvent soundEvent;
        public ABaseSkullBlock(Type type, Properties properties, SoundEvent soundEvent) {
            super(type, properties);
            this.soundEvent = soundEvent;
        }

        @Nullable
        public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
            return new ABaseSkullBlockEntity(blockPos, blockState, soundEvent);
        }
    }
    public static class ABaseWallSkullBlock extends WallSkullBlock {
        public ABaseWallSkullBlock(SkullBlock.Type type, Properties properties) {
            super(type, properties);
        }

        @Nullable
        public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
            return new ABaseSkullBlockEntity(blockPos, blockState);
        }
    }
    public static class ABaseSkullBlockEntity extends SkullBlockEntity {
        public static class ABaseSkullBlock extends SkullBlock {
            private final SoundEvent soundEvent;
            public ABaseSkullBlock(Type type, Properties properties, SoundEvent soundEvent) {
                super(type, properties);
                this.soundEvent = soundEvent;
            }

            @Nullable
            public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
                return new ABaseSkullBlockEntity(blockPos, blockState, soundEvent);
            }
        }
        public static class ABaseWallSkullBlock extends WallSkullBlock {
            public ABaseWallSkullBlock(SkullBlock.Type type, Properties properties) {
                super(type, properties);
            }

            @Nullable
            public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
                return new ABaseSkullBlockEntity(blockPos, blockState);
            }
        }
        private SoundEvent soundEvent;
        public ABaseSkullBlockEntity(BlockPos blockPos, BlockState blockState) {
            super(blockPos, blockState);
        }
        public ABaseSkullBlockEntity(BlockPos blockPos, BlockState blockState, SoundEvent soundEvent) {
            this(blockPos, blockState);
            this.soundEvent = soundEvent;
        }

        @Nullable
        public ResourceLocation getNoteBlockSound() {
            if (soundEvent != null) {
                return soundEvent.getLocation();
            }
            return super.getNoteBlockSound();
        }

        @Override
        public @NotNull BlockEntityType<? extends ABaseSkullBlockEntity> getType(){
            return TogesBlockEntities.ABASE_SKULL_BLOCK.get();
        }
    }

    public static enum Types implements SkullBlock.Type {
        CHUCKLESKULL("chuckleskull"),
        TOGE("toge");

        private final String name;

        private Types(String string) {
            this.name = string;

        }

        public String getSerializedName() {
            return this.name;
        }
    }
}