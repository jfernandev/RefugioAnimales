package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.AdopcionDAO;
import com.gestionrefugios.dao.AdoptanteDAO;
import com.gestionrefugios.dao.AnimalDAO;
import com.gestionrefugios.modelo.Adopcion;
import com.gestionrefugios.modelo.Adoptante;
import com.gestionrefugios.modelo.Animal;
import com.gestionrefugios.modelo.SeguimientoAdopcion;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdopcionServicioTest {

    private AdopcionDAO adopcionDAO;
    private AnimalDAO animalDAO;
    private AdoptanteDAO adoptanteDAO;
    private AdopcionServicio servicio;

    @BeforeEach
    void setUp() {
        adopcionDAO = mock(AdopcionDAO.class);
        animalDAO = mock(AnimalDAO.class);
        adoptanteDAO = mock(AdoptanteDAO.class);
        servicio = new AdopcionServicio(adopcionDAO, animalDAO, adoptanteDAO);
    }

    @Test
    void noRegistraSolicitudSiElAnimalNoExiste() {
        Adopcion adopcion = solicitudValida();
        when(animalDAO.buscarPorId(adopcion.getAnimalId())).thenReturn(null);

        assertFalse(servicio.registrarSolicitud(adopcion));
        verify(adopcionDAO, never()).insertar(adopcion);
    }

    @Test
    void noRegistraSolicitudSiElAdoptanteNoExiste() {
        Adopcion adopcion = solicitudValida();
        when(animalDAO.buscarPorId(adopcion.getAnimalId()))
                .thenReturn(animalDisponible());
        when(adoptanteDAO.buscarPorId(adopcion.getAdoptanteId())).thenReturn(null);

        assertFalse(servicio.registrarSolicitud(adopcion));
        verify(adopcionDAO, never()).insertar(adopcion);
    }

    @Test
    void noRegistraSolicitudParaAnimalNoDisponible() {
        Adopcion adopcion = solicitudValida();
        Animal animal = animalDisponible();
        animal.setEstado("Reservado");
        when(animalDAO.buscarPorId(adopcion.getAnimalId())).thenReturn(animal);
        when(adoptanteDAO.buscarPorId(adopcion.getAdoptanteId()))
                .thenReturn(adoptanteValido());

        assertFalse(servicio.registrarSolicitud(adopcion));
        verify(adopcionDAO, never()).insertar(adopcion);
    }

    @Test
    void noRegistraDosSolicitudesPendientesParaElMismoAnimal() {
        Adopcion adopcion = solicitudValida();
        when(animalDAO.buscarPorId(adopcion.getAnimalId()))
                .thenReturn(animalDisponible());
        when(adoptanteDAO.buscarPorId(adopcion.getAdoptanteId()))
                .thenReturn(adoptanteValido());
        when(adopcionDAO.buscarPorAnimal(adopcion.getAnimalId()))
                .thenReturn(List.of(solicitudConEstado("Pendiente")));

        assertFalse(servicio.registrarSolicitud(adopcion));
        verify(adopcionDAO, never()).insertar(adopcion);
    }

    @Test
    void nuevaSolicitudComienzaPendienteSinResolucionNiSeguimiento() {
        Adopcion adopcion = solicitudValida();
        adopcion.setEstado("Aprobada");
        adopcion.setFechaResolucion(new Date());
        adopcion.getSeguimiento().add(
                new SeguimientoAdopcion(new Date(), "Anterior", null)
        );
        when(animalDAO.buscarPorId(adopcion.getAnimalId()))
                .thenReturn(animalDisponible());
        when(adoptanteDAO.buscarPorId(adopcion.getAdoptanteId()))
                .thenReturn(adoptanteValido());
        when(adopcionDAO.buscarPorAnimal(adopcion.getAnimalId())).thenReturn(List.of());

        assertTrue(servicio.registrarSolicitud(adopcion));

        assertEquals("Pendiente", adopcion.getEstado());
        assertNull(adopcion.getFechaResolucion());
        assertTrue(adopcion.getSeguimiento().isEmpty());
        verify(adopcionDAO).insertar(adopcion);
    }

    @Test
    void aprobarSolicitudAdoptaAnimalYAsignaFechaResolucion() {
        ObjectId id = new ObjectId();
        Adopcion adopcion = solicitudValida();
        adopcion.setId(id);
        Animal animal = animalDisponible();
        when(adopcionDAO.buscarPorId(id)).thenReturn(adopcion);
        when(animalDAO.buscarPorId(adopcion.getAnimalId())).thenReturn(animal);
        when(adoptanteDAO.buscarPorId(adopcion.getAdoptanteId()))
                .thenReturn(adoptanteValido());
        when(animalDAO.actualizar(animal)).thenReturn(true);
        when(adopcionDAO.actualizar(adopcion)).thenReturn(true);

        assertTrue(servicio.aprobarSolicitud(id));

        assertEquals("Adoptado", animal.getEstado());
        assertEquals("Aprobada", adopcion.getEstado());
        assertNotNull(adopcion.getFechaResolucion());
        verify(animalDAO).actualizar(animal);
        verify(adopcionDAO).actualizar(adopcion);
    }

    @Test
    void noPermiteAprobarLaMismaSolicitudDosVeces() {
        ObjectId id = new ObjectId();
        Adopcion adopcion = solicitudValida();
        adopcion.setId(id);
        Animal animal = animalDisponible();
        when(adopcionDAO.buscarPorId(id)).thenReturn(adopcion);
        when(animalDAO.buscarPorId(adopcion.getAnimalId())).thenReturn(animal);
        when(adoptanteDAO.buscarPorId(adopcion.getAdoptanteId()))
                .thenReturn(adoptanteValido());
        when(animalDAO.actualizar(animal)).thenReturn(true);
        when(adopcionDAO.actualizar(adopcion)).thenReturn(true);

        assertTrue(servicio.aprobarSolicitud(id));
        assertFalse(servicio.aprobarSolicitud(id));

        verify(animalDAO).actualizar(animal);
        verify(adopcionDAO).actualizar(adopcion);
    }

    @Test
    void noPermiteRechazarLaMismaSolicitudDosVeces() {
        ObjectId id = new ObjectId();
        Adopcion adopcion = solicitudValida();
        adopcion.setId(id);
        when(adopcionDAO.buscarPorId(id)).thenReturn(adopcion);
        when(adopcionDAO.actualizar(adopcion)).thenReturn(true);

        assertTrue(servicio.rechazarSolicitud(id));
        assertFalse(servicio.rechazarSolicitud(id));
        assertEquals("Rechazada", adopcion.getEstado());
        assertNotNull(adopcion.getFechaResolucion());
        verify(adopcionDAO).actualizar(adopcion);
    }

    @Test
    void noPermiteEliminarAdopcionAprobada() {
        ObjectId id = new ObjectId();
        Adopcion adopcion = solicitudConEstado("Aprobada");
        adopcion.setId(id);
        when(adopcionDAO.buscarPorId(id)).thenReturn(adopcion);

        assertFalse(servicio.eliminarAdopcion(id));
        verify(adopcionDAO, never()).eliminar(id);
    }

    @Test
    void permiteEliminarAdopcionesPendientesYRechazadas() {
        for (String estado : List.of("Pendiente", "Rechazada")) {
            ObjectId id = new ObjectId();
            Adopcion adopcion = solicitudConEstado(estado);
            adopcion.setId(id);
            when(adopcionDAO.buscarPorId(id)).thenReturn(adopcion);
            when(adopcionDAO.eliminar(id)).thenReturn(true);

            assertTrue(servicio.eliminarAdopcion(id));
            verify(adopcionDAO).eliminar(id);
        }
    }

    @Test
    void noPermiteModificarAdopcionAprobadaPorMetodoGeneral() {
        ObjectId id = new ObjectId();
        Adopcion adopcion = solicitudConEstado("Aprobada");
        adopcion.setId(id);
        when(adopcionDAO.buscarPorId(id)).thenReturn(adopcion);

        assertFalse(servicio.actualizarAdopcion(adopcion));
        verify(adopcionDAO, never()).actualizar(any(Adopcion.class));
    }

    @Test
    void noPermiteSeguimientoEnSolicitudNoAprobada() {
        ObjectId id = new ObjectId();
        Adopcion adopcion = solicitudConEstado("Pendiente");
        adopcion.setId(id);
        SeguimientoAdopcion seguimiento =
                new SeguimientoAdopcion(new Date(), "Visita", null);
        when(adopcionDAO.buscarPorId(id)).thenReturn(adopcion);

        assertFalse(servicio.agregarSeguimiento(id, seguimiento));
        verify(adopcionDAO, never()).agregarSeguimiento(id, seguimiento);
    }

    @Test
    void alAnadirSeguimientoNoEliminaLosSeguimientosAnteriores() {
        ObjectId id = new ObjectId();
        Adopcion adopcion = solicitudConEstado("Aprobada");
        adopcion.setId(id);
        SeguimientoAdopcion anterior =
                new SeguimientoAdopcion(new Date(), "Primera visita", null);
        adopcion.setSeguimiento(new ArrayList<>(List.of(anterior)));
        SeguimientoAdopcion nuevo =
                new SeguimientoAdopcion(new Date(), "Segunda visita", null);
        when(adopcionDAO.buscarPorId(id)).thenReturn(adopcion);
        when(adopcionDAO.agregarSeguimiento(id, nuevo)).thenReturn(true);

        assertTrue(servicio.agregarSeguimiento(id, nuevo));

        verify(adopcionDAO).agregarSeguimiento(id, nuevo);
        assertEquals(1, adopcion.getSeguimiento().size());
        assertEquals("Primera visita", adopcion.getSeguimiento().get(0).getDescripcion());
    }

    private Adopcion solicitudValida() {
        return new Adopcion(
                new ObjectId(), new ObjectId(), new Date(), null,
                "Pendiente", "Observaciones"
        );
    }

    private Adopcion solicitudConEstado(String estado) {
        Adopcion adopcion = solicitudValida();
        adopcion.setEstado(estado);
        return adopcion;
    }

    private Animal animalDisponible() {
        return new Animal(
                "Luna", "Perro", "Mestiza", 3, "Hembra",
                "Descripción", new Date(), "Disponible"
        );
    }

    private Adoptante adoptanteValido() {
        return new Adoptante(
                "12345678Z", "Ana", "López", "600123123",
                "Calle Mayor", "ana@example.com", new Date()
        );
    }
}
