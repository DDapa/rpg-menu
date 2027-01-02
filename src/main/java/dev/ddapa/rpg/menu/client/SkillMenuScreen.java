package dev.ddapa.rpg.menu.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.lang.reflect.Method;
import java.util.Map;

public final class SkillMenuScreen extends Screen {
    private static final int PANEL = 0xF01B1714;
    private static final int BORDER = 0xFFE0B75C;
    private static final int TEXT = 0xFFF2E5C8;
    private int selected = 0;

    private static final String[][] IDS = {
        {"warrior_power_strike", "warrior_iron_will", "warrior_blade_whirlwind"},
        {"archer_quick_shot", "archer_piercing_arrow", "archer_arrow_rain"},
        {"priest_light_heal", "priest_holy_shield", "priest_light_judgement"}
    };
    private static final String[][] NAMES = {
        {"Мощный удар", "Железная воля", "Вихрь клинков"},
        {"Быстрый выстрел", "Пронзающая стрела", "Дождь стрел"},
        {"Свет исцеления", "Священный щит", "Кара света"}
    };
    private static final String[][] DESCRIPTIONS = {
        {"Усиленный удар по противнику.", "Временно снижает получаемый урон.", "Наносит урон противникам вокруг."},
        {"Усиленный выстрел из лука.", "Поражает несколько целей.", "Обстреливает область стрелами."},
        {"Восстанавливает здоровье.", "Создаёт защитный барьер.", "Поражает врагов светлой магией."}
    };

    public SkillMenuScreen() { super(new TextComponent("Навыки")); }

