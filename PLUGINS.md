# YundyGram Plugins — архитектура (этап 5, реализовано v1)

## Фактическая реализация (v1)
- Chaquopy 17.2, Python 3.12, внутри процесса приложения. `isolatedProcess` проверить без устройства нельзя
  (Chaquopy распаковывает stdlib в files/, изолированному процессу это недоступно) — отложено.
- Защита = ограничение импортов (`java`, `ctypes`, сеть) по разрешениям + явное предупреждение. Это НЕ песочница.
- Java: `TMessagesProj/.../yundygram/plugins/YundyPlugins` (хост-интерфейс, safe mode, журнал), `TMessagesProj_AppStandalone/.../PluginHostImpl` (Chaquopy).
- Python: `TMessagesProj_AppStandalone/src/main/python/` — `yundygram_host.py`, `yundygram.py`, shim `base_plugin.py`, `ui/`, `android_utils.py`.
- Хук: `SendMessagesHelper.sendMessage` → `YundyPlugins.onOutgoingText`.
- SDK и примеры: `plugins-sdk/`.

## Исходная идея (на будущее)
- Python через **Chaquopy** (MIT, Gradle-плагин `com.chaquo.python`), как в exteraGram.
- **Плагины выполняются в отдельном изолированном процессе** (`<service android:isolatedProcess="true" android:process=":plugins">`):
  у процесса нет файлов приложения, сети, разрешений и доступа к Java-объектам Telegram.
  В exteraGram Python работает внутри процесса приложения и может `jclass(...)` что угодно (сессии, auth key) — так мы не делаем.
- Связь с приложением — только через Binder (AIDL) с узким API. Всё, что плагину отдаётся, проходит проверку разрешений.

## API v1 (python: `from yundygram import Plugin, ...`)
| Хук / вызов | Разрешение |
|---|---|
| `on_load()`, `on_unload()` | — |
| `settings()` → список полей (switch/text/select) — рисуется нативно | — |
| `menu_items()` → пункты меню сообщения/чата/настроек, колбэк `on_menu(item, ctx)` | `ui.menu` |
| `on_send_message(text, peer_type)` → изменить/отменить исходящий текст | `messages.outgoing` |
| `on_message_render(text)` → изменить отображение входящего текста | `messages.read` |
| `ui.toast(text)`, `ui.dialog(title, text)` | — |
| `net.get(url)` (через приложение, с подтверждением домена) | `network` |
| `storage.get/set` (свой изолированный key-value) | — |
Нет и не будет: доступ к auth key, сессиям, номерам, контактам, файлам, произвольным Java-классам.

## Безопасность
- Установка только из локального файла `.plugin` (zip: `plugin.py` + `manifest.json`), с экраном разрешений.
- Ничего не скачивается и не запускается автоматически.
- Проверка `api_version` из манифеста; несовместимые не загружаются.
- Таймаут на каждый хук (200 мс для `on_send_message`), исключения → журнал, после 3 падений плагин отключается.
- **Безопасный режим**: удерживать громкость вниз при запуске или пункт в настройках → старт без плагинов;
  автоматически, если процесс плагинов падал 3 раза подряд.
- Журнал выполнения: Настройки → YundyGram → Плагины → Журнал.

## Совместимость с exteraGram
Не заявляется. exteraGram-плагины используют хуки Java-методов и прямой доступ к классам — это противоречит модели безопасности.
Возможен адаптер для простых плагинов (только `on_send_message`-подобные), после реального теста.

## План реализации
1. Chaquopy в TMessagesProj_AppStandalone (arm64), сервис `:plugins`, AIDL.
2. Менеджер плагинов: установка/удаление/вкл/выкл, манифест, разрешения, журнал, safe mode.
3. Нативный UI настроек плагина.
4. Хуки: исходящие сообщения, меню сообщения, рендер текста.
5. SDK-доки + 3 демо-плагина (автозамена текста, переводчик-заглушка, кнопка «скопировать ID»).
