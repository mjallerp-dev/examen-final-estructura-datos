package com.mjallerp.tree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NodoArbol<T> {

    private final T dato;
    private NodoArbol<T> padre;
    private final List<NodoArbol<T>> hijos;

    public NodoArbol(T dato) {
        if (dato == null) {
            throw new IllegalArgumentException("El nodo debe contener un dato");
        }
        this.dato = dato;
        this.hijos = new ArrayList<>();
    }

    public T getDato() {
        return dato;
    }

    public NodoArbol<T> getPadre() {
        return padre;
    }

    public List<NodoArbol<T>> getHijos() {
        return Collections.unmodifiableList(hijos);
    }

    public void agregarHijo(NodoArbol<T> hijo) {
        if (hijo == null) {
            throw new IllegalArgumentException("El hijo no puede ser nulo");
        }
        if (hijo == this || this.esDescendienteDe(hijo)) {
            throw new IllegalArgumentException("No se puede agregar un nodo debajo de sí mismo o de sus descendientes");
        }
        if (hijo.padre != null) {
            hijo.padre.hijos.remove(hijo);
        }
        hijo.padre = this;
        hijos.add(hijo);
    }

    public boolean quitarHijo(NodoArbol<T> hijo) {
        if (hijos.remove(hijo)) {
            hijo.padre = null;
            return true;
        }
        return false;
    }

    public boolean esDescendienteDe(NodoArbol<T> posibleAncestro) {
        NodoArbol<T> actual = this.padre;
        while (actual != null) {
            if (actual == posibleAncestro) {
                return true;
            }
            actual = actual.padre;
        }
        return false;
    }

    public boolean esRaiz() {
        return padre == null;
    }

    public boolean esHoja() {
        return hijos.isEmpty();
    }

    public int cantidadHijos() {
        return hijos.size();
    }

    @Override
    public String toString() {
        return dato.toString();
    }
}
