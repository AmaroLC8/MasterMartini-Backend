# Master Martini – Backend

Backend de la app Android **Master Martini**, formado por 3 microservicios Spring Boot independientes.
Cada uno tiene su propia base de datos MySQL, que se crea sola al iniciar (`createDatabaseIfNotExist=true`).

| Microservicio   | Puerto | Base de datos   | Qué hace |
|-----------------|--------|-----------------|----------|
| `usuarios`      | 9091   | `usuarios`      | Registro, login, recuperación de contraseña, perfiles, roles y Plan Pro |
| `cursos`        | 9092   | `cursos`        | Catálogo de capacitaciones, recetas y productos |
| `interacciones` | 9093   | `interacciones` | Inscripciones a cursos, progreso por lección y preguntas al instructor |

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

## Ejecutar

Cada microservicio se ejecuta por separado (para usar la app completa, levantar los 3).

**Con IntelliJ:** abrir la carpeta del microservicio (`usuarios`, `cursos` o `interacciones`) y ejecutar
la clase `UsuariosApplication`, `CursosApplication` o `InteraccionesApplication`.

**Con la terminal:**

```bash
cd usuarios
./mvnw spring-boot:run        # Linux / macOS / Git Bash
mvnw.cmd spring-boot:run      # Windows (cmd o PowerShell)
```

Lo mismo dentro de `cursos` y `interacciones`.

## Endpoints de `usuarios` (puerto 9091)

Ruta base: `http://localhost:9091/api/usuarios`

Los endpoints protegidos necesitan el header **`X-Usuario-Id`** con el id del usuario que hace la petición.
Si falta o el usuario no tiene permiso, la respuesta es `403`.

| Método | Ruta                 | Permiso | Respuesta OK |
|--------|----------------------|---------|--------------|
| POST   | `/registro`          | Público (queda como CLIENTE) | 201 |
| POST   | `/login`             | Público (correo o RUT + contraseña) | 200 |
| POST   | `/recuperar`         | Público | 200 |
| POST   | `/restablecer`       | Público | 200 |
| GET    | `/{id}`              | El propio usuario, VENTAS o ADMINISTRADOR | 200 |
| PUT    | `/{id}`              | El propio usuario o ADMINISTRADOR | 200 |
| GET    | `/` (opcional `?rol=CLIENTE`) | VENTAS o ADMINISTRADOR | 200 |
| PUT    | `/{id}/plan-pro`     | VENTAS o ADMINISTRADOR | 200 |
| PUT    | `/{id}/rol`          | ADMINISTRADOR (no puede cambiar su propio rol) | 200 |
| DELETE | `/{id}`              | ADMINISTRADOR (no puede eliminar su propia cuenta) | 204 |

Detalles:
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

Ruta base: `http://localhost:9092/api/cursos`

Cada curso trae sus módulos y lecciones (Curso → Módulos → Lecciones), con los mismos campos que el
modelo `Capacitacion` de la app: `id`, `titulo`, `descripcion`, `categoria`, `nivel`, `esGratis`,
`instructorId`, `instructor`, `duracionTotal`, `insumoPrincipal`, `videoResumenUrl`, `esVegano`,
`loQueLograras`, `incluye` y `modulos` (cada módulo: `titulo`, `lecciones`; cada lección:
`titulo`, `descripcion`, `duracion`, `videoUrl`).

| Método | Ruta    | Permiso | Respuesta OK |
|--------|---------|---------|--------------|
| GET    | `/` (opcionales y combinables: `?categoria=Panadería&gratis=true`) | Público | 200 |
| GET    | `/{id}` | Público (404 si no existe) | 200 |
| POST   | `/`     | INSTRUCTOR o ADMINISTRADOR (el curso queda con `instructorId` = id de quien lo crea) | 201 |
| PUT    | `/{id}` | El INSTRUCTOR dueño del curso o un ADMINISTRADOR | 200 |
| DELETE | `/{id}` | ADMINISTRADOR | 204 |

POST, PUT y DELETE necesitan el header **`X-Usuario-Id`** (si falta: `403`).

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
del instructor `instructor@example.com` (`instructorId` = 2). Los videos (`videoResumenUrl` y `videoUrl`)
quedan en `null` hasta que se suban a AWS S3. Se guardan en la tabla nueva `capacitaciones` (junto con
`modulos`, `lecciones`, `capacitacion_logros` y `capacitacion_incluye`); la tabla antigua `cursos`
ya no se usa y se puede borrar.

### Recetas y productos

El mismo microservicio `cursos` (puerto 9092, base `cursos`) entrega las recetas y los productos del catálogo,
que antes estaban fijos en la app.

| Método | Ruta | Permiso | Respuesta OK |
|--------|------|---------|--------------|
| GET    | `/api/recetas`        | Público | 200 |
| GET    | `/api/recetas/{id}`   | Público (404 `"Receta no encontrada"`) | 200 |
| POST   | `/api/recetas`        | ADMINISTRADOR | 201 |
| PUT    | `/api/recetas/{id}`   | ADMINISTRADOR | 200 |
| DELETE | `/api/recetas/{id}`   | ADMINISTRADOR | 204 |
| GET    | `/api/productos`      | Público | 200 |
| GET    | `/api/productos/{id}` | Público (404 `"Producto no encontrado"`) | 200 |
| POST   | `/api/productos`      | ADMINISTRADOR | 201 |
| PUT    | `/api/productos/{id}` | ADMINISTRADOR | 200 |
| DELETE | `/api/productos/{id}` | ADMINISTRADOR | 204 |

POST, PUT y DELETE necesitan el header **`X-Usuario-Id`** y el microservicio `usuarios` encendido
(mismo `UsuariosClient` que los cursos: `403` si no es administrador, `503` si `usuarios` está apagado).

