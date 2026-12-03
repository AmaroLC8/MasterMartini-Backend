# Master Martini – Backend

Backend de la app Android **Master Martini**, formado por 3 microservicios Spring Boot independientes
y un **API Gateway** que es la única puerta de entrada.
Cada microservicio tiene su propia base de datos MySQL, que se crea sola al iniciar (`createDatabaseIfNotExist=true`).

| Módulo          | Puerto | Base de datos   | Qué hace |
|-----------------|--------|-----------------|----------|
| `gateway`       | 8088   | —               | Recibe todas las peticiones, valida el token JWT y las reenvía al microservicio que corresponde |
| `usuarios`      | 9091   | `usuarios`      | Registro, login (entrega el token), recuperación de contraseña, perfiles, roles y Plan Pro |
| `cursos`        | 9092   | `cursos`        | Catálogo de capacitaciones, recetas y productos |
| `interacciones` | 9093   | `interacciones` | Inscripciones a cursos, progreso por lección, preguntas al instructor y solicitudes de cotización |

## Arquitectura: gateway + JWT

```
App Android / Postman
        │  Authorization: Bearer <token>
        ▼
  gateway :8088  ── valida el token y agrega X-Usuario-Id / X-Usuario-Rol
        │
        ├── /api/cursos/*/preguntas                         → interacciones :9093
        ├── /api/usuarios/**                                → usuarios      :9091
        ├── /api/cursos/**, /api/recetas/**, /api/productos/** → cursos     :9092
        └── /api/inscripciones/**, /api/preguntas/**,
            /api/solicitudes/**                             → interacciones :9093
```

1. La app inicia sesión (`POST /api/usuarios/login`) o se registra (`POST /api/usuarios/registro`):
   `usuarios` responde los datos del usuario más el campo **`token`** (JWT firmado con HS256, dura 8 horas,
   `subject` = id del usuario, claim `rol`).
2. En cada petición protegida la app manda `Authorization: Bearer <token>`.
3. El gateway (`security/AutenticacionFilter`):
   - **Siempre borra** los headers `X-Usuario-Id` y `X-Usuario-Rol` que mande el cliente, así nadie puede hacerse pasar por otro.
   - Deja pasar sin token las rutas públicas: `POST /api/usuarios/registro`, `/login`, `/recuperar` y `/restablecer`,
     y cualquier `GET` de `/api/cursos/**`, `/api/recetas/**` y `/api/productos/**` (incluye `GET /api/cursos/{id}/preguntas`).
   - **Autenticación opcional en las rutas públicas:** si una ruta pública trae `Authorization: Bearer <token>` válido,
     el gateway también agrega `X-Usuario-Id` y `X-Usuario-Rol` (así `cursos` sabe si quien pide una receta tiene Plan Pro).
     Si no trae token o el token es inválido/alterado/vencido, sigue como anónimo: **en las rutas públicas nunca responde 401**.
   - En el resto valida la firma y el vencimiento del token y agrega `X-Usuario-Id` (id del usuario) y `X-Usuario-Rol`.
4. Los microservicios no cambiaron: siguen leyendo `X-Usuario-Id` y revisando los permisos como antes.
   Las llamadas internas entre ellos (`RestClient`) van directo, sin pasar por el gateway.

Errores del gateway (mismo formato JSON que los microservicios):

| Caso | Respuesta |
|------|-----------|
| Token ausente, inválido, alterado o vencido | `401 {"mensaje": "Sesión inválida o expirada, vuelve a iniciar sesión", "estado": 401}` |
| Microservicio apagado | `503 {"mensaje": "El servicio de cursos no está disponible", "estado": 503}` |
| Ruta que no existe | `404 {"mensaje": "Ruta no encontrada", "estado": 404}` |

Los errores propios de cada microservicio (por ejemplo `403` por falta de permiso) llegan a la app sin cambios.

En Docker solo es necesario exponer el gateway (8088) hacia fuera; en desarrollo los puertos 9091 a 9093 siguen abiertos,
así que se pueden llamar directo (sin token, pasando `X-Usuario-Id` a mano) para depurar.

App Android: https://github.com/AmaroLC8/MasterMartini

> **Nota:** el historial completo del desarrollo del backend está en el repositorio de la app,
> en la carpeta `backend/`, hasta el commit `a608401`. Este repositorio es la versión separada en microservicios.

## Requisitos

- Java 17 o superior.
- MySQL 8 o XAMPP (MariaDB) corriendo en `localhost:3306`.
- No hace falta instalar Maven: cada microservicio trae su Maven Wrapper (`mvnw` / `mvnw.cmd`).

## Configurar la contraseña de MySQL

El usuario y la contraseña se leen de variables de entorno:

| Variable      | Valor por defecto | Uso |
|---------------|-------------------|-----|
| `DB_USER`     | `root`            | Usuario de MySQL |
| `DB_PASSWORD` | *(vacío)*         | Contraseña de MySQL |

