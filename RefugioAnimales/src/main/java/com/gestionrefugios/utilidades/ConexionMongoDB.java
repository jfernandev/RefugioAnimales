
package com.gestionrefugios.utilidades;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class ConexionMongoDB implements AutoCloseable {

    // Dirección del servidor MongoDB local
    private static final String URL = "mongodb://localhost:27017";

    // Nombre de nuestra base de datos
    private static final String NOMBRE_BBDD = "gestion_refugios";

    private final MongoClient mongoClient;
    private final MongoDatabase database;

    public ConexionMongoDB() {
        // Establecemos la conexión con MongoDB
        mongoClient = MongoClients.create(URL);

        // Seleccionamos nuestra base de datos
        database = mongoClient.getDatabase(NOMBRE_BBDD);
    }

    public MongoDatabase getDatabase() {
        return database;
    }

    // Cerramos la conexión cuando ya no la necesitamos
    @Override
    public void close() {
        mongoClient.close();
    }
}
