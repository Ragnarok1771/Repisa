# Recuperación de la firma de Repisa

Este paquete contiene la **clave de producción de Repisa**. Con ella se firman las versiones que se instalan encima de
Repisa sin perder nada. Guárdalo cifrado (el `.age`) en al menos dos sitios y no compartas nunca su contenido.

## Contenido

| Archivo | Qué es |
|---|---|
| `repisa-release.jks` | La clave privada (alias en `credenciales.txt`) |
| `credenciales.txt` | Alias, contraseñas y huella del certificado |
| `REPISA_KEYSTORE_BASE64.txt` | La misma clave en base64, tal como la guarda GitHub |
| `certificado-repisa.pem` | El certificado público (se puede compartir) |
| `SHA256SUMS.txt` | Huellas de integridad de todos los archivos |

Huella SHA-256 del certificado de Repisa: `9e7e37d2652697d62dbe7e269695176f7ed6dc71c5700fbdfe40a414024ac934`

## Comprobar el paquete (Windows)

1. Descifra: `age -d -i TU-LLAVE-PRIVADA.txt -o Repisa-recuperacion-firma.zip Repisa-recuperacion-firma.zip.age`
2. Descomprime el zip en una carpeta privada.
3. Integridad: en PowerShell, dentro de la carpeta, `Get-FileHash *.* -Algorithm SHA256` y compara con `SHA256SUMS.txt`.
4. Que es la clave de Repisa: copia `repisa-release.jks` a la herramienta `tools/firma-windows` y abre
   `Comprobar-clave.bat` (contraseña: la de `credenciales.txt`). Debe decir «Es la clave de Repisa».
5. Al terminar, borra la carpeta descomprimida (deja solo el `.age`).

## Volver a configurar la firma en GitHub (si se perdieran los secretos o el repositorio)

En el repositorio: *Settings → Secrets and variables → Actions → New repository secret*:

- `REPISA_KEYSTORE_BASE64`: el contenido de `REPISA_KEYSTORE_BASE64.txt`
- `REPISA_KEYSTORE_PASSWORD`: la contraseña de `credenciales.txt`

Los flujos *APK de prueba firmada* y *Publicar versiones* comprueban la huella de arriba antes de entregar nada.

## Firmar sin GitHub (en tu ordenador)

Con `tools/firma-windows/Firmar-Repisa.bat` sobre un APK sin firmar (`./gradlew -Prepisa.unsigned assembleRelease`).

## Recuperar el proyecto en otro ordenador o repositorio

1. Código: el `git bundle` de Repisa (`git clone Repisa.bundle Repisa`) o un clon de GitHub. Rama de desarrollo:
   `partida`; rama de releases: `claude/anthor-game-library-program-0ckiap`.
2. Para un repositorio nuevo: `git remote add origin <url>` y `git push origin --all`; después, los dos secretos de
   arriba.
3. Las instrucciones completas para compilar, probar y publicar están en `CLAUDE.md` (raíz del proyecto).