- **XAMPP:** no hay que configurar nada (root sin contraseña).
- **MySQL con contraseña:** en IntelliJ, `Run → Edit Configurations…`, elegir la aplicación y en
  **Environment variables** poner `DB_PASSWORD=tuClave`. Hay que hacerlo en las 3 aplicaciones.
- Desde la terminal (PowerShell): `$env:DB_PASSWORD="tuClave"` antes de ejecutar `mvnw`.

Así nadie sube su contraseña al repositorio.

## Configurar la clave JWT (`JWT_SECRET`)

`usuarios` firma los tokens y `gateway` los valida, así que **los dos necesitan la variable `JWT_SECRET`
con el mismo valor** (mínimo 32 caracteres). No tiene valor por defecto: si falta o es más corta,
el módulo no arranca y muestra en consola
`Falta la variable de entorno JWT_SECRET o tiene menos de 32 caracteres...`.

En IntelliJ: `Run → Edit Configurations…`, elegir `UsuariosApplication` y en **Environment variables** agregar
(separado por `;` si ya está `DB_PASSWORD`):

```
JWT_SECRET=una-clave-larga-de-al-menos-32-caracteres-123
```

Repetir lo mismo, con el **mismo valor**, en `GatewayApplication`. `cursos` e `interacciones` no la necesitan.
Desde PowerShell: `$env:JWT_SECRET="una-clave-larga-de-al-menos-32-caracteres-123"` antes de ejecutar `mvnw`.

Los tests no necesitan la variable: usan una clave de prueba (`usuarios/src/test/resources/application.properties`
y `GatewayApplicationTests`).

## Ejecutar

Cada módulo se ejecuta por separado. Para usar la app completa, levantarlos en este orden:

1. `usuarios` (9091)
2. `cursos` (9092)
3. `interacciones` (9093)
4. `gateway` (8088)

**Con IntelliJ:** abrir la carpeta del módulo y ejecutar la clase `UsuariosApplication`, `CursosApplication`,
`InteraccionesApplication` o `GatewayApplication`.

**Con la terminal:**

```bash
cd usuarios
./mvnw spring-boot:run        # Linux / macOS / Git Bash
mvnw.cmd spring-boot:run      # Windows (cmd o PowerShell)
```

Lo mismo dentro de `cursos`, `interacciones` y `gateway`.

Las direcciones de los microservicios que usa el gateway se configuran en `gateway/src/main/resources/application.properties`
(por defecto `localhost`; se cambian con `USUARIOS_URL`, `CURSOS_URL` e `INTERACCIONES_URL`).

## Ejecutar con Docker (recomendado para todo el equipo)

No hace falta configurar variables en IntelliJ ni VS Code, ni levantar MySQL aparte. Solo necesitas **Docker Desktop** abierto:

1. Clonar el repositorio y entrar a la carpeta:
   ```bash
   git clone https://github.com/AmaroLC8/MasterMartini-Backend.git
   cd MasterMartini-Backend
   ```
2. Crear tu archivo `.env` a partir de la plantilla (solo la primera vez):
   ```bash
   cp .env.example .env
   ```
   *(En PowerShell también funciona `copy .env.example .env`. Puedes editar `DB_PASSWORD` y `JWT_SECRET` si quieres; `JWT_SECRET` debe tener al menos 32 caracteres).*
3. Levantar MySQL + los 3 microservicios + el gateway con un solo comando:
   ```bash
   docker compose up -d --build
   ```
4. Verificar que los 5 contenedores estén en estado `Up` (`mysql` en `healthy`):
   ```bash
   docker compose ps
   ```

Comandos útiles:
- Ver logs en vivo: `docker compose logs -f gateway usuarios`
- Detener todo (conserva la base de datos): `docker compose down`
- Reconstruir tras bajar cambios nuevos (`git pull`): `docker compose up -d --build`

> **Nota:** El contenedor de MySQL se expone en el puerto **`3307`** del host para no chocar si ya tienes XAMPP/MySQL local en `3306`. Dentro de Docker, los microservicios se conectan a `mysql:3306`.

## Despliegue en AWS EC2

El backend corre en **1 instancia EC2 (Ubuntu)** usando el mismo `docker-compose.yml`:

- **Security Group de AWS:** puertos abiertos `22` (SSH) y **`8088`** (Gateway HTTP). Los puertos `9091`, `9092`, `9093` y `3306` no se exponen al público.
- **URL para la app Android:** `http://<IP_PUBLICA_EC2>:8088` (en el emulador local usar `http://10.0.2.2:8088`).
- **Actualizar el servidor tras un merge a `main`:**
  ```bash
  cd ~/MasterMartini-Backend
  git pull
  sudo docker compose up -d --build
  ```

## Probar con Postman (a través del gateway)

Todas las pruebas se hacen contra **`http://localhost:8088`** (o `http://<IP_PUBLICA_EC2>:8088` en AWS):

1. `POST http://localhost:8088/api/usuarios/login` con body JSON
   `{"usuario": "admin@example.com", "password": "Demo1234"}` → copiar el valor de `"token"` de la respuesta.
