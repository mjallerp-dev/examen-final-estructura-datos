package com.mjallerp.model;

import java.util.Objects;

public class UnidadHospitalaria {

    private final String codigo;
    private final TipoUnidad tipo;
    private String nombre;
    private String responsable;
    private int camas;

    public UnidadHospitalaria(String codigo, String nombre, TipoUnidad tipo, String responsable, int camas) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de la unidad es obligatorio");
        }
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de la unidad es obligatorio");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.tipo = tipo;
        setNombre(nombre);
        setResponsable(responsable);
        setCamas(camas);
    }

    public String getCodigo() {
        return codigo;
    }

    public TipoUnidad getTipo() {
        return tipo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getResponsable() {
        return responsable;
    }

    public int getCamas() {
        return camas;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la unidad es obligatorio");
        }
        this.nombre = nombre.trim();
    }

    public void setResponsable(String responsable) {
        this.responsable = (responsable == null || responsable.isBlank()) ? "Sin asignar" : responsable.trim();
    }

    public void setCamas(int camas) {
        if (camas < 0) {
            throw new IllegalArgumentException("El número de camas no puede ser negativo");
        }
        this.camas = camas;
    }

    public boolean puedeRecibirPacientes() {
        return tipo.puedeRecibirPacientes();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UnidadHospitalaria otra)) return false;
        return codigo.equals(otra.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return nombre + " [" + codigo + "]";
    }

    public String detalle() {
        return "Código: " + codigo
                + " | Nombre: " + nombre
                + " | Tipo: " + tipo
                + " | Responsable: " + responsable
                + " | Camas: " + camas;
    }
}
