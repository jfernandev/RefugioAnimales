
package com.gestionrefugios.menu;

import com.gestionrefugios.modelo.Adoptante;
import com.gestionrefugios.modelo.PreferenciaAdopcion;
import com.gestionrefugios.servicios.AdoptanteServicio;
import com.gestionrefugios.utilidades.Entrada;
import com.gestionrefugios.utilidades.ExportacionJSON;
import com.gestionrefugios.utilidades.ExportacionXML;
import com.gestionrefugios.utilidades.ErroresMongoDB;
import com.mongodb.MongoException;
import org.bson.types.ObjectId;

import java.text.SimpleDateFormat;
import java.util.List;

public class MenuAdoptantes {

    private final AdoptanteServicio adoptanteServicio;

    public MenuAdoptantes(AdoptanteServicio adoptanteServicio) {
        this.adoptanteServicio = adoptanteServicio;
    }

    // Mostrar las opciones de gestión de adoptantes.
    public void mostrar() {

        int opcion;

        do {
            System.out.println("\n========== GESTIÓN DE ADOPTANTES ==========");
            System.out.println("1. Registrar adoptante");
            System.out.println("2. Listar adoptantes");
            System.out.println("3. Consultar adoptante por ID");
            System.out.println("4. Modificar adoptante");
            System.out.println("5. Eliminar adoptante");
            System.out.println("6. Consultar por DNI");
            System.out.println("7. Añadir preferencia de adopción");
            System.out.println("8. Exportar adoptantes a JSON");
            System.out.println("9. Exportar adoptantes a XML");
            System.out.println("0. Volver al menú principal");

            opcion = Entrada.leerEntero("Selecciona una opción: ");

            try {
                switch (opcion) {
                case 1:
                    registrarAdoptante();
                    break;
                case 2:
                    listarAdoptantes();
                    break;
                case 3:
                    consultarAdoptante();
                    break;
                case 4:
                    modificarAdoptante();
                    break;
                case 5:
                    eliminarAdoptante();
                    break;
                case 6:
                    consultarPorDni();
                    break;
                case 7:
                    agregarPreferencia();
                    break;
                case 8:
                    exportarAdoptantesJSON();
                    break;
                case 9:
                    exportarAdoptantesXML();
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

    // Registrar un nuevo adoptante.
    private void registrarAdoptante() {

        System.out.println("\n========== REGISTRAR ADOPTANTE ==========");

        String dni = Entrada.leerTextoObligatorio("DNI/NIE: ");
        String nombre = Entrada.leerTextoObligatorio("Nombre: ");
        String apellidos = Entrada.leerTextoObligatorio("Apellidos: ");
        String telefono = Entrada.leerTextoObligatorio("Teléfono: ");
        String direccion = Entrada.leerTexto("Dirección: ");
        String email = Entrada.leerTextoObligatorio("Correo electrónico: ");

        Adoptante adoptante = new Adoptante(
                dni,
                nombre,
                apellidos,
                telefono,
                direccion,
                email,
                new java.util.Date()
        );

        if (adoptanteServicio.registrarAdoptante(adoptante)) {
            System.out.println("Adoptante registrado correctamente.");
        } else {
            System.out.println("No se ha podido registrar. Comprueba los datos o si el DNI ya existe.");
        }
    }

    // Mostrar todos los adoptantes registrados.
    private void listarAdoptantes() {

        List<Adoptante> adoptantes = adoptanteServicio.listarAdoptantes();

        if (adoptantes.isEmpty()) {
            System.out.println("No hay adoptantes registrados.");
            return;
        }

        System.out.println("\n========== LISTADO DE ADOPTANTES ==========");

        for (Adoptante adoptante : adoptantes) {
            mostrarAdoptante(adoptante);
        }
    }

    // Consultar un adoptante mediante su ObjectId.
    private void consultarAdoptante() {

        String idTexto = Entrada.leerTexto("Introduce el ID del adoptante: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        Adoptante adoptante =
                adoptanteServicio.buscarAdoptante(new ObjectId(idTexto));

        if (adoptante == null) {
            System.out.println("No se ha encontrado el adoptante.");
        } else {
            mostrarAdoptante(adoptante);
        }
    }

    // Modificar los datos de un adoptante.
    private void modificarAdoptante() {

        System.out.println("\n========== MODIFICAR ADOPTANTE ==========");

        String idTexto = Entrada.leerTexto("Introduce el ID del adoptante: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        Adoptante adoptante =
                adoptanteServicio.buscarAdoptante(new ObjectId(idTexto));

        if (adoptante == null) {
            System.out.println("No se ha encontrado el adoptante.");
            return;
        }

        System.out.println("\nDatos actuales:");
        mostrarAdoptante(adoptante);

        System.out.println("\nIntroduce los nuevos datos:");

        String dni = Entrada.leerTextoObligatorio("DNI/NIE: ");
        String nombre = Entrada.leerTextoObligatorio("Nombre: ");
        String apellidos = Entrada.leerTextoObligatorio("Apellidos: ");
        String telefono = Entrada.leerTextoObligatorio("Teléfono: ");
        String direccion = Entrada.leerTexto("Dirección: ");
        String email = Entrada.leerTextoObligatorio("Correo electrónico: ");

        adoptante.setDni(dni);
        adoptante.setNombre(nombre);
        adoptante.setApellidos(apellidos);
        adoptante.setTelefono(telefono);
        adoptante.setDireccion(direccion);
        adoptante.setEmail(email);

        if (adoptanteServicio.actualizarAdoptante(adoptante)) {
            System.out.println("Adoptante actualizado correctamente.");
        } else {
            System.out.println("No se ha podido actualizar. Comprueba los datos o si el DNI ya existe.");
        }
    }

    // Eliminar un adoptante después de confirmar la operación.
    private void eliminarAdoptante() {

        System.out.println("\n========== ELIMINAR ADOPTANTE ==========");

        String idTexto = Entrada.leerTexto("Introduce el ID del adoptante: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        ObjectId id = new ObjectId(idTexto);

        Adoptante adoptante = adoptanteServicio.buscarAdoptante(id);

        if (adoptante == null) {
            System.out.println("No se ha encontrado el adoptante.");
            return;
        }

        mostrarAdoptante(adoptante);

        String confirmacion = Entrada.leerTexto(
                "¿Estás seguro de que quieres eliminarlo? (S/N): "
        );

        if (!confirmacion.equalsIgnoreCase("S")) {
            System.out.println("Operación cancelada.");
            return;
        }

        if (adoptanteServicio.eliminarAdoptante(id)) {
            System.out.println("Adoptante eliminado correctamente.");
        } else {
            System.out.println("No se ha podido eliminar el adoptante.");
        }
    }

    // Buscar un adoptante utilizando su DNI.
    private void consultarPorDni() {

        String dni = Entrada.leerTexto("Introduce el DNI/NIE: ");

        Adoptante adoptante = adoptanteServicio.buscarPorDni(dni);

        if (adoptante == null) {
            System.out.println("No se ha encontrado ningún adoptante con ese DNI.");
        } else {
            mostrarAdoptante(adoptante);
        }
    }

    // Añadir una preferencia de adopción.
    private void agregarPreferencia() {

        System.out.println("\n========== AÑADIR PREFERENCIA ==========");

        String idTexto = Entrada.leerTexto("Introduce el ID del adoptante: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        ObjectId id = new ObjectId(idTexto);

        Adoptante adoptante = adoptanteServicio.buscarAdoptante(id);

        if (adoptante == null) {
            System.out.println("No se ha encontrado el adoptante.");
            return;
        }

        System.out.println("Adoptante seleccionado: "
                + adoptante.getNombre() + " " + adoptante.getApellidos());

        String especie = Entrada.leerTextoObligatorio("Especie preferida: ");
        String tamano = Entrada.leerTextoObligatorio("Tamaño preferido: ");
        int edadMaxima = Entrada.leerEnteroNoNegativo("Edad máxima: ");

        PreferenciaAdopcion preferencia = new PreferenciaAdopcion(
                especie,
                tamano,
                edadMaxima
        );

        if (adoptanteServicio.agregarPreferencia(id, preferencia)) {
            System.out.println("Preferencia añadida correctamente.");
        } else {
            System.out.println("No se ha podido añadir la preferencia.");
        }
    }

    // Exportar todos los adoptantes a un archivo JSON.
    private void exportarAdoptantesJSON() {

        List<Adoptante> adoptantes = adoptanteServicio.listarAdoptantes();

        if (adoptantes.isEmpty()) {
            System.out.println("No hay adoptantes para exportar.");
            return;
        }

        ExportacionJSON.exportar(adoptantes, "adoptantes.json");
    }

    // Exportar todos los adoptantes a un archivo XML.
    private void exportarAdoptantesXML() {

        List<Adoptante> adoptantes = adoptanteServicio.listarAdoptantes();

        if (adoptantes.isEmpty()) {
            System.out.println("No hay adoptantes para exportar.");
            return;
        }

        ExportacionXML.exportarAdoptantes(adoptantes, "adoptantes.xml");
    }

    // Mostrar los datos de un adoptante y sus preferencias.
    private void mostrarAdoptante(Adoptante adoptante) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        System.out.println("\n--------------------------------------");
        System.out.println("ID: " + adoptante.getId());
        System.out.println("DNI/NIE: " + adoptante.getDni());
        System.out.println("Nombre: " + adoptante.getNombre());
        System.out.println("Apellidos: " + adoptante.getApellidos());
        System.out.println("Teléfono: " + adoptante.getTelefono());
        System.out.println("Dirección: " + adoptante.getDireccion());
        System.out.println("Email: " + adoptante.getEmail());
        System.out.println("Fecha de registro: "
                + formato.format(adoptante.getFechaRegistro()));

        System.out.println("\nPreferencias de adopción:");

        if (adoptante.getPreferencias() == null
                || adoptante.getPreferencias().isEmpty()) {

            System.out.println("No hay preferencias registradas.");

        } else {

            for (PreferenciaAdopcion preferencia : adoptante.getPreferencias()) {
                System.out.println("- Especie: " + preferencia.getEspecie());
                System.out.println("  Tamaño: " + preferencia.getTamano());
                System.out.println("  Edad máxima: " + preferencia.getEdadMaxima());
            }
        }

        System.out.println("--------------------------------------");
    }
}