2. En la petición protegida, pestaña **Authorization** → Type **Bearer Token** → pegar el token.
   (Postman manda el header `Authorization: Bearer <token>`.)
3. Ejemplo: `DELETE http://localhost:8088/api/cursos/6` con el token del admin → `204`;
   con el token de `cliente@example.com` → `403`; sin token → `401`.

No hace falta poner `X-Usuario-Id`: el gateway lo agrega a partir del token (y borra el que venga del cliente).

## Endpoints de `usuarios` (puerto 9091)

Ruta base: `http://localhost:8088/api/usuarios` (por el gateway; directo: `http://localhost:9091/api/usuarios`)

Los endpoints protegidos necesitan el token (`Authorization: Bearer <token>`); el gateway lo transforma en el
header **`X-Usuario-Id`** que lee el microservicio. Sin token: `401` (gateway); sin permiso: `403`.

| Método | Ruta                 | Permiso | Respuesta OK |
|--------|----------------------|---------|--------------|
| POST   | `/registro`          | Público (queda como CLIENTE). Exige `"aceptaPrivacidad": true`. Devuelve el usuario + `token` (la app queda con la sesión iniciada) | 201 |
| POST   | `/login`             | Público (correo o RUT + contraseña). Devuelve el usuario + `token` | 200 |
| POST   | `/recuperar`         | Público | 200 |
| POST   | `/restablecer`       | Público | 200 |
| GET    | `/{id}`              | El propio usuario, VENTAS o ADMINISTRADOR | 200 |
| PUT    | `/{id}`              | El propio usuario o ADMINISTRADOR | 200 |
| PUT    | `/{id}/encuesta`     | El propio usuario (`403` si no) | 200 |
| GET    | `/` (opcional `?rol=CLIENTE`) | VENTAS o ADMINISTRADOR | 200 |
| GET    | `/indicadores`       | VENTAS o ADMINISTRADOR (`403` el resto) | 200 |
| PUT    | `/{id}/plan-pro`     | VENTAS o ADMINISTRADOR | 200 |
| PUT    | `/{id}/rol`          | ADMINISTRADOR (no puede cambiar su propio rol) | 200 |
| DELETE | `/yo`                | El propio usuario (con token). Un ADMINISTRADOR no puede (`400`) | 204 |
| DELETE | `/{id}`              | ADMINISTRADOR (no puede eliminar su propia cuenta) | 204 |

Detalles:
- Campos del usuario en respuestas (`UsuarioResponse`, `SesionResponse` y listado `GET /api/usuarios`): `id`, `nombre`, `nombreNegocio`, `rut`, `correo`, `telefono`, `rubro`, `personasNegocio`, `rol`, `planPro`, `planProHasta`, `planProActivadoPor`, `planProMotivo`, `encuestaIntereses`, `encuestaNivel`, `encuestaUbicacion` y `privacidadAceptadaEn` (más `token` en registro/login).
- `nombreNegocio` es obligatorio al registrarse y al editar perfil (2 a 80 caracteres); los usuarios previos en BD quedan con `nombreNegocio` en `null`.
- `PUT /api/usuarios/{id}/encuesta` recibe `{"intereses": [...], "nivel": "...", "ubicacion": "..."}` (`encuestaIntereses` se guarda en `usuario_encuesta_intereses`; `encuestaNivel` y `encuestaUbicacion` son opcionales/nullable).
- **Plan Pro con vencimiento:** `planPro` es `true` mientras el plan esté vigente (hoy en Chile, `America/Santiago`, no pasa de `planProHasta`; el último día cuenta). `planProHasta` es el último día del plan (`"2027-03-02"` o `null`), `planProActivadoPor` el nombre de quien lo activó y `planProMotivo` es `COMPRAS` (incluido por compras de insumos) o `PAGO` (pagado $9.990 al mes). `cursos` e `interacciones` siguen leyendo solo `planPro`.
- `PUT /api/usuarios/{id}/plan-pro` recibe `{"activo": true, "meses": 3, "motivo": "COMPRAS"}` para activar o `{"activo": false}` para quitar:
  - Activar: `meses` debe ser `1`, `3` o `12` (otro valor o sin `meses` → `400`). Si el plan sigue vigente se extiende desde `planProHasta`; si no, desde hoy. Si no viene `motivo`, queda `COMPRAS`. `planProActivadoPor` queda con el nombre del usuario VENTAS/ADMINISTRADOR que lo activa.
  - Quitar: `planProHasta`, `planProMotivo` y `planProActivadoPor` quedan en `null` y `planPro` en `false` desde ya.
  - Al iniciar, los usuarios con la columna antigua `plan_pro = true` y sin `planProHasta` quedan con 1 mes desde hoy, motivo `COMPRAS` y activado por `"Sistema"` (idempotente).
