
package com.gestionrefugios.utilidades;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Scanner;

public class Entrada {

    // Scanner compartido para toda la aplicación.
    private static final Scanner scanner = new Scanner(System.in);

    // Leer una cadena de texto.
    public static String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    // Leer un número entero controlando posibles errores.
    public static int leerEntero(String mensaje) {

        while (true) {
            try {
                System.out.print(mensaje);
                int numero = Integer.parseInt(scanner.nextLine());

                return numero;

            } catch (NumberFormatException e) {
                System.out.println("Debes introducir un número entero válido.");
            }
        }
    }

    // Leer una fecha con formato dd/MM/yyyy.
    public static Date leerFecha(String mensaje) {

        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        // Evitamos que se acepten fechas incorrectas.
        formato.setLenient(false);

        while (true) {
            try {
                System.out.print(mensaje);
                return formato.parse(scanner.nextLine());

            } catch (ParseException e) {
                System.out.println("Fecha incorrecta. Utiliza el formato dd/MM/yyyy.");
            }
        }
    }
}
