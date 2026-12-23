package net.eman3600.hdemise.init.entity;

import net.eman3600.hdemise.HDemise;
import net.eman3600.hdemise.mob_effects.ModStatusEffect;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;

import static net.eman3600.hdemise.HDemise.MODID;

public class ModStatusEffects {

    public static final RegistryEntry<StatusEffect> RAGE = register("rage", new ModStatusEffect(StatusEffectCategory.BENEFICIAL, 0xf79080)
            .addAttributeModifier(EntityAttributes.ATTACK_DAMAGE, Identifier.of(MODID, "effect.rage"), 3, EntityAttributeModifier.Operation.ADD_VALUE)
            .addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, Identifier.of(MODID, "effect.rage"), .4, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(EntityAttributes.ATTACK_SPEED, Identifier.of(MODID, "effect.rage"), .25, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(EntityAttributes.ATTACK_KNOCKBACK, Identifier.of(MODID, "effect.rage"), -.5, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));

    public static final RegistryEntry<StatusEffect> LIGHTFOOT = register("lightfoot", new ModStatusEffect(StatusEffectCategory.BENEFICIAL, 0xfdf55f)
            .addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, Identifier.of(MODID, "effect.lightfoot"), .3, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));

    public static final RegistryEntry<StatusEffect> DEMON_STRENGTH = register("demon_strength", new ModStatusEffect(StatusEffectCategory.BENEFICIAL, 0xd25e7f)
            .addAttributeModifier(EntityAttributes.ATTACK_DAMAGE, Identifier.of(MODID, "effect.demon_strength"), .1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE)
            .addAttributeModifier(ModAttributes.SPELL_POWER, Identifier.of(MODID, "effect.demon_strength"), .1, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE));

    public static final RegistryEntry<StatusEffect> TOTEM_POWER = register("totem_power", new ModStatusEffect(StatusEffectCategory.BENEFICIAL, 0x9006ff)
            .addAttributeModifier(EntityAttributes.MAX_HEALTH, Identifier.of(MODID, "effect.totem_power"), 2, EntityAttributeModifier.Operation.ADD_VALUE)
            .addAttributeModifier(ModAttributes.MAX_SOUL, Identifier.of(MODID, "effect.totem_power"), 1, EntityAttributeModifier.Operation.ADD_VALUE));

    public static final RegistryEntry<StatusEffect> CHAINED = register("chained", new ModStatusEffect(StatusEffectCategory.HARMFUL, 0x495065));
    public static final RegistryEntry<StatusEffect> DAZED = register("dazed", new ModStatusEffect(StatusEffectCategory.HARMFUL, 0x908500)
            .addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, Identifier.of(MODID, "effect.dazed"), -.5d, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(EntityAttributes.JUMP_STRENGTH, Identifier.of(MODID, "effect.dazed"), -.5d, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    public static final RegistryEntry<StatusEffect> SOUL_REGEN = register("soul_regen", new ModStatusEffect(StatusEffectCategory.BENEFICIAL, 0x4b7d7d)
            .addAttributeModifier(EntityAttributes.ATTACK_DAMAGE, Identifier.of(MODID, "effect.soul_regen"), -2, EntityAttributeModifier.Operation.ADD_VALUE));
    public static final RegistryEntry<StatusEffect> SOUL_POWER = register("soul_power", new ModStatusEffect(StatusEffectCategory.BENEFICIAL, 0x60f5fa)
            .addAttributeModifier(ModAttributes.FOCUS_POWER, Identifier.of(MODID, "effect.soul_power"), 2, EntityAttributeModifier.Operation.ADD_VALUE));
    public static final RegistryEntry<StatusEffect> SHIELD = register("shield", new ModStatusEffect(StatusEffectCategory.BENEFICIAL, 0x5d9dfd));

    public static final RegistryEntry<StatusEffect> NATURES_WRATH = register("natures_wrath", new ModStatusEffect(StatusEffectCategory.BENEFICIAL, 0xec7214)
            .addAttributeModifier(EntityAttributes.MOVEMENT_SPEED, Identifier.of(MODID, "effect.natures_wrath"), .2, EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE)
            .addAttributeModifier(EntityAttributes.ATTACK_DAMAGE, Identifier.of(MODID, "effect.natures_wrath"), 2, EntityAttributeModifier.Operation.ADD_VALUE)
            .addAttributeModifier(EntityAttributes.ATTACK_SPEED, Identifier.of(MODID, "effect.natures_wrath"), .15, EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));


    private static RegistryEntry<StatusEffect> register(String id, StatusEffect statusEffect) {
        return Registry.registerReference(Registries.STATUS_EFFECT, Identifier.of(MODID, id), statusEffect);
    }

    public static void registerAll() {
        HDemise.LOGGER.info("Registering status effects for " + MODID);
    }
}