- **Consentimiento de privacidad:** `POST /registro` debe traer `"aceptaPrivacidad": true`; si no viene o es `false` responde
  `400 "Debes aceptar la política de privacidad para crear tu cuenta"`. Al registrar se guardan `privacidadAceptadaEn`
  (fecha y hora de Chile, ej. `"2026-12-02T10:15:30"`) y `versionPrivacidad` (`"1.0"`, solo en la BD). Las cuentas antiguas
  quedan con `privacidadAceptadaEn` en `null`; las 4 cuentas de prueba se marcan como aceptadas al iniciar (idempotente).
- **Eliminar mi cuenta:** `DELETE /api/usuarios/yo` elimina la cuenta del usuario del token y responde `204`. Antes de
  borrarla, `usuarios` le pide a `interacciones` que borre sus inscripciones (con el avance), preguntas y solicitudes de
  cotización (`DELETE /internal/usuarios/{id}`, ver "Endpoint interno"). Si `interacciones` no responde, la cuenta
  **no** se borra y la respuesta es `503 "No pudimos eliminar tu cuenta ahora, inténtalo más tarde"`, para no dejar datos
  personales huérfanos. `DELETE /api/usuarios/{id}` (administrador) limpia `interacciones` de la misma forma
  (`503 "No pudimos eliminar la cuenta ahora, inténtalo más tarde"`).
- `usuarios` encuentra a `interacciones` con `interacciones.url=${INTERACCIONES_URL:http://localhost:9093}`
  (en Docker, `INTERACCIONES_URL=http://interacciones:9093`).
- **Indicadores (`GET /api/usuarios/indicadores`)** para el panel de Admin y Ventas. Ejemplo:
  ```json
  {
    "totalClientes": 12,
    "clientesNuevos30Dias": 3,
    "clientesPorRubro": {"Chocolatería": 4, "Panadería": 8},
    "planesProActivos": 5,
    "planesProPorVencer": 1,
    "planesProPorMotivo": {"COMPRAS": 4, "PAGO": 1}
  }
  ```
  - `totalClientes`, `clientesNuevos30Dias` y `clientesPorRubro` cuentan solo usuarios con rol `CLIENTE`
    (rubros en orden alfabético).
  - `clientesNuevos30Dias` usa `fechaRegistro` (hora de Chile), que se guarda al registrarse; los usuarios antiguos y las
    cuentas de prueba quedan con `fechaRegistro` en `null` y no cuentan como nuevos.
  - `planesProActivos` cuenta todos los usuarios con Plan Pro vigente; `planesProPorVencer` los vigentes cuyo
    `planProHasta` cae en los próximos 7 días; `planesProPorMotivo` reparte los vigentes por motivo (siempre trae ambas claves).
- El correo se guarda y busca en minúsculas y sin espacios; el RUT sin puntos y con la `K` en mayúscula.
- `/recuperar` responde lo mismo exista o no el correo. El código (6 dígitos, dura 10 minutos)
  se muestra en la consola del servidor, porque no hay envío real de correos.
- `/restablecer` responde `400 "Código de recuperación inválido o vencido"` tanto si el código es malo
  o venció como si el correo no existe, para no revelar qué correos están registrados.

Todos los errores tienen el formato:

```json
{ "mensaje": "Usuario no encontrado", "estado": 404 }
```

Los errores de validación agregan `"campos"` con el mensaje de cada campo inválido.

## Endpoints de `cursos` (puerto 9092)

Ruta base: `http://localhost:8088/api/cursos` (por el gateway; directo: `http://localhost:9092/api/cursos`)

Cada curso trae sus módulos y lecciones (Curso → Módulos → Lecciones), con los mismos campos que el
modelo `Capacitacion` de la app: `id`, `titulo`, `descripcion`, `categoria`, `nivel`, `esGratis`,
`instructorId`, `instructor`, `duracionTotal`, `insumoPrincipal`, `videoResumenUrl`, `esVegano`,
`loQueLograras`, `incluye` y `modulos` (cada módulo: `titulo`, `lecciones`; cada lección:
`titulo`, `descripcion`, `duracion`, `videoUrl`), más `contenidoBloqueado`.

**Contenido de los cursos Plan Pro (`contenidoBloqueado`):**
- `GET /api/cursos` y `GET /api/cursos/{id}` siguen siendo públicos; si llega un token válido, el gateway agrega
  `X-Usuario-Id` y `cursos` consulta a `usuarios` (una sola vez por petición) si quien pide tiene acceso:
  Plan Pro **vigente** (`planPro` ya viene en `false` si venció) o rol `ADMINISTRADOR` o `INSTRUCTOR`. Sin token = sin acceso.
- Si el curso no es gratis y no hay acceso, llega con `contenidoBloqueado: true` y `videoUrl: null` en todas las lecciones
  excepto la primera lección del primer módulo (muestra gratis). Se mantienen títulos, descripciones, duraciones
  y `videoResumenUrl` (avance comercial).
- En los cursos gratis, o con acceso, `contenidoBloqueado` es `false` y todo llega con video.

