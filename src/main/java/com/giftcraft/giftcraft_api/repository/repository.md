C-> CREATE
R -> READ
U - UPDATE
D -> DELETE

Los repositorys es la parte encargada de comunicarse con la base de datos para hacer el CRUD.
En otras palabras, realiza operaciones necesarias para acceder a la información
![img.png](img.png)

JpaRepository <Producto, Long>
Producto -> Es la entidad con la que trabaja el repositorio
Long es el tipo de datos del identificador de esa entidad (Osea el id de la tabla)

No se hace todo directamente desde controller porque cada capa tiene una responsabilidad.
y asi si a futuro se necesita modificar algo, no se cambia todo, solamete la lógica de acceso a datos. 