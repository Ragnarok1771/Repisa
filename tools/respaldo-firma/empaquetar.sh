#!/usr/bin/env bash
# Paquete de recuperación de la firma de Repisa, cifrado con age para UNA llave pública (la del usuario).
#
# Entradas (variables de entorno; nunca como argumentos, que se ven en la lista de procesos):
#   KEYSTORE_B64       la clave (.jks) en base64
#   KEYSTORE_PASSWORD  su contraseña (almacén y clave)
#   KEY_ALIAS          alias (por defecto: repisa)
#   HUELLA_ESPERADA    huella SHA-256 que debe tener el certificado (sin «:»); si no coincide, no se crea nada
#   AGE_RECIPIENT      llave PÚBLICA age del usuario (age1…)
#   AGE                ruta del programa age
#   SALIDA             carpeta donde dejar Repisa-recuperacion-firma.zip.age (lo único que sale de aquí)
#
# Lo que escribe en pantalla es solo información pública: huella del certificado, nombres de archivo y la suma del
# paquete cifrado. No usa «set -x» y no depende de que el registro oculte secretos.
set -euo pipefail
umask 077

: "${KEYSTORE_B64:?}" "${KEYSTORE_PASSWORD:?}" "${HUELLA_ESPERADA:?}" "${AGE_RECIPIENT:?}" "${AGE:?}" "${SALIDA:?}"
KEY_ALIAS="${KEY_ALIAS:-repisa}"
aqui="$(cd "$(dirname "$0")" && pwd)"

case "$AGE_RECIPIENT" in age1*) ;; *) echo "La llave pública age debe empezar por age1"; exit 1;; esac

trabajo="$(mktemp -d)"
borrar() { find "$trabajo" -type f -exec shred -u {} + 2>/dev/null || true; rm -rf "$trabajo"; }
trap borrar EXIT

paq="$trabajo/Repisa-recuperacion-firma"
mkdir -p "$paq"
printf '%s' "$KEYSTORE_B64" | base64 -d > "$paq/repisa-release.jks"

# 1. Es la clave de Repisa (o no sale nada).
huella=$(keytool -list -v -keystore "$paq/repisa-release.jks" -alias "$KEY_ALIAS" -storepass:env KEYSTORE_PASSWORD 2>/dev/null \
  | sed -n 's/.*SHA256: *\([0-9A-Fa-f:]*\).*/\1/p' | head -1 | tr -d ':' | tr 'A-F' 'a-f')
if [ "$huella" != "$HUELLA_ESPERADA" ]; then
  echo "La clave no tiene la huella esperada (o la contraseña no es correcta): no se crea el paquete."
  exit 1
fi
echo "Clave comprobada: huella $huella"

# 2. Contenido: clave, datos para usarla, certificado público, LEEME y huellas de integridad.
keytool -exportcert -rfc -keystore "$paq/repisa-release.jks" -alias "$KEY_ALIAS" -storepass:env KEYSTORE_PASSWORD \
  > "$paq/certificado-repisa.pem" 2>/dev/null
{
  echo "alias=$KEY_ALIAS"
  echo "contrasena_almacen=$KEYSTORE_PASSWORD"
  echo "contrasena_clave=$KEYSTORE_PASSWORD"
  echo "huella_sha256=$huella"
  echo "secretos_github=REPISA_KEYSTORE_BASE64 (el .jks en base64) y REPISA_KEYSTORE_PASSWORD (la contraseña)"
} > "$paq/credenciales.txt"
printf '%s' "$KEYSTORE_B64" > "$paq/REPISA_KEYSTORE_BASE64.txt"
cp "$aqui/LEEME-recuperacion.md" "$paq/LEEME.md"
(cd "$paq" && sha256sum repisa-release.jks credenciales.txt REPISA_KEYSTORE_BASE64.txt certificado-repisa.pem LEEME.md > SHA256SUMS.txt)

# 3. Zip y cifrado para la llave pública del usuario. Fuera de esta carpeta temporal solo sale el .age.
(cd "$trabajo" && python3 -c "
import zipfile, os, sys
z = zipfile.ZipFile('Repisa-recuperacion-firma.zip', 'w', zipfile.ZIP_DEFLATED)
for f in sorted(os.listdir('Repisa-recuperacion-firma')):
    z.write(os.path.join('Repisa-recuperacion-firma', f))
z.close()")
mkdir -p "$SALIDA"
"$AGE" -r "$AGE_RECIPIENT" -o "$SALIDA/Repisa-recuperacion-firma.zip.age" "$trabajo/Repisa-recuperacion-firma.zip"
echo "Paquete cifrado: Repisa-recuperacion-firma.zip.age"
echo "SHA-256 del paquete cifrado: $(sha256sum "$SALIDA/Repisa-recuperacion-firma.zip.age" | cut -d' ' -f1)"
