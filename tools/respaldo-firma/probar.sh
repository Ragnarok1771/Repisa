#!/usr/bin/env bash
# Prueba completa de empaquetar.sh con una clave FICTICIA y una llave age desechable (no toca ningún secreto real).
# Uso: probar.sh <ruta de age> <ruta de age-keygen> <un APK cualquiera para volver a firmar> <apksigner>
set -euo pipefail
AGE="$1"; KEYGEN="$2"; APK="$3"; APKSIGNER="$4"
aqui="$(cd "$(dirname "$0")" && pwd)"
t="$(mktemp -d)"; trap 'rm -rf "$t"' EXIT
ok() { echo "  OK  $*"; }; mal() { echo "  !!  $*"; exit 1; }

echo "== Clave ficticia y llave age desechable"
pw="$(head -c 18 /dev/urandom | base64 | tr -d '/+=')"
KEYSTORE_PASSWORD="$pw" keytool -genkeypair -keystore "$t/ficticia.jks" -alias repisa -keyalg RSA -keysize 2048 -validity 365 \
  -storepass:env KEYSTORE_PASSWORD -keypass:env KEYSTORE_PASSWORD -dname "CN=Ficticia, O=Prueba" >/dev/null 2>&1
huella=$(KEYSTORE_PASSWORD="$pw" keytool -list -v -keystore "$t/ficticia.jks" -alias repisa -storepass:env KEYSTORE_PASSWORD 2>/dev/null \
  | sed -n 's/.*SHA256: *\([0-9A-Fa-f:]*\).*/\1/p' | head -1 | tr -d ':' | tr 'A-F' 'a-f')
"$KEYGEN" -o "$t/identidad.txt" 2>/dev/null
destinatario="$("$KEYGEN" -y "$t/identidad.txt")"
case "$destinatario" in age1pq1*) ok "llave age poscuántica (ML-KEM-768 + X25519)";; *) ok "llave age: ${destinatario:0:8}…";; esac
b64="$(base64 -w0 "$t/ficticia.jks")"

echo "== 1. Empaquetar (como en GitHub Actions) y revisar lo que se escribe"
KEYSTORE_B64="$b64" KEYSTORE_PASSWORD="$pw" HUELLA_ESPERADA="$huella" AGE_RECIPIENT="$destinatario" AGE="$AGE" SALIDA="$t/salida" \
  TMPDIR="$t/tmp" bash -c 'mkdir -p "$TMPDIR"; "$0/empaquetar.sh"' "$aqui" > "$t/registro.txt" 2>&1
sed 's/^/     | /' "$t/registro.txt"
grep -qF "$pw" "$t/registro.txt" && mal "la contraseña aparece en el registro"
grep -qF "${b64:0:24}" "$t/registro.txt" && mal "la clave (base64) aparece en el registro"
ok "el registro no contiene la contraseña ni la clave"
[ -z "$(ls -A "$t/tmp")" ] && ok "no quedan archivos temporales" || mal "quedan archivos temporales: $(ls "$t/tmp")"
[ "$(ls "$t/salida")" = "Repisa-recuperacion-firma.zip.age" ] && ok "solo sale el paquete cifrado" || mal "sale algo más: $(ls "$t/salida")"
grep -aqF "repisa-release.jks" "$t/salida/Repisa-recuperacion-firma.zip.age" && mal "el paquete no está cifrado"
grep -aqF "$pw" "$t/salida/Repisa-recuperacion-firma.zip.age" && mal "la contraseña se ve en el paquete"
ok "el paquete cifrado no deja ver nombres ni contraseña"

echo "== 2. Recuperar con la llave privada"
"$AGE" -d -i "$t/identidad.txt" -o "$t/r.zip" "$t/salida/Repisa-recuperacion-firma.zip.age"
mkdir -p "$t/r" && (cd "$t/r" && python3 -c "import zipfile; zipfile.ZipFile('../r.zip').extractall('.')")
cd "$t/r/Repisa-recuperacion-firma"
sha256sum -c --quiet SHA256SUMS.txt && ok "huellas de integridad correctas ($(wc -l < SHA256SUMS.txt) archivos)"
cmp -s repisa-release.jks "$t/ficticia.jks" && ok "la clave recuperada es idéntica a la original"
[ "$(base64 -d REPISA_KEYSTORE_BASE64.txt | sha256sum)" = "$(sha256sum < "$t/ficticia.jks")" ] && ok "el base64 para GitHub es la misma clave"
rpw="$(sed -n 's/^contrasena_almacen=//p' credenciales.txt)"
[ "$rpw" = "$pw" ] && ok "credenciales.txt tiene la contraseña correcta"
grep -q "BEGIN CERTIFICATE" certificado-repisa.pem && ok "certificado público incluido"

echo "== 3. Volver a firmar un APK con la clave recuperada"
cp "$APK" "$t/app.apk"
KP="$rpw" "$APKSIGNER" sign --ks repisa-release.jks --ks-key-alias repisa --ks-pass env:KP --key-pass env:KP --out "$t/firmado.apk" "$t/app.apk"
firmada=$("$APKSIGNER" verify --print-certs "$t/firmado.apk" | grep -io "SHA-256 digest: [0-9a-f]*" | awk '{print tolower($3)}' | sort -u)
[ "$firmada" = "$huella" ] && ok "el APK firmado lleva el mismo certificado ($huella)" || mal "certificado distinto"

echo "== 4. Lo que debe fallar"
"$KEYGEN" -o "$t/otra.txt" 2>/dev/null
"$AGE" -d -i "$t/otra.txt" -o /dev/null "$t/salida/Repisa-recuperacion-firma.zip.age" 2>/dev/null && mal "otra llave pudo descifrar" || ok "otra llave privada no lo descifra"
KEYSTORE_B64="$b64" KEYSTORE_PASSWORD="$pw" HUELLA_ESPERADA="9e7e37d2652697d62dbe7e269695176f7ed6dc71c5700fbdfe40a414024ac934" \
  AGE_RECIPIENT="$destinatario" AGE="$AGE" SALIDA="$t/salida2" "$aqui/empaquetar.sh" > /dev/null 2>&1 \
  && mal "empaquetó una clave que no es la esperada" || { [ ! -e "$t/salida2" ] && ok "una clave con otra huella no se empaqueta"; }
KEYSTORE_B64="$b64" KEYSTORE_PASSWORD="incorrecta" HUELLA_ESPERADA="$huella" AGE_RECIPIENT="$destinatario" AGE="$AGE" \
  SALIDA="$t/salida3" "$aqui/empaquetar.sh" > /dev/null 2>&1 && mal "aceptó una contraseña incorrecta" || ok "con la contraseña incorrecta no se empaqueta"
KEYSTORE_B64="$b64" KEYSTORE_PASSWORD="$pw" HUELLA_ESPERADA="$huella" AGE_RECIPIENT="ssh-rsa AAAA" AGE="$AGE" \
  SALIDA="$t/salida4" "$aqui/empaquetar.sh" > /dev/null 2>&1 && mal "aceptó un destinatario que no es age" || ok "un destinatario que no es una llave age se rechaza"
echo "== Todo correcto"
