
package com.gestionrefugios.dao;

import com.gestionrefugios.modelo.Animal;
import com.gestionrefugios.modelo.RegistroMedico;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.set;

public class AnimalDAO {

    private final MongoCollection<Document> coleccion;

    public AnimalDAO(MongoDatabase database) {
        // Seleccionamos la colección animales.
        coleccion = database.getCollection("animales");
    }

    // Insertar un animal en MongoDB.
    public void insertar(Animal animal) {

        Document documento = convertirADocumento(animal);

        coleccion.insertOne(documento);

        // Recuperamos el identificador generado por MongoDB.
        animal.setId(documento.getObjectId("_id"));
    }

    // Consultar todos los animales.
    public List<Animal> listarTodos() {

        List<Animal> animales = new ArrayList<>();

        for (Document documento : coleccion.find()) {
            animales.add(convertirAAnimal(documento));
        }

        return animales;
    }

    // Buscar un animal mediante su identificador.
    public Animal buscarPorId(ObjectId id) {

        Document documento = coleccion.find(eq("_id", id)).first();

        if (documento == null) {
            return null;
        }

        return convertirAAnimal(documento);
    }

    // Actualizar los datos de un animal.
    public boolean actualizar(Animal animal) {

        Document documento = convertirADocumento(animal);

        documento.remove("_id");

        return coleccion.updateOne(
                eq("_id", animal.getId()),
                set("nombre", documento.getString("nombre"))
        ).getMatchedCount() > 0;
    }

    // Eliminar un animal mediante su identificador.
    public boolean eliminar(ObjectId id) {

        return coleccion.deleteOne(eq("_id", id)).getDeletedCount() > 0;
    }

    // Añadir un registro al historial médico de un animal.
    public boolean agregarRegistroMedico(ObjectId id, RegistroMedico registro) {

        Document documentoRegistro = new Document()
                .append("fecha", registro.getFecha())
                .append("descripcion", registro.getDescripcion())
                .append("tratamiento", registro.getTratamiento())
                .append("observaciones", registro.getObservaciones());

        return coleccion.updateOne(
                eq("_id", id),
                com.mongodb.client.model.Updates.push(
                        "historialMedico", documentoRegistro
                )
        ).getMatchedCount() > 0;
    }

    // Consultar el historial médico de un animal.
    public List<RegistroMedico> consultarHistorial(ObjectId id) {

        List<RegistroMedico> historial = new ArrayList<>();

        Document documento = coleccion.find(eq("_id", id)).first();

        if (documento == null) {
            return historial;
        }

        List<Document> registros =
                documento.getList("historialMedico", Document.class);

        if (registros != null) {
            for (Document registro : registros) {

                RegistroMedico registroMedico = new RegistroMedico(
                        registro.getDate("fecha"),
                        registro.getString("descripcion"),
                        registro.getString("tratamiento"),
                        registro.getString("observaciones")
                );

                historial.add(registroMedico);
            }
        }

        return historial;
    }

    // Convertir un objeto Animal en un documento BSON.
    private Document convertirADocumento(Animal animal) {

        List<Document> historial = new ArrayList<>();

        for (RegistroMedico registro : animal.getHistorialMedico()) {

            Document documentoRegistro = new Document()
                    .append("fecha", registro.getFecha())
                    .append("descripcion", registro.getDescripcion())
                    .append("tratamiento", registro.getTratamiento())
                    .append("observaciones", registro.getObservaciones());

            historial.add(documentoRegistro);
        }

        Document documento = new Document()
                .append("nombre", animal.getNombre())
                .append("especie", animal.getEspecie())
                .append("raza", animal.getRaza())
                .append("edad", animal.getEdad())
                .append("sexo", animal.getSexo())
                .append("descripcion", animal.getDescripcion())
                .append("fechaIngreso", animal.getFechaIngreso())
                .append("estado", animal.getEstado())
                .append("historialMedico", historial);

        if (animal.getId() != null) {
            documento.append("_id", animal.getId());
        }

        return documento;
    }

    // Convertir un documento BSON en un objeto Animal.
    private Animal convertirAAnimal(Document documento) {

        Animal animal = new Animal();

        animal.setId(documento.getObjectId("_id"));
        animal.setNombre(documento.getString("nombre"));
        animal.setEspecie(documento.getString("especie"));
        animal.setRaza(documento.getString("raza"));
        animal.setEdad(documento.getInteger("edad", 0));
        animal.setSexo(documento.getString("sexo"));
        animal.setDescripcion(documento.getString("descripcion"));
        animal.setFechaIngreso(documento.getDate("fechaIngreso"));
        animal.setEstado(documento.getString("estado"));

        List<Document> historial =
                documento.getList("historialMedico", Document.class);

        if (historial != null) {

            for (Document registro : historial) {

                RegistroMedico registroMedico = new RegistroMedico(
                        registro.getDate("fecha"),
                        registro.getString("descripcion"),
                        registro.getString("tratamiento"),
                        registro.getString("observaciones")
                );

                animal.getHistorialMedico().add(registroMedico);
            }
        }

        return animal;
    }
}
