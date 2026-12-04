Un service es donde se encuentra la lógica de negocio de nuestra aplicación.
Es decir, es el encargado de decidir que debe hacer el sistema, que condiciones deben cumplirse y como se
ejecuta la operación

EJEMPLO -> cuando un usuario realiza una operacion debemos comprobar que el usuarios exista, que el producto
este disponible, que la cantidad solicitrada es valida, etc.
![img.png](img.png)

Se usa el constructor (Como si se instanciara) porque es una inyeccion de dependencias por constructor.
significa que el service necesita un repository para funcionar pero no lo crea manualmente. 
