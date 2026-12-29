package net.eman3600.hdemise.mixin;

import net.eman3600.hdemise.init.entity.ModDamageTypes;
import net.minecraft.entity.damage.DamageEffects;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.registry.Registerable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DamageTypes.class)
public interface DamageTypesMixin {
    @Inject(method = "bootstrap", at = @At("HEAD"))
    private static void hdemise$bootstrap(Registerable<DamageType> damageTypeRegisterable, CallbackInfo ci) {
        //damageTypeRegisterable.register(ModDamageTypes.SPIRIT, new DamageType("hdemise.spirit", .1f, DamageEffects.BURNING));
    }
}
