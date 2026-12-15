package com.rinko1231.peyroscythe.init;

import com.rinko1231.peyroscythe.PeyroScythe;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * 死烟/深渊的“处决”伤害。
 * <p>
 * 使用独立的伤害类型（数据包注册），标签包含 bypasses_armor / bypasses_invulnerability /
 * bypasses_cooldown / bypasses_effects / bypasses_resistance / bypasses_enchantments，
 * 因此不会被护甲、抗性、保护附魔、盾牌、无敌帧削减，也不会被不死图腾救回，
 * 同时不会对装备造成耐久损耗。
 * <p>
 * 死亡信息沿用 {@code peyroscythe.death_smoke} 的文本。
 */
public final class PeyroDamageTypes {

    public static final ResourceKey<DamageType> DEATH_SMOKE_EXECUTE =
            ResourceKey.create(Registries.DAMAGE_TYPE, PeyroScythe.id("death_smoke_execute"));

    //足够大
    public static final float EXECUTE_DAMAGE = 1.0E9F;

    private PeyroDamageTypes() {
    }

    public static DamageSource deathSmokeExecute(Level level, @Nullable Entity direct, @Nullable Entity causing) {
        Holder<DamageType> holder = level.registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolder(DEATH_SMOKE_EXECUTE)
                .map(h -> (Holder<DamageType>) h)
                .orElseGet(() -> level.damageSources().genericKill().typeHolder());
        return new ExecutionDamageSource(holder, direct, causing);
    }

    public static void execute(LivingEntity target, @Nullable Entity direct, @Nullable Entity causing) {
        target.hurt(deathSmokeExecute(target.level(), direct, causing), EXECUTE_DAMAGE);
    }

    public static boolean isExecute(DamageSource source) {
        return source.typeHolder().is(DEATH_SMOKE_EXECUTE);
    }

    public static final class ExecutionDamageSource extends DamageSource {

        private ExecutionDamageSource(Holder<DamageType> type, @Nullable Entity direct, @Nullable Entity causing) {
            super(type, direct, causing);
        }

        @Override
        public Component getLocalizedDeathMessage(LivingEntity victim) {
            String key = "death.attack." + this.type().msgId();
            Component killer = this.getEntity() == null ? victim.getDisplayName() : this.getEntity().getDisplayName();
            return Component.translatable(key, victim.getDisplayName(), killer);
        }
    }
}
