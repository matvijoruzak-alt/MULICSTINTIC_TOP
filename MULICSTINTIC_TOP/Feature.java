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
    SERVER_SAFE(Category.OTHER, "Серверний режим", true),

    BIOME(Category.INFO, "Біом", false),
    DIMENSION(Category.INFO, "Вимір", false),
    CHUNK(Category.INFO, "Чанк", false),
    ANGLES(Category.INFO, "Кути огляду", false),
    BLOCK_UNDER(Category.INFO, "Блок під ногами", false),
    LIGHT(Category.INFO, "Рівень світла", false),
    DAY(Category.INFO, "День у світі", false),
    HEALTH(Category.INFO, "Здоров'я", false),
    HUNGER(Category.INFO, "Ситість", false),
    ARMOR_POINTS(Category.INFO, "Очки броні", false),
    XP_LEVEL(Category.INFO, "Рівень досвіду", false),
    AIR(Category.INFO, "Повітря", false),
    DATE(Category.INFO, "Дата", false),
    ONLINE(Category.INFO, "Гравців онлайн", false),
    DISTANCE(Category.INFO, "Пройдена відстань", false),
    MAX_SPEED(Category.INFO, "Макс. швидкість", false),
    VERTICAL(Category.INFO, "Верт. швидкість", false),
    NETHER_COORDS(Category.INFO, "Коорд. Незеру", false),
    FPS_STATS(Category.INFO, "Мін./сер. FPS", false),
    JUMPS(Category.INFO, "Лічильник стрибків", false),
    HITS(Category.INFO, "Лічильник ударів", false),
    FREE_SLOTS(Category.INFO, "Вільні слоти", false),
    HELD_NAME(Category.INFO, "Предмет у руці", false),
    SNOW(Category.PARTICLES, "Снігопад", false),
    CHERRY(Category.PARTICLES, "Пелюстки вишні", false),
    HEARTS(Category.PARTICLES, "Сердечка", false),
    NOTES(Category.PARTICLES, "Нотки", false),
    FLAME_TRAIL(Category.PARTICLES, "Вогняний слід", false),
    SOUL_TRAIL(Category.PARTICLES, "Слід душ", false),
    SPARKS(Category.PARTICLES, "Іскри", false),
    RUNES(Category.PARTICLES, "Руни", false),
    PORTAL(Category.PARTICLES, "Портальна аура", false),
    STARS(Category.PARTICLES, "Зірки", false),
    GLOW(Category.PARTICLES, "Сяйво", false),
    WAX(Category.PARTICLES, "Блискітки", false),
    CLOUD_STEPS(Category.PARTICLES, "Хмарки під ногами", false),
    EMERALDS(Category.PARTICLES, "Зелені вогники", false),
    MAGIC(Category.PARTICLES, "Магія", false),
    CRIT_AURA(Category.PARTICLES, "Аура криту", false),
    SPIRAL(Category.PARTICLES, "Спіраль", false),
    ORBIT(Category.PARTICLES, "Орбіти", false),
    FEET_RING(Category.PARTICLES, "Кільце під ногами", false),
    LAND_WAVE(Category.PARTICLES, "Хвиля приземлення", false),
    CROWN(Category.PARTICLES, "Корона", false),
    HIT_HEARTS(Category.PARTICLES, "Серця при ударі", false),
    HIT_FLAME(Category.PARTICLES, "Вогонь при ударі", false),
    CINEMA(Category.SCREEN, "Кіно-смуги", false),
    WARM_FILTER(Category.SCREEN, "Теплий фільтр", false),
    COLD_FILTER(Category.SCREEN, "Холодний фільтр", false),
    SCREEN_SNOW(Category.SCREEN, "Сніг на екрані", false),
    SCREEN_STARS(Category.SCREEN, "Зірки на екрані", false),
    HOTBAR_GLOW(Category.SCREEN, "Підсвітка хотбару", false),
    CROSS_DOT(Category.SCREEN, "Точка прицілу", false),
    CROSS_CIRCLE(Category.SCREEN, "Коло прицілу", false),
    HIT_MARKER(Category.SCREEN, "Хітмаркер", false),
    HURT_FLASH(Category.SCREEN, "Спалах урону", false),
    BORDER(Category.SCREEN, "Переливна рамка", false),
    HEALTH_BAR(Category.SCREEN, "Смуга здоров'я", false),
    BIG_CLOCK(Category.SCREEN, "Великий годинник", false),
    BREAK_REMINDER(Category.SCREEN, "Нагадати про перерву", false);

    public enum Category {
        HUD("Інтерфейс"), INFO("Інфо"), COMBAT("Бій"), WORLD("Візуали"),
        PARTICLES("Частки"), SCREEN("Екран"), OTHER("Інше");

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
