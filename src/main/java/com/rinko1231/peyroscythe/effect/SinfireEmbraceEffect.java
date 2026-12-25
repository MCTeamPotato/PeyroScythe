package com.rinko1231.peyroscythe.effect;

import com.rinko1231.peyroscythe.PeyroScythe;
import com.rinko1231.peyroscythe.config.PeyroScytheConfig;
import com.rinko1231.peyroscythe.init.MobEffectRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.effect.MagicMobEffect;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.EffectCure;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class SinfireEmbraceEffect extends MagicMobEffect {

    public SinfireEmbraceEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF4500); // 橙红色
    }

    /**
     * 是否允许拥有业火：
     * - 火焰免疫生物不允许；
     * - 亡灵不允许（业火燃烧生命力，且亡灵治疗反转）；
     * - 其他生物（包括普通狐狸）允许。
     */
    public static boolean canHave(LivingEntity entity) {
        if (entity.isRemoved() || !entity.isAlive()) {
            return false;
        }
        if (entity.fireImmune()) {
            return false;
        }
        return !entity.getType().is(EntityTypeTags.UNDEAD);
    }

    public static boolean apply(LivingEntity entity, int durationTicks, int amplifier) {
        if (!canHave(entity)) {
            return false;
        }
        entity.clearFire();
        entity.addEffect(new MobEffectInstance(
                MobEffectRegistry.SINFIRE_EMBRACE,
                Math.max(1, durationTicks),
                Math.max(0, amplifier),
                false,
                false,
                true
        ));
        return true;
    }

    @Override
    public void fillEffectCures(Set<EffectCure> cures, MobEffectInstance effectInstance) {
        // 业火无法被牛奶等净化：不往 cures 里加任何东西
    }

    @Override
    public boolean applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        Level level = entity.level();
        if (level.isClientSide) {
            return true;
        }
        // 火焰免疫 / 亡灵：移除业火
        if (!canHave(entity)) {
            entity.removeEffect(MobEffectRegistry.SINFIRE_EMBRACE);
            return false;
        }
        // 冻结刻满：业火熄灭
        if (entity.isFullyFrozen()) {
            entity.removeEffect(MobEffectRegistry.SINFIRE_EMBRACE);
            return false;
        }
        // 业火期间不允许原版火继续存在
        if (entity.isOnFire()) {
            entity.clearFire();
        }
        // 持续回血
        entity.heal(1.0F + entity.getMaxHealth() * (PeyroScytheConfig.sinfireEmbraceHealBasicRatio.get().floatValue()
                + PeyroScytheConfig.sinfireEmbraceHealRatioGrowthPerLevel.get().floatValue() * amplifier));
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {

        return duration % 20 == 0;//每秒才检查，避免回太多
    }

    @Override
    public void addAttributeModifiers(@NotNull AttributeMap attributeMap, int amplifier) {
        // 先调用父类逻辑，避免跳过默认处理
        super.addAttributeModifiers(attributeMap, amplifier);

        // 护甲降低
        AttributeInstance armor = attributeMap.getInstance(Attributes.ARMOR);
        if (armor != null && armor.getModifier(PeyroScythe.id("sinfire_embrace_armor_debuff")) == null) {
            armor.addTransientModifier(new AttributeModifier(
                    PeyroScythe.id("sinfire_embrace_armor_debuff"),
                    PeyroScytheConfig.sinfireEmbraceEffectArmorLossRatio.get(),
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        // 火焰法术强度加成（没有该属性的生物不会获得）
        double fireBonus = PeyroScytheConfig.sinfireEmbraceEffectFirePowerBoostBasicRatio.get()
                + PeyroScytheConfig.sinfireEmbraceEffectFirePowerBoostRatioGrowthPerLevel.get() * amplifier;
        AttributeInstance firePower = attributeMap.getInstance(AttributeRegistry.FIRE_SPELL_POWER);
        if (firePower != null && firePower.getModifier(PeyroScythe.id("sinfire_embrace_fire_power_bonus")) == null) {
            firePower.addTransientModifier(new AttributeModifier(
                    PeyroScythe.id("sinfire_embrace_fire_power_bonus"),
                    fireBonus,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        }
    }

    @Override
    public void removeAttributeModifiers(@NotNull AttributeMap attributeMap) {
        super.removeAttributeModifiers(attributeMap);

        AttributeInstance armor = attributeMap.getInstance(Attributes.ARMOR);
        if (armor != null) {
            armor.removeModifier(PeyroScythe.id("sinfire_embrace_armor_debuff"));
        }
        AttributeInstance firePower = attributeMap.getInstance(AttributeRegistry.FIRE_SPELL_POWER);
        if (firePower != null) {
            firePower.removeModifier(PeyroScythe.id("sinfire_embrace_fire_power_bonus"));
        }
    }
}
