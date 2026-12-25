package net.eman3600.hdemise.init.event;

import net.eman3600.hdemise.HDemise;
import net.eman3600.hdemise.cardinal_components.SoulComponent;
import net.eman3600.hdemise.event.callback.RegenCallback;
import net.eman3600.hdemise.event.callback.SoulInUseCallback;
import net.eman3600.hdemise.event.callback.SoulRegenCallback;
import net.eman3600.hdemise.init.basics.ModItems;
import net.eman3600.hdemise.init.basics.ModTags;
import net.eman3600.hdemise.init.custom.ModSoulTypes;
import net.eman3600.hdemise.init.entity.ModAttributes;
import net.eman3600.hdemise.init.entity.ModStatusEffects;
import net.eman3600.hdemise.item.augment.AugmentItem;
import net.eman3600.hdemise.soul_type.SoulType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractWindChargeEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.collection.Pool;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

import static net.eman3600.hdemise.HDemise.LOGGER;
import static net.eman3600.hdemise.HDemise.MODID;

public class ModCallbacks {

    private static final int FROST_TOOTH_TICKS = 48;
    private static final int FROST_TOOTH_PLAYER_TICKS = 25;

    public static void registerCallbacks() {
        LOGGER.info("Registering Callbacks for " + MODID);


        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            SoulComponent sc = SoulComponent.of(newPlayer);

            if (!alive) {
                sc.onDeath();
            } else {
                sc.reloadAttributes();
                sc.updateAbilities(true);
            }

            sc.forEachAugment((stack, player) -> {
                if (stack.getItem() instanceof AugmentItem item) {
                    item.onRespawn(newPlayer, stack, alive);
                }
            });

            newPlayer.setHealth(newPlayer.getMaxHealth());
        });

        ServerPlayConnectionEvents.INIT.register((handler, server) -> {
            SoulComponent sc = SoulComponent.of(handler.getPlayer());

            sc.reloadAttributes();
            sc.setFocusing(false);
            sc.setJetting(false);
            sc.updateAbilities(true);
        });

        ServerLivingEntityEvents.AFTER_DAMAGE.register(((entity, source, baseDamageTaken, damageTaken, blocked) -> {
            if (source.isIn(DamageTypeTags.IS_PLAYER_ATTACK) && source.isDirect() && source.getAttacker() instanceof PlayerEntity player) {
                SoulComponent sc = SoulComponent.of(player);

                if (sc.hasAugment(ModItems.FROSTED_TOOTH)) {
                    int duration = entity.isPlayer() ? FROST_TOOTH_PLAYER_TICKS : FROST_TOOTH_TICKS;
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, duration, 0), player);
                    entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, duration, 1), player);

//                    if (entity.canFreeze()) {
//                        entity.setFrozenTicks(entity.getMinFreezeDamageTicks() - 1);
//                    }
                }
            }
        }));

        ServerLivingEntityEvents.ALLOW_DEATH.register(((entity, source, damageAmount) -> {
            if (entity instanceof PlayerEntity player && !source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                SoulComponent sc = SoulComponent.of(player);

                if (sc.hasAugment(ModItems.UNDYING_TALISMAN) && !sc.isAfflicted()) {
                    player.setHealth(Math.max(1f, player.getMaxHealth()/2));
                    player.clearStatusEffects();
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 800, 1));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 400, 0));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 80, 3));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 80, 1));
                    player.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 200, 3));
                    player.getEntityWorld().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS);
                    sc.setCorruption(sc.getMaxCorruption());


                    double d = entity.getX();
                    double e = entity.getY() + entity.getHeight() / 2.0F;
                    double f = entity.getZ();
                    float g = 3.0F + entity.getRandom().nextFloat() * 2.0F;
                    player.getEntityWorld().createExplosion(
                            entity,
                            null,
                            AbstractWindChargeEntity.EXPLOSION_BEHAVIOR,
                            d,
                            e,
                            f,
                            g,
                            false,
                            World.ExplosionSourceType.TRIGGER,
                            ParticleTypes.GUST_EMITTER_SMALL,
                            ParticleTypes.GUST_EMITTER_LARGE,
                            Pool.empty(),
                            SoundEvents.ENTITY_BREEZE_WIND_BURST
                    );
                    return false;
                }
            }

            return true;
        }));




        // Basic Soul in Use
        SoulInUseCallback.EVENT.register((player, sc) -> sc.isFocusing() || sc.isGhost() || sc.isJetting() || sc.isVanishing());

        // Golden Foot Drain
        SoulInUseCallback.EVENT.register((player, sc) -> player.isSprinting() && !player.isSwimming() && sc.hasAugment(ModItems.GOLDEN_FOOT) && (player.isOnGround() || sc.applyAerialMovement()));




        // Construct Regen
        SoulRegenCallback.EVENT.register((player, sc) -> sc.getSoulType() == ModSoulTypes.CONSTRUCT ?
                player.getEntityWorld().isDay() && player.getEntityWorld().isSkyVisibleAllowingSea(BlockPos.ofFloored(player.getX(), player.getEyeY(), player.getZ())) ?
                        8f : 2f : 0);

        // Essence Core Regen
        SoulRegenCallback.EVENT.register((player, sc) -> sc.hasAugment(ModItems.ESSENCE_CORE) && sc.getSoul() < SoulComponent.SOUL_PER_VESSEL ? 10f : 0f);

        // Blood Pact Regen
        SoulRegenCallback.EVENT.register((player, sc) -> sc.hasAugment(ModItems.DEMON_SCROLL) ? 5f : 0f);

        // Status Effect Soul Regen
        SoulRegenCallback.EVENT.register((player, sc) -> player.hasStatusEffect(ModStatusEffects.SOUL_REGEN) ? (player.getStatusEffect(ModStatusEffects.SOUL_REGEN).getAmplifier() + 1) * 7f : 0f);

        // Forbidden Fruit Regen
        RegenCallback.EVENT.register((player, sc) -> sc.hasAugment(ModItems.FORBIDDEN_FRUIT) ? .21f : 0);
    }
}
