package dev.ddapa.rpg.menu.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class SkillMenuScreen extends Screen {
    private static final int PANEL = 0xF01B1714;
    private static final int BORDER = 0xFFE0B75C;
    private static final int TEXT = 0xFFF2E5C8;
    private int selected = 0;

    private static final String[] NAMES = {"Навык 1", "Навык 2", "Навык 3"};
    private static final String[] DESCRIPTIONS = {
        "Выбери навык, чтобы увидеть его описание и параметры.",
        "Здесь будет описание второго навыка твоего класса.",
        "Здесь будет описание третьего навыка твоего класса."
    };

    public SkillMenuScreen() {
        super(Component.literal("Навыки"));
    }

    @Override
    protected void init() {
        int cardWidth = 112;
        int gap = 8;
        int total = cardWidth * 3 + gap * 2;
        int start = (this.width - total) / 2;
        for (int i = 0; i < 3; i++) {
            final int index = i;
            addRenderableWidget(new Button(start + i * (cardWidth + gap), 42, cardWidth, 42,
                Component.literal(NAMES[i]), button -> selected = index));
        }
        addRenderableWidget(new Button(this.width / 2 - 60, this.height - 42, 120, 20,
            Component.literal("Улучшить"), button -> {
                if (minecraft != null && minecraft.player != null) {
                    minecraft.player.connection.sendCommand("rpgskills status");
                }
            }));
        addRenderableWidget(new Button(this.width - 82, 8, 74, 20,
            Component.literal("Закрыть"), button -> onClose()));
    }

    @Override
    public void render(PoseStack pose, int mouseX, int mouseY, float partialTick) {
        renderBackground(pose);
        int left = width / 2 - 190;
        int top = 24;
        int panelWidth = 380;
        int panelHeight = height - 76;
        fill(pose, left, top, left + panelWidth, top + panelHeight, PANEL);
        outline(pose, left, top, panelWidth, panelHeight);
        drawCenteredString(pose, font, title, width / 2, 12, TEXT);

        int cardWidth = 112;
        int gap = 8;
        int start = (width - (cardWidth * 3 + gap * 2)) / 2;
        for (int i = 0; i < 3; i++) {
            int x = start + i * (cardWidth + gap);
            int y = 42;
            fill(pose, x, y, x + cardWidth, y + 42, i == selected ? 0xFF51402A : 0xFF30271F);
            outline(pose, x, y, cardWidth, 42);
            drawCenteredString(pose, font, NAMES[i], x + cardWidth / 2, y + 15, TEXT);
        }

        int infoY = 100;
        fill(pose, left + 12, infoY, left + 180, height - 58, 0xD92A211A);
        outline(pose, left + 12, infoY, 168, height - infoY - 70);
        fill(pose, left + 190, infoY, left + panelWidth - 12, height - 58, 0xD92A211A);
        outline(pose, left + 190, infoY, panelWidth - 202, height - infoY - 70);

        font.draw(pose, "Описание навыка", left + 22, infoY + 12, BORDER);
        font.drawWordWrap(Component.literal(DESCRIPTIONS[selected]), left + 22, infoY + 32, 148, TEXT);
        font.draw(pose, "Характеристики", left + 200, infoY + 12, BORDER);
        font.draw(pose, "Текущий урон: —", left + 200, infoY + 34, TEXT);
        font.draw(pose, "После улучшения: —", left + 200, infoY + 50, TEXT);
        font.draw(pose, "Стоимость: дух", left + 200, infoY + 78, 0xFF8FC6F4);
        font.draw(pose, "Данные навыков подключаются", left + 200, infoY + 104, 0xFFBBAA8B);
        font.draw(pose, "к серверной синхронизации.", left + 200, infoY + 118, 0xFFBBAA8B);
        super.render(pose, mouseX, mouseY, partialTick);
    }

    private static void outline(PoseStack pose, int x, int y, int w, int h) {
        fill(pose, x, y, x + w, y + 1, BORDER);
        fill(pose, x, y + h - 1, x + w, y + h, BORDER);
        fill(pose, x, y, x + 1, y + h, BORDER);
        fill(pose, x + w - 1, y, x + w, y + h, BORDER);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
