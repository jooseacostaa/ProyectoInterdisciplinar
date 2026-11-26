# LocalPixel

Proyecto interdisciplinar de 2º de Desarrollo de Aplicaciones Multiplataforma, realizado por José Acosta.

LocalPixel es una aplicación para solicitar la creación de páginas web para pequeñas empresas y profesionales. El cliente puede elegir servicios, describir la web que necesita y gestionar sus pedidos desde la web o desde Android. Las dos aplicaciones utilizan la misma API y base de datos.

## Funcionalidades

- Registro, inicio y cierre de sesión.
- Creación, consulta, modificación y eliminación de pedidos propios.
- Selección de uno o varios servicios por pedido: Sitio corporativo, Tienda online y Portfolio.
- Búsqueda de pedidos por nombre en la web.
- Ayuda y cambio de apariencia en la web.

Cada pedido contiene un nombre, un dominio deseado, una descripción y los servicios seleccionados. El dominio es una preferencia del cliente; indicarlo en el pedido no implica registrarlo ni comprobar su disponibilidad.

## Tecnologías

| Parte | Tecnologías |
|---|---|
| Web | React, Next.js, TypeScript y Tailwind CSS. |
| Backend | Java, Spring Boot, Spring Data JPA e Hibernate. |
| Base de datos | MySQL con tablas InnoDB. |
| Android | Kotlin, XML Views, Jetpack Compose, ViewModel y StateFlow. |

## Organización del proyecto

| Carpeta | Contenido |
|---|---|
| `backend/` | API REST, validaciones y entidades del ORM. |
| `android/` | Aplicación Android con las pantallas de acceso, listado y formulario de pedido. |
| `database/` | Esquema SQL y migración del catálogo de servicios. |
| `docs/` | Manuales y capturas de la aplicación. |
| `localpixel/` | Frontend web, descargado desde su propio repositorio. |

La web se mantiene en el [repositorio de LocalPixel](https://github.com/jooseacostaa/localPixel). Este repositorio contiene el backend, Android, la base de datos y la documentación general.

## Instalación

El proyecto se ejecuta en local. El entorno utilizado es Windows con Laragon, IntelliJ IDEA, Android Studio y Node.js.

| Componente | Requisitos |
|---|---|
| Descarga | Git y acceso a los dos repositorios. |
| Base de datos | MySQL; se ha utilizado la versión 8.4.3 de Laragon. |
| Backend | Maven y un JDK configurado en IntelliJ. Se ha utilizado JDK 27; el proyecto compila para Java 17. |
| Web | Node.js 20.9 o posterior y npm. |
| Android | SDK de Android API 37, un emulador y JDK 25 para Gradle. |

### Descargar los repositorios

Desde PowerShell, en la carpeta donde quieras guardar el proyecto:

```powershell
git clone https://github.com/jooseacostaa/ProyectoInterdisciplinar.git ProyectoInterdi
cd ProyectoInterdi
git clone https://github.com/jooseacostaa/localPixel.git localpixel
```

### Preparar MySQL

1. Inicia MySQL desde Laragon y abre una conexión en HeidiSQL.
2. Ejecuta [database/schema.sql](database/schema.sql) sobre una instalación nueva. El script crea la base `localpixel`, sus cuatro tablas y los tres servicios iniciales.
3. Comprueba que aparecen `cliente`, `pedido`, `servicio` y `pedido_servicio`.

El esquema se importa una sola vez. Para una base antigua que todavía contiene el campo `tipo_pagina`, la migración [001_catalogo_servicios.sql](database/001_catalogo_servicios.sql) conserva esos datos como servicios asociados. Se aplica únicamente a ese esquema anterior, con la API parada.

### Iniciar el backend

1. Abre [backend/pom.xml](backend/pom.xml) como proyecto Maven en IntelliJ IDEA.
2. En la configuración de ejecución de `LocalPixelApplication`, añade las variables de entorno de conexión.
3. Ejecuta `LocalPixelApplication` y mantén el proceso en marcha.

| Variable | Uso |
|---|---|
| `LOCALPIXEL_DB_USER` | Usuario de MySQL. Obligatoria. |
| `LOCALPIXEL_DB_PASSWORD` | Contraseña del usuario, si tiene una. |
| `LOCALPIXEL_DB_URL` | URL JDBC si cambia la conexión predeterminada: `jdbc:mysql://127.0.0.1:3306/localpixel`. |

El backend escucha en `http://127.0.0.1:8080`. Hibernate utiliza `ddl-auto=validate`, por lo que el esquema debe existir antes del arranque.

### Iniciar la web

En otra terminal, desde la carpeta `ProyectoInterdi`:

```powershell
cd localpixel
npm.cmd ci
npm.cmd run dev
```

Abre [http://localhost:3000](http://localhost:3000). Next.js reenvía las peticiones de la web al backend local. Si el backend utiliza otra dirección, define `LOCALPIXEL_API_URL` antes de iniciar la web.

### Ejecutar Android

Abre `android/` en Android Studio, sincroniza Gradle e instala la plataforma API 37 si se solicita. Inicia un emulador y ejecuta el módulo `app` en modo de depuración. Si se solicita permiso de red local al acceder, concédelo.

La aplicación se conecta a `http://10.0.2.2:8080/api`, que permite acceder al backend del ordenador desde el emulador. MySQL y el backend deben estar en ejecución para utilizar la web o Android.

## Modelo de datos

Un cliente puede realizar varios pedidos y cada pedido pertenece a un único cliente. A su vez, un pedido incluye uno o varios servicios, y un servicio puede aparecer en distintos pedidos. Esta relación N:M se resuelve mediante la tabla `pedido_servicio`.

Los diagramas editables están en los siguientes archivos:

- [Modelo entidad-relación](Entidad-Relacion.drawio).
- [Modelo UML](Modelo-UML.drawio).
- [Modelo relacional](Modelo-Relacional.drawio).

### Campos y claves

Todos los campos son obligatorios (`NOT NULL`). Los identificadores de `cliente`, `pedido` y `servicio` son autoincrementales.

| Tabla | Campo | Tipo | Clave o restricción |
|---|---|---|---|
| `cliente` | `id` | INT | PK, AUTO_INCREMENT. |
| `cliente` | `nombre` | VARCHAR(80) | Nombre del cliente. |
| `cliente` | `correo` | VARCHAR(254) | UNIQUE; utilizado para iniciar sesión. |
| `cliente` | `password_hash` | VARCHAR(255) | Hash de la contraseña generado con BCrypt. |
| `pedido` | `id` | INT | PK, AUTO_INCREMENT. |
| `pedido` | `cliente_id` | INT | FK a `cliente.id`. |
| `pedido` | `nombre` | VARCHAR(100) | Nombre que identifica el pedido para el cliente. |
| `pedido` | `dominio_deseado` | VARCHAR(253) | Dominio solicitado. |
| `pedido` | `descripcion` | VARCHAR(1000) | Descripción de la web solicitada. |
| `servicio` | `id` | INT | PK, AUTO_INCREMENT. |
| `servicio` | `nombre` | VARCHAR(100) | UNIQUE; nombre del servicio. |
| `pedido_servicio` | `pedido_id` | INT | PK compuesta y FK a `pedido.id`. |
| `pedido_servicio` | `servicio_id` | INT | PK compuesta y FK a `servicio.id`. |

La clave compuesta de `pedido_servicio` evita que un servicio se repita dentro del mismo pedido. Al eliminar un pedido, MySQL borra sus asociaciones mediante `ON DELETE CASCADE`. Los clientes con pedidos y los servicios asociados están protegidos con `ON DELETE RESTRICT`.

El esquema utiliza `utf8mb4_unicode_ci` para las comparaciones de texto. El correo y el nombre de servicio son únicos según esa intercalación.

### Mapeo ORM

| Entidad | Tabla | Mapeo |
|---|---|---|
| `Cliente` | `cliente` | Identificador autoincremental, nombre, correo y hash de contraseña. |
| `Pedido` | `pedido` | Relación `@ManyToOne` con `Cliente` mediante `cliente_id`. |
| `Servicio` | `servicio` | Identificador autoincremental y nombre. |
| `PedidoServicio` | `pedido_servicio` | Clave compuesta con `@EmbeddedId` y relaciones `@ManyToOne` con `Pedido` y `Servicio`, enlazadas mediante `@MapsId`. |

`PedidoServicioId` contiene los dos identificadores de la clave compuesta. Las entidades se encuentran en [backend/src/main/java/es/localpixel/modelo](backend/src/main/java/es/localpixel/modelo).

La creación y modificación de un pedido y de sus asociaciones se realizan dentro de una transacción. El backend valida los campos, comprueba que los servicios existen y exige al menos uno por pedido.

## Casos de uso

El [diagrama de casos de uso](Casos-de-Uso.drawio) representa a Visitante y Cliente. Son las situaciones de una persona antes y después de iniciar sesión, respectivamente.

| ID | Caso de uso | Actor | Funcionamiento |
|---|---|---|---|
| CU-01 | Registrarse | Visitante | Introduce nombre, correo, contraseña y confirmación. Se validan los datos y se crea la cuenta. Si el correo está registrado o los campos son incorrectos, se informa del error. El registro no inicia sesión automáticamente. |
| CU-02 | Iniciar sesión | Visitante | Introduce correo y contraseña. Si las credenciales son correctas, se establece la sesión y se accede a los pedidos propios; si no, se muestra un error. |
| CU-03 | Cerrar sesión | Cliente | Solicita salir y el servidor invalida la sesión. Los pedidos se conservan y es necesario volver a identificarse para gestionarlos. |
| CU-04 | Consultar servicios | Cliente | Al abrir el formulario de pedido, se carga el catálogo desde la API. Si no puede cargarse o está vacío, se informa del problema y no se permite completar el pedido. |
| CU-05 | Crear pedido | Cliente | Introduce los datos y selecciona servicios. En la web revisa la selección antes de confirmar; en Android pulsa Guardar pedido. El pedido y sus asociaciones se guardan juntos. Si falla la validación, se muestran los errores. |
| CU-06 | Consultar pedidos | Cliente | Accede al listado de sus pedidos, donde se muestran los datos y servicios de cada uno. Si no tiene pedidos, se indica que el listado está vacío. |
| CU-07 | Buscar pedidos en la web | Cliente | Escribe todo o parte del nombre y ejecuta la búsqueda. Puede limpiar el filtro para recuperar el listado completo. Si no hay coincidencias, se indica en pantalla. |
| CU-08 | Modificar pedido | Cliente | Abre un pedido propio, cambia sus datos o servicios y guarda. La actualización se valida y se realiza en una transacción. Cancelar conserva los datos anteriores. |
| CU-09 | Eliminar pedido | Cliente | Selecciona un pedido y confirma el borrado en el diálogo que muestra su nombre. Se eliminan el pedido y sus asociaciones. Cancelar conserva el pedido. |
| CU-10 | Consultar ayuda en la web | Visitante o Cliente | Abre Ayuda desde la navegación y consulta las instrucciones de uso de la aplicación. |

Crear y modificar un pedido incluyen la consulta de servicios. La sesión iniciada es una precondición de las operaciones del cliente. El servidor comprueba la propiedad del pedido en cada consulta, modificación o borrado.

Si la sesión ha caducado, la aplicación solicita iniciar sesión. Si se pierde la conexión durante un guardado o borrado, se indica que debe consultarse el listado antes de repetir la operación.

## API REST

La API recibe y devuelve datos en JSON. Después de iniciar sesión debe conservarse la cookie `JSESSIONID` en las siguientes peticiones.

### Cuenta y sesión

| Método | Ruta | Operación | Respuesta correcta |
|---|---|---|---|
| POST | `/api/sesion/registro` | Crear una cuenta. | 201 |
| POST | `/api/sesion` | Iniciar sesión. | 204 |
| GET | `/api/sesion` | Comprobar que la sesión está activa. | 204 |
| DELETE | `/api/sesion` | Cerrar sesión. | 204 |

El registro recibe `nombre`, `correo`, `password` y `confirmacion`. El nombre admite hasta 80 caracteres y el correo hasta 254. La contraseña debe tener al menos ocho caracteres, no superar 72 bytes en UTF-8 y coincidir con la confirmación. Se almacena su hash, no el texto original. El acceso recibe `correo` y `password`.

### Pedidos y servicios

Estas operaciones requieren una sesión activa. El cliente propietario del pedido se obtiene de la sesión del servidor.

| Método | Ruta | Operación | Respuesta correcta |
|---|---|---|---|
| GET | `/api/pedidos` | Listar pedidos propios. El parámetro opcional `nombre` filtra por parte del nombre, sin distinguir mayúsculas. | 200 |
| POST | `/api/pedidos` | Crear un pedido con sus servicios. | 201 y cabecera `Location`. |
| GET | `/api/pedidos/{id}` | Consultar un pedido propio. | 200 |
| PUT | `/api/pedidos/{id}` | Modificar los datos y servicios de un pedido propio. | 200 |
| DELETE | `/api/pedidos/{id}` | Eliminar un pedido propio. | 204 |
| GET | `/api/servicios` | Consultar el catálogo de servicios. | 200 |

POST y PUT reciben los mismos campos:

| Campo | Validación |
|---|---|
| `nombre` | Texto obligatorio, hasta 100 caracteres. |
| `dominioDeseado` | Texto obligatorio, hasta 253 caracteres. |
| `descripcion` | Texto obligatorio, hasta 1.000 caracteres. |
| `servicioIds` | Lista de enteros positivos, distintos y existentes. Debe contener al menos un servicio. |

Los textos obligatorios no pueden estar vacíos ni contener solo espacios. Las respuestas de pedido incluyen `id`, `nombre`, `dominioDeseado`, `descripcion` y `servicios`, con el identificador y el nombre de cada servicio.

Los errores de validación devuelven `400`, la falta de sesión o las credenciales incorrectas devuelven `401`, un pedido inexistente o ajeno devuelve `404` y un correo ya registrado devuelve `409`. El cuerpo del error incluye `mensaje` y, cuando corresponde, `campo`.

## Manuales

Los manuales incluyen las instrucciones completas y las capturas de funcionamiento.

| Manual | PDF | Versión editable |
|---|---|---|
| Instalación | [Ver PDF](docs/ManualdeInstalacion.pdf) | [HTML](docs/Manual-de-instalacion.html) |
| Usuario | [Ver PDF](docs/ManualdeUsuario.pdf) | [HTML](docs/Manual-de-usuario.html) |

Los PDF se pueden consultar desde GitHub. Para abrir las versiones HTML, descarga el archivo y ábrelo en el navegador.
