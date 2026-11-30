
package com.gestionrefugios.dao;

import com.gestionrefugios.modelo.Adoptante;
import com.gestionrefugios.modelo.PreferenciaAdopcion;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;

public class AdoptanteDAO {

    private final MongoCollection<Document> coleccion;

    public AdoptanteDAO(MongoDatabase database) {
        // Seleccionamos la colección adoptantes.
        coleccion = database.getCollection("adoptantes");
    }

    // Insertar un adoptante en MongoDB.
    public void insertar(Adoptante adoptante) {
        Document documento = convertirADocumento(adoptante);

        coleccion.insertOne(documento);

        // Guardamos el identificador generado por MongoDB.
        adoptante.setId(documento.getObjectId("_id"));
    }

    // Consultar todos los adoptantes.
    public List<Adoptante> listarTodos() {
        List<Adoptante> adoptantes = new ArrayList<>();

        for (Document documento : coleccion.find()) {
            adoptantes.add(convertirAAdoptante(documento));
        }

        return adoptantes;
    }

    // Buscar un adoptante mediante su identificador.
    public Adoptante buscarPorId(ObjectId id) {
        Document documento = coleccion.find(eq("_id", id)).first();

        if (documento == null) {
            return null;
        }

        return convertirAAdoptante(documento);
    }

    // Buscar un adoptante mediante su DNI.
    public Adoptante buscarPorDni(String dni) {
        Document documento = coleccion.find(eq("dni", dni)).first();

        if (documento == null) {
            return null;
        }

        return convertirAAdoptante(documento);
    }

    // Actualizar todos los datos de un adoptante.
    public boolean actualizar(Adoptante adoptante) {
        Document documento = convertirADocumento(adoptante);

        // No incluimos el identificador en el documento de sustitución.
        documento.remove("_id");

        return coleccion.replaceOne(
                eq("_id", adoptante.getId()),
                documento
        ).getMatchedCount() > 0;
    }

    // Eliminar un adoptante mediante su identificador.
    public boolean eliminar(ObjectId id) {
        return coleccion.deleteOne(eq("_id", id)).getDeletedCount() > 0;
    }

    // Convertir un objeto Adoptante en un documento BSON.
    private Document convertirADocumento(Adoptante adoptante) {

        List<Document> preferencias = new ArrayList<>();

        // Convertimos las preferencias en documentos embebidos.
        for (PreferenciaAdopcion preferencia : adoptante.getPreferencias()) {

            Document documentoPreferencia = new Document()
                    .append("especie", preferencia.getEspecie())
                    .append("tamano", preferencia.getTamano())
                    .append("edadMaxima", preferencia.getEdadMaxima());

            preferencias.add(documentoPreferencia);
        }

        Document documento = new Document()
                .append("dni", adoptante.getDni())
                .append("nombre", adoptante.getNombre())
                .append("apellidos", adoptante.getApellidos())
                .append("telefono", adoptante.getTelefono())
                .append("direccion", adoptante.getDireccion())
                .append("email", adoptante.getEmail())
                .append("fechaRegistro", adoptante.getFechaRegistro())
                .append("preferencias", preferencias);

        if (adoptante.getId() != null) {
            documento.append("_id", adoptante.getId());
        }

        return documento;
    }

    // Convertir un documento BSON en un objeto Adoptante.
    private Adoptante convertirAAdoptante(Document documento) {

        Adoptante adoptante = new Adoptante();

        adoptante.setId(documento.getObjectId("_id"));
        adoptante.setDni(documento.getString("dni"));
        adoptante.setNombre(documento.getString("nombre"));
        adoptante.setApellidos(documento.getString("apellidos"));
        adoptante.setTelefono(documento.getString("telefono"));
        adoptante.setDireccion(documento.getString("direccion"));
        adoptante.setEmail(documento.getString("email"));
        adoptante.setFechaRegistro(convertirFecha(documento.get("fechaRegistro")));

        List<Document> preferencias = documento.getList(
                "preferencias", Document.class
        );

        if (preferencias != null) {
            for (Document preferencia : preferencias) {

                PreferenciaAdopcion preferenciaAdopcion = new PreferenciaAdopcion(
                        preferencia.getString("especie"),
                        preferencia.getString("tamano"),
                        preferencia.getInteger("edadMaxima", 0)
                );

                adoptante.getPreferencias().add(preferenciaAdopcion);
            }
        }

        return adoptante;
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
