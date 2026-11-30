
package com.gestionrefugios.menu;

import com.gestionrefugios.servicios.MetadatosServicio;

public class MenuMetadatos {

    private final MetadatosServicio metadatosServicio;

    public MenuMetadatos(MetadatosServicio metadatosServicio) {
        this.metadatosServicio = metadatosServicio;
    }

    public void mostrar() {

        System.out.println("\n==================================");
        System.out.println("       METADATOS DE MONGODB");
        System.out.println("==================================");
        System.out.println("1. Consultar metadatos");
        System.out.println("0. Volver");
        System.out.println("==================================");

        int opcion = com.gestionrefugios.utilidades.Entrada
                .leerEntero("Selecciona una opción: ");

        switch (opcion) {
            case 1:
                metadatosServicio.mostrarMetadatos();
                break;
            case 0:
                break;
            default:
                System.out.println("Opción no válida.");
        }
    }
}
