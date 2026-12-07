---
sessionId: session-261207-120227-anw7
---

# Requirements

### Objetivo
Resolver el fallo de `RUN ./mvnw -q package -DskipTests` cuando Docker compila el proyecto con una versión de Java inferior a la requerida.

### Alcance
- Alinear las imágenes de compilación y ejecución del `Dockerfile` con Java 25, que es la versión declarada en `pom.xml` y documentada en el `README.md`.
- Reconstruir la imagen y comprobar que el JAR se genere y que el runtime de Java de la imagen funcione.
- No cambiar la versión Java del proyecto ni modificar la lógica de la API.

### Criterio de aceptación
La compilación de la imagen termina sin errores de incompatibilidad de versión Java. Si persiste un fallo distinto, se revisa el mensaje completo de Docker/Maven antes de atribuirlo a Java.

# Diseño técnico

### Implementación confirmada
`pom.xml` establece `<java.version>25</java.version>`, mientras que el `Dockerfile` usa `eclipse-temurin:17-jdk` para compilar y `eclipse-temurin:17-jre` para ejecutar. El `README.md` también pide JDK 25. No hay otra configuración Docker de Java en el repositorio.

### Decisión
Mantener Java 25 como versión del proyecto y cambiar ambas imágenes del `Dockerfile` a `eclipse-temurin:25-jdk` y `eclipse-temurin:25-jre`. Esto evita que Maven reciba un JDK que no puede compilar el nivel configurado y asegura que el runtime pueda ejecutar el bytecode resultante. No se recomienda bajar `java.version` a 17 salvo que exista una necesidad explícita de soportar Java 17.

### Validación
Construir la imagen con `docker build -t giftcraft-api .` y consultar la versión Java del runtime generado con `docker run --rm --entrypoint java giftcraft-api -version`. Si la compilación falla con otro mensaje, usar ese error completo para diagnosticar el siguiente bloqueo.

# Delivery Steps

### ✓ Step 1: Alinear Java en las etapas Docker
Las etapas de compilación y ejecución del `Dockerfile` usan Java 25, consistente con `pom.xml`.

- Cambiar `FROM eclipse-temurin:17-jdk AS construccion` a `FROM eclipse-temurin:25-jdk AS construccion`.
- Cambiar `FROM eclipse-temurin:17-jre` a `FROM eclipse-temurin:25-jre`.
- Mantener la versión `<java.version>25</java.version>` de `pom.xml` sin cambios.

### ! Step 2: Reconstruir y validar la imagen
La imagen se construye correctamente y su runtime reporta Java 25.

- Desde la raíz del proyecto, ejecutar `docker build -t giftcraft-api .`.
- Confirmar que termina la etapa `RUN ./mvnw -q package -DskipTests` y que Maven genera el JAR copiado en la etapa final.
- Ejecutar `docker run --rm --entrypoint java giftcraft-api -version` y verificar que la versión sea 25.
- Si el build sigue fallando, revisar y compartir la salida completa; errores de descarga de dependencias, Docker o conexión a la base de datos requieren diagnóstico separado.