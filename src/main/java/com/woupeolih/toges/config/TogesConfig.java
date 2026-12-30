package com.woupeolih.toges.config;

import net.neoforged.fml.common.EventBusSubscriber;
import com.google.common.collect.Lists;
import com.woupeolih.toges.Toges;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

@EventBusSubscriber(modid = Toges.MODID)
public final class TogesConfig {
    public static final ModConfigSpec COMMON_SPEC;
    public static final CommonConfig COMMON;
    public static final ModConfigSpec CLIENT_SPEC;
    public static final ClientConfig CLIENT;

    public static boolean EliteBossBarOnlyCombat;
    public static List<String> EliteCanHasBossBar;
    //物品
    public static double TOGEHelmetDamageCap;
    public static double TOGEStavesPercentageDamage;
    public static double TOGEStavesDamage;
    public static double LightningstoneBeamDispenserDamagePerTick;
    //Boss
    public static boolean BossBaseAttributeCanUseConfig;
    public static List<String> BossHasPercentageDamage;
    public static List<String> BossHasDamageCap;
    //无敌宇宙领主
    public static double TOGEMaxHealth;
    public static double TOGEMeleeDamage;
    public static double TOGEArmor;
    public static double TOGEMovementSpeed;
    public static double TOGEAttackKnockback;
    public static double TOGEKnockbackResistance;
    public static double TOGEAttackPercentage;
    public static double TOGEDamageCap;
    public static double TOGEAttackByPlayerMinDamage;
    public static double TOGEAttackByPlayerMultiplier;
    //无敌宇宙领主死灵法师
    public static double TOGENecromancerMaxHealth;
    public static double TOGENecromancerMeleeDamage;
    public static double TOGENecromancerArmor;
    public static double TOGENecromancerMovementSpeed;
    public static double TOGENecromancerAttackKnockback;
    public static double TOGENecromancerKnockbackResistance;
    public static double TOGENecromancerBulletDamage;
    public static double TOGENecromancerAttackPercentage;
    public static double TOGENecromancerDamageCap;
    public static double TOGENecromancerAttackByPlayerMinDamage;
    public static double TOGENecromancerAttackByPlayerMultiplier;
    //雷石东野兽
    public static double LightningstoneEastBeastMaxHealth;
    public static double LightningstoneEastBeastMeleeDamage;
    public static double LightningstoneEastBeastArmor;
    public static double LightningstoneEastBeastArmorToughness;
    public static double LightningstoneEastBeastMovementSpeed;
    public static double LightningstoneEastBeastAttackKnockback;
    public static double LightningstoneEastBeastKnockbackResistance;
    public static double LightningstoneEastBeastElectricityRingDamage;
    public static double LightningstoneEastBeastRollingEastLightningstoneDamage;
    public static double LightningstoneEastBeastAttackPercentage;
    public static double LightningstoneEastBeastDamageCap;

    static {
        final Pair<CommonConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(CommonConfig::new);
        COMMON = pair.getLeft();
        COMMON_SPEC = pair.getRight();
        final Pair<ClientConfig, ModConfigSpec> pair1 = new ModConfigSpec.Builder().configure(ClientConfig::new);
        CLIENT = pair1.getLeft();
        CLIENT_SPEC = pair1.getRight();
    }

