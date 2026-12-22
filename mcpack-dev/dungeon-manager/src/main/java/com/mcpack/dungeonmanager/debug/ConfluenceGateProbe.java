package com.mcpack.dungeonmanager.debug;

import com.mcpack.dungeonmanager.DungeonManager;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

/**
 * 汇流维度闸探测（{@code -Ddungeonmanager.probe=confluencegate}，2026-12-23）。
 *
 * <p>验三件事：</p>
 * <ol>
 *   <li>三条新 mixin 到底注进去了没有 —— 直接看目标类的 {@code declaredMethods} 里有没有
 *       handler 方法名（{@code @Inject} 的 handler 会作为私有方法留在 transformed 类里）；</li>
 *   <li>额外栏的弹药格 / 装备格在非泰拉瑞亚维度读不读得到东西 —— 反射往槽里塞箭和物品，
 *       再用 getter 读回来，应该全是空；</li>
 *   <li>配方闸：原版配方照样能查到（没误伤），汇流的无序配方在同一个维度里查不到（被拦）。
 *       汇流配方用反射从 {@code RecipeManager.byName} 里挑，不编译依赖它的 jar。</li>
 * </ol>
 *
 * <p>结果写进存档根目录 {@code confluence-gate-probe.txt}，同时也打在日志里。</p>
 */
public final class ConfluenceGateProbe {

    private static final String EXTRA_INVENTORY = "org.confluence.mod.common.attachment.ExtraInventory";

    private ConfluenceGateProbe() {
    }

    public static void run(MinecraftServer server) {
        List<String> out = new ArrayList<>();
        out.add("=== confluence dimension gate probe (2026-12-23) ===");

        // 1) 注入点存在性
        out.add(handlerCheck("RecipeManager", "net.minecraft.world.item.crafting.RecipeManager",
                "dungeonmanager$gateByLastRecipe"));
        out.add(handlerCheck("RecipeManager", "net.minecraft.world.item.crafting.RecipeManager",
                "dungeonmanager$gateById"));
        out.add(handlerCheck("ExtraInventory", EXTRA_INVENTORY, "dungeonmanager$gateAmmo"));
        out.add(handlerCheck("ExtraInventory", EXTRA_INVENTORY, "dungeonmanager$gateEquipment"));

        ServerPlayer player = firstPlayer(server);
        if (player == null) {
            out.add("no player online -> skip behaviour checks");
            write(server, out);
            return;
        }
        ServerLevel level = (ServerLevel) player.level();
        out.add("dimension = " + level.dimension().location() + " (not a Terraria dimension -> everything should be empty)");

        // 2) 额外栏的格子
        probeExtraInventory(player, out);

        // 2b) 引魂灯不能堆叠（腰带槽里也不该叠成一摞）
        try {
            ItemStack lantern = new ItemStack(com.mcpack.dungeonmanager.DungeonManager.SOUL_LANTERN.get());
            int max = lantern.getMaxStackSize();
            out.add("soul_lantern maxStackSize=" + max + " -> " + (max == 1 ? "stacksTo(1) ok" : "!! still stackable"));
        } catch (Throwable t) {
            out.add("soul_lantern check failed: " + t);
        }

        // 3) 配方闸
        probeRecipes(server, level, out);

        write(server, out);
    }

    private static void probeExtraInventory(ServerPlayer player, List<String> out) {
        try {
            Class<?> cls = Class.forName(EXTRA_INVENTORY);
            Object inventory = cls.getMethod("of", LivingEntity.class).invoke(null, player);

            Method setAmmo = cls.getMethod("setAmmo", int.class, ItemStack.class);
            Method getAmmo = cls.getMethod("getAmmo", int.class);
            setAmmo.invoke(inventory, 0, new ItemStack(Items.ARROW, 5));
            ItemStack ammo = (ItemStack) getAmmo.invoke(inventory, 0);
            out.add("ammo slot: wrote 5x arrow, getAmmo(0) = " + describe(ammo) + " -> " + (ammo.isEmpty() ? "BLOCKED ok" : "LEAKED"));

            Method setEquipment = cls.getMethod("setEquipment", int.class, ItemStack.class, boolean.class);
            Method getEquipment = cls.getMethod("getEquipment", int.class, boolean.class);
            setEquipment.invoke(inventory, 0, new ItemStack(Items.SADDLE), false);
            ItemStack equipment = (ItemStack) getEquipment.invoke(inventory, 0, false);
            out.add("equipment slot: wrote saddle, getEquipment(0,false) = " + describe(equipment) + " -> "
                    + (equipment.isEmpty() ? "BLOCKED ok" : "LEAKED"));

            // Container 视角（getItem 会分派到上面两个 getter）
            Method getItem = cls.getMethod("getItem", int.class);
            ItemStack containerAmmo = (ItemStack) getItem.invoke(inventory, 12);
            out.add("container view: getItem(12) (ammo 0) = " + describe(containerAmmo) + " -> "
                    + (containerAmmo.isEmpty() ? "BLOCKED ok" : "LEAKED"));
        } catch (ClassNotFoundException e) {
            out.add("ExtraInventory not present (confluence not installed) -> skip");
        } catch (ReflectiveOperationException e) {
            out.add("ExtraInventory reflection failed: " + e);
        }
    }

