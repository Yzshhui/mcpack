package com.mcpack.killpop.client;

import com.mcpack.killpop.KillPop;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * 击杀怪物弹窗（D-111）：准星下方弹一个小框，画那只怪自己的模型（原版 {@code renderEntityInInventory}
 * 那一套变换，没绑定的怪也能用），放大-回落两段缩放，末尾淡出；连杀时右下角带 ×N。
 */
@EventBusSubscriber(modid = KillPop.MODID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class MobKillPopupRenderer {

    /** 弹窗总时长（毫秒）。 */
    private static final long DURATION_MS = 720L;

    /** 弹起段：0 → 1.18 倍。 */
    private static final long POP_UP_MS = 120L;

    /** 回落段：1.18 → 1 倍。 */
    private static final long POP_DOWN_MS = 160L;

    /** 最大那一维要占的像素边长。 */
    private static final float ICON_PX = 30.0F;

    /** 图标中心离屏幕顶部的比例（在准星下面、快捷栏上面）。2026-12-24 用户：再靠下一点 0.62 → 0.72。 */
    private static final float ICON_Y_RATIO = 0.72F;

    /** 模型朝向：180 = 正脸对镜头，加一点偏角看着更立体。 */
    private static final float BASE_YAW = 180.0F + 22.0F;

    /** 末尾淡出时长（毫秒，只淡底衬和 ×N 字，模型本身直接消失）。 */
    private static final long FADE_MS = 160L;

    /** 按实体 id 缓存建出来的那一个模型，别每帧 new。 */
    private static ResourceLocation cachedTypeId;
    private static LivingEntity cachedEntity;

    private MobKillPopupRenderer() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options == null || mc.options.hideGui) {
            return;
        }
        ResourceLocation typeId = ClientMobKillPopup.entityId();
        if (typeId == null) {
            return;
        }
        long elapsed = System.currentTimeMillis() - ClientMobKillPopup.atMs();
        if (elapsed < 0 || elapsed > DURATION_MS) {
            return;
        }
        LivingEntity entity = entityFor(mc, typeId);
        if (entity == null) {
            return;
        }

        float pop;
        if (elapsed < POP_UP_MS) {
            pop = 0.5F + (1.18F - 0.5F) * easeOut(elapsed / (float) POP_UP_MS);
        } else if (elapsed < POP_UP_MS + POP_DOWN_MS) {
            float k = (elapsed - POP_UP_MS) / (float) POP_DOWN_MS;
            pop = 1.18F + (1.0F - 1.18F) * easeOut(k);
        } else {
            pop = 1.0F;
        }
        float alpha = 1.0F;
        if (elapsed > DURATION_MS - FADE_MS) {
            alpha = (DURATION_MS - elapsed) / (float) FADE_MS;
        }
        alpha = Math.max(0.0F, Math.min(1.0F, alpha));

        GuiGraphics graphics = event.getGuiGraphics();
        int cx = graphics.guiWidth() / 2;
        int cy = Math.round(graphics.guiHeight() * ICON_Y_RATIO);
        int half = Math.round(ICON_PX * 0.68F * pop);

        // 底衬：淡金 1px 边 + 半透明黑底，亮地上也看得清
        int edgeAlpha = Math.min(255, (int) (alpha * 0xAA));
        int backAlpha = Math.min(255, (int) (alpha * 0xCC));
        graphics.fill(cx - half - 1, cy - half - 1, cx + half + 1, cy + half + 1, (edgeAlpha << 24) | 0xE8D9A8);
        graphics.fill(cx - half, cy - half, cx + half, cy + half, (backAlpha << 24) | 0x101418);

        // 模型：按最大那一维缩到 ICON_PX，正脸略偏；scissor 裁到框里（蜘蛛、恶魂这类宽模型不往外糊）
        float extent = Math.max(0.6F, Math.max(entity.getBbHeight(), entity.getBbWidth()));
        float scale = ICON_PX / extent * pop;
        entity.setXRot(0.0F);
        entity.setYRot(BASE_YAW);
        entity.yBodyRot = BASE_YAW;
        entity.yBodyRotO = BASE_YAW;
        entity.yHeadRot = BASE_YAW;
        entity.yHeadRotO = BASE_YAW;
        Vector3f offset = new Vector3f(0.0F, entity.getBbHeight() / 2.0F, 0.0F);
        Quaternionf flip = new Quaternionf().rotateZ((float) Math.PI);
        Quaternionf pitch = new Quaternionf().rotateX(0.10F);
        graphics.enableScissor(cx - half, cy - half, cx + half, cy + half);
        InventoryScreen.renderEntityInInventory(graphics, cx, cy, scale, offset, flip, pitch, entity);
        graphics.disableScissor();

        int combo = ClientMobKillPopup.combo();
        if (combo >= 2) {
            int textColor = (Math.min(255, (int) (alpha * 255)) << 24) | 0xFFD966;
            graphics.drawString(mc.font, "×" + combo, cx + half + 3, cy + half - 8, textColor, true);
        }
    }

    private static float easeOut(float k) {
        float c = Math.max(0.0F, Math.min(1.0F, k));
        return 1.0F - (1.0F - c) * (1.0F - c);
    }

    private static LivingEntity entityFor(Minecraft mc, ResourceLocation typeId) {
        if (cachedEntity != null && typeId.equals(cachedTypeId)) {
            return cachedEntity;
        }
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(typeId);
        cachedTypeId = typeId;
        cachedEntity = null;
        if (type == null) {
            return null;
        }
        Entity e = type.create(mc.level);
        if (e instanceof LivingEntity living) {
            cachedEntity = living;
        }
        return cachedEntity;
    }
}
