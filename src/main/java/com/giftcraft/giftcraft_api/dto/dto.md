DTO significa Data Transfer Object (Objeto de Transferencia de Datos).
Es un objeto que utilizamos para transportar información entre diferentes partes de una aplicación, especialmente
entre el front y el back
En otras palabras, DTO nos permite decirdir que información queremos recibir y que información queremos devolver 
desde nuestra API.
![img.png](img.png)

DTO REQUEST -> Es la información que el frontend enviar al backend
EJEMPLO-> el usuario desea registrar un nuevo producto
public record ProductoRequest(
String nombre,
String descripcion,
int precio
) {}

DTO RESPONSE -> Es la información que el backend devuelve al frontend
public record ProductoResponse(
Long id,
String nombre,
String descripcion,
int precio
) {} -> el id se incluye en el response porque el producto ya fue registrado.

las anotaciones como @NotNull, @Positive comprueban que los datos recibidos cumplen ciertas reglas.
Ejemplo->   Que al registrar un producto este sea positivo

@NotNull
@Positive
Integer precio,

![img_1.png](img_1.png)
