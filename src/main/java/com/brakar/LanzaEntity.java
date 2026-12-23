package com.brakar;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class LanzaEntity extends ThrowableItemProjectile {
    public LanzaEntity(EntityType<? extends LanzaEntity> type, Level level) {
        super(type, level);
    }

    public LanzaEntity(EntityType<? extends LanzaEntity> type, LivingEntity owner, Level level) {
        super(type, owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return BrakarMod.LANZA;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            level().addParticle(ParticleTypes.FLAME, getX(), getY(), getZ(), 0, 0, 0);
        } else if (tickCount > 100) {
            discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult golpe) {
        super.onHitEntity(golpe);
        Entity objetivo = golpe.getEntity();
        if (!level().isClientSide() && objetivo != getOwner()) {
            if (objetivo.hurt(damageSources().thrown(this, getOwner()), 9f)) {
                objetivo.igniteForSeconds(3);
            }
        }
    }

    @Override
    protected void onHit(HitResult resultado) {
        super.onHit(resultado);
        if (!level().isClientSide()) discard();
    }
}
