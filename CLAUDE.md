# YundyGram — правила работы (для Claude Code)

YundyGram = форк официального Telegram Android (DrKLO / TelegramMessenger/Telegram-Android), GPL-2.0+.
Репозиторий: willfcked11-design/telegram-android, ветка разработки `yundygram-dev`. `master` = чистый upstream.

## Сначала прочитай
PROGRESS.md (где остановились) → ROADMAP.md → KNOWN_ISSUES.md. BUILD.md — как собирать.

## Где собирать
- VPS пользователя (2 ГБ RAM) НЕ подходят для сборки. Ничего на них не ставить и не менять (там боты/VPN).
- Полная сборка APK (нативка + R8): GitHub Actions, `.github/workflows/yundygram.yml`, пуш в `yundygram-dev` → pre-release `yg-<N>` с APK.
- Быстрая проверка Java в облачном контейнере Claude: `./gradlew :TMessagesProj_AppStandalone:compileAfatDebugJavaWithJavac --no-daemon --max-workers=4`
  (нужен SDK в /opt/android-sdk, local.properties и зеркало Maven Central в ~/.gradle/init.d/mirror.gradle — см. BUILD.md).

## Код
- Весь код YundyGram — в пакете `org.telegram.messenger.yundygram` (настройки, тема, приватность, плагины) и `org.telegram.ui.yundygram` (экраны).
- В upstream-файлах — только точечные хуки, помеченные комментарием `// YG:`. Не переписывать классы целиком: это ломает мерж с upstream.
- Настройки: `YundyConfig` (SharedPreferences `yundygram`). Каждая фича имеет свой флаг, экспериментальные выключены по умолчанию.
- Строки: `values/strings_yundygram.xml` (en) + `values-ru/strings_yundygram.xml` (ru). Префикс `YG_`.
- Огромные файлы (ChatActivity, ChatMessageCell, Theme, DialogsActivity, MessagesController) читать только через grep + sed -n по диапазону.

## Запреты
- Не коммитить секреты: API ID/Hash, keystore, пароли — только GitHub Secrets (YG_API_ID, YG_API_HASH, YG_KEYSTORE_B64, YG_KEYSTORE_PASSWORD).
- Никакой рекламы/аналитики/трекеров от YundyGram. Плагины не получают доступ к auth key, сессиям, перепискам без явного разрешения.
- Не обещать скрытие того, что сервер Telegram регистрирует сам (см. KNOWN_ISSUES → Приватность).
- Не force-push, не переписывать историю.

## Статусы фич
В PROGRESS.md у каждой фичи статус: `код` → `собрано (CI)` → `проверено на устройстве`. Не писать «готово», пока не собрано.

## Обновление с upstream
`git fetch upstream master && git merge upstream/master` в `yundygram-dev`; конфликты обычно только в местах `// YG:`.
