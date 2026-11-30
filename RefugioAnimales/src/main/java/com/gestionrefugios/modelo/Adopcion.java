
package com.gestionrefugios.modelo;

import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Adopcion {

    private ObjectId id;
    private ObjectId animalId;
    private ObjectId adoptanteId;
    private Date fechaSolicitud;
    private Date fechaResolucion;
    private String estado;
    private String observaciones;
    private List<SeguimientoAdopcion> seguimiento;

    public Adopcion() {
        // Inicializamos la lista de seguimiento.
        seguimiento = new ArrayList<>();
    }

    public Adopcion(ObjectId animalId, ObjectId adoptanteId,
                    Date fechaSolicitud, Date fechaResolucion,
                    String estado, String observaciones) {

        this.animalId = animalId;
        this.adoptanteId = adoptanteId;
        this.fechaSolicitud = fechaSolicitud;
        this.fechaResolucion = fechaResolucion;
        this.estado = estado;
        this.observaciones = observaciones;
        this.seguimiento = new ArrayList<>();
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public ObjectId getAnimalId() {
        return animalId;
    }

    public void setAnimalId(ObjectId animalId) {
        this.animalId = animalId;
    }

    public ObjectId getAdoptanteId() {
        return adoptanteId;
    }

    public void setAdoptanteId(ObjectId adoptanteId) {
        this.adoptanteId = adoptanteId;
    }

    public Date getFechaSolicitud() {
        return fechaSolicitud;
    }

    public void setFechaSolicitud(Date fechaSolicitud) {
        this.fechaSolicitud = fechaSolicitud;
    }

    public Date getFechaResolucion() {
        return fechaResolucion;
    }

    public void setFechaResolucion(Date fechaResolucion) {
        this.fechaResolucion = fechaResolucion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public List<SeguimientoAdopcion> getSeguimiento() {
        return seguimiento;
    }

    public void setSeguimiento(List<SeguimientoAdopcion> seguimiento) {
        this.seguimiento = seguimiento;
    }
}