    public static void bakeCommonConfig() {
        EliteBossBarOnlyCombat = COMMON.EliteBossBarOnlyCombat.get();
        EliteCanHasBossBar = COMMON.EliteCanHasBossBar.get();
        //物品
        TOGEHelmetDamageCap = COMMON.TOGEHelmetDamageCap.get();
        TOGEStavesDamage = COMMON.TOGEStavesDamage.get();
        TOGEStavesPercentageDamage = COMMON.TOGEStavesPercentageDamage.get();
        LightningstoneBeamDispenserDamagePerTick = COMMON.LightningstoneBeamDispenserDamagePerTick.get();
        //Boss
        BossBaseAttributeCanUseConfig = COMMON.BossBaseAttributeCanUseConfig.get();
        BossHasPercentageDamage = COMMON.BossHasPercentageDamage.get();
        BossHasDamageCap = COMMON.BossHasDamageCap.get();
        //无敌宇宙领主
        TOGEMaxHealth = COMMON.TOGEMaxHealth.get();
        TOGEMeleeDamage = COMMON.TOGEMeleeDamage.get();
        TOGEArmor = COMMON.TOGEArmor.get();
        TOGEMovementSpeed = COMMON.TOGEMovementSpeed.get();
        TOGEAttackKnockback = COMMON.TOGEAttackKnockback.get();
        TOGEKnockbackResistance = COMMON.TOGEKnockbackResistance.get();

        TOGEAttackPercentage = COMMON.TOGEAttackPercentage.get();
        TOGEDamageCap = COMMON.TOGEDamageCap.get();
        TOGEAttackByPlayerMinDamage = COMMON.TOGEAttackByPlayerMinDamage.get();
        TOGEAttackByPlayerMultiplier = COMMON.TOGEAttackByPlayerMultiplier.get();
        //无敌宇宙死灵法师
        TOGENecromancerMaxHealth = COMMON.TOGENecromancerMaxHealth.get();
        TOGENecromancerMeleeDamage = COMMON.TOGENecromancerMeleeDamage.get();
        TOGENecromancerArmor = COMMON.TOGENecromancerArmor.get();
        TOGENecromancerMovementSpeed = COMMON.TOGENecromancerMovementSpeed.get();
        TOGENecromancerAttackKnockback = COMMON.TOGENecromancerAttackKnockback.get();
        TOGENecromancerKnockbackResistance = COMMON.TOGENecromancerKnockbackResistance.get();

        TOGENecromancerBulletDamage = COMMON.TOGENecromancerBulletDamage.get();

        TOGENecromancerAttackPercentage = COMMON.TOGENecromancerAttackPercentage.get();
        TOGENecromancerDamageCap = COMMON.TOGENecromancerDamageCap.get();
        TOGENecromancerAttackByPlayerMinDamage = COMMON.TOGENecromancerAttackByPlayerMinDamage.get();
        TOGENecromancerAttackByPlayerMultiplier = COMMON.TOGENecromancerAttackByPlayerMultiplier.get();
        //雷石东野兽
        LightningstoneEastBeastMaxHealth = COMMON.LightningstoneEastBeastMaxHealth.get();
        LightningstoneEastBeastMeleeDamage = COMMON.LightningstoneEastBeastMeleeDamage.get();
        LightningstoneEastBeastArmor = COMMON.LightningstoneEastBeastArmor.get();
        LightningstoneEastBeastArmorToughness = COMMON.LightningstoneEastBeastArmorToughness.get();
        LightningstoneEastBeastMovementSpeed = COMMON.LightningstoneEastBeastMovementSpeed.get();
        LightningstoneEastBeastAttackKnockback = COMMON.LightningstoneEastBeastAttackKnockback.get();
        LightningstoneEastBeastKnockbackResistance = COMMON.LightningstoneEastBeastKnockbackResistance.get();

        LightningstoneEastBeastElectricityRingDamage = COMMON.LightningstoneEastBeastElectricityRingDamage.get();
        LightningstoneEastBeastRollingEastLightningstoneDamage = COMMON.LightningstoneEastBeastRollingEastLightningstoneDamage.get();

        LightningstoneEastBeastAttackPercentage = COMMON.LightningstoneEastBeastAttackPercentage.get();
        LightningstoneEastBeastDamageCap = COMMON.LightningstoneEastBeastDamageCap.get();

    }

    public static void bakeClientConfig() {
    }

    @SubscribeEvent
    public static void onModConfigEvent(final ModConfigEvent configEvent) {
        // Loading and Reloading both provide valid config values; Unloading does not.
        if (configEvent instanceof ModConfigEvent.Unloading) {
            return;
        }
        if (configEvent.getConfig().getSpec() == TogesConfig.COMMON_SPEC) {
            bakeCommonConfig();
        } else if (configEvent.getConfig().getSpec() == TogesConfig.CLIENT_SPEC) {
            bakeClientConfig();
        }
    }

