package com.example.zombieapoc;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Орды вокруг игроков. Чем больше дней прошло, тем опаснее. Каждая 7-я ночь - кровавая луна. */
@Mod.EventBusSubscriber(modid = ZombieMod.ID)
public class Apocalypse {
    private static long announced = -1, bossDay = -1;

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)) return;
        if (level.dimension() != Level.OVERWORLD || level.getGameTime() % 100 != 0) return;
        if (level.getDifficulty() == Difficulty.PEACEFUL
                || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;

        long day = level.getDayTime() / 24000;
        long time = level.getDayTime() % 24000;
        boolean night = time > 13000 && time < 23000;
        boolean bloodMoon = night && day % 7 == 6;

        if (bloodMoon && announced != day) {
            announced = day;
            for (ServerPlayer p : level.players()) {
                p.sendSystemMessage(Component.translatable("message.zombieapoc.bloodmoon").withStyle(ChatFormatting.DARK_RED));
                p.playNotifySound(SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1f, 0.6f);
            }
        }

        int cap = (night ? 30 : 14) + (int) Math.min(day, 20);
        if (bloodMoon) cap += 25;

        for (ServerPlayer player : level.players()) {
            if (player.isSpectator()) continue;
            int near = level.getEntitiesOfClass(ApocZombie.class, player.getBoundingBox().inflate(64)).size();
            int wave = Math.min(cap - near, bloodMoon ? 10 : 5);
            for (int i = 0; i < wave; i++) spawn(level, player, pick(level, (int) Math.min(day, 15)));
            if (bloodMoon && bossDay != day && spawn(level, player, Kind.BOSS)) bossDay = day;
        }
    }

    private static Kind pick(ServerLevel level, int day) {
        int total = 0;
        for (Kind k : Kind.values()) total += k.weight + k.growth * day;
        int roll = level.random.nextInt(total);
        for (Kind k : Kind.values()) {
            roll -= k.weight + k.growth * day;
            if (roll < 0) return k;
        }
        return Kind.WALKER;
    }

    private static boolean spawn(ServerLevel level, ServerPlayer player, Kind kind) {
        double angle = level.random.nextDouble() * Math.PI * 2;
        double dist = 24 + level.random.nextInt(24);
        int x = (int) Math.floor(player.getX() + Math.cos(angle) * dist);
        int z = (int) Math.floor(player.getZ() + Math.sin(angle) * dist);
        if (!level.hasChunkAt(new BlockPos(x, player.getBlockY(), z))) return false;
        BlockPos pos = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
        if (!level.getFluidState(pos.below()).isEmpty()) return false;
        var type = ZombieMod.TYPES.get(kind).get();
        if (!level.noCollision(type.getAABB(pos.getX() + .5, pos.getY(), pos.getZ() + .5))) return false;
        ApocZombie zombie = type.spawn(level, pos, MobSpawnType.EVENT);
        if (zombie == null) return false;
        if (!player.isCreative()) zombie.setTarget(player);
        return true;
    }
}
