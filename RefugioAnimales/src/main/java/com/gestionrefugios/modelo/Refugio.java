
package com.gestionrefugios.modelo;

import org.bson.types.ObjectId;

import java.util.Date;

public class Refugio {

    private ObjectId id;
    private String nombre;
    private Date fechaApertura;
    private String direccion;
    private String cif;
    private String telefono;
    private String email;

    public Refugio() {
    }

    public Refugio(String nombre, Date fechaApertura, String direccion,
                   String cif, String telefono, String email) {

        this.nombre = nombre;
        this.fechaApertura = fechaApertura;
        this.direccion = direccion;
        this.cif = cif;
        this.telefono = telefono;
        this.email = email;
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFechaApertura() {
        return fechaApertura;
    }

    public void setFechaApertura(Date fechaApertura) {
        this.fechaApertura = fechaApertura;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getCif() {
        return cif;
    }

    public void setCif(String cif) {
        this.cif = cif;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
