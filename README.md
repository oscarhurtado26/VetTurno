# VetTurno

Agenda digital de Veterinaria Huellitas. Es una API REST para registrar responsables, mascotas y veterinarios, agendar citas sin cruces de horario y consultar la agenda. Los datos quedan en MySQL.

Doña Marta atiende la clínica con el doctor Andrés y con Paula, quien organiza las citas. La agenda vivía entre un cuaderno y WhatsApp: se cruzaban horarios, se escribía mal el nombre de una mascota o se perdía el teléfono del responsable. VetTurno concentra esa información en un solo lugar.

## Personas y necesidades

| Persona | Rol en la API | Qué necesita |
| --- | --- | --- |
| Paula, recepcionista | USER | Registrar responsables y mascotas, agendar citas y consultar la agenda. |
| Doña Marta, administradora | ADMIN | Hacer el trabajo de recepción y registrar veterinarios. |
| Doctor Andrés | No inicia sesión | Ver sus citas ordenadas y ligadas a la mascota correcta. |
| Persona evaluadora | — | Ejecutar la API, leer las reglas y probar el flujo en Swagger con esta guía. |

El registro público siempre guarda el rol `USER`. El valor de administradora no se acepta en el cuerpo del registro: se asigna después en la base, como se indica más abajo.

## Alcance del MVP

Incluye:

- Registro y login con JWT.
- Responsables, mascotas, veterinarios y citas.
- Rechazo de citas en el pasado y de dos citas del mismo veterinario a la misma hora.
- Consulta de la agenda completa y filtrada por veterinario.
- Validación de entrada, errores en un formato común, Swagger y persistencia en MySQL.

Queda fuera:

- Historia clínica, diagnósticos y fórmulas.
- Pagos, facturación, inventario y tienda.
- Recordatorios por correo o WhatsApp.
- Interfaz web o aplicación móvil.
- Despliegue en la nube y Docker. Docker es una práctica opcional del taller y este repositorio no la incluye.

## Tecnologías

| Pieza | Uso en este proyecto |
| --- | --- |
| Java 17 | Lenguaje del proyecto (`java.version` en `pom.xml`). |
| Spring Boot 4.2.1 | Servidor embebido y autoconfiguración. |
| Maven | Dependencias y arranque (`mvnw`). |
| Spring Web MVC | Endpoints REST. |
| Spring Data JPA e Hibernate | Entidades, relaciones y acceso a MySQL. |
| MySQL (`mysql-connector-j`) | Base `vetturno`. |
| Spring Security | Rutas protegidas, BCrypt y sesión stateless. |
| JWT (jjwt 0.13.0) | Token Bearer de 1 hora. |
| Bean Validation | Reglas de los DTO de entrada. |
| springdoc OpenAPI 3.1.0 | Swagger UI. |

Paquete base: `com.TallerVetTurno.VetTurno`.

Capas: `controller` recibe HTTP, `service` aplica reglas, `repository` habla con MySQL, `dto` define lo que entra y sale, `model` es lo que se guarda, `security` autentica, `exception` unifica errores y `config` describe OpenAPI.

## Cómo ejecutar

Requisitos: JDK 17, MySQL en marcha y Maven (o el wrapper incluido).

1. Crea una base vacía llamada `vetturno`.
2. Copia `src/main/resources/application-local.properties.example` como `src/main/resources/application-local.properties` y escribe ahí tu usuario, tu contraseña de MySQL y un `JWT_SECRET` de al menos 32 caracteres. Ese archivo está en `.gitignore` y no se sube. `application.properties` solo lee esas variables (`DB_USER`, `DB_PASSWORD`, `JWT_SECRET`) y no guarda secretos.
3. Hibernate usa `spring.jpa.hibernate.ddl-auto=update`: al arrancar crea o actualiza las tablas. No hace falta cargar datos a mano en Workbench.
4. Desde la raíz del proyecto:

```text
.\mvnw.cmd spring-boot:run
```

En macOS o Linux:

```text
./mvnw spring-boot:run
```

5. Abre Swagger en [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html).

El servidor escucha en el puerto 8080. Si MySQL está apagado o la base `vetturno` no existe, la aplicación no termina de iniciar.

### Primer usuario administrador

`POST /api/auth/register` siempre persiste `USER`. Para probar a Doña Marta:

1. Registra el correo con el endpoint de registro.
2. En la tabla `usuario`, cambia la columna `rol` de esa fila al texto exacto `ADMIN`.
3. Vuelve a iniciar sesión. El token nuevo lleva ese rol.

Si en una base anterior el rol quedó como `ADMIn`, actualízalo antes de entrar:

```sql
UPDATE usuario SET rol = 'ADMIN' WHERE rol = 'ADMIn';
```

