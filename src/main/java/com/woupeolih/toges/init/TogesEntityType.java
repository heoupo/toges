package com.woupeolih.toges.init;

import com.woupeolih.toges.Toges;
import com.woupeolih.toges.entity.*;
import com.woupeolih.toges.entity.projectile.TogeNecromancerBulletEntity;
import com.woupeolih.toges.entity.toge.TogeEntity;
import com.woupeolih.toges.entity.toge.TogeNecromancerEntity;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class TogesEntityType {
	public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Toges.MODID);
	public static final RegistryObject<EntityType<TogeEntity>> TOGE = register("toge",
			EntityType.Builder.of(TogeEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(32).fireImmune().immuneTo(Blocks.WITHER_ROSE).setShouldReceiveVelocityUpdates(true)
					.sized(0.6f, 2.01f));
	public static final RegistryObject<EntityType<TogeNecromancerEntity>> TOGE_NECROMANCER = register("toge_necromancer",
			EntityType.Builder.of(TogeNecromancerEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(32).fireImmune().immuneTo(Blocks.WITHER_ROSE).setShouldReceiveVelocityUpdates(true)
					.sized(0.6f, 2.01f));
	public static final RegistryObject<EntityType<SigmaPigEntity>> SIGMA_PIG = register("sigma_pig",
			EntityType.Builder.of(SigmaPigEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(10)
					.sized(0.9F, 1.3F));
	public static final RegistryObject<EntityType<AlphaCowEntity>> ALPHA_COW = register("alpha_cow",
			EntityType.Builder.of(AlphaCowEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(10)
					.sized(0.9F, 1.4F));
	public static final RegistryObject<EntityType<ChadWolfEntity>> CHAD_WOLF = register("chad_wolf",
			EntityType.Builder.of(ChadWolfEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(10)
					.sized(0.75F, 1.1F));
	public static final RegistryObject<EntityType<RotspiteEntity>> ROTSPITE = register("rotspite",
			EntityType.Builder.of(RotspiteEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.5F));
	public static final RegistryObject<EntityType<ChuckleskullEntity>> CHUCKLESKULL = register("chuckleskull",
			EntityType.Builder.of(ChuckleskullEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.99F));
	public static final RegistryObject<EntityType<ArmoredSpiteEntity>> ARMORED_SPITE = register("armored_spite",
			EntityType.Builder.of(ArmoredSpiteEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.5F));
	public static final RegistryObject<EntityType<ChuckleVanguardEntity>> CHUCKLE_VANGUARD = register("chuckle_vanguard",
			EntityType.Builder.of(ChuckleVanguardEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.99F));

	public static final RegistryObject<EntityType<TogeNecromancerBulletEntity>> TOGE_NECROMANCER_BULLET = register("toge_necromancer_bullet",
		EntityType.Builder.<TogeNecromancerBulletEntity>of(TogeNecromancerBulletEntity::new, MobCategory.MISC).clientTrackingRange(4).updateInterval(10)
					.sized(0.3f, 0.3f));

	private static <T extends Entity> RegistryObject<EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return REGISTRY.register(registryname, () -> (EntityType<T>) entityTypeBuilder.build(registryname));
	}

	@SubscribeEvent
	public static void init(FMLCommonSetupEvent event) {
		event.enqueueWork(() -> {
			SpawnPlacements.register(TogesEntityType.TOGE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
			SpawnPlacements.register(TogesEntityType.TOGE_NECROMANCER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
			SpawnPlacements.register(TogesEntityType.SIGMA_PIG.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
			SpawnPlacements.register(TogesEntityType.ALPHA_COW.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
			SpawnPlacements.register(TogesEntityType.CHAD_WOLF.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
			SpawnPlacements.register(TogesEntityType.ROTSPITE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
			SpawnPlacements.register(TogesEntityType.CHUCKLESKULL.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
			SpawnPlacements.register(TogesEntityType.ARMORED_SPITE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
			SpawnPlacements.register(TogesEntityType.CHUCKLE_VANGUARD.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules);
		});
	}

	@SubscribeEvent
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(TOGE.get(), TogeEntity.createAttributes().build());
		event.put(TOGE_NECROMANCER.get(), TogeNecromancerEntity.createAttributes().build());
		event.put(SIGMA_PIG.get(), SigmaPigEntity.createAttributes().build());
		event.put(ALPHA_COW.get(), AlphaCowEntity.createAttributes().build());
		event.put(CHAD_WOLF.get(), ChadWolfEntity.createAttributes().build());
		event.put(ROTSPITE.get(), RotspiteEntity.createAttributes().build());
		event.put(CHUCKLESKULL.get(), ChuckleskullEntity.createAttributes().build());
		event.put(ARMORED_SPITE.get(), ArmoredSpiteEntity.createAttributes().build());
		event.put(CHUCKLE_VANGUARD.get(), ChuckleVanguardEntity.createAttributes().build());
	}
}