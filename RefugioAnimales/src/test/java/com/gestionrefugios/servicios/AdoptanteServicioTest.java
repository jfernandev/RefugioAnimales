package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.AdopcionDAO;
import com.gestionrefugios.dao.AdoptanteDAO;
import com.gestionrefugios.modelo.Adoptante;
import com.gestionrefugios.modelo.Adopcion;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdoptanteServicioTest {

    private AdoptanteDAO adoptanteDAO;
    private AdopcionDAO adopcionDAO;
    private AdoptanteServicio servicio;

    @BeforeEach
    void setUp() {
        adoptanteDAO = mock(AdoptanteDAO.class);
        adopcionDAO = mock(AdopcionDAO.class);
        servicio = new AdoptanteServicio(adoptanteDAO, adopcionDAO);
    }

    @Test
    void noRegistraDniDuplicado() {
        Adoptante adoptante = adoptanteValido();
        when(adoptanteDAO.buscarPorDni(adoptante.getDni()))
                .thenReturn(adoptanteValido());

        assertFalse(servicio.registrarAdoptante(adoptante));
        verify(adoptanteDAO, never()).insertar(adoptante);
    }

    @Test
    void rechazaCamposObligatoriosVacios() {
        List<Adoptante> invalidos = List.of(
                modificar(adoptanteValido(), "dni"),
                modificar(adoptanteValido(), "nombre"),
                modificar(adoptanteValido(), "apellidos"),
                modificar(adoptanteValido(), "telefono"),
                modificar(adoptanteValido(), "email"),
                modificar(adoptanteValido(), "fecha")
        );

        for (Adoptante adoptante : invalidos) {
            assertFalse(servicio.registrarAdoptante(adoptante));
        }

        verify(adoptanteDAO, never()).insertar(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void impideEliminarAdoptanteConAdopcionesAsociadas() {
        ObjectId id = new ObjectId();
        Adoptante adoptante = adoptanteValido();
        adoptante.setId(id);
        when(adoptanteDAO.buscarPorId(id)).thenReturn(adoptante);
        when(adopcionDAO.buscarPorAdoptante(id))
                .thenReturn(List.of(new Adopcion()));

        assertFalse(servicio.eliminarAdoptante(id));
        verify(adoptanteDAO, never()).eliminar(id);
    }

    @Test
    void permiteEliminarAdoptanteSinAdopcionesAsociadas() {
        ObjectId id = new ObjectId();
        Adoptante adoptante = adoptanteValido();
        adoptante.setId(id);
        when(adoptanteDAO.buscarPorId(id)).thenReturn(adoptante);
        when(adopcionDAO.buscarPorAdoptante(id)).thenReturn(List.of());
        when(adoptanteDAO.eliminar(id)).thenReturn(true);

        assertTrue(servicio.eliminarAdoptante(id));
        verify(adoptanteDAO).eliminar(id);
    }

    private Adoptante modificar(Adoptante adoptante, String campo) {
        switch (campo) {
            case "dni" -> adoptante.setDni(" ");
            case "nombre" -> adoptante.setNombre(" ");
            case "apellidos" -> adoptante.setApellidos(" ");
            case "telefono" -> adoptante.setTelefono(" ");
            case "email" -> adoptante.setEmail(" ");
            case "fecha" -> adoptante.setFechaRegistro(null);
            default -> throw new IllegalArgumentException("Campo desconocido");
        }
        return adoptante;
    }

    private Adoptante adoptanteValido() {
        return new Adoptante(
                "12345678Z", "Ana", "López", "600123123",
                "Calle Mayor", "ana@example.com", new Date()
        );
    }
}
