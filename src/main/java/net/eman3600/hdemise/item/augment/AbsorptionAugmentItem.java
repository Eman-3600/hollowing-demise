package net.eman3600.hdemise.item.augment;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public class AbsorptionAugmentItem extends AugmentItem implements FocusAugment {

    private static final int ABSORPTION_DURATION = 100;

    public AbsorptionAugmentItem(Settings settings) {
        super(settings);
    }

    public AbsorptionAugmentItem(Settings settings, int tooltipLines) {
        super(settings, tooltipLines);
    }



//    @Override
//    public void onTopUp(PlayerEntity player, ItemStack stack) {
//        player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, -1, 3, true, true));
//    }

//    @Override
//    public void onRemove(PlayerEntity player, ItemStack stack) {
//        super.onRemove(player, stack);
//
//        player.removeStatusEffect(StatusEffects.ABSORPTION);
//    }

    @Override
    public void onFocus(PlayerEntity player, ItemStack stack, float focusPower) {
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, (int)(ABSORPTION_DURATION * focusPower), 0, true, true));
    }
}
