
package com.gestionrefugios.modelo;

import java.util.Date;

public class SeguimientoAdopcion {

    private Date fecha;
    private String descripcion;
    private String observaciones;

    public SeguimientoAdopcion(Date fecha, String descripcion, String observaciones) {
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.observaciones = observaciones;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
