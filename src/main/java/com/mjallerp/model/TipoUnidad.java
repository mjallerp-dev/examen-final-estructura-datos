package com.mjallerp.model;

public enum TipoUnidad {

    HOSPITAL(1, "Hospital"),
    AREA(2, "Área"),
    SERVICIO(3, "Servicio"),
    ESPECIALIDAD(4, "Especialidad"),
    SUBESPECIALIDAD(5, "Subespecialidad");

    private final int codigo;
    private final String descripcion;

    TipoUnidad(int codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public int getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static TipoUnidad desdeCodigo(int codigo) {
        for (TipoUnidad tipo : values()) {
            if (tipo.codigo == codigo) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("No existe un tipo de unidad con el código " + codigo);
    }

    public static String opcionesMenu() {
        StringBuilder sb = new StringBuilder();
        for (TipoUnidad tipo : values()) {
            sb.append("  ").append(tipo.codigo).append(". ").append(tipo.descripcion).append('\n');
        }
        return sb.toString();
    }

    public TipoUnidad typePadrePermitido() {
        return switch (this) {
            case HOSPITAL -> null;
            case AREA -> HOSPITAL;
            case SERVICIO -> AREA;
            case ESPECIALIDAD -> SERVICIO;
            case SUBESPECIALIDAD -> ESPECIALIDAD;
        };
    }

    public boolean puedeRecibirPacientes() {
        return this == SERVICIO || this == ESPECIALIDAD || this == SUBESPECIALIDAD;
    }

    @Override
    public String toString() {
        return descripcion;
    }
}
