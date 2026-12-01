
package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.AnimalDAO;
import com.gestionrefugios.dao.AdopcionDAO;
import com.gestionrefugios.modelo.Animal;
import com.gestionrefugios.modelo.Adopcion;
import com.gestionrefugios.modelo.RegistroMedico;
import org.bson.types.ObjectId;

import java.util.List;

public class AnimalServicio {

    private final AnimalDAO animalDAO;
    private final AdopcionDAO adopcionDAO;

    public AnimalServicio(AnimalDAO animalDAO, AdopcionDAO adopcionDAO) {
        this.animalDAO = animalDAO;
        this.adopcionDAO = adopcionDAO;
    }

    // Registrar un animal después de comprobar sus datos.
    public boolean registrarAnimal(Animal animal) {

        if (animal == null
                || animal.getNombre() == null || animal.getNombre().trim().isEmpty()
                || animal.getEspecie() == null || animal.getEspecie().trim().isEmpty()
                || animal.getFechaIngreso() == null
                || animal.getEdad() < 0) {

            return false;
        }

        String estado = normalizarEstado(animal.getEstado());
        if (estado == null) {
            return false;
        }

        animal.setEstado(estado);
        animalDAO.insertar(animal);
        return true;
    }

    // Obtener todos los animales registrados.
    public List<Animal> listarAnimales() {
        return animalDAO.listarTodos();
    }

    // Buscar un animal por su identificador.
    public Animal buscarAnimal(ObjectId id) {

        if (id == null) {
            return null;
        }

        return animalDAO.buscarPorId(id);
    }

    // Actualizar los datos de un animal.
    public boolean actualizarAnimal(Animal animal) {

        if (animal == null || animal.getId() == null) {
            return false;
        }

        Animal existente = animalDAO.buscarPorId(animal.getId());
        if (existente == null) {
            return false;
        }

        if (animal.getNombre() == null || animal.getNombre().trim().isEmpty()
                || animal.getEspecie() == null || animal.getEspecie().trim().isEmpty()
                || animal.getEdad() < 0
                || animal.getFechaIngreso() == null) {

            return false;
        }

        String estadoSolicitado = animal.getEstado() == null
                ? existente.getEstado()
                : animal.getEstado();
        String estado = normalizarEstado(estadoSolicitado);
        if (estado == null) {
            return false;
        }

        List<Adopcion> adopciones = adopcionDAO.buscarPorAnimal(animal.getId());
        boolean tieneAdopcionAprobada = adopciones.stream()
                .anyMatch(adopcion -> "Aprobada".equalsIgnoreCase(adopcion.getEstado()));

        if (tieneAdopcionAprobada && !"Adoptado".equals(estado)) {
            return false;
        }

        // Actualizar los campos editables sin reemplazar el historial ni el estado omitido.
        existente.setNombre(animal.getNombre());
        existente.setEspecie(animal.getEspecie());
        existente.setRaza(animal.getRaza());
        existente.setEdad(animal.getEdad());
        existente.setSexo(animal.getSexo());
        existente.setDescripcion(animal.getDescripcion());
        existente.setFechaIngreso(animal.getFechaIngreso());
        existente.setEstado(estado);

        return animalDAO.actualizar(existente);
    }

    private String normalizarEstado(String estado) {
        if (estado == null) {
            return null;
        }

        String estadoNormalizado = estado.trim();
        if ("Disponible".equalsIgnoreCase(estadoNormalizado)) {
            return "Disponible";
        }
        if ("Reservado".equalsIgnoreCase(estadoNormalizado)) {
            return "Reservado";
        }
        if ("Adoptado".equalsIgnoreCase(estadoNormalizado)) {
            return "Adoptado";
        }
        if ("Tratamiento".equalsIgnoreCase(estadoNormalizado)) {
            return "Tratamiento";
        }

        return null;
    }

    // Eliminar un animal solamente si no tiene adopciones asociadas.
    public boolean eliminarAnimal(ObjectId id) {

        if (id == null) {
            return false;
        }

        // Comprobar que el animal existe.
        if (animalDAO.buscarPorId(id) == null) {
            return false;
        }

        // Consultar si existen adopciones relacionadas con el animal.
        List<Adopcion> adopciones = adopcionDAO.buscarPorAnimal(id);

        // No permitir eliminarlo si tiene alguna adopción registrada.
        if (!adopciones.isEmpty()) {
            System.out.println("No se puede eliminar el animal porque tiene adopciones asociadas.");
            return false;
        }

        return animalDAO.eliminar(id);
    }

    // Añadir un registro al historial médico de un animal.
    public boolean agregarRegistroMedico(ObjectId id, RegistroMedico registro) {

        if (id == null || registro == null
                || registro.getFecha() == null
                || registro.getDescripcion() == null
                || registro.getDescripcion().trim().isEmpty()) {

            return false;
        }

        // Comprobar que el animal existe antes de añadir el registro.
        if (animalDAO.buscarPorId(id) == null) {
            return false;
        }

        return animalDAO.agregarRegistroMedico(id, registro);
    }

    // Consultar el historial médico de un animal.
    public List<RegistroMedico> consultarHistorial(ObjectId id) {

        if (id == null || animalDAO.buscarPorId(id) == null) {
            return List.of();
        }

        return animalDAO.consultarHistorial(id);
    }
}
