
package com.gestionrefugios;

import com.gestionrefugios.menu.MenuPrincipal;
import com.gestionrefugios.utilidades.ConexionMongoDB;
import com.mongodb.MongoException;

public class App {

    public static void main(String[] args) {

        // Abrimos la conexión y la cerramos automáticamente al salir.
        try (ConexionMongoDB conexion = new ConexionMongoDB()) {

            MenuPrincipal menu = new MenuPrincipal(conexion);
            menu.mostrar();

        } catch (MongoException e) {
            System.out.println("Error al conectar con MongoDB: " + e.getMessage());
        }
    }
}
