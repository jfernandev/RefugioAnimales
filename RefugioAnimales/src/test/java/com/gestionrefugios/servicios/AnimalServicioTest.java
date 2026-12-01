package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.AdopcionDAO;
import com.gestionrefugios.dao.AnimalDAO;
import com.gestionrefugios.modelo.Adopcion;
import com.gestionrefugios.modelo.Animal;
import com.gestionrefugios.modelo.RegistroMedico;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AnimalServicioTest {

    private AnimalDAO animalDAO;
    private AdopcionDAO adopcionDAO;
    private AnimalServicio servicio;

    @BeforeEach
    void setUp() {
        animalDAO = mock(AnimalDAO.class);
        adopcionDAO = mock(AdopcionDAO.class);
        servicio = new AnimalServicio(animalDAO, adopcionDAO);
    }

    @Test
    void noRegistraAnimalConNombreObligatorioVacio() {
        Animal animal = animalValido();
        animal.setNombre("  ");

        assertFalse(servicio.registrarAnimal(animal));
        verify(animalDAO, never()).insertar(animal);
    }

    @Test
    void noRegistraAnimalSinEspecieNiFechaIngreso() {
        Animal sinEspecie = animalValido();
        sinEspecie.setEspecie(" ");
        Animal sinFecha = animalValido();
        sinFecha.setFechaIngreso(null);

        assertFalse(servicio.registrarAnimal(sinEspecie));
        assertFalse(servicio.registrarAnimal(sinFecha));
        verify(animalDAO, never()).insertar(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void noRegistraAnimalConEdadNegativa() {
        Animal animal = animalValido();
        animal.setEdad(-1);

        assertFalse(servicio.registrarAnimal(animal));
        verify(animalDAO, never()).insertar(animal);
    }

    @Test
    void noRegistraAnimalConEstadoNoPermitido() {
        Animal animal = animalValido();
        animal.setEstado("En acogida");

        assertFalse(servicio.registrarAnimal(animal));
        verify(animalDAO, never()).insertar(animal);
    }

    @Test
    void impideEliminarAnimalConAdopcionesAsociadas() {
        ObjectId id = new ObjectId();
        when(animalDAO.buscarPorId(id)).thenReturn(animalValido());
        when(adopcionDAO.buscarPorAnimal(id))
                .thenReturn(List.of(new Adopcion()));

        assertFalse(servicio.eliminarAnimal(id));
        verify(animalDAO, never()).eliminar(id);
    }

    @Test
    void permiteEliminarAnimalSinAdopcionesAsociadas() {
        ObjectId id = new ObjectId();
        when(animalDAO.buscarPorId(id)).thenReturn(animalValido());
        when(adopcionDAO.buscarPorAnimal(id)).thenReturn(List.of());
        when(animalDAO.eliminar(id)).thenReturn(true);

        assertTrue(servicio.eliminarAnimal(id));
        verify(animalDAO).eliminar(id);
    }

    @Test
    void conservaHistorialMedicoAlModificarOtrosDatos() {
        ObjectId id = new ObjectId();
        RegistroMedico registro = new RegistroMedico(
                new Date(), "Revisión", "Vacuna", "Sin incidencias"
        );
        Animal existente = animalValido();
        existente.setId(id);
        existente.setHistorialMedico(new ArrayList<>(List.of(registro)));

        Animal cambios = animalValido();
        cambios.setId(id);
        cambios.setNombre("Luna");
        cambios.setEstado(null);

        when(animalDAO.buscarPorId(id)).thenReturn(existente);
        when(adopcionDAO.buscarPorAnimal(id)).thenReturn(List.of());
        when(animalDAO.actualizar(existente)).thenReturn(true);

        assertTrue(servicio.actualizarAnimal(cambios));

        ArgumentCaptor<Animal> captor = ArgumentCaptor.forClass(Animal.class);
        verify(animalDAO).actualizar(captor.capture());
        Animal actualizado = captor.getValue();
        assertEquals("Luna", actualizado.getNombre());
        assertEquals("Disponible", actualizado.getEstado());
        assertEquals(1, actualizado.getHistorialMedico().size());
        assertSame(registro, actualizado.getHistorialMedico().get(0));
    }

    private Animal animalValido() {
        return new Animal(
                "Luna", "Perro", "Mestiza", 3, "Hembra",
                "Descripción", new Date(), "Disponible"
        );
    }
}
