
package com.gestionrefugios.menu;

import com.gestionrefugios.utilidades.Entrada;

public class MenuPrincipal {

    // Mostrar el menú principal de la aplicación.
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
                    System.out.println("Gestión de animales");
                    break;

                case 2:
                    System.out.println("Gestión de adoptantes");
                    break;

                case 3:
                    System.out.println("Gestión de adopciones");
                    break;

                case 4:
                    System.out.println("Datos del refugio");
                    break;

                case 0:
                    System.out.println("Cerrando la aplicación...");
                    break;

                default:
                    System.out.println("Opción no válida. Inténtalo de nuevo.");
            }

        } while (opcion != 0);
    }
}