    public static class CommonConfig {
        public final ModConfigSpec.BooleanValue EliteBossBarOnlyCombat;
        public final ModConfigSpec.ConfigValue<List<String>> EliteCanHasBossBar;
//物品
        public final ModConfigSpec.DoubleValue TOGEHelmetDamageCap;
        public final ModConfigSpec.DoubleValue TOGEStavesDamage;
        public final ModConfigSpec.DoubleValue TOGEStavesPercentageDamage;
        public final ModConfigSpec.DoubleValue LightningstoneBeamDispenserDamagePerTick;

        public final ModConfigSpec.BooleanValue BossBaseAttributeCanUseConfig;
        public final ModConfigSpec.ConfigValue<List<String>> BossHasPercentageDamage;
        public final ModConfigSpec.ConfigValue<List<String>> BossHasDamageCap;

    //无敌宇宙领主
        public final ModConfigSpec.DoubleValue TOGEMaxHealth;
        public final ModConfigSpec.DoubleValue TOGEMeleeDamage;
        public final ModConfigSpec.DoubleValue TOGEArmor;
        public final ModConfigSpec.DoubleValue TOGEMovementSpeed;
        public final ModConfigSpec.DoubleValue TOGEAttackKnockback;
        public final ModConfigSpec.DoubleValue TOGEKnockbackResistance;
        public final ModConfigSpec.DoubleValue TOGEAttackPercentage;
        public final ModConfigSpec.DoubleValue TOGEDamageCap;
        public final ModConfigSpec.DoubleValue TOGEAttackByPlayerMinDamage;
        public final ModConfigSpec.DoubleValue TOGEAttackByPlayerMultiplier;

        public final ModConfigSpec.DoubleValue TOGENecromancerMaxHealth;
        public final ModConfigSpec.DoubleValue TOGENecromancerMeleeDamage;
        public final ModConfigSpec.DoubleValue TOGENecromancerArmor;
        public final ModConfigSpec.DoubleValue TOGENecromancerMovementSpeed;
        public final ModConfigSpec.DoubleValue TOGENecromancerAttackKnockback;
        public final ModConfigSpec.DoubleValue TOGENecromancerKnockbackResistance;
        public final ModConfigSpec.DoubleValue TOGENecromancerBulletDamage;
        public final ModConfigSpec.DoubleValue TOGENecromancerAttackPercentage;
        public final ModConfigSpec.DoubleValue TOGENecromancerDamageCap;
        public final ModConfigSpec.DoubleValue TOGENecromancerAttackByPlayerMinDamage;
        public final ModConfigSpec.DoubleValue TOGENecromancerAttackByPlayerMultiplier;

        public final ModConfigSpec.DoubleValue LightningstoneEastBeastMaxHealth;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastMeleeDamage;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastArmor;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastArmorToughness;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastMovementSpeed;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastAttackKnockback;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastKnockbackResistance;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastElectricityRingDamage;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastRollingEastLightningstoneDamage;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastAttackPercentage;
        public final ModConfigSpec.DoubleValue LightningstoneEastBeastDamageCap;


