package net.eman3600.hdemise.entity;

import net.eman3600.hdemise.datagen.ModDamageTypeProvider;
import net.eman3600.hdemise.init.entity.ModDamageTypes;
import net.eman3600.hdemise.init.entity.ModEntities;
import net.eman3600.hdemise.init.entity.ModStatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

import java.util.*;

public class FlyingSpiritEntity extends ProjectileEntity {

    private float damage = 6f;
    private boolean collided = false;
    private int collisionTicks = 0;

    private final List<Entity> affectedEntities = new ArrayList<>();

    private static final int DAZED_DURATION = 70;
    private static final double COLLISION_DRAG = .5;
    private static final int COLLISION_LIFETIME = 9;
    private static final double LENIENCY = .05;

    public FlyingSpiritEntity(EntityType<? extends FlyingSpiritEntity> entityType, World world) {
        super(entityType, world);
    }

    public FlyingSpiritEntity(World world, Entity owner, Vec3d pos) {
        this(ModEntities.FLYING_SPIRIT, world);
        this.setOwner(owner);
        this.setPosition(pos.add(0, -.375, 0));
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {

    }

    @Override
    public void tick() {

        super.tick();

        Vec3d velocity = this.getVelocity();
        double e = velocity.x;
        double f = velocity.y;
        double g = velocity.z;

        double h = this.getX() + e;
        double j = this.getY() + f;
        double k = this.getZ() + g;

        calculateCollisions(getBoundingBox().expand(LENIENCY), velocity);

        HitResult hitResult = ProjectileUtil.getCollision(this, this::canHit);
        if (hitResult.getType() != HitResult.Type.MISS && isAlive()) {
            onCollision(hitResult);
        }

        this.setPosition(h, j, k);
        this.updateRotation();
        this.tickBlockCollision();

        if (collided) {
            this.setVelocity(velocity.multiply(COLLISION_DRAG));
            if (!getEntityWorld().isClient()) {
                collisionTicks++;
                if (collisionTicks >= COLLISION_LIFETIME) {
                    this.playSound(SoundEvents.BLOCK_FIRE_EXTINGUISH, 2.0f, 1.2f / (this.random.nextFloat() * 0.2f + 0.9f));
                    this.discard();
                }
            }
        }

        if (getEntityWorld().isClient()) {
            Random random = this.getRandom();
            for (int i = 0; i < (collided ? 8 : 4); i++) {
                double x2 = random.nextDouble() - .5 + this.getX();
                double y2 = random.nextDouble() + this.getY();
                double z2 = random.nextDouble() - .5 + this.getZ();
                this.getEntityWorld().addParticleClient(ParticleTypes.SOUL_FIRE_FLAME, x2, y2, z2, 0, 0, 0);
                this.getEntityWorld().addParticleClient(ParticleTypes.SMOKE, x2, y2, z2, 0, 0, 0);
            }
        }

        if (isAlive() && !getEntityWorld().isClient() && (!this.getEntityWorld().isChunkLoaded(this.getBlockPos()) || (this.getOwner() != null && this.getOwner().isRemoved()))) {
            discard();
        }
    }

    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        super.onBlockHit(blockHitResult);

        collided = true;
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);

        Entity entity = entityHitResult.getEntity();

        if (entity != getOwner() && !affectedEntities.contains(entity) && entity instanceof LivingEntity target && getEntityWorld() instanceof ServerWorld world) {
            affectedEntities.add(entity);

            target.damage(world, ModDamageTypeProvider.create(world, ModDamageTypes.SPIRIT, this, getOwner()), this.damage);
            target.addStatusEffect(new StatusEffectInstance(ModStatusEffects.DAZED, DAZED_DURATION, 0, false, false, true), this);
            if (getOwner() instanceof LivingEntity owner) {
                owner.onAttacking(target);
            }
        }
    }

    private void calculateCollisions(Box hitbox, Vec3d velocity) {
        Vec3d step = velocity.multiply(.25);

        ArrayList<Entity> collidedEntities = new ArrayList<>();

        for (int i = 1; i <= 4; i++) {
            quarterTickCollision(hitbox.offset(step.multiply(i)), collidedEntities);
        }
    }

    private void quarterTickCollision(Box box, List<Entity> entities) {
        for (Entity entity : getEntityWorld().getEntitiesByClass(Entity.class, box, e -> e != this && !entities.contains(e))) {
            onEntityHit(new EntityHitResult(entity));
            entities.add(entity);
        }
    }

    @Override
    protected void writeCustomData(WriteView view) {
        super.writeCustomData(view);

        view.putFloat("damage", this.damage);
    }

    @Override
    protected void readCustomData(ReadView view) {
        super.readCustomData(view);

        this.damage = view.getFloat("damage", 6f);
    }

    public static <T extends ProjectileEntity> T spawnWithGlobalVelocity(
            ProjectileEntity.ProjectileCreator<T> creator, ServerWorld world, ItemStack projectileStack, LivingEntity shooter, float roll, float power, float divergence
    ) {
        return spawn(
                creator.create(world, shooter, projectileStack),
                world,
                projectileStack,
                entity -> setGlobalVelocity(entity, shooter.getPitch(), shooter.getYaw(), roll, power, divergence)
        );
    }

    public static <T extends ProjectileEntity> void setGlobalVelocity(T projectile, float pitch, float yaw, float roll, float speed, float divergence) {
        float f = -MathHelper.sin(yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(pitch * (float) (Math.PI / 180.0));
        float g = -MathHelper.sin((pitch + roll) * (float) (Math.PI / 180.0));
        float h = MathHelper.cos(yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(pitch * (float) (Math.PI / 180.0));
        projectile.setVelocity(f, g, h, speed, divergence);
    }
}
