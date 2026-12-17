package com.mcpack.dungeonmanager.dimension;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.timers.TimerQueue;
import net.minecraft.CrashReportCategory;

/**
 * 副本维度自己的 ServerLevelData（D-106）：时间（dayTime / gameTime）各存各的，
 * 其余（天气、规则、出生点、难度…）全部委托给主世界那份。
 *
 * <p>以前用的是 {@code DerivedLevelData}：它的 {@code getDayTime()} 读主世界、
 * {@code setDayTime()} 直接 return（空操作）→ 副本天色永远跟着主世界走：
 * 基地睡觉会把副本一起调到天亮，副本里睡觉又谁都不动。换成这个类之后，
 * 副本的 tickTime 自己涨时间，睡觉跳夜只改自己那一份，和基地完全独立。</p>
 */
public final class RaidLevelData implements ServerLevelData {

    private final ServerLevelData delegate;
    private long dayTime;
    private long gameTime;
    /** NeoForge 给 ServerLevelData 加了 dayTimeFraction / dayTimePerTick（-1 = 每 tick 走 1）。 */
    private float dayTimeFraction = 0.0F;
    private float dayTimePerTick = -1.0F;

    public RaidLevelData(ServerLevelData delegate) {
        this.delegate = delegate;
        // 起点跟主世界当前时间对齐，之后各走各的
        this.dayTime = delegate.getDayTime();
        this.gameTime = delegate.getGameTime();
    }

    // ---- 独立的时间 ----

    @Override
    public long getDayTime() {
        return this.dayTime;
    }

    @Override
    public void setDayTime(long time) {
        this.dayTime = time;
    }

    @Override
    public long getGameTime() {
        return this.gameTime;
    }

    @Override
    public void setGameTime(long time) {
        this.gameTime = time;
    }

    @Override
    public float getDayTimeFraction() {
        return this.dayTimeFraction;
    }

    @Override
    public float getDayTimePerTick() {
        return this.dayTimePerTick;
    }

    @Override
    public void setDayTimeFraction(float fraction) {
        this.dayTimeFraction = fraction;
    }

    @Override
    public void setDayTimePerTick(float perTick) {
        this.dayTimePerTick = perTick;
    }

    // ---- 其余全部委托主世界 ----

    @Override
    public BlockPos getSpawnPos() {
        return this.delegate.getSpawnPos();
    }

    @Override
    public float getSpawnAngle() {
        return this.delegate.getSpawnAngle();
    }

    @Override
    public void setSpawn(BlockPos pos, float angle) {
    }

    @Override
    public String getLevelName() {
        return this.delegate.getLevelName();
    }

    @Override
    public int getClearWeatherTime() {
        return this.delegate.getClearWeatherTime();
    }

    @Override
    public void setClearWeatherTime(int time) {
    }

    @Override
    public boolean isThundering() {
        return this.delegate.isThundering();
    }

    @Override
    public int getThunderTime() {
        return this.delegate.getThunderTime();
    }

    @Override
    public void setThundering(boolean thundering) {
    }

    @Override
    public void setThunderTime(int time) {
    }

    @Override
    public boolean isRaining() {
        return this.delegate.isRaining();
    }

    @Override
    public int getRainTime() {
        return this.delegate.getRainTime();
    }

    @Override
    public void setRaining(boolean raining) {
    }

    @Override
    public void setRainTime(int time) {
    }

    @Override
    public GameType getGameType() {
        return this.delegate.getGameType();
    }

    @Override
    public void setGameType(GameType type) {
    }

    @Override
    public boolean isHardcore() {
        return this.delegate.isHardcore();
    }

    @Override
    public boolean isAllowCommands() {
        return this.delegate.isAllowCommands();
    }

    @Override
    public boolean isInitialized() {
        return this.delegate.isInitialized();
    }

    @Override
    public void setInitialized(boolean initialized) {
    }

    @Override
    public GameRules getGameRules() {
        return this.delegate.getGameRules();
    }

    @Override
    public WorldBorder.Settings getWorldBorder() {
        return this.delegate.getWorldBorder();
    }

    @Override
    public void setWorldBorder(WorldBorder.Settings settings) {
    }

    @Override
    public Difficulty getDifficulty() {
        return this.delegate.getDifficulty();
    }

    @Override
    public boolean isDifficultyLocked() {
        return this.delegate.isDifficultyLocked();
    }

    @Override
    public TimerQueue<MinecraftServer> getScheduledEvents() {
        return this.delegate.getScheduledEvents();
    }

    @Override
    public int getWanderingTraderSpawnDelay() {
        return 0;
    }

    @Override
    public void setWanderingTraderSpawnDelay(int delay) {
    }

    @Override
    public int getWanderingTraderSpawnChance() {
        return 0;
    }

    @Override
    public void setWanderingTraderSpawnChance(int chance) {
    }

    @Override
    public UUID getWanderingTraderId() {
        return null;
    }

    @Override
    public void setWanderingTraderId(UUID id) {
    }

    @Override
    public void fillCrashReportCategory(CrashReportCategory category, LevelHeightAccessor level) {
        this.delegate.fillCrashReportCategory(category, level);
    }
}
