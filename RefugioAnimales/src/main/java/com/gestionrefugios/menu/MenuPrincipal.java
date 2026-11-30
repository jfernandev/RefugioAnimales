
package com.gestionrefugios.menu;

import com.gestionrefugios.dao.AnimalDAO;
import com.gestionrefugios.servicios.AnimalServicio;
import com.gestionrefugios.utilidades.ConexionMongoDB;
import com.gestionrefugios.utilidades.Entrada;

public class MenuPrincipal {

    private final AnimalServicio animalServicio;

    public MenuPrincipal(ConexionMongoDB conexion) {

        // Creamos el DAO y el servicio de animales.
        AnimalDAO animalDAO = new AnimalDAO(conexion.getDatabase());
        animalServicio = new AnimalServicio(animalDAO);
    }

    // Mostrar el menú principal.
    public void mostrar() {

        int opcion;

        do {
            System.out.println("\n==================================");
            System.out.println("       GESTIÓN DEL REFUGIO");
            System.out.println("==================================");
            System.out.println("1. Gestión de animales");
            System.out.println("2. Gestión de adoptantes");
            System.out.println("3. Gestión de adopciones");
            System.out.println("4. Datos del refugio");
            System.out.println("0. Salir");
            System.out.println("==================================");

            opcion = Entrada.leerEntero("Selecciona una opción: ");

            switch (opcion) {

                case 1:
                    MenuAnimales menuAnimales = new MenuAnimales(animalServicio);
                    menuAnimales.mostrar();
                    break;

                case 2:
                    System.out.println("Gestión de adoptantes pendiente.");
                    break;

                case 3:
                    System.out.println("Gestión de adopciones pendiente.");
                    break;

                case 4:
                    System.out.println("Datos del refugio pendiente.");
                    break;

                case 0:
                    System.out.println("Cerrando la aplicación...");
                    break;

                default:
                    System.out.println("Opción no válida.");
            }

        } while (opcion != 0);
    }
}
