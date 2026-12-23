package com.mcpack.dungeonmanager.dimension;

import java.util.Objects;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

/**
 * 泰拉瑞亚长线副本（D-242 / D-243）的跨存档状态：种子、舱体落点、在维度里累计待了多少 tick。
 *
 * <p>维度本身走固定 key {@code dungeonmanager:terraria}、正常落盘（{@link RaidDimensions#keepsDisk}）：
 * 撤离回主世界不删维度，下次进来接着玩；只有死在维度里才销毁（{@code RaidDimensionFactory.remove}
 * 会删目录并调 {@link #of} 的 reset）。</p>
 *
 * <p>撤离门槛「呆满三天」= 在维度里累计 3 个游戏日（3 × 24000 tick）；计时只在有玩家在这个维度里时走
 * （见 {@code RaidTimeoutHandler.check}）。</p>
 */
public final class TerrariaRun {

    /** 撤离要待满多少 tick：3 个游戏日（一天 24000 tick）。 */
    public static final long REQUIRED_TICKS = 3L * 24000L;

    private static final String DATA_NAME = "dungeonmanager_terraria_run";

    /** 死在维度里 → 下一拍由 RaidTimeoutHandler 拆维度（事件里不直接拆）。 */
    private static volatile boolean deathResetPending;

    private TerrariaRun() {
    }

    public static boolean deathResetPending() {
        return deathResetPending;
    }

    public static void requestDeathReset() {
        deathResetPending = true;
    }

    public static void clearDeathReset() {
        deathResetPending = false;
    }

    /** 主世界存档上的那一份；主世界不在就返回一份没落盘的空白数据。 */
    public static Data of(net.minecraft.server.MinecraftServer server) {
        ServerLevel overworld = server == null ? null : server.overworld();
        if (overworld == null) {
            return new Data();
        }
        return overworld.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Data::new, Data::load), DATA_NAME);
    }

    /** 泰拉瑞亚长线副本的存档状态（跨重启保留）。 */
    public static final class Data extends SavedData {

        private boolean active;
        private long seed;
        private long ticksInside;
        private boolean hasSpawn;
        private double spawnX;
        private double spawnY;
        private double spawnZ;

        public boolean isActive() {
            return this.active;
        }

        public long seed() {
            return this.seed;
        }

        public long ticksInside() {
            return this.ticksInside;
        }

        public boolean hasSpawn() {
            return this.hasSpawn;
        }

        public Vec3 spawn() {
            return this.hasSpawn ? new Vec3(this.spawnX, this.spawnY, this.spawnZ) : null;
        }

        /** 第一次开这一局：记种子、清计时。已经 active 的不动（重进 / 跨重启重建沿用）。 */
        public void start(long seed) {
            this.active = true;
            this.seed = seed;
            this.ticksInside = 0L;
            this.hasSpawn = false;
            this.setDirty();
        }

        public void setSpawn(Vec3 spawn) {
            Vec3 v = Objects.requireNonNull(spawn, "spawn");
            this.hasSpawn = true;
            this.spawnX = v.x;
            this.spawnY = v.y;
            this.spawnZ = v.z;
            this.setDirty();
        }

        public void addTicks(long ticks) {
            if (ticks <= 0) {
                return;
            }
            if (!this.active) {
                this.active = true;
            }
            this.ticksInside += ticks;
            this.setDirty();
        }

        public boolean canExtract() {
            return this.ticksInside >= REQUIRED_TICKS;
        }

        /** 离「满三天」还差几天（至少 1，满了返回 0）。 */
        public long daysRemaining() {
            if (this.ticksInside >= REQUIRED_TICKS) {
                return 0L;
            }
            long left = REQUIRED_TICKS - this.ticksInside;
            return (left + 23999L) / 24000L;
        }

        /** 死在维度里：进度清零（维度目录一并删掉，见 RaidDimensionFactory.remove）。 */
        public void reset() {
            this.active = false;
            this.seed = 0L;
            this.ticksInside = 0L;
            this.hasSpawn = false;
            this.spawnX = 0.0D;
            this.spawnY = 0.0D;
            this.spawnZ = 0.0D;
            this.setDirty();
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putBoolean("active", this.active);
            tag.putLong("seed", this.seed);
            tag.putLong("ticksInside", this.ticksInside);
            tag.putBoolean("hasSpawn", this.hasSpawn);
            tag.putDouble("spawnX", this.spawnX);
            tag.putDouble("spawnY", this.spawnY);
            tag.putDouble("spawnZ", this.spawnZ);
            return tag;
        }

        public static Data load(CompoundTag tag, HolderLookup.Provider registries) {
            Data d = new Data();
            d.active = tag.getBoolean("active");
            d.seed = tag.getLong("seed");
            d.ticksInside = tag.getLong("ticksInside");
            d.hasSpawn = tag.getBoolean("hasSpawn");
            d.spawnX = tag.getDouble("spawnX");
            d.spawnY = tag.getDouble("spawnY");
            d.spawnZ = tag.getDouble("spawnZ");
            return d;
        }
    }
}