        public CommonConfig(ModConfigSpec.Builder builder) {
            builder.push(" ");
            builder.pop();
            builder.push("Others");
            EliteBossBarOnlyCombat = builder.comment("Elite Boss Bar Only Combat")
                    .define("精英血条战斗开启", true);
            EliteCanHasBossBar = builder.comment("Elite Can Has Boss Bar")
                    .define("可以拥有血条的精英", Lists.newArrayList(

                    ));
            builder.pop();
            builder.push("Items");
            TOGEHelmetDamageCap = builder.comment("[TOGE Helmet] Damage Cap : 30")
                    .defineInRange("无敌宇宙领主王冠限伤", 30, 0.0, Double.MAX_VALUE);
            TOGEStavesDamage = builder.comment("[TOGE Staves] Damage : 15")
                    .defineInRange("无敌宇宙法杖伤害", 15, 0.0, Double.MAX_VALUE);
            TOGEStavesPercentageDamage = builder.comment("[TOGE Staves] Percentage Damage : 5")
                    .defineInRange("无敌宇宙法杖百分比", 5, 0.0, Double.MAX_VALUE);
            LightningstoneBeamDispenserDamagePerTick = builder.comment("[Lightningstone Beam Dispenser] Damage Per Tick : 3.25")
                    .defineInRange("雷石光束发射器每刻伤害", 3.25, 0.0, Double.MAX_VALUE);
            builder.pop();
            builder.push("Attributes");
            builder.push("Boss");

            BossBaseAttributeCanUseConfig = builder.comment("Boss Base Attribute Can Use Config")
                    .define("Boss基础属性可以被配置影响", true);
            BossHasPercentageDamage = builder.comment("Boss Has Percentage Damage")
                    .define("Boss拥有百分比伤害", Lists.newArrayList(
                            "toges:lightningstone_east_beast",
                            "toges:toge_necromancer",
                            "toges:toge"
                    ));
            BossHasDamageCap = builder.comment("Boss Has Damage Cap")
                    .define("Boss拥有限伤", Lists.newArrayList(
                            "toges:lightningstone_east_beast",
                            "toges:toge_necromancer",
                            "toges:toge"
                    ));
            //无敌宇宙领主
            builder.push("TOGE");
            TOGEMaxHealth = builder.comment("[Boss] Max Health : 1024.5")
                    .defineInRange("无敌宇宙领主最大生命值", 1024.5, 0.0, Double.MAX_VALUE);
            TOGEMeleeDamage = builder.comment("[Boss] Melee Damage :15.9")
                    .defineInRange("无敌宇宙领主近战攻击力", 15.9, 0.0, Double.MAX_VALUE);
            TOGEArmor = builder.comment("[Boss] Armor : 20.5")
                    .defineInRange("无敌宇宙领主护甲值", 20.5, 0.0, Double.MAX_VALUE);
            TOGEMovementSpeed = builder.comment("[Boss] Movement Speed : 0.25")
                    .defineInRange("无敌宇宙领主移动速度", 0.25, 0.0, Double.MAX_VALUE);
            TOGEAttackKnockback = builder.comment("[Boss] Attack Knockback : 0.6")
                    .defineInRange("无敌宇宙领主击退能力", 0.6, 0.0, Double.MAX_VALUE);
            TOGEKnockbackResistance = builder.comment("[Boss] Knockback Resistance : 1.0")
                    .defineInRange("无敌宇宙领主击退抗性", 1.0, 0.0, Double.MAX_VALUE);
            TOGEAttackPercentage = builder.comment("[Boss] Attack Percentage : 10.0")
                    .defineInRange("无敌宇宙领主攻击百分比", 10.0, 0.0, Double.MAX_VALUE);
            TOGEDamageCap = builder.comment("[Boss] Damage Cap : 50")
                    .defineInRange("无敌宇宙领主限伤", 50, 0.0, Double.MAX_VALUE);
            TOGEAttackByPlayerMinDamage = builder.comment("[Boss] By Player Min Damage : 15.0")
                    .defineInRange("无敌宇宙领主受玩家攻击最小伤害", 15.0, 0.0, Double.MAX_VALUE);
            TOGEAttackByPlayerMultiplier = builder.comment("[Boss] By Player Multiplier : 1.0")
                    .defineInRange("无敌宇宙领主受玩家攻击伤害倍率", 1.0, 0.0, Double.MAX_VALUE);
            builder.pop();
            //无敌宇宙死灵法师
            builder.push("TOGENecromancer");
            TOGENecromancerMaxHealth = builder.comment("[Boss] Max Health : 1024.5")
                    .defineInRange("无敌宇宙死灵法师最大生命值", 1024.5, 0.0, Double.MAX_VALUE);
            TOGENecromancerMeleeDamage = builder.comment("[Boss] Melee Damage : 15.9")
                    .defineInRange("无敌宇宙死灵法师近战攻击力", 15.9, 0.0, Double.MAX_VALUE);
            TOGENecromancerArmor = builder.comment("[Boss] Armor : 20.5")
                    .defineInRange("无敌宇宙死灵法师护甲值", 20.5, 0.0, Double.MAX_VALUE);
            TOGENecromancerMovementSpeed = builder.comment("[Boss] Movement Speed : 0.25")
                    .defineInRange("无敌宇宙死灵法师移动速度", 0.25, 0.0, Double.MAX_VALUE);
            TOGENecromancerAttackKnockback = builder.comment("[Boss] Attack Knockback : 0.6")
                    .defineInRange("无敌宇宙死灵法师击退能力", 0.6, 0.0, Double.MAX_VALUE);
            TOGENecromancerKnockbackResistance = builder.comment("[Boss] Knockback Resistance : 1.0")
                    .defineInRange("无敌宇宙死灵法师击退抗性", 1.0, 0.0, Double.MAX_VALUE);
            TOGENecromancerBulletDamage = builder.comment("[Boss] Bullet Damage : 15.0")
                    .defineInRange("无敌宇宙死灵法师射弹伤害", 15.0, 0.0, Double.MAX_VALUE);
            TOGENecromancerAttackPercentage = builder.comment("[Boss] Attack Percentage : 10.0")
                    .defineInRange("无敌宇宙死灵法师攻击百分比", 10.0, 0.0, Double.MAX_VALUE);
            TOGENecromancerDamageCap = builder.comment("[Boss] Damage Cap : 50")
                    .defineInRange("无敌宇宙死灵法师限伤", 50, 0.0, Double.MAX_VALUE);
            TOGENecromancerAttackByPlayerMinDamage = builder.comment("[Boss] By Player Min Damage : 15.0")
                    .defineInRange("无敌宇宙死灵法师攻击受玩家攻击最小伤害", 15.0, 0.0, Double.MAX_VALUE);
            TOGENecromancerAttackByPlayerMultiplier = builder.comment("[Boss] By Player Multiplier : 1.0")
                    .defineInRange("无敌宇宙死灵法师受玩家攻击伤害倍率", 1.0, 0.0, Double.MAX_VALUE);
            builder.pop();
            builder.push("Lightningstone East Beast");
            LightningstoneEastBeastMaxHealth = builder.comment("[Boss] Max Health : 799.0")
                    .defineInRange("雷石东野兽最大生命值", 799.0, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastMeleeDamage = builder.comment("[Boss] Melee Damage : 32.5")
                    .defineInRange("雷石东野兽近战攻击力", 32.5, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastArmor = builder.comment("[Boss] Armor : 15.6")
                    .defineInRange("雷石东野兽护甲值", 15.6, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastArmorToughness = builder.comment("[Boss] Armor Toughness : 4.3")
                    .defineInRange("雷石东野兽盔甲韧性", 4.3, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastMovementSpeed = builder.comment("[Boss] Movement Speed : 0.26")
                    .defineInRange("雷石东野兽移动速度", 0.26, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastAttackKnockback = builder.comment("[Boss] Attack Knockback : 0.6")
                    .defineInRange("雷石东野兽击退能力", 2.0, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastKnockbackResistance = builder.comment("[Boss] Knockback Resistance : 1.0")
                    .defineInRange("雷石东野兽击退抗性", 1.0, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastElectricityRingDamage = builder.comment("[Boss] Electricity Ring Damage : 21.78")
                    .defineInRange("雷石东野兽双电环攻击力", 21.78, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastRollingEastLightningstoneDamage = builder.comment("[Boss] Rolling East Lightningstone Damage : 30.0")
                    .defineInRange("雷石东野兽滚东雷石攻击力", 30.0, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastAttackPercentage = builder.comment("[Boss] Attack Percentage : 10.0")
                    .defineInRange("雷石东野兽攻击百分比", 10.0, 0.0, Double.MAX_VALUE);
            LightningstoneEastBeastDamageCap = builder.comment("[Boss] Damage Cap : 23")
                    .defineInRange("雷石东野兽限伤", 23, 0.0, Double.MAX_VALUE);
            builder.pop();
        }
    }

    public static class ClientConfig {
        public ClientConfig(ModConfigSpec.Builder builder) {
        }
    }
}
