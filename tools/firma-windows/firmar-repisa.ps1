<#
  Firma de Repisa en Windows, con tu clave privada guardada SOLO en tu ordenador.

  Acciones (los .bat de esta carpeta las abren con doble clic):
    firmar   (Firmar-Repisa.bat)    Firma un APK de Repisa sin firmar y comprueba la firma.
    clave    (Comprobar-clave.bat)  Comprueba que repisa-release.jks es la clave de Repisa.
    apk      (Comprobar-APK.bat)    Dice con qué clave está firmado un APK cualquiera.

  La primera vez descarga a la carpeta «herramientas» lo que hace falta (las build-tools de Android y Java), desde
  Google y Eclipse Adoptium, y comprueba su suma de control. La contraseña se pide oculta y no se guarda en ningún sitio.

  Compatible con Windows PowerShell 5.1 (Windows 10 y 11).
#>
param(
    [ValidateSet("firmar", "clave", "apk")] [string]$Accion = "firmar",
    [string]$Apk = "",
    [string]$Clave = "",
    # Para usarlo sin descargar nada (o en pruebas): rutas de java/keytool y de las build-tools ya instaladas.
    [string]$Java = "",
    [string]$Keytool = "",
    [string]$BuildTools = "",
    [System.Security.SecureString]$Password = $null,
    [switch]$SinVentanas
)

$ErrorActionPreference = "Stop"
# Huella SHA-256 del certificado de Repisa (CN=Repisa), la de todas las versiones publicadas desde la 0.13.0.
$HUELLA_REPISA = "9e7e37d2652697d62dbe7e269695176f7ed6dc71c5700fbdfe40a414024ac934"
$ALIAS = "repisa"
$BT_URL = "https://dl.google.com/android/repository/build-tools_r35_windows.zip"
$BT_SHA1 = "af059bb67cf7786f45ee0db85e2d24985df1b4b6"
$JRE_API = "https://api.adoptium.net/v3/assets/latest/17/hotspot?architecture=x64&image_type=jre&os=windows&vendor=eclipse"

$aqui = Split-Path -Parent $MyInvocation.MyCommand.Path
$herr = Join-Path $aqui "herramientas"

function Paso($t) { Write-Host ""; Write-Host "==> $t" -ForegroundColor Cyan }
function Bien($t) { Write-Host "  OK  $t" -ForegroundColor Green }
function Mal($t) { Write-Host "  !!  $t" -ForegroundColor Red }
function Fin($codigo) {
    if (-not $SinVentanas) { Write-Host ""; Read-Host "Pulsa Intro para cerrar" | Out-Null }
    exit $codigo
}

