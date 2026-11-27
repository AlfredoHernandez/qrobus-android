# Qrobus MX (Android)

App de Android con Kotlin y Jetpack Compose.

## Mapa

- `app/src/main/java/com/alfredohdz/qrobusmx/`: código de la app. `ui/theme/` tiene el tema.
- `app/src/main/res/`: recursos de Android.
- `app/src/test/`: tests unitarios con JUnit 4. Corren en la computadora.
- `app/src/androidTest/`: tests instrumentados. Corren en un emulador.
- `gradle/libs.versions.toml`: versiones de las dependencias.

## Project commands

Ejecuta los comandos desde la raíz del repo. Usa solo emuladores ya instalados; no crees uno nuevo.

- Platform: android
- Build: `./gradlew :app:assembleDebug`
- Fast tests: `./gradlew :app:testDebugUnitTest --rerun`
- Slow tests: `./gradlew :app:connectedDebugAndroidTest`
- Format: none
- Tickets: none
- CI: none

### Tests

- No quites `--rerun`: sin cambios, Gradle marca los tests como `UP-TO-DATE` y dice `BUILD SUCCESSFUL` sin ejecutar ninguno.
- Gradle no muestra cuántos tests corrió. Revisa `tests`, `failures`, `errors` y `skipped` en cada `<testsuite>` de estos XML:
  - Rápidos: `app/build/test-results/testDebugUnitTest/`
  - Lentos: `app/build/outputs/androidTest-results/connected/debug/`
- Para correr una sola clase de tests rápidos, agrega `--tests '<paquete>.<Clase>'` antes de `--rerun`.
- Los lentos necesitan un emulador encendido, como `Medium_Phone`. Si hay más de un dispositivo, elige uno con `ANDROID_SERIAL=<serial>`.
- Al terminar, los lentos desinstalan la app del emulador y se pierden sus datos. Si el emulador ya estaba encendido y tiene la app instalada, pregunta antes de correrlos.
