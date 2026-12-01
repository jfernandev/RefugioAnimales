
package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.AdopcionDAO;
import com.gestionrefugios.dao.AnimalDAO;
import com.gestionrefugios.dao.AdoptanteDAO;
import com.gestionrefugios.modelo.Adopcion;
import com.gestionrefugios.modelo.Animal;
import com.gestionrefugios.modelo.Adoptante;
import com.gestionrefugios.modelo.SeguimientoAdopcion;
import com.mongodb.MongoException;
import org.bson.types.ObjectId;

import java.util.Date;
import java.util.List;
import java.util.Objects;

public class AdopcionServicio {

    private final AdopcionDAO adopcionDAO;
    private final AnimalDAO animalDAO;
    private final AdoptanteDAO adoptanteDAO;

    public AdopcionServicio(AdopcionDAO adopcionDAO,
                            AnimalDAO animalDAO,
                            AdoptanteDAO adoptanteDAO) {

        this.adopcionDAO = adopcionDAO;
        this.animalDAO = animalDAO;
        this.adoptanteDAO = adoptanteDAO;
    }

    // Registrar una nueva solicitud de adopción.
    public boolean registrarSolicitud(Adopcion adopcion) {

        if (adopcion == null
                || adopcion.getAnimalId() == null
                || adopcion.getAdoptanteId() == null
                || adopcion.getFechaSolicitud() == null) {

            return false;
        }

        // Comprobar que el animal y el adoptante existen.
        Animal animal = animalDAO.buscarPorId(adopcion.getAnimalId());
        Adoptante adoptante = adoptanteDAO.buscarPorId(adopcion.getAdoptanteId());

        if (animal == null || adoptante == null) {
            return false;
        }

        // Solo se pueden solicitar animales disponibles.
        if (!"Disponible".equalsIgnoreCase(animal.getEstado())) {
            return false;
        }

        // Comprobar que el animal no tenga otra solicitud pendiente.
        List<Adopcion> solicitudes =
                adopcionDAO.buscarPorAnimal(adopcion.getAnimalId());

        for (Adopcion solicitud : solicitudes) {

            if ("Pendiente".equalsIgnoreCase(solicitud.getEstado())) {
                System.out.println("Este animal ya tiene una solicitud pendiente.");
                return false;
            }
        }

        // Una nueva solicitud siempre comienza como pendiente.
        adopcion.setEstado("Pendiente");
        adopcion.setFechaResolucion(null);
        adopcion.setSeguimiento(List.of());

        adopcionDAO.insertar(adopcion);
        return true;
    }

    // Consultar todas las solicitudes.
    public List<Adopcion> listarAdopciones() {
        return adopcionDAO.listarTodas();
    }

    // Buscar una solicitud por su identificador.
    public Adopcion buscarAdopcion(ObjectId id) {

        if (id == null) {
            return null;
        }

        return adopcionDAO.buscarPorId(id);
    }

    // Consultar las solicitudes de un adoptante.
    public List<Adopcion> buscarPorAdoptante(ObjectId adoptanteId) {

        if (adoptanteId == null) {
            return List.of();
        }

        return adopcionDAO.buscarPorAdoptante(adoptanteId);
    }

    // Consultar las solicitudes de un animal.
    public List<Adopcion> buscarPorAnimal(ObjectId animalId) {

        if (animalId == null) {
            return List.of();
        }

        return adopcionDAO.buscarPorAnimal(animalId);
    }

    // Modificar una solicitud existente.
    public boolean actualizarAdopcion(Adopcion adopcion) {

        if (adopcion == null || adopcion.getId() == null
                || adopcion.getAnimalId() == null
                || adopcion.getAdoptanteId() == null
                || adopcion.getFechaSolicitud() == null) {
            return false;
        }

        Adopcion existente = adopcionDAO.buscarPorId(adopcion.getId());

        if (existente == null
                || "Aprobada".equalsIgnoreCase(existente.getEstado())
                || !Objects.equals(adopcion.getEstado(), existente.getEstado())) {
            return false;
        }

        if (animalDAO.buscarPorId(adopcion.getAnimalId()) == null
                || adoptanteDAO.buscarPorId(adopcion.getAdoptanteId()) == null) {
            return false;
        }

        // Actualizar únicamente los campos editables desde el menú.
        existente.setAnimalId(adopcion.getAnimalId());
        existente.setAdoptanteId(adopcion.getAdoptanteId());
        existente.setFechaSolicitud(adopcion.getFechaSolicitud());
        existente.setObservaciones(adopcion.getObservaciones());

        return adopcionDAO.actualizar(existente);
    }

