# GiftCraft API -Backend

API REST para la gestión de una tienda de regalos personalizados. El servicio administra **productos**, **usuarios** y **pedidos**, valida las variantes disponibles (color y talla), calcula subtotales, costo de envío y total, y centraliza el manejo de errores.
- Link del delploy: https://giftcraft-backend.onrender.com
---

## Tabla de contenido

- [Características](#características)
- [Stack tecnológico](#stack-tecnológico)
- [Requisitos](#requisitos)
- [Puesta en marcha](#puesta-en-marcha)
- [Configuración](#configuración)
- [API REST](#api-rest)
- [Autenticación (JWT)](#autenticación-jwt)
- [Documentación interactiva (Swagger)](#documentación-interactiva-swagger)
- [Ejemplos de uso](#ejemplos-de-uso)
- [Manejo de errores](#manejo-de-errores)
- [Reglas de negocio y validaciones](#reglas-de-negocio-y-validaciones)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Pruebas](#pruebas)
- [Estado actual y mejoras pendientes](#estado-actual-y-mejoras-pendientes)
- [Equipo de trabajo](#equipo-de-trabajo)
- [Aviso legal](#aviso-legal)

---

## Características

- CRUD de productos con categorías, colores, tallas, precio e imagen.
- CRUD de usuarios con normalización y unicidad de correo electrónico.
- Registro de usuarios (`/registro`) y login con correo y contraseña (`/login`) que emite un token JWT.
- Autenticación stateless con JWT (HS256) y autorización por roles `CLIENTE`/`ADMIN`.
- Gestión de pedidos con múltiples ítems y validación de variantes.
- Cálculo automático de subtotal, envío y total por pedido.
- Actualización de la dirección de envío y eliminación segura de pedidos.
- Documentación interactiva con OpenAPI/Swagger.
- Validaciones declarativas con **Bean Validation**.
- Respuestas de error consistentes mediante un `@RestControllerAdvice`.
- Persistencia con **Spring Data JPA / Hibernate** sobre **PostgreSQL**.

---

## Stack tecnológico

| Capa | Tecnología |
| --- | --- |
| Lenguaje | Java 25 |
| Framework | Spring Boot 4.2.0 |
| Web | Spring Web MVC |
| Persistencia | Spring Data JPA, Hibernate |
| Base de datos | PostgreSQL |
| Validación | Jakarta Bean Validation |
| Documentación | springdoc-openapi 3.2.1 (Swagger UI) |
| Build | Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| Pruebas | JUnit 5, Spring Boot Test |

---

## Requisitos

- **JDK 25** instalado (`JAVA_HOME` correctamente configurado).
- **PostgreSQL** accesible (por defecto se usa Supabase) y, en producción, las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`.
- No es necesario instalar Maven: el repositorio incluye el Maven Wrapper.
- Opcional: Docker para levantar la base de datos fácilmente.

---

## Puesta en marcha

### 1. Clonar el repositorio

```bash
git clone https://github.com/Maurux01/GiftCraft-Backend.git
cd GiftCraft-Backend
```

### 2. Preparar PostgreSQL

La aplicación toma la conexión de las variables `DB_URL`, `DB_USER` y `DB_PASSWORD`. Si no se definen, usa los valores por defecto de `application.properties` (Supabase).

Para desarrollo local puedes levantar PostgreSQL con Docker:

```bash
docker run --name giftcraft-db \
  -e POSTGRES_PASSWORD=postgres123 \
  -p 5432:5432 \
  -d postgres:16
```

y definir las variables:

```bash
export DB_URL="jdbc:postgresql://localhost:5432/postgres"
export DB_USER="postgres"
export DB_PASSWORD="postgres123"
```

> El esquema se crea/actualiza automáticamente porque `spring.jpa.hibernate.ddl-auto=update`.
> En producción define también `JWT_SECRETO` (mínimo 32 bytes) y `CORS_ORIGENES`.

### 3. Ejecutar la aplicación

**Windows (PowerShell):**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

La API quedará disponible en `http://localhost:8080`.

### 4. Generar y ejecutar el JAR

**Windows:**

```powershell
.\mvnw.cmd clean package
java -jar .\target\giftcraft-api-0.0.1-SNAPSHOT.jar
```

**Linux / macOS:**

```bash
./mvnw clean package
java -jar target/giftcraft-api-0.0.1-SNAPSHOT.jar
```

Para cambiar el puerto:

```bash
java -jar target/giftcraft-api-0.0.1-SNAPSHOT.jar --server.port=8081
```

---

## Configuración

Las propiedades se encuentran en `src/main/resources/application.properties`.

| Propiedad | Variable de entorno | Valor por defecto | Descripción |
| --- | --- | --- | --- |
| `spring.application.name` | — | `giftcraft-api` | Nombre de la aplicación. |
| `server.port` | `PORT` | `8080` | Puerto HTTP. |
| `spring.datasource.url` | `DB_URL` | Supabase configurado | URL de conexión a PostgreSQL. |
| `spring.datasource.username` | `DB_USER` | Usuario de Supabase | Usuario de la base de datos. |
| `spring.datasource.password` | `DB_PASSWORD` | Contraseña de Supabase | Contraseña de la base de datos. |
| `jwt.secreto` | `JWT_SECRETO` | Clave solo para desarrollo | Secreto HS256; mínimo 32 bytes. **En producción debe definirse siempre.** |
| `jwt.minutos` | `JWT_MINUTOS` | `60` | Vigencia del token en minutos. |
| `cors.origenes` | `CORS_ORIGENES` | GitHub Pages, Vercel y localhost | Orígenes permitidos, separados por coma. Se normalizan a `esquema://host[:puerto]`. Los orígenes publicados del frontend siempre se permiten. |
| `spring.jpa.hibernate.ddl-auto` | `SPRING_JPA_HIBERNATE_DDL_AUTO` | `update` | Actualiza el esquema al iniciar. |
| `spring.jpa.show-sql` | `SPRING_JPA_SHOW_SQL` | `true` | Muestra las sentencias SQL por consola. |
| `spring.jpa.open-in-view` | `SPRING_JPA_OPEN_IN_VIEW` | `false` | Mantiene la sesión JPA durante el renderizado. |

Los valores pueden sobrescribirse con variables de entorno, sin modificar el archivo:

**PowerShell:**

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/giftcraft"
$env:DB_USER = "giftcraft_user"
$env:DB_PASSWORD = "cambiar-password"
$env:JWT_SECRETO = "una-clave-aleatoria-de-al-menos-32-bytes"
$env:CORS_ORIGENES = "http://localhost:5173,https://maurux01.github.io"
$env:SPRING_JPA_HIBERNATE_DDL_AUTO = "validate"
```

**Bash:**

```bash
export DB_URL="jdbc:postgresql://localhost:5432/giftcraft"
export DB_USER="giftcraft_user"
export DB_PASSWORD="cambiar-password"
export JWT_SECRETO="una-clave-aleatoria-de-al-menos-32-bytes"
export CORS_ORIGENES="http://localhost:5173,https://maurux01.github.io"
export SPRING_JPA_HIBERNATE_DDL_AUTO="validate"
```

> **Recomendación de seguridad:** no versionar credenciales reales. Para producción, usar variables de entorno o un gestor de secretos, desactivar `show-sql` y reemplazar `ddl-auto=update` por migraciones (Flyway/Liquibase) con `validate`.

---

## API REST

Base URL: `http://localhost:8080`

### Productos

| Método | Endpoint | Descripción | Auth | Respuestas |
| --- | --- | --- | --- | --- |
| `GET` | `/api/productos` | Lista el catálogo sin incluir imágenes Base64; `imagen` e `imagenesPorColor` contienen rutas de imagen. | Público | `200 OK` |
| `GET` | `/api/productos/{id}` | Consulta los datos livianos de un producto. | Público | `200 OK`, `404 Not Found` |
| `GET` | `/api/productos/{id}/imagen?color=%23ff0000` | Entrega la imagen como archivo; omite `color` para la imagen principal. | Público | `200 OK`, `404 Not Found` |
| `POST` | `/api/productos` | Crea un producto. | `ADMIN` | `201 Created` + cabecera `Location` |
| `PUT` | `/api/productos/{id}` | Actualiza un producto. | `ADMIN` | `200 OK`, `404 Not Found` |
| `DELETE` | `/api/productos/{id}` | Elimina un producto. | `ADMIN` | `204 No Content`, `404 Not Found`, `409 Conflict` |

Las imágenes Base64 almacenadas en PostgreSQL se decodifican solo cuando el navegador solicita su ruta. Para cargar el catálogo y renderizarlo en un contenedor, incluye el recurso JavaScript público del backend en la página del frontend:

```html
<div data-giftcraft-catalogo></div>
<script defer src="https://giftcraft-backend.onrender.com/js/catalogo.js"></script>
```

El script consulta `/api/productos`, crea una tarjeta por producto, permite cambiar la imagen por color y carga las imágenes de forma diferida. Puedes estilizar las tarjetas desde el CSS del frontend usando las clases `giftcraft-producto` y `giftcraft-producto__*`. Si el backend tiene otro dominio, cambia la URL del `src`; el script obtiene automáticamente de ella la base de la API. Las rutas de imagen aceptan `image/png`, `image/jpeg`, `image/gif`, `image/webp` e `image/avif` guardados como Base64 o como URI `data:image/...;base64,...`.

### Pedidos

| Método | Endpoint | Descripción | Auth | Respuestas |
| --- | --- | --- | --- | --- |
| `GET` | `/api/pedidos` | Lista todos los pedidos. | `ADMIN` | `200 OK` |
| `GET` | `/api/pedidos/{id}` | Consulta un pedido por ID. | `ADMIN` | `200 OK`, `404 Not Found` |
| `POST` | `/api/pedidos` | Crea un pedido para el usuario autenticado. | `ADMIN` | `201 Created` + cabecera `Location` |
| `PUT` | `/api/pedidos/{id}/envio` | Actualiza ciudad y dirección de un pedido. | `ADMIN` | `200 OK`, `404 Not Found` |
| `DELETE` | `/api/pedidos/{id}` | Elimina un pedido y sus detalles. | `ADMIN` | `204 No Content`, `404 Not Found` |

### Usuarios

| Método | Endpoint | Descripción | Auth | Respuestas |
| --- | --- | --- | --- | --- |
| `GET` | `/api/usuarios` | Lista todos los usuarios. | `ADMIN` | `200 OK` |
| `GET` | `/api/usuarios/{id}` | Consulta un usuario por ID. | `ADMIN` | `200 OK`, `404 Not Found` |
| `POST` | `/api/usuarios` | Registra un usuario; solo los cuatro correos permitidos reciben `ADMIN`. | Público | `201 Created` + cabecera `Location` |
| `POST` | `/registro` | Alias de `POST /api/usuarios`. | Público | `201 Created` + cabecera `Location` |
| `POST` | `/login` | Valida correo y contraseña y devuelve un JWT. | Público | `200 OK`, `401 Unauthorized` |
| `POST` | `/api/usuarios/login` | Alias de `/login`. | Público | `200 OK`, `401 Unauthorized` |
| `PUT` | `/api/usuarios/{id}` | Actualiza un usuario. | `ADMIN` | `200 OK`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/api/usuarios/{id}` | Elimina un usuario sin pedidos registrados. | `ADMIN` | `204 No Content`, `404 Not Found`, `409 Conflict` |

Los repositorios extienden `JpaRepository`, por lo que ya incluyen las operaciones CRUD (`save`, `findById`, `findAll`, `delete`, `deleteById`, `existsById`, `count`) sobre PostgreSQL. Métodos adicionales: `findByCorreo`, `existsByCorreo`, `existsByCorreoAndIdNot`, `findByPedidoIdOrderById` y `existsByProductoId`.

---

## Autenticación (JWT)

### Iniciar sesión

`POST /login` (o `POST /api/usuarios/login`) recibe correo y contraseña:

```bash
curl -i -X POST https://giftcraft-backend.onrender.com/login \
  -H "Content-Type: application/json" \
  -d '{ "correo": "ana@example.com", "contrasena": "mi-clave-segura" }'
```

Respuesta `200 OK`:

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

El token es un JWT firmado con HS256 que contiene `sub` (id del usuario), `rol`, `iat` y `exp`. Dura `JWT_MINUTOS` minutos (60 por defecto) y no se guarda en el servidor: cada petición protegida debe enviarlo así:

```bash
curl -i https://giftcraft-backend.onrender.com/api/pedidos \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9..."
```

Si el token falta, está vencido o la firma no es válida, la API responde `401 Unauthorized`. Si el token es válido pero el rol no permite la operación, responde `403 Forbidden`.

### Roles

| Rol | Permisos |
| --- | --- |
| `CLIENTE` | Consultar el catálogo y sus imágenes (`GET /api/productos`, `GET /api/productos/{id}/imagen`). |
| `ADMIN` | Gestionar productos, pedidos y usuarios (crear, actualizar, eliminar y consultar). |

El rol se asigna al registrarse según el correo: solo `mauro@giftcraft.com`, `alexandra@giftcraft.com`, `leidy@giftcraft.com` y `nataliavillalobos@giftcraft.com` pueden registrarse con dominio `@giftcraft.com` y reciben el rol `ADMIN`. Los demás dominios (`@gmail.com`, `@hotmail.com`, etc.) reciben el rol `CLIENTE`; otros correos `@giftcraft.com` no están autorizados. El rol se recalcula al editar el correo para mantenerlo acorde con la lista permitida.

Si alguno de los cuatro correos permitidos ya existe como `CLIENTE`, promueve únicamente esas cuentas con:

```sql
UPDATE usuarios SET rol = 'ADMIN'
WHERE lower(correo) IN (
  'mauro@giftcraft.com', 'alexandra@giftcraft.com',
  'leidy@giftcraft.com', 'nataliavillalobos@giftcraft.com'
);
```

También puedes ejecutar el script incluido: [`sql/promover-admins-giftcraft.sql`](sql/promover-admins-giftcraft.sql). Después de cambiar el rol, el usuario debe iniciar sesión de nuevo para recibir un token con el rol actualizado.

### CORS

`CORS_ORIGENES` acepta uno o varios orígenes separados por coma. Solo se permite el origen (esquema, host y puerto), no la ruta; por ejemplo, para GitHub Pages se usa `https://maurux01.github.io`, no `https://maurux01.github.io/GiftCraft-frontend/`. La aplicación normaliza automáticamente valores con ruta o barra final.

Los orígenes publicados del frontend (`https://maurux01.github.io` y `https://giftcraft-drab.vercel.app`) se permiten siempre, incluso si `CORS_ORIGENES` está vacío o mal configurado. Para agregar más orígenes (por ejemplo, un dominio nuevo o un túnel de desarrollo), sepáralos con coma:

```text
CORS_ORIGENES=https://maurux01.github.io,https://giftcraft-drab.vercel.app,http://localhost:5173
```

> Si el navegador muestra `Invalid CORS request` o el frontend indica que no pudo hablar con la API, revisa que esta variable en Render no apunte a la URL del backend: debe contener los orígenes del frontend.

---

## Documentación interactiva (Swagger)

Con la aplicación en ejecución:

- Swagger UI: `http://localhost:8080/swagger-ui.html` (redirige a `/swagger-ui/index.html`).
- Especificación JSON: `http://localhost:8080/v3/api-docs`.
- Especificación YAML: `http://localhost:8080/v3/api-docs.yaml`.

Si al iniciar desde el IDE aparece `Whitelabel Error Page` en esas rutas, usa **Reload All Maven Projects** y reinicia la aplicación: el proceso estaba usando un classpath sin las dependencias nuevas.

---

## Ejemplos de uso

### Registrar un usuario

```bash
curl -i -X POST http://localhost:8080/registro \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Ana Pérez",
    "telefono": "3001234567",
    "correo": "ana@example.com",
    "contrasena": "mi-clave-segura"
  }'
```

Respuesta `201 Created` (el `Location` apunta a `/api/usuarios/{id}`):

```json
{
  "id": 1,
  "nombre": "Ana Pérez",
  "telefono": "3001234567",
  "correo": "ana@example.com",
  "rol": "CLIENTE"
}
```

### Iniciar sesión

```bash
curl -i -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{ "correo": "ana@example.com", "contrasena": "mi-clave-segura" }'
```

Respuesta `200 OK` con el token JWT:

```json
{ "token": "eyJhbGciOiJIUzI1NiJ9..." }
```

Si las credenciales no son válidas, devuelve `401 Unauthorized`. Consulta [Autenticación (JWT)](#autenticación-jwt) para usar el token.

### Crear un producto

Requiere un token de un usuario con rol `ADMIN`:

```bash
curl -i -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token-admin>" \
  -d '{
    "nombre": "Ramo de rosas",
    "categoria": "Plantas",
    "descripcion": "Ramo personalizado con rosas frescas",
    "precio": 85000,
    "colores": ["#ff0000", "#ffffff"],
    "tamanios": ["S", "M", "L"],
    "imagen": "https://ejemplo.com/imagenes/ramo-rosas.jpg"
  }'
```

Respuesta `201 Created`:

```json
{
  "id": 1,
  "nombre": "Ramo de rosas",
  "categoria": "plantas",
  "descripcion": "Ramo personalizado con rosas frescas",
  "precio": 85000,
  "colores": ["#ff0000", "#ffffff"],
  "tamanios": ["S", "M", "L"],
  "imagen": "https://ejemplo.com/imagenes/ramo-rosas.jpg"
}
```

### Crear un pedido

Requiere un token de `ADMIN` y que exista un producto con `id = 1` que soporte la variante solicitada. El pedido se crea para el usuario autenticado; no se envía `usuarioId`.

```bash
curl -i -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token-admin>" \
  -d '{
    "ciudadEnvio": "Bogotá",
    "direccionEnvio": "Calle 123 # 45-67",
    "detalles": [
      {
        "productoId": 1,
        "cantidad": 2,
        "color": "#ff0000",
        "tamanio": "M"
      }
    ]
  }'
```

Respuesta `201 Created`:

```json
{
  "id": 1,
  "usuarioId": 1,
  "ciudadEnvio": "Bogotá",
  "direccionEnvio": "Calle 123 # 45-67",
  "subtotal": 170000,
  "costoEnvio": 12000,
  "totalPedido": 182000,
  "detalles": [
    {
      "id": 1,
      "productoId": 1,
      "cantidad": 2,
      "color": "#ff0000",
      "tamanio": "M",
      "precioUnitario": 85000,
      "subtotal": 170000
    }
  ]
}
```

### Actualizar el envío de un pedido

```bash
curl -i -X PUT http://localhost:8080/api/pedidos/1/envio \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token-admin>" \
  -d '{
    "ciudadEnvio": "Medellín",
    "direccionEnvio": "Carrera 50 # 10-25"
  }'
```

---

## Manejo de errores

Todas las excepciones controladas se convierten en una respuesta JSON con este formato:

```json
{
  "mensaje": "Revisa los datos enviados.",
  "campos": {
    "nombre": "no debe estar vacío"
  }
}
```

| Código | Situación |
| --- | --- |
| `400 Bad Request` | JSON inválido, campos que no pasan validación o regla de pedido incumplida. |
| `401 Unauthorized` | Token ausente, inválido o expirado; credenciales de login incorrectas. |
| `403 Forbidden` | Token válido pero el rol no permite la operación. |
| `404 Not Found` | Producto, usuario o pedido no encontrado, o recurso ajeno consultado sin ser `ADMIN`. |
| `409 Conflict` | Correo duplicado, recurso asociado a otros registros o restricción de integridad. |

Los errores sin detalles por campo devuelven `"campos": {}`.

---

## Reglas de negocio y validaciones

### Productos

- `nombre`: obligatorio, máximo 50 caracteres.
- `categoria`: obligatoria; solo `Plantas` o `Animales` (sin distinción de mayúsculas). Se almacena en minúsculas.
- `descripcion`: obligatoria, máximo 100 caracteres.
- `precio`: obligatorio, positivo, entero de hasta 8 dígitos.
- `colores`: al menos uno; formato HEX de 6 dígitos (`#RRGGBB`). Se normalizan a minúsculas y se eliminan duplicados.
- `tamanios`: entre 1 y 3 valores; solo `S`, `M` o `L`. Se eliminan duplicados.
- `imagen`: obligatoria.
- No se puede eliminar un producto que aparece en algún detalle de pedido (`409 Conflict`).

### Usuarios

- `nombre`: obligatorio, máximo 50 caracteres.
- `telefono`: obligatorio, exactamente 10 dígitos.
- `correo`: obligatorio, formato de email válido, máximo 100 caracteres. Se normaliza a minúsculas y debe ser único.
- `contrasena`: obligatoria, entre 8 y 72 caracteres; se almacena con BCrypt.
- No se puede eliminar un usuario que tiene pedidos registrados (`409 Conflict`).
- `/login` valida correo y contraseña con BCrypt; si fallan, devuelve `401` sin revelar si el correo existe.
- El registro asigna `ADMIN` solo a los cuatro correos de la whitelist; los demás dominios reciben `CLIENTE` y otros correos `@giftcraft.com` no están autorizados. Las cuentas permitidas existentes pueden promoverse con `sql/promover-admins-giftcraft.sql`.

### Pedidos

- Requiere un usuario existente y al menos un detalle.
- `ciudadEnvio` y `direccionEnvio` son obligatorios.
- Cada detalle requiere un producto existente, `cantidad > 0`, color HEX válido y talla `S`, `M` o `L`.
- La variante solicitada debe estar disponible en el producto.
- No se pueden repetir líneas con la misma combinación producto/color/talla; se debe sumar la cantidad en una sola línea.
- El `precioUnitario` se captura del producto al crear el pedido, por lo que cambios posteriores de precio no afectan pedidos antiguos.
- El costo de envío es fijo: **12.000**.
- El total del pedido debe ser inferior a **100.000.000**.
- La actualización de envío no recalcula los totales; solo modifica ciudad y dirección.

---

## Estructura del proyecto

```text
src/
├── main/
│   ├── java/com/giftcraft/giftcraft_api/
│   │   ├── GiftcraftApiApplication.java   # Punto de entrada Spring Boot
│   │   ├── config/                        # Seguridad, CORS y OpenAPI
│   │   ├── controller/                    # Endpoints REST (productos, pedidos, usuarios)
│   │   ├── dto/                           # Records de request/response
│   │   ├── excepction/                    # Excepciones y @RestControllerAdvice
│   │   ├── model/                         # Entidades JPA
│   │   ├── repository/                    # Repositorios Spring Data
│   │   └── service/                       # Lógica de negocio
│   └── resources/
│       └── application.properties         # Configuración de la aplicación
└── test/
    └── java/com/giftcraft/giftcraft_api/
        └── GiftcraftApiApplicationTests.java
```

> El paquete `excepction` conserva su nombre original en el código, aunque la forma convencional sería `exception`.

---

## Pruebas

```bash
./mvnw clean test
```

En Windows:

```powershell
.\mvnw.cmd clean test
```

Actualmente existen:

- `CorsConfigTest`: verifica la normalización de orígenes y los métodos/headers permitidos.
- `UsuarioServiceTest`: verifica que el `ADMIN` accede a cualquier usuario y que un `CLIENTE` no accede a los ajenos.
- `GiftcraftApiApplicationTests.contextLoads`: prueba de carga del contexto; requiere la base de datos configurada.

---

## Estado actual y mejoras pendientes

Ya completado:

- [x] Exponer los endpoints REST de usuarios en `UsuarioController` (CRUD, `/registro` y `/login`).
- [x] Documentar la API con OpenAPI/Swagger (`http://localhost:8080/swagger-ui.html`).
- [x] Autenticación con JWT (HS256), contraseñas con BCrypt y autorización por roles `CLIENTE`/`ADMIN`.
- [x] CORS configurable mediante `CORS_ORIGENES`.
- [x] Coherencia de permisos: el `ADMIN` puede gestionar cualquier usuario y consultar todos los pedidos.

Pendiente:

- [ ] Eliminar el fallback del secreto JWT de desarrollo y las credenciales de ejemplo versionadas.
- [ ] Incorporar migraciones de esquema (Flyway/Liquibase) y evitar `ddl-auto=update` en producción.
- [ ] Agregar perfil de pruebas con base de datos en memoria o Testcontainers.
- [ ] Ampliar la cobertura de pruebas unitarias e integración (incluyendo JWT y autorización).
- [ ] Añadir refresh tokens/revocación y rate limiting en `/login`.
- [ ] Añadir paginación y filtros en los listados.
- [ ] Definir una licencia para el proyecto.

---

## Equipo de trabajo

**Power Rangers**

- Alexandra Vanessa Del Valle Aragón
- Leidy Johanna González García
- Mauro Felipe Infante Del Portillo
- Briyit Natalia Villalobos Rodríguez

## Aviso legal

NO ES UN PRODUCTO OFICIAL DE MINECRAFT. NO ESTÁ APROBADO NI ASOCIADO CON MOJANG O MICROSOFT

---

**Repositorio:** [GiftCraft-Backend](https://github.com/Maurux01/GiftCraft-Backend.git)  
**Licencia:** no especificada actualmente.
