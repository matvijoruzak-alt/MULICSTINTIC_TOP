package top.mulicstintic;

public enum Feature {
    WATERMARK("Водяний знак", true),
    MODULE_LIST("Список функцій", true),
    FPS("FPS", true),
    PING("Пінг", true),
    COORDS("Координати", true),
    DIRECTION("Напрямок", true),
    SPEED("Швидкість", true),
    CLOCK("Годинник", true),
    GAME_TIME("Час у світі", false),
    KEYSTROKES("Клавіші WASD", true),
    CPS("CPS", true),
    ARMOR("Броня", true),
    EFFECTS("Ефекти зілля", true),
    TARGET_HUD("Панель цілі", true),
    CROSSHAIR("Свій приціл", false),
    VIGNETTE("Кольорова рамка", false),
    CHINA_HAT("Капелюх з часток", true),
    HALO("Німб", false),
    TRAIL("Слід за гравцем", true),
    AURA("Аура", false),
    HIT_PARTICLES("Частки при ударі", true),
    ZOOM("Зум (клавіша C)", true);

    public final String title;
    public boolean enabled;

    Feature(String title, boolean enabled) {
        this.title = title;
        this.enabled = enabled;
    }
}