    // Aprobar una solicitud.
    public boolean aprobarSolicitud(ObjectId id) {

        Adopcion adopcion = buscarAdopcion(id);

        if (adopcion == null
                || !"Pendiente".equalsIgnoreCase(adopcion.getEstado())) {
            return false;
        }

        // Comprobar que el animal y el adoptante siguen existiendo.
        Animal animal = animalDAO.buscarPorId(adopcion.getAnimalId());
        Adoptante adoptante = adoptanteDAO.buscarPorId(adopcion.getAdoptanteId());

        if (animal == null || adoptante == null
                || !"Disponible".equalsIgnoreCase(animal.getEstado())) {
            return false;
        }

        // Guardar el estado anterior por si hay que restaurarlo.
        String estadoAnterior = animal.getEstado();

        // El animal pasa a estar adoptado.
        animal.setEstado("Adoptado");

        try {
            if (!animalDAO.actualizar(animal)) {
                return false;
            }
        } catch (MongoException e) {
            System.out.println("Error al actualizar el estado del animal: "
                    + e.getMessage());
            return false;
        }

        // Actualizar el estado de la solicitud.
        adopcion.setEstado("Aprobada");
        adopcion.setFechaResolucion(new Date());

        boolean adopcionActualizada;
        try {
            adopcionActualizada = adopcionDAO.actualizar(adopcion);
        } catch (MongoException e) {
            System.out.println("Error al actualizar la solicitud de adopción: "
                    + e.getMessage());
            adopcionActualizada = false;
        }

        if (!adopcionActualizada) {
            boolean animalRestaurado;
            animal.setEstado(estadoAnterior);

            try {
                animalRestaurado = animalDAO.actualizar(animal);
            } catch (MongoException e) {
                animalRestaurado = false;
            }

            if (!animalRestaurado) {
                System.out.println(
                        "No se pudo restaurar el estado anterior del animal. "
                                + "Puede existir una inconsistencia que requiere revisión."
                );
            } else {
                System.out.println(
                        "No se pudo actualizar la adopción; se restauró el estado anterior del animal."
                );
            }

            return false;
        }

        return true;
    }

    // Rechazar una solicitud.
    public boolean rechazarSolicitud(ObjectId id) {

        Adopcion adopcion = buscarAdopcion(id);

        if (adopcion == null
                || !"Pendiente".equalsIgnoreCase(adopcion.getEstado())) {
            return false;
        }

        adopcion.setEstado("Rechazada");
        adopcion.setFechaResolucion(new Date());

        return adopcionDAO.actualizar(adopcion);
    }

    // Añadir un seguimiento a una adopción aprobada.
    public boolean agregarSeguimiento(ObjectId id, SeguimientoAdopcion seguimiento) {

        if (id == null || seguimiento == null
                || seguimiento.getFecha() == null
                || seguimiento.getDescripcion() == null
                || seguimiento.getDescripcion().trim().isEmpty()) {

            return false;
        }

        Adopcion adopcion = buscarAdopcion(id);

        if (adopcion == null
                || !"Aprobada".equalsIgnoreCase(adopcion.getEstado())) {
            return false;
        }

        return adopcionDAO.agregarSeguimiento(id, seguimiento);
    }

    // Consultar el seguimiento de una adopción.
    public List<SeguimientoAdopcion> consultarSeguimiento(ObjectId id) {

        Adopcion adopcion = buscarAdopcion(id);

        if (adopcion == null) {
            return List.of();
        }

        return adopcionDAO.consultarSeguimiento(id);
    }

    // Eliminar una solicitud.
    // Eliminar una solicitud.
    public boolean eliminarAdopcion(ObjectId id) {

        if (id == null) {
            return false;
        }

        // Comprobar que la adopción existe.
        Adopcion adopcion = adopcionDAO.buscarPorId(id);

        if (adopcion == null) {
            return false;
        }

        // No permitir eliminar adopciones aprobadas para conservar su historial.
        if ("Aprobada".equalsIgnoreCase(adopcion.getEstado())) {
            System.out.println(
                    "No se puede eliminar una adopción aprobada. " +
                            "Debe conservarse su historial."
            );
            return false;
        }

        return adopcionDAO.eliminar(id);
    }
}
