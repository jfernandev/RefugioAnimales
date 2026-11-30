
package com.gestionrefugios;

import com.gestionrefugios.utilidades.ConexionMongoDB;
import com.mongodb.MongoException;

public class App {

    public static void main(String[] args) {

        try (ConexionMongoDB conexion = new ConexionMongoDB()) {

            System.out.println("Conexión con MongoDB establecida correctamente.");

            System.out.println("Bases de datos disponibles:");

            conexion.getDatabase()
                    .listCollectionNames()
                    .forEach(System.out::println);

        } catch (MongoException e) {
            System.out.println("Error al conectar con MongoDB: " + e.getMessage());
        }
    }
}
