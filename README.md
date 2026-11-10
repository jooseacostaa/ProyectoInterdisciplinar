# LocalPixel — Proyecto interdisciplinar

Empresa dedicada a la creación y venta de páginas web para pequeñas y medianas empresas.

El frontend se descarga por separado desde el [repositorio de LocalPixel](https://github.com/jooseacostaa/localPixel) y se coloca en `localpixel/`.

[Manual de instalación](#10-manual-de-instalación) · [Manual de usuario](#11-manual-de-usuario)

## Estado de esta fase

El modelo de datos incluye los diagramas E/R, UML y relacional y el script SQL. El proyecto `backend/` contiene el mapeo ORM y la API local de pedidos y servicios. La web permite registro, acceso, cierre de sesión, creación, consulta, búsqueda, edición y eliminación de pedidos. Android incluye acceso, registro y CRUD de pedidos con tres actividades.

La base de datos `localpixel` está creada en MySQL 8.4.3 de Laragon, con InnoDB. El catálogo contiene los tres servicios acordados. Se comprobó por HTTP que un pedido puede guardarse y recuperarse con Tienda online y Portfolio asociados. Los datos temporales de la prueba se retiraron al terminar.

Diagramas editables revisados:

- [Entidad–relación](Entidad-Relacion.drawio).
- [UML](Modelo-UML.drawio).
- [Relacional](Modelo-Relacional.drawio).

En el E/R editable, los pares mínimo–máximo expresan la participación de la entidad junto a la que aparecen: Cliente participa en cero o muchos pedidos; Pedido tiene un cliente e incluye uno o muchos servicios; Servicio participa en cero o muchos pedidos. La relación INCLUYE es N:M. Los atributos se detallan en UML, relacional y el diccionario de datos.

Los diagramas editables representan el modelo actual. La revisión del E/R, UML y relacional se ha realizado sobre su estructura XML. Queda comprobar su presentación final al abrirlos en Draw.io.

## Alcance del modelo

- Un cliente puede realizar cero o varios pedidos. Cada pedido pertenece a un cliente.
- Un pedido incluye uno o varios servicios. Un servicio puede aparecer en cero o varios pedidos.
- La relación Pedido–Servicio es de muchos a muchos y se transforma en la tabla intermedia `pedido_servicio`.
- El catálogo de servicios contiene Sitio corporativo, Tienda online y Portfolio. Un pedido puede incluir varios, por ejemplo, Tienda online y Portfolio.
- No se añaden pagos, facturas, roles, seguimiento de estados ni otras funciones. Las cifras, precios y plazos de demostración del frontend no se incorporan al modelo.
- «Mis pedidos» muestra las solicitudes de creación web del cliente, con sus servicios asociados.

## 1. Modelo entidad–relación

Diagrama conceptual. Los atributos se detallan en el diccionario de datos.

```mermaid
flowchart LR
    C[CLIENTE] ---|"1"| R{REALIZA}
    R ---|"0..N"| P[PEDIDO]
    P ---|"0..N pedidos por servicio"| I{INCLUYE}
    I ---|"1..N servicios por pedido"| S[SERVICIO]
```

Cada pedido debe tener exactamente un cliente y al menos un servicio. Un cliente puede existir antes de realizar su primer pedido y un servicio puede existir antes de ser contratado.

## 2. Modelo UML

Se representa también PedidoServicio como clase de asociación para el mapeo con Java, Spring Boot e Hibernate.

```mermaid
classDiagram
    class Cliente {
        +Integer id
        +String nombre
        +String correo
        +String passwordHash
    }
    class Pedido {
        +Integer id
        +String nombre
        +String dominioDeseado
        +String descripcion
    }
    class Servicio {
        +Integer id
        +String nombre
    }
    class PedidoServicio {
        +Integer pedidoId
        +Integer servicioId
    }
    Cliente "1" --> "0..*" Pedido : realiza
    Pedido "1" --> "1..*" PedidoServicio : incluye
    Servicio "1" --> "0..*" PedidoServicio : aparece en
```

En el ORM, Pedido tiene una referencia a Cliente. PedidoServicio tiene referencias a Pedido y Servicio; sus dos identificadores forman una clave compuesta.

## 3. Modelo relacional

```mermaid
erDiagram
    CLIENTE ||--o{ PEDIDO : realiza
    PEDIDO ||--|{ PEDIDO_SERVICIO : incluye
    SERVICIO ||--o{ PEDIDO_SERVICIO : aparece_en
    CLIENTE {
        INT id PK
        VARCHAR nombre
        VARCHAR correo UK
        VARCHAR password_hash
    }
    PEDIDO {
        INT id PK
        INT cliente_id FK
        VARCHAR nombre
        VARCHAR dominio_deseado
        VARCHAR descripcion
    }
    SERVICIO {
        INT id PK
        VARCHAR nombre UK
    }
    PEDIDO_SERVICIO {
        INT pedido_id PK,FK
        INT servicio_id PK,FK
    }
```

La transformación de la relación N:M produce cuatro tablas y tres relaciones mediante claves foráneas. La clave compuesta de `pedido_servicio` impide asociar dos veces el mismo servicio al mismo pedido.

## 4. Diccionario de datos

Todos los campos son obligatorios (`NOT NULL`). Los identificadores propios de Cliente, Pedido y Servicio son autoincrementales. Las longitudes del formulario existente se mantienen donde ya están definidas; el tamaño del nombre de servicio es una decisión inicial del modelo.

| Tabla | Campo | Tipo SQL | Clave / restricción | Significado |
|---|---|---|---|---|
| cliente | id | INT | PK, AUTO_INCREMENT | Identificador del cliente. |
| cliente | nombre | VARCHAR(80) | Obligatorio | Nombre introducido en el registro. |
| cliente | correo | VARCHAR(254) | UNIQUE | Correo utilizado para iniciar sesión. |
| cliente | password_hash | VARCHAR(255) | Obligatorio | Hash de la contraseña; nunca la contraseña en texto plano. |
| pedido | id | INT | PK, AUTO_INCREMENT | Identificador del pedido. |
| pedido | cliente_id | INT | FK → cliente.id | Cliente que realiza el pedido. |
| pedido | nombre | VARCHAR(100) | Obligatorio | Nombre del pedido. |
| pedido | dominio_deseado | VARCHAR(253) | Obligatorio | Dominio solicitado, sin implicar su registro o disponibilidad. |
| pedido | descripcion | VARCHAR(1000) | Obligatorio | Descripción de la web solicitada. |
| servicio | id | INT | PK, AUTO_INCREMENT | Identificador del servicio. |
| servicio | nombre | VARCHAR(100) | UNIQUE | Nombre de la prestación ofrecida. |
| pedido_servicio | pedido_id | INT | PK compuesta, FK → pedido.id | Pedido asociado. |
| pedido_servicio | servicio_id | INT | PK compuesta, FK → servicio.id | Servicio incluido. |

El correo y el nombre de servicio se comparan con la intercalación `utf8mb4_unicode_ci`, que no distingue mayúsculas y minúsculas y puede considerar equivalentes caracteres acentuados.

## 5. Integridad y validaciones

La base de datos exige claves únicas, campos no nulos y referencias existentes. No se permite borrar un cliente con pedidos ni un servicio asociado a pedidos. Al borrar un pedido, se borran sus asociaciones en `pedido_servicio`, sin borrar los servicios del catálogo.

El backend implementa las siguientes validaciones:

- Rechazar textos obligatorios vacíos o formados únicamente por espacios y respetar las longitudes máximas.
- Validar el formato del correo y la coincidencia de contraseñas del registro. Mantener el mínimo de ocho caracteres del formulario actual y generar el hash en el servidor.
- Exigir al menos un servicio por pedido y comprobar que los servicios seleccionados existen.

La creación y edición del pedido y de sus asociaciones se realizan en una transacción. El backend exige al menos un servicio y comprueba que todos los identificadores seleccionados existen y son distintos.

## 6. Script de base de datos

Archivo: [database/schema.sql](database/schema.sql).

El script está destinado a una base nueva y vacía. Crea y selecciona `localpixel`, crea sus tablas y carga los tres servicios. Requiere permisos para crear la base y las tablas.

Ejecutado el 3 de noviembre de 2026 en MySQL 8.4.3 de Laragon, en el puerto 3306. La web accede a los datos mediante la API de Spring Boot.

Comprobaciones realizadas mediante una transacción revertida al finalizar:

- Creación de un cliente, un pedido, un servicio y su asociación.
- Rechazo de un correo duplicado y de una asociación pedido–servicio duplicada.
- Rechazo de una asociación con un pedido inexistente.
- Bloqueo del borrado de un cliente con pedidos y de un servicio asociado.
- Borrado de asociaciones al eliminar el pedido, conservando el servicio.
- Comprobación final de cero filas en las cuatro tablas.

## 7. Casos de uso

Diagrama UML editable: [Casos-de-Uso.drawio](Casos-de-Uso.drawio). Representa los dos actores, los diez casos y el límite del sistema LocalPixel. Crear pedido y Modificar pedido incluyen Consultar servicios disponibles. La sesión iniciada es una precondición de las operaciones del cliente, no una relación «include» con Iniciar sesión.

Los siguientes casos describen el comportamiento implementado en la web y de Android. Se ha elegido el CRUD de **pedidos**, incluyendo sus servicios asociados. Esta decisión concreta el requisito general de CRUD y queda sujeta a cualquier indicación específica del profesorado.

### Actores

| Actor | Descripción |
|---|---|
| Visitante | Persona que todavía no ha iniciado sesión. Puede registrarse, iniciar sesión y consultar la ayuda. |
| Cliente | Persona que ha iniciado sesión. Puede consultar servicios, gestionar sus propios pedidos, buscar entre ellos, consultar la ayuda y cerrar sesión. |

Son situaciones de acceso de la misma persona, no roles nuevos almacenados en la base de datos. No se incorpora un administrador ni un panel de gestión de la empresa en esta fase.

### Resumen y relación con los requisitos

| ID | Caso de uso | Actor | Relación con el proyecto |
|---|---|---|---|
| CU-01 | Registrarse | Visitante | Login y registro de DAD; entidad Cliente. |
| CU-02 | Iniciar sesión | Visitante | Login y persistencia de sesión de DAD. |
| CU-03 | Cerrar sesión | Cliente | Finalización de la sesión iniciada en CU-02. |
| CU-04 | Consultar servicios disponibles | Cliente | Selección de servicios para la relación N:M acordada. |
| CU-05 | Crear pedido | Cliente | Creación del CRUD y formulario funcional; Pedido y PedidoServicio. |
| CU-06 | Consultar pedidos | Cliente | Lectura del CRUD y visualización de datos de la base de datos. |
| CU-07 | Buscar pedidos | Cliente | Buscador para filtrar resultados exigido como alternativa por DAD. |
| CU-08 | Modificar pedido | Cliente | Actualización del CRUD y de sus servicios asociados. |
| CU-09 | Eliminar pedido | Cliente | Eliminación del CRUD y de sus asociaciones. |
| CU-10 | Consultar ayuda | Visitante o Cliente | Ayuda enlazada en la navegación exigida por DAD. |

Se elige búsqueda por nombre de pedido para cumplir el filtrado de DAD sin incorporar categorías ni tablas nuevas. La consulta de servicios se puede integrar en el formulario de pedido; no requiere una pantalla independiente.

### CU-01 — Registrarse

- **Objetivo:** crear una cuenta de cliente.
- **Actor:** Visitante.
- **Precondición:** no tener una sesión iniciada.
- **Flujo principal:**
  1. Abre el registro e introduce nombre, correo, contraseña y confirmación.
  2. El sistema valida los campos y comprueba que el correo no esté registrado.
  3. Guarda el cliente con el hash de la contraseña e informa del registro correcto.
  4. El visitante puede acceder a la pantalla de inicio de sesión.
- **Alternativas:** si faltan datos, el correo es inválido o está repetido, la contraseña tiene menos de ocho caracteres o la confirmación no coincide, se informa del problema y no se crea la cuenta. Si falla el guardado, no se informa de éxito.
- **Resultado:** cliente registrado, sin iniciar sesión automáticamente. La confirmación de contraseña no se almacena.

### CU-02 — Iniciar sesión

- **Objetivo:** acceder a los pedidos propios.
- **Actor:** Visitante.
- **Precondición:** disponer de una cuenta registrada.
- **Flujo principal:**
  1. Abre el acceso e introduce correo y contraseña.
  2. El sistema valida las credenciales frente a los datos almacenados.
  3. Establece la sesión con persistencia y permite acceder al área del cliente.
- **Alternativas:** ante credenciales incorrectas, se informa de que no se puede iniciar sesión. Si el servidor no responde, se muestra el fallo sin establecer una sesión.
- **Resultado:** cliente identificado mediante una sesión de servidor y la cookie JSESSIONID.

### CU-03 — Cerrar sesión

- **Objetivo:** finalizar el acceso como cliente.
- **Actor:** Cliente.
- **Precondición:** tener una sesión iniciada.
- **Flujo principal:** selecciona cerrar sesión; el sistema invalida la sesión y retira los datos de acceso persistidos que correspondan.
- **Alternativas:** si la sesión ya ha caducado, se presenta igualmente el acceso como visitante.
- **Resultado:** las operaciones sobre pedidos requieren volver a iniciar sesión. No se elimina la cuenta ni sus pedidos.

### CU-04 — Consultar servicios disponibles

- **Objetivo:** conocer los servicios que se pueden incluir en un pedido.
- **Actor:** Cliente.
- **Precondición:** tener una sesión iniciada.
- **Flujo principal:** al abrir el formulario de creación o modificación de un pedido, el sistema obtiene los servicios almacenados y muestra sus nombres para seleccionarlos.
- **Alternativas:** si no hay servicios, se indica que no se puede completar el pedido. Si falla la consulta, se informa del error sin presentar datos ficticios como si procedieran de la base de datos.
- **Resultado:** catálogo disponible para seleccionar uno o varios servicios. Este caso no crea ni modifica servicios.

### CU-05 — Crear pedido

- **Objetivo:** solicitar la creación de una página web con uno o varios servicios.
- **Actor:** Cliente.
- **Precondiciones:** sesión iniciada y al menos un servicio disponible.
- **Flujo principal:**
  1. Abre el formulario de nuevo pedido y consulta los servicios disponibles (CU-04).
  2. Introduce nombre, dominio deseado y descripción y selecciona al menos un servicio.
  3. El sistema valida los datos y permite confirmar o volver a editarlos.
  4. Al confirmar, guarda el pedido vinculado al cliente de la sesión y sus asociaciones con los servicios, en una transacción.
  5. Informa del resultado y permite consultar el pedido creado.
- **Alternativas:** los campos inválidos o la falta de servicios seleccionados impiden guardar. Si un servicio seleccionado ya no existe o falla el guardado, se revierte la operación completa. Abandonar antes de confirmar no crea un pedido.
- **Resultado:** un pedido del cliente con al menos una asociación en PedidoServicio. No se realiza un cobro ni se registra un dominio.

### CU-06 — Consultar pedidos

- **Objetivo:** ver el listado y los datos de los pedidos propios.
- **Actor:** Cliente.
- **Precondición:** sesión iniciada.
- **Flujo principal:**
  1. Accede a sus pedidos.
  2. El sistema muestra únicamente los pedidos asociados al cliente de la sesión.
  3. Consulta en cada ficha sus campos y los servicios incluidos.
- **Alternativas:** si no tiene pedidos, se muestra un listado vacío con su explicación. Si el pedido no existe o pertenece a otro cliente, no se muestran sus datos. Si falla la consulta, se informa del error.
- **Resultado:** información consultada sin modificar datos.

### CU-07 — Buscar pedidos

- **Objetivo:** filtrar los pedidos propios por su nombre.
- **Actor:** Cliente.
- **Precondición:** sesión iniciada y acceso al listado de pedidos (CU-06).
- **Flujo principal:** introduce un texto; el sistema muestra los pedidos propios cuyo nombre contiene ese texto, sin distinguir mayúsculas de minúsculas. Al vaciar la búsqueda vuelve a mostrar el listado completo de sus pedidos.
- **Alternativas:** si no hay coincidencias, se indica expresamente. Si falla una consulta al servidor, se informa del error.
- **Resultado:** listado filtrado sin modificar pedidos ni consultar los de otros clientes.

### CU-08 — Modificar pedido

- **Objetivo:** corregir los datos o los servicios de un pedido propio.
- **Actor:** Cliente.
- **Precondiciones:** sesión iniciada y pedido existente que pertenece al cliente.
- **Flujo principal:**
  1. Selecciona editar desde un pedido consultado en CU-06.
  2. El sistema muestra los datos actuales y los servicios seleccionados junto con los disponibles (CU-04).
  3. Modifica los campos y/o la selección de servicios y solicita guardar.
  4. El sistema valida los datos y actualiza el pedido y sus asociaciones en una transacción.
  5. Muestra los datos actualizados.
- **Alternativas:** cancelar conserva los datos anteriores. No se permite guardar sin servicios. Si el pedido ya no existe, pertenece a otro cliente, algún servicio no existe o falla el guardado, se informa y no se confirma una actualización parcial.
- **Resultado:** pedido actualizado conservando su identificador y su cliente propietario.

### CU-09 — Eliminar pedido

- **Objetivo:** borrar un pedido propio.
- **Actor:** Cliente.
- **Precondiciones:** sesión iniciada y pedido existente que pertenece al cliente.
- **Flujo principal:**
  1. Selecciona eliminar desde un pedido consultado en CU-06.
  2. El sistema solicita confirmación indicando qué pedido se eliminará.
  3. El cliente confirma y el sistema elimina el pedido y sus asociaciones.
  4. Informa del resultado y actualiza el listado.
- **Alternativas:** cancelar conserva el pedido. Si ya no existe, pertenece a otro cliente o falla la eliminación, se informa del problema sin mostrar un éxito falso.
- **Resultado:** pedido eliminado; se conservan el cliente y los servicios del catálogo.

### CU-10 — Consultar ayuda

- **Objetivo:** entender el contenido de LocalPixel y cómo utilizar sus funciones.
- **Actor:** Visitante o Cliente.
- **Precondición:** ninguna.
- **Flujo principal:** abre Ayuda desde la navegación y consulta las instrucciones de registro, acceso, pedidos, selección de servicios y búsqueda.
- **Alternativas:** si la dirección solicitada no existe, se ofrece la página de ruta no encontrada con un enlace para volver al inicio.
- **Resultado:** instrucciones consultadas sin modificar datos.

### Reglas comunes

- Las operaciones de consulta, búsqueda, modificación y eliminación solo permiten acceder a pedidos del cliente identificado. Esta comprobación debe realizarla el servidor, no únicamente la interfaz.
- La sesión debe comprobarse antes de operar. Si ha caducado, se solicita iniciar sesión sin ejecutar la operación pendiente automáticamente.
- Se aplican las longitudes y validaciones documentadas en los apartados 4 y 5.
- Los errores deben permitir comprender si la operación se ha realizado; no se confirma un guardado que ha fallado.
- El CRUD de pedidos será la referencia funcional para la aplicación Android y para la integración web. La distribución concreta de pantallas y actividades se definirá en la fase de diseño.

### Situación actual de la web

| Elemento | Situación actual |
|---|---|
| Registro y acceso | Creación de cuentas en MySQL, validación de credenciales, sesión mediante cookie y cierre de sesión. |
| Nuevo pedido | El formulario consulta el catálogo y guarda el pedido y los servicios seleccionados mediante la API. |
| Consulta de servicios y pedidos | El formulario carga el catálogo y Mis pedidos muestra los pedidos del cliente con sus servicios. |
| Búsqueda de pedidos | Mis pedidos permite filtrar por nombre a través de la API. |
| Edición y borrado | Integrados en Mis pedidos con precarga de datos, validación de servicios y confirmación de eliminación. |
| Ayuda | Explica registro, acceso, pedidos, búsqueda, edición, eliminación y apariencia. |

El catálogo se carga con el esquema inicial. Para una instalación anterior, se aplica una sola vez [001_catalogo_servicios.sql](database/001_catalogo_servicios.sql) con la API parada. La migración conserva los tipos de página de los pedidos anteriores como servicios asociados.

## 8. ORM con Java, Spring Boot e Hibernate

Abre [backend/pom.xml](backend/pom.xml) como proyecto Maven en IntelliJ IDEA. Se usa Spring Boot 4.1.2 con el JDK 27 instalado y compilación para Java 17.

| Clase | Tabla | Mapeo |
|---|---|---|
| `Cliente` | `cliente` | Identificador autoincremental, nombre, correo y hash de contraseña. |
| `Pedido` | `pedido` | Referencia a `Cliente` por `cliente_id` mediante `@ManyToOne`. |
| `Servicio` | `servicio` | Identificador autoincremental y nombre del servicio. |
| `PedidoServicio` | `pedido_servicio` | Clave compuesta `PedidoServicioId` con `@EmbeddedId`. Las referencias a `Pedido` y `Servicio` usan `@ManyToOne` y comparten las columnas de la clave mediante `@MapsId`. |

Para iniciar la API, arranca MySQL en Laragon y ejecuta `LocalPixelApplication` con `LOCALPIXEL_DB_USER` y, si corresponde, `LOCALPIXEL_DB_PASSWORD` en las variables de entorno de IntelliJ. La URL de MySQL predeterminada apunta a `localpixel` en `127.0.0.1:3306`. Se puede ajustar con `LOCALPIXEL_DB_URL`. Hibernate usa `ddl-auto=validate` para comprobar las tablas y columnas. Tras el arranque, la API queda disponible en `http://127.0.0.1:8080` hasta que pulses Stop en IntelliJ.

## 9. Contrato de la API de pedidos para PGV

Se proponen tres rutas. Las dos primeras cubren el CRUD y la tercera permite consultar los servicios que se pueden incluir en cada pedido.

| Método y ruta | Operación | Respuesta correcta |
|---|---|---|
| `GET /api/pedidos` | Listar los pedidos propios. El parámetro opcional `nombre` filtra por texto contenido en el nombre, sin distinguir mayúsculas. | `200` con una lista, vacía si no hay resultados. |
| `POST /api/pedidos` | Crear un pedido con sus servicios. | `201` con el pedido creado y su ruta en la cabecera `Location`. |
| `GET /api/pedidos/{id}` | Consultar un pedido propio y sus servicios. | `200` con el pedido. |
| `PUT /api/pedidos/{id}` | Sustituir los datos editables y la selección de servicios del pedido. | `200` con el pedido actualizado. |
| `DELETE /api/pedidos/{id}` | Eliminar un pedido propio y sus asociaciones. | `204` sin cuerpo. |
| `GET /api/servicios` | Listar los servicios disponibles. | `200` con una lista de identificadores y nombres. |

POST y PUT reciben los mismos campos JSON. Los textos obligatorios deben contener algún carácter distinto de espacios y respetar las longitudes del modelo.

| Campo | Validación |
|---|---|
| `nombre` | Obligatorio, hasta 100 caracteres. |
| `dominioDeseado` | Obligatorio, hasta 253 caracteres. |
| `descripcion` | Obligatoria, hasta 1000 caracteres. |
| `servicioIds` | Lista con al menos un identificador entero positivo. Todos deben existir y no se admiten duplicados. |

Las respuestas de pedido contienen `id`, `nombre`, `dominioDeseado`, `descripcion` y una lista `servicios` con el `id` y el `nombre` de cada servicio incluido.

- El servidor obtiene el cliente de la sesión. Devuelve `401` si la sesión falta o ha caducado.
- Un identificador de pedido inválido, un JSON incorrecto o campos que incumplan las reglas reciben `400`. El error debe indicar el motivo y, cuando corresponda, el campo afectado.
- Si el pedido no existe o pertenece a otro cliente, se devuelve `404`.
- POST y PUT guardan el pedido y la selección de servicios en una misma transacción. DELETE elimina las asociaciones mediante la regla ya definida en MySQL y conserva los servicios del catálogo.

El diseño usa tres rutas distintas y seis combinaciones de método y ruta. Queda por confirmar cómo cuenta el profesorado los «dos o tres endpoints» de PGV.

Las tres rutas anteriores están implementadas. `POST /api/sesion/registro` recibe `nombre`, `correo`, `password` y `confirmacion`. Devuelve `201` al crear la cuenta, `400` si los campos son inválidos y `409` si el correo ya existe. La contraseña debe tener al menos ocho caracteres y ocupar como máximo 72 bytes en UTF-8 por el límite de BCrypt. En MySQL se guarda el hash.

Después del registro, `POST /api/sesion` recibe `correo` y `password`. Responde `204` y establece la cookie `JSESSIONID`, que debe conservarse en las siguientes peticiones. `DELETE /api/sesion` cierra la sesión y responde `204`.

Se probó por HTTP contra MySQL el ciclo completo de un pedido, la búsqueda, la validación de servicios y el aislamiento entre dos clientes. Los registros temporales se retiraron al terminar.

## 10. Manual de instalación

### Requisitos

| Parte | Software |
|---|---|
| Proyecto | Git y acceso a los dos repositorios de GitHub. |
| Base de datos | Laragon con MySQL. Se ha probado con MySQL 8.4.3. |
| Backend | IntelliJ IDEA, Maven y un JDK. Se ha probado con JDK 27 y el proyecto compila para Java 17. |
| Web | Node.js 20.9 o posterior y npm. |
| Android | Android Studio, SDK de Android API 37 y un emulador. El Gradle Wrapper del proyecto usa un JDK 25 para su proceso de compilación. |

### 1. Descargar el proyecto

Abre PowerShell en la carpeta donde quieras guardar el proyecto y ejecuta:

```powershell
git clone https://github.com/jooseacostaa/ProyectoInterdisciplinar.git ProyectoInterdi
cd ProyectoInterdi
git clone https://github.com/jooseacostaa/localPixel.git localpixel
```

La carpeta `ProyectoInterdi` quedará con `database`, `backend`, `localpixel` y `android`. Si GitHub solicita acceso, inicia sesión con la cuenta que tiene permiso para consultar los repositorios.

### 2. Preparar MySQL

1. Inicia MySQL desde Laragon.
2. Abre una conexión local en HeidiSQL con tu usuario de MySQL. El puerto predeterminado es `3306`.
3. Abre [database/schema.sql](database/schema.sql) y ejecútalo completo una vez sobre una instalación nueva. El script crea la base `localpixel`, sus cuatro tablas y el catálogo inicial de servicios.
4. Actualiza la lista de bases de datos. Comprueba que aparecen `cliente`, `pedido`, `pedido_servicio` y `servicio`.

![Consulta de MySQL con las cuatro tablas y el catálogo inicial tras ejecutar el esquema](docs/capturas/instalacion-base-datos.png)

### 3. Arrancar el backend

1. En IntelliJ IDEA, abre [backend/pom.xml](backend/pom.xml) como proyecto Maven y espera a que se carguen las dependencias.
2. Abre la configuración de ejecución de `LocalPixelApplication`. En **Environment variables**, establece `LOCALPIXEL_DB_USER` con tu usuario de MySQL. Si el usuario tiene contraseña, añade `LOCALPIXEL_DB_PASSWORD` con su valor.
3. Ejecuta `LocalPixelApplication`. La consola indicará que el servidor escucha en el puerto `8080`. Mantén el backend en marcha mientras utilices la web o Android.

La configuración predeterminada conecta con `jdbc:mysql://127.0.0.1:3306/localpixel`. Si tu MySQL usa otro puerto o nombre de base, indica su URL con `LOCALPIXEL_DB_URL` en la configuración de ejecución.

### 4. Arrancar la web

En una terminal de PowerShell situada en `localpixel`, ejecuta:

```powershell
npm.cmd ci
npm.cmd run dev
```

Abre `http://localhost:3000/` en Chrome y comprueba que aparece el **Panel de control**. Next.js reenvía las peticiones de la web al backend local.

![Salidas de arranque de Spring Boot en el puerto 8080 y Next.js en el puerto 3000](docs/capturas/instalacion-arranque.png)

### 5. Ejecutar Android

1. Abre la carpeta `android` en Android Studio y espera a que termine la sincronización de Gradle. Instala la plataforma Android API 37 desde **SDK Manager** si se solicita.
2. En **Device Manager**, inicia un dispositivo virtual. Selecciona el módulo `app` y pulsa **Run** para instalar y abrir la versión de depuración.
3. Comprueba que aparece la pantalla de acceso. Si Android solicita permiso de red local al iniciar sesión o registrarte, concédelo para que el emulador pueda conectarse al backend del equipo.

La app usa `http://10.0.2.2:8080/api` para acceder al backend desde el emulador. Si la conexión falla, comprueba que MySQL y `LocalPixelApplication` estén en ejecución.

<img src="docs/capturas/android-acceso.png" width="300" alt="LocalPixel abierto en el emulador Android con campos de correo y contraseña y botones de acceso y registro" />

## 11. Manual de usuario

### 1. Crear una cuenta y acceder

- En la **web**, abre **Iniciar sesión → Crear cuenta**. Escribe tu nombre, correo y una contraseña de al menos ocho caracteres. Repite la contraseña, pulsa **Crear cuenta** e inicia sesión cuando aparezca la confirmación.
- En **Android**, pulsa **Crear cuenta** en la pantalla de acceso y rellena los mismos datos. Tras el alta, inicia sesión con el correo y la contraseña.

La misma cuenta permite acceder a los pedidos desde ambas aplicaciones. Las capturas de este manual usan datos de ejemplo.

![Pantalla web de registro de LocalPixel con los campos obligatorios](docs/capturas/web-registro.png)

### 2. Crear un pedido

- En la **web**, abre **Comprar página**. Rellena el nombre del pedido, el dominio deseado y la descripción. Selecciona al menos un servicio. Pulsa **Continuar**, comprueba la selección y pulsa **Confirmar** para guardar. La página muestra «Pedido guardado correctamente».
- En **Android**, abre **Mis pedidos → Nuevo pedido**. Rellena los campos, selecciona uno o varios servicios y pulsa **Guardar pedido**. Al guardarse, vuelves al listado.

![Confirmación de un pedido web con los servicios Tienda online y Portfolio](docs/capturas/web-confirmar-pedido.png)

### 3. Consultar, buscar, editar y eliminar pedidos

| Acción | Web | Android |
|---|---|---|
| Consultar | Abre **Mis pedidos** para ver el dominio, la descripción y los servicios de cada pedido. | Abre **Mis pedidos**. Pulsa **Actualizar listado** si has hecho cambios desde la web. |
| Buscar | Escribe parte del nombre y pulsa **Buscar**. Pulsa **Limpiar búsqueda** para recuperar el listado completo. | Consulta los pedidos en el listado. |
| Editar | Pulsa **Editar** en el pedido, modifica sus datos y confirma el guardado. | Pulsa **Editar pedido** y después **Guardar pedido**. |
| Eliminar | Pulsa **Eliminar** y comprueba el nombre en el diálogo antes de confirmar. | Pulsa **Eliminar pedido** y confirma en el diálogo. |

![Mis pedidos en la web, filtrado por nombre, con un resultado y sus acciones de edición y borrado](docs/capturas/web-buscar-pedido.png)

### 4. Cerrar sesión y consultar la ayuda

Pulsa **Cerrar sesión** en el aviso de la web o en **Mis pedidos** de Android. En la web, **Ayuda** explica cómo usar los pedidos y qué hacer si se pierde la conexión. Para cambiar el tema, abre **Configuración** y marca o desmarca **Modo oscuro**.
