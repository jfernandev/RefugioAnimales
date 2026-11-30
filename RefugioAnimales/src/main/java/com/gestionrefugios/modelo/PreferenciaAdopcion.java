
package com.gestionrefugios.modelo;

public class PreferenciaAdopcion {

    private String especie;
    private String tamano;
    private int edadMaxima;

    public PreferenciaAdopcion(String especie, String tamano, int edadMaxima) {
        this.especie = especie;
        this.tamano = tamano;
        this.edadMaxima = edadMaxima;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        this.tamano = tamano;
    }

    public int getEdadMaxima() {
        return edadMaxima;
    }

    public void setEdadMaxima(int edadMaxima) {
        this.edadMaxima = edadMaxima;
    }
}