function Descargar($url, $destino, $algoritmo, $suma) {
    Write-Host "  Descargando $url"
    [Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12
    $ProgressPreference = "SilentlyContinue"
    Invoke-WebRequest -Uri $url -OutFile $destino -UseBasicParsing
    $h = (Get-FileHash -Path $destino -Algorithm $algoritmo).Hash.ToLower()
    if ($h -ne $suma.ToLower()) { Remove-Item $destino -Force; throw "La descarga no coincide con su suma de control ($algoritmo). No se usa." }
}

function Herramientas {
    New-Item -ItemType Directory -Force -Path $herr | Out-Null
    # Build-tools de Android: apksigner (firma) y zipalign (alineado).
    $bt = $BuildTools
    if (-not $bt) {
        $jar = Get-ChildItem -Path $herr -Recurse -Filter "apksigner.jar" -ErrorAction SilentlyContinue | Select-Object -First 1
        if (-not $jar) {
            Paso "Primera vez: descargando las herramientas de firma de Android (60 MB)"
            $zip = Join-Path $herr "build-tools.zip"
            Descargar $BT_URL $zip "SHA1" $BT_SHA1
            Expand-Archive -Path $zip -DestinationPath (Join-Path $herr "build-tools") -Force
            Remove-Item $zip -Force
            $jar = Get-ChildItem -Path $herr -Recurse -Filter "apksigner.jar" | Select-Object -First 1
        }
        $bt = Split-Path -Parent (Split-Path -Parent $jar.FullName)
    }
    $script:apksignerJar = (Get-ChildItem -Path $bt -Recurse -Filter "apksigner.jar" | Select-Object -First 1).FullName
    $za = Get-ChildItem -Path $bt -Recurse | Where-Object { $_.Name -eq "zipalign.exe" -or $_.Name -eq "zipalign" } | Select-Object -First 1
    $script:zipalign = if ($za) { $za.FullName } else { $null }

    # Java: el que indiques, el de la carpeta herramientas o uno nuevo (Eclipse Temurin 17, sin instalar nada).
    $script:java = $Java
    $script:keytool = $Keytool
    if (-not $script:java) {
        $j = Get-ChildItem -Path $herr -Recurse -Filter "java.exe" -ErrorAction SilentlyContinue | Select-Object -First 1
        if (-not $j) {
            Paso "Primera vez: descargando Java (Eclipse Temurin 17, 45 MB)"
            $asset = (Invoke-RestMethod -Uri $JRE_API -UseBasicParsing)[0].binary.package
            $zip = Join-Path $herr "jre.zip"
            Descargar $asset.link $zip "SHA256" $asset.checksum
            Expand-Archive -Path $zip -DestinationPath (Join-Path $herr "java") -Force
            Remove-Item $zip -Force
            $j = Get-ChildItem -Path $herr -Recurse -Filter "java.exe" | Select-Object -First 1
        }
        $script:java = $j.FullName
    }
    if (-not $script:keytool) {
        $dir = Split-Path -Parent $script:java
        $script:keytool = @("keytool.exe", "keytool") | ForEach-Object { Join-Path $dir $_ } | Where-Object { Test-Path $_ } | Select-Object -First 1
    }
}

function Elegir($titulo, $filtro, $inicial) {
    if ($SinVentanas) { return $inicial }
    Add-Type -AssemblyName System.Windows.Forms
    $d = New-Object System.Windows.Forms.OpenFileDialog
    $d.Title = $titulo; $d.Filter = $filtro
    if ($inicial -and (Test-Path $inicial)) { $d.InitialDirectory = Split-Path -Parent $inicial }
    if ($d.ShowDialog() -eq [System.Windows.Forms.DialogResult]::OK) { return $d.FileName }
    return $null
}

function Contrasena {
    if ($Password) { return $Password }
    return Read-Host "Contraseña de la clave (no se ve al escribir)" -AsSecureString
}

# Pasa la contraseña a java por una variable de entorno de este proceso (no queda en ningún archivo ni en el historial).
function ConContrasena([System.Security.SecureString]$pw, [scriptblock]$bloque) {
    $b = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($pw)
    try {
        $env:REPISA_PW = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($b)
        & $bloque
    } finally {
        Remove-Item Env:REPISA_PW -ErrorAction SilentlyContinue
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($b)
    }
}

function HuellaDeApk($ruta) {
    $salida = & $script:java -jar $script:apksignerJar verify --print-certs $ruta 2>&1 | Out-String
    $m = [regex]::Match($salida, "SHA-256 digest:\s*([0-9a-fA-F]{64})")
    return @{ Firmado = ($LASTEXITCODE -eq 0); Huella = $(if ($m.Success) { $m.Groups[1].Value.ToLower() } else { $null }); Texto = $salida }
}

function ClaveRepisa {
    $c = $Clave
    if (-not $c) { $c = Join-Path $aqui "repisa-release.jks" }
    if (-not (Test-Path $c)) { $c = Elegir "Elige tu clave de Repisa (repisa-release.jks)" "Clave de Android (*.jks;*.keystore)|*.jks;*.keystore" $c }
    if (-not $c -or -not (Test-Path $c)) { Mal "No se encontró la clave (repisa-release.jks)."; Fin 2 }
    return $c
}

try {
    Write-Host "Firma de Repisa" -ForegroundColor Yellow
    Herramientas

    if ($Accion -eq "apk") {
        $a = $Apk
        if (-not $a) { $a = Elegir "Elige el APK que quieres comprobar" "APK de Android (*.apk)|*.apk" $null }
        if (-not $a) { Fin 2 }
        $r = HuellaDeApk $a
        if (-not $r.Firmado -or -not $r.Huella) { Mal "Este APK no está firmado."; Fin 1 }
        Write-Host "  Huella: $($r.Huella)"
        if ($r.Huella -eq $HUELLA_REPISA) { Bien "Firmado con la clave de Repisa: se instala encima de tu Repisa sin perder nada."; Fin 0 }
        Mal "Firmado con OTRA clave: no se instalaría encima de tu Repisa."; Fin 1
    }

    $jks = ClaveRepisa
    $pw = Contrasena

    # La clave: ¿es la de Repisa? (la huella de su certificado es la de las versiones publicadas)
    Paso "Comprobando la clave"
    $lista = ConContrasena $pw { & $script:keytool -list -v -keystore $jks -alias $ALIAS -storepass:env REPISA_PW 2>&1 | Out-String }
    if ($LASTEXITCODE -ne 0) { Mal "No se pudo abrir la clave: contraseña incorrecta o archivo que no es la clave de Repisa."; Fin 1 }
    $m = [regex]::Match($lista, "SHA256:\s*([0-9A-Fa-f:]{95})")
    $huellaClave = if ($m.Success) { $m.Groups[1].Value.Replace(":", "").ToLower() } else { "" }
    Write-Host "  Huella de la clave: $huellaClave"
    if ($huellaClave -ne $HUELLA_REPISA) { Mal "Esta clave NO es la de Repisa: lo que firmes con ella no se instalará encima de tu Repisa."; Fin 1 }
    Bien "Es la clave de Repisa (la misma de las versiones publicadas)."
    if ($Accion -eq "clave") { Fin 0 }

    # Firmar
    $a = $Apk
    if (-not $a) { $a = Elegir "Elige el APK de Repisa SIN firmar" "APK de Android (*.apk)|*.apk" $null }
    if (-not $a -or -not (Test-Path $a)) { Mal "No se eligió ningún APK."; Fin 2 }
    $dir = Split-Path -Parent (Resolve-Path $a)
    $base = [IO.Path]::GetFileNameWithoutExtension($a) -replace "(?i)[-_ ]?(unsigned|sin[-_ ]firmar)$", ""
    $salida = Join-Path $dir "$base-firmada.apk"
    $entrada = (Resolve-Path $a).Path

    Paso "Preparando el APK"
    if ($script:zipalign) {
        & $script:zipalign -c -p 4 $entrada *> $null
        if ($LASTEXITCODE -ne 0) {
            $alineado = Join-Path $env:TEMP "repisa-alineada.apk"
            & $script:zipalign -p -f 4 $entrada $alineado
            if ($LASTEXITCODE -ne 0) { Mal "No se pudo alinear el APK."; Fin 1 }
            $entrada = $alineado
        }
    }
    Bien "Listo para firmar."

    Paso "Firmando"
    ConContrasena $pw { & $script:java -jar $script:apksignerJar sign --ks $jks --ks-key-alias $ALIAS --ks-pass env:REPISA_PW --key-pass env:REPISA_PW --out $salida $entrada }
    if ($LASTEXITCODE -ne 0 -or -not (Test-Path $salida)) { Mal "La firma falló."; Fin 1 }
    Remove-Item ($salida + ".idsig") -ErrorAction SilentlyContinue

    Paso "Comprobando la firma del APK"
    $r = HuellaDeApk $salida
    if ($r.Firmado -and $r.Huella -eq $HUELLA_REPISA) {
        Bien "Firmado con la clave de Repisa: se instala encima de tu Repisa sin perder nada."
        Write-Host "  APK firmado: $salida" -ForegroundColor Yellow
        Fin 0
    }
    Remove-Item $salida -Force -ErrorAction SilentlyContinue
    Mal "La firma del APK no es la de Repisa. No se ha guardado."
    Fin 1
} catch {
    Mal $_.Exception.Message
    Fin 1
}
