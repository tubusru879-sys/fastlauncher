package fastlauncher.client.gui;

import net.minecraft.client.MinecraftClient;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Lightweight translation layer for the mod's own hand-drawn GUI (not vanilla Text/lang files). */
public final class Lang {
    private Lang() {}

    public enum Language { EN, RU, AUTO }
    public static Language override = Language.AUTO;

    private static final Map<String, String> RU = new HashMap<>();

    static {
        put("Visuals", "Визуал");
        put("Sky", "Небо");
        put("Fog", "Туман");
        put("Enchantments", "Зачарования");
        put("Particles", "Частицы");
        put("Weapon", "Оружие");
        put("Interface", "Интерфейс");
        put("Profiles", "Профили");
        put("Settings", "Настройки");

        put("Quick toggles", "Быстрые переключатели");
        put("Custom sky", "Своё небо");
        put("Custom enchant glow", "Своё свечение зачарований");
        put("Custom particles", "Свои частицы");
        put("Potion particles", "Частицы зелий");
        put("Vanilla screen tint", "Тонировка ванильных экранов");
        put("FASTVISUALS presets", "Пресеты FASTVISUALS");
        put("Reset", "Сброс");
        put("Reset ALL settings to default", "Сбросить ВСЕ настройки по умолчанию");

        put("Override sky", "Включить своё небо");
        put("Gradient sky", "Градиент неба");
        put("Day sky (zenith)", "Небо днём (зенит)");
        put("Night sky (zenith)", "Небо ночью (зенит)");
        put("Day horizon (gradient)", "Горизонт днём (градиент)");
        put("Night horizon (gradient)", "Горизонт ночью (градиент)");
        put("Sunset / sunrise", "Закат / рассвет");
        put("Custom twilight colours", "Свои цвета заката и рассвета");
        put("Sunset colour", "Цвет заката");
        put("Sunrise colour", "Цвет рассвета");
        put("Stars", "Звёзды");
        put("Override stars", "Своя яркость звёзд");
        put("Stars visible all day", "Звёзды видны весь день");
        put("Star brightness", "Яркость звёзд");

        put("Fog mode", "Режим тумана");
        put("Custom fog colour", "Свой цвет тумана");
        put("Fog colour", "Цвет тумана");
        put("Density", "Плотность");
        put("Distance", "Дальность");
        put("Opacity", "Непрозрачность");
        put("Transition smoothness", "Плавность перехода");
        put("Density/distance/smoothness apply in Custom mode (terrain fog). Underwater, lava and blindness stay vanilla.",
                "Плотность/дальность/плавность работают в режиме Custom (туман местности). Под водой, в лаве и при слепоте туман остаётся ванильным.");

        put("Enchantment glow", "Свечение зачарований");
        put("Override glow", "Своё свечение");
        put("Visual effect", "Визуальный эффект");
        put("Custom glow colour", "Свой цвет свечения");
        put("Brightness", "Яркость");
        put("Glow intensity", "Интенсивность свечения");
        put("Enchant an item (or hold one) to see the new glow on items and armor.",
                "Зачаруйте предмет (или возьмите зачарованный), чтобы увидеть новое свечение на предметах и броне.");
        put("Cyan", "Голубой"); put("Purple", "Фиолетовый"); put("Red", "Красный");
        put("Green", "Зелёный"); put("White", "Белый");

        put("Colour effect", "Цветовой эффект");
        put("Particle colour (A)", "Цвет частиц (A)");
        put("Gradient end colour (B)", "Конечный цвет градиента (B)");
        put("Size", "Размер");
        put("Amount shown", "Количество частиц");
        put("Override potion particles", "Свои частицы зелий");
        put("Potion colour effect", "Цветовой эффект зелий");
        put("Potion particle colour", "Цвет частиц зелий");
        put("Potion size", "Размер частиц зелий");
        put("Potion amount", "Количество частиц зелий");
        put("Spawn test particles in front of me", "Заспавнить тестовые частицы передо мной");

        put("Weapon in hand", "Оружие в руке");
        put("Force glow on sword", "Свечение на мече всегда");
        put("Uses the colour and effect from the Enchantments tab.", "Использует цвет и эффект из вкладки Enchantments.");
        put("Swing trail", "След при замахе");
        put("Trail on sword swing", "След при ударе мечом");
        put("Trail colour effect", "Цветовой эффект следа");
        put("Trail colour (A)", "Цвет следа (A)");
        put("Trail gradient end (B)", "Конечный цвет следа (B)");
        put("Trail density", "Плотность следа");
        put("Only swords and axes leave a trail. Swing your weapon to test.", "След оставляют только мечи и топоры. Взмахните оружием для проверки.");

        put("Menu look", "Вид меню");
        put("Accent colour", "Цвет акцента");
        put("Secondary accent", "Второй акцент");
        put("Text colour", "Цвет текста");
        put("Menu opacity", "Непрозрачность меню");
        put("Menu scale", "Масштаб меню");
        put("Animations", "Анимации");
        put("Vanilla screens tint", "Тонировка ванильных экранов");
        put("Tint Minecraft menus", "Тонировать меню Minecraft");
        put("Tint strength", "Сила тонировки");
        put("Tint colour", "Цвет тонировки");
        put("HUD elements", "Элементы HUD");
        put("FPS counter", "Счётчик FPS");
        put("Coordinates", "Координаты");
        put("Watermark", "Водяной знак");
        put("Move HUD elements...", "Переместить элементы HUD...");
        put("Reset HUD positions", "Сбросить позиции HUD");
        put("Player tags", "Подписи игроков");
        put("Show distance on player nametags", "Показывать дистанцию на нике игрока");
        put("Only adds a number to nametags the game already shows you - no new visibility.",
                "Только добавляет число к нику, который игра и так показывает, — новой видимости не даёт.");
        put("Language", "Язык");

        put("Save current settings", "Сохранить текущие настройки");
        put("Profile name...", "Имя профиля...");
        put("Save as profile", "Сохранить как профиль");
        put("Your profiles", "Ваши профили");
        put("No saved profiles yet.", "Пока нет сохранённых профилей.");
        put("Load", "Загрузить");
        put("Export", "Экспорт");
        put("Delete", "Удалить");
        put("Import / export", "Импорт / экспорт");
        put("Export current to clipboard", "Скопировать текущие настройки");
        put("Import from clipboard", "Импортировать из буфера обмена");

        put("Controls", "Управление");
        put("Config", "Конфиг");
        put("Save config now", "Сохранить конфиг сейчас");
        put("Open config folder", "Открыть папку конфига");
        put("Render hook diagnostics", "Диагностика хуков рендера");

        put("Enter a valid profile name first", "Сначала введите имя профиля");
        put("Saved profile: ", "Сохранён профиль: ");
        put("Loaded: ", "Загружено: ");
        put("Could not load ", "Не удалось загрузить ");
        put("Copied '", "Скопировано «");
        put("' to clipboard", "» в буфер обмена");
        put("Export failed", "Ошибка экспорта");
        put("Deleted: ", "Удалено: ");
        put("Current settings copied to clipboard", "Текущие настройки скопированы в буфер обмена");
        put("Imported as: ", "Импортировано как: ");
        put("Clipboard does not contain a valid profile", "В буфере обмена нет корректного профиля");
        put("Preset applied: ", "Пресет применён: ");
        put("All settings reset", "Все настройки сброшены");
        put("HUD positions reset", "Позиции HUD сброшены");
        put("Config saved", "Конфиг сохранён");
        put("Menu key set to ", "Клавиша меню: ");

        put("Changes apply live and auto-save  |  Close: ", "Изменения применяются сразу и сохраняются  |  Закрыть: ");
        put(" / ESC", " / ESC");
        put("Press a key... (ESC cancels)", "Нажмите клавишу... (ESC отмена)");
        put("Menu key: ", "Клавиша меню: ");
        put("  (click to change)", "  (нажмите, чтобы изменить)");
        put("File: ", "Файл: ");
        put("Hooks turn ACTIVE once the game calls them (join a world; spawn particles). A hook that stays",
                "Хуки становятся [ACTIVE], когда игра их вызывает (зайдите в мир, заспавньте частицы). Хук, который остаётся");
        put("[waiting] in a world means that Minecraft method was renamed: send me latest.log.",
                "[waiting] в мире, значит метод Minecraft переименован: пришлите latest.log.");
    }

    private static void put(String en, String ru) { RU.put(en, ru); }

    private static boolean isRussian() {
        if (override == Language.RU) return true;
        if (override == Language.EN) return false;
        try {
            String code = MinecraftClient.getInstance().getLanguageManager().getLanguage();
            return code != null && code.toLowerCase(Locale.ROOT).startsWith("ru");
        } catch (Exception e) {
            return false;
        }
    }

    public static String t(String en) {
        if (!isRussian()) return en;
        return RU.getOrDefault(en, en);
    }
}
