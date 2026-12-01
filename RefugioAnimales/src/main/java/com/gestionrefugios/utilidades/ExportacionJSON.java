
package com.gestionrefugios.utilidades;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class ExportacionJSON {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Configurar la conversión de ObjectId a texto.
        SimpleModule modulo = new SimpleModule();

        modulo.addSerializer(ObjectId.class, new StdSerializer<ObjectId>(ObjectId.class) {
            @Override
            public void serialize(ObjectId id, JsonGenerator generador,
                                  SerializerProvider proveedor) throws IOException {
                generador.writeString(id.toHexString());
            }
        });

        // Configurar la conversión de Document de MongoDB a JSON.
        modulo.addSerializer(Document.class, new StdSerializer<Document>(Document.class) {
            @Override
            public void serialize(Document documento, JsonGenerator generador,
                                  SerializerProvider proveedor) throws IOException {
                generador.writeRawValue(documento.toJson());
            }
        });

        objectMapper.registerModule(modulo);
    }

    // Exportar una lista de objetos a JSON.
    public static void exportar(List<?> datos, String nombreArchivo) {
        try {
            File archivo = new File(nombreArchivo);
            objectMapper.writeValue(archivo, datos);

            System.out.println("Exportación JSON realizada correctamente.");
            System.out.println("Archivo: " + archivo.getAbsolutePath());

        } catch (IOException e) {
            System.out.println("Error al exportar los datos a JSON: " + e.getMessage());
        }
    }

    // Exportar un único objeto a JSON.
    public static void exportarObjeto(Object datos, String nombreArchivo) {
        try {
            File archivo = new File(nombreArchivo);
            objectMapper.writeValue(archivo, datos);

            System.out.println("Exportación JSON realizada correctamente.");
            System.out.println("Archivo: " + archivo.getAbsolutePath());

        } catch (IOException e) {
            System.out.println("Error al exportar los datos a JSON: " + e.getMessage());
        }
    }
}