    private static void probeRecipes(MinecraftServer server, ServerLevel level, List<String> out) {
        RecipeManager manager = server.getRecipeManager();

        // 原版配方不能被误伤：1 个橡木原木 → 橡木木板
        CraftingInput vanillaInput = CraftingInput.of(1, 1, List.of(new ItemStack(Items.OAK_LOG)));
        String vanilla = manager.getRecipeFor(RecipeType.CRAFTING, vanillaInput, level)
                .map(holder -> holder.id().toString()).orElse("<empty>");
        out.add("vanilla recipe (oak_log -> planks): " + vanilla
                + (vanilla.startsWith("minecraft:") ? "  (not touched ok)" : "  !! vanilla recipe lost"));

        // 汇流配方：从 byName 里找一个无序（shapeless）的，构造能匹配的输入
        Map<?, ?> byName = readByName(manager);
        if (byName == null) {
            out.add("cannot read RecipeManager.byName -> skip confluence recipe check");
            return;
        }
        RecipeHolder<?> candidate = null;
        for (Object value : byName.values()) {
            if (!(value instanceof RecipeHolder<?> holder)) {
                continue;
            }
            ResourceLocation id = holder.id();
            if (id == null || !"confluence".equals(id.getNamespace())) {
                continue;
            }
            if (holder.value() instanceof ShapelessRecipe shapeless && shapeless.getType() == RecipeType.CRAFTING) {
                if (!buildShapelessInput(shapeless).isEmpty()) {
                    candidate = holder;
                    break;
                }
            }
        }
        if (candidate == null) {
            out.add("no matching shapeless confluence recipe found -> skip");
            return;
        }
        ShapelessRecipe recipe = (ShapelessRecipe) candidate.value();
        CraftingInput input = buildShapelessInput(recipe);
        boolean selfCheck = recipe.matches(input, level);
        String found = manager.getRecipeFor(RecipeType.CRAFTING, input, level)
                .map(holder -> holder.id().toString()).orElse("<empty>");
        out.add("confluence recipe " + candidate.id() + ": matches(input)=" + selfCheck
                + ", getRecipeFor=" + found
                + " -> " + (selfCheck && "<empty>".equals(found) ? "GATED ok" : "!! not gated"));
    }

    /** 无序配方：把每个材料的第一个候选物品按顺序铺成 1×N 的合成网格。 */
    private static CraftingInput buildShapelessInput(ShapelessRecipe recipe) {
        NonNullList<Ingredient> ingredients = recipe.getIngredients();
        if (ingredients.isEmpty() || ingredients.size() > 9) {
            return CraftingInput.of(0, 0, List.of());
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            ItemStack[] options = ingredient.getItems();
            if (options.length == 0) {
                return CraftingInput.of(0, 0, List.of());
            }
            stacks.add(options[0].copyWithCount(1));
        }
        return CraftingInput.of(ingredients.size(), 1, stacks);
    }

    private static Map<?, ?> readByName(RecipeManager manager) {
        try {
            var field = RecipeManager.class.getDeclaredField("byName");
            field.setAccessible(true);
            Object value = field.get(manager);
            return value instanceof Map<?, ?> map ? map : null;
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    private static String handlerCheck(String label, String targetClass, String handler) {
        try {
            Class<?> cls = Class.forName(targetClass);
            // Mixin 把 @Inject 的 handler 留在 transformed 类里，名字会被加前缀（handler$xxx$<原名>），
            // 所以按包含匹配，不按全等。
            for (Method method : cls.getDeclaredMethods()) {
                if (method.getName().contains(handler)) {
                    return label + ": handler " + method.getName() + " present -> mixin applied";
                }
            }
            return label + ": handler " + handler + " MISSING -> mixin not applied";
        } catch (ClassNotFoundException e) {
            return label + ": class " + targetClass + " not present -> skip";
        }
    }

    private static String describe(ItemStack stack) {
        return stack == null ? "null" : (stack.isEmpty() ? "empty" : stack.getItem() + " x" + stack.getCount());
    }

    private static ServerPlayer firstPlayer(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            return player;
        }
        return null;
    }

    private static void write(MinecraftServer server, List<String> lines) {
        for (String line : lines) {
            DungeonManager.LOGGER.info("[confluence-gate] {}", line);
        }
        Path path = server.getWorldPath(LevelResource.ROOT).resolve("confluence-gate-probe.txt");
        try {
            Files.write(path, lines);
            DungeonManager.LOGGER.info("[confluence-gate] written to {}", path);
        } catch (IOException e) {
            DungeonManager.LOGGER.warn("[confluence-gate] failed to write probe result", e);
        }
    }
}
