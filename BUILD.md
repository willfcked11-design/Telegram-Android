# Сборка YundyGram

## Вариант 1 — GitHub Actions (основной)
1. Пуш в ветку `yundygram-dev` (или Actions → «YundyGram - build APK» → Run workflow).
2. ~60–90 мин первый раз (нативка arm64), дальше быстрее за счёт ccache.
3. Готовый APK: Releases → `yg-<номер>` → `YundyGram-<версия>-<номер>-arm64.apk`.

### Секреты (Settings → Secrets and variables → Actions)
| Секрет | Что это | Без него |
|---|---|---|
| `YG_API_ID` | api_id с my.telegram.org | используется публичный upstream id (не рекомендуется) |
| `YG_API_HASH` | api_hash оттуда же | то же |
| `YG_KEYSTORE_B64` | keystore в base64 | APK подписан публичным тестовым ключом из репо |
| `YG_KEYSTORE_PASSWORD` | пароль keystore и ключа (alias `yundygram`) | — |

Важно: смена ключа подписи = переустановка с потерей локальных данных. Ключ выбирается один раз.

Создание ключа: `keytool -genkeypair -v -keystore yundygram.jks -alias yundygram -keyalg RSA -keysize 4096 -validity 36500 -storepass <PASS> -keypass <PASS> -dname "CN=YundyGram"`, затем `base64 -w0 yundygram.jks`.

## Параметры Gradle
- `YG_ABIS` (env или -P): по умолчанию `arm64-v8a`; `arm64-v8a,armeabi-v7a` — для старых телефонов.
- `YG_BUILD_NUMBER`: номер сборки → versionCode = `APP_VERSION_CODE*1000 + N`.
- `YG_CCACHE=1`: компилировать нативку через ccache.

## Вариант 2 — локально (машина ≥16 ГБ RAM, ≥60 ГБ диска)
```
git clone --recursive -b yundygram-dev https://github.com/willfcked11-design/telegram-android
sdkmanager 'platforms;android-36' 'build-tools;36.0.0' 'ndk;27.2.12479018' 'cmake;3.22.1'
echo sdk.dir=$ANDROID_HOME > local.properties
./gradlew :TMessagesProj_AppStandalone:assembleAfatStandalone
```
JDK 21. Выход: `TMessagesProj_AppStandalone/build/outputs/apk/afat/standalone/`.

## Быстрая проверка Java без нативки (облачный контейнер Claude)
```
git submodule update --init --depth 1 TMessagesProj_Modules/media TMessagesProj_Modules/jlatexmath
./gradlew :TMessagesProj_AppStandalone:compileAfatDebugJavaWithJavac --no-daemon --max-workers=4
```
Если Maven Central отвечает 429 — зеркало Google в `~/.gradle/init.d/mirror.gradle`
(`https://maven-central.storage-download.googleapis.com/maven2/`, плюс `gradlePluginPortal()`).
