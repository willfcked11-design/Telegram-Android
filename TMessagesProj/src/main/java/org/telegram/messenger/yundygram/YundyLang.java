package org.telegram.messenger.yundygram;

import org.telegram.messenger.LocaleController;

import java.util.HashMap;

/**
 * YundyGram UI strings (ru/en). Kept in code because the standalone build strips
 * non-default resource locales (Telegram loads its own translations from the cloud).
 */
public final class YundyLang {

    private YundyLang() {}

    private static final HashMap<String, String[]> S = new HashMap<>();

    private static void s(String key, String en, String ru) {
        S.put(key, new String[]{en, ru});
    }

    static {
        s("YundyGram", "YundyGram", "YundyGram");
        s("SettingsInfo", "Appearance, privacy, plugins", "Оформление, приватность, плагины");
        s("Appearance", "Appearance", "Оформление");
        s("AppearanceInfo", "Black Outline, bubbles, fonts", "Black Outline, пузыри, шрифты");
        s("Privacy", "Privacy", "Приватность");
        s("PrivacyInfo", "Ghost mode, activity statuses", "Режим призрака, статусы активности");
        s("About", "About", "О приложении");
        s("Changelog", "Changelog", "Журнал изменений");
        s("CheckUpdates", "Check for updates", "Проверка обновлений");
        s("LoginError", "Telegram did not accept the login request. Please send a screenshot of this message to the YundyGram developer.", "Telegram не принял запрос входа. Пришлите скриншот этого сообщения разработчику YundyGram.");
        s("Plugins", "Plugins", "Плагины");
        s("PluginsInfo", "Python plugins, safe mode, log", "Python-плагины, безопасный режим, журнал");
        s("PluginsUnsupported", "This build has no plugin runtime.", "В этой сборке нет среды выполнения плагинов.");
        s("SafeMode", "Safe mode (start without plugins)", "Безопасный режим (запуск без плагинов)");
        s("SafeModeInfo", "Turns on automatically if the app crashed twice while loading plugins.", "Включается сам, если приложение дважды упало при загрузке плагинов.");
        s("PluginInstall", "Install from file", "Установить из файла");
        s("PluginWarning", "Plugins are code that runs inside YundyGram. Permissions limit the plugin API, but this is not a full sandbox: install only plugins you trust. Nothing is downloaded or run automatically.",
                "Плагины — это код, который выполняется внутри YundyGram. Разрешения ограничивают API плагина, но это не полная песочница: ставьте только доверенные плагины. Ничего не скачивается и не запускается автоматически.");
        s("PluginsInstalled", "Installed", "Установленные");
        s("PluginError", "error", "ошибка");
        s("PluginOn", "on", "включён");
        s("PluginOff", "off", "выключен");
        s("PluginSafeOff", "paused (safe mode)", "на паузе (безопасный режим)");
        s("PluginLog", "Execution log", "Журнал выполнения");
        s("PluginLogClear", "Clear log", "Очистить журнал");
        s("PluginDocs", "Plugin API documentation", "Документация API плагинов");
        s("PluginInstalled", "Plugin installed. Open it to enable.", "Плагин установлен. Откройте его, чтобы включить.");
        s("PluginEnable", "Enable plugin", "Включить плагин");
        s("PluginEnableConfirm", "The plugin asks for:", "Плагин запрашивает:");
        s("PluginDelete", "Delete plugin", "Удалить плагин");
        s("PluginAuthor", "Author", "Автор");
        s("PluginVersion", "Version", "Версия");
        s("PluginPerms", "Permissions", "Разрешения");
        s("PluginExtera", "exteraGram-style plugin: runs through a partial compatibility layer (experimental).", "Плагин в стиле exteraGram: работает через частичный слой совместимости (экспериментально).");
        s("PermOutgoing", "read and change your outgoing messages", "читать и менять ваши исходящие сообщения");
        s("PermNetwork", "internet access", "доступ в интернет");
        s("PermFull", "FULL ACCESS to the app (sessions, chats, files) — only for code you fully trust", "ПОЛНЫЙ ДОСТУП к приложению (сессии, чаты, файлы) — только для кода, которому вы полностью доверяете");
        s("Media", "Media & interface", "Медиа и интерфейс");
        s("MediaInfo", "Photo/video quality, animations, gestures", "Качество фото/видео, анимации, жесты");
        s("Photos", "Photos", "Фото");
        s("PhotoHdDefault", "Send photos in HD by default (2560px)", "Отправлять фото в HD по умолчанию (2560px)");
        s("PhotoJpeg", "Standard photo quality (JPEG)", "Качество обычных фото (JPEG)");
        s("PhotoInfo", "Telegram limits photos to 2560px. To send without any compression, attach the image as a File.", "Telegram ограничивает фото до 2560px. Чтобы отправить вообще без сжатия, прикрепите картинку как Файл.");
        s("Videos", "Videos", "Видео");
        s("VideoMax", "Preselect the best video quality", "Сразу выбирать лучшее качество видео");
        s("VideoInfo", "You can still change quality before sending. Original quality: send as a File.", "Качество можно поменять перед отправкой. Оригинал без сжатия — отправка как Файл.");
        s("Interface", "Interface", "Интерфейс");
        s("Animations", "Transition animations", "Анимации переходов");
        s("HidePromo", "Hide Premium, Stars, Business and Gifts in Settings", "Скрыть Premium, Stars, Business и Подарки в настройках");
        s("HidePromoInfo", "Sponsored messages in channels are part of Telegram's API terms and are not hidden.", "Спонсорские сообщения в каналах — требование условий API Telegram, они не скрываются.");
        s("AutoDownload", "Auto-download and data", "Автозагрузка и трафик");
        s("PowerAnimations", "Power saving and effects", "Энергосбережение и эффекты");
        s("Swipes", "Chat list swipe actions", "Свайпы в списке чатов");
        s("DoubleTap", "Double tap on message", "Двойной тап по сообщению");
        s("AutoUpdates", "Check for updates automatically", "Проверять обновления автоматически");
        s("AutoUpdatesInfo", "Twice a day the app asks GitHub Releases for a newer YundyGram build. No personal data is sent.", "Дважды в день приложение спрашивает у GitHub Releases, есть ли новая сборка YundyGram. Личные данные не передаются.");
        s("Backup", "Settings backup", "Резервная копия настроек");
        s("BackupExport", "Export YundyGram settings", "Экспорт настроек YundyGram");
        s("BackupImport", "Import YundyGram settings", "Импорт настроек YundyGram");
        s("BackupInfo", "Only YundyGram settings are saved: no accounts, chats or keys.", "Сохраняются только настройки YundyGram: без аккаунтов, чатов и ключей.");
        s("BackupSaved", "Settings exported", "Настройки экспортированы");
        s("BackupRestored", "Settings restored", "Настройки восстановлены");
        s("BackupError", "Could not read/write the file", "Не удалось прочитать/записать файл");
        s("Experimental", "Experimental features", "Экспериментальные функции");
        s("ExperimentalInfo", "Unstable features. Each one can be turned off separately.", "Нестабильные функции. Каждую можно выключить отдельно.");
        s("ExperimentalEnable", "Enable experimental features", "Включить экспериментальные функции");
        s("AboutText", "YundyGram — an unofficial Telegram client based on the official Telegram for Android source code (GPL v2+). No ads, analytics or trackers are added. Not affiliated with Telegram.",
                "YundyGram — неофициальный клиент Telegram на основе исходников официального Telegram для Android (GPL v2+). Без рекламы, аналитики и трекеров. Не связан с Telegram.");
        s("ApiKeyWarning", "This build uses the upstream API key. Set your own api_id in build secrets.", "Сборка использует upstream API-ключ. Укажите свой api_id в секретах сборки.");

        s("BlackOutline", "Black Outline AMOLED", "Black Outline AMOLED");
        s("ApplyBlackOutline", "Apply Black Outline AMOLED theme", "Применить тему Black Outline AMOLED");
        s("BlackOutlineApplied", "Black Outline AMOLED applied", "Тема Black Outline AMOLED применена");
        s("BlackOutlineInfo", "Pure black background and bubbles, white outline following the bubble shape (tail included).",
                "Чисто чёрный фон и пузыри, белая обводка по форме пузыря (вместе с хвостиком).");
        s("Preview", "Preview", "Предпросмотр");
        s("Outline", "Message outline", "Обводка сообщений");
        s("OutlineEnable", "Outline message bubbles", "Обводка пузырей сообщений");
        s("OutlineWidth", "Outline width", "Толщина обводки");
        s("OutlineOpacity", "Outline opacity", "Прозрачность обводки");
        s("FillOpacity", "Bubble fill opacity", "Непрозрачность заливки");
        s("CornerRadius", "Corner radius", "Радиус скругления");
        s("Tails", "Bubble tails", "Хвостики пузырей");
        s("Separate", "Separate incoming/outgoing colors", "Разные цвета входящих и исходящих");
        s("OutlineColor", "Outline color", "Цвет обводки");
        s("OutlineColorOut", "Outgoing outline color", "Цвет обводки исходящих");
        s("OutlineColorIn", "Incoming outline color", "Цвет обводки входящих");
        s("TextSize", "Message text size", "Размер текста сообщений");
        s("Font", "Message font", "Шрифт сообщений");
        s("FontSystem", "System", "Системный");
        s("FontCustom", "Custom (.ttf / .otf)", "Свой (.ttf / .otf)");
        s("FontPick", "Choose font file", "Выбрать файл шрифта");
        s("FontError", "Could not load this font", "Не удалось загрузить шрифт");
        s("ResetOutline", "Reset outline settings", "Сбросить настройки обводки");
        s("Hex", "HEX color, e.g. FFFFFF", "HEX-цвет, например FFFFFF");
        s("Custom", "Custom…", "Свой…");

        s("LiquidGlass", "Liquid Glass", "Liquid Glass");
        s("ChatListStyle", "Chat list style", "Стиль списка чатов");
        s("TwoLines", "Two lines", "Две строки");
        s("ThreeLines", "Three lines", "Три строки");
        s("LiquidGlassEnable", "Liquid Glass bars, tabs and menus", "Liquid Glass: панели, табы и меню");
        s("LiquidGlassInfo", "Uses Telegram's built-in glass engine (floating tab bar, glass panels and menus). Turn off to save battery.",
                "Использует встроенный glass-движок Telegram (плавающий таб-бар, стеклянные панели и меню). Выключите для экономии батареи.");
        s("Performance", "Performance", "Производительность");
        s("LiquidGlassUnsupported", "Telegram's glass engine needs Android 13+ and a device of average performance or better.", "Glass-движку Telegram нужен Android 13+ и устройство средней производительности или выше.");
        s("RestartHint", "Some screens update after restarting the app", "Часть экранов обновится после перезапуска приложения");
        s("ReduceEffects", "Disable blur and heavy effects", "Отключить размытие и тяжёлые эффекты");

        s("GhostMode", "Ghost mode", "Режим призрака");
        s("GhostModeInfo", "Turns on all options below at once.", "Включает сразу все опции ниже.");
        s("GhostOn", "Ghost mode on", "Режим призрака включён");
        s("GhostOff", "Ghost mode off", "Режим призрака выключен");
        s("GhostQuick", "Ghost toggle in chat list menu", "Кнопка призрака в меню списка чатов");
        s("HideTyping", "Don't send \"typing…\"", "Не отправлять «печатает…»");
        s("HideRecording", "Don't send \"recording/uploading…\"", "Не отправлять «записывает/отправляет…»");
        s("NoReadReceipts", "Don't mark messages as read", "Не отмечать сообщения прочитанными");
        s("NoStoryViews", "Don't mark stories as viewed", "Не отмечать истории просмотренными");
        s("HideOnline", "Don't send online status", "Не отправлять статус «в сети»");
        s("MarkRead", "Mark as read", "Прочитать");
        s("PrivacyLimits", "Limits: the server still sees that you are connected and active. Sending a message, reaction or poll vote is visible as usual. If you open a chat with read receipts off, the chat stays unread for you too until you mark it read (long press → Mark as read). Story views: premium \"stealth mode\" is a server feature and is not emulated. Hiding online works only while the app keeps you offline: any message you send can set you online on the server.",
                "Ограничения: сервер всё равно видит подключение и активность. Отправка сообщения, реакции или голоса в опросе видна как обычно. Если открыть чат при выключенных отметках о прочтении, он останется непрочитанным и у вас — пока не прочитаете вручную (долгое нажатие → Прочитать). Просмотры историй: «режим инкогнито» Premium — серверная функция, здесь не эмулируется. Скрытие «в сети» работает, пока клиент держит вас офлайн: отправка сообщения может выставить статус «в сети» на сервере.");
    }

    public static boolean isRu() {
        try {
            String code = LocaleController.getInstance().getCurrentLocale().getLanguage();
            return "ru".equals(code) || "uk".equals(code) || "be".equals(code);
        } catch (Exception e) {
            return false;
        }
    }

    public static String t(String key) {
        String[] v = S.get(key);
        if (v == null) return key;
        return isRu() ? v[1] : v[0];
    }
}
