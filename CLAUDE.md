# Repisa: instrucciones permanentes del proyecto

App Android (Kotlin + Jetpack Compose) de biblioteca de juegos para la AYN Thor (doble pantalla). El usuario escribe
en español: responder en español. GPL-3.0.

## Conservación del trabajo (obligatorio)

Los contenedores de Claude Code son temporales: al reemplazarse se pierde todo lo que no esté en GitHub (commits sin
subir, carpetas temporales, scratchpad). Por eso:

- **Rama de desarrollo: `partida`.** Cada cambio funcional importante se confirma con un commit y se sube enseguida:
  `git push origin partida` (nunca `--force`). Subir `partida` **no publica nada**.
- **Rama de releases: `claude/anthor-game-library-program-0ckiap`.** Solo se toca para publicar una versión, y solo
  cuando el usuario lo pide expresamente. El flujo *Publicar versiones* (`.github/workflows/releases.yml`) solo se
  ejecuta en esa rama. *Compilar APK* (`build.yml`) compila en cada push (sin firma de Repisa) y no publica.
- **Nada importante solo en carpetas temporales.** Lo que haya que conservar va al repositorio (código, pruebas,
  documentación) o se entrega al usuario. Las capturas y APK de prueba se pueden regenerar.
- **Nunca en el repositorio:** claves de firma (`*.jks`, `*.keystore`), contraseñas, tokens, claves API. Antes de cada
  push, revisar el diff (`git diff origin/partida..partida`) en busca de secretos.
- Commits con el pie de autoría que indique la sesión. Sin pull requests salvo que el usuario los pida.

## APK de prueba (procedimiento habitual)

El usuario prueba cada cambio instalando el APK **encima de su Repisa** (mismo `applicationId`, firma de Repisa, sin
perder datos). No se usa Repisa Beta para esto ni se publican releases.

1. Commit y `git push origin partida`. El flujo *APK de prueba firmada* (`.github/workflows/apk-prueba.yml`, solo en
   `partida`, solo lectura, sin acceso a releases) firma con la clave de Repisa de los secretos, comprueba la huella
   completa y el paquete `com.repisa.app`, y deja el artefacto `Repisa-<versión>-prueba.<N>` **1 día**.
2. Descargar: `gh api "repos/Ragnarok1771/Pruebas/actions/workflows/apk-prueba.yml/runs?per_page=1"` (id; esperar a
   `conclusion: success`), `gh api repos/Ragnarok1771/Pruebas/actions/runs/<id>/artifacts` y
   `gh api repos/Ragnarok1771/Pruebas/actions/artifacts/<id>/zip > apk.zip`. Después **borrar el artefacto**
   (`gh api -X DELETE repos/Ragnarok1771/Pruebas/actions/artifacts/<id>`): el repositorio es público.
3. **Antes de entregarlo, comprobar la firma**: `apksigner verify --print-certs <apk>` debe mostrar la huella de Repisa
   (abajo). Nunca entregar para instalar encima un APK compilado en el contenedor (lleva firma de desarrollo).
4. Versiones: la prueba lleva la versión actual con `-prueba.N` y el mismo `versionCode`, así se instala encima de la
   publicada; la versión definitiva sube `versionCode` y `versionName` y se instala encima de cualquier prueba
   (`UpdaterTest`). No subir la versión para las pruebas.
5. Si la firma falla: informar del motivo (paso que falló) sin mostrar secretos y **sin generar otra clave**.

## Firma

- La **clave de producción** (`repisa-release.jks`, alias `repisa`) la guarda el usuario. GitHub Actions la tiene en
  los secretos `REPISA_KEYSTORE_BASE64` y `REPISA_KEYSTORE_PASSWORD` (solo para publicar).
- Huella SHA-256 del certificado de Repisa (CN=Repisa): `9e7e37d2652697d62dbe7e269695176f7ed6dc71c5700fbdfe40a414024ac934`.
- Nunca generar otra clave de producción ni cambiar el `applicationId` (`com.repisa.app`).
- APK de producción **sin firmar** para que el usuario lo firme en Windows: `./gradlew -Prepisa.unsigned :app:assembleRelease`
  → `app/build/outputs/apk/release/app-release-unsigned.apk`. Herramienta del usuario: `tools/firma-windows/`.
- **Repisa Beta** (`com.repisa.app.beta`, «Repisa Beta», firma de desarrollo, sin actualizador): se instala junto a
  Repisa sin tocar sus datos. `./gradlew :app:assembleBeta` → `app/build/outputs/apk/beta/app-beta.apk`. Su firma es la
  clave debug del contenedor: si cambia de contenedor, la Beta nueva no se instala encima de la anterior (desinstalar
  la Beta primero; solo se pierden sus datos de prueba).

## Preparar un contenedor nuevo

```bash
# Android SDK (no viene instalado)
mkdir -p /opt/android-sdk/cmdline-tools && cd /tmp
curl -sO https://dl.google.com/android/repository/commandlinetools-linux-9862592_latest.zip
unzip -q commandlinetools-linux-9862592_latest.zip && mv cmdline-tools /opt/android-sdk/cmdline-tools/latest
yes | /opt/android-sdk/cmdline-tools/latest/bin/sdkmanager --sdk_root=/opt/android-sdk --licenses
/opt/android-sdk/cmdline-tools/latest/bin/sdkmanager --sdk_root=/opt/android-sdk "platforms;android-35" "build-tools;35.0.0" "platform-tools"
cd <repo> && echo "sdk.dir=/opt/android-sdk" > local.properties
git checkout partida   # o: git fetch origin partida && git checkout partida
./gradlew -q --refresh-dependencies :app:compileDebugKotlin   # --refresh-dependencies si Gradle guardó un fallo de descarga
```

## Pruebas

- Toda la batería: `./gradlew -q :app:testDebugUnitTest` y revisar `app/build/test-results/testDebugUnitTest/*.xml`.
  Si falla con «Class not found: java/nio/ShortBuffer|DoubleBuffer», repetir (fallo intermitente de Robolectric).
- Capturas a tamaño de la Thor (pantalla de arriba 960×540 dp xhdpi): pruebas `render/*Render.kt` con
  `-Drender.out=DIR -Drender.<nombre>=1`. El usuario quiere ver con imágenes cada cambio visible.
- Textos: se editan en `tools/i18n/strings.py` (9 idiomas) y se generan con `python3 tools/i18n/strings.py`.
- Después de cada cambio: revisar el código en busca de errores, corregirlos y optimizar.

## Publicar una versión (solo si el usuario lo pide)

En `partida`: CHANGELOG (sección `## [x.y.z]`), README si hace falta, subir `versionCode`/`versionName` en
`app/build.gradle.kts` y en `releases/versions.json` fijar la versión anterior a su commit de la rama de releases y
añadir la nueva con `"commit": "HEAD"`. Después, en la rama de releases, un commit con el árbol de `partida`
(`git commit-tree "partida^{tree}" -p <rama-releases>`), avanzar la rama y subirla. Comprobar el APK publicado
(`apksigner verify --print-certs`: huella de arriba).