Los campos son los mismos de los modelos de la app:
- **Receta** (`Curso.kt`): `id`, `titulo`, `insumo`, `chef`, `duracion`, `pasos`, `categoria`, `descripcion`,
  `ingredientes`, `rendimiento`, `dificultad`, `esVegano`, `videoUrl`, `imagenUrl`.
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

## Endpoints de `interacciones` (puerto 9093)

Ruta base: `http://localhost:9093/api`

### Inscripciones y progreso

Todos necesitan el header **`X-Usuario-Id`** (si falta: `403`).

| Método | Ruta | Permiso | Respuesta OK |
|--------|------|---------|--------------|
| POST   | `/inscripciones` (body `{"cursoId": 4}`) | Cualquier usuario. Si el curso no es gratis, necesita Plan Pro | 201 |
| GET    | `/inscripciones/usuario/{usuarioId}` | El mismo usuario o ADMINISTRADOR | 200 |
| PUT    | `/inscripciones/{id}/lecciones` (body `{"modulo": 0, "leccion": 2, "completada": true}`) | El dueño de la inscripción | 200 |
| DELETE | `/inscripciones/{id}` | El dueño o ADMINISTRADOR | 204 |

Respuesta: `{id, usuarioId, cursoId, cursoTitulo, fechaInscripcion, leccionesCompletadas}`.

- Al inscribirse: `404 "Curso no encontrado"`, `403 "Necesitas el Plan Pro para este curso"` o
  `409 "Ya estás inscrito en este curso"`.
- `leccionesCompletadas` guarda cada lección como `"modulo-leccion"` con posiciones desde 0
  (ej. `"0-2"` = tercera lección del primer módulo). `modulo` y `leccion` deben ser 0 o mayores.
- `cursoTitulo` se guarda al inscribirse, para mostrar "mis cursos" sin llamar a `cursos`.

### Preguntas al instructor

| Método | Ruta | Permiso | Respuesta OK |
|--------|------|---------|--------------|
| GET    | `/cursos/{cursoId}/preguntas` | Público (de la más nueva a la más antigua) | 200 |
| POST   | `/cursos/{cursoId}/preguntas` (body `{"texto": "..."}`, máx. 500) | Inscrito en ese curso | 201 |
| GET    | `/preguntas/pendientes` | INSTRUCTOR (solo las de sus cursos) o ADMINISTRADOR (todas) | 200 |
| PUT    | `/preguntas/{id}/respuesta` (body `{"respuesta": "..."}`) | El INSTRUCTOR de ese curso o ADMINISTRADOR | 200 |
| DELETE | `/preguntas/{id}` | El autor o ADMINISTRADOR | 204 |

Respuesta: `{id, cursoId, cursoTitulo, usuarioId, autorNombre, texto, respuesta, respondidaPor, fechaPregunta, fechaRespuesta}`.
`respuesta`, `respondidaPor` y `fechaRespuesta` vienen en `null` mientras nadie responda.
Si alguien no inscrito pregunta: `403 "Debes inscribirte en el curso para hacer preguntas"`.

### Comunicación con `usuarios` y `cursos`

`interacciones` no guarda usuarios ni cursos: los consulta por HTTP con `client/UsuariosClient`
(nombre, rol y Plan Pro) y `client/CursosClient` (título, si es gratis e instructor del curso).
Por eso, **para inscribirse, preguntar o responder tienen que estar encendidos `usuarios` y `cursos`**.
Si alguno está apagado, la respuesta es `503` con `"El servicio de usuarios no está disponible"` o
`"El servicio de cursos no está disponible"`. Ver las preguntas de un curso funciona aunque estén apagados.

Las direcciones se configuran en `interacciones/src/main/resources/application.properties`:

```properties
usuarios.url=${USUARIOS_URL:http://localhost:9091}
cursos.url=${CURSOS_URL:http://localhost:9092}
```

### Datos de prueba

Al iniciar con las tablas vacías se cargan: el cliente Carlos Mendoza (`usuarioId` 1) inscrito en el curso 1
con las lecciones `"0-0"` y `"0-1"` completadas, y 2 preguntas suyas en ese curso (una ya respondida por la
Chef Elena Quiroga y otra pendiente). Se guardan en las tablas nuevas `inscripciones`, `inscripcion_lecciones`
y `preguntas`; la tabla antigua `interacciones` ya no se usa y se puede borrar.

### ¿Por qué los favoritos no están en el backend?

Los cursos favoritos se guardan **en el celular, con Room** (almacenamiento local), y no en este backend:
son una preferencia personal que no necesita compartirse con nadie, y así la lista funciona aunque no haya
internet. En cambio, las inscripciones, el progreso y las preguntas sí van al backend (almacenamiento externo):
el instructor tiene que ver y responder las preguntas, el administrador tiene que poder revisarlas, y el
progreso se mantiene aunque el usuario cambie de celular.

## Usuarios de prueba

Se crean automáticamente la primera vez que se inicia `usuarios` (si la tabla está vacía).
Contraseña de todos: **`Demo1234`**

| Id | Nombre           | Correo                   | RUT        | Rol           | Plan Pro |
|----|------------------|--------------------------|------------|---------------|----------|
| 1  | Carlos Mendoza   | cliente@example.com      | 11111111-1 | CLIENTE       | No |
| 2  | Chef Marco Rossi | instructor@example.com   | 22222222-2 | INSTRUCTOR    | Sí |
| 3  | Sofía Valdés     | ventas@example.com       | 15482930-K | VENTAS        | Sí |
| 4  | Admin Sistema    | admin@example.com        | 18765432-7 | ADMINISTRADOR | Sí |
