# Firmar Repisa en tu ordenador (Windows)

Tu clave privada (`repisa-release.jks`) se queda **solo en tu ordenador**. Claude te entrega el APK de Repisa **sin
firmar** y tú lo firmas aquí con doble clic. Así nadie más necesita tu clave.

## Preparación (una sola vez)

1. Copia esta carpeta (`firma-windows`) a tu ordenador, por ejemplo a `Documentos\Firma Repisa`.
2. Copia dentro **tu clave** `repisa-release.jks` (la contraseña no se copia: se escribe cuando se pide).
3. Haz doble clic en **`Comprobar-clave.bat`** y escribe la contraseña (no se ve al escribir).
   - La primera vez descarga lo necesario a la carpeta `herramientas` (unos 105 MB, de Google y Eclipse Adoptium,
     con su suma de control comprobada). No instala nada en Windows.
   - Debe decir **«Es la clave de Repisa»**. Si dice otra cosa, esa no es la clave buena.

## Firmar un APK

1. Descarga el APK sin firmar que te entregue Claude (por ejemplo `Repisa-0.15.12-unsigned.apk`).
2. **Arrástralo encima de `Firmar-Repisa.bat`** (o haz doble clic y elígelo).
3. Escribe la contraseña.
4. Al terminar dice **«Firmado con la clave de Repisa»** y deja al lado `Repisa-0.15.12-firmada.apk`.
   Ese es el que instalas en la consola, encima de tu Repisa, sin perder nada.

Si la firma no fuera la de Repisa, el script lo dice en rojo y **no guarda** el APK.

## Comprobar cualquier APK

Arrastra un APK encima de **`Comprobar-APK.bat`**: dice si está firmado con la clave de Repisa (se instalará encima de
tu Repisa) o con otra (no se instalaría encima).

## ¿Cómo sé que la clave recuperada es la de mi Repisa?

Todas las versiones de Repisa desde la 0.13.0, incluida la que tienes instalada, están firmadas con el mismo
certificado, cuya huella SHA-256 es:

```
9e7e37d2652697d62dbe7e269695176f7ed6dc71c5700fbdfe40a414024ac934
```

`Comprobar-clave.bat` calcula la huella de tu `repisa-release.jks` y la compara con esta. Si coinciden, es la clave de
tu Repisa. Para comprobar también el APK que tienes instalado, sin cables: descarga desde GitHub la versión que tienes
(Releases) y pásala por `Comprobar-APK.bat`; como se instaló encima de la tuya, lleva la misma firma.

## Si algo falla

- **«No se pudo abrir la clave»**: contraseña mal escrita (prueba otra vez) o archivo que no es la clave.
- **Windows avisa de que el archivo viene de internet**: clic derecho en el `.bat` → Propiedades → *Desbloquear*.
- Guarda siempre **dos copias** de `repisa-release.jks` y de la contraseña (pendrive y nube personal).
