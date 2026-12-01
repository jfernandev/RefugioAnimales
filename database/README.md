# Inicialización de datos MongoDB

`init.js` prepara datos de ejemplo para la aplicación GestionRefugios en la base de datos `gestion_refugios`. Crea, si faltan, las colecciones `animales`, `adoptantes`, `adopciones` y `refugio`, y carga ejemplos con los mismos nombres de campos que utilizan los DAO Java.

Los ejemplos incluyen:

- Cuatro animales en estados `Adoptado`, `Disponible` y `Tratamiento`, con historiales médicos embebidos.
- Tres adoptantes con preferencias embebidas.
- Una adopción aprobada con dos seguimientos, una solicitud pendiente y una rechazada.
- Un documento con los datos del refugio.

Las referencias de adopciones a animales y adoptantes se guardan como valores BSON `ObjectId`. Las fechas se guardan como BSON Date. Los `_id` de los ejemplos son valores fijos y las escrituras utilizan `replaceOne` con `upsert: true`, de modo que repetir la ejecución actualiza los ejemplos en vez de insertar duplicados.

**La colección `refugio` debe contener un único documento.** El DAO Java consulta el primer documento de esa colección, por lo que, si hay varios, no se garantiza que la aplicación utilice el documento de ejemplo. El script crea o reemplaza su documento de refugio, pero conserva los demás documentos existentes; antes de usar la aplicación, comprueba que la colección tenga solo el documento de ejemplo.

## Requisitos

- MongoDB Community Server en ejecución y accesible en `localhost:27017`, la dirección configurada en `ConexionMongoDB.java`.
- `mongosh` instalado y disponible en el terminal.
- Acceso de escritura a la base de datos `gestion_refugios`.

No se necesita instalar dependencias Maven para ejecutar el script.

## Ejecución

Desde la raíz del repositorio, ejecuta:

```bash
mongosh "mongodb://localhost:27017" --file database/init.js
```

El script selecciona explícitamente `gestion_refugios`; no ejecuta `dropDatabase`, `drop`, `deleteMany` ni elimina documentos existentes.

## Comprobar los datos

Al finalizar, el script imprime el número total de documentos de cada colección. Para inspeccionar los ejemplos desde `mongosh` (los filtros por `_id` permiten comprobar los documentos del script aunque haya otros datos en las colecciones):

```javascript
use gestion_refugios
db.animales.find({ _id: { $in: [
  ObjectId("650000000000000000000001"),
  ObjectId("650000000000000000000002"),
  ObjectId("650000000000000000000003"),
  ObjectId("650000000000000000000004")
] } })
db.adoptantes.find({ _id: { $in: [
  ObjectId("660000000000000000000001"),
  ObjectId("660000000000000000000002"),
  ObjectId("660000000000000000000003")
] } })
db.adopciones.find({ _id: { $in: [
  ObjectId("670000000000000000000001"),
  ObjectId("670000000000000000000002"),
  ObjectId("670000000000000000000003")
] } })
db.refugio.find({ _id: ObjectId("680000000000000000000001") })
db.refugio.countDocuments()
```

Las tres primeras consultas deben mostrar cuatro animales, tres adoptantes y tres adopciones. La consulta de refugio debe mostrar el documento de ejemplo y `countDocuments()` debe devolver `1` para cumplir el requisito del DAO.

Para comprobar específicamente referencias, estados y registros embebidos:

```javascript
db.adopciones.find({}, {
  _id: 1,
  animalId: 1,
  adoptanteId: 1,
  estado: 1,
  seguimiento: 1
})

db.animales.find({}, { _id: 1, nombre: 1, estado: 1, historialMedico: 1 })
db.adoptantes.find({}, { _id: 1, dni: 1, preferencias: 1 })
```

## Reejecución y limitaciones

El script utiliza `_id` fijos, **reservados para estos datos de ejemplo**. Al ejecutarlo de nuevo, reemplaza únicamente documentos que tengan esos mismos identificadores; no duplica los datos de ejemplo ni modifica documentos con otros `_id`. **Si un documento ajeno ya utiliza uno de los `_id` reservados, será reemplazado.** Revisa los identificadores antes de ejecutar el script en una base de datos con datos propios.

El DAO del refugio consulta el primer documento de `refugio`. El script no elimina documentos adicionales de esa colección, así que si ya contiene otros, la aplicación puede utilizar uno distinto al de ejemplo y la colección no cumplirá el requisito de documento único. Comprueba y resuelve ese caso manualmente antes de ejecutar la aplicación; el script no borra datos existentes.

El script crea las colecciones si no existen, pero no instala MongoDB, no configura usuarios ni permisos y no inicializa datos mediante otra herramienta.