| Método | Ruta    | Permiso | Respuesta OK |
|--------|---------|---------|--------------|
| GET    | `/` (opcionales y combinables: `?categoria=Panadería&gratis=true`) | Público | 200 |
| GET    | `/{id}` | Público (404 si no existe) | 200 |
| POST   | `/`     | INSTRUCTOR o ADMINISTRADOR (el curso queda con `instructorId` = id de quien lo crea) | 201 |
| PUT    | `/{id}` | El INSTRUCTOR dueño del curso o un ADMINISTRADOR | 200 |
| DELETE | `/{id}` | ADMINISTRADOR | 204 |

POST, PUT y DELETE necesitan el token (el gateway agrega **`X-Usuario-Id`**; sin token: `401`).

Validaciones al crear o editar: `titulo`, `descripcion`, `instructor`, `duracionTotal` e `insumoPrincipal`
son obligatorios; `categoria` debe ser `Chocolatería`, `Pastelería`, `Panadería`, `Heladería` o `Decoración`;
`nivel` debe ser `Básico`, `Intermedio` o `Avanzado`; debe haber al menos 1 módulo y cada módulo al menos
1 lección (con `titulo`, `descripcion` y `duracion`).

### Comunicación con el microservicio `usuarios`

`cursos` no guarda usuarios. Para saber si alguien puede crear, editar o borrar un curso, le pregunta su rol
al microservicio `usuarios` (`GET /api/usuarios/{id}`), usando la clase `client/UsuariosClient`.
Por eso, **para crear, editar o borrar cursos el microservicio `usuarios` tiene que estar encendido**:

- Si `usuarios` está apagado → `503 {"mensaje": "El servicio de usuarios no está disponible", "estado": 503}`.
- Si el usuario del header no existe → `403 "No tienes permiso para realizar esta acción"`.
- Listar y ver el detalle de cursos funcionan aunque `usuarios` esté apagado.

La dirección de `usuarios` se configura en `cursos/src/main/resources/application.properties`:

```properties
usuarios.url=${USUARIOS_URL:http://localhost:9091}
```

Por defecto es `http://localhost:9091`. Si `usuarios` corre en otra dirección, se define la variable de
entorno `USUARIOS_URL` (igual que `DB_PASSWORD`, en IntelliJ o en la terminal).

### Cursos iniciales

Al iniciar por primera vez se cargan los 6 cursos de la app (3 básicos gratis y 3 del Plan Pro), todos a nombre
del instructor `instructor@example.com` (`instructorId` = 2). Cada curso incluye un `videoResumenUrl` de Cloudinary
(y en bases existentes con `videoResumenUrl` en `null` o vacío, `DataSeeder` los completa al arrancar sin pisar ediciones
posteriores). Se guardan en la tabla nueva `capacitaciones` (junto con `modulos`, `lecciones`, `capacitacion_logros`
y `capacitacion_incluye`); la tabla antigua `cursos` ya no se usa y se puede borrar.

### Recetas y productos

El mismo microservicio `cursos` (puerto 9092, base `cursos`) entrega las recetas y los productos del catálogo,
que antes estaban fijos en la app.

| Método | Ruta | Permiso | Respuesta OK |
|--------|------|---------|--------------|
| GET    | `/api/recetas`        | Público (las del Plan Pro llegan bloqueadas sin acceso) | 200 |
| GET    | `/api/recetas/{id}`   | Público (404 `"Receta no encontrada"`; bloqueada sin acceso) | 200 |
| POST   | `/api/recetas`        | ADMINISTRADOR | 201 |
| PUT    | `/api/recetas/{id}`   | ADMINISTRADOR | 200 |
| DELETE | `/api/recetas/{id}`   | ADMINISTRADOR | 204 |
| GET    | `/api/productos`      | Público | 200 |
| GET    | `/api/productos/{id}` | Público (404 `"Producto no encontrado"`) | 200 |
| POST   | `/api/productos`      | ADMINISTRADOR | 201 |
| PUT    | `/api/productos/{id}` | ADMINISTRADOR | 200 |
| DELETE | `/api/productos/{id}` | ADMINISTRADOR | 204 |

POST, PUT y DELETE necesitan el token (el gateway agrega **`X-Usuario-Id`**) y el microservicio `usuarios` encendido
(mismo `UsuariosClient` que los cursos: `403` si no es administrador, `503` si `usuarios` está apagado).

Los campos son los mismos de los modelos de la app:
- **Receta** (`Curso.kt`): `id`, `titulo`, `insumo`, `chef`, `duracion`, `pasos`, `categoria`, `descripcion`,
  `ingredientes`, `rendimiento`, `dificultad`, `esVegano`, `videoUrl`, `imagenUrl`, más `soloPlanPro` y `bloqueada`
  (ver "Recetas exclusivas del Plan Pro").
- **Producto** (`Producto.kt`): `id`, `nombre`, `linea`, `descripcion`, `usos`, `esVegano`, `imagenUrl`.

