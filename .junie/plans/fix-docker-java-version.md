---
sessionId: session-261207-120227-anw7
---

# Requirements

### Objetivo
Eliminar el placeholder mal formado de `spring.datasource.url` y dejar una URL JDBC literal.

### Alcance
- Configurar `spring.datasource.url` directamente con la URL JDBC existente, sin `${...}`.
- Mantener usuario y contraseña en sus variables de entorno separadas, sin credenciales en la URL.
- Validar localmente la configuración y compilar el proyecto; no se puede comprobar Render sin acceso al servicio.

### Criterios de aceptación
- `spring.datasource.url` empieza directamente con `jdbc:postgresql://` y no contiene `${...}`.
- Usuario y contraseña siguen configurándose por separado.

# Diseño técnico

### Estado actual y causa
`src/main/resources/application.properties` contenía `spring.datasource.url=${jdbc:postgresql://...}`. Spring interpreta el contenido después de `${` como el nombre de una propiedad a resolver, no como una URL literal; por eso Hikari puede recibir una URL ausente o inválida. El usuario y la contraseña ya se leen por separado desde variables de entorno.

### Solución
Usar `spring.datasource.url=jdbc:postgresql://aws-0-us-east-2.pooler.supabase.com:5432/postgres` directamente. La URL no incluirá credenciales; `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` continuarán configurándose aparte. La propiedad ya no será sobrescrita por `SPRING_DATASOURCE_URL`.

### Validación
Confirmar que la propiedad es una URL JDBC literal y ejecutar el empaquetado Maven. El arranque conectado a Supabase y el redeploy se deben comprobar en Render; requieren las variables de usuario y contraseña válidas.

# Testing

### Comprobaciones
- Verificar que la propiedad usa una URL JDBC literal, sin `${...}`.
- Ejecutar `.\mvnw.cmd -q -DskipTests package` para comprobar el empaquetado.
- Confirmar en un deploy de Render que Hikari acepta la URL y que se inicializa `EntityManagerFactory`; si surge otro error, revisar la primera causa del driver.

# Delivery Steps

### ✓ Step 1: Dejar la URL JDBC como valor literal
`application.properties` contiene la URL JDBC directamente, sin un placeholder `${...}`.

- Cambiar `${jdbc:postgresql://...}` por `jdbc:postgresql://...`.
- Mantener `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` separadas.

### ✓ Step 2: Validar el cambio local
La configuración corregida se empaqueta correctamente; el deploy real se valida en Render cuando estén configuradas las credenciales.

- Revisar el diff y confirmar que la URL empieza con `jdbc:postgresql://` sin `${...}`.
- Ejecutar Maven en modo package sin tests.
- Si Render muestra un error distinto, revisar el primer `Caused by` de la conexión sin publicar secretos.