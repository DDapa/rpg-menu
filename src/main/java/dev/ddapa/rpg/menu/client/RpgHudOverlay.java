package dev.ddapa.rpg.menu.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RpgHudOverlay {
    private static final int PANEL = 0xD91B1714;
    private static final int BORDER = 0xFF8C7047;
    private static final int INNER = 0xFF30271F;
    private static final int GOLD = 0xFFE0B75C;

    private RpgHudOverlay() {}

    @SubscribeEvent
    public static void hideVanillaHud(RenderGameOverlayEvent.Pre event) {
        String type = event.getType().name();
        if ("HOTBAR".equals(type) || "HEALTH".equals(type)
                || "FOOD".equals(type) || "EXPERIENCE".equals(type)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void renderHud(RenderGameOverlayEvent.Post event) {
        if (!"ALL".equals(event.getType().name())) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui) return;
        PoseStack pose = event.getMatrixStack();
        int width = event.getWindow().getGuiScaledWidth();
        int height = event.getWindow().getGuiScaledHeight();
        drawCharacterPanel(mc, pose, player);
        drawBottomHud(mc, pose, player, width, height);
    }

    private static void drawCharacterPanel(Minecraft mc, PoseStack pose, Player player) {
        int x = 10, y = 10;
        panel(pose, x, y, 184, 66);
        if (player instanceof AbstractClientPlayer) {
            AbstractClientPlayer clientPlayer = (AbstractClientPlayer) player;
            RenderSystem.setShaderTexture(0, clientPlayer.getSkinTextureLocation());
            GuiComponent.blit(pose, x + 7, y + 7, 8, 8, 8, 8, 64, 64);
            GuiComponent.blit(pose, x + 7, y + 7, 40, 8, 8, 8, 64, 64);
            border(pose, x + 6, y + 6, 26, 26);
        }
        mc.font.draw(pose, trim(mc, player.getName().getString(), 125), x + 38, y + 7, 0xFFF4E7C8);
        int rpgLevel = syncedInt("characterLevel", -1);
        float rpgProgress = syncedFloat("characterExperienceProgress", -1.0F);
        mc.font.draw(pose, "Уровень " + (rpgLevel < 1 ? "—" : rpgLevel), x + 38, y + 20, GOLD);
        int barX = x + 38, barY = y + 38;
        bar(pose, barX, barY, 137, 7, Math.max(0.0F, rpgProgress), 0xFF5C9B42);
        mc.font.draw(pose, rpgProgress < 0.0F ? "Опыт RPG: нет связи" : "Опыт RPG", barX, y + 49, 0xFFBBAA8B);
        int hunger = player.getFoodData().getFoodLevel();
        for (int i = 0; i < 10; i++) drawMeat(pose, x + 38 + i * 13, y + 51, i * 2 < hunger);
    }

    private static void drawBottomHud(Minecraft mc, PoseStack pose, Player player, int width, int height) {
        int center = width / 2, slotSize = 22, gap = 2;
        int total = 9 * slotSize + 8 * gap;
        int startX = center - total / 2, hotbarY = height - 31;
        int healthX = startX - 120, manaX = startX + total + 12;
        drawStatusBar(mc, pose, healthX, hotbarY - 38, 104, "Здоровье",
                player.getHealth() / Math.max(1.0F, player.getMaxHealth()), 0xFFB83B3B);
        int mana = syncedInt("mana", -1), maxMana = syncedInt("maxMana", -1);
        float manaProgress = maxMana > 0 && mana >= 0 ? (float) mana / (float) maxMana : 0.0F;
        String manaLabel = mana < 0 || maxMana < 1 ? "Мана: нет связи" : "Мана: " + mana + "/" + maxMana;
        drawStatusBar(mc, pose, manaX, hotbarY - 38, 104, manaLabel, manaProgress, 0xFF397ACB);
        int skillStart = center - 39;
        String[][] skillIds = {
                {"warrior_power_strike", "warrior_iron_will", "warrior_blade_whirlwind"},
                {"archer_quick_shot", "archer_piercing_arrow", "archer_arrow_rain"},
                {"priest_light_heal", "priest_holy_shield", "priest_light_judgement"}
        };
        String classId = syncedString("classId", "");
        int classIndex = "archer".equals(classId) ? 1 : ("priest".equals(classId) ? 2 : 0);
        for (int i = 0; i < 3; i++) {
            int sx = skillStart + i * 27, sy = hotbarY - 38;
            panel(pose, sx, sy, 24, 24);
            String assignedId = syncedSlotSkill(i + 1);
            String skillId = assignedId.isEmpty() ? skillIds[classIndex][i] : assignedId;
            long remaining = syncedLong("cooldownRemaining", skillId);
            if (remaining > 0L) {
                GuiComponent.fill(pose, sx + 2, sy + 2, sx + 22, sy + 22, 0xB9000000);
                String seconds = String.format(java.util.Locale.ROOT, "%.1f", remaining / 1000.0D);
                mc.font.draw(pose, seconds, sx + (24 - mc.font.width(seconds)) / 2, sy + 7, 0xFFFFD477);
            } else {
                mc.getItemRenderer().renderAndDecorateItem(skillIcon(skillId, classIndex, i), sx + 4, sy + 4);
            }
            mc.font.draw(pose, Integer.toString(i + 1), sx + 8, sy + 15, 0xFFE8D8B8);
        }
        for (int i = 0; i < 9; i++) {
            int sx = startX + i * (slotSize + gap);
            boolean selected = player.getInventory().selected == i;
            panel(pose, sx, hotbarY, slotSize, slotSize);
            if (selected) {
                border(pose, sx - 1, hotbarY - 1, slotSize + 2, slotSize + 2);
                GuiComponent.fill(pose, sx + 2, hotbarY + 2, sx + slotSize - 2, hotbarY + 3, 0xFFE8C36A);
            } else GuiComponent.fill(pose, sx + 1, hotbarY + 1, sx + slotSize - 1, hotbarY + 2, 0xFF5C4B37);
            ItemStack stack = player.getInventory().items.get(i);
            if (!stack.isEmpty()) {
                mc.getItemRenderer().renderAndDecorateItem(stack, sx + 3, hotbarY + 3);
                mc.getItemRenderer().renderGuiItemDecorations(mc.font, stack, sx + 3, hotbarY + 3, null);
            }
        }
    }

    private static void drawStatusBar(Minecraft mc, PoseStack pose, int x, int y, int w,
                                      String label, float value, int color) {
        panel(pose, x, y, w, 31);
        mc.font.draw(pose, label, x + 5, y + 3, 0xFFF1E4C9);
        bar(pose, x + 5, y + 17, w - 10, 8, value, color);
    }
    private static void drawMeat(PoseStack pose, int x, int y, boolean filled) {
        int meat = filled ? 0xFFB65A38 : 0xFF59453A;
        GuiComponent.fill(pose, x + 3, y + 1, x + 9, y + 5, meat);
        GuiComponent.fill(pose, x + 1, y + 3, x + 7, y + 7, meat);
        GuiComponent.fill(pose, x + 5, y + 5, x + 9, y + 8, filled ? 0xFFE1B37A : 0xFF76604D);
        GuiComponent.fill(pose, x + 7, y, x + 10, y + 3, filled ? 0xFFE1B37A : 0xFF76604D);
    }
    private static void bar(PoseStack pose, int x, int y, int w, int h, float progress, int color) {
        GuiComponent.fill(pose, x, y, x + w, y + h, 0xFF171411);
        GuiComponent.fill(pose, x + 1, y + 1, x + w - 1, y + h - 1, 0xFF44382B);
        int filled = Math.max(0, Math.min(w - 2, Math.round((w - 2) * progress)));
        if (filled > 0) GuiComponent.fill(pose, x + 1, y + 1, x + 1 + filled, y + h - 1, color);
    }
    private static void panel(PoseStack pose, int x, int y, int w, int h) {
        GuiComponent.fill(pose, x, y, x + w, y + h, PANEL);
        border(pose, x, y, w, h);
        GuiComponent.fill(pose, x + 2, y + 2, x + w - 2, y + h - 2, INNER);
    }
    private static void border(PoseStack pose, int x, int y, int w, int h) {
        GuiComponent.fill(pose, x, y, x + w, y + 1, BORDER);
        GuiComponent.fill(pose, x, y + h - 1, x + w, y + h, BORDER);
        GuiComponent.fill(pose, x, y, x + 1, y + h, BORDER);
        GuiComponent.fill(pose, x + w - 1, y, x + w, y + h, BORDER);
    }
    private static String syncedSlotSkill(int slot) {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return (String) data.getMethod("assignedSkill", int.class).invoke(null, slot);
        } catch (ReflectiveOperationException ignored) { return ""; }
    }

    private static ItemStack skillIcon(String skillId, int classIndex, int slot) {
        if (skillId.contains("power_strike") || skillId.contains("blade_whirlwind")) return new ItemStack(Items.IRON_SWORD);
        if (skillId.contains("iron_will") || skillId.contains("holy_shield")) return new ItemStack(Items.SHIELD);
        if (skillId.contains("quick_shot")) return new ItemStack(Items.BOW);
        if (skillId.contains("piercing_arrow")) return new ItemStack(Items.ARROW);
        if (skillId.contains("arrow_rain")) return new ItemStack(Items.SPECTRAL_ARROW);
        if (skillId.contains("light_heal")) return new ItemStack(Items.GOLDEN_APPLE);
        if (skillId.contains("light_judgement")) return new ItemStack(Items.GLOWSTONE_DUST);
        if (classIndex == 1) {
            switch (slot) {
                case 0: return new ItemStack(Items.BOW);
                case 1: return new ItemStack(Items.ARROW);
                default: return new ItemStack(Items.SPECTRAL_ARROW);
            }
        }
        if (classIndex == 2) {
            switch (slot) {
                case 0: return new ItemStack(Items.GOLDEN_APPLE);
                case 1: return new ItemStack(Items.SHIELD);
                default: return new ItemStack(Items.GLOWSTONE_DUST);
            }
        }
        switch (slot) {
            case 0: return new ItemStack(Items.IRON_SWORD);
            case 1: return new ItemStack(Items.SHIELD);
            default: return new ItemStack(Items.DIAMOND_SWORD);
        }
    }

    private static int syncedInt(String method, int fallback) {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return ((Number) data.getMethod(method).invoke(null)).intValue();
        } catch (ReflectiveOperationException | ClassCastException ignored) { return fallback; }
    }
    private static float syncedFloat(String method, float fallback) {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return ((Number) data.getMethod(method).invoke(null)).floatValue();
        } catch (ReflectiveOperationException | ClassCastException ignored) { return fallback; }
    }
    private static String syncedString(String method, String fallback) {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return (String) data.getMethod(method).invoke(null);
        } catch (ReflectiveOperationException | ClassCastException ignored) { return fallback; }
    }
    private static long syncedLong(String method, String skillId) {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return ((Number) data.getMethod(method, String.class).invoke(null, skillId)).longValue();
        } catch (ReflectiveOperationException | ClassCastException ignored) { return 0L; }
    }
    private static String trim(Minecraft mc, String text, int maxWidth) {
        return mc.font.width(text) <= maxWidth ? text : mc.font.plainSubstrByWidth(text, maxWidth - 8) + "...";
    }
}
