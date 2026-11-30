
package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.AdopcionDAO;
import com.gestionrefugios.dao.AnimalDAO;
import com.gestionrefugios.dao.AdoptanteDAO;
import com.gestionrefugios.modelo.Adopcion;
import com.gestionrefugios.modelo.Animal;
import com.gestionrefugios.modelo.Adoptante;
import com.gestionrefugios.modelo.SeguimientoAdopcion;
import org.bson.types.ObjectId;

import java.util.Date;
import java.util.List;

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

        // Comprobamos que el animal y el adoptante existen.
        Animal animal = animalDAO.buscarPorId(adopcion.getAnimalId());
        Adoptante adoptante = adoptanteDAO.buscarPorId(adopcion.getAdoptanteId());

        if (animal == null || adoptante == null) {
            return false;
        }

        // Solo se pueden solicitar animales disponibles.
        if (!"Disponible".equalsIgnoreCase(animal.getEstado())) {
            return false;
        }

        // Una nueva solicitud siempre comienza como pendiente.
        adopcion.setEstado("Pendiente");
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

        if (adopcion == null || adopcion.getId() == null) {
            return false;
        }

        if (adopcionDAO.buscarPorId(adopcion.getId()) == null) {
            return false;
        }

        return adopcionDAO.actualizar(adopcion);
    }

    // Aprobar una solicitud.
    public boolean aprobarSolicitud(ObjectId id) {

        Adopcion adopcion = buscarAdopcion(id);

        if (adopcion == null || !"Pendiente".equalsIgnoreCase(adopcion.getEstado())) {
            return false;
        }

        Animal animal = animalDAO.buscarPorId(adopcion.getAnimalId());

        if (animal == null || !"Disponible".equalsIgnoreCase(animal.getEstado())) {
            return false;
        }

        adopcion.setEstado("Aprobada");
        adopcion.setFechaResolucion(new Date());

        // El animal pasa a estar adoptado.
        animal.setEstado("Adoptado");

        if (!animalDAO.actualizar(animal)) {
            return false;
        }

        return adopcionDAO.actualizar(adopcion);
    }

    // Rechazar una solicitud.
    public boolean rechazarSolicitud(ObjectId id) {

        Adopcion adopcion = buscarAdopcion(id);

        if (adopcion == null || !"Pendiente".equalsIgnoreCase(adopcion.getEstado())) {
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

        if (adopcion == null || !"Aprobada".equalsIgnoreCase(adopcion.getEstado())) {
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
    public boolean eliminarAdopcion(ObjectId id) {

        if (id == null) {
            return false;
        }

        return adopcionDAO.eliminar(id);
    }
}
