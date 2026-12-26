descripción:
VetTuno es un sistema que gestión de citas, turnos veterinarios, entidades principales y roles.

Requisitos previos.
Java 17
Spring Boot
Maven
MySQL
JPA
JWT
Swagger

Configuraciones.
Nombre de bd: vetturno

Documentación en Swagger y endpoints principales: URL local de Swagger UI http://localhost:8080/swagger-ui/index.html#/auth-controller/login

1.
- se inicia el proyecto con las sugetencias realizadas en el primer alcnaza dado.
![img.png](img.png)
- Enlace del commit inicial:
   https://github.com/oscarhurtado26/Vet-Turno.git
- Evidencia primer commit realizado.
![img_1.png](img_1.png)
- Explicación:
   pom.xml: es el encargado de manejar toda la configuración de maven que gestiona la identidad y el versionamiento del proyecto,sus dependencias y el proceso de compilación. Mientras las clases principales se encargan de la implementan el comportamiento de la aplicación, concentrando la lógica de negocio en la capa de servicios.
2. 
- Captura sencillo del esquema relacional.
![img_2.png](img_2.png)
- Captura del SQL generado al iniciar y de las tablas en Workbench.
![img_3.png](img_3.png)
![img_4.png](img_4.png)
![img_5.png](img_5.png)
- La diferencia entre los tres es:
JPA define las anotaciones como @Entity entre otras, 
Hibernete se encarga de traducir las clases java a SQL real para MYSQL y 
JpaRepository se encarga de entregar el metodo Crud heredado.

3. punto de control
 - consulta de las tres entidades
![img_6.png](img_6.png)
![img_7.png](img_7.png)
![img_8.png](img_8.png)
 - Peticiones de creación
![img_13.png](img_13.png)
![img_14.png](img_14.png)
![img_12.png](img_12.png)
 - Demostración de los datos antes y después de reiniciar el servidor
![img_15.png](img_15.png)

4. Punto de control 
- Creación exitosa de una cita con estado 201.
![img_16.png](img_16.png)
- Respuesta controlada ante fecha pasada y horario duplicado.
![img_17.png](img_17.png)
-  Consulta de agenda filtrada por veterinario.
![img_18.png](img_18.png)

5. Punto de control
- ![img_19.png](img_19.png)
- El registro asigna USER sin aceptar el rol del cliente
![img_20.png](img_20.png)
![img_21.png](img_21.png)
![img_22.png](img_22.png)

