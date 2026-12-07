---
sessionId: session-261207-120227-anw7
---

# Requirements

### Objetivo
Resolver el fallo de arranque en Render donde Hibernate no puede inicializar JPA porque no obtiene metadatos de PostgreSQL, y dejar una secuencia rápida y segura para verificar el despliegue.

### Alcance
- Corregir el formato de configuración de conexión en `src/main/resources/application.properties` y definir las credenciales como variables de entorno de Render.
- Confirmar los valores de host, puerto, base de datos y usuario en Supabase; no adivinar el formato del usuario ni el puerto del pooler.
- Revisar los logs completos de la causa anterior al mensaje de Hibernate y verificar el redeploy.
- No añadir `hibernate.dialect` como sustituto de una conexión válida ni modificar la lógica de negocio.
- Rotar la contraseña de Supabase porque apareció expuesta en la configuración compartida; no guardarla en el repositorio.

### Criterios de aceptación
- Render entrega `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` con valores correctos y sin espacios accidentales.
- La URL JDBC contiene únicamente host, puerto y base de datos; usuario y contraseña se configuran por separado.
- El servicio supera la inicialización de `EntityManagerFactory` y arranca. Si no, el diagnóstico usa el primer `Caused by` anterior al error de dialecto.

# Diseño técnico

### Estado actual y causa probable
`src/main/resources/application.properties` define `spring.datasource.url` con credenciales embebidas en la URL y `spring.datasource.password` con un espacio inicial en el valor predeterminado. Las variables `SPRING_DATASOURCE_*` pueden sobrescribir esos valores, así que hay que comprobar también los Environment de Render. No existe un archivo de despliegue de Render en el repositorio; su configuración se administra en el panel de Render.

El mensaje `Unable to determine Dialect without JDBC metadata` normalmente significa que Hibernate no pudo conectarse para leer los metadatos de PostgreSQL. Es una consecuencia frecuente de URL, usuario, contraseña, host/puerto incorrectos o conectividad; no demuestra por sí solo cuál de ellos falló. Añadir `hibernate.dialect` puede ocultar la autodetección, pero no repara el acceso a la base de datos.

### Cambios propuestos
- En `application.properties`, dejar la URL como `jdbc:postgresql://<host>:<puerto>/<base>` sin usuario ni contraseña y retirar credenciales predeterminadas; usar placeholders obligatorios para `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`.
- En Render, configurar esas tres variables con los valores copiados de la conexión de Supabase, respetando el tipo de conexión (directa o pooler), puerto, nombre de usuario y contraseña recién rotada. No incluir secretos en logs, commits ni mensajes.
- Tras el redeploy, buscar en los logs el primer error de conexión anterior al fallo de Hibernate; si continúa, comprobar host/puerto/base, credenciales, SSL y disponibilidad de la conexión de Supabase desde Render.

# Testing

### Validación de despliegue
- Confirmar en Render que las tres variables están definidas, sin revelar sus valores en capturas o logs.
- Revisar el log del nuevo deploy y comprobar que la conexión a PostgreSQL y la inicialización de JPA terminan sin error.
- Si falla, conservar las líneas del primer `Caused by` y del error del driver JDBC; no compartir contraseñas.

# Delivery Steps

### * Step 1: Separar la configuración JDBC y proteger las credenciales
`application.properties` deja de depender de una URL con credenciales embebidas o de una contraseña con espacio accidental.

- Ajustar `src/main/resources/application.properties` para que la URL JDBC tenga únicamente host, puerto y base de datos.
- Usar placeholders sin secretos predeterminados para las variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD`.
- Rotar en Supabase la contraseña que quedó expuesta y no incorporarla a archivos versionados.

###   Step 2: Configurar las variables de conexión en Render
El servicio de Render recibe los parámetros oficiales de conexión de Supabase por separado.

- Copiar desde el panel de Supabase el host, puerto, base, usuario y modo de conexión correctos.
- Crear o actualizar las tres variables `SPRING_DATASOURCE_*` en el Environment del servicio de Render.
- Asegurar que la contraseña no tenga espacios añadidos y que la URL siga el formato `jdbc:postgresql://<host>:<puerto>/<base>`.

###   Step 3: Redeploy y verificar la causa si persiste
El backend arranca con JPA inicializado, o queda identificado el error de conexión concreto.

- Lanzar un nuevo deploy en Render y revisar el log desde el inicio del arranque.
- Confirmar que desaparece el fallo de `EntityManagerFactory` y que la aplicación queda en estado disponible.
- Si falla, diagnosticar el primer `Caused by` del driver (URL, autenticación, SSL o red); no añadir el dialecto como arreglo de conectividad.