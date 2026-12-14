# PROGRESS

## Последний завершённый этап
Этап 1 (код) — ребрендинг + CI. Ожидается первая CI-сборка APK.

## Текущая задача
Этап 2: раздел настроек YundyGram, Black Outline AMOLED.

## Статус фич
| Фича | Статус |
|---|---|
| Package `app.yundygram`, имя YundyGram, своя иконка (Android 8+) | код, javac OK |
| Отдельный account type / mimetypes контактов (сосуществование с Telegram) | код, javac OK |
| API ID/Hash из секретов (фолбэк upstream) | код, javac OK |
| Подпись своим ключом из секретов (фолбэк тестовый ключ) | код |
| CI: release arm64 + ccache + pre-release | код |
| Офиц. апдейтер, passkeys, FPNV отключены | код, javac OK |

## Изменённые файлы (этап 1)
gradle.properties, TMessagesProj/build.gradle, TMessagesProj_AppStandalone/build.gradle, google-services.json (standalone),
BuildVars.java, ContactsController.java, LaunchActivity.java (mimetypes), AndroidManifest.xml, res/xml/{auth,auth_menu,sync_contacts,contacts}.xml,
values*/strings.xml (AppName), standalone res: yg_icon_*.xml, mipmap-anydpi-v26/ic_launcher_sa.xml, .github/workflows/yundygram.yml

## Ошибки / заметки
- Maven Central даёт 429 из облачного контейнера → зеркало Google (BUILD.md).
- google-services plugin требует client для package → добавлен клон записи `.web`.

## Следующие действия
1. Дождаться CI, проверить APK (размер, package, подпись).
2. Этап 2.
