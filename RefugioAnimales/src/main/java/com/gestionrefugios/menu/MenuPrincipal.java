
package com.gestionrefugios.menu;

import com.gestionrefugios.dao.AnimalDAO;
import com.gestionrefugios.dao.AdoptanteDAO;
import com.gestionrefugios.dao.AdopcionDAO;
import com.gestionrefugios.dao.RefugioDAO;
import com.gestionrefugios.dao.MetadatosDAO;

import com.gestionrefugios.servicios.AnimalServicio;
import com.gestionrefugios.servicios.AdoptanteServicio;
import com.gestionrefugios.servicios.AdopcionServicio;
import com.gestionrefugios.servicios.RefugioServicio;
import com.gestionrefugios.servicios.MetadatosServicio;

import com.gestionrefugios.utilidades.ConexionMongoDB;
import com.gestionrefugios.utilidades.Entrada;
import com.gestionrefugios.utilidades.ErroresMongoDB;
import com.mongodb.MongoException;

public class MenuPrincipal {

    private final AnimalServicio animalServicio;
    private final AdoptanteServicio adoptanteServicio;
    private final AdopcionServicio adopcionServicio;
    private final RefugioServicio refugioServicio;
    private final MetadatosServicio metadatosServicio;

    public MenuPrincipal(ConexionMongoDB conexion) {

        // Inicializamos los DAO.
        AnimalDAO animalDAO = new AnimalDAO(conexion.getDatabase());
        AdoptanteDAO adoptanteDAO = new AdoptanteDAO(conexion.getDatabase());
        AdopcionDAO adopcionDAO = new AdopcionDAO(conexion.getDatabase());
        RefugioDAO refugioDAO = new RefugioDAO(conexion.getDatabase());
        MetadatosDAO metadatosDAO = new MetadatosDAO(conexion.getDatabase());

        // Inicializamos los servicios.
        animalServicio = new AnimalServicio(animalDAO, adopcionDAO);
        adoptanteServicio = new AdoptanteServicio(adoptanteDAO, adopcionDAO);

        adopcionServicio = new AdopcionServicio(
                adopcionDAO,
                animalDAO,
                adoptanteDAO
        );

        refugioServicio = new RefugioServicio(refugioDAO);
        metadatosServicio = new MetadatosServicio(metadatosDAO);
    }

    public void mostrar() {

        int opcion;

        do {
            System.out.println("\n==================================");
            System.out.println("       GESTIÓN DEL REFUGIO");
            System.out.println("==================================");
            System.out.println("1. Gestión de animales");
            System.out.println("2. Gestión de adoptantes");
            System.out.println("3. Gestión de adopciones");
            System.out.println("4. Datos del refugio");
            System.out.println("5. Metadatos de MongoDB");
            System.out.println("0. Salir");
            System.out.println("==================================");

            opcion = Entrada.leerEntero("Selecciona una opción: ");

            try {
                switch (opcion) {
                case 1:
                    MenuAnimales menuAnimales =
                            new MenuAnimales(animalServicio);
                    menuAnimales.mostrar();
                    break;

                case 2:
                    MenuAdoptantes menuAdoptantes =
                            new MenuAdoptantes(adoptanteServicio);
                    menuAdoptantes.mostrar();
                    break;

                case 3:
                    MenuAdopciones menuAdopciones =
                            new MenuAdopciones(adopcionServicio);
                    menuAdopciones.mostrar();
                    break;

                case 4:
                    MenuRefugio menuRefugio =
                            new MenuRefugio(refugioServicio);
                    menuRefugio.mostrar();
                    break;

                case 5:
                    MenuMetadatos menuMetadatos =
                            new MenuMetadatos(metadatosServicio);
                    menuMetadatos.mostrar();
                    break;

                case 0:
                    System.out.println("Cerrando la aplicación...");
                    break;

                default:
                    System.out.println("Opción no válida.");
                }
            } catch (MongoException e) {
                ErroresMongoDB.mostrar(e);
            }

        } while (opcion != 0);
    }
}
