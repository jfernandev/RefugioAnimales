
package com.gestionrefugios.utilidades;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class ExportacionJSON {

    // Objeto encargado de convertir los datos a JSON.
    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        // Formateamos el JSON para que sea fácil de leer.
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        // Permitimos convertir fechas Java a formato ISO.
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    // Exportar una lista de objetos a un archivo JSON.
    public static void exportar(List<?> datos, String nombreArchivo) {

        try {
            // Creamos el archivo en la carpeta del proyecto.
            File archivo = new File(nombreArchivo);

            // Escribimos los datos en formato JSON.
            objectMapper.writeValue(archivo, datos);

            System.out.println("Exportación JSON realizada correctamente.");
            System.out.println("Archivo: " + archivo.getAbsolutePath());

        } catch (IOException e) {
            System.out.println("Error al exportar los datos a JSON: "
                    + e.getMessage());
        }
    }
}
