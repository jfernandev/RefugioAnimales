package com.gestionrefugios.utilidades;

import com.mongodb.MongoException;
import com.mongodb.MongoSocketException;
import com.mongodb.MongoTimeoutException;

public final class ErroresMongoDB {

    private ErroresMongoDB() {
    }

    public static void mostrar(MongoException excepcion) {
        if (excepcion instanceof MongoSocketException
                || excepcion instanceof MongoTimeoutException) {
            System.out.println("Error de conexión o tiempo de espera con MongoDB: "
                    + excepcion.getMessage());
        } else {
            System.out.println("Error al realizar la operación en MongoDB: "
                    + excepcion.getMessage());
        }
    }
}
