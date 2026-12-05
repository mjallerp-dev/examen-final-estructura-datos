package com.mjallerp.graph;

public class Arista<T> {

    private final T destino;
    private double peso;

    public Arista(T destino, double peso) {
        if (destino == null) {
            throw new IllegalArgumentException("La arista debe tener un destino");
        }
        this.destino = destino;
        setPeso(peso);
    }

    public T getDestino() {
        return destino;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso <= 0) {
            throw new IllegalArgumentException("El peso de la conexión debe ser mayor que cero");
        }
        this.peso = peso;
    }

    @Override
    public String toString() {
        String pesoTexto = peso == Math.rint(peso) ? String.valueOf((long) peso) : String.valueOf(peso);
        return destino + " (" + pesoTexto + ")";
    }
}
