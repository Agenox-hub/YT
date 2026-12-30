# Endurecimiento de seguridad

**Estado: no lista para usar.** El código compila y pasa las pruebas automáticas, pero no se ha ejecutado en ningún televisor.
Antes de instalarla hay que completar las [pruebas en dispositivo](#pruebas-antes-de-usarla).

## Cambios

| Hallazgo | Qué se hizo | Dónde |
|---|---|---|
| **A1** Credenciales de Google en claro | Cuentas y tokens de sesión cifrados con AES-256-GCM; la clave está protegida por Android Keystore. Los datos antiguos en claro se cifran en el primer arranque. Si el Keystore falla no se guarda nada en claro: hay que volver a iniciar sesión. | Forks: `CredentialCipher`, `GlobalPreferences`, `MediaServiceData` |
| | Las copias (local y Google Drive) ya no incluyen credenciales, y restaurar una copia no las importa. Las cuentas actuales se conservan. | `BackupSanitizer`, `BackupAndRestoreManager`, `GDriveBackupManager` |
| | Copia local automática desactivada por defecto. Copia de Android y transferencia entre dispositivos desactivadas. | `GeneralData`, `AndroidManifest.xml`, `data_extraction_rules.xml` |
| | El código de dispositivo y el secreto del cliente OAuth ya no aparecen en los mensajes de error; el registro de red no incluye cuerpos ni cabeceras. | Forks: `AuthService`, `OkHttpCommons` |
| **A2** TLS sin validar | Eliminado el código que aceptaba cualquier certificado o nombre de servidor. Mínimo Android 8.0 (API 26). | Fork SharedModules, `smarttubetv/build.gradle` |
| **A3** Actualizaciones del autor original | Sin direcciones de actualización; opciones ocultas y permisos de instalar/desinstalar apps retirados. | `AppUpdatePresenter`, `update_urls.xml`, manifiesto |
| **A4** `libj2v8.so` de origen desconocido | Sustituida por la oficial de Maven Central 6.2.1. En los APK compilados, los archivos arm64 y armv7 coinciden byte a byte con los oficiales. | Fork MediaServiceCore |
| **M1** Telemetría | Firebase, Crashlytics y `google-services.json` eliminados. | `smarttubetv/build.gradle` |
| **M2** Clave de firma en CI | CI sin secretos, sin firma, sin publicar APK y con permisos de solo lectura. La clave de release ya no firma compilaciones de depuración. | `CI.yml`, `smarttubetv/build.gradle`, `.gitignore` |
| **M5** QR enviado a un tercero | Los códigos QR se generan en el dispositivo (ZXing). | `QrCodeHelper` |
| **M6** APK "bridge" | Eliminados el instalador y sus opciones de menú. | `presenters/dialogs` |
| **M8** Compilación sin verificar | SHA-256 obligatorio de cada dependencia; Gradle oficial 7.5 con hash fijado; jcenter y jitpack eliminados; solo se usan los submódulos fijados. | `gradle/`, `build.gradle`, `settings.gradle` |

También se corrigió una inyección de comandos en `virustotal_scan.yml` (B5). M4 queda mitigado en parte: una copia externa ya solo
puede escribir en los directorios de ajustes y nunca credenciales.

### Funciones que cambian

- La **búsqueda por voz global del mando** dependía del "bridge" y ya no puede instalarse. La búsqueda por voz dentro de la app se conserva.
- No hay actualizaciones automáticas: cada versión nueva se instala a mano.
- Tras restaurar una copia en otro televisor hay que iniciar sesión de nuevo.
- Android 7.1 y anteriores dejan de ser compatibles.

## Forks de los submódulos

Parte de los cambios está en los forks de Agenox, en la rama `claude/hopeful-brahmagupta-571z3w`. `YT` fija el commit exacto y Gradle se
niega a compilar si faltan los cambios.

| Fork | Commit original | Commit con los cambios |
|---|---|---|
| `Agenox-hub/SharedModules` | `70845d6d71457c17ca0e002e5a48ca25b5f01a71` | `63be41cea1b3fb9543673967371f0e7ebc20fd10` |
| `Agenox-hub/MediaServiceCore` | `8df99e6f9fba765441a33af307cb5b12ec962df8` | `69c99f5adfdd76add0f41a50174cf60e020db8e1` |

**No borrar esas ramas** antes de integrarlas en `master` de cada fork: `YT` dejaría de poder descargarlas. Integrarlas con *merge*, no con
*squash* ni *rebase*, para que los commits fijados se conserven. Al traer cambios de `yuliskov`, revisar que no reviertan los anteriores.

## Compilar y comprobar

Requiere JDK 11 (Robolectric 4.6.1 no admite 17) y Android SDK 34. No hace falta ninguna clave. La variante `ststable` es **RastaClaus TV** (`com.agenox.rastaclaustv`).

```bash
git submodule update --init
./gradlew assembleStstableRelease
./security/check-apk.sh smarttubetv/build/outputs/apk/ststable/release/*.apk
```

Al cambiar una dependencia hay que comprobar su origen, regenerar los hashes y revisar el diff:

```bash
./gradlew --write-verification-metadata sha256 assembleStbetaRelease assembleStstableRelease assembleStfdroidRelease lintStstableRelease :common:testStstableDebugUnitTest
```

## Comprobado

- Compilan los tres sabores (`stbeta`, `ststable`, `stfdroid`) en release, sin firma. Lint de `stbeta` sin errores.
- 53 pruebas unitarias correctas: todas las de `common`, el cifrado y `KeptTokensTest`. No se ejecutó el resto de pruebas de los submódulos.
- `check-apk.sh` correcto en los 12 APK: sin permisos de instalación, Firebase, servicio externo de QR ni direcciones de actualización.
- Las pruebas unitarias **no** cubren el Keystore real, Google Drive ni la reproducción.

## Riesgos pendientes

| Riesgo | Acción |
|---|---|
| Copias antiguas en el almacenamiento o en Drive (`SmartTubeBackup`) pueden contener tokens en claro. | Borrarlas y revocar el acceso en la cuenta de Google. |
| El cifrado no protege en un televisor con root o si se compromete la propia app. | Usar una cuenta de Google dedicada. |
| **M3** Dependencias antiguas (OkHttp, ExoPlayer 2.10.6, Cronet 105, V8 9.3 dentro de J2V8). La oficial es de origen conocido, no moderna. | Plan de actualización; es el riesgo técnico principal. |
| Los hashes fijan lo descargado el día que se generaron; detectan cambios posteriores, no un paquete ya malicioso. | Revisar cada actualización. |
| **M7** Permisos amplios: todos los archivos, superposición y Bluetooth. | Revisar uno a uno probando en TV. |
| **M9** Control remoto DIAL sin autenticación en la red local. | Desactivarlo si no se usa. |
| `usesCleartextTraffic` sigue activo. | Limitarlo tras probar la reproducción. |
| **Dependencia del desarrollador original:** al vincular Google Drive, la app descarga de `github.com/yuliskov` (`constants.json`) la identificación OAuth y la clave de la API de Google. | No usar la copia en Drive hasta crear un proyecto propio en Google Cloud y sustituirla en `ConstantsApi`. |
| Las variantes `stbeta` y `stfdroid` conservan identificador, nombre y logotipo de SmartTube. | Distribuir solo `ststable`. |
| La rama `master` no está protegida y Dependabot está desactivado. | Activarlos en GitHub. |
| Es un cliente no oficial de YouTube: Google puede bloquear la app o limitar la cuenta. | Usar una cuenta dedicada. |

Si se quiere un actualizador propio: servidor de Agenox por HTTPS, manifiesto firmado, comprobación del hash y del certificado del APK, y rechazo de versiones anteriores.

## Pruebas antes de usarla

Usar un televisor TCL C6K, otro equipo con Google TV y uno con Android 8 o 9, con una cuenta de Google de prueba.
Primero anotar versión de Android y arquitectura (muchos televisores usan 32 bits aunque el procesador sea de 64):

```bash
adb shell getprop ro.build.version.release
```

```bash
adb shell getprop ro.product.cpu.abilist
```

**Credenciales**
- [ ] Iniciar sesión con el QR y con el código escrito. El QR abre la página correcta en el móvil.
- [ ] La sesión sigue tras cerrar la app, reiniciar y dejar el televisor desenchufado una noche.
- [ ] En una compilación de depuración, los archivos `media_service_account_data`, `oauth2_account_data` y `media_service_tokens` de `files/global_prefs` están vacíos o empiezan por `enc:v1:`.
- [ ] Cerrar sesión, cambiar de cuenta y usar varias cuentas.
- [ ] `adb logcat` no muestra tokens al iniciar sesión ni al reproducir.

**Copias**
- [ ] Copia local y en Drive: el contenido no tiene ninguno de los tres archivos anteriores.
- [ ] Restaurar ambas, y una copia hecha con la versión anterior: vuelven los ajustes y la cuenta actual se conserva.

**Reproducción (TCL C6K)**
- [ ] 1080p y 4K a 60 fps, HDR, AV1/VP9, directos, Shorts, subtítulos y velocidad, al menos dos horas seguidas.
- [ ] Cambio automático de frecuencia, audio por HDMI eARC/Bluetooth, suspensión y reanudación.
- [ ] Imagen en imagen, segundo plano, canales en la pantalla de inicio y control desde el móvil.
- [ ] Búsqueda por texto y por voz dentro de la app.
- [ ] Tiempo de arranque comparable al de la app original.

**Red**
- [ ] Con un proxy de certificado no confiable, la app rechaza la conexión.
- [ ] El tráfico de una sesión no contacta con `api.qrserver.com` ni Firebase, y solo contacta con `github.com/yuliskov` si se vincula Google Drive.

**Antes de distribuir**
- [ ] CI en verde en GitHub, ramas de los forks integradas.
- [ ] Clave de firma nueva, guardada fuera del repositorio y de CI ordinaria.
