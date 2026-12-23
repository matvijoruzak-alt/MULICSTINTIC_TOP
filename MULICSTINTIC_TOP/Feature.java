package top.mulicstintic;

public enum Feature {
    WATERMARK(Category.HUD, "Водяний знак", true),
    MODULE_LIST(Category.HUD, "Список функцій", true),
    COORDS(Category.HUD, "Координати", true),
    DIRECTION(Category.HUD, "Напрямок", false),
    COMPASS(Category.HUD, "Компас", true),
    SPEED(Category.HUD, "Швидкість", true),
    SPEED_GRAPH(Category.HUD, "Графік швидкості", false),
    FPS_GRAPH(Category.HUD, "Графік FPS", false),
    GAME_TIME(Category.HUD, "Час у світі", false),
    PLAYTIME(Category.HUD, "Час у грі", true),
    SERVER_IP(Category.HUD, "Адреса сервера", true),
    MEMORY(Category.HUD, "Пам'ять", false),
    EFFECTS(Category.HUD, "Ефекти зілля", true),
    NOTIFICATIONS(Category.HUD, "Сповіщення", true),
    BLOCK_INFO(Category.HUD, "Назва блока", true),

    KEYSTROKES(Category.COMBAT, "Клавіші WASD", true),
    CPS(Category.COMBAT, "CPS", true),
    ARMOR(Category.COMBAT, "Броня", true),
    TARGET_HUD(Category.COMBAT, "Панель цілі", true),
    COMBO(Category.COMBAT, "Комбо", true),
    HIT_SOUND(Category.COMBAT, "Звук удару", false),
    LOW_HP(Category.COMBAT, "Мало здоров'я", true),
    ITEM_COUNTS(Category.COMBAT, "Лічильник речей", true),
    HELD_DURABILITY(Category.COMBAT, "Міцність у руці", true),
    INVENTORY(Category.COMBAT, "Інвентар на екрані", false),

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
    ZOOM(Category.OTHER, "Плавний зум (C)", true),
    MAIN_MENU(Category.OTHER, "Своє головне меню", true),
    SERVER_SAFE(Category.OTHER, "Серверний режим", true);

    public enum Category {
        HUD("Інтерфейс"), COMBAT("Бій"), WORLD("Візуали"), OTHER("Інше");

        public final String title;

        Category(String title) {
            this.title = title;
        }
    }

    /** true, коли гравець на сервері. */
    public static boolean onServer;

    public final Category category;
    public final String title;
    public boolean enabled;

    Feature(Category category, String title, boolean enabled) {
        this.category = category;
        this.title = title;
        this.enabled = enabled;
    }

    /** Те, що часто забороняють правила серверів. */
    public boolean restricted() {
        return this == TARGET_HUD || this == TARGET_RING || this == KILL_EFFECT || this == ZOOM;
    }

    public boolean blocked() {
        return restricted() && onServer && SERVER_SAFE.enabled;
    }

    public boolean active() {
        return enabled && !blocked();
    }
}