Validaciones al crear o editar:
- Receta: todos los textos son obligatorios menos `videoUrl` e `imagenUrl`; `pasos` e `ingredientes` deben tener
  al menos 1 elemento; `categoria` debe ser `Chocolatería`, `Pastelería`, `Panadería`, `Heladería`, `Decoración`
  o `Cocina`; `dificultad` debe ser `Fácil`, `Media` o `Avanzada`.
- Producto: `nombre`, `linea` y `descripcion` son obligatorios; `usos` debe tener al menos 1 elemento; `linea` debe ser
  `Margarinas`, `Mantecas`, `Cremas vegetales`, `Chocolates y coberturas`, `Pastelería instantánea` o `Fritura`.

Al iniciar con las tablas vacías, la clase `config/CatalogoSeeder` carga las 10 recetas y los 18 productos que tenía
la app (mismos ids, textos y URL de Cloudinary). Se guardan en las tablas `recetas`, `receta_pasos`,
`receta_ingredientes`, `productos` y `producto_usos`.

### Recetas exclusivas del Plan Pro

- Cada receta tiene `soloPlanPro` (`true` = exclusiva del Plan Pro). En la base es una columna nullable para que
  `ddl-auto=update` la agregue sin romper bases existentes (incluida la de AWS); en el JSON siempre llega como
  `true`/`false` (`null` = `false`).
- Al crear (`POST`) se puede mandar `"soloPlanPro": true`; si no viene, queda en `false`. Al editar (`PUT`), si no
  viene, se mantiene el valor que tenía.
- Al iniciar, `CatalogoSeeder` completa las recetas que tienen `soloPlanPro` en `null`: quedan exclusivas las de id
  **1** (Curva de Templado en Chocolatería), **3** (Laminado de Masa de Hoja Artesanal) y **6** (Ganache y Relleno
  para Macarons), y el resto en `false`. Como solo toca las que están en `null`, se puede reiniciar sin problema y
  respeta los cambios que haga el administrador.
- `GET /api/recetas` y `GET /api/recetas/{id}` leen `X-Usuario-Id` **si viene** (el gateway lo agrega cuando la app
  manda el token). Tiene acceso quien tiene Plan Pro o es `ADMINISTRADOR` o `INSTRUCTOR` (se consulta a `usuarios`).
- Si la receta es exclusiva y quien pide no tiene acceso (anónimo, sin Plan Pro, o `usuarios` no responde), llega con
  `pasos` e `ingredientes` vacíos, `videoUrl` en `null` y **`bloqueada: true`**. En el resto de los casos `bloqueada: false`.

## Endpoints de `interacciones` (puerto 9093)

Ruta base: `http://localhost:8088/api` (por el gateway; directo: `http://localhost:9093/api`)

### Inscripciones y progreso

Todos necesitan el token (el gateway agrega **`X-Usuario-Id`**; sin token: `401`).

| Método | Ruta | Permiso | Respuesta OK |
|--------|------|---------|--------------|
| POST   | `/inscripciones` (body `{"cursoId": 4}`) | Cualquier usuario. Si el curso no es gratis, necesita Plan Pro | 201 |
| GET    | `/inscripciones/indicadores` | VENTAS o ADMINISTRADOR (`403` el resto) | 200 |
| GET    | `/inscripciones/usuario/{usuarioId}` | El mismo usuario o ADMINISTRADOR | 200 |
| PUT    | `/inscripciones/{id}/lecciones` (body `{"modulo": 0, "leccion": 2, "completada": true}`) | El dueño de la inscripción. En cursos no gratis, Plan Pro vigente (salvo la lección `0-0`) | 200 |
| DELETE | `/inscripciones/{id}` | El dueño o ADMINISTRADOR | 204 |

Respuesta: `{id, usuarioId, cursoId, cursoTitulo, fechaInscripcion, leccionesCompletadas}`.

- Al inscribirse: `404 "Curso no encontrado"`, `403 "Necesitas el Plan Pro para este curso"` o
  `409 "Ya estás inscrito en este curso"`.
- `leccionesCompletadas` guarda cada lección como `"modulo-leccion"` con posiciones desde 0
  (ej. `"0-2"` = tercera lección del primer módulo). `modulo` y `leccion` deben ser 0 o mayores.
- `cursoTitulo` se guarda al inscribirse, para mostrar "mis cursos" sin llamar a `cursos`.
- **Indicadores (`GET /api/inscripciones/indicadores`)** para el panel de Admin y Ventas. Ejemplo:
  ```json
  {
    "totalInscripciones": 9,
    "cursosCompletados": 2,
    "porCurso": [
      {"cursoId": 1, "titulo": "Chocolatería desde cero: templado y bombones", "inscritos": 5, "completados": 2},
      {"cursoId": 4, "titulo": "Hojaldre y croissants de vitrina", "inscritos": 4, "completados": 0}
    ],
    "preguntasSinResponder": 3
  }
  ```
  - Un curso está **completado** cuando la inscripción tiene marcadas todas sus lecciones (`"modulo-leccion"`).
    La cantidad de lecciones y el título se piden a `cursos` **una sola vez** (`GET /api/cursos`, el listado completo).
  - `porCurso` va del curso con más inscritos al con menos. `cursosCompletados` es la suma de `completados`.
  - Si `cursos` no responde, igual se devuelven los totales y `porCurso` con `"titulo": "Curso <id>"` y `completados` en `0`
    (sin las lecciones del curso no se puede saber si está completo).
