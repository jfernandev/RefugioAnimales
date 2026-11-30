
package com.gestionrefugios.dao;

import com.gestionrefugios.modelo.Refugio;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.time.Instant;
import java.util.Date;

import static com.mongodb.client.model.Filters.eq;

public class RefugioDAO {

    private final MongoCollection<Document> coleccion;

    public RefugioDAO(MongoDatabase database) {
        // Seleccionamos la colección refugio.
        coleccion = database.getCollection("refugio");
    }

    // Consultar los datos del refugio.
    public Refugio consultar() {
        Document documento = coleccion.find().first();

        if (documento == null) {
            return null;
        }

        return convertirARefugio(documento);
    }

    // Modificar los datos del refugio.
    public boolean actualizar(Refugio refugio) {
        Document documento = convertirADocumento(refugio);

        // No incluimos el identificador en el documento de sustitución.
        documento.remove("_id");

        return coleccion.replaceOne(
                eq("_id", refugio.getId()),
                documento
        ).getMatchedCount() > 0;
    }

    // Convertir un objeto Refugio en un documento BSON.
    private Document convertirADocumento(Refugio refugio) {

        Document documento = new Document()
                .append("nombre", refugio.getNombre())
                .append("fechaApertura", refugio.getFechaApertura())
                .append("direccion", refugio.getDireccion())
                .append("cif", refugio.getCif())
                .append("telefono", refugio.getTelefono())
                .append("email", refugio.getEmail());

        if (refugio.getId() != null) {
            documento.append("_id", refugio.getId());
        }

        return documento;
    }

    // Convertir un documento BSON en un objeto Refugio.
    private Refugio convertirARefugio(Document documento) {

        Refugio refugio = new Refugio();

        refugio.setId(documento.getObjectId("_id"));
        refugio.setNombre(documento.getString("nombre"));
        refugio.setFechaApertura(convertirFecha(documento.get("fechaApertura")));
        refugio.setDireccion(documento.getString("direccion"));
        refugio.setCif(documento.getString("cif"));
        refugio.setTelefono(documento.getString("telefono"));
        refugio.setEmail(documento.getString("email"));

        return refugio;
    }

    // Convertir un valor de MongoDB en una fecha Java.
    private Date convertirFecha(Object valor) {

        if (valor instanceof Date) {
            return (Date) valor;
        }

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
