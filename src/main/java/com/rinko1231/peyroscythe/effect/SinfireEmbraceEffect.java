package com.rinko1231.peyroscythe.effect;

import com.rinko1231.peyroscythe.config.PeyroScytheConfig;
import com.rinko1231.peyroscythe.init.MobEffectRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.effect.MagicMobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class SinfireEmbraceEffect extends MagicMobEffect {
    private static final UUID ARMOR_DEBUFF_UUID = UUID.fromString("e1f8e44e-15e8-4cf7-9fd8-2d3f18b5c999");
    private static final UUID FIRE_POWER_UUID = UUID.fromString("8a7e1f32-3f2a-4f21-b58b-4f7e6e8d23f9");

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
        return entity.getMobType() != MobType.UNDEAD;
    }


    public static boolean apply(LivingEntity entity, int durationTicks, int amplifier) {
        if (!canHave(entity)) {
            return false;
        }
        entity.clearFire();
        entity.addEffect(new MobEffectInstance(
                MobEffectRegistry.SINFIRE_EMBRACE.get(),
                Math.max(1, durationTicks),
                Math.max(0, amplifier),
                false,
                false,
                true
        ));
        return true;
    }

    @Override
    public void addAttributeModifiers(@NotNull LivingEntity entity, @NotNull AttributeMap attributeMap, int amplifier) {
        super.addAttributeModifiers(entity, attributeMap, amplifier);
        // 护甲降低
        if (entity.getAttribute(Attributes.ARMOR) != null
                && entity.getAttribute(Attributes.ARMOR).getModifier(ARMOR_DEBUFF_UUID) == null) {
            Objects.requireNonNull(entity.getAttribute(Attributes.ARMOR)).addTransientModifier(
                    new AttributeModifier(ARMOR_DEBUFF_UUID,
                            "sinfire_embrace_armor_debuff",
                            PeyroScytheConfig.sinfireEmbraceEffectArmorLossRatio.get(),
                            AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
        // 没有火焰法强的生物不会获得这个加成
        double fireBonus = PeyroScytheConfig.sinfireEmbraceEffectFirePowerBoostBasicRatio.get()
                + PeyroScytheConfig.sinfireEmbraceEffectFirePowerBoostRatioGrowthPerLevel.get() * amplifier;
        if (entity.getAttribute(AttributeRegistry.FIRE_SPELL_POWER.get()) != null
                && entity.getAttribute(AttributeRegistry.FIRE_SPELL_POWER.get()).getModifier(FIRE_POWER_UUID) == null) {
            Objects.requireNonNull(entity.getAttribute(AttributeRegistry.FIRE_SPELL_POWER.get())).addTransientModifier(
                    new AttributeModifier(FIRE_POWER_UUID, "sinfire_embrace_fire_power_bonus",
                            fireBonus, AttributeModifier.Operation.MULTIPLY_BASE));
        }
    }

    @Override
    public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        Level level = entity.level();
        if (level.isClientSide) {
            return;
        }
        // 火焰免疫 / 亡灵：移除业火
        if (!canHave(entity)) {
            entity.removeEffect(this);
            return;
        }
        // 冻结刻满：业火熄灭
        if (entity.isFullyFrozen()) {
            entity.removeEffect(this);
            return;
        }
        // 业火期间不允许原版火继续存在
        if (entity.isOnFire()) {
            entity.clearFire();
        }
        // 持续回血
        entity.heal(1.0F + entity.getMaxHealth() * (PeyroScytheConfig.sinfireEmbraceHealBasicRatio.get().floatValue()
                + PeyroScytheConfig.sinfireEmbraceHealRatioGrowthPerLevel.get().floatValue() * amplifier));
    }

    @Override
    public List<ItemStack> getCurativeItems() {
        // 业火无法被牛奶净化
        return Collections.emptyList();
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 20 == 0;//每秒才检查，避免回太多
    }

    @Override
    public void removeAttributeModifiers(@NotNull LivingEntity entity, @NotNull AttributeMap attributes, int amplifier) {
        super.removeAttributeModifiers(entity, attributes, amplifier);
        if (entity.getAttribute(Attributes.ARMOR) != null) {
            Objects.requireNonNull(entity.getAttribute(Attributes.ARMOR)).removeModifier(ARMOR_DEBUFF_UUID);
        }
        if (entity.getAttribute(AttributeRegistry.FIRE_SPELL_POWER.get()) != null) {
            Objects.requireNonNull(entity.getAttribute(AttributeRegistry.FIRE_SPELL_POWER.get())).removeModifier(FIRE_POWER_UUID);
        }
    }
}
