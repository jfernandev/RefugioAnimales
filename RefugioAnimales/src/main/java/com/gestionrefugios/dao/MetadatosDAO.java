
package com.gestionrefugios.dao;

import com.mongodb.client.MongoDatabase;
import com.mongodb.client.MongoCollection;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class MetadatosDAO {

    private final MongoDatabase database;

    public MetadatosDAO(MongoDatabase database) {
        this.database = database;
    }

    // Obtener el nombre de la base de datos.
    public String obtenerNombreBBDD() {
        return database.getName();
    }

    // Obtener los nombres de todas las colecciones.
    public List<String> listarColecciones() {

        List<String> colecciones = new ArrayList<>();

        database.listCollectionNames().into(colecciones);

        return colecciones;
    }

    // Contar los documentos de una colección.
    public long contarDocumentos(String nombreColeccion) {

        MongoCollection<Document> coleccion =
                database.getCollection(nombreColeccion);

        return coleccion.countDocuments();
    }

    // Obtener los índices de una colección.
    public List<Document> listarIndices(String nombreColeccion) {

        List<Document> indices = new ArrayList<>();

        MongoCollection<Document> coleccion =
                database.getCollection(nombreColeccion);

        coleccion.listIndexes().into(indices);

        return indices;
    }
}
