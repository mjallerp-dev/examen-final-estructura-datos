package com.mjallerp.tree;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.function.Predicate;

public class ArbolGeneral<T> {

    private final NodoArbol<T> raiz;

    public ArbolGeneral(T datoRaiz) {
        this.raiz = new NodoArbol<>(datoRaiz);
    }

    public NodoArbol<T> getRaiz() {
        return raiz;
    }

    public NodoArbol<T> insertar(NodoArbol<T> padre, T dato) {
        if (padre == null) {
            throw new IllegalArgumentException("Debe indicarse el nodo padre");
        }
        if (!perteneceAlArbol(padre)) {
            throw new IllegalArgumentException("El nodo padre no pertenece a este árbol");
        }
        NodoArbol<T> nuevo = new NodoArbol<>(dato);
        padre.agregarHijo(nuevo);
        return nuevo;
    }

    public NodoArbol<T> buscarNodo(Predicate<T> criterio) {
        return buscarRecursivo(raiz, criterio);
    }

    private NodoArbol<T> buscarRecursivo(NodoArbol<T> actual, Predicate<T> criterio) {
        if (criterio.test(actual.getDato())) {
            return actual;
        }
        for (NodoArbol<T> hijo : actual.getHijos()) {
            NodoArbol<T> encontrado = buscarRecursivo(hijo, criterio);
            if (encontrado != null) {
                return encontrado;
            }
        }
        return null;
    }

    public boolean existe(Predicate<T> criterio) {
        return buscarNodo(criterio) != null;
    }

    public boolean perteneceAlArbol(NodoArbol<T> nodo) {
        return nodo == raiz || nodo.esDescendienteDe(raiz);
    }

    public int tamano() {
        return contar(raiz);
    }

    private int contar(NodoArbol<T> nodo) {
        int total = 1;
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            total += contar(hijo);
        }
        return total;
    }

    public int nivel(NodoArbol<T> nodo) {
        int nivel = 0;
        NodoArbol<T> actual = nodo;
        while (!actual.esRaiz()) {
            actual = actual.getPadre();
            nivel++;
        }
        return nivel;
    }

    public int altura() {
        return altura(raiz);
    }

    public int altura(NodoArbol<T> nodo) {
        if (nodo.esHoja()) {
            return 0;
        }
        int mayor = 0;
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            mayor = Math.max(mayor, altura(hijo));
        }
        return mayor + 1;
    }

    public T eliminarHoja(NodoArbol<T> nodo) {
        if (nodo == raiz) {
            throw new IllegalArgumentException("No se puede eliminar la raíz del árbol");
        }
        if (!nodo.esHoja()) {
            throw new IllegalArgumentException("Solo se pueden eliminar nodos sin hijos");
        }
        nodo.getPadre().quitarHijo(nodo);
        return nodo.getDato();
    }

    public void mover(NodoArbol<T> nodo, NodoArbol<T> nuevoPadre) {
        if (nodo == raiz) {
            throw new IllegalArgumentException("No se puede mover la raíz del árbol");
        }
        if (!perteneceAlArbol(nuevoPadre)) {
            throw new IllegalArgumentException("El nuevo padre no pertenece a este árbol");
        }
        nuevoPadre.agregarHijo(nodo);
    }

    public List<T> recorridoPreorden() {
        return recorridoPreorden(raiz);
    }

    public List<T> recorridoPreorden(NodoArbol<T> inicio) {
        List<T> resultado = new ArrayList<>();
        preorden(inicio, resultado);
        return resultado;
    }

    private void preorden(NodoArbol<T> nodo, List<T> resultado) {
        resultado.add(nodo.getDato());
        for (NodoArbol<T> hijo : nodo.getHijos()) {
            preorden(hijo, resultado);
        }
    }

    public List<List<T>> recorridoPorNiveles() {
        return recorridoPorNiveles(raiz);
    }

    public List<List<T>> recorridoPorNiveles(NodoArbol<T> inicio) {
        List<List<T>> niveles = new ArrayList<>();
        Queue<NodoArbol<T>> cola = new LinkedList<>();
        cola.add(inicio);
        while (!cola.isEmpty()) {
            int nodosEnEsteNivel = cola.size();
            List<T> nivelActual = new ArrayList<>();
            for (int i = 0; i < nodosEnEsteNivel; i++) {
                NodoArbol<T> actual = cola.poll();
                nivelActual.add(actual.getDato());
                cola.addAll(actual.getHijos());
            }
            niveles.add(nivelActual);
        }
        return niveles;
    }

    public String representacion() {
        return representacion(raiz);
    }

    public String representacion(NodoArbol<T> inicio) {
        StringBuilder sb = new StringBuilder();
        sb.append(inicio).append('\n');
        dibujarHijos(inicio, "", sb);
        return sb.toString();
    }

    private void dibujarHijos(NodoArbol<T> nodo, String prefijo, StringBuilder sb) {
        List<NodoArbol<T>> hijos = nodo.getHijos();
        for (int i = 0; i < hijos.size(); i++) {
            NodoArbol<T> hijo = hijos.get(i);
            boolean esUltimo = i == hijos.size() - 1;
            sb.append(prefijo).append(esUltimo ? "└── " : "├── ").append(hijo).append('\n');
            dibujarHijos(hijo, prefijo + (esUltimo ? "    " : "│   "), sb);
        }
    }
}
