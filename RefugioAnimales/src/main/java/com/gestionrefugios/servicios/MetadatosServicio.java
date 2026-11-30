
package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.MetadatosDAO;
import org.bson.Document;

import java.util.List;

public class MetadatosServicio {

    private final MetadatosDAO metadatosDAO;

    public MetadatosServicio(MetadatosDAO metadatosDAO) {
        this.metadatosDAO = metadatosDAO;
    }

    // Mostrar toda la información de la base de datos.
    public void mostrarMetadatos() {

        System.out.println("\n==================================");
        System.out.println("       METADATOS DE MONGODB");
        System.out.println("==================================");

        // Mostrar el nombre de la base de datos.
        System.out.println("Base de datos: "
                + metadatosDAO.obtenerNombreBBDD());

        // Obtener todas las colecciones.
        List<String> colecciones = metadatosDAO.listarColecciones();

        if (colecciones.isEmpty()) {
            System.out.println("\nNo existen colecciones.");
            return;
        }

        // Recorrer las colecciones y mostrar su información.
        for (String nombreColeccion : colecciones) {

            System.out.println("\n----------------------------------");
            System.out.println("Colección: " + nombreColeccion);

            // Mostrar el número de documentos.
            long documentos =
                    metadatosDAO.contarDocumentos(nombreColeccion);

            System.out.println("Número de documentos: " + documentos);

            // Mostrar los índices de la colección.
            List<Document> indices =
                    metadatosDAO.listarIndices(nombreColeccion);

            System.out.println("\nÍndices:");

            for (Document indice : indices) {
                System.out.println(indice.toJson());
            }
        }

        System.out.println("\n==================================");
    }
}
