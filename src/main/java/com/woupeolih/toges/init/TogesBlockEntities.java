package com.woupeolih.toges.init;

import com.woupeolih.toges.block.BaseBlock.ABaseBlock;
import com.woupeolih.toges.Toges;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;


@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class TogesBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Toges.MODID);

	public static final RegistryObject<BlockEntityType<ABaseBlock.ABaseSkullBlockEntity>> ABASE_SKULL_BLOCK = REGISTRY.register("abase_skull_block",
			() -> BlockEntityType.Builder.of(ABaseBlock.ABaseSkullBlockEntity::new,
					TogesBlocks.CHUCKLESKULL_SKULL.get(), TogesBlocks.CHUCKLESKULL_WALL_SKULL.get(),
					TogesBlocks.TOGE_HEAD.get(), TogesBlocks.TOGE_WALL_HEAD.get()
			).build(null));

}
