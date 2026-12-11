# AlbaLab

App Android para **CORPALIV / Alba Lab**, organización sin fines de lucro que promueve la autonomía y la inclusión social y laboral de personas con discapacidad múltiple. La app reúne en un solo lugar el propósito de la organización, sus programas y su catálogo, y permite que una persona o empresa interesada envíe un **registro de interés** (donación, alianza, voluntariado, compra de productos o capacitación). El equipo de vinculación revisa, actualiza el estado y gestiona esas solicitudes desde la misma app. Cada persona entra con una **cuenta y un rol** que define qué puede hacer.

La app se conecta a **microservicios propios en Spring Boot** (repositorio [AlbaLab-backend](https://github.com/braliaga/AlbaLab-backend)) y consume **dos APIs externas** (mindicador.cl y Nager.Date).

Proyecto de la asignatura DSY1105 · Desarrollo de Aplicaciones Móviles (Duoc UC) · Evaluación Final Transversal (EFT).

## 1. Nombre del proyecto

**AlbaLab** · Kotlin + Jetpack Compose (MVVM) · minSdk 24 · targetSdk 37 · versión 2.0.

## 2. Integrantes

- Branco Aliaga
- Paulo Catalán

## 3. Roles y usuarios de prueba

Los cuatro usuarios los crea `ms-auth` al iniciar. Clave de todos: **`Alba2026!`**.

| Rol | Qué puede hacer en la app | Usuario de prueba |
|---|---|---|
| Visitante (sin cuenta) | Ver Inicio, Programas y Catálogo; enviar el formulario "Quiero colaborar"; crear una cuenta o recuperar la contraseña | — |
| Colaborador | Lo del visitante + perfil + **Mis solicitudes** (solo lectura de lo que ha enviado). Quien se registra desde la app queda con este rol | `colaborador@albalab.cl` |
| Gestor de vinculación | Perfil + **Registros**: listar, editar, cambiar estado y eliminar solicitudes (pide biometría al entrar) | `gestor@albalab.cl` |
| Editor de contenidos | Perfil + **Gestión del catálogo**: crear, editar y eliminar productos | `editor@albalab.cl` |
| Administrador | Todas las secciones anteriores + **Usuarios y roles** (pide biometría al entrar a Registros) | `admin@albalab.cl` |

Los permisos de la interfaz viven en la jerarquía `Usuario` (ver sección POO). El backend es quien autoriza de verdad: cada llamada se valida por rol en el gateway.

## 4. Funcionalidades

**Cuentas y sesión**
- **Login** de cualquier rol contra `ms-auth`; el token JWT se adjunta a cada llamada y, si expira, la app vuelve al login.
- **Registro de usuario:** pantalla "Crear cuenta" (correo, nombre, contraseña de 8+ caracteres con letra y número). La cuenta queda como **COLABORADOR**.
- **Recuperación de contraseña con código por correo:** se pide el código con el correo y luego se ingresa código + contraseña nueva. En desarrollo el correo llega a **Mailpit**: bandeja en <http://localhost:8025>.
- **Perfil:** editar nombre y teléfono, cambiar contraseña y cerrar sesión.
- **Panel "Cuenta"** (pestaña inferior): muestra las tarjetas de las secciones que el rol puede usar. Sin sesión, la pestaña lleva al login.

**Secciones por rol**
- **Mis solicitudes** (colaborador, admin): estado de las solicitudes enviadas con su cuenta (`GET /solicitudes/mias`).
- **Registros** (gestor, admin): la gestión de solicitudes descrita abajo.
- **Gestión del catálogo** (editor, admin): lista de productos con alta, edición y baja contra `ms-contenidos`. El Catálogo público se recarga al guardar.
- **Usuarios y roles** (admin): lista de cuentas y cambio de rol. El servidor rechaza que el admin cambie su propio rol.

**Contenido institucional (desde ms-contenidos)**
- Inicio, Programas e Impacto y Catálogo Solidario se cargan desde el microservicio `ms-contenidos`. Si el backend no responde, la app muestra una copia local (`ContenidoFicticio`) y nunca queda vacía.
- **Datos de hoy** en Inicio: UF y dólar del día (API externa **mindicador.cl**) y el **próximo feriado** (API externa **Nager.Date**).
- En el Catálogo, cada precio muestra su equivalente en UF y US$ con los valores del día.

**Solicitudes de colaboración: CRUD completo contra ms-vinculacion**
- **Crear:** formulario "Quiero colaborar" (texto, número, fecha, radios, checkbox, switch y foto opcional). Valida cada campo con ícono y mensaje, envía la solicitud al servidor (estado `RECIBIDA`) y, solo si el servidor la confirma, muestra una notificación local. Si no hay conexión, el formulario conserva los datos y ofrece "Reintentar envío". Con sesión iniciada, la solicitud queda ligada a la cuenta.
- **Aviso de feriado:** si la fecha de contacto cae en un feriado de Chile, el formulario avisa que el equipo no atiende ese día (informativo, no bloquea el envío).
- **Leer:** "Mis registros" lista las solicitudes del servidor, con buscador por nombre, chips por tipo de ayuda, estado de cada solicitud y botón para actualizar. Room guarda una copia local para mostrarla al instante y sin conexión.
- **Actualizar:** "Editar registro" cambia teléfono, contacto preferido y novedades (`PUT`) y el **estado** de la solicitud (`PATCH`, queda en el historial del servidor).
- **Eliminar:** con un diálogo de confirmación que nombra el registro (`DELETE`).

**Seguridad**
- **Biometría** del dispositivo (huella o PIN): se pide al entrar a **Registros** desde Cuenta, para los roles que gestionan datos de terceros (gestor y admin). La tarjeta muestra un candado.
- Las rutas de gestión están protegidas: quien llega sin la sección (o sin sesión) es redirigido a Cuenta o al login.

**Experiencia**
- Identidad visual de [albalab.corpaliv.cl](https://albalab.corpaliv.cl/): paleta de marca en modo claro y oscuro, fuentes Josefin Sans y DM Sans.
- Barra de navegación inferior (o `NavigationRail` en horizontal), transiciones y animaciones cortas que respetan "Quitar animaciones".
- Todas las llamadas remotas manejan errores con mensajes en español y opción de reintento: la app no se cierra si el backend o internet fallan.

**Bonus tracks**

| Bonus | Dónde |
|---|---|
| Rotación de pantalla | Todas las pantallas: 2 columnas en Inicio y Catálogo, rail en horizontal, estado conservado |
| Autenticación biométrica | `utils/Biometria.kt`, exigida al entrar a Registros (gestor y admin) |
| Notificaciones locales | `utils/Notificaciones.kt`, al confirmar el servidor un registro |
| Filtros dinámicos | `RegistrosViewModel` + buscador y chips en `PantallaMisRegistros` |

## 5. Endpoints utilizados

### Microservicios propios (vía api-gateway `http://10.0.2.2:9090/`)

| Método | Endpoint | Microservicio | Uso en la app | Rol requerido |
|---|---|---|---|---|
| POST | `/auth/login` | ms-auth | Login | Público |
| POST | `/auth/register` | ms-auth | Crear cuenta (queda COLABORADOR) | Público |
| POST | `/auth/recuperar` | ms-auth | Pedir código de recuperación por correo | Público |
| POST | `/auth/restablecer` | ms-auth | Cambiar contraseña con el código | Público |
| GET, PUT | `/auth/perfil` | ms-auth | Ver y editar nombre y teléfono | Cualquier sesión |
| PUT | `/auth/perfil/password` | ms-auth | Cambiar contraseña | Cualquier sesión |
| GET | `/auth/usuarios` | ms-auth | Lista de usuarios | ADMIN |
| PATCH | `/auth/usuarios/{id}/rol` | ms-auth | Cambiar el rol de un usuario | ADMIN |
| GET | `/programas`, `/casos`, `/productos`, `/indicadores`, `/destinos` | ms-contenidos | Inicio, Programas, Catálogo | Público |
| POST | `/productos` | ms-contenidos | Crear producto | EDITOR_CONTENIDOS, ADMIN |
| PUT | `/productos/{id}` | ms-contenidos | Editar producto | EDITOR_CONTENIDOS, ADMIN |
| DELETE | `/productos/{id}` | ms-contenidos | Eliminar producto | EDITOR_CONTENIDOS, ADMIN |
| POST | `/solicitudes` | ms-vinculacion | Enviar formulario de interés | Público (con sesión se liga a la cuenta) |
| GET | `/solicitudes/mias` | ms-vinculacion | "Mis solicitudes" | COLABORADOR, ADMIN |
| GET | `/solicitudes` | ms-vinculacion | Lista de "Mis registros" | GESTOR_VINCULACION, ADMIN |
| PUT | `/solicitudes/{id}` | ms-vinculacion | Editar datos de contacto | GESTOR_VINCULACION, ADMIN |
| PATCH | `/solicitudes/{id}/estado` | ms-vinculacion | Cambiar estado (queda en historial) | GESTOR_VINCULACION, ADMIN |
| DELETE | `/solicitudes/{id}` | ms-vinculacion | Eliminar solicitud | GESTOR_VINCULACION, ADMIN |

### APIs externas (Retrofit, clientes separados de los microservicios)

| API | Endpoint | Uso |
|---|---|---|
| mindicador.cl | `GET https://mindicador.cl/api` | UF y dólar del día en Inicio y equivalencias en el Catálogo |
| Nager.Date | `GET https://date.nager.at/api/v3/PublicHolidays/{año}/CL` | Aviso de feriado en el formulario y próximo feriado en Inicio |

## 6. Pasos para ejecutar

1. **Backend** (repositorio `AlbaLab-backend`): con **Docker Desktop** abierto, en la carpeta del repositorio:
   ```
   docker compose up --build -d
   ```
   Levanta MySQL, Mailpit y los 4 servicios (gateway en el puerto 9090). Ver su README para más detalle.
   > **Puerto 9090 ocupado:** si otro programa del PC usa el puerto 9090, el gateway no arranca. Hay que liberarlo antes de levantar el backend, porque la app apunta a `10.0.2.2:9090`.
2. **App:** abrir esta carpeta en **Android Studio**, esperar el Sync de Gradle e iniciar un emulador (API 24 o superior).
3. Presionar **Run**. En Android 17 la app pide el permiso de **dispositivos cercanos / red local**: es necesario para conectarse al backend que corre en el PC. Si se niega, la app funciona con el contenido local.
4. **Entrar según el rol:** pestaña **Cuenta** → login con el usuario de prueba del rol (tabla de la sección 3, clave `Alba2026!`). También se puede crear una cuenta nueva (queda como colaborador).
5. **Recuperar contraseña:** en el login, "¿Olvidaste tu contraseña?" → ingresar el correo → abrir Mailpit en <http://localhost:8025>, copiar el código de 6 dígitos y completarlo en la app junto con la contraseña nueva.
6. Para entrar a **Registros** (gestor o admin), el emulador necesita un bloqueo de pantalla (por ejemplo `adb shell locksettings set-pin 1234`). Desde Cuenta → Registros pide biometría (PIN) y abre la lista.

**Teléfono físico:** cambiar `API_BASE_URL` en `app/build.gradle.kts` por la IP del PC en la red (por ejemplo `http://192.168.1.10:9090/`) y agregar esa IP en `res/xml/network_security_config.xml`.

### Tests y cobertura

```
./gradlew testDebugUnitTest jacocoLogica   # 115 pruebas unitarias (JUnit + MockK + coroutines-test) y reporte de cobertura
./gradlew connectedDebugAndroidTest        # prueba instrumentada de Room (requiere emulador)
```

El reporte queda en `app/build/reports/jacoco/jacocoLogica/html/index.html`. Mide ViewModels, repositorios, la capa remota (`llamarApi`, `Sesion`), el modelo `Usuario` y los formatos. Excluye la UI de Compose, el código generado y las DTOs. **Cobertura actual: 98,2 % de líneas y 92,3 % de ramas** (contadores LINE y BRANCH del XML de JaCoCo). El backend tiene sus propias pruebas (ver su README).

En Windows, si la terminal indica que `JAVA_HOME` no está definido, apuntarlo al JDK de Android Studio (`<carpeta de Android Studio>/jbr`).

## 7. APK firmado y llave

- **APK firmado:** [`apk/AlbaLab-release.apk`](apk/AlbaLab-release.apk), **versión 2.0** (`versionCode` 2), firmado con la misma llave de la entrega anterior (firma APK Signature Scheme v2, verificada con `apksigner verify`).
- **Llave:** [`app/albalab.jks`](app/albalab.jks), alias `albalab`, válida por 10.000 días.
- **Configuración:** `signingConfigs.release` en [`app/build.gradle.kts`](app/build.gradle.kts), que lee [`keystore.properties`](keystore.properties).
- Para regenerarlo: `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`.

> En un proyecto real la llave y sus contraseñas **no** se suben al repositorio; aquí se incluyen porque la evaluación lo exige.

**Capturas:**

Verificación de la firma del APK con `apksigner`:

![APK firmado](docs/captura-apk-firmado.png)

Contenido del keystore con `keytool`. La huella SHA-256 del certificado (`56:D4:02:9E…A3:72`) es la misma con la que está firmado el APK:

![Keystore .jks](docs/captura-jks.png)

## 8. Arquitectura

Patrón **MVVM** con repositorios que reciben sus dependencias por constructor (así se reemplazan por MockK en los tests).

```
cl/duoc/albalab/
├── data/
│   ├── model/        Usuario (sealed) + Rol, Permiso, Seccion, RolDesconocidoException,
│   │                 RegistroInteres (caché Room), EstadoSolicitud, TipoAyuda, ContactoPreferido, Contenido
│   ├── local/        RegistroDao, AppDatabase (Room), ContenidoFicticio (respaldo local)
│   └── remote/       ApiAlbaLab, ApiMindicador, ApiFeriados (Retrofit), RedAlbaLab, Sesion (JWT + usuario),
│                     ErrorApi (sealed) + llamarApi (errores → mensajes), dto/
├── repository/       RegistroRepository, ContenidoRepository, AuthRepository, UsuariosRepository,
│                     IndicadoresRepository, FeriadosRepository
├── viewmodel/        Validaciones, RegistroViewModel, RegistrosViewModel, EdicionViewModel,
│                     ContenidoViewModel, LoginViewModel, RegistroUsuarioViewModel, RecuperarViewModel,
│                     PerfilViewModel, MisSolicitudesViewModel, ProductosViewModel,
│                     EdicionProductoViewModel, UsuariosViewModel
├── utils/            Biometria, Notificaciones, ImagenStorage, FormatoClp
└── ui/               theme/, navegacion/AppNavegacion, componentes/,
                      screens/ (Inicio, Programas, Catálogo, Registro, MisRegistros, EditarRegistro,
                               Login, RegistroUsuario, Recuperar, Cuenta, Perfil, MisSolicitudes,
                               GestionCatalogo, EditarProducto, Usuarios)
```

- `ms-vinculacion` es la fuente de verdad de las solicitudes; Room guarda una copia para mostrar la lista al instante y sin conexión.
- `llamarApi` envuelve cada llamada en `Result` y traduce cualquier falla (sin red, 401, validación del servidor) a un mensaje en español. Es también el único lugar que cierra la sesión ante un 401.

### Gestión de estado desacoplada

Cada pantalla tiene un ViewModel que expone un `StateFlow` de solo lectura (`MutableStateFlow` privado + `asStateFlow()`, por ejemplo en `viewmodel/UsuariosViewModel.kt`). Las pantallas Compose solo **observan** ese estado y avisan eventos al ViewModel; no contienen lógica de negocio ni llamadas de red. El estado sobrevive a la rotación porque vive en el ViewModel.

### POO: jerarquía de usuarios y errores

- **`data/model/Usuario.kt`:** `sealed class Usuario` con las subclases `Colaborador`, `GestorVinculacion`, `EditorContenidos` y `Administrador`. Cada una sobrescribe `rol`, `permisos`, `secciones` y `requiereBiometria` (**polimorfismo**). La UI usa `usuario.secciones`, `usuario.puede(permiso)` y `usuario.requiereBiometria` (`ui/screens/PantallaCuenta.kt`, `ui/navegacion/AppNavegacion.kt`) y nunca hace `when(rol)`. El único `when` sobre el rol está en la fábrica `Usuario.desde`, que construye la subclase a partir del texto del servidor.
- **`RolDesconocidoException`** (mismo archivo): se lanza si el servidor manda un rol que esta versión no conoce; `llamarApi` la traduce a un mensaje en español.
- **`data/remote/ErrorApi.kt`:** `sealed class ErrorApi : Exception` con `SinConexion`, `NoAutorizado` y `Servidor`. Los ViewModels los distinguen (por ejemplo `NoAutorizado` = sesión expirada) sin inspeccionar textos.

### Almacenamiento local vs externo

| Dato | Dónde vive | Por qué |
|---|---|---|
| Solicitudes (lista del gestor y la recién enviada) | **Room** (`AppDatabase`, `RegistroDao`): copia local | Caché para mostrar la lista al instante y sin conexión. La fuente de verdad es el servidor y la copia se **vacía al iniciar y al cerrar sesión** (`AuthRepository`), para que un colaborador no vea lo que descargó antes el gestor en el mismo dispositivo |
| Fotos del formulario | **Archivos locales** en `filesDir/imagenes` (`utils/ImagenStorage.kt`); la ruta se guarda en la copia Room | `filesDir` y no la caché, porque el sistema puede vaciar la caché. Las fotos de la galería se copian: su permiso de lectura es temporal |
| Token JWT y usuario | **Solo en memoria** (`Sesion`) | A propósito: al cerrar la app hay que volver a ingresar, más seguro en un dispositivo compartido |
| Usuarios, solicitudes, contenido y cuentas | **MySQL en los microservicios**: fuente de verdad, una base por servicio (`bd_auth`, `bd_vinculacion`, `bd_contenidos`) | Los datos de terceros y las cuentas no deben quedar solo en el teléfono ni ser editables fuera del control del servidor |

## 9. Recursos nativos y permisos

| Recurso | Uso | Permiso |
|---|---|---|
| Cámara | Foto de perfil del registro (`TakePicture`) | `CAMERA`, en tiempo de ejecución |
| Galería | Elegir una foto existente (`GetContent`) | Ninguno |
| Internet | Microservicios, APIs externas e imágenes (Coil) | `INTERNET` |
| Red local | Conectarse al backend del PC (Android 17+) | `ACCESS_LOCAL_NETWORK`, en tiempo de ejecución |
| Biometría | Proteger el acceso a Registros | Bloqueo configurado en el dispositivo |
| Notificaciones | Avisar que el registro se guardó | `POST_NOTIFICATIONS` (Android 13+), al abrir el formulario |

- El tráfico HTTP sin cifrar se permite **solo** hacia `10.0.2.2` y `localhost` (`network_security_config.xml`); las APIs externas usan HTTPS.
- Si se deniega cualquier permiso, la función afectada muestra un aviso y el resto de la app sigue funcionando.

## 10. Trabajo colaborativo

- **Tablero Trello:** <https://trello.com/b/K9yI3OXp/albalab-app-movil>
- **Repositorio de la app:** <https://github.com/braliaga/AlbaLab> · **Repositorio del backend:** <https://github.com/braliaga/AlbaLab-backend>
- **Ramas y PR:** se trabaja una rama por funcionalidad (`feat/biometria`, `feat/rotacion`, `a/fase2-marca-ui`, `a/integracion-backend`, `a/roles-y-cuentas`, entre otras) y se integra a `main` con Pull Request. Los PR integrados se ven con `git log --merges --oneline`. El backend sigue el mismo flujo (`a/microservicios`, `a/roles-y-cuentas`).
- **Commits por persona:** `git shortlog -sne --all`. El archivo [`.mailmap`](.mailmap) unifica las identidades de Paulo Catalán que aparecían con distinto nombre pero el mismo correo.

## Nota sobre los datos

Todos los datos de la app, del backend y de los tests son **ficticios** o anonimizados. Las imágenes remotas provienen de un servicio público de fotos de ejemplo sin relación con la organización ni con personas reales.
