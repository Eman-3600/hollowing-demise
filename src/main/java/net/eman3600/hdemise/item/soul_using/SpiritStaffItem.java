package net.eman3600.hdemise.item.soul_using;

import net.eman3600.hdemise.entity.FlyingSpiritEntity;
import net.eman3600.hdemise.init.entity.ModAttributes;
import net.eman3600.hdemise.util.RayHelper;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.projectile.WindChargeEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.WindChargeItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Colors;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.function.Consumer;

public class SpiritStaffItem extends Item implements SoulCostItem {

    private static final float POWER = 2.5f;
    public static final float DAMAGE = 8f;

    public SpiritStaffItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {

        ItemStack stack = user.getStackInHand(hand);

        if (canAffordSoul(user, stack)) {
            if (world instanceof ServerWorld serverWorld) {

                float damage = (float) (DAMAGE * user.getAttributeValue(ModAttributes.SPELL_POWER));

                FlyingSpiritEntity proj = new FlyingSpiritEntity(world, user, user.getEyePos());
                proj.setDamage(damage);
                ProjectileEntity.spawnWithVelocity(
                        (world2, shooter, s) -> proj,
                        serverWorld,
                        stack,
                        user,
                        0.0F,
                        POWER,
                        0.0F
                );
            }

//            Vec3d kickback = RayHelper.rayZVector(user.getYaw(), user.getPitch()).multiply(-.2d);
//            user.addVelocity(kickback);

            world.playSound(
                    user,
                    user.getX(),
                    user.getY(),
                    user.getZ(),
                    SoundEvents.ENTITY_BLAZE_SHOOT,
                    SoundCategory.NEUTRAL,
                    0.9F,
                    1F / (world.getRandom().nextFloat() * 0.4F + 0.8F)
            );
            user.incrementStat(Stats.USED.getOrCreateStat(this));
            spendSoul(user, stack);
            stack.damage(1, user, hand.getEquipmentSlot());
            if (!user.isCreative()) {
                user.getItemCooldownManager().set(stack, 12);
            }
            return ActionResult.SUCCESS;
        }


        return ActionResult.PASS;
    }

    @Override
    public int getBaseSoulCost() {
        return 80;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {
        super.appendTooltip(stack, context, displayComponent, textConsumer, type);

        textConsumer.accept(Text.translatable(getTranslationKey() + ".tooltip").withColor(Colors.LIGHT_GRAY));
        textConsumer.accept(getTooltipSoul(stack));
    }
}
