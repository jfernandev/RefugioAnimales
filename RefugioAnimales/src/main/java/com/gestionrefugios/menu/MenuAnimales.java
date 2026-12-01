
package com.gestionrefugios.menu;

import com.gestionrefugios.modelo.Animal;
import com.gestionrefugios.modelo.RegistroMedico;
import com.gestionrefugios.servicios.AnimalServicio;
import com.gestionrefugios.utilidades.Entrada;
import com.gestionrefugios.utilidades.ExportacionJSON;
import com.gestionrefugios.utilidades.ExportacionXML;
import com.gestionrefugios.utilidades.ErroresMongoDB;
import com.mongodb.MongoException;
import org.bson.types.ObjectId;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class MenuAnimales {

    private final AnimalServicio animalServicio;

    public MenuAnimales(AnimalServicio animalServicio) {
        this.animalServicio = animalServicio;
    }

    // Mostrar las opciones de gestión de animales.
    public void mostrar() {

        int opcion;

        do {
            System.out.println("\n========== GESTIÓN DE ANIMALES ==========");
            System.out.println("1. Registrar animal");
            System.out.println("2. Listar animales");
            System.out.println("3. Consultar animal por ID");
            System.out.println("4. Modificar animal");
            System.out.println("5. Eliminar animal");
            System.out.println("6. Consultar historial médico");
            System.out.println("7. Añadir registro médico");
            System.out.println("8. Exportar animales a JSON");
            System.out.println("9. Exportar animales a XML");
            System.out.println("0. Volver al menú principal");

            opcion = Entrada.leerEntero("Selecciona una opción: ");

            try {
                switch (opcion) {
                case 1:
                    registrarAnimal();
                    break;
                case 2:
                    listarAnimales();
                    break;
                case 3:
                    consultarAnimal();
                    break;
                case 4:
                    modificarAnimal();
                    break;
                case 5:
                    eliminarAnimal();
                    break;
                case 6:
                    consultarHistorial();
                    break;
                case 7:
                    agregarRegistroMedico();
                    break;
                case 8:
                    exportarAnimalesJSON();
                    break;
                case 9:
                    exportarAnimalesXML();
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

    // Registrar un nuevo animal.
    private void registrarAnimal() {

        System.out.println("\n========== REGISTRAR ANIMAL ==========");

        String nombre = Entrada.leerTextoObligatorio("Nombre: ");
        String especie = Entrada.leerTextoObligatorio("Especie: ");
        String raza = Entrada.leerTexto("Raza: ");
        int edad = Entrada.leerEnteroNoNegativo("Edad: ");
        String sexo = Entrada.leerTexto("Sexo: ");
        String descripcion = Entrada.leerTexto("Descripción: ");
        Date fechaIngreso = Entrada.leerFecha("Fecha de ingreso (dd/MM/yyyy): ");

        System.out.println("\nEstados disponibles:");
        System.out.println("1. Disponible");
        System.out.println("2. Reservado");
        System.out.println("3. Adoptado");
        System.out.println("4. Tratamiento");

        int opcionEstado = Entrada.leerEntero("Selecciona el estado: ");

        String estado;

        switch (opcionEstado) {
            case 1:
                estado = "Disponible";
                break;
            case 2:
                estado = "Reservado";
                break;
            case 3:
                estado = "Adoptado";
                break;
            case 4:
                estado = "Tratamiento";
                break;
            default:
                System.out.println("Estado no válido.");
                return;
        }

        Animal animal = new Animal(
                nombre, especie, raza, edad, sexo,
                descripcion, fechaIngreso, estado
        );

        if (animalServicio.registrarAnimal(animal)) {
            System.out.println("Animal registrado correctamente.");
        } else {
            System.out.println("No se ha podido registrar el animal. Comprueba los datos.");
        }
    }

    // Mostrar todos los animales registrados.
    private void listarAnimales() {

        List<Animal> animales = animalServicio.listarAnimales();

        if (animales.isEmpty()) {
            System.out.println("No hay animales registrados.");
            return;
        }

        System.out.println("\n========== LISTADO DE ANIMALES ==========");

        for (Animal animal : animales) {
            mostrarAnimal(animal);
        }
    }

    // Consultar un animal utilizando su ObjectId.
    private void consultarAnimal() {

        String idTexto = Entrada.leerTexto("Introduce el ID del animal: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        Animal animal = animalServicio.buscarAnimal(new ObjectId(idTexto));

        if (animal == null) {
            System.out.println("No se ha encontrado el animal.");
        } else {
            mostrarAnimal(animal);
        }
    }

    // Modificar los datos de un animal.
    private void modificarAnimal() {

        System.out.println("\n========== MODIFICAR ANIMAL ==========");

        String idTexto = Entrada.leerTexto("Introduce el ID del animal: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        Animal animal = animalServicio.buscarAnimal(new ObjectId(idTexto));

        if (animal == null) {
            System.out.println("No se ha encontrado el animal.");
            return;
        }

        System.out.println("\nDatos actuales del animal:");
        mostrarAnimal(animal);

        System.out.println("\nIntroduce los nuevos datos:");

        String nombre = Entrada.leerTextoObligatorio("Nombre: ");
        String especie = Entrada.leerTextoObligatorio("Especie: ");
        String raza = Entrada.leerTexto("Raza: ");
        int edad = Entrada.leerEnteroNoNegativo("Edad: ");
        String sexo = Entrada.leerTexto("Sexo: ");
        String descripcion = Entrada.leerTexto("Descripción: ");
        Date fechaIngreso = Entrada.leerFecha("Fecha de ingreso (dd/MM/yyyy): ");

        System.out.println("\nEstados disponibles:");
        System.out.println("1. Disponible");
        System.out.println("2. Reservado");
        System.out.println("3. Adoptado");
        System.out.println("4. Tratamiento");

        int opcionEstado = Entrada.leerEntero("Selecciona el estado: ");

        String estado;

        switch (opcionEstado) {
            case 1:
                estado = "Disponible";
                break;
            case 2:
                estado = "Reservado";
                break;
            case 3:
                estado = "Adoptado";
                break;
            case 4:
                estado = "Tratamiento";
                break;
            default:
                System.out.println("Estado no válido.");
                return;
        }

        animal.setNombre(nombre);
        animal.setEspecie(especie);
        animal.setRaza(raza);
        animal.setEdad(edad);
        animal.setSexo(sexo);
        animal.setDescripcion(descripcion);
        animal.setFechaIngreso(fechaIngreso);
        animal.setEstado(estado);

        if (animalServicio.actualizarAnimal(animal)) {
            System.out.println("Animal actualizado correctamente.");
        } else {
            System.out.println("No se ha podido actualizar el animal.");
        }
    }

    // Eliminar un animal después de confirmar la operación.
    private void eliminarAnimal() {

        System.out.println("\n========== ELIMINAR ANIMAL ==========");

        String idTexto = Entrada.leerTexto("Introduce el ID del animal: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        ObjectId id = new ObjectId(idTexto);

        Animal animal = animalServicio.buscarAnimal(id);

        if (animal == null) {
            System.out.println("No se ha encontrado el animal.");
            return;
        }

        System.out.println("\nAnimal que se va a eliminar:");
        mostrarAnimal(animal);

        String confirmacion = Entrada.leerTexto(
                "¿Estás seguro de que quieres eliminarlo? (S/N): "
        );

        if (!confirmacion.equalsIgnoreCase("S")) {
            System.out.println("Operación cancelada.");
            return;
        }

        if (animalServicio.eliminarAnimal(id)) {
            System.out.println("Animal eliminado correctamente.");
        } else {
            System.out.println("No se ha podido eliminar el animal.");
        }
    }

    // Consultar el historial médico de un animal.
    private void consultarHistorial() {

        String idTexto = Entrada.leerTexto("Introduce el ID del animal: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        List<RegistroMedico> historial =
                animalServicio.consultarHistorial(new ObjectId(idTexto));

        if (historial.isEmpty()) {
            System.out.println("No hay registros médicos o el animal no existe.");
            return;
        }

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        System.out.println("\n========== HISTORIAL MÉDICO ==========");

        for (RegistroMedico registro : historial) {
            System.out.println("Fecha: " + formato.format(registro.getFecha()));
            System.out.println("Descripción: " + registro.getDescripcion());
            System.out.println("Tratamiento: " + registro.getTratamiento());
            System.out.println("Observaciones: " + registro.getObservaciones());
            System.out.println("--------------------------------------");
        }
    }

    // Añadir un nuevo registro al historial médico.
    private void agregarRegistroMedico() {

        System.out.println("\n========== AÑADIR REGISTRO MÉDICO ==========");

        String idTexto = Entrada.leerTexto("Introduce el ID del animal: ");

        if (!ObjectId.isValid(idTexto)) {
            System.out.println("El identificador no tiene un formato válido.");
            return;
        }

        ObjectId id = new ObjectId(idTexto);

        Animal animal = animalServicio.buscarAnimal(id);

        if (animal == null) {
            System.out.println("No se ha encontrado el animal.");
            return;
        }

        System.out.println("Animal seleccionado: " + animal.getNombre());

        Date fecha = Entrada.leerFecha("Fecha del registro (dd/MM/yyyy): ");
        String descripcion = Entrada.leerTextoObligatorio("Descripción: ");
        String tratamiento = Entrada.leerTexto("Tratamiento: ");
        String observaciones = Entrada.leerTexto("Observaciones: ");

        // Creamos el registro médico.
        RegistroMedico registro = new RegistroMedico(
                fecha,
                descripcion,
                tratamiento,
                observaciones
        );

        // Enviamos el registro al servicio.
        if (animalServicio.agregarRegistroMedico(id, registro)) {
            System.out.println("Registro médico añadido correctamente.");
        } else {
            System.out.println("No se ha podido añadir el registro médico.");
        }
    }

    // Exportar todos los animales a un archivo JSON.
    private void exportarAnimalesJSON() {

        List<Animal> animales = animalServicio.listarAnimales();

        if (animales.isEmpty()) {
            System.out.println("No hay animales para exportar.");
            return;
        }

        ExportacionJSON.exportar(animales, "animales.json");
    }

    // Exportar todos los animales a un archivo XML.
    private void exportarAnimalesXML() {

        List<Animal> animales = animalServicio.listarAnimales();

        if (animales.isEmpty()) {
            System.out.println("No hay animales para exportar.");
            return;
        }

        ExportacionXML.exportarAnimales(animales, "animales.xml");
    }

    // Mostrar los datos generales de un animal.
    private void mostrarAnimal(Animal animal) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        System.out.println("\n--------------------------------------");
        System.out.println("ID: " + animal.getId());
        System.out.println("Nombre: " + animal.getNombre());
        System.out.println("Especie: " + animal.getEspecie());
        System.out.println("Raza: " + animal.getRaza());
        System.out.println("Edad: " + animal.getEdad());
        System.out.println("Sexo: " + animal.getSexo());
        System.out.println("Descripción: " + animal.getDescripcion());
        System.out.println("Fecha de ingreso: " + formato.format(animal.getFechaIngreso()));
        System.out.println("Estado: " + animal.getEstado());
        System.out.println("--------------------------------------");
    }
}
