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
- Registro de usuarios (`/registro`) y login simplificado por correo (`/login`).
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
- **PostgreSQL** accesible en `localhost:5433` con la base de datos `postgres`.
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

La configuración actual apunta a:

```text
jdbc:postgresql://localhost:5433/postgres
usuario: postgres
password: postgres123
```

Si tienes Docker disponible, puedes iniciar una instancia compatible con:

```bash
docker run --name giftcraft-db \
  -e POSTGRES_PASSWORD=postgres123 \
  -p 5433:5432 \
  -d postgres:16
```

> El esquema se crea/actualiza automáticamente porque `spring.jpa.hibernate.ddl-auto=update`.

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

| Propiedad | Valor actual | Descripción |
| --- | --- | --- |
| `spring.application.name` | `giftcraft-api` | Nombre de la aplicación. |
| `spring.datasource.url` | `jdbc:postgresql://localhost:5433/postgres` | URL de conexión a PostgreSQL. |
| `spring.datasource.username` | `postgres` | Usuario de la base de datos. |
| `spring.datasource.password` | `postgres123` | Contraseña de la base de datos. |
| `spring.jpa.hibernate.ddl-auto` | `update` | Actualiza el esquema al iniciar. |
| `spring.jpa.show-sql` | `true` | Muestra las sentencias SQL por consola. |
| `spring.jpa.open-in-view` | `true` | Mantiene la sesión JPA durante el renderizado de la respuesta. |

Los valores pueden sobrescribirse con variables de entorno de Spring Boot, sin modificar el archivo:

**PowerShell:**

```powershell
$env:SPRING_DATASOURCE_URL = "jdbc:postgresql://localhost:5433/giftcraft"
$env:SPRING_DATASOURCE_USERNAME = "giftcraft_user"
$env:SPRING_DATASOURCE_PASSWORD = "cambiar-password"
$env:SPRING_JPA_HIBERNATE_DDL_AUTO = "validate"
```

**Bash:**

```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5433/giftcraft"
export SPRING_DATASOURCE_USERNAME="giftcraft_user"
export SPRING_DATASOURCE_PASSWORD="cambiar-password"
export SPRING_JPA_HIBERNATE_DDL_AUTO="validate"
```

> **Recomendación de seguridad:** no versionar credenciales reales. Para producción, usar variables de entorno o un gestor de secretos, desactivar `show-sql` y reemplazar `ddl-auto=update` por migraciones (Flyway/Liquibase) con `validate`.

---

## API REST

Base URL: `http://localhost:8080`

### Productos

| Método | Endpoint | Descripción | Respuestas |
| --- | --- | --- | --- |
| `GET` | `/api/productos` | Lista todos los productos. | `200 OK` |
| `GET` | `/api/productos/{id}` | Consulta un producto por ID. | `200 OK`, `404 Not Found` |
| `POST` | `/api/productos` | Crea un producto. | `201 Created` + cabecera `Location` |
| `PUT` | `/api/productos/{id}` | Actualiza un producto. | `200 OK`, `404 Not Found` |
| `DELETE` | `/api/productos/{id}` | Elimina un producto. | `204 No Content`, `404 Not Found`, `409 Conflict` |

### Pedidos

| Método | Endpoint | Descripción | Respuestas |
| --- | --- | --- | --- |
| `GET` | `/api/pedidos` | Lista todos los pedidos con sus detalles. | `200 OK` |
| `GET` | `/api/pedidos/{id}` | Consulta un pedido por ID. | `200 OK`, `404 Not Found` |
| `POST` | `/api/pedidos` | Crea un pedido. | `201 Created` + cabecera `Location` |
| `PUT` | `/api/pedidos/{id}/envio` | Actualiza ciudad y dirección de envío. | `200 OK`, `404 Not Found` |
| `DELETE` | `/api/pedidos/{id}` | Elimina el pedido y sus detalles. | `204 No Content`, `404 Not Found` |

### Usuarios

| Método | Endpoint | Descripción | Respuestas |
| --- | --- | --- | --- |
| `GET` | `/api/usuarios` | Lista todos los usuarios. | `200 OK` |
| `GET` | `/api/usuarios/{id}` | Consulta un usuario por ID. | `200 OK`, `404 Not Found` |
| `POST` | `/api/usuarios` | Crea un usuario. | `201 Created` + cabecera `Location` |
| `POST` | `/registro` | Alias de `POST /api/usuarios` para registrar usuarios. | `201 Created` + cabecera `Location` |
| `POST` | `/login` | login simplificado: busca el usuario por correo (sin contraseña). | `200 OK`, `404 Not Found` |
| `POST` | `/api/usuarios/login` | Alias de `/login`. | `200 OK`, `404 Not Found` |
| `PUT` | `/api/usuarios/{id}` | Actualiza un usuario. | `200 OK`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/api/usuarios/{id}` | Elimina un usuario. | `204 No Content`, `404 Not Found`, `409 Conflict` |

Los repositorios extienden `JpaRepository`, por lo que ya incluyen las operaciones CRUD (`save`, `findById`, `findAll`, `delete`, `deleteById`, `existsById`, `count`) sobre PostgreSQL. Métodos adicionales: `findByCorreo`, `existsByCorreo`, `existsByCorreoAndIdNot`, `findByPedidoIdOrderById` y `existsByProductoId`.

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
    "correo": "ana@example.com"
  }'
```

Respuesta `201 Created` (el `Location` apunta a `/api/usuarios/{id}`):

```json
{
  "id": 1,
  "nombre": "Ana Pérez",
  "telefono": "3001234567",
  "correo": "ana@example.com"
}
```

### Iniciar sesión (simplificado)

```bash
curl -i -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{ "correo": "ana@example.com" }'
```

Respuesta `200 OK` con los datos del usuario. Si el correo no está registrado, devuelve `404 Not Found`. **Todavía no hay contraseña ni tokens**: ver la sección de mejoras pendientes.

### Crear un producto

```bash
curl -i -X POST http://localhost:8080/api/productos \
  -H "Content-Type: application/json" \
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

Requiere que existan un usuario con `id = 1` y un producto con `id = 1` que soporte la variante solicitada.

```bash
curl -i -X POST http://localhost:8080/api/pedidos \
  -H "Content-Type: application/json" \
  -d '{
    "usuarioId": 1,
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
| `404 Not Found` | Producto, usuario o pedido no encontrado, o correo no registrado en `/login`. |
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
- No se puede eliminar un usuario que tiene pedidos registrados (`409 Conflict`).
- `/login` solo valida que el correo exista (login simplificado, sin contraseña ni tokens).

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

Actualmente existe una prueba de carga del contexto de Spring (`contextLoads`). Para ejecutarla, la base de datos configurada debe estar disponible.

---

## Estado actual y mejoras pendientes

Ya completado:

- [x] Exponer los endpoints REST de usuarios en `UsuarioController` (CRUD, `/registro` y `/login` simplificado).
- [x] Documentar la API con OpenAPI/Swagger (`http://localhost:8080/swagger-ui.html`).

Pendiente:

- [ ] Mover credenciales a variables de entorno o gestor de secretos.
- [ ] Incorporar migraciones de esquema (Flyway/Liquibase) y evitar `ddl-auto=update` en producción.
- [ ] Agregar perfil de pruebas con base de datos en memoria o Testcontainers.
- [ ] Ampliar la cobertura de pruebas unitarias e integración.
- [ ] Implementar autenticación/autorización real: `/login` solo valida el correo, sin contraseña ni tokens.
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
