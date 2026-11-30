
package com.gestionrefugios.dao;

import com.gestionrefugios.modelo.Adopcion;
import com.gestionrefugios.modelo.SeguimientoAdopcion;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.push;

public class AdopcionDAO {

    private final MongoCollection<Document> coleccion;

    public AdopcionDAO(MongoDatabase database) {
        // Seleccionamos la colección adopciones.
        coleccion = database.getCollection("adopciones");
    }

    // Insertar una adopción en MongoDB.
    public void insertar(Adopcion adopcion) {
        Document documento = convertirADocumento(adopcion);

        coleccion.insertOne(documento);

        // Guardamos el identificador generado por MongoDB.
        adopcion.setId(documento.getObjectId("_id"));
    }

    // Consultar todas las adopciones.
    public List<Adopcion> listarTodas() {
        List<Adopcion> adopciones = new ArrayList<>();

        for (Document documento : coleccion.find()) {
            adopciones.add(convertirAAdopcion(documento));
        }

        return adopciones;
    }

    // Buscar una adopción mediante su identificador.
    public Adopcion buscarPorId(ObjectId id) {
        Document documento = coleccion.find(eq("_id", id)).first();

        if (documento == null) {
            return null;
        }

        return convertirAAdopcion(documento);
    }

    // Consultar las adopciones de un adoptante.
    public List<Adopcion> buscarPorAdoptante(ObjectId adoptanteId) {
        List<Adopcion> adopciones = new ArrayList<>();

        for (Document documento : coleccion.find(eq("adoptanteId", adoptanteId))) {
            adopciones.add(convertirAAdopcion(documento));
        }

        return adopciones;
    }

    // Consultar las adopciones de un animal.
    public List<Adopcion> buscarPorAnimal(ObjectId animalId) {
        List<Adopcion> adopciones = new ArrayList<>();

        for (Document documento : coleccion.find(eq("animalId", animalId))) {
            adopciones.add(convertirAAdopcion(documento));
        }

        return adopciones;
    }

    // Actualizar todos los datos de una adopción.
    public boolean actualizar(Adopcion adopcion) {
        Document documento = convertirADocumento(adopcion);

        // No incluimos el identificador en el documento de sustitución.
        documento.remove("_id");

        return coleccion.replaceOne(
                eq("_id", adopcion.getId()),
                documento
        ).getMatchedCount() > 0;
    }

    // Eliminar una adopción mediante su identificador.
    public boolean eliminar(ObjectId id) {
        return coleccion.deleteOne(eq("_id", id)).getDeletedCount() > 0;
    }

    // Añadir un registro al seguimiento de una adopción.
    public boolean agregarSeguimiento(ObjectId id, SeguimientoAdopcion seguimiento) {

        Document documentoSeguimiento = new Document()
                .append("fecha", seguimiento.getFecha())
                .append("descripcion", seguimiento.getDescripcion())
                .append("observaciones", seguimiento.getObservaciones());

        return coleccion.updateOne(
                eq("_id", id),
                push("seguimiento", documentoSeguimiento)
        ).getMatchedCount() > 0;
    }

    // Consultar el seguimiento de una adopción.
    public List<SeguimientoAdopcion> consultarSeguimiento(ObjectId id) {
        List<SeguimientoAdopcion> seguimientos = new ArrayList<>();

        Document documento = coleccion.find(eq("_id", id)).first();

        if (documento == null) {
            return seguimientos;
        }

        List<Document> registros = documento.getList(
                "seguimiento", Document.class
        );

        if (registros != null) {
            for (Document registro : registros) {

                SeguimientoAdopcion seguimiento = new SeguimientoAdopcion(
                        convertirFecha(registro.get("fecha")),
                        registro.getString("descripcion"),
                        registro.getString("observaciones")
                );

                seguimientos.add(seguimiento);
            }
        }

        return seguimientos;
    }

    // Convertir un objeto Adopcion en un documento BSON.
    private Document convertirADocumento(Adopcion adopcion) {

        List<Document> seguimiento = new ArrayList<>();

        for (SeguimientoAdopcion registro : adopcion.getSeguimiento()) {

            Document documentoSeguimiento = new Document()
                    .append("fecha", registro.getFecha())
                    .append("descripcion", registro.getDescripcion())
                    .append("observaciones", registro.getObservaciones());

            seguimiento.add(documentoSeguimiento);
        }

        Document documento = new Document()
                .append("animalId", adopcion.getAnimalId())
                .append("adoptanteId", adopcion.getAdoptanteId())
                .append("fechaSolicitud", adopcion.getFechaSolicitud())
                .append("fechaResolucion", adopcion.getFechaResolucion())
                .append("estado", adopcion.getEstado())
                .append("observaciones", adopcion.getObservaciones())
                .append("seguimiento", seguimiento);

        if (adopcion.getId() != null) {
            documento.append("_id", adopcion.getId());
        }

        return documento;
    }

    // Convertir un documento BSON en un objeto Adopcion.
    private Adopcion convertirAAdopcion(Document documento) {

        Adopcion adopcion = new Adopcion();

        adopcion.setId(documento.getObjectId("_id"));
        adopcion.setAnimalId(convertirObjectId(documento.get("animalId")));
        adopcion.setAdoptanteId(convertirObjectId(documento.get("adoptanteId")));
        adopcion.setFechaSolicitud(convertirFecha(documento.get("fechaSolicitud")));
        adopcion.setFechaResolucion(convertirFecha(documento.get("fechaResolucion")));
        adopcion.setEstado(documento.getString("estado"));
        adopcion.setObservaciones(documento.getString("observaciones"));

        List<Document> registros = documento.getList(
                "seguimiento", Document.class
        );

        if (registros != null) {
            for (Document registro : registros) {

                SeguimientoAdopcion seguimiento = new SeguimientoAdopcion(
                        convertirFecha(registro.get("fecha")),
                        registro.getString("descripcion"),
                        registro.getString("observaciones")
                );

                adopcion.getSeguimiento().add(seguimiento);
            }
        }

        return adopcion;
    }

    // Convertir un valor de MongoDB en un ObjectId Java.
    private ObjectId convertirObjectId(Object valor) {

        // Si ya es un ObjectId, lo devolvemos directamente.
        if (valor instanceof ObjectId) {
            return (ObjectId) valor;
        }

        // Si está guardado dentro de un documento con $oid.
        if (valor instanceof Document) {

            Document documentoId = (Document) valor;
            String idTexto = documentoId.getString("$oid");

            if (idTexto != null) {
                return new ObjectId(idTexto);
            }
        }

        return null;
    }

    // Convertir un valor de MongoDB en una fecha Java.
    private Date convertirFecha(Object valor) {

        // Si MongoDB ya devuelve una fecha, la utilizamos directamente.
        if (valor instanceof Date) {
            return (Date) valor;
        }

        // Si la fecha está guardada dentro de un documento con $date.
        if (valor instanceof Document) {

            Document documentoFecha = (Document) valor;
            String fechaTexto = documentoFecha.getString("$date");

            if (fechaTexto != null) {
                return Date.from(Instant.parse(fechaTexto));
            }
        }

        return null;
    }
}
