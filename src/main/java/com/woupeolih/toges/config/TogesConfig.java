package com.woupeolih.toges.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import com.google.common.collect.Lists;
import com.woupeolih.toges.Toges;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.apache.commons.lang3.tuple.Pair;

import java.io.File;
import java.util.List;

@Mod.EventBusSubscriber(modid = Toges.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TogesConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final CommonConfig COMMON;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ClientConfig CLIENT;

    public static boolean EliteBossBarOnlyCombat;
    public static List<String> EliteCanHasBossBar;
    //物品
    public static double TOGEHelmetDamageCap;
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
    public static double TOGENecromancerAttackPercentage;
    public static double TOGENecromancerDamageCap;
    public static double TOGENecromancerAttackByPlayerMinDamage;
    public static double TOGENecromancerAttackByPlayerMultiplier;
    //雷石东野兽
    public static double LightingstoneEastBeastMaxHealth;
    public static double LightingstoneEastBeastMeleeDamage;
    public static double LightingstoneEastBeastArmor;
    public static double LightingstoneEastBeastArmorToughness;
    public static double LightingstoneEastBeastMovementSpeed;
    public static double LightingstoneEastBeastAttackKnockback;
    public static double LightingstoneEastBeastKnockbackResistance;
    public static double LightingstoneEastBeastElectricityRingDamage;
    public static double LightingstoneEastBeastRollingEastLightingstoneDamage;
    public static double LightingstoneEastBeastAttackPercentage;
    public static double LightingstoneEastBeastDamageCap;

    static {
        final Pair<CommonConfig, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(CommonConfig::new);
        COMMON = pair.getLeft();
        COMMON_SPEC = pair.getRight();
        final Pair<ClientConfig, ForgeConfigSpec> pair1 = new ForgeConfigSpec.Builder().configure(ClientConfig::new);
        CLIENT = pair1.getLeft();
        CLIENT_SPEC = pair1.getRight();
    }

    public static void loadConfig(ForgeConfigSpec config, String path) {
        final CommentedFileConfig file = CommentedFileConfig.builder(new File(path)).sync().autosave()
                .writingMode(WritingMode.REPLACE).build();
        file.load();
        config.setConfig(file);
    }

    public static void bakeCommonConfig() {
        EliteBossBarOnlyCombat = COMMON.EliteBossBarOnlyCombat.get();
        EliteCanHasBossBar = COMMON.EliteCanHasBossBar.get();
        //物品
        TOGEHelmetDamageCap = COMMON.TOGEHelmetDamageCap.get();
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

        TOGENecromancerAttackPercentage = COMMON.TOGENecromancerAttackPercentage.get();
        TOGENecromancerDamageCap = COMMON.TOGENecromancerDamageCap.get();
        TOGENecromancerAttackByPlayerMinDamage = COMMON.TOGENecromancerAttackByPlayerMinDamage.get();
        TOGENecromancerAttackByPlayerMultiplier = COMMON.TOGENecromancerAttackByPlayerMultiplier.get();
        //雷石东野兽
        LightingstoneEastBeastMaxHealth = COMMON.LightingstoneEastBeastMaxHealth.get();
        LightingstoneEastBeastMeleeDamage = COMMON.LightingstoneEastBeastMeleeDamage.get();
        LightingstoneEastBeastArmor = COMMON.LightingstoneEastBeastArmor.get();
        LightingstoneEastBeastArmorToughness = COMMON.LightingstoneEastBeastArmorToughness.get();
        LightingstoneEastBeastMovementSpeed = COMMON.LightingstoneEastBeastMovementSpeed.get();
        LightingstoneEastBeastAttackKnockback = COMMON.LightingstoneEastBeastAttackKnockback.get();
        LightingstoneEastBeastKnockbackResistance = COMMON.LightingstoneEastBeastKnockbackResistance.get();

        LightingstoneEastBeastElectricityRingDamage = COMMON.LightingstoneEastBeastElectricityRingDamage.get();
        LightingstoneEastBeastRollingEastLightingstoneDamage = COMMON.LightingstoneEastBeastRollingEastLightingstoneDamage.get();

        LightingstoneEastBeastAttackPercentage = COMMON.LightingstoneEastBeastAttackPercentage.get();
        LightingstoneEastBeastDamageCap = COMMON.LightingstoneEastBeastDamageCap.get();

    }

    public static void bakeClientConfig() {
    }

    @SubscribeEvent
    public static void onModConfigEvent(final ModConfigEvent.Loading configEvent) {
        if (configEvent.getConfig().getSpec() == TogesConfig.COMMON_SPEC) {
            bakeCommonConfig();
        } else if (configEvent.getConfig().getSpec() == TogesConfig.CLIENT_SPEC) {
            bakeClientConfig();
        }
    }

    public static class CommonConfig {
        public final ForgeConfigSpec.BooleanValue EliteBossBarOnlyCombat;
        public final ForgeConfigSpec.ConfigValue<List<String>> EliteCanHasBossBar;
//物品
        public final ForgeConfigSpec.DoubleValue TOGEHelmetDamageCap;

        public final ForgeConfigSpec.BooleanValue BossBaseAttributeCanUseConfig;
        public final ForgeConfigSpec.ConfigValue<List<String>> BossHasPercentageDamage;
        public final ForgeConfigSpec.ConfigValue<List<String>> BossHasDamageCap;

    //无敌宇宙领主
        public final ForgeConfigSpec.DoubleValue TOGEMaxHealth;
        public final ForgeConfigSpec.DoubleValue TOGEMeleeDamage;
        public final ForgeConfigSpec.DoubleValue TOGEArmor;
        public final ForgeConfigSpec.DoubleValue TOGEMovementSpeed;
        public final ForgeConfigSpec.DoubleValue TOGEAttackKnockback;
        public final ForgeConfigSpec.DoubleValue TOGEKnockbackResistance;
        public final ForgeConfigSpec.DoubleValue TOGEAttackPercentage;
        public final ForgeConfigSpec.DoubleValue TOGEDamageCap;
        public final ForgeConfigSpec.DoubleValue TOGEAttackByPlayerMinDamage;
        public final ForgeConfigSpec.DoubleValue TOGEAttackByPlayerMultiplier;

        public final ForgeConfigSpec.DoubleValue TOGENecromancerMaxHealth;
        public final ForgeConfigSpec.DoubleValue TOGENecromancerMeleeDamage;
        public final ForgeConfigSpec.DoubleValue TOGENecromancerArmor;
        public final ForgeConfigSpec.DoubleValue TOGENecromancerMovementSpeed;
        public final ForgeConfigSpec.DoubleValue TOGENecromancerAttackKnockback;
        public final ForgeConfigSpec.DoubleValue TOGENecromancerKnockbackResistance;
        public final ForgeConfigSpec.DoubleValue TOGENecromancerAttackPercentage;
        public final ForgeConfigSpec.DoubleValue TOGENecromancerDamageCap;
        public final ForgeConfigSpec.DoubleValue TOGENecromancerAttackByPlayerMinDamage;
        public final ForgeConfigSpec.DoubleValue TOGENecromancerAttackByPlayerMultiplier;

        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastMaxHealth;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastMeleeDamage;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastArmor;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastArmorToughness;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastMovementSpeed;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastAttackKnockback;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastKnockbackResistance;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastElectricityRingDamage;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastRollingEastLightingstoneDamage;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastAttackPercentage;
        public final ForgeConfigSpec.DoubleValue LightingstoneEastBeastDamageCap;


        public CommonConfig(ForgeConfigSpec.Builder builder) {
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
            builder.pop();
            builder.push("Attributes");
            builder.push("Boss");

            BossBaseAttributeCanUseConfig = builder.comment("Boss Base Attribute Can Use Config")
                    .define("Boss基础属性可以被配置影响", true);
            BossHasPercentageDamage = builder.comment("Boss Has Percentage Damage")
                    .define("Boss拥有百分比伤害", Lists.newArrayList(
                            "toges:lightingstone_east_beast",
                            "toges:toge_necromancer",
                            "toges:toge"
                    ));
            BossHasDamageCap = builder.comment("Boss Has Damage Cap")
                    .define("Boss拥有限伤", Lists.newArrayList(
                            "toges:lightingstone_east_beast",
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
            TOGENecromancerAttackPercentage = builder.comment("[Boss] Attack Percentage : 10.0")
                    .defineInRange("无敌宇宙死灵法师攻击百分比", 10.0, 0.0, Double.MAX_VALUE);
            TOGENecromancerDamageCap = builder.comment("[Boss] Damage Cap : 50")
                    .defineInRange("无敌宇宙死灵法师限伤", 50, 0.0, Double.MAX_VALUE);
            TOGENecromancerAttackByPlayerMinDamage = builder.comment("[Boss] By Player Min Damage : 15.0")
                    .defineInRange("无敌宇宙死灵法师攻击受玩家攻击最小伤害", 15.0, 0.0, Double.MAX_VALUE);
            TOGENecromancerAttackByPlayerMultiplier = builder.comment("[Boss] By Player Multiplier : 1.0")
                    .defineInRange("无敌宇宙死灵法师受玩家攻击伤害倍率", 1.0, 0.0, Double.MAX_VALUE);
            builder.pop();
            builder.push("Lightingstone East Beast");
            LightingstoneEastBeastMaxHealth = builder.comment("[Boss] Max Health : 799.0")
                    .defineInRange("雷石东野兽最大生命值", 799.0, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastMeleeDamage = builder.comment("[Boss] Melee Damage : 32.5")
                    .defineInRange("雷石东野兽近战攻击力", 32.5, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastArmor = builder.comment("[Boss] Armor : 15.6")
                    .defineInRange("雷石东野兽护甲值", 15.6, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastArmorToughness = builder.comment("[Boss] Armor Toughness : 4.3")
                    .defineInRange("雷石东野兽盔甲韧性", 4.3, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastMovementSpeed = builder.comment("[Boss] Movement Speed : 0.26")
                    .defineInRange("雷石东野兽移动速度", 0.26, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastAttackKnockback = builder.comment("[Boss] Attack Knockback : 0.6")
                    .defineInRange("雷石东野兽击退能力", 2.0, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastKnockbackResistance = builder.comment("[Boss] Knockback Resistance : 1.0")
                    .defineInRange("雷石东野兽击退抗性", 1.0, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastElectricityRingDamage = builder.comment("[Boss] Electricity Ring Damage : 21.78")
                    .defineInRange("雷石东野兽双电环攻击力", 21.78, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastRollingEastLightingstoneDamage = builder.comment("[Boss] Rolling East Lightingstone Damage : 30.0")
                    .defineInRange("雷石东野兽滚东雷石攻击力", 30.0, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastAttackPercentage = builder.comment("[Boss] Attack Percentage : 10.0")
                    .defineInRange("雷石东野兽攻击百分比", 10.0, 0.0, Double.MAX_VALUE);
            LightingstoneEastBeastDamageCap = builder.comment("[Boss] Damage Cap : 23")
                    .defineInRange("雷石东野兽限伤", 23, 0.0, Double.MAX_VALUE);
            builder.pop();
        }
    }

    public static class ClientConfig {
        public ClientConfig(ForgeConfigSpec.Builder builder) {
        }
    }
}