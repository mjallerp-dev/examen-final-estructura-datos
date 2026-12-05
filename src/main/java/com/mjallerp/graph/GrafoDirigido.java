package com.mjallerp.graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GrafoDirigido<T> {

    private final Map<T, List<Arista<T>>> adyacencias;

    public GrafoDirigido() {
        this.adyacencias = new LinkedHashMap<>();
    }

    public boolean agregarVertice(T vertice) {
        if (vertice == null) {
            throw new IllegalArgumentException("El vértice no puede ser nulo");
        }
        if (adyacencias.containsKey(vertice)) {
            return false;
        }
        adyacencias.put(vertice, new ArrayList<>());
        return true;
    }

    public boolean eliminarVertice(T vertice) {
        if (!adyacencias.containsKey(vertice)) {
            return false;
        }
        adyacencias.remove(vertice);
        for (List<Arista<T>> aristas : adyacencias.values()) {
            aristas.removeIf(arista -> arista.getDestino().equals(vertice));
        }
        return true;
    }

    public boolean existeVertice(T vertice) {
        return adyacencias.containsKey(vertice);
    }

    public void agregarConexion(T origen, T destino, double peso) {
        validarVertice(origen);
        validarVertice(destino);
        if (origen.equals(destino)) {
            throw new IllegalArgumentException("Un vértice no puede conectarse consigo mismo");
        }
        if (existeConexionDirecta(origen, destino)) {
            throw new IllegalArgumentException("Ya existe una conexión de " + origen + " a " + destino);
        }
        adyacencias.get(origen).add(new Arista<>(destino, peso));
    }

    public boolean eliminarConexion(T origen, T destino) {
        validarVertice(origen);
        return adyacencias.get(origen).removeIf(arista -> arista.getDestino().equals(destino));
    }

    public void modificarPeso(T origen, T destino, double nuevoPeso) {
        Arista<T> arista = buscarArista(origen, destino);
        if (arista == null) {
            throw new IllegalArgumentException("No existe una conexión de " + origen + " a " + destino);
        }
        arista.setPeso(nuevoPeso);
    }

    public boolean existeConexionDirecta(T origen, T destino) {
        return buscarArista(origen, destino) != null;
    }

    public double pesoConexion(T origen, T destino) {
        Arista<T> arista = buscarArista(origen, destino);
        if (arista == null) {
            throw new IllegalArgumentException("No existe una conexión de " + origen + " a " + destino);
        }
        return arista.getPeso();
    }

    private Arista<T> buscarArista(T origen, T destino) {
        validarVertice(origen);
        for (Arista<T> arista : adyacencias.get(origen)) {
            if (arista.getDestino().equals(destino)) {
                return arista;
            }
        }
        return null;
    }

    public List<T> vecinos(T vertice) {
        validarVertice(vertice);
        List<T> resultado = new ArrayList<>();
        for (Arista<T> arista : adyacencias.get(vertice)) {
            resultado.add(arista.getDestino());
        }
        return resultado;
    }

    public List<Arista<T>> conexionesDe(T vertice) {
        validarVertice(vertice);
        return Collections.unmodifiableList(adyacencias.get(vertice));
    }

    public int gradoSalida(T vertice) {
        validarVertice(vertice);
        return adyacencias.get(vertice).size();
    }

    public int gradoEntrada(T vertice) {
        validarVertice(vertice);
        int entrada = 0;
        for (List<Arista<T>> aristas : adyacencias.values()) {
            for (Arista<T> arista : aristas) {
                if (arista.getDestino().equals(vertice)) {
                    entrada++;
                }
            }
        }
        return entrada;
    }

    public Set<T> getVertices() {
        return Collections.unmodifiableSet(adyacencias.keySet());
    }

    public int cantidadVertices() {
        return adyacencias.size();
    }

    public int cantidadConexiones() {
        int total = 0;
        for (List<Arista<T>> aristas : adyacencias.values()) {
            total += aristas.size();
        }
        return total;
    }

    public String representacion() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<T, List<Arista<T>>> entrada : adyacencias.entrySet()) {
            sb.append(entrada.getKey()).append(" -> ");
            if (entrada.getValue().isEmpty()) {
                sb.append("(sin conexiones)");
            } else {
                sb.append(entrada.getValue());
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    private void validarVertice(T vertice) {
        if (vertice == null || !adyacencias.containsKey(vertice)) {
            throw new IllegalArgumentException("No existe el vértice " + vertice);
        }
    }
}
