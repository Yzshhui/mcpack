package com.mcpack.dungeonmanager.dimension;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
/**
 * 撤离条件（D-036）。三类，见 knowledge/raid-pool-tuning.md：
 *
 * <ul>
 *   <li>{@link Kind#KILL} —— 在本副本维度里击杀指定生物，累计到 {@code count} 只</li>
 *   <li>{@link Kind#SUBMIT} —— 背包里带够，撤离时**扣掉**（通行费）</li>
 *   <li>{@link Kind#CARRY} —— 背包里带够就放行，**不扣**（「拿到过」的证明）</li>
 * </ul>
 *
 * <p>同一个副本的多条条件默认是**且**（全都要满足）。要「或」的关系以后加
 * {@code group} 字段，现在先按且走。</p>
 *
 * @param kind  条件类型
 * @param target 实体 id 或物品 id，带命名空间（{@code minecraft:pillager}）
 * @param count  需要多少个
 */
public record RaidRequirement(Kind kind, String target, int count) {

    public enum Kind {
        KILL,
        SUBMIT,
        CARRY,
        /** 袭击结束：这一局的袭击（原版 Raid）结束就算满足（D-109）。target 无用，count 填 1。 */
        RAID_ENDED,
        /**
         * 找到并和指定的 NPC 搭上话（对话窗弹出即算）：target = 实体 id，count 填 1。
         * 用来把剧情向导做成必须做的一步——没对话完，撤离时拦住（2026-12-22，第一章义体医生）。
         */
        TALK
    }

    public static RaidRequirement raidEnded() {
        return new RaidRequirement(Kind.RAID_ENDED, "-", 1);
    }

    public static RaidRequirement kill(String entityId, int count) {
        return new RaidRequirement(Kind.KILL, entityId, count);
    }

    public static RaidRequirement submit(String itemId, int count) {
        return new RaidRequirement(Kind.SUBMIT, itemId, count);
    }

    public static RaidRequirement carry(String itemId, int count) {
        return new RaidRequirement(Kind.CARRY, itemId, count);
    }

    /**
     * 物品 id 补上命名空间（写 {@code gunpowder} 也能用）。
     * {@code #} 开头 = 物品 tag（如 {@code #minecraft:fishes}），匹配这一类里的任意物品
     * （D-163：渔夫小屋「五条鱼，不限种类」）。
     */
    public String fullTarget() {
        if (target.startsWith("#")) {
            String body = target.substring(1);
            return "#" + (body.contains(":") ? body : "minecraft:" + body);
        }
        return target.contains(":") ? target : "minecraft:" + target;
    }

    /** 这一条按物品 tag 匹配（{@code #minecraft:fishes}）而不是单个物品 id。 */
    public boolean isTag() {
        return target.startsWith("#");
    }

    /** 去掉 {@code #} 之后的资源位置。 */
    public ResourceLocation targetId() {
        String t = fullTarget();
        return ResourceLocation.parse(t.startsWith("#") ? t.substring(1) : t);
    }

    /** 物品 tag 的 key（只有 {@link #isTag()} 时用）。 */
    public TagKey<Item> itemTag() {
        return TagKey.create(Registries.ITEM, targetId());
    }

    /** 这一格物品算不算满足这条要求（tag 用 {@code stack.is(tag)}，否则按物品 id）。 */
    public boolean matches(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (isTag()) {
            return stack.is(itemTag());
        }
        Item item = BuiltInRegistries.ITEM.get(targetId());
        return item != null && stack.is(item);
    }

    /** 按物品 id 字符串判断（RaidStats 的 outItems 是 id → 件数，统计 tag 条件时用）。 */
    public boolean matchesItemId(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl == null) {
            return false;
        }
        if (isTag()) {
            Item item = BuiltInRegistries.ITEM.get(rl);
            return item != null && new ItemStack(item).is(itemTag());
        }
        return fullTarget().equals(id);
    }

    /** 条件的短描述，给日志用（英文 id，别拿去做 UI）。 */
    public String describe() {
        String name = isTag()
                ? "tag " + targetId()
                : fullTarget().substring(fullTarget().indexOf(':') + 1).replace('_', ' ');
        return switch (kind) {
            case KILL -> "击杀 " + name + " × " + count;
            case SUBMIT -> "提交 " + name + " × " + count;
            case CARRY -> "携带 " + name + " × " + count;
            case TALK -> "对话 " + name + " × " + count;
            case RAID_ENDED -> "袭击结束";
        };
    }

    /** 目标的中文名（走客户端语言，掠夺者 / 火药）。查不到就退回 id。 */
    public Component targetName() {
        if (kind == Kind.RAID_ENDED) {
            return Component.literal("袭击");
        }
        if (isTag()) {
            ResourceLocation tagId = targetId();
            return Component.translatableWithFallback(
                    "gui.dungeonmanager.tag." + tagId.getNamespace() + "." + tagId.getPath(),
                    "#" + tagId);
        }
        ResourceLocation id = ResourceLocation.parse(fullTarget());
        if (kind == Kind.KILL || kind == Kind.TALK) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id);
            return type == null ? Component.literal(target) : type.getDescription();
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        return item == null ? Component.literal(target) : item.getDescription();
    }

    /**
     * UI 用的描述：「击杀 掠夺者 3/10」。名字走翻译，客户端是中文就显示中文。
     *
     * @param have 当前进度
     */
    public Component describeComponent(int have) {
        if (kind == Kind.RAID_ENDED) {
            return Component.literal("袭击结束 " + have + "/" + count);
        }
        String verb = switch (kind) {
            case KILL -> "击杀 ";
            case SUBMIT -> "提交 ";
            case CARRY -> "携带 ";
            case TALK -> "对话 ";
            case RAID_ENDED -> "";
        };
        return Component.literal(verb).append(targetName())
                .append(Component.literal(" " + have + "/" + count));
    }

    /** 只要名字 + 需求数量（报幕 / 任务清单用）：「击杀 掠夺者 × 10」。 */
    public Component describeOnly() {
        if (kind == Kind.RAID_ENDED) {
            return Component.literal("等袭击结束");
        }
        String verb = switch (kind) {
            case KILL -> "击杀 ";
            case SUBMIT -> "提交 ";
            case CARRY -> "携带 ";
            case TALK -> "对话 ";
            case RAID_ENDED -> "";
        };
        return Component.literal(verb).append(targetName())
                .append(Component.literal(" × " + count));
    }

    /** 只要名字 + 进度，进度条那种一行放不下时用。 */
    public Component shortComponent(int have) {
        return targetName().copy().append(Component.literal(" " + have + "/" + count));
    }
}
