package com.gestionrefugios;

import com.gestionrefugios.dao.RefugioDAO;
import com.gestionrefugios.modelo.Refugio;
import com.gestionrefugios.utilidades.ConexionMongoDB;
import com.mongodb.MongoException;

public class App {

    public static void main(String[] args) {

        try (ConexionMongoDB conexion = new ConexionMongoDB()) {

            RefugioDAO refugioDAO = new RefugioDAO(conexion.getDatabase());

            // Consultamos los datos del refugio.
            Refugio refugio = refugioDAO.consultar();

            if (refugio != null) {

                System.out.println("===== DATOS DEL REFUGIO =====");
                System.out.println("Nombre: " + refugio.getNombre());
                System.out.println("Fecha de apertura: " + refugio.getFechaApertura());
                System.out.println("Dirección: " + refugio.getDireccion());
                System.out.println("CIF: " + refugio.getCif());
                System.out.println("Teléfono: " + refugio.getTelefono());
                System.out.println("Email: " + refugio.getEmail());

            } else {
                System.out.println("No se han encontrado los datos del refugio.");
            }

        } catch (MongoException e) {
            System.out.println("Error al consultar MongoDB: " + e.getMessage());
        }
    }
}