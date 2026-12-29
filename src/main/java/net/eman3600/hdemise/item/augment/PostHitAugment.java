package net.eman3600.hdemise.item.augment;

import net.eman3600.hdemise.networking.s2c.SoulEventPayload;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

public interface PostHitAugment {
    void postHit(PlayerEntity player, LivingEntity target, ItemStack stack);
}
