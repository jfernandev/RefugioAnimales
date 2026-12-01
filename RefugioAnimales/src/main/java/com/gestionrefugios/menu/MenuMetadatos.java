
package com.gestionrefugios.menu;

import com.gestionrefugios.servicios.MetadatosServicio;
import com.gestionrefugios.utilidades.Entrada;
import com.gestionrefugios.utilidades.ErroresMongoDB;
import com.mongodb.MongoException;

public class MenuMetadatos {

    private final MetadatosServicio metadatosServicio;

    public MenuMetadatos(MetadatosServicio metadatosServicio) {
        this.metadatosServicio = metadatosServicio;
    }

    public void mostrar() {

        int opcion;

        do {

            System.out.println("\n==================================");
            System.out.println("       METADATOS DE MONGODB");
            System.out.println("==================================");
            System.out.println("1. Consultar metadatos");
            System.out.println("2. Exportar metadatos a JSON");
            System.out.println("3. Exportar metadatos a XML");
            System.out.println("0. Volver");
            System.out.println("==================================");

            opcion = Entrada.leerEntero("Selecciona una opción: ");

            try {
                switch (opcion) {

                case 1:
                    metadatosServicio.mostrarMetadatos();
                    break;

                case 2:
                    metadatosServicio.exportarMetadatosJSON();
                    break;

                case 3:
                    metadatosServicio.exportarMetadatosXML();
                    break;

                case 0:
                    System.out.println("Volviendo al menú principal...");
                    break;

                default:
                    System.out.println("Opción no válida.");
                }
            } catch (MongoException e) {
                ErroresMongoDB.mostrar(e);
            }

        } while (opcion != 0);
    }
}
