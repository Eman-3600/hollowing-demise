package net.eman3600.hdemise.item.augment;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class FreezeAugmentItem extends AugmentItem implements PostHitAugment {

    private static final int EFFECT_TICKS = 48;
    private static final int EFFECT_TICKS_PLAYER = 25;

    public FreezeAugmentItem(Settings settings) {
        super(settings);
    }

    public FreezeAugmentItem(Settings settings, int tooltipLines) {
        super(settings, tooltipLines);
    }

    @Override
    public void postHit(PlayerEntity player, LivingEntity target, ItemStack stack) {
        int duration = target.isPlayer() ? EFFECT_TICKS_PLAYER : EFFECT_TICKS;
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, duration, 0), player);
        target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, duration, 1), player);
    }
}
