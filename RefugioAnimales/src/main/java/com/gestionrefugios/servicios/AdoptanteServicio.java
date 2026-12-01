
package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.AdoptanteDAO;
import com.gestionrefugios.dao.AdopcionDAO;
import com.gestionrefugios.modelo.Adoptante;
import com.gestionrefugios.modelo.Adopcion;
import com.gestionrefugios.modelo.PreferenciaAdopcion;
import org.bson.types.ObjectId;

import java.util.List;

public class AdoptanteServicio {

    private final AdoptanteDAO adoptanteDAO;
    private final AdopcionDAO adopcionDAO;

    public AdoptanteServicio(AdoptanteDAO adoptanteDAO, AdopcionDAO adopcionDAO) {
        this.adoptanteDAO = adoptanteDAO;
        this.adopcionDAO = adopcionDAO;
    }

    // Registrar un nuevo adoptante.
    public boolean registrarAdoptante(Adoptante adoptante) {

        if (adoptante == null
                || adoptante.getDni() == null || adoptante.getDni().trim().isEmpty()
                || adoptante.getNombre() == null || adoptante.getNombre().trim().isEmpty()
                || adoptante.getApellidos() == null || adoptante.getApellidos().trim().isEmpty()
                || adoptante.getTelefono() == null || adoptante.getTelefono().trim().isEmpty()
                || adoptante.getEmail() == null || adoptante.getEmail().trim().isEmpty()
                || adoptante.getFechaRegistro() == null) {

            return false;
        }

        // Evitamos registrar dos veces el mismo DNI.
        if (adoptanteDAO.buscarPorDni(adoptante.getDni()) != null) {
            return false;
        }

        adoptanteDAO.insertar(adoptante);
        return true;
    }

    // Listar todos los adoptantes.
    public List<Adoptante> listarAdoptantes() {
        return adoptanteDAO.listarTodos();
    }

    // Buscar un adoptante por su identificador.
    public Adoptante buscarAdoptante(ObjectId id) {

        if (id == null) {
            return null;
        }

        return adoptanteDAO.buscarPorId(id);
    }

    // Buscar un adoptante por su DNI.
    public Adoptante buscarPorDni(String dni) {

        if (dni == null || dni.trim().isEmpty()) {
            return null;
        }

        return adoptanteDAO.buscarPorDni(dni);
    }

    // Actualizar los datos de un adoptante.
    public boolean actualizarAdoptante(Adoptante adoptante) {

        if (adoptante == null || adoptante.getId() == null
                || adoptante.getDni() == null || adoptante.getDni().trim().isEmpty()
                || adoptante.getNombre() == null || adoptante.getNombre().trim().isEmpty()
                || adoptante.getApellidos() == null || adoptante.getApellidos().trim().isEmpty()
                || adoptante.getTelefono() == null || adoptante.getTelefono().trim().isEmpty()
                || adoptante.getEmail() == null || adoptante.getEmail().trim().isEmpty()
                || adoptante.getFechaRegistro() == null) {

            return false;
        }

        // Comprobamos que el DNI no pertenezca a otro adoptante.
        Adoptante existente = adoptanteDAO.buscarPorDni(adoptante.getDni());

        if (existente != null && !existente.getId().equals(adoptante.getId())) {
            return false;
        }

        return adoptanteDAO.actualizar(adoptante);
    }

    // Eliminar un adoptante solamente si no tiene adopciones asociadas.
    public boolean eliminarAdoptante(ObjectId id) {

        if (id == null) {
            return false;
        }

        // Comprobar que el adoptante existe.
        if (adoptanteDAO.buscarPorId(id) == null) {
            return false;
        }

        // Consultar si existen adopciones relacionadas con el adoptante.
        List<Adopcion> adopciones = adopcionDAO.buscarPorAdoptante(id);

        // No permitir eliminarlo si tiene alguna adopción registrada.
        if (!adopciones.isEmpty()) {
            System.out.println("No se puede eliminar el adoptante porque tiene adopciones asociadas.");
            return false;
        }

        return adoptanteDAO.eliminar(id);
    }

    // Añadir una preferencia de adopción.
    public boolean agregarPreferencia(ObjectId id, PreferenciaAdopcion preferencia) {

        if (id == null || preferencia == null
                || preferencia.getEspecie() == null || preferencia.getEspecie().trim().isEmpty()
                || preferencia.getTamano() == null || preferencia.getTamano().trim().isEmpty()
                || preferencia.getEdadMaxima() < 0) {

            return false;
        }

        Adoptante adoptante = adoptanteDAO.buscarPorId(id);

        if (adoptante == null) {
            return false;
        }

        adoptante.getPreferencias().add(preferencia);

        return adoptanteDAO.actualizar(adoptante);
    }
}
