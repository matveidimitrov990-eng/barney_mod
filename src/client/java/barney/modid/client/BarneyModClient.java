package com.example.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

public class PanelClickGuiScreen extends Screen {

    // Цветовая палитра (в стиле скриншота)
    private final int PANEL_BG = 0xD9121214;      // Полупрозрачный темно-серый фон колонки
    private final int HEADER_BG = 0xFF0E0E10;     // Чуть более темная шапка категории
    private final int MODULE_BG = 0xFF222225;     // Фон неактивной кнопки модуля
    private final int MODULE_HOVER = 0xFF2C2C30;  // Фон при наведении
    private final int MODULE_ACTIVE = 0xFF3A3A40; // Фон включенного модуля
    private final int TOOLTIP_BG = 0xF00A0A0C;    // Фон всплывающей подсказки

    private final String[] categories = {"Combat", "Movement", "Player", "Misc", "Visuals"};
    private final List<GuiModule> modules = new ArrayList<>();

    public PanelClickGuiScreen() {
        super(Text.literal("Panel ClickGUI"));
        // Заполнение модулями по аналогии со скриншотом
        modules.add(new GuiModule("Aura", "Combat", "Автоматически атакует вражеских игроков", true, true));
        modules.add(new GuiModule("Auto Totem", "Combat", "Автоматически берет тотем в левую руку", false, true));
        modules.add(new GuiModule("Auto Swap", "Combat", "Быстрая смена предметов", false, true));
        modules.add(new GuiModule("Anti Bot", "Combat", "Игнорирует ботов античита", true, false));

        modules.add(new GuiModule("No Slow", "Movement", "Убирает замедление при использовании предметов", true, true));
        modules.add(new GuiModule("Gui Move", "Movement", "Позволяет двигаться с открытым инвентарем", true, false));
        modules.add(new GuiModule("Auto Sprint", "Movement", "Автоматический бег", true, true));

        modules.add(new GuiModule("Click Pearl", "Player", "Бросок перла по нажатию кнопки", false, true));
        modules.add(new GuiModule("FreeCam", "Player", "Свободный полет камеры", false, true));

        modules.add(new GuiModule("Client Sounds", "Misc", "Звуки при переключении функций", true, false));
        modules.add(new GuiModule("Auto Fish", "Misc", "Автоматическая рыбалка", false, false));

        modules.add(new GuiModule("Name Tags", "Visuals", "Улучшенное отображение ников", true, false));
        modules.add(new GuiModule("Item ESP", "Visuals", "Подсветка выброшенных предметов", true, false));
        modules.add(new GuiModule("Swing Animations", "Visuals", "Кастомные анимации взмаха руки", true, true));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Легкое затемнение экрана
        context.fill(0, 0, this.width, this.height, 0x40000000);

        int panelWidth = 105;
        int panelHeight = 230;
        int spacing = 8;

        // Центрирование всех 5 колонок по горизонтали и вертикали
        int totalWidth = (panelWidth * categories.length) + (spacing * (categories.length - 1));
        int startX = (this.width - totalWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        GuiModule hoveredModule = null;

        for (int i = 0; i < categories.length; i++) {
            String category = categories[i];
            int panelX = startX + i * (panelWidth + spacing);

            // 1. Основной фон колонки
            context.fill(panelX, startY, panelX + panelWidth, startY + panelHeight, PANEL_BG);

            // 2. Шапка колонки и название категории по центру
            context.fill(panelX, startY, panelX + panelWidth, startY + 20, HEADER_BG);
            int titleWidth = this.textRenderer.getWidth(category);
            context.drawTextWithShadow(this.textRenderer, category, panelX + (panelWidth - titleWidth) / 2, startY + 6, 0xFFFFFFFF);

            // 3. Отрисовка кнопок модулей внутри колонки
            int modY = startY + 25;
            int modHeight = 16;
            int modPadding = 5;for (GuiModule mod : modules) {
                if (!mod.category.equals(category)) continue;

                int modX = panelX + modPadding;
                int modW = panelWidth - (modPadding * 2);

                boolean isHovered = mouseX >= modX && mouseX <= modX + modW && mouseY >= modY && mouseY <= modY + modHeight;
                if (isHovered) {
                    hoveredModule = mod;
                }

                // Выбор цвета кнопки
                int btnColor = mod.enabled ? MODULE_ACTIVE : (isHovered ? MODULE_HOVER : MODULE_BG);
                context.fill(modX, modY, modX + modW, modY + modHeight, btnColor);

                // Левая полоска-индикатор, если модуль включен
                if (mod.enabled) {
                    context.fill(modX, modY, modX + 2, modY + modHeight, 0xFFFFFFFF);
                }

                // Название модуля
                int textColor = mod.enabled ? 0xFFFFFFFF : 0xFFB0B0B5;
                context.drawTextWithShadow(this.textRenderer, mod.name, modX + 5, modY + 4, textColor);

                // Стрелка ">" справа, если у модуля есть настройки
                if (mod.hasSettings) {
                    context.drawTextWithShadow(this.textRenderer, ">", modX + modW - 8, modY + 4, 0xFF888890);
                }

                modY += modHeight + 3; // Отступ между кнопками
            }
        }

        // 4. Отрисовка всплывающей подсказки (Tooltip) поверх всех окон
        if (hoveredModule != null && !hoveredModule.description.isEmpty()) {
            int descWidth = this.textRenderer.getWidth(hoveredModule.description);
            int tipX = mouseX + 8;
            int tipY = mouseY - 12;

            context.fill(tipX - 3, tipY - 3, tipX + descWidth + 3, tipY + 11, TOOLTIP_BG);
            context.drawTextWithShadow(this.textRenderer, hoveredModule.description, tipX, tipY, 0xFFFFFFFF);
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelWidth = 105;
        int panelHeight = 230;
        int spacing = 8;
        int totalWidth = (panelWidth * categories.length) + (spacing * (categories.length - 1));
        int startX = (this.width - totalWidth) / 2;
        int startY = (this.height - panelHeight) / 2;

        for (int i = 0; i < categories.length; i++) {
            String category = categories[i];
            int panelX = startX + i * (panelWidth + spacing);
            int modY = startY + 25;
            int modHeight = 16;
            int modPadding = 5;

            for (GuiModule mod : modules) {
                if (!mod.category.equals(category)) continue;

                int modX = panelX + modPadding;
                int modW = panelWidth - (modPadding * 2);

                if (mouseX >= modX && mouseX <= modX + modW && mouseY >= modY && mouseY <= modY + modHeight) {
                    if (button == 0) { // ЛКМ — вкл/выкл модуля
                        mod.enabled = !mod.enabled;
                    } else if (button == 1 && mod.hasSettings) { // ПКМ — открытие настроек
                        mod.expanded = !mod.expanded;
                    }
                    return true;
                }
                modY += modHeight + 3;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private static class GuiModule {
        String name;
        String category;
        String description;
        boolean enabled;
        boolean hasSettings;
        boolean expanded = false;

        GuiModule(String name, String category, String description, boolean enabled, boolean hasSettings) {
            this.name = name;
            this.category = category;
            this.description = description;
            this.enabled = enabled;
            this.hasSettings = hasSettings;
        }
    }
}
