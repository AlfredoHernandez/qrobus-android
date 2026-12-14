# Qrobus MX (Android)

App de Android con Kotlin y Jetpack Compose.

## Mapa

- `app/src/main/java/com/alfredohdz/qrobusmx/`: código de la app. `ui/theme/` tiene el tema.
  - `MainActivity.kt` y `QrobusApp.kt`: punto de entrada. Crean las dependencias y unen las features.
  - `features/<feature>/`: una carpeta por función. Usa solo las capas que necesita: `domain/` (modelos e interfaces, sin Compose ni Google Maps), `data/` y `presentation/`. `presentation/` y `data/` dependen de `domain/`, nunca una de la otra. Una feature no usa tipos de otra.
- `app/src/main/res/`: recursos de Android.
- `app/src/test/`: tests unitarios con JUnit 4. Corren en la computadora.
- `app/src/androidTest/`: tests instrumentados. Corren en un emulador.
- `gradle/libs.versions.toml`: versiones de las dependencias.

## Referencia

La app de iOS (`../qrobus-ios`) es la referencia de la UI y del comportamiento. Úsala solo para leer.

## Google Maps

La app lee la API key de `local.properties` (git lo ignora): `MAPS_API_KEY=<clave>`. Sin la clave, la app compila, pero el mapa se ve vacío. Nunca guardes la clave en git.

## Project commands

Ejecuta los comandos desde la raíz del repo. Usa solo emuladores ya instalados; no crees uno nuevo.

- Platform: android
- Build: `./gradlew :app:assembleDebug`
- Fast tests: `./gradlew :app:testDebugUnitTest --rerun`
- Slow tests: `./gradlew :app:connectedDebugAndroidTest`
- Format: none
- Tickets: none
- CI: github-actions

### Tests

- No quites `--rerun`: sin cambios, Gradle marca los tests como `UP-TO-DATE` y dice `BUILD SUCCESSFUL` sin ejecutar ninguno.
- Gradle no muestra cuántos tests corrió. Revisa `tests`, `failures`, `errors` y `skipped` en cada `<testsuite>` de estos XML:
  - Rápidos: `app/build/test-results/testDebugUnitTest/`
  - Lentos: `app/build/outputs/androidTest-results/connected/debug/`
- Para correr una sola clase de tests rápidos, agrega `--tests '<paquete>.<Clase>'` antes de `--rerun`.
- Los lentos necesitan un emulador encendido, como `Medium_Phone`. Si hay más de un dispositivo, elige uno con `ANDROID_SERIAL=<serial>`.
- Al terminar, los lentos desinstalan la app del emulador y se pierden sus datos. Si el emulador ya estaba encendido y tiene la app instalada, pregunta antes de correrlos.
