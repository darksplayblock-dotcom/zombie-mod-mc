package com.example.zombieapoc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class ApocZombie extends Zombie {
    public final Kind kind;
    private int fuse, scream = 60;
    private ServerBossEvent bar;

    public ApocZombie(EntityType<? extends Zombie> type, Level level, Kind kind) {
        super(type, level);
        this.kind = kind;
        if (kind == Kind.BOSS) {
            bar = new ServerBossEvent(getType().getDescription(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);
        }
    }

    @Override
    protected boolean isSunSensitive() { return false; }   // не горят днём

    @Override
    protected boolean convertsInWater() { return false; }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance diff, MobSpawnType reason,
                                        SpawnGroupData data, CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, diff, reason, data, tag);
        setBaby(false);
        stopRiding();
        setHealth(getMaxHealth());
        return result;
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            if (kind == Kind.SPITTER) living.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            if (kind == Kind.BRUTE) living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60));
            if (kind == Kind.BOSS) living.addEffect(new MobEffectInstance(MobEffects.WITHER, 80));
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel server) || !isAlive()) return;
        LivingEntity target = getTarget();

        if (kind == Kind.EXPLODER) {
            if (fuse == 0 && target != null && distanceTo(target) < 2.5f) {
                fuse = 30;
                playSound(SoundEvents.CREEPER_PRIMED, 1.5f, 0.7f);
            }
            if (fuse > 0) {
                server.sendParticles(ParticleTypes.FLAME, getX(), getY() + 1, getZ(), 3, .3, .5, .3, .01);
                if (--fuse == 0) kill();
            }
        }

        if ((kind == Kind.SCREAMER || kind == Kind.BOSS) && target != null && --scream <= 0) {
            scream = 300;
            playSound(SoundEvents.ENDERMAN_SCREAM, 4f, 0.5f);
            if (server.getEntitiesOfClass(ApocZombie.class, getBoundingBox().inflate(24)).size() < 15) {
                EntityType<ApocZombie> minion = ZombieMod.TYPES.get(kind == Kind.BOSS ? Kind.RUNNER : Kind.WALKER).get();
                for (int i = 0; i < 3; i++) {
                    BlockPos pos = blockPosition().offset(random.nextInt(7) - 3, 0, random.nextInt(7) - 3);
                    if (server.getBlockState(pos).isAir() && server.getBlockState(pos.above()).isAir()) {
                        ApocZombie z = minion.spawn(server, pos, MobSpawnType.MOB_SUMMONED);
                        if (z != null) z.setTarget(target);
                    }
                }
            }
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (kind == Kind.EXPLODER && !level().isClientSide) {
            // взрыв ранит, но не ломает блоки
            level().explode(this, getX(), getY() + 1, getZ(), 2.5f, Level.ExplosionInteraction.NONE);
            discard();
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (bar != null) bar.setProgress(getHealth() / getMaxHealth());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        if (bar != null) bar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (bar != null) bar.removePlayer(player);
    }
}
