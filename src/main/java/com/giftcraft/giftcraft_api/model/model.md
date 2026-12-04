JPA-> Son entidades y definen como escribir la relaciones entre las clases y las tablas.
Hibernate, permite convertir los objetos de Java en registros de una base de datos y viceversa.

![img.png](img.png)

Sin hibernate tendriamos que hacer la consulta tradicional de SQL ("insert into..) con Hibernate se puede 
trabajar directamente con el objeto de java.
@Entity 
@Table ...
IDENTITY es el identificador que aparece al guardar la fila.
En las columnas con otro nombre, @Column(name=...) une el atributo Java y el nombre SQL.
nullable=false indica que la base requiere un valor. En las relaciones, @ManyToOne se lee desde el
objeto que lo contiene. Muchos pedidos pueden corresponder al mismo usuario. @JoinColumn es la
columna con la clave foránea.


