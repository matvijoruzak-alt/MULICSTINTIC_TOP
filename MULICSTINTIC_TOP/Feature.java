package top.mulicstintic;

public enum Feature {
    WATERMARK(Category.HUD, "Водяной знак", true),
    MODULE_LIST(Category.HUD, "Список функций", true),
    COORDS(Category.HUD, "Координаты", true),
    DIRECTION(Category.HUD, "Направление", false),
    COMPASS(Category.HUD, "Компас", true),
    SPEED(Category.HUD, "Скорость", true),
    SPEED_GRAPH(Category.HUD, "График скорости", false),
    FPS_GRAPH(Category.HUD, "График FPS", false),
    GAME_TIME(Category.HUD, "Время в мире", false),
    PLAYTIME(Category.HUD, "Время в игре", true),
    SERVER_IP(Category.HUD, "Адрес сервера", true),
    MEMORY(Category.HUD, "Память", false),
    EFFECTS(Category.HUD, "Эффекты зелий", true),
    NOTIFICATIONS(Category.HUD, "Уведомления", true),
    BLOCK_INFO(Category.HUD, "Название блока", true),

    KEYSTROKES(Category.COMBAT, "Клавиши WASD", true),
    CPS(Category.COMBAT, "CPS", true),
    ARMOR(Category.COMBAT, "Броня", true),
    TARGET_HUD(Category.COMBAT, "Панель цели", true),
    COMBO(Category.COMBAT, "Комбо", true),
    HIT_SOUND(Category.COMBAT, "Звук удара", false),
    LOW_HP(Category.COMBAT, "Мало здоровья", true),
    ITEM_COUNTS(Category.COMBAT, "Счётчик предметов", true),
    HELD_DURABILITY(Category.COMBAT, "Прочность в руке", true),
    INVENTORY(Category.COMBAT, "Инвентарь на экране", false),

    COLOR_DUST(Category.WORLD, "Цветная пыль", false),
    HIT_READY(Category.COMBAT, "Удар готов", true),
    TOTEM_WARN(Category.COMBAT, "Напомнить о тотеме", true),
    ARMOR_WARN(Category.COMBAT, "Ломается броня", true),
    EFFECT_WARN(Category.COMBAT, "Кончается эффект", true),
    ITEM_COOLDOWN(Category.COMBAT, "Перезарядка предмета", true),

    CHINA_HAT(Category.WORLD, "Шляпа", true),
    HALO(Category.WORLD, "Нимб", false),
    WINGS(Category.WORLD, "Крылья", true),
    TRAIL(Category.WORLD, "След", true),
    AURA(Category.WORLD, "Аура", false),
    JUMP_CIRCLES(Category.WORLD, "Круги прыжка", true),
    TARGET_RING(Category.WORLD, "Кольцо цели", true),
    HIT_PARTICLES(Category.WORLD, "Частицы удара", true),
    KILL_EFFECT(Category.WORLD, "Эффект победы", true),

    CROSSHAIR(Category.OTHER, "Свой прицел", true),
    VIGNETTE(Category.OTHER, "Цветная виньетка", false),
    ZOOM(Category.OTHER, "Плавный зум (C)", true),
    MAIN_MENU(Category.OTHER, "Своё главное меню", true),
    SERVER_SAFE(Category.OTHER, "Серверный режим", true),

    BIOME(Category.INFO, "Биом", false),
    DIMENSION(Category.INFO, "Измерение", false),
    CHUNK(Category.INFO, "Чанк", false),
    ANGLES(Category.INFO, "Углы обзора", false),
    BLOCK_UNDER(Category.INFO, "Блок под ногами", false),
    LIGHT(Category.INFO, "Уровень света", false),
    DAY(Category.INFO, "День в мире", false),
    HEALTH(Category.INFO, "Здоровье", false),
    HUNGER(Category.INFO, "Сытость", false),
    ARMOR_POINTS(Category.INFO, "Очки брони", false),
    XP_LEVEL(Category.INFO, "Уровень опыта", false),
    AIR(Category.INFO, "Воздух", false),
    DATE(Category.INFO, "Дата", false),
    ONLINE(Category.INFO, "Игроков онлайн", false),
    DISTANCE(Category.INFO, "Пройдено блоков", false),
    MAX_SPEED(Category.INFO, "Макс. скорость", false),
    VERTICAL(Category.INFO, "Верт. скорость", false),
    NETHER_COORDS(Category.INFO, "Коорд. Незера", false),
    FPS_STATS(Category.INFO, "Мин./сред. FPS", false),
    JUMPS(Category.INFO, "Счётчик прыжков", false),
    HITS(Category.INFO, "Счётчик ударов", false),
    FREE_SLOTS(Category.INFO, "Свободные слоты", false),
    HELD_NAME(Category.INFO, "Предмет в руке", false),
    SNOW(Category.PARTICLES, "Снегопад", false),
    CHERRY(Category.PARTICLES, "Лепестки вишни", false),
    HEARTS(Category.PARTICLES, "Сердечки", false),
    NOTES(Category.PARTICLES, "Нотки", false),
    FLAME_TRAIL(Category.PARTICLES, "Огненный след", false),
    SOUL_TRAIL(Category.PARTICLES, "След душ", false),
    SPARKS(Category.PARTICLES, "Искры", false),
    RUNES(Category.PARTICLES, "Руны", false),
    PORTAL(Category.PARTICLES, "Портальная аура", false),
    STARS(Category.PARTICLES, "Звёзды", false),
    GLOW(Category.PARTICLES, "Сияние", false),
    WAX(Category.PARTICLES, "Блёстки", false),
    CLOUD_STEPS(Category.PARTICLES, "Облачка под ногами", false),
    EMERALDS(Category.PARTICLES, "Зелёные огоньки", false),
    MAGIC(Category.PARTICLES, "Магия", false),
    CRIT_AURA(Category.PARTICLES, "Аура крита", false),
    SPIRAL(Category.PARTICLES, "Спираль", false),
    ORBIT(Category.PARTICLES, "Орбиты", false),
    FEET_RING(Category.PARTICLES, "Кольцо под ногами", false),
    LAND_WAVE(Category.PARTICLES, "Волна приземления", false),
    CROWN(Category.PARTICLES, "Корона", false),
    HIT_HEARTS(Category.PARTICLES, "Сердца при ударе", false),
    HIT_FLAME(Category.PARTICLES, "Огонь при ударе", false),
    CINEMA(Category.SCREEN, "Кино-полосы", false),
    WARM_FILTER(Category.SCREEN, "Тёплый фильтр", false),
    COLD_FILTER(Category.SCREEN, "Холодный фильтр", false),
    SCREEN_SNOW(Category.SCREEN, "Снег на экране", false),
    SCREEN_STARS(Category.SCREEN, "Звёзды на экране", false),
    HOTBAR_GLOW(Category.SCREEN, "Подсветка хотбара", false),
    CROSS_DOT(Category.SCREEN, "Точка прицела", false),
    CROSS_CIRCLE(Category.SCREEN, "Круг прицела", false),
    HIT_MARKER(Category.SCREEN, "Хитмаркер", false),
    HURT_FLASH(Category.SCREEN, "Вспышка урона", false),
    BORDER(Category.SCREEN, "Переливающаяся рамка", false),
    HEALTH_BAR(Category.SCREEN, "Полоса здоровья", false),
    BIG_CLOCK(Category.SCREEN, "Большие часы", false),
    BREAK_REMINDER(Category.SCREEN, "Напоминать о перерыве", false);

    public enum Category {
        HUD("Интерфейс"), INFO("Инфо"), COMBAT("Бой"), WORLD("Визуалы"),
        PARTICLES("Частицы"), SCREEN("Экран"), OTHER("Прочее");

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
