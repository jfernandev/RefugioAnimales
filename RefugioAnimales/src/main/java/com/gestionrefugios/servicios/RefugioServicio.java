
package com.gestionrefugios.servicios;

import com.gestionrefugios.dao.RefugioDAO;
import com.gestionrefugios.modelo.Refugio;

public class RefugioServicio {

    private final RefugioDAO refugioDAO;

    public RefugioServicio(RefugioDAO refugioDAO) {
        this.refugioDAO = refugioDAO;
    }

    // Consultar los datos del refugio.
    public Refugio consultarRefugio() {
        return refugioDAO.consultar();
    }

    // Modificar los datos del refugio.
    public boolean actualizarRefugio(Refugio refugio) {

        if (refugio == null || refugio.getId() == null
                || refugio.getNombre() == null || refugio.getNombre().trim().isEmpty()
                || refugio.getDireccion() == null || refugio.getDireccion().trim().isEmpty()
                || refugio.getCif() == null || refugio.getCif().trim().isEmpty()
                || refugio.getTelefono() == null || refugio.getTelefono().trim().isEmpty()
                || refugio.getEmail() == null || refugio.getEmail().trim().isEmpty()
                || refugio.getFechaApertura() == null) {

            return false;
        }

        return refugioDAO.actualizar(refugio);
    }
}
