
package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.MetadatosDAO;
import com.gestionrefugios.utilidades.ExportacionJSON;
import org.bson.Document;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class MetadatosServicio {

    private final MetadatosDAO metadatosDAO;

    public MetadatosServicio(MetadatosDAO metadatosDAO) {
        this.metadatosDAO = metadatosDAO;
    }

    // Obtener toda la información de la base de datos.
    public Document obtenerMetadatos() {

        Document metadatos = new Document();

        metadatos.append("baseDatos", metadatosDAO.obtenerNombreBBDD());

        List<String> colecciones = metadatosDAO.listarColecciones();
        List<Document> informacionColecciones = new ArrayList<>();

        // Recorrer las colecciones y recopilar sus datos.
        for (String nombreColeccion : colecciones) {

            Document coleccion = new Document();

            coleccion.append("nombre", nombreColeccion);

            long documentos =
                    metadatosDAO.contarDocumentos(nombreColeccion);

            coleccion.append("numeroDocumentos", documentos);

            List<Document> indices =
                    metadatosDAO.listarIndices(nombreColeccion);

            coleccion.append("indices", indices);

            informacionColecciones.add(coleccion);
        }

        metadatos.append("colecciones", informacionColecciones);

        return metadatos;
    }

    // Mostrar los metadatos por consola.
    public void mostrarMetadatos() {

        Document metadatos = obtenerMetadatos();

        System.out.println("\n==================================");
        System.out.println("       METADATOS DE MONGODB");
        System.out.println("==================================");

        System.out.println("Base de datos: "
                + metadatos.getString("baseDatos"));

        List<Document> colecciones =
                (List<Document>) metadatos.get("colecciones");

        if (colecciones.isEmpty()) {
            System.out.println("\nNo existen colecciones.");
            return;
        }

        for (Document coleccion : colecciones) {

            System.out.println("\n----------------------------------");
            System.out.println("Colección: " + coleccion.getString("nombre"));

            System.out.println("Número de documentos: "
                    + coleccion.getLong("numeroDocumentos"));

            System.out.println("\nÍndices:");

            List<Document> indices =
                    (List<Document>) coleccion.get("indices");

            for (Document indice : indices) {
                System.out.println(indice.toJson());
            }
        }

        System.out.println("\n==================================");
    }

    // Exportar los metadatos a JSON.
    public void exportarMetadatosJSON() {

        Document metadatos = obtenerMetadatos();

        ExportacionJSON.exportarObjeto(metadatos, "metadatos.json");
    }

    // Exportar los metadatos a XML.
    public void exportarMetadatosXML() {

        Document metadatos = obtenerMetadatos();

        try {
            StringWriter contenido = new StringWriter();

            XMLOutputFactory fabrica = XMLOutputFactory.newInstance();
            XMLStreamWriter escritor = fabrica.createXMLStreamWriter(contenido);

            escritor.writeStartDocument("UTF-8", "1.0");
            escritor.writeStartElement("metadatos");

            // Escribir el nombre de la base de datos.
            escritor.writeStartElement("baseDatos");
            escritor.writeCharacters(metadatos.getString("baseDatos"));
            escritor.writeEndElement();

            // Obtener las colecciones.
            List<Document> colecciones =
                    (List<Document>) metadatos.get("colecciones");

            escritor.writeStartElement("colecciones");

            for (Document coleccion : colecciones) {

                escritor.writeStartElement("coleccion");

                escritor.writeStartElement("nombre");
                escritor.writeCharacters(coleccion.getString("nombre"));
                escritor.writeEndElement();

                escritor.writeStartElement("numeroDocumentos");
                escritor.writeCharacters(
                        String.valueOf(coleccion.getLong("numeroDocumentos")));
                escritor.writeEndElement();

                // Escribir los índices de la colección.
                escritor.writeStartElement("indices");

                List<Document> indices =
                        (List<Document>) coleccion.get("indices");

                for (Document indice : indices) {

                    escritor.writeStartElement("indice");

                    escritor.writeCharacters(indice.toJson());

                    escritor.writeEndElement();
                }

                escritor.writeEndElement();
                escritor.writeEndElement();
            }

            escritor.writeEndElement();
            escritor.writeEndElement();

            escritor.writeEndDocument();
            escritor.close();

            // Guardar el contenido XML en un archivo.
            Path archivo = Path.of("metadatos.xml");

            Files.writeString(
                    archivo,
                    contenido.toString(),
                    StandardCharsets.UTF_8
            );

            System.out.println("Exportación XML realizada correctamente.");
            System.out.println("Archivo: " + archivo.toAbsolutePath());

        } catch (Exception e) {
            System.out.println("Error al exportar los metadatos a XML: "
                    + e.getMessage());
        }
    }
}
