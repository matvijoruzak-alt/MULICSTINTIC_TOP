package top.mulicstintic;

public enum Feature {
    WATERMARK(Category.HUD, "Водяний знак", true),
    MODULE_LIST(Category.HUD, "Список функцій", true),
    COORDS(Category.HUD, "Координати", true),
    DIRECTION(Category.HUD, "Напрямок", false),
    SPEED(Category.HUD, "Швидкість", true),
    GAME_TIME(Category.HUD, "Час у світі", false),
    KEYSTROKES(Category.HUD, "Клавіші WASD", true),
    CPS(Category.HUD, "CPS", true),
    ARMOR(Category.HUD, "Броня", true),
    EFFECTS(Category.HUD, "Ефекти зілля", true),
    TARGET_HUD(Category.HUD, "Панель цілі", true),
    NOTIFICATIONS(Category.HUD, "Сповіщення", true),

    CHINA_HAT(Category.WORLD, "Капелюх", true),
    HALO(Category.WORLD, "Німб", false),
    WINGS(Category.WORLD, "Крила", true),
    TRAIL(Category.WORLD, "Слід", true),
    AURA(Category.WORLD, "Аура", false),
    JUMP_CIRCLES(Category.WORLD, "Кола стрибка", true),
    TARGET_RING(Category.WORLD, "Кільце цілі", true),
    HIT_PARTICLES(Category.WORLD, "Частки удару", true),
    KILL_EFFECT(Category.WORLD, "Ефект перемоги", true),

    CROSSHAIR(Category.OTHER, "Свій приціл", true),
    VIGNETTE(Category.OTHER, "Кольорова рамка", false),
    ZOOM(Category.OTHER, "Плавний зум (C)", true);

    public enum Category {
        HUD("Інтерфейс"), WORLD("Візуали"), OTHER("Інше");

        public final String title;

        Category(String title) {
            this.title = title;
        }
    }

    public final Category category;
    public final String title;
    public boolean enabled;

    Feature(Category category, String title, boolean enabled) {
        this.category = category;
        this.title = title;
        this.enabled = enabled;
    }
}
