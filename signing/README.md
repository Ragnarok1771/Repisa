# Firma de las APK

**Desde la 0.13.0**, Repisa se firma con una **clave privada** que no está en este repositorio. GitHub Actions la
recibe de dos secretos del repositorio (*Settings → Secrets and variables → Actions*):

| Secreto | Contenido |
|---|---|
| `REPISA_KEYSTORE_BASE64` | El archivo `repisa-release.jks` codificado en base64 |
| `REPISA_KEYSTORE_PASSWORD` | Su contraseña (la misma para el almacén y la clave; alias `repisa`) |

El workflow *Publicar versiones* comprueba que cada APK publicado lleve la firma `CN=Repisa`; si faltan los secretos,
no publica nada.

Para compilar una versión firmada en local:

```bash
REPISA_KEYSTORE=/ruta/repisa-release.jks REPISA_KEYSTORE_PASSWORD=... ./gradlew assembleRelease
```

Sin esas variables, la versión release se firma con la clave debug de quien compila (solo sirve para pruebas).

**APK sin firmar para firmarlo en tu ordenador:** `./gradlew -Prepisa.unsigned assembleRelease` deja
`app/build/outputs/apk/release/app-release-unsigned.apk`. Se firma en Windows con doble clic con
[`tools/firma-windows`](../tools/firma-windows/LEEME.md), que además comprueba que la clave y el APK firmado llevan la
firma de Repisa (huella SHA-256 `9e7e37d2652697d62dbe7e269695176f7ed6dc71c5700fbdfe40a414024ac934`).

**Repisa Beta:** `./gradlew assembleBeta` compila `com.repisa.app.beta` («Repisa Beta»), firmada con la clave debug,
que se instala junto a Repisa sin tocar sus datos (para probar cambios en la consola). No busca actualizaciones.

**Guarda una copia del `.jks` y de la contraseña fuera de GitHub**: si se pierden, las versiones nuevas no se
podrán instalar encima y todos tendrían que desinstalar.

Las versiones 0.1.0–0.12.0 se firmaron con una clave de depuración (alias `androiddebugkey`) que se quitó del
repositorio. Por eso, pasar de la 0.12.0 a la 0.13.0 requiere desinstalar una vez (con la copia de seguridad hecha).
