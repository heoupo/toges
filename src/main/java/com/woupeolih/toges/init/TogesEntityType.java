package com.woupeolih.toges.init;

import net.neoforged.fml.common.EventBusSubscriber;
import com.woupeolih.toges.Toges;
import com.woupeolih.toges.entity.*;
import com.woupeolih.toges.entity.projectile.*;
import com.woupeolih.toges.entity.boss.toge.*;
import com.woupeolih.toges.entity.boss.*;
import com.woupeolih.toges.entity.summoned.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

@EventBusSubscriber
public class TogesEntityType {
	public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, Toges.MODID);
	public static final DeferredHolder<EntityType<?>, EntityType<TogeEntity>> TOGE = register("toge",
			EntityType.Builder.of(TogeEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(32).fireImmune().immuneTo(Blocks.WITHER_ROSE).setShouldReceiveVelocityUpdates(true)
					.sized(0.6f, 2.01f));
	public static final DeferredHolder<EntityType<?>, EntityType<TogeNecromancerEntity>> TOGE_NECROMANCER = register("toge_necromancer",
			EntityType.Builder.of(TogeNecromancerEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(32).fireImmune().immuneTo(Blocks.WITHER_ROSE).setShouldReceiveVelocityUpdates(true)
					.sized(0.6f, 2.01f));
	public static final DeferredHolder<EntityType<?>, EntityType<LightningstoneEastBeastEntity>> LIGHTNINGSTONE_EAST_BEAST = register("lightningstone_east_beast",
			EntityType.Builder.of(LightningstoneEastBeastEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(32).fireImmune().immuneTo(Blocks.WITHER_ROSE).setShouldReceiveVelocityUpdates(true)
					.sized(4.1f, 5.5f));
	public static final DeferredHolder<EntityType<?>, EntityType<SigmaPigEntity>> SIGMA_PIG = register("sigma_pig",
			EntityType.Builder.of(SigmaPigEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(10)
					.sized(0.9F, 1.3F));
	public static final DeferredHolder<EntityType<?>, EntityType<AlphaCowEntity>> ALPHA_COW = register("alpha_cow",
			EntityType.Builder.of(AlphaCowEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(10)
					.sized(0.9F, 1.4F));
	public static final DeferredHolder<EntityType<?>, EntityType<ChadWolfEntity>> CHAD_WOLF = register("chad_wolf",
			EntityType.Builder.of(ChadWolfEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(10)
					.sized(0.75F, 1.1F));
	public static final DeferredHolder<EntityType<?>, EntityType<RotspiteEntity>> ROTSPITE = register("rotspite",
			EntityType.Builder.of(RotspiteEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.5F));
	public static final DeferredHolder<EntityType<?>, EntityType<ChuckleskullEntity>> CHUCKLESKULL = register("chuckleskull",
			EntityType.Builder.of(ChuckleskullEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.99F));
	public static final DeferredHolder<EntityType<?>, EntityType<ArmoredSpiteEntity>> ARMORED_SPITE = register("armored_spite",
			EntityType.Builder.of(ArmoredSpiteEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.5F));
	public static final DeferredHolder<EntityType<?>, EntityType<ChuckleVanguardEntity>> CHUCKLE_VANGUARD = register("chuckle_vanguard",
			EntityType.Builder.of(ChuckleVanguardEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.99F));
	public static final DeferredHolder<EntityType<?>, EntityType<TemperedRotspiteEntity>> TEMPERED_ROTSPITE = register("tempered_rotspite",
			EntityType.Builder.of(TemperedRotspiteEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.5F));
	public static final DeferredHolder<EntityType<?>, EntityType<TemperedChuckleskullEntity>> TEMPERED_CHUCKLESKULL = register("tempered_chuckleskull",
			EntityType.Builder.of(TemperedChuckleskullEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.99F));
	public static final DeferredHolder<EntityType<?>, EntityType<TemperedArmoredSpiteEntity>> TEMPERED_ARMORED_SPITE = register("tempered_armored_spite",
			EntityType.Builder.of(TemperedArmoredSpiteEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.5F));
	public static final DeferredHolder<EntityType<?>, EntityType<TemperedChuckleVanguardEntity>> TEMPERED_CHUCKLE_VANGUARD = register("tempered_chuckle_vanguard",
			EntityType.Builder.of(TemperedChuckleVanguardEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(8)
					.sized(0.6F, 1.99F));
	public static final DeferredHolder<EntityType<?>, EntityType<MuscleLightningstoneCubeWingEntity>> MUSCLE_LIGHTNINGSTONE_CUBE_WING = register("muscle_lightningstone_cube_wing",
			EntityType.Builder.of(MuscleLightningstoneCubeWingEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(32).fireImmune().immuneTo(Blocks.WITHER_ROSE).setShouldReceiveVelocityUpdates(true)
					.sized(2.1f, 6.0f));
	public static final DeferredHolder<EntityType<?>, EntityType<LightningstoneEastWestSouthNorthDispenserEntity>> LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER = register("lightningstone_east_west_south_north_dispenser",
			EntityType.Builder.of(LightningstoneEastWestSouthNorthDispenserEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(32).fireImmune().immuneTo(Blocks.WITHER_ROSE).setShouldReceiveVelocityUpdates(true)
					.sized(1.0f, 1.25f));
	public static final DeferredHolder<EntityType<?>, EntityType<LightningstoneEastWestSouthNorthDispenserGolemEntity>> LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM = register("lightningstone_east_west_south_north_dispenser_golem",
			EntityType.Builder.of(LightningstoneEastWestSouthNorthDispenserGolemEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(32).fireImmune().immuneTo(Blocks.WITHER_ROSE).setShouldReceiveVelocityUpdates(true)
					.sized(2.75f, 7.5f));
	//弹射物
	public static final DeferredHolder<EntityType<?>, EntityType<TogeNecromancerBulletEntity>> TOGE_NECROMANCER_BULLET = register("toge_necromancer_bullet",
		EntityType.Builder.<TogeNecromancerBulletEntity>of(TogeNecromancerBulletEntity::new, MobCategory.MISC).clientTrackingRange(4).updateInterval(10)
					.sized(0.3f, 0.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<LightningstoneElectricityRingEntity>> LIGHTNINGSTONE_ELECTRICITY_RING = register("lightningstone_electricity_ring",
			EntityType.Builder.<LightningstoneElectricityRingEntity>of(LightningstoneElectricityRingEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(4)
					.sized(0.1f, 0.1f));
	public static final DeferredHolder<EntityType<?>, EntityType<RollingEastLightningstoneEntity>> ROLLING_EAST_LIGHTNINGSTONE = register("rolling_east_lightningstone",
			EntityType.Builder.<RollingEastLightningstoneEntity>of(RollingEastLightningstoneEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(4)
					.sized(1f, 1f));
	public static final DeferredHolder<EntityType<?>, EntityType<RollingEastLightningstoneMudEntity>> ROLLING_EAST_LIGHTNINGSTONE_MUD = register("rolling_east_lightningstone_mud",
			EntityType.Builder.<RollingEastLightningstoneMudEntity>of(RollingEastLightningstoneMudEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(4)
					.sized(1f, 1f));
	public static final DeferredHolder<EntityType<?>, EntityType<LightningstoneThunderBallEntity>> LIGHTNINGSTONE_THUNDER_BALL = register("lightningstone_thunder_ball",
			EntityType.Builder.<LightningstoneThunderBallEntity>of(LightningstoneThunderBallEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(4)
					.sized(1f, 1f));
	public static final DeferredHolder<EntityType<?>, EntityType<LightningstoneMineEntity>> LIGHTNINGSTONE_MINE = register("lightningstone_mine",
			EntityType.Builder.<LightningstoneMineEntity>of(LightningstoneMineEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(4)
					.sized(1f, 1f));
	public static final DeferredHolder<EntityType<?>, EntityType<LightningstoneBeamEntity>> LIGHTNINGSTONE_BEAM = register("lightningstone_beam",
			EntityType.Builder.<LightningstoneBeamEntity>of(LightningstoneBeamEntity::new, MobCategory.MISC).setShouldReceiveVelocityUpdates(true).setTrackingRange(4)
					.sized(1.5f, 1.5f));

	private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return REGISTRY.register(registryname, () -> (EntityType<T>) entityTypeBuilder.build(registryname));
	}

	@SubscribeEvent
	public static void init(RegisterSpawnPlacementsEvent event) {
		event.register(TOGE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
		event.register(TOGE_NECROMANCER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
		event.register(SIGMA_PIG.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
		event.register(ALPHA_COW.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
		event.register(CHAD_WOLF.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
		event.register(ROTSPITE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
		event.register(CHUCKLESKULL.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
		event.register(ARMORED_SPITE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
		event.register(CHUCKLE_VANGUARD.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
	}

	@SubscribeEvent
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(TOGE.get(), TogeEntity.createAttributes().build());
		event.put(TOGE_NECROMANCER.get(), TogeNecromancerEntity.createAttributes().build());
		event.put(LIGHTNINGSTONE_EAST_BEAST.get(), LightningstoneEastBeastEntity.createAttributes().build());
		event.put(SIGMA_PIG.get(), SigmaPigEntity.createAttributes().build());
		event.put(ALPHA_COW.get(), AlphaCowEntity.createAttributes().build());
		event.put(CHAD_WOLF.get(), ChadWolfEntity.createAttributes().build());
		event.put(ROTSPITE.get(), RotspiteEntity.createAttributes().build());
		event.put(CHUCKLESKULL.get(), ChuckleskullEntity.createAttributes().build());
		event.put(ARMORED_SPITE.get(), ArmoredSpiteEntity.createAttributes().build());
		event.put(CHUCKLE_VANGUARD.get(), ChuckleVanguardEntity.createAttributes().build());
		event.put(TEMPERED_ROTSPITE.get(), TemperedRotspiteEntity.createAttributes().build());
		event.put(TEMPERED_CHUCKLESKULL.get(), TemperedChuckleskullEntity.createAttributes().build());
		event.put(TEMPERED_ARMORED_SPITE.get(), TemperedArmoredSpiteEntity.createAttributes().build());
		event.put(TEMPERED_CHUCKLE_VANGUARD.get(), TemperedChuckleVanguardEntity.createAttributes().build());
		event.put(MUSCLE_LIGHTNINGSTONE_CUBE_WING.get(), MuscleLightningstoneCubeWingEntity.createAttributes().build());
		event.put(LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER.get(), LightningstoneEastWestSouthNorthDispenserEntity.createAttributes().build());
		event.put(LIGHTNINGSTONE_EAST_WEST_SOUTH_NORTH_DISPENSER_GOLEM.get(), LightningstoneEastWestSouthNorthDispenserGolemEntity.createAttributes().build());
	}
}
