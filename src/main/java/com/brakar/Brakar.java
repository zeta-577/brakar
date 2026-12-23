package com.brakar;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class Brakar extends Monster {
    private final ServerBossEvent barra = new ServerBossEvent(
            Component.literal("Brakar, el Coloso de las Acacias"),
            BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.PROGRESS);
    private int espera = 60;
    private int turno = 0;

    public Brakar(EntityType<? extends Brakar> type, Level level) {
        super(type, level);
        xpReward = 100;
        setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(BrakarMod.LANZA));
        setDropChance(EquipmentSlot.MAINHAND, 0f);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300)
                .add(Attributes.ATTACK_DAMAGE, 3)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.SCALE, 1.5);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16f));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());

        LivingEntity objetivo = getTarget();
        if (objetivo == null || !objetivo.isAlive() || --espera > 0) return;

        ServerLevel level = (ServerLevel) level();
        boolean furia = getHealth() < getMaxHealth() / 2;
        espera = furia ? 60 : 90;
        turno++;

        if (furia && turno % 4 == 0) {
            furiaDelSol(level);
        } else if (distanceTo(objetivo) < 6) {
            golpeSismico(level);
        } else if (turno % 2 == 0) {
            embestida(level, objetivo);
        } else {
            lanzar(level, objetivo);
        }
    }

    private void golpeSismico(ServerLevel level) {
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1f, 0.7f);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
                getX(), getY() + 0.2, getZ(), 150, 3, 0.2, 3, 0.1);
        level.sendParticles(ParticleTypes.COMPOSTER, getX(), getY() + 1, getZ(), 40, 1.5, 1, 1.5, 0);
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(6, 2, 6))) {
            if (p.hurt(damageSources().mobAttack(this), 10f)) {
                p.push(0, 0.9, 0);
                p.hurtMarked = true;
            }
        }
    }

    private void embestida(ServerLevel level, LivingEntity objetivo) {
        Vec3 dir = objetivo.position().subtract(position()).multiply(1, 0, 1).normalize();
        setDeltaMovement(dir.x * 1.8, 0.4, dir.z * 1.8);
        hasImpulse = true;
        playSound(SoundEvents.RAVAGER_ROAR, 1f, 1f);
        level.sendParticles(ParticleTypes.COMPOSTER, getX(), getY() + 1, getZ(), 40, 1, 1, 1, 0);
    }

    private void lanzar(ServerLevel level, LivingEntity objetivo) {
        LanzaEntity lanza = new LanzaEntity(BrakarMod.LANZA_LANZADA, this, level);
        double dx = objetivo.getX() - getX();
        double dz = objetivo.getZ() - getZ();
        double dy = objetivo.getY(0.5) - lanza.getY();
        lanza.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.08, dz, 1.6f, 1f);
        level.addFreshEntity(lanza);
        playSound(SoundEvents.SNOWBALL_THROW, 1f, 0.5f);
    }

    private void furiaDelSol(ServerLevel level) {
        playSound(SoundEvents.BLAZE_SHOOT, 1.5f, 0.6f);
        // Anillo de fuego
        for (int i = 0; i < 72; i++) {
            double a = Math.PI * 2 * i / 72;
            level.sendParticles(ParticleTypes.FLAME,
                    getX() + Math.cos(a) * 6, getY() + 0.2, getZ() + Math.sin(a) * 6,
                    3, 0.1, 0.3, 0.1, 0.01);
        }
        for (Player p : level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(7, 3, 7))) {
            if (distanceTo(p) <= 7) {
                p.igniteForSeconds(4);
                p.hurt(damageSources().mobAttack(this), 4f);
            }
        }
        // Leones de arena (como mucho 3 a la vez)
        int hay = level.getEntitiesOfClass(LeonArena.class, getBoundingBox().inflate(40)).size();
        for (int i = hay; i < 3; i++) {
            LeonArena leon = BrakarMod.LEON.create(level);
            if (leon == null) return;
            leon.moveTo(getX() + (i - 1) * 2, getY(), getZ() + 2, getYRot(), 0);
            leon.setTarget(getTarget());
            level.addFreshEntity(leon);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        spawnAtLocation(BrakarMod.LANZA);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setPersistenceRequired();
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        barra.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        barra.removePlayer(player);
    }
}
