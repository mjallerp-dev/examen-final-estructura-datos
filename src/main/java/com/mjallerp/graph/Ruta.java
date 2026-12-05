package com.mjallerp.graph;

import java.util.Collections;
import java.util.List;

public class Ruta<T> {

    private final List<T> vertices;
    private final double costoTotal;

    public Ruta(List<T> vertices, double costoTotal) {
        this.vertices = Collections.unmodifiableList(vertices);
        this.costoTotal = costoTotal;
    }

    public static <T> Ruta<T> inexistente() {
        return new Ruta<>(List.of(), 0);
    }

    public List<T> getVertices() {
        return vertices;
    }

    public double getCostoTotal() {
        return costoTotal;
    }

    public boolean existe() {
        return !vertices.isEmpty();
    }

    public int cantidadSaltos() {
        return existe() ? vertices.size() - 1 : 0;
    }

    @Override
    public String toString() {
        if (!existe()) {
            return "No existe ruta";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vertices.size(); i++) {
            if (i > 0) {
                sb.append(" -> ");
            }
            sb.append(vertices.get(i));
        }
        return sb.toString();
    }
}
