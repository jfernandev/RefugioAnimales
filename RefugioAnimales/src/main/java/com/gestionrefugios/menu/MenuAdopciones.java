
package com.gestionrefugios.menu;

import com.gestionrefugios.modelo.Adopcion;
import com.gestionrefugios.modelo.SeguimientoAdopcion;
import com.gestionrefugios.servicios.AdopcionServicio;
import com.gestionrefugios.utilidades.Entrada;
import com.gestionrefugios.utilidades.ExportacionJSON;
import com.gestionrefugios.utilidades.ExportacionXML;
import com.gestionrefugios.utilidades.ErroresMongoDB;
import com.mongodb.MongoException;
import org.bson.types.ObjectId;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MenuAdopciones {

    private final AdopcionServicio adopcionServicio;

    public MenuAdopciones(AdopcionServicio adopcionServicio) {
        this.adopcionServicio = adopcionServicio;
    }

    // Mostrar las opciones de gestión de adopciones.
    public void mostrar() {

        int opcion;

        do {
            System.out.println("\n========== GESTIÓN DE ADOPCIONES ==========");
            System.out.println("1. Registrar solicitud");
            System.out.println("2. Listar solicitudes");
            System.out.println("3. Consultar solicitud por ID");
            System.out.println("4. Consultar solicitudes por adoptante");
            System.out.println("5. Consultar solicitudes por animal");
            System.out.println("6. Modificar solicitud");
            System.out.println("7. Aprobar solicitud");
            System.out.println("8. Rechazar solicitud");
            System.out.println("9. Añadir seguimiento");
            System.out.println("10. Consultar seguimiento");
            System.out.println("11. Eliminar solicitud");
            System.out.println("12. Exportar adopciones a JSON");
            System.out.println("13. Exportar adopciones a XML");
            System.out.println("0. Volver al menú principal");

            opcion = Entrada.leerEntero("Selecciona una opción: ");

            try {
                switch (opcion) {
                case 1:
                    registrarSolicitud();
                    break;
                case 2:
                    listarSolicitudes();
                    break;
                case 3:
                    consultarSolicitud();
                    break;
                case 4:
                    consultarPorAdoptante();
                    break;
                case 5:
                    consultarPorAnimal();
                    break;
                case 6:
                    modificarSolicitud();
                    break;
                case 7:
                    aprobarSolicitud();
                    break;
                case 8:
                    rechazarSolicitud();
                    break;
                case 9:
                    agregarSeguimiento();
                    break;
                case 10:
                    consultarSeguimiento();
                    break;
                case 11:
                    eliminarSolicitud();
                    break;
                case 12:
                    exportarAdopcionesJSON();
                    break;
                case 13:
                    exportarAdopcionesXML();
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

    // Registrar una nueva solicitud de adopción.
    private void registrarSolicitud() {

        System.out.println("\n========== REGISTRAR SOLICITUD ==========");

        String animalTexto = Entrada.leerTexto("ID del animal: ");
        String adoptanteTexto = Entrada.leerTexto("ID del adoptante: ");

        if (!ObjectId.isValid(animalTexto)
                || !ObjectId.isValid(adoptanteTexto)) {
            System.out.println("Uno de los identificadores no es válido.");
            return;
        }

        ObjectId animalId = new ObjectId(animalTexto);
        ObjectId adoptanteId = new ObjectId(adoptanteTexto);

        Date fechaSolicitud = Entrada.leerFecha(
                "Fecha de solicitud (dd/MM/yyyy): "
        );

        String observaciones = Entrada.leerTexto("Observaciones: ");

        // Las solicitudes nuevas comienzan siempre pendientes.
        Adopcion adopcion = new Adopcion(
                animalId,
                adoptanteId,
                fechaSolicitud,
                null,
                "Pendiente",
                observaciones
        );

        if (adopcionServicio.registrarSolicitud(adopcion)) {
            System.out.println("Solicitud registrada correctamente.");
        } else {
            System.out.println("No se ha podido registrar la solicitud.");
        }
    }

    // Mostrar todas las solicitudes registradas.
    private void listarSolicitudes() {

        List<Adopcion> adopciones = adopcionServicio.listarAdopciones();

        if (adopciones.isEmpty()) {
            System.out.println("No hay solicitudes registradas.");
            return;
        }

        System.out.println("\n========== LISTADO DE ADOPCIONES ==========");

        for (Adopcion adopcion : adopciones) {
            mostrarAdopcion(adopcion);
        }
    }

    // Consultar una solicitud mediante su ObjectId.
    private void consultarSolicitud() {

        String idTexto = Entrada.leerTexto("Introduce el ID de la solicitud: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        Adopcion adopcion =
                adopcionServicio.buscarAdopcion(new ObjectId(idTexto));

        if (adopcion == null) {
            System.out.println("No se ha encontrado la solicitud.");
        } else {
            mostrarAdopcion(adopcion);
        }
    }

    // Consultar las solicitudes de un adoptante.
    private void consultarPorAdoptante() {

        String idTexto = Entrada.leerTexto("ID del adoptante: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        List<Adopcion> adopciones =
                adopcionServicio.buscarPorAdoptante(new ObjectId(idTexto));

        mostrarResultados(adopciones);
    }

    // Consultar las solicitudes asociadas a un animal.
    private void consultarPorAnimal() {

        String idTexto = Entrada.leerTexto("ID del animal: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        List<Adopcion> adopciones =
                adopcionServicio.buscarPorAnimal(new ObjectId(idTexto));

        mostrarResultados(adopciones);
    }

    // Mostrar una lista de resultados de búsqueda.
    private void mostrarResultados(List<Adopcion> adopciones) {

        if (adopciones.isEmpty()) {
            System.out.println("No se han encontrado solicitudes.");
            return;
        }

        for (Adopcion adopcion : adopciones) {
            mostrarAdopcion(adopcion);
        }
    }

    // Modificar los datos de una solicitud.
    private void modificarSolicitud() {

        System.out.println("\n========== MODIFICAR SOLICITUD ==========");

        String idTexto = Entrada.leerTexto("ID de la solicitud: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        Adopcion adopcion =
                adopcionServicio.buscarAdopcion(new ObjectId(idTexto));

        if (adopcion == null) {
            System.out.println("No se ha encontrado la solicitud.");
            return;
        }

        System.out.println("\nDatos actuales:");
        mostrarAdopcion(adopcion);

        System.out.println("\nIntroduce los nuevos datos:");

        String animalTexto = Entrada.leerTexto("Nuevo ID del animal: ");
        String adoptanteTexto = Entrada.leerTexto("Nuevo ID del adoptante: ");

        if (!ObjectId.isValid(animalTexto)
                || !ObjectId.isValid(adoptanteTexto)) {
            System.out.println("Uno de los identificadores no es válido.");
            return;
        }

        Date fechaSolicitud = Entrada.leerFecha(
                "Fecha de solicitud (dd/MM/yyyy): "
        );

        String observaciones = Entrada.leerTexto("Observaciones: ");

        adopcion.setAnimalId(new ObjectId(animalTexto));
        adopcion.setAdoptanteId(new ObjectId(adoptanteTexto));
        adopcion.setFechaSolicitud(fechaSolicitud);
        adopcion.setObservaciones(observaciones);

        if (adopcionServicio.actualizarAdopcion(adopcion)) {
            System.out.println("Solicitud actualizada correctamente.");
        } else {
            System.out.println("No se ha podido actualizar la solicitud.");
        }
    }

    // Aprobar una solicitud.
    private void aprobarSolicitud() {

        System.out.println("\n========== APROBAR SOLICITUD ==========");

        String idTexto = Entrada.leerTexto("ID de la solicitud: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        ObjectId id = new ObjectId(idTexto);

        Adopcion adopcion = adopcionServicio.buscarAdopcion(id);

        if (adopcion == null) {
            System.out.println("No se ha encontrado la solicitud.");
            return;
        }

        if (!adopcion.getEstado().equalsIgnoreCase("Pendiente")) {
            System.out.println("Solo se pueden aprobar solicitudes pendientes.");
            return;
        }

        String confirmacion = Entrada.leerTexto(
                "¿Quieres aprobar esta solicitud? (S/N): "
        );

        if (!confirmacion.equalsIgnoreCase("S")) {
            System.out.println("Operación cancelada.");
            return;
        }

        if (adopcionServicio.aprobarSolicitud(id)) {
            System.out.println("Solicitud aprobada correctamente.");
            System.out.println("El animal ha pasado al estado Adoptado.");
        } else {
            System.out.println("No se ha podido aprobar la solicitud.");
        }
    }

    // Rechazar una solicitud.
    private void rechazarSolicitud() {

        System.out.println("\n========== RECHAZAR SOLICITUD ==========");

        String idTexto = Entrada.leerTexto("ID de la solicitud: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        ObjectId id = new ObjectId(idTexto);

        Adopcion adopcion = adopcionServicio.buscarAdopcion(id);

        if (adopcion == null) {
            System.out.println("No se ha encontrado la solicitud.");
            return;
        }

        if (!adopcion.getEstado().equalsIgnoreCase("Pendiente")) {
            System.out.println("Solo se pueden rechazar solicitudes pendientes.");
            return;
        }

        String confirmacion = Entrada.leerTexto(
                "¿Quieres rechazar esta solicitud? (S/N): "
        );

        if (!confirmacion.equalsIgnoreCase("S")) {
            System.out.println("Operación cancelada.");
            return;
        }

        if (adopcionServicio.rechazarSolicitud(id)) {
            System.out.println("Solicitud rechazada correctamente.");
        } else {
            System.out.println("No se ha podido rechazar la solicitud.");
        }
    }

    // Añadir un nuevo seguimiento a una adopción.
    private void agregarSeguimiento() {

        System.out.println("\n========== AÑADIR SEGUIMIENTO ==========");

        String idTexto = Entrada.leerTexto("ID de la adopción: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        ObjectId id = new ObjectId(idTexto);

        Adopcion adopcion = adopcionServicio.buscarAdopcion(id);

        if (adopcion == null) {
            System.out.println("No se ha encontrado la adopción.");
            return;
        }

        if (!adopcion.getEstado().equalsIgnoreCase("Aprobada")) {
            System.out.println("Solo se pueden añadir seguimientos a adopciones aprobadas.");
            return;
        }

        Date fecha = Entrada.leerFecha("Fecha del seguimiento (dd/MM/yyyy): ");
        String descripcion = Entrada.leerTextoObligatorio("Descripción: ");
        String observaciones = Entrada.leerTexto("Observaciones: ");

        SeguimientoAdopcion seguimiento = new SeguimientoAdopcion(
                fecha,
                descripcion,
                observaciones
        );

        if (adopcionServicio.agregarSeguimiento(id, seguimiento)) {
            System.out.println("Seguimiento añadido correctamente.");
        } else {
            System.out.println("No se ha podido añadir el seguimiento.");
        }
    }

    // Consultar todos los seguimientos de una adopción.
    private void consultarSeguimiento() {

        String idTexto = Entrada.leerTexto("ID de la adopción: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        ObjectId id = new ObjectId(idTexto);

        Adopcion adopcion = adopcionServicio.buscarAdopcion(id);

        if (adopcion == null) {
            System.out.println("No se ha encontrado la adopción.");
            return;
        }

        List<SeguimientoAdopcion> seguimientos =
                adopcionServicio.consultarSeguimiento(id);

        if (seguimientos.isEmpty()) {
            System.out.println("Esta adopción no tiene seguimientos registrados.");
            return;
        }

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        System.out.println("\n========== SEGUIMIENTO DE ADOPCIÓN ==========");

        for (SeguimientoAdopcion seguimiento : seguimientos) {
            System.out.println("Fecha: " + formato.format(seguimiento.getFecha()));
            System.out.println("Descripción: " + seguimiento.getDescripcion());
            System.out.println("Observaciones: " + seguimiento.getObservaciones());
            System.out.println("--------------------------------------");
        }
    }

    // Eliminar una solicitud después de confirmar la operación.
    private void eliminarSolicitud() {

        System.out.println("\n========== ELIMINAR SOLICITUD ==========");

        String idTexto = Entrada.leerTexto("ID de la solicitud: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        ObjectId id = new ObjectId(idTexto);

        Adopcion adopcion = adopcionServicio.buscarAdopcion(id);

        if (adopcion == null) {
            System.out.println("No se ha encontrado la solicitud.");
            return;
        }

        mostrarAdopcion(adopcion);

        String confirmacion = Entrada.leerTexto(
                "¿Estás seguro de que quieres eliminarla? (S/N): "
        );

        if (!confirmacion.equalsIgnoreCase("S")) {
            System.out.println("Operación cancelada.");
            return;
        }

        if (adopcionServicio.eliminarAdopcion(id)) {
            System.out.println("Solicitud eliminada correctamente.");
        } else {
            System.out.println("No se ha podido eliminar la solicitud.");
        }
    }

    // Exportar todas las adopciones a un archivo JSON.
    private void exportarAdopcionesJSON() {

        List<Adopcion> adopciones = adopcionServicio.listarAdopciones();

        if (adopciones.isEmpty()) {
            System.out.println("No hay adopciones para exportar.");
            return;
        }

        ExportacionJSON.exportar(adopciones, "adopciones.json");
    }

    // Exportar todas las adopciones a un archivo XML.
    private void exportarAdopcionesXML() {

        List<Adopcion> adopciones = adopcionServicio.listarAdopciones();

        if (adopciones.isEmpty()) {
            System.out.println("No hay adopciones para exportar.");
            return;
        }

        ExportacionXML.exportarAdopciones(adopciones, "adopciones.xml");
    }

    // Mostrar los datos generales de una adopción.
    private void mostrarAdopcion(Adopcion adopcion) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        System.out.println("\n--------------------------------------");
        System.out.println("ID: " + adopcion.getId());
        System.out.println("ID del animal: " + adopcion.getAnimalId());
        System.out.println("ID del adoptante: " + adopcion.getAdoptanteId());
        System.out.println("Fecha de solicitud: "
                + formato.format(adopcion.getFechaSolicitud()));

        if (adopcion.getFechaResolucion() != null) {
            System.out.println("Fecha de resolución: "
                    + formato.format(adopcion.getFechaResolucion()));
        } else {
            System.out.println("Fecha de resolución: Pendiente");
        }

        System.out.println("Estado: " + adopcion.getEstado());
        System.out.println("Observaciones: " + adopcion.getObservaciones());
        System.out.println("Número de seguimientos: "
                + (adopcion.getSeguimiento() == null
                ? 0 : adopcion.getSeguimiento().size()));
        System.out.println("--------------------------------------");
    }
}