- **Plan Pro vencido:** al marcar o desmarcar una lección de un curso que no es gratis, si el usuario no tiene Plan Pro
  vigente (y no es `ADMINISTRADOR` ni `INSTRUCTOR`) responde
  `403 "Tu Plan Pro venció. Renuévalo para continuar este curso; tu avance quedó guardado"`. La lección `"0-0"`
  (la muestra gratis) siempre se puede marcar. La inscripción y su avance **no se borran**: siguen apareciendo en
  `GET /inscripciones/usuario/{usuarioId}` y se puede continuar al renovar el plan.

### Preguntas al instructor

| Método | Ruta | Permiso | Respuesta OK |
|--------|------|---------|--------------|
| GET    | `/cursos/{cursoId}/preguntas` | Público (de la más nueva a la más antigua) | 200 |
| POST   | `/cursos/{cursoId}/preguntas` (body `{"texto": "..."}`, máx. 500) | Inscrito en ese curso | 201 |
| GET    | `/preguntas/pendientes` | INSTRUCTOR (solo las de sus cursos) o ADMINISTRADOR (todas). Primero las de autores Plan Pro | 200 |
| PUT    | `/preguntas/{id}/respuesta` (body `{"respuesta": "..."}`) | El INSTRUCTOR de ese curso o ADMINISTRADOR | 200 |
| DELETE | `/preguntas/{id}` | El autor o ADMINISTRADOR | 204 |

Respuesta: `{id, cursoId, cursoTitulo, usuarioId, autorNombre, texto, respuesta, respondidaPor, fechaPregunta, fechaRespuesta, autorPlanPro}`.
`respuesta`, `respondidaPor` y `fechaRespuesta` vienen en `null` mientras nadie responda.

**Respuesta prioritaria (Plan Pro):** al crear una pregunta se guarda en `autorPlanPro` si el autor tenía Plan Pro en
ese momento (las preguntas antiguas quedan en `false`). `GET /preguntas/pendientes` entrega primero las de autores
Plan Pro y después el resto; dentro de cada grupo, de la más antigua a la más nueva (para que ninguna quede esperando).
`GET /cursos/{cursoId}/preguntas` sigue de la más nueva a la más antigua, e incluye `autorPlanPro`.
Si alguien no inscrito pregunta: `403 "Debes inscribirte en el curso para hacer preguntas"`.

### Solicitudes de cotización

Todos necesitan el token (el gateway agrega **`X-Usuario-Id`**; sin token: `401`).

| Método | Ruta | Permiso | Respuesta OK |
|--------|------|---------|--------------|
| POST   | `/solicitudes` | Cualquier usuario | 201 |
| GET    | `/solicitudes/mias` | Cualquier usuario (solo las suyas, la más nueva primero) | 200 |
| GET    | `/solicitudes` (opcional `?estado=NUEVA`) | VENTAS o ADMINISTRADOR. Primero las `NUEVA` y después de la más nueva a la más antigua | 200 |
| PUT    | `/solicitudes/{id}/estado` (body `{"estado": "CONTACTADO"}`) | VENTAS o ADMINISTRADOR | 200 |
| GET    | `/solicitudes/indicadores` | VENTAS o ADMINISTRADOR (`403` el resto) | 200 |

Body de `POST`:

```json
{ "productoId": 1, "productoNombre": "Gran Master Hoja", "cantidad": "5 kg", "comuna": "Providencia", "comentario": "..." }
```

- `productoNombre`, `cantidad` y `comuna` son obligatorios; `productoId` y `comentario` (máx. 500) son opcionales.
- `clienteNombre`, `clienteCorreo` y `clienteTelefono` **no vienen en el body**: se piden a `usuarios` con el id del token.
- **Indicadores (`GET /api/solicitudes/indicadores`)** para el panel de Admin y Ventas. Ejemplo:
  ```json
  {
    "porEstado": {"NUEVA": 4, "CONTACTADO": 2, "CERRADA": 6},
    "ultimos30Dias": 5,
    "productosMasCotizados": [
      {"producto": "Gran Master Hoja", "cantidad": 3},
      {"producto": "Chocolate Ariba", "cantidad": 2}
    ]
  }
  ```
  - `porEstado` siempre trae los 3 estados (con `0` si no hay). `ultimos30Dias` cuenta por `fechaCreacion`.
  - `productosMasCotizados`: top 5 por cantidad de solicitudes, agrupando por `productoNombre` (empate: orden alfabético).
