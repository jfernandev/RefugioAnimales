
package com.gestionrefugios.menu;

import com.gestionrefugios.modelo.Refugio;
import com.gestionrefugios.servicios.RefugioServicio;
import com.gestionrefugios.utilidades.Entrada;
import com.gestionrefugios.utilidades.ErroresMongoDB;
import com.mongodb.MongoException;

import java.text.SimpleDateFormat;

public class MenuRefugio {

    private final RefugioServicio refugioServicio;

    public MenuRefugio(RefugioServicio refugioServicio) {
        this.refugioServicio = refugioServicio;
    }

    // Mostrar las opciones de gestión del refugio.
    public void mostrar() {

        int opcion;

        do {
            System.out.println("\n========== DATOS DEL REFUGIO ==========");
            System.out.println("1. Consultar datos del refugio");
            System.out.println("2. Modificar datos del refugio");
            System.out.println("0. Volver al menú principal");

            opcion = Entrada.leerEntero("Selecciona una opción: ");

            try {
                switch (opcion) {
                case 1:
                    consultarRefugio();
                    break;
                case 2:
                    modificarRefugio();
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

    // Consultar y mostrar los datos del refugio.
    private void consultarRefugio() {

        Refugio refugio = refugioServicio.consultarRefugio();

        if (refugio == null) {
            System.out.println("No se han encontrado los datos del refugio.");
            return;
        }

        mostrarDatos(refugio);
    }

    // Modificar los datos del refugio.
    private void modificarRefugio() {

        System.out.println("\n========== MODIFICAR REFUGIO ==========");

        Refugio refugio = refugioServicio.consultarRefugio();

        if (refugio == null) {
            System.out.println("No se han encontrado los datos del refugio.");
            return;
        }

        System.out.println("\nDatos actuales:");
        mostrarDatos(refugio);

        System.out.println("\nIntroduce los nuevos datos:");

        String nombre = Entrada.leerTexto("Nombre: ");
        java.util.Date fechaApertura =
                Entrada.leerFecha("Fecha de apertura (dd/MM/yyyy): ");
        String direccion = Entrada.leerTexto("Dirección: ");
        String cif = Entrada.leerTexto("CIF: ");
        String telefono = Entrada.leerTexto("Teléfono: ");
        String email = Entrada.leerTexto("Correo electrónico: ");

        // Actualizamos los datos del objeto.
        refugio.setNombre(nombre);
        refugio.setFechaApertura(fechaApertura);
        refugio.setDireccion(direccion);
        refugio.setCif(cif);
        refugio.setTelefono(telefono);
        refugio.setEmail(email);

        if (refugioServicio.actualizarRefugio(refugio)) {
            System.out.println("Datos del refugio actualizados correctamente.");
        } else {
            System.out.println("No se han podido actualizar los datos.");
        }
    }

    // Mostrar todos los datos del refugio.
    private void mostrarDatos(Refugio refugio) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        System.out.println("\n========== INFORMACIÓN DEL REFUGIO ==========");
        System.out.println("ID: " + refugio.getId());
        System.out.println("Nombre: " + refugio.getNombre());
        System.out.println("Fecha de apertura: "
                + formato.format(refugio.getFechaApertura()));
        System.out.println("Dirección: " + refugio.getDireccion());
        System.out.println("CIF: " + refugio.getCif());
        System.out.println("Teléfono: " + refugio.getTelefono());
        System.out.println("Correo electrónico: " + refugio.getEmail());
        System.out.println("=============================================");
    }
}