`POST /api/veterinarios` exige el rol ADMIN. Un USER autenticado recibe 403. El resto de la recepción (propietarios, mascotas, citas y las consultas) queda abierto a USER y ADMIN.

## Modelo de datos

Hibernate crea las tablas a partir de las entidades. Las llaves foráneas quedan en el lado “muchos”: `mascotas.propietario_id`, `citas.mascota_id` y `citas.veterinario_id`.

| Elemento | Tabla | Campos que usa la API | Regla |
| --- | --- | --- | --- |
| Propietario | `propietarios` | id, nombre, telefono, email | Nombre y teléfono obligatorios. El email, si viene, debe ser válido. Puede tener varias mascotas. |
| Mascota | `mascotas` | id, nombre, especie, raza, propietario | Nombre, especie y propietario obligatorios. Pertenece a un solo responsable. |
| Veterinario | `veterinarios` | id, nombre, especialidad | Nombre y especialidad obligatorios. |
| Cita | `Citas` | id, fechaHora, motivo, mascota, veterinario | Fecha futura, motivo obligatorio, sin coincidir con otra cita del mismo veterinario. |
| Usuario | `usuario` | id, email, password, rol | Email único. Contraseña con BCrypt. Rol guardado como texto: `USER` o `ADMIN`. |

`Propietario` tiene la colección de mascotas y `Mascota` y `Veterinario` tienen la colección de citas para el mapeo. Las respuestas no devuelven esas colecciones: salen por DTO planos (`propietarioId` y `propietarioNombre` en la mascota; nombres de mascota, responsable y veterinario en la cita).

## Endpoints

Las rutas de autenticación son públicas. El resto exige cabecera `Authorization: Bearer <token>`.

Swagger está permitido sin token en `/swagger-ui/**` y `/v3/api-docs/**`. El botón Authorize envía el Bearer a las rutas de negocio.

Las colecciones van en plural y el alta es el POST de esa ruta, sin el sufijo `/crear`.

### Autenticación

| Método | Ruta | Acceso | Resultado |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | Público | Crea un USER y devuelve `{ "token": "..." }` con estado 200. |
| POST | `/api/auth/login` | Público | Comprueba correo y contraseña y devuelve un JWT vigente con estado 200. |

Cuerpo de registro y de login: `email`, `password`. En el registro el correo es obligatorio y válido, y la contraseña es obligatoria con al menos 6 caracteres. El login también usa `@Valid`: correo obligatorio y válido, contraseña obligatoria. Una clave incorrecta responde 401 con `ApiError`, sin caer en el 500. Si el correo ya existe, el registro responde 400 y el mensaje “El correo ya está registrado.”

### Propietarios

Base: `/api/propietarios`. USER y ADMIN autenticados.

| Método | Ruta | Estado | Cuerpo |
| --- | --- | --- | --- |
| POST | `/api/propietarios` | 201 | Entrada: `nombre`, `telefono`, `email`. Salida: `id`, `nombre`, `email`, `telefono`. |
| GET | `/api/propietarios` | 200 | Lista de DTO, sin mascotas anidadas. |
| GET | `/api/propietarios/{id}` | 200 | Un responsable. |

### Mascotas

Base: `/api/mascotas`. USER y ADMIN autenticados.

| Método | Ruta | Estado | Cuerpo |
| --- | --- | --- | --- |
| POST | `/api/mascotas` | 201 | Entrada: `nombre`, `especie`, `raza`, `propietarioId`. Salida: `id`, `nombre`, `especie`, `raza`, `propietarioId`, `propietarioNombre`. |
| GET | `/api/mascotas` | 200 | Lista sin citas anidadas. |
| GET | `/api/mascotas/{id}` | 200 | Una mascota. |
| GET | `/api/mascotas/propietario/{propietarioId}` | 200 | Mascotas de ese responsable. |
| PUT | `/api/mascotas/{id}` | 200 | Actualiza con el mismo cuerpo de creación. |
| DELETE | `/api/mascotas/{id}` | 204 | Elimina la mascota. |

Si `propietarioId` no existe al crear o actualizar, el servicio responde 400 y no inserta la fila. Consultar un id que no existe sigue en 404.

### Veterinarios

Base: `/api/veterinarios`. El GET lo pueden usar USER y ADMIN. El POST es solo de ADMIN.

| Método | Ruta | Estado | Cuerpo |
| --- | --- | --- | --- |
| POST | `/api/veterinarios` | 201 | Entrada: `nombre`, `especialidad`. Salida: `id`, `nombre`, `especialidad`. USER recibe 403. |
| GET | `/api/veterinarios` | 200 | Lista de profesionales. |
| GET | `/api/veterinarios/{id}` | 200 | Un veterinario. |

### Citas

