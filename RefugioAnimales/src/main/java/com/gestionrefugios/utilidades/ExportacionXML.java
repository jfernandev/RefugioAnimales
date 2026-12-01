
package com.gestionrefugios.utilidades;

import com.gestionrefugios.modelo.Animal;
import com.gestionrefugios.modelo.RegistroMedico;
import com.gestionrefugios.modelo.Adoptante;
import com.gestionrefugios.modelo.PreferenciaAdopcion;
import com.gestionrefugios.modelo.Adopcion;
import com.gestionrefugios.modelo.SeguimientoAdopcion;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ExportacionXML {

    private static final SimpleDateFormat FORMATO_FECHA =
            new SimpleDateFormat("dd/MM/yyyy");

    // Exportar animales y sus historiales médicos.
    public static void exportarAnimales(List<Animal> animales, String nombreArchivo) {

        try {
            StringWriter contenido = new StringWriter();
            XMLStreamWriter xml = XMLOutputFactory.newInstance()
                    .createXMLStreamWriter(contenido);

            xml.writeStartDocument("UTF-8", "1.0");
            xml.writeStartElement("animales");

            for (Animal animal : animales) {

                xml.writeStartElement("animal");

                escribirCampo(xml, "id", texto(animal.getId()));
                escribirCampo(xml, "nombre", animal.getNombre());
                escribirCampo(xml, "especie", animal.getEspecie());
                escribirCampo(xml, "raza", animal.getRaza());
                escribirCampo(xml, "edad", String.valueOf(animal.getEdad()));
                escribirCampo(xml, "sexo", animal.getSexo());
                escribirCampo(xml, "descripcion", animal.getDescripcion());
                escribirCampo(xml, "fechaIngreso", fecha(animal.getFechaIngreso()));
                escribirCampo(xml, "estado", animal.getEstado());

                // Exportar los registros médicos anidados.
                xml.writeStartElement("historialMedico");

                if (animal.getHistorialMedico() != null) {
                    for (RegistroMedico registro : animal.getHistorialMedico()) {

                        xml.writeStartElement("registroMedico");

                        escribirCampo(xml, "fecha", fecha(registro.getFecha()));
                        escribirCampo(xml, "descripcion", registro.getDescripcion());
                        escribirCampo(xml, "tratamiento", registro.getTratamiento());
                        escribirCampo(xml, "observaciones", registro.getObservaciones());

                        xml.writeEndElement();
                    }
                }

                xml.writeEndElement();
                xml.writeEndElement();
            }

            xml.writeEndElement();
            xml.writeEndDocument();
            xml.close();

            guardarArchivo(contenido.toString(), nombreArchivo);

        } catch (XMLStreamException e) {
            System.out.println("Error al generar el XML de animales: " + e.getMessage());
        }
    }

    // Exportar adoptantes y sus preferencias de adopción.
    public static void exportarAdoptantes(List<Adoptante> adoptantes, String nombreArchivo) {

        try {
            StringWriter contenido = new StringWriter();
            XMLStreamWriter xml = XMLOutputFactory.newInstance()
                    .createXMLStreamWriter(contenido);

            xml.writeStartDocument("UTF-8", "1.0");
            xml.writeStartElement("adoptantes");

            for (Adoptante adoptante : adoptantes) {

                xml.writeStartElement("adoptante");

                escribirCampo(xml, "id", texto(adoptante.getId()));
                escribirCampo(xml, "dni", adoptante.getDni());
                escribirCampo(xml, "nombre", adoptante.getNombre());
                escribirCampo(xml, "apellidos", adoptante.getApellidos());
                escribirCampo(xml, "telefono", adoptante.getTelefono());
                escribirCampo(xml, "direccion", adoptante.getDireccion());
                escribirCampo(xml, "email", adoptante.getEmail());
                escribirCampo(xml, "fechaRegistro", fecha(adoptante.getFechaRegistro()));

                // Exportar las preferencias anidadas.
                xml.writeStartElement("preferencias");

                if (adoptante.getPreferencias() != null) {
                    for (PreferenciaAdopcion preferencia : adoptante.getPreferencias()) {

                        xml.writeStartElement("preferencia");

                        escribirCampo(xml, "especie", preferencia.getEspecie());
                        escribirCampo(xml, "tamano", preferencia.getTamano());
                        escribirCampo(xml, "edadMaxima",
                                String.valueOf(preferencia.getEdadMaxima()));

                        xml.writeEndElement();
                    }
                }

                xml.writeEndElement();
                xml.writeEndElement();
            }

            xml.writeEndElement();
            xml.writeEndDocument();
            xml.close();

            guardarArchivo(contenido.toString(), nombreArchivo);

        } catch (XMLStreamException e) {
            System.out.println("Error al generar el XML de adoptantes: " + e.getMessage());
        }
    }

    // Exportar adopciones y sus seguimientos.
    public static void exportarAdopciones(List<Adopcion> adopciones, String nombreArchivo) {

        try {
            StringWriter contenido = new StringWriter();
            XMLStreamWriter xml = XMLOutputFactory.newInstance()
                    .createXMLStreamWriter(contenido);

            xml.writeStartDocument("UTF-8", "1.0");
            xml.writeStartElement("adopciones");

            for (Adopcion adopcion : adopciones) {

                xml.writeStartElement("adopcion");

                escribirCampo(xml, "id", texto(adopcion.getId()));
                escribirCampo(xml, "animalId", texto(adopcion.getAnimalId()));
                escribirCampo(xml, "adoptanteId", texto(adopcion.getAdoptanteId()));
                escribirCampo(xml, "fechaSolicitud", fecha(adopcion.getFechaSolicitud()));
                escribirCampo(xml, "fechaResolucion", fecha(adopcion.getFechaResolucion()));
                escribirCampo(xml, "estado", adopcion.getEstado());
                escribirCampo(xml, "observaciones", adopcion.getObservaciones());

                // Exportar los seguimientos anidados.
                xml.writeStartElement("seguimiento");

                if (adopcion.getSeguimiento() != null) {
                    for (SeguimientoAdopcion seguimiento : adopcion.getSeguimiento()) {

                        xml.writeStartElement("registroSeguimiento");

                        escribirCampo(xml, "fecha", fecha(seguimiento.getFecha()));
                        escribirCampo(xml, "descripcion", seguimiento.getDescripcion());
                        escribirCampo(xml, "observaciones", seguimiento.getObservaciones());

                        xml.writeEndElement();
                    }
                }

                xml.writeEndElement();
                xml.writeEndElement();
            }

            xml.writeEndElement();
            xml.writeEndDocument();
            xml.close();

            guardarArchivo(contenido.toString(), nombreArchivo);

        } catch (XMLStreamException e) {
            System.out.println("Error al generar el XML de adopciones: " + e.getMessage());
        }
    }

    // Escribir un elemento XML con su contenido.
    private static void escribirCampo(XMLStreamWriter xml,
                                      String nombre,
                                      String valor) throws XMLStreamException {

        xml.writeStartElement(nombre);
        xml.writeCharacters(valor != null ? valor : "");
        xml.writeEndElement();
    }

    // Convertir una fecha al formato utilizado por la aplicación.
    private static String fecha(Date fecha) {
        return fecha != null ? FORMATO_FECHA.format(fecha) : "";
    }

    // Convertir un identificador en texto.
    private static String texto(Object valor) {
        return valor != null ? valor.toString() : "";
    }

    // Guardar el contenido XML en un archivo.
    private static void guardarArchivo(String contenido, String nombreArchivo) {

        try {
            Files.writeString(
                    Path.of(nombreArchivo),
                    contenido,
                    StandardCharsets.UTF_8
            );

            System.out.println("Exportación XML realizada correctamente.");
            System.out.println("Archivo: " + Path.of(nombreArchivo).toAbsolutePath());

        } catch (IOException e) {
            System.out.println("Error al guardar el archivo XML: " + e.getMessage());
        }
    }
}
