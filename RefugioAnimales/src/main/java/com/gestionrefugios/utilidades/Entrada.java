
package com.gestionrefugios.utilidades;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class Entrada {

    // Scanner compartido para toda la aplicación.
    private static final Scanner scanner = new Scanner(System.in);

    // Leer una cadena de texto.
    public static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return leerLinea().trim();
    }

    // Leer una cadena que no puede quedar vacía.
    public static String leerTextoObligatorio(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);

            if (!texto.isEmpty()) {
                return texto;
            }

            System.out.println("Este campo es obligatorio.");
        }
    }

    // Leer un número entero controlando posibles errores.
    public static int leerEntero(String mensaje) {

        while (true) {
            try {
                System.out.print(mensaje);
                int numero = Integer.parseInt(leerLinea().trim());

                return numero;

            } catch (NumberFormatException e) {
                System.out.println("Debes introducir un número entero válido.");
            }
        }
    }

    // Leer un número entero que no puede ser negativo.
    public static int leerEnteroNoNegativo(String mensaje) {
        while (true) {
            int numero = leerEntero(mensaje);

            if (numero >= 0) {
                return numero;
            }

            System.out.println("El valor no puede ser negativo.");
        }
    }

    // Leer una fecha con formato dd/MM/yyyy.
    public static Date leerFecha(String mensaje) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        // Evitamos que se acepten fechas incorrectas.
        formato.setLenient(false);

        while (true) {
            System.out.print(mensaje);
            String texto = leerLinea().trim();
            ParsePosition posicion = new ParsePosition(0);
            Date fecha = formato.parse(texto, posicion);

            if (fecha != null && posicion.getIndex() == texto.length()) {
                return fecha;
            }

            System.out.println("Fecha incorrecta. Utiliza el formato dd/MM/yyyy.");
        }
    }

    private static String leerLinea() {
        if (!scanner.hasNextLine()) {
            throw new FinDeEntradaException();
        }

        return scanner.nextLine();
    }

    public static final class FinDeEntradaException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