Base: `/api/citas`. USER y ADMIN autenticados.

| Método | Ruta | Estado | Cuerpo |
| --- | --- | --- | --- |
| POST | `/api/citas` | 201 | Entrada: `fechaHora`, `motivo`, `mascotaId`, `veterinarioId`. |
| GET | `/api/citas` | 200 | Agenda completa. |
| GET | `/api/citas?veterinarioId={id}` | 200 | Misma agenda filtrada. |
| GET | `/api/citas/veterinario/{veterinarioId}` | 200 | Citas de ese veterinario, ordenadas por fecha. |

Salida de una cita: `id`, `fechaHora`, `motivo`, `mascotaNombre`, `responsableNombre`, `veterinarioNombre`.

`fechaHora` va en ISO-8601, por ejemplo `2026-12-26T10:30:00`.

Reglas en `CitaService`, antes de guardar:

- La fecha debe ser posterior al momento actual. `@Future` en `CitaRequest` y la comprobación de `CitaService` responden 400 con el mensaje “La fecha y hora de la cita debe ser futura.”
- La mascota y el veterinario deben existir. Si no, 400.
- No puede haber otra cita del mismo veterinario en ese mismo `fechaHora`. Si la hay, 400 y el mensaje “El veterinario ya tiene una cita en ese horario.”

## Orden para probar el flujo

1. `POST /api/auth/register` con un correo nuevo y una contraseña de al menos 6 caracteres.
2. Copia el `token` (o repite el login). En Swagger pulsa Authorize y pega solo el token, sin la palabra Bearer. springdoc añade el esquema Bearer.
3. `POST /api/propietarios`.
4. `POST /api/mascotas` con el `propietarioId` devuelto.
5. Con un token ADMIN, `POST /api/veterinarios`.
6. `POST /api/citas` con una fecha futura, el `mascotaId` y el `veterinarioId`.
7. `GET /api/citas/veterinario/{id}` y comprueba que solo aparecen las citas de ese profesional.
8. Reinicia la aplicación y repite el GET. La cita sigue en MySQL.

Sin token, las rutas de negocio responden 401.

## Errores

Todas las respuestas de error controladas usan el mismo cuerpo:

| Campo | Significado |
| --- | --- |
| status | Código HTTP numérico. |
| mensaje | Texto general del fallo. |
| errores | Mapa campo → mensaje cuando falla la validación. En otros casos es null. |
| timestamp | Momento del error. |

| Situación | Estado |
| --- | --- |
| Consulta o login/registro correctos | 200 |
| Alta de propietario, mascota, veterinario o cita | 201 |
| Campos vacíos, email inválido o contraseña corta en el registro | 400, con `errores` por campo |
| Cita en el pasado | 400 |
| Mascota, propietario o veterinario inexistente al crear una mascota o una cita | 400 |
| Mismo veterinario y misma hora | 400 |
| Correo de registro ya usado | 400 |
| Login con contraseña incorrecta | 401, mensaje “Credenciales inválidas” |
| USER en `POST /api/veterinarios` | 403 |
| Petición de negocio sin token o con token inválido | 401 |
| Fallo no previsto | 500 con el texto “Ocurrió un error inesperado en el servidor”, sin traza ni nombres de clases |

El manejador global no sustituye a Spring Security: un 401 lo produce el filtro de seguridad, no `ApiError`.

## Errores frecuentes al arrancar o probar

- MySQL apagado o base distinta de `vetturno`: el arranque falla al conectar.
- Usuario o contraseña de `application-local.properties` distintos de los de tu MySQL local, o archivo local ausente: la conexión queda sin clave.
- Probar un POST de negocio sin Authorize: 401.
- Registrar otra vez el mismo email: 400, “El correo ya está registrado.”
- Dejar en la base el texto `ADMIn`: el enum ahora es `ADMIN` y el login de esa cuenta falla al cargar el rol. Usa el `UPDATE` de la sección del primer administrador.
- Enviar `fechaHora` sin el formato `yyyy-MM-ddTHH:mm:ss`.

## Matriz de pruebas del taller

Resultado esperado según el enunciado. La columna “En esta API” dice qué hace el código actual. “Evidencia” solo apunta a una captura cuando el README anterior ya la asociaba a ese caso. Donde dice pendiente, no hay un resultado registrado para esta versión: no se marca como aprobado.

