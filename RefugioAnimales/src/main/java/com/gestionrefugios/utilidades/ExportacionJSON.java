
package com.gestionrefugios.utilidades;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import org.bson.types.ObjectId;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class ExportacionJSON {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        // Formateamos el JSON para facilitar su lectura.
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);

        // Convertimos las fechas a formato ISO.
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Registramos un conversor para los ObjectId de MongoDB.
        SimpleModule modulo = new SimpleModule();

        modulo.addSerializer(ObjectId.class, new StdSerializer<ObjectId>(ObjectId.class) {
            @Override
            public void serialize(ObjectId id, JsonGenerator generador,
                                  SerializerProvider proveedor) throws IOException {

                // Guardamos el identificador como una cadena hexadecimal.
                generador.writeString(id.toHexString());
            }
        });

        objectMapper.registerModule(modulo);
    }

    // Exportar una lista de objetos a un archivo JSON.
    public static void exportar(List<?> datos, String nombreArchivo) {

        try {
            File archivo = new File(nombreArchivo);

            // Convertimos los objetos Java a JSON.
            objectMapper.writeValue(archivo, datos);

            System.out.println("Exportación JSON realizada correctamente.");
            System.out.println("Archivo: " + archivo.getAbsolutePath());

        } catch (IOException e) {
            System.out.println("Error al exportar los datos a JSON: "
                    + e.getMessage());
        }
    }
}
