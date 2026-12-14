# PROGRESS

## Последний завершённый этап
Этапы 1–4 — код, `javac` OK. CI-сборка `yg-1` (только этап 1) — успех: APK 45 МБ, app.yundygram, arm64, подписан тестовым ключом.
Сборка с этапами 2–4 — `yg-2` (push e3e56da).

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
| Медиа: HD по умолчанию, JPEG-качество, лучшее видео; анимации; скрыть промо; ссылки на жесты upstream | javac OK |
| Стиль списка чатов 2/3 строки | javac OK |
| Встроенный апдейтер (GitHub Releases, YundyUpdater) | javac OK |
| Бэкап/восстановление настроек (JSON) | javac OK |
| Глобальное отключение вибрации | не сделано: нет единой точки (сотни performHapticFeedback) |
| Плагины: Chaquopy, установка из файла, разрешения, хук исходящих, нативные настройки, журнал, safe mode | javac OK; Python-ядро протестировано на CPython; на устройстве — нет |
| Shim exteraGram-стиля (base_plugin/ui.settings) | протестировано на CPython на 1 примере; совместимость не заявляется |

## Ключевые файлы
- `TMessagesProj/src/main/java/org/telegram/messenger/yundygram/` — YundyConfig, YundyOutline, YundyTheme, YundyFonts, YundyGlass, YundyPrivacy, YundyLang
- `TMessagesProj/src/main/java/org/telegram/ui/yundygram/` — YundySettingsActivity, YundyAppearanceActivity, YundyPrivacyActivity
- Хуки `// YG:` в: MessageDrawable, Theme (шрифт), MessagesController (typing/read/online), StoriesController, DialogsActivity (кнопка призрака, ручное «Прочитать»), SettingsActivity (пункт меню), BuildVars, ContactsController, LaunchActivity.

## Ошибки / заметки
- versionCode в APK = (APP_VERSION_CODE*1000+N)*10+9 (плагин сборки добавляет ABI-цифру). CI читает код из APK через aapt2.
- Первая сборка с нуля ~66 мин (нативка). ccache-кеш сохраняется после успешной сборки.
- Maven Central даёт 429 из облачного контейнера → зеркало Google (BUILD.md).
- google-services plugin требует client для package → добавлен клон записи `.web`.
- Upstream 13.4 уже содержит Liquid Glass (org.telegram.utils.glass), плавающие glass-табы (MainTabsActivity) и glass-меню — используем их, не дублируем.

## Следующие действия
1. Проверить APK: установка рядом с Telegram, логин, тема, обводка, призрак.
2. Пользователь: задать секреты YG_API_ID/YG_API_HASH/YG_KEYSTORE_B64/YG_KEYSTORE_PASSWORD (см. BUILD.md).
3. Этап 4, затем этап 5 (Chaquopy).