- Toda solicitud parte en `NUEVA`. `estado` puede ser `NUEVA`, `CONTACTADO` o `CERRADA`.
- Al cambiar el estado se guardan `atendidaPor` (nombre del vendedor) y `fechaActualizacion`.
- Errores: `403 "No tienes permiso para realizar esta acción"` (listar o cambiar estado sin ser VENTAS/ADMINISTRADOR),
  `404 "Solicitud no encontrada"`, `400` con `"campos"` si el body no es válido, y `400` si `?estado=` no es un estado válido.

Respuesta: `{id, usuarioId, clienteNombre, clienteCorreo, clienteTelefono, productoId, productoNombre, cantidad, comuna,
comentario, estado, fechaCreacion, fechaActualizacion, atendidaPor}` (`atendidaPor` en `null` mientras nadie la atienda).

### Comunicación con `usuarios` y `cursos`

`interacciones` no guarda usuarios ni cursos: los consulta por HTTP con `client/UsuariosClient`
(nombre, rol y Plan Pro) y `client/CursosClient` (título, si es gratis e instructor del curso).
Por eso, **para inscribirse, preguntar o responder tienen que estar encendidos `usuarios` y `cursos`**
(y `usuarios` para cualquier acción de solicitudes salvo `GET /solicitudes/mias`).
Si alguno está apagado, la respuesta es `503` con `"El servicio de usuarios no está disponible"` o
`"El servicio de cursos no está disponible"`. Ver las preguntas de un curso funciona aunque estén apagados.

Las direcciones se configuran en `interacciones/src/main/resources/application.properties`:

```properties
usuarios.url=${USUARIOS_URL:http://localhost:9091}
cursos.url=${CURSOS_URL:http://localhost:9092}
```

### Endpoint interno: borrar los datos de un usuario

| Método | Ruta | Quién lo llama | Respuesta OK |
|--------|------|----------------|--------------|
| DELETE | `/internal/usuarios/{usuarioId}` | Solo `usuarios`, al eliminar una cuenta | 204 |

Borra todas las inscripciones (con su avance), preguntas y solicitudes de cotización del usuario; si no tiene nada,
igual responde `204`. **No pasa por el gateway**: `usuarios` lo llama directo a `interacciones` (puerto 9093) y el gateway
no tiene ruta para `/internal/**`, así que por el `8088` responde `404`. Así nadie desde la app o internet puede borrar
los datos de otra persona. En Docker solo el gateway publica su puerto, por lo que `interacciones` no es accesible desde afuera.
Este endpoint no pide `X-Usuario-Id` porque confía en que solo lo llama otro microservicio de la red interna.

### Datos de prueba

Al iniciar con las tablas vacías se cargan: el cliente Carlos Mendoza (`usuarioId` 1) inscrito en el curso 1
con las lecciones `"0-0"` y `"0-1"` completadas, y 2 preguntas suyas en ese curso (una ya respondida por la
Chef Elena Quiroga y otra pendiente), y 2 solicitudes de cotización suyas (una `NUEVA` de Bravo Crem y otra
`CONTACTADO` de Gran Master Hoja, atendida por Sofía Valdés). Se guardan en las tablas nuevas `inscripciones`,
`inscripcion_lecciones`, `preguntas` y `solicitudes`; la tabla antigua `interacciones` ya no se usa y se puede borrar.

### ¿Por qué los favoritos no están en el backend?

Los cursos favoritos se guardan **en el celular, con Room** (almacenamiento local), y no en este backend:
son una preferencia personal que no necesita compartirse con nadie, y así la lista funciona aunque no haya
internet. En cambio, las inscripciones, el progreso y las preguntas sí van al backend (almacenamiento externo):
el instructor tiene que ver y responder las preguntas, el administrador tiene que poder revisarlas, y el
progreso se mantiene aunque el usuario cambie de celular.

## Usuarios de prueba

Se crean automáticamente la primera vez que se inicia `usuarios` (si la tabla está vacía). Si las cuentas de prueba ya existían sin `nombreNegocio` (por ejemplo en una base existente), `DataSeeder` lo completa de forma idempotente sin pisar cambios previos.
Contraseña de todos: **`Demo1234`**
Las cuentas con Plan Pro "Sí" se crean con la columna antigua y al iniciar quedan con 1 mes desde hoy (motivo `COMPRAS`, activado por `"Sistema"`).

| Id | Nombre           | Negocio            | Correo                   | RUT        | Rol           | Plan Pro |
|----|------------------|--------------------|--------------------------|------------|---------------|----------|
| 1  | Carlos Mendoza   | Panadería El Trigo | cliente@example.com      | 11111111-1 | CLIENTE       | No |
| 2  | Chef Marco Rossi | Atelier Rossi      | instructor@example.com   | 22222222-2 | INSTRUCTOR    | Sí |
| 3  | Sofía Valdés     | Master Martini B2B | ventas@example.com       | 15482930-K | VENTAS        | Sí |
| 4  | Admin Sistema    | Master Martini Chile | admin@example.com      | 18765432-7 | ADMINISTRADOR | Sí |
