package com.woupeolih.toges.block.BaseBlock;

import com.woupeolih.toges.init.TogesBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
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
        public Identifier getNoteBlockSound() {
            if (soundEvent != null) {
                return soundEvent.location();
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

        static {
            // 26.4: SkullSpecialRenderer.Unbaked 的 kind 走 SkullBlock.Type.CODEC，
            // 该 Codec 只按名字查 SkullBlock.Type.TYPES（原版 Types 枚举构造时填充的共享 map）。
            // 自定义 SkullBlock.Type 不在其中，必须自己放入，否则物品 JSON 的 "kind" 解析失败（头颅物品无模型）。
            // 本枚举在 TogesBlocks 的方块注册 lambda 取常量时类初始化（RegisterEvent 阶段），
            // 早于客户端资源重载/物品模型反序列化，因此查找时条目已就绪。
            for (Types type : values()) {
                SkullBlock.Type.TYPES.put(type.getSerializedName(), type);
            }
        }

        private final String name;

        private Types(String string) {
            this.name = string;

        }

        public String getSerializedName() {
            return this.name;
        }
    }
}