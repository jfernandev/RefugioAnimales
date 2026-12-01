# GestionRefugios

Aplicación académica de consola para gestionar la información y las operaciones principales de un refugio de animales. El proyecto está desarrollado en Java y utiliza MongoDB para almacenar los datos.

## Objetivo

Gestionar animales, adoptantes y solicitudes de adopción, manteniendo sus historiales asociados. La aplicación también permite consultar los datos del refugio y metadatos de MongoDB, así como exportar información a JSON y XML.

## Tecnologías

- Java 21
- Maven
- MongoDB Community Server
- MongoDB Java Driver Sync 5.6.1
- Jackson Databind 2.20.1 para exportaciones JSON
- JUnit Jupiter 5.12.2 y Mockito 5.24.0 para pruebas
- IntelliJ IDEA

La dependencia `slf4j-simple` 2.0.17 proporciona la implementación de logging utilizada por el driver.

## Funcionalidades

- Alta, consulta, modificación y eliminación de animales.
- Historial médico de animales.
- Alta, consulta, modificación y eliminación de adoptantes.
- Comprobación de DNI/NIE duplicados al registrar o modificar adoptantes.
- Preferencias de adopción de los adoptantes.
- Registro, consulta, modificación, aprobación, rechazo y eliminación de solicitudes de adopción.
- Seguimiento de adopciones aprobadas.
- Consulta y modificación de los datos del refugio.
- Consulta y exportación de metadatos de la base de datos, colecciones, recuento de documentos e índices.
- Exportación a JSON y XML de animales, adoptantes y adopciones.
- Validación de datos de entrada desde la consola, incluidos identificadores MongoDB, enteros y fechas.

## Estructura del repositorio

El repositorio contiene el proyecto Maven dentro de la carpeta `RefugioAnimales/`:

```text
.
├── README.md
├── database/
│   ├── init.js
│   └── README.md
└── RefugioAnimales/
    ├── pom.xml
    └── src/
        ├── main/java/com/gestionrefugios/
        │   ├── App.java
        │   ├── dao/
        │   ├── menu/
        │   ├── modelo/
        │   ├── servicios/
        │   └── utilidades/
        └── test/java/
```

### Paquetes principales

- `com.gestionrefugios.modelo`: modelos de animales, adoptantes, adopciones, refugio y registros embebidos.
- `com.gestionrefugios.dao`: acceso a las colecciones MongoDB y conversión entre documentos BSON y modelos.
- `com.gestionrefugios.servicios`: reglas de negocio y coordinación de operaciones.
- `com.gestionrefugios.menu`: menús de consola para las distintas áreas.
- `com.gestionrefugios.utilidades`: conexión, entrada por teclado y exportación JSON/XML.
- `src/test/java`: pruebas automatizadas de servicios y la prueba existente de la aplicación.

## Modelo de datos de MongoDB

La aplicación se conecta a la base de datos `gestion_refugios`. Los DAO utilizan las siguientes colecciones:

### `animales`

Cada documento almacena `_id` (`ObjectId`), nombre, especie, raza, edad, sexo, descripción, fecha de ingreso y estado. `historialMedico` es una lista embebida de registros con fecha, descripción, tratamiento y observaciones.

Los estados admitidos por el servicio son `Disponible`, `Reservado`, `Adoptado` y `Tratamiento`.

### `adoptantes`

Cada documento almacena `_id`, DNI/NIE, nombre, apellidos, teléfono, dirección, correo electrónico y fecha de registro. `preferencias` es una lista embebida con especie, tamaño y edad máxima.

### `adopciones`

Cada documento almacena `_id`, `animalId`, `adoptanteId`, fechas de solicitud y resolución, estado y observaciones. `animalId` y `adoptanteId` son referencias mediante `ObjectId` a documentos de `animales` y `adoptantes`; no son documentos embebidos. `seguimiento` es una lista embebida de registros con fecha, descripción y observaciones.

Los estados de las solicitudes utilizados por los servicios son `Pendiente`, `Aprobada` y `Rechazada`. Al aprobar una solicitud, el servicio actualiza el estado del animal a `Adoptado`.

### `refugio`

Almacena los datos del refugio: `_id`, nombre, fecha de apertura, dirección, CIF, teléfono y correo electrónico. El DAO consulta el primer documento de esta colección y permite modificarlo. El script `database/init.js` crea o actualiza un documento de ejemplo; para que la aplicación utilice ese documento sin ambigüedad, la colección debe contener solo un documento. El script no elimina documentos adicionales.

### Metadatos

El menú de metadatos consulta las colecciones que existen en la base de datos y muestra su número de documentos e índices. No utiliza una colección adicional para guardar los metadatos.

MongoDB no aplica relaciones de clave foránea entre estas colecciones. Las referencias y reglas de integridad se comprueban en los servicios de la aplicación.

## Requisitos previos

- JDK 21.
- Maven instalado y disponible como comando `mvn`.
- MongoDB Community Server instalado y en ejecución en el equipo local.
- IntelliJ IDEA para seguir los pasos de ejecución indicados abajo.

## Instalar y configurar MongoDB

1. Instala MongoDB Community Server siguiendo la documentación oficial de MongoDB para tu sistema operativo.
2. Inicia el servicio local de MongoDB.
3. Comprueba que el servidor escucha en `localhost:27017`.
4. No es necesario crear manualmente la base de datos para iniciar la aplicación: MongoDB crea la base de datos y las colecciones cuando se escriben los primeros datos. Para cargar datos de ejemplo, sigue los pasos de la sección siguiente.

La aplicación utiliza esta URI de conexión, definida en `ConexionMongoDB.java`:

```text
mongodb://localhost:27017
```

El nombre de base de datos configurado en la misma clase es:

```text
gestion_refugios
```

### Cargar datos de ejemplo

El repositorio incluye `database/init.js`, que crea las colecciones necesarias si faltan y carga ejemplos de animales, adoptantes, adopciones y datos del refugio. Para ejecutarlo se necesita tener `mongosh` instalado y MongoDB accesible en `localhost:27017`.

Desde la raíz del repositorio:

```bash
mongosh "mongodb://localhost:27017" --file database/init.js
```

El script utiliza `_id` fijos y `replaceOne` con `upsert: true`: al repetirlo, reemplaza documentos que coincidan con esos identificadores. Estos IDs están reservados para los ejemplos; comprueba que no pertenezcan a tus propios datos antes de ejecutarlo. No borra documentos. En particular, si `refugio` ya tiene documentos adicionales, el script los conserva: revisa la colección y deja únicamente el documento de ejemplo para que el DAO no consulte otro refugio. Consulta `database/README.md` para los detalles y las instrucciones de comprobación.

## Abrir y ejecutar en IntelliJ IDEA

1. Clona el repositorio o abre una copia local:

   ```bash
   git clone https://github.com/jfernandev/RefugioAnimales.git
   ```

2. En IntelliJ IDEA, abre el archivo Maven `RefugioAnimales/pom.xml` (la carpeta Maven está dentro de la raíz del repositorio).
3. Selecciona un JDK 21 para el proyecto y permite que IntelliJ importe las dependencias de Maven.
4. Inicia MongoDB Community Server en `localhost:27017`.
5. Ejecuta `com.gestionrefugios.App`, ubicado en `RefugioAnimales/src/main/java/com/gestionrefugios/App.java`.

La conexión a MongoDB se cierra automáticamente al salir de la aplicación.

### Ejecutar mediante Maven

Con MongoDB en ejecución, abre un terminal en la carpeta `RefugioAnimales/` y ejecuta:

```bash
mvn exec:java -Dexec.mainClass=com.gestionrefugios.App
```

Maven puede necesitar descargar el plugin `exec` la primera vez. Para compilar y ejecutar las pruebas sin iniciar la aplicación, usa `mvn test` en esa misma carpeta.

## Ejecutar las pruebas

Desde IntelliJ IDEA, ejecuta las clases de prueba de `RefugioAnimales/src/test/java`, o usa Maven desde la carpeta `RefugioAnimales/`:

```bash
mvn test
```

Las pruebas de servicios usan DAO simulados con Mockito y no necesitan conectarse a una base de datos MongoDB real. También se conserva `AppTest`, una prueba básica de la aplicación.

## Exportaciones JSON y XML

Los menús de animales, adoptantes y adopciones ofrecen exportación a ambos formatos. Los archivos se guardan en el directorio de trabajo de la aplicación:

- JSON: `animales.json`, `adoptantes.json` y `adopciones.json`.
- XML: `animales.xml`, `adoptantes.xml` y `adopciones.xml`.

Las exportaciones incluyen los datos anidados implementados: historial médico, preferencias y seguimiento. En JSON, los `ObjectId` se serializan como texto y las fechas como valores legibles, no como marcas temporales numéricas. XML se genera con StAX; los identificadores se escriben como texto y las fechas usan el formato `dd/MM/yyyy`.

El menú de metadatos también exporta `metadatos.json` y `metadatos.xml`.

## Git y repositorio

- Repositorio: [jfernandev/RefugioAnimales](https://github.com/jfernandev/RefugioAnimales)
- Rama principal observada: `main`
- Carpeta del proyecto Maven: `RefugioAnimales/`

El `README.md` está en la raíz del repositorio; el código, `pom.xml` y los tests están dentro de `RefugioAnimales/`.
