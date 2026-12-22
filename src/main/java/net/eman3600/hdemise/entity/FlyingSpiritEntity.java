package net.eman3600.hdemise.entity;

import net.eman3600.hdemise.init.entity.ModDamageTypes;
import net.eman3600.hdemise.init.entity.ModEntities;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageSources;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.ProjectileEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

public class FlyingSpiritEntity extends ProjectileEntity {

    private static final TrackedData<Boolean> BOUND = DataTracker.registerData(FlyingSpiritEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    private Vec3d initialPos = Vec3d.ZERO;
    private float damage = 6f;
    private boolean collided = false;

    private List<Entity> affectedEntities = new ArrayList<>();

    private static final double MAX_DISTANCE = 128d;
    private static final int SLOWNESS_DURATION = 60;
    private static final int SLOWNESS_AMPLIFIER = 2;
    private static final double FLAME_MULTIPLIER = .4;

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

        this.updateRotation();
        super.tick();
        if (collided && !getEntityWorld().isClient()) {
            discard();
        }

        Vec3d vel = this.getVelocity();
        double e = vel.x;
        double f = vel.y;
        double g = vel.z;

        HitResult hitResult = ProjectileUtil.getCollision(this, this::canHit);

        this.setPosition(getEntityPos().add(vel));

        if (hitResult.getType() != HitResult.Type.MISS && this.isAlive()) {
            this.hitOrDeflect(hitResult);
        }

        this.tickBlockCollision();

        if (getEntityWorld().isClient()) {
            for (int i = 0; i < 2; ++i) {
                this.getEntityWorld().addParticleClient(ParticleTypes.SOUL_FIRE_FLAME, this.getX() + e * (double)i / 4.0, this.getY() + .375 + f * (double)i / 4.0, this.getZ() + g * (double)i / 4.0, -e * FLAME_MULTIPLIER, -f * FLAME_MULTIPLIER, -g * FLAME_MULTIPLIER);
            }
        }

        if (isAlive() && !getEntityWorld().isClient() && isBound() && getEntityPos().squaredDistanceTo(initialPos) >= MAX_DISTANCE * MAX_DISTANCE) {
            discard();
        }
    }

    @Override
    protected void onBlockHit(BlockHitResult blockHitResult) {
        super.onBlockHit(blockHitResult);

        if (!this.getEntityWorld().isClient()) {
            this.collided = true;
        }
    }

    @Override
    protected void onEntityHit(EntityHitResult entityHitResult) {
        super.onEntityHit(entityHitResult);

        Entity entity = entityHitResult.getEntity();

        if (entity != getOwner() && !affectedEntities.contains(entity) && entity instanceof LivingEntity target && getEntityWorld() instanceof ServerWorld world) {
            affectedEntities.add(entity);

            target.damage(world, world.getDamageSources().indirectMagic(this, getOwner()), this.damage);
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, SLOWNESS_DURATION, SLOWNESS_AMPLIFIER, false, false, true), this);
        }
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