| # | Escenario | Resultado esperado en el taller | En esta API | Evidencia |
| --- | --- | --- | --- | --- |
| 1 | La aplicación inicia con MySQL disponible | Servidor activo y esquema accesible | Arranque con `ddl-auto=update` | Capturas del esquema y del SQL al iniciar, más abajo |
| 2 | Registro válido | 200 y token; contraseña hasheada | 200, token y BCrypt | Capturas de la parte de seguridad |
| 3 | Registro con email inválido y clave corta | 400 con errores por campo | 400 y mapa `errores` | Pendiente |
| 4 | Login con credenciales válidas | 200 y JWT vigente | 200 y token de 1 hora | Pendiente de captura propia del login |
| 5 | GET de citas sin token | Acceso rechazado | 401 | Pendiente |
| 6 | POST de veterinario con USER | 403 | 403 en `POST /api/veterinarios` | Hay que repetir la captura: las anteriores se tomaron sin esta regla |
| 7 | POST de veterinario con ADMIN | 201 y veterinario persistido | 201 con token ADMIN | Hay que repetir la captura sobre `POST /api/veterinarios` |
| 8 | Creación válida de propietario | 201 y DTO sin colecciones | 201 en `POST /api/propietarios` | Las capturas antiguas usan `/api/propietario/crear`; conviene repetirlas |
| 9 | Mascota con propietario existente | 201 y relación correcta | 201 con `propietarioId` y `propietarioNombre` | Las capturas antiguas usan la ruta anterior |
| 10 | Mascota con propietario inexistente | 400 y sin fila nueva | 400 y no inserta | Pendiente de captura con el estado nuevo |
| 11 | Cita futura con referencias válidas | 201 y cita persistida | 201 en `POST /api/citas` | La captura antigua usa `/api/citas/crear` |
| 12 | Cita con fecha pasada | 400 con mensaje claro | 400 | Captura de fecha pasada |
| 13 | Segundo intento con el mismo veterinario y horario | 400 y una sola cita | 400 y una sola cita | Hay que repetir la captura: la anterior muestra 409 |
| 14 | Filtro de citas por veterinario | 200 y solo coincidencias | 200 en `/api/citas/veterinario/{id}` | Captura de agenda filtrada |
| 15 | Reinicio y prueba desde Swagger con Authorize | Los datos siguen y el flujo protegido funciona | Los datos siguen por MySQL; Swagger exige token en negocio | Captura de datos tras reiniciar. Falta una captura de Swagger con Authorize |

## Evidencias de los puntos de control

Repositorio: [https://github.com/oscarhurtado26/Vet-Turno.git](https://github.com/oscarhurtado26/Vet-Turno.git)

### Punto 1. Proyecto y primer commit

Arranque del proyecto y árbol inicial.

![Arranque del proyecto VetTurno](img.png)

Commit inicial en el historial del repositorio.

![Historial con el commit inicial](img_1.png)

`pom.xml` declara el artefacto, Java 17, las dependencias y el plugin de Spring Boot. `VetTurnoApplication` es la clase que arranca ese proyecto ya construido. El primero describe cómo se compila; la segunda pone el proceso en marcha.

### Punto 2. Modelo y MySQL

Esquema relacional de propietarios, mascotas, veterinarios y citas.

![Diagrama del modelo relacional](img_2.png)

SQL que Hibernate escribe al iniciar y tablas vistas en MySQL Workbench.

![SQL generado al iniciar](img_3.png)

![Tablas creadas en Workbench](img_4.png)

![Relaciones de las tablas](img_5.png)

JPA es el contrato de mapeo (anotaciones como `@Entity` y `@ManyToOne`). Hibernate es la implementación que convierte esas clases en SQL para MySQL. `JpaRepository` entrega las operaciones de persistencia y las consultas derivadas (`existsByVeterinarioIdAndFechaHora`, `findByVeterinarioIdOrderByFechaHoraAsc`) sin escribir ese SQL a mano.

### Punto 3. Responsables, mascotas y veterinarios

Consultas de las tres listas.

![Consulta de propietarios](img_6.png)

![Consulta de mascotas](img_7.png)

![Consulta de veterinarios](img_8.png)

Creación de propietario, mascota y veterinario.

![Creación de un veterinario](img_12.png)

![Creación de un propietario](img_13.png)

![Creación de una mascota](img_14.png)

Datos que siguen disponibles después de reiniciar el servidor.

![Datos persistidos tras reiniciar](img_15.png)

### Punto 4. Citas

Cita creada con estado 201.

![Cita creada con estado 201](img_16.png)

Rechazo de una fecha pasada y de un horario ya ocupado por el mismo veterinario.

![Respuesta ante fecha pasada y horario duplicado](img_17.png)

Agenda filtrada por veterinario.

![Citas filtradas por veterinario](img_18.png)

### Punto 5. JWT y roles

Contraseña almacenada como hash, no en texto plano.

![Hash de la contraseña en MySQL](img_19.png)

El registro deja el rol USER aunque el cliente no envía un rol.

![Registro de usuario](img_20.png)

![Rol USER asignado en el registro](img_21.png)

![Token devuelto tras autenticarse](img_22.png)