    private static String syncedClass() {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return (String) data.getMethod("classId").invoke(null);
        } catch (ReflectiveOperationException ignored) { return ""; }
    }
    private static int spirit() {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return (Integer) data.getMethod("spirit").invoke(null);
        } catch (ReflectiveOperationException ignored) { return -1; }
    }
    private static int skillLevel(String id) {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return (Integer) data.getMethod("level", String.class).invoke(null, id);
        } catch (ReflectiveOperationException ignored) { return 0; }
    }
    private static int currentMana() {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return (Integer) data.getMethod("mana").invoke(null);
        } catch (ReflectiveOperationException ignored) { return -1; }
    }
    private static int maximumMana() {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return (Integer) data.getMethod("maxMana").invoke(null);
        } catch (ReflectiveOperationException ignored) { return -1; }
    }
    private int classIndex() {
        String id = syncedClass();
        if ("archer".equals(id)) return 1;
        if ("priest".equals(id)) return 2;
        return 0;
    }

    @Override protected void init() {
        int start = (width - 352) / 2;
        for (int i = 0; i < 3; i++) {
            final int index = i;
            addRenderableWidget(new Button(start + i * 120, 42, 112, 42,
                new TextComponent(""), button -> selected = index));
        }
        for (int slot = 1; slot <= 3; slot++) {
            final int targetSlot = slot;
            addRenderableWidget(new Button(width / 2 - 150 + (slot - 1) * 100, height - 68, 96, 20,
                    new TextComponent("В слот " + slot), button -> {
                        if (minecraft != null && minecraft.player != null && skillLevel(IDS[classIndex()][selected]) > 0)
                            minecraft.player.chat("/rpgskills assign " + targetSlot + " " + IDS[classIndex()][selected]);
                    }));
        }
        addRenderableWidget(new Button(width / 2 - 60, height - 42, 120, 20,
            new TextComponent("Улучшить"), button -> {
                if (minecraft != null && minecraft.player != null && !syncedClass().isEmpty())
                    minecraft.player.chat("/rpgskills upgrade " + IDS[classIndex()][selected]);
            }));
        addRenderableWidget(new Button(width - 82, 8, 74, 20,
            new TextComponent("Закрыть"), button -> onClose()));
    }

    @Override public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        int cls = classIndex();
        int left = width / 2 - 190, top = 24, pw = 380, ph = height - 76;
        fill(pose, left, top, left + pw, top + ph, PANEL);
        outline(pose, left, top, pw, ph);
        drawCenteredString(pose, font, title, width / 2, 12, TEXT);

        int start = (width - 352) / 2;
        for (int i = 0; i < 3; i++) {
            int x = start + i * 120, y = 42;
            fill(pose, x, y, x + 112, y + 42, i == selected ? 0xFF51402A : 0xFF30271F);
            outline(pose, x, y, 112, 42);

        }

        int infoY = 100;
        fill(pose, left + 12, infoY, left + 180, height - 58, 0xD92A211A);
        outline(pose, left + 12, infoY, 168, height - infoY - 70);
        fill(pose, left + 190, infoY, left + pw - 12, height - 58, 0xD92A211A);
        outline(pose, left + 190, infoY, pw - 202, height - infoY - 70);
        String id = IDS[cls][selected];
        int level = skillLevel(id);
        font.draw(pose, "Описание навыка", left + 22, infoY + 12, BORDER);
        font.draw(pose, NAMES[cls][selected], left + 22, infoY + 30, TEXT);
        font.drawWordWrap(new TextComponent(DESCRIPTIONS[cls][selected]), left + 22, infoY + 48, 148, TEXT);
        font.draw(pose, "Характеристики", left + 200, infoY + 12, BORDER);
        font.draw(pose, "Текущий уровень: " + level, left + 200, infoY + 34, TEXT);
        font.draw(pose, "Следующий уровень: " + Math.min(10, level + 1), left + 200, infoY + 50, TEXT);
        int balance = spirit();
        font.draw(pose, "Дух: " + (balance < 0 ? "нет связи" : balance), left + 200, infoY + 78, 0xFF8FC6F4);
        double currentPower = skillPower(id, Math.max(1, level));
        double nextPower = skillPower(id, Math.min(10, Math.max(1, level + 1)));
        String powerLabel = skillPowerLabel(id);
        font.draw(pose, powerLabel + ": " + (level == 0 ? "—" : formatPower(currentPower)),
                left + 200, infoY + 104, 0xFFBBAA8B);
        font.draw(pose, "После улучшения: " + formatPower(nextPower),
                left + 200, infoY + 118, 0xFFBBAA8B);
        int cost = skillInt(id, "manaCost");
        int mana = currentMana();
        int maxMana = maximumMana();
        String manaState = mana < 0 || maxMana < 1 ? "нет связи"
                : mana + "/" + maxMana + (mana >= cost ? " — достаточно" : " — не хватает");
        font.draw(pose, "Стоимость маны: " + cost + " | Сейчас: " + manaState,
                left + 200, infoY + 132, mana >= cost ? 0xFF8FC6F4 : 0xFFE08070);
        long remaining = cooldownRemaining(id);
        String cooldownText = remaining > 0
                ? "Осталось: " + String.format(java.util.Locale.ROOT, "%.1f", remaining / 1000.0D) + " сек."
                : (remaining < 0 ? "Перезарядка: нет связи" : "Готово к использованию");
        font.draw(pose, "Перезарядка: " + skillInt(id, "cooldownSeconds") + " сек.",
                left + 200, infoY + 146, 0xFFBBAA8B);
        font.draw(pose, cooldownText, left + 200, infoY + 160,
                remaining > 0 ? 0xFFE08070 : 0xFF8FD69A);
        super.render(pose, mouseX, mouseY, partialTick);
        for (int i = 0; i < 3; i++) {
            int x = start + i * 120, y = 42;
            minecraft.getItemRenderer().renderAndDecorateItem(skillIcon(cls, i), x + 7, y + 12);
            font.draw(pose, NAMES[cls][i], x + 29, y + 8, TEXT);
            font.draw(pose, "Ур. " + skillLevel(IDS[cls][i]), x + 29, y + 24, 0xFFBBAA8B);
            if (isAssigned(i + 1, IDS[cls][i])) font.draw(pose, "СЛОТ", x + 78, y + 24, 0xFF8FD69A);
        }
    }

    private static ItemStack skillIcon(int classIndex, int slot) {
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

    private static void outline(PoseStack pose, int x, int y, int w, int h) {
        fill(pose, x, y, x + w, y + 1, BORDER);
        fill(pose, x, y + h - 1, x + w, y + h, BORDER);
        fill(pose, x, y, x + 1, y + h, BORDER);
        fill(pose, x + w - 1, y, x + w, y + h, BORDER);
    }
    private static double skillPower(String id, int level) {
        try {
            Class<?> catalog = Class.forName("ru.ddapa.rpgskills.skill.SkillCatalog");
            Object definition = catalog.getMethod("get", String.class).invoke(null, id);
            if (definition == null) return 0.0D;
            return ((Number) definition.getClass().getMethod("powerAt", int.class).invoke(definition, level)).doubleValue();
        } catch (ReflectiveOperationException | ClassCastException ignored) { return 0.0D; }
    }

    private static boolean isAssigned(int slot, String id) {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return id.equals(data.getMethod("assignedSkill", int.class).invoke(null, slot));
        } catch (ReflectiveOperationException ignored) { return false; }
    }

    private static long cooldownRemaining(String id) {
        try {
            Class<?> data = Class.forName("ru.ddapa.rpgskills.client.SkillClientData");
            return ((Number) data.getMethod("cooldownRemaining", String.class).invoke(null, id)).longValue();
        } catch (ReflectiveOperationException | ClassCastException ignored) { return -1L; }
    }

    private static int skillInt(String id, String method) {
        try {
            Class<?> catalog = Class.forName("ru.ddapa.rpgskills.skill.SkillCatalog");
            Object definition = catalog.getMethod("get", String.class).invoke(null, id);
            if (definition == null) return 0;
            return ((Number) definition.getClass().getMethod(method).invoke(definition)).intValue();
        } catch (ReflectiveOperationException | ClassCastException ignored) { return 0; }
    }

    private static String skillPowerLabel(String id) {
        if (id.contains("heal")) return "Исцеление";
        if (id.contains("iron_will") || id.contains("holy_shield")) return "Длительность эффекта";
        return "Урон";
    }

    private static String formatPower(double value) {
        return value == Math.rint(value) ? Integer.toString((int) value) : String.format(java.util.Locale.ROOT, "%.1f", value);
    }

    @Override public boolean isPauseScreen() { return false; }
}