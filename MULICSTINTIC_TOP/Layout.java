package top.mulicstintic;

import net.minecraft.client.gui.DrawContext;

/** Позиції елементів HUD: зсув від стандартного місця. */
public enum Layout {
    MARK("Водяной знак"), INFO("Информация"), EFFECTS("Эффекты"), KEYS("Клавиши"), ARMOR("Броня"),
    MODULES("Список функций"), TARGET("Панель цели"), TOP("Компас и графики"), ITEMS("Предметы"),
    DURA("Прочность"), PVP("PvP подсказки"), INVENTORY("Инвентарь"), HEALTH("Здоровье"), CLOCK("Часы");

    public final String title;
    public int x, y;

    Layout(String title) {
        this.title = title;
    }

    /** Приблизна область елемента на стандартному місці: x, y, ширина, висота. */
    public int[] base(int w, int h) {
        return switch (this) {
            case MARK -> new int[]{4, 4, 220, 16};
            case INFO -> new int[]{2, 24, 130, 100};
            case EFFECTS -> new int[]{2, h / 2 - 40, 130, 48};
            case KEYS -> new int[]{4, h - 92, 68, 80};
            case ARMOR -> new int[]{w - 50, h - 90, 46, 72};
            case MODULES -> new int[]{w - 110, 4, 106, 140};
            case TARGET -> new int[]{w / 2 + 18, h / 2 + 14, 132, 38};
            case TOP -> new int[]{w / 2 - 80, 4, 160, 32};
            case ITEMS -> new int[]{w / 2 + 100, h - 20, 88, 18};
            case PVP -> new int[]{w / 2 - 80, h / 2 + 40, 160, 40};
            case DURA -> new int[]{w / 2 - 190, h - 16, 60, 12};
            case INVENTORY -> new int[]{w - 171, h - 159, 168, 60};
            case HEALTH -> new int[]{w / 2 - 60, h - 68, 120, 8};
            case CLOCK -> new int[]{w / 2 - 45, h / 4, 90, 28};
        };
    }

    public void push(DrawContext ctx) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate((float) x, (float) y);
    }

    public static void pop(DrawContext ctx) {
        ctx.getMatrices().popMatrix();
    }
}
