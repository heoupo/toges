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
public final class OtherMainConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final CommonConfig COMMON;
    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ClientConfig CLIENT;
    //物品
    public static double TOGEHelmetDamageCap;
    //Boss
    public static boolean BossBaseAttributeCanUseConfig;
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
        //物品
        TOGEHelmetDamageCap = COMMON.TOGEHelmetDamageCap.get();
        //Boss
        BossBaseAttributeCanUseConfig = COMMON.BossBaseAttributeCanUseConfig.get();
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

    }

    public static void bakeClientConfig() {
    }

    @SubscribeEvent
    public static void onModConfigEvent(final ModConfigEvent.Loading configEvent) {
        if (configEvent.getConfig().getSpec() == OtherMainConfig.COMMON_SPEC) {
            bakeCommonConfig();
        } else if (configEvent.getConfig().getSpec() == OtherMainConfig.CLIENT_SPEC) {
            bakeClientConfig();
        }
    }

    public static class CommonConfig {


//物品
        public final ForgeConfigSpec.DoubleValue TOGEHelmetDamageCap;

        public final ForgeConfigSpec.BooleanValue BossBaseAttributeCanUseConfig;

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


        public CommonConfig(ForgeConfigSpec.Builder builder) {
            builder.push(" ");
            builder.pop();
            builder.push("Others");
            builder.pop();
            builder.push("Items");
            TOGEHelmetDamageCap = builder.comment("[TOGE Helmet] Damage Cap : 30")
                    .defineInRange("无敌宇宙领主王冠限伤", 30, 0.0, Double.MAX_VALUE);
            builder.pop();
            builder.push("Attributes");
            builder.push("Boss");

            BossBaseAttributeCanUseConfig = builder.comment("Boss Base Attribute Can Use Config")
                    .define("Boss基础属性可以被配置影响", true);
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
            builder.pop();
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
            builder.pop();
            TOGENecromancerAttackByPlayerMinDamage = builder.comment("[Boss] By Player Min Damage : 15.0")
                    .defineInRange("无敌宇宙死灵法师攻击受玩家攻击最小伤害", 15.0, 0.0, Double.MAX_VALUE);
            TOGENecromancerAttackByPlayerMultiplier = builder.comment("[Boss] By Player Multiplier : 1.0")
                    .defineInRange("无敌宇宙死灵法师受玩家攻击伤害倍率", 1.0, 0.0, Double.MAX_VALUE);
            builder.pop();
        }
    }

    public static class ClientConfig {
        public ClientConfig(ForgeConfigSpec.Builder builder) {
        }
    }
}