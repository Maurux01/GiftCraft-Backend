Recibe las peticiones HTTP que deben llegar desde el frontend y devolver una respuesta.
En otras palabras es la entrada a nuestra API.
![img.png](img.png)

@RestController -> le indicia a Spring que esta clase manejara solicitudes HTTO y que sus metodos pueden devolver datos 
directamente en el cuerpo, normalmente en formao JSON
@RequestMapping("/api/productos") ->Define la ruta base para todos los métodos de este controlador.
ejemplo -> localhost:8080/api/productos
