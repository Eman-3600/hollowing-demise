package net.eman3600.hdemise.entity;

import net.eman3600.hdemise.init.entity.ModEntities;
import net.eman3600.hdemise.init.entity.ModStatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ProjectileDeflection;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

import java.util.*;

public class FlyingSpiritEntity extends ProjectileEntity {

    private static final TrackedData<Boolean> BOUND = DataTracker.registerData(FlyingSpiritEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private Vec3d initialPos = Vec3d.ZERO;
    private float damage = 6f;
    private boolean collided = false;
    private int collisionTicks = 0;

    private List<Entity> affectedEntities = new ArrayList<>();

    private static final double MAX_DISTANCE = 128d;
    private static final int SLOWNESS_DURATION = 60;
    private static final int SLOWNESS_AMPLIFIER = 2;
    private static final double COLLISION_DRAG = .6;
    private static final int COLLISION_LIFETIME = 9;
    private static final double LENIENCY = .4;

    public FlyingSpiritEntity(EntityType<? extends FlyingSpiritEntity> entityType, World world) {
        super(entityType, world);
    }

    public FlyingSpiritEntity(World world, Entity owner, Vec3d pos) {
        this(ModEntities.FLYING_SPIRIT, world);
        this.setOwner(owner);
        this.setPosition(pos.add(0, -.375, 0));

        this.initialPos = pos;
        this.setBound(true);
    }


    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        builder.add(BOUND, false);
    }

    public boolean isBound() {
        return dataTracker.get(BOUND);
    }

    public void setBound(boolean bound) {
        dataTracker.set(BOUND, bound);
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    @Override
    public void tick() {

        super.tick();

        Vec3d velocity = this.getVelocity();
        double e = velocity.x;
        double f = velocity.y;
        double g = velocity.z;

        Vec3d vec3d = this.getEntityPos();
        double h = this.getX() + e;
        double j = this.getY() + f;
        double k = this.getZ() + g;

        BlockHitResult blockHitResult = this.getEntityWorld()
                .getCollisionsIncludingWorldBorder(
                        new RaycastContext(vec3d, vec3d.add(velocity), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, this)
                );
        this.applyCollision(blockHitResult);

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

        if (isAlive() && !getEntityWorld().isClient() && isBound() && getEntityPos().squaredDistanceTo(initialPos) >= MAX_DISTANCE * MAX_DISTANCE) {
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

            target.damage(world, world.getDamageSources().indirectMagic(this, getOwner()), this.damage);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, SLOWNESS_DURATION, SLOWNESS_AMPLIFIER), this);
            if (target.isPlayer()) {
                target.addStatusEffect(new StatusEffectInstance(ModStatusEffects.CHAINED, SLOWNESS_DURATION, 0), this);
            }
        }
    }

    protected Collection<EntityHitResult> collectPiercingCollisions(Vec3d from, Vec3d to) {
        return ProjectileUtil.collectPiercingCollisions(
                this.getEntityWorld(), this, from, to, this.getBoundingBox().expand(LENIENCY).stretch(this.getVelocity()).expand(1.0), this::canHit, false
        );
    }

    private void applyCollision(BlockHitResult blockHitResult) {
        while (this.isAlive()) {
            Vec3d vec3d = this.getEntityPos();
            ArrayList<EntityHitResult> arrayList = new ArrayList<>(this.collectPiercingCollisions(vec3d, blockHitResult.getPos()));
            arrayList.sort(Comparator.comparingDouble(entityHitResultx -> vec3d.squaredDistanceTo(entityHitResultx.getEntity().getEntityPos())));
            EntityHitResult entityHitResult = arrayList.isEmpty() ? null : arrayList.get(0);
            Vec3d vec3d2 = Objects.requireNonNullElse(entityHitResult, blockHitResult).getPos();
            this.setPosition(vec3d2);
            this.tickBlockCollision(vec3d, vec3d2);
            if (this.portalManager != null && this.portalManager.isInPortal()) {
                this.tickPortalTeleportation();
            }

            if (arrayList.isEmpty()) {
                if (this.isAlive() && blockHitResult.getType() != HitResult.Type.MISS) {
                    this.hitOrDeflect(blockHitResult);
                    this.velocityDirty = true;
                }
                break;
            } else if (this.isAlive()) {
                ProjectileDeflection projectileDeflection = this.hitOrDeflect(arrayList);
                this.velocityDirty = true;
                if (projectileDeflection == ProjectileDeflection.NONE) {
                    continue;
                }
                break;
            }
        }
    }

    private ProjectileDeflection hitOrDeflect(Collection<EntityHitResult> hitResults) {
        for (EntityHitResult entityHitResult : hitResults) {
            ProjectileDeflection projectileDeflection = this.hitOrDeflect(entityHitResult);
            if (!this.isAlive() || projectileDeflection != ProjectileDeflection.NONE) {
                return projectileDeflection;
            }
        }

        return ProjectileDeflection.NONE;
    }

    @Override
    protected void writeCustomData(WriteView view) {
        super.writeCustomData(view);

        view.putDouble("InitX", initialPos.x);
        view.putDouble("InitY", initialPos.y);
        view.putDouble("InitZ", initialPos.z);

        view.putFloat("damage", this.damage);
    }

    @Override
    protected void readCustomData(ReadView view) {
        super.readCustomData(view);

        initialPos = new Vec3d(
                view.getDouble("InitX", 0),
                view.getDouble("InitY", 0),
                view.getDouble("InitZ", 0));

        this.damage = view.getFloat("damage", 6f);
    }
}
