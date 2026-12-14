# PROGRESS

## Последний завершённый этап
Этапы 1–3 — код написан, `javac` OK. Первая CI-сборка APK (этап 1) — в процессе/см. Releases.

## Текущая задача
Проверка APK на устройстве (iQOO 15R). Затем этап 4 (медиа/жесты/производительность), этап 5 (плагины).

## Статус фич
Статусы: код → javac OK → собрано (CI) → проверено на устройстве
| Фича | Статус |
|---|---|
| Package `app.yundygram`, имя YundyGram, иконка | javac OK, CI |
| Отдельный account type / mimetypes контактов | javac OK |
| API ID/Hash и ключ подписи из GitHub Secrets | javac OK (секреты ещё не заданы) |
| CI: arm64 release + ccache + pre-release | CI |
| Раздел «YundyGram» в настройках | javac OK |
| Тема Black Outline AMOLED (генерится из Night) | javac OK |
| Обводка пузырей по пути с хвостиком, толщина/прозрачность/заливка/цвета/хвостики | javac OK |
| Радиус, размер текста, свой шрифт, предпросмотр | javac OK |
| Liquid Glass (= встроенный glass-движок Telegram), «Отключить эффекты» | javac OK |
| Приватность: призрак + кнопка в шапке, typing/recording, прочтение, истории, онлайн | javac OK |
| Медиа/жесты/вибрация (этап 4) | не начато (часть уже есть в upstream: HD-фото, качество видео) |
| Плагины (этап 5) | не начато |
| Бэкап настроек, проверка обновлений внутри приложения | не начато (сейчас — ссылка на Releases) |

## Ключевые файлы
- `TMessagesProj/src/main/java/org/telegram/messenger/yundygram/` — YundyConfig, YundyOutline, YundyTheme, YundyFonts, YundyGlass, YundyPrivacy, YundyLang
- `TMessagesProj/src/main/java/org/telegram/ui/yundygram/` — YundySettingsActivity, YundyAppearanceActivity, YundyPrivacyActivity
- Хуки `// YG:` в: MessageDrawable, Theme (шрифт), MessagesController (typing/read/online), StoriesController, DialogsActivity (кнопка призрака, ручное «Прочитать»), SettingsActivity (пункт меню), BuildVars, ContactsController, LaunchActivity.

## Ошибки / заметки
- Maven Central даёт 429 из облачного контейнера → зеркало Google (BUILD.md).
- google-services plugin требует client для package → добавлен клон записи `.web`.
- Upstream 13.4 уже содержит Liquid Glass (org.telegram.utils.glass), плавающие glass-табы (MainTabsActivity) и glass-меню — используем их, не дублируем.

## Следующие действия
1. Проверить APK: установка рядом с Telegram, логин, тема, обводка, призрак.
2. Пользователь: задать секреты YG_API_ID/YG_API_HASH/YG_KEYSTORE_B64/YG_KEYSTORE_PASSWORD (см. BUILD.md).
3. Этап 4, затем этап 5 (Chaquopy).
