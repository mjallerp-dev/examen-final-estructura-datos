package com.mjallerp.service;

import com.mjallerp.graph.Arista;
import com.mjallerp.graph.GrafoDirigido;
import com.mjallerp.graph.Ruta;
import com.mjallerp.model.TipoUnidad;
import com.mjallerp.model.UnidadHospitalaria;
import com.mjallerp.tree.ArbolGeneral;
import com.mjallerp.tree.NodoArbol;

import java.util.ArrayList;
import java.util.List;

public class HospitalService {

    private final ArbolGeneral<UnidadHospitalaria> organigrama;
    private final GrafoDirigido<UnidadHospitalaria> redTraslados;

    public HospitalService(UnidadHospitalaria hospital) {
        if (hospital == null || hospital.getTipo() != TipoUnidad.HOSPITAL) {
            throw new IllegalArgumentException("La raíz del organigrama debe ser una unidad de tipo Hospital");
        }
        this.organigrama = new ArbolGeneral<>(hospital);
        this.redTraslados = new GrafoDirigido<>();
    }

    private NodoArbol<UnidadHospitalaria> buscarNodo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }
        String codigoNormalizado = codigo.trim().toUpperCase();
        return organigrama.buscarNodo(unidad -> unidad.getCodigo().equals(codigoNormalizado));
    }

    private NodoArbol<UnidadHospitalaria> obtenerNodo(String codigo) {
        NodoArbol<UnidadHospitalaria> nodo = buscarNodo(codigo);
        if (nodo == null) {
            throw new IllegalArgumentException("No existe la unidad con el código " + codigo);
        }
        return nodo;
    }

    public UnidadHospitalaria buscarUnidad(String codigo) {
        NodoArbol<UnidadHospitalaria> nodo = buscarNodo(codigo);
        return nodo == null ? null : nodo.getDato();
    }

    public boolean existeUnidad(String codigo) {
        return buscarNodo(codigo) != null;
    }

    public void registrarUnidad(String codigoPadre, UnidadHospitalaria nueva) {
        if (nueva == null) {
            throw new IllegalArgumentException("La unidad a registrar no puede ser nula");
        }
        if (nueva.getTipo() == TipoUnidad.HOSPITAL) {
            throw new IllegalArgumentException("Solo puede existir un Hospital y ya es la raíz del organigrama");
        }
        if (existeUnidad(nueva.getCodigo())) {
            throw new IllegalArgumentException("Ya existe una unidad con el código " + nueva.getCodigo());
        }
        NodoArbol<UnidadHospitalaria> padre = obtenerNodo(codigoPadre);
        validarJerarquia(nueva, padre.getDato());
        organigrama.insertar(padre, nueva);
        if (nueva.puedeRecibirPacientes()) {
            redTraslados.agregarVertice(nueva);
        }
    }

    private void validarJerarquia(UnidadHospitalaria unidad, UnidadHospitalaria padre) {
        TipoUnidad tipoPadreEsperado = unidad.getTipo().typePadrePermitido();
        if (padre.getTipo() != tipoPadreEsperado) {
            throw new IllegalArgumentException("Una unidad de tipo " + unidad.getTipo()
                    + " debe ubicarse debajo de un(a) " + tipoPadreEsperado
                    + ", pero " + padre.getNombre() + " es de tipo " + padre.getTipo());
        }
    }

    public List<UnidadHospitalaria> unidadesDependientes(String codigo) {
        List<UnidadHospitalaria> resultado = new ArrayList<>();
        for (NodoArbol<UnidadHospitalaria> hijo : obtenerNodo(codigo).getHijos()) {
            resultado.add(hijo.getDato());
        }
        return resultado;
    }

    public UnidadHospitalaria unidadSuperior(String codigo) {
        NodoArbol<UnidadHospitalaria> padre = obtenerNodo(codigo).getPadre();
        return padre == null ? null : padre.getDato();
    }

    public int nivel(String codigo) {
        return organigrama.nivel(obtenerNodo(codigo));
    }

    public int alturaOrganigrama() {
        return organigrama.altura();
    }

    public int altura(String codigo) {
        return organigrama.altura(obtenerNodo(codigo));
    }

    public void modificarUnidad(String codigo, String nuevoNombre, String nuevoResponsable, Integer nuevasCamas) {
        UnidadHospitalaria unidad = obtenerNodo(codigo).getDato();
        if (nuevoNombre != null && !nuevoNombre.isBlank()) {
            unidad.setNombre(nuevoNombre);
        }
        if (nuevoResponsable != null && !nuevoResponsable.isBlank()) {
            unidad.setResponsable(nuevoResponsable);
        }
        if (nuevasCamas != null) {
            unidad.setCamas(nuevasCamas);
        }
    }

    public UnidadHospitalaria eliminarUnidad(String codigo) {
        NodoArbol<UnidadHospitalaria> nodo = obtenerNodo(codigo);
        if (nodo.esRaiz()) {
            throw new IllegalArgumentException("No se puede eliminar el Hospital porque es la raíz del organigrama");
        }
        if (!nodo.esHoja()) {
            throw new IllegalArgumentException("No se puede eliminar " + nodo.getDato().getNombre()
                    + " porque tiene " + nodo.cantidadHijos() + " unidad(es) dependiente(s): "
                    + unidadesDependientes(codigo) + ". Reubíquelas o elimínelas primero");
        }
        UnidadHospitalaria eliminada = organigrama.eliminarHoja(nodo);
        redTraslados.eliminarVertice(eliminada);
        return eliminada;
    }

    public void reubicarUnidad(String codigo, String codigoNuevoPadre) {
        NodoArbol<UnidadHospitalaria> nodo = obtenerNodo(codigo);
        if (nodo.esRaiz()) {
            throw new IllegalArgumentException("No se puede reubicar el Hospital porque es la raíz del organigrama");
        }
        NodoArbol<UnidadHospitalaria> nuevoPadre = obtenerNodo(codigoNuevoPadre);
        validarJerarquia(nodo.getDato(), nuevoPadre.getDato());
        organigrama.mover(nodo, nuevoPadre);
    }

    public List<UnidadHospitalaria> recorridoPreorden() {
        return organigrama.recorridoPreorden();
    }

    public List<List<UnidadHospitalaria>> recorridoPorNiveles() {
        return organigrama.recorridoPorNiveles();
    }

    public String verOrganigrama() {
        return organigrama.representacion();
    }

    public String verOrganigrama(String codigo) {
        return organigrama.representacion(obtenerNodo(codigo));
    }

    public int totalUnidades() {
        return organigrama.tamano();
    }

    private UnidadHospitalaria obtenerUnidadAsistencial(String codigo) {
        UnidadHospitalaria unidad = obtenerNodo(codigo).getDato();
        if (!unidad.puedeRecibirPacientes()) {
            throw new IllegalArgumentException(unidad.getNombre() + " es de tipo " + unidad.getTipo()
                    + " y no participa en la red de traslados de pacientes");
        }
        return unidad;
    }

    public void registrarTraslado(String codigoOrigen, String codigoDestino, double minutos) {
        UnidadHospitalaria origen = obtenerUnidadAsistencial(codigoOrigen);
        UnidadHospitalaria destino = obtenerUnidadAsistencial(codigoDestino);
        redTraslados.agregarConexion(origen, destino, minutos);
    }

    public boolean eliminarTraslado(String codigoOrigen, String codigoDestino) {
        UnidadHospitalaria origen = obtenerUnidadAsistencial(codigoOrigen);
        UnidadHospitalaria destino = obtenerUnidadAsistencial(codigoDestino);
        return redTraslados.eliminarConexion(origen, destino);
    }

    public void modificarTiempoTraslado(String codigoOrigen, String codigoDestino, double nuevosMinutos) {
        UnidadHospitalaria origen = obtenerUnidadAsistencial(codigoOrigen);
        UnidadHospitalaria destino = obtenerUnidadAsistencial(codigoDestino);
        redTraslados.modificarPeso(origen, destino, nuevosMinutos);
    }

    public boolean existeTrasladoDirecto(String codigoOrigen, String codigoDestino) {
        UnidadHospitalaria origen = obtenerUnidadAsistencial(codigoOrigen);
        UnidadHospitalaria destino = obtenerUnidadAsistencial(codigoDestino);
        return redTraslados.existeConexionDirecta(origen, destino);
    }

    public List<Arista<UnidadHospitalaria>> remisionesDesde(String codigo) {
        return redTraslados.conexionesDe(obtenerUnidadAsistencial(codigo));
    }

    public int remisionesEnviadas(String codigo) {
        return redTraslados.gradoSalida(obtenerUnidadAsistencial(codigo));
    }

    public int remisionesRecibidas(String codigo) {
        return redTraslados.gradoEntrada(obtenerUnidadAsistencial(codigo));
    }

    public List<List<UnidadHospitalaria>> explorarRedPorNiveles(String codigoInicio) {
        return redTraslados.bfs(obtenerUnidadAsistencial(codigoInicio));
    }

    public List<UnidadHospitalaria> explorarRedEnProfundidad(String codigoInicio) {
        return redTraslados.dfs(obtenerUnidadAsistencial(codigoInicio));
    }

    public boolean existeRutaTraslado(String codigoOrigen, String codigoDestino) {
        UnidadHospitalaria origen = obtenerUnidadAsistencial(codigoOrigen);
        UnidadHospitalaria destino = obtenerUnidadAsistencial(codigoDestino);
        return redTraslados.existeCamino(origen, destino);
    }

    public Ruta<UnidadHospitalaria> rutaConMenosTraslados(String codigoOrigen, String codigoDestino) {
        UnidadHospitalaria origen = obtenerUnidadAsistencial(codigoOrigen);
        UnidadHospitalaria destino = obtenerUnidadAsistencial(codigoDestino);
        return redTraslados.caminoMenosSaltos(origen, destino);
    }

    public Ruta<UnidadHospitalaria> rutaMasRapida(String codigoOrigen, String codigoDestino) {
        UnidadHospitalaria origen = obtenerUnidadAsistencial(codigoOrigen);
        UnidadHospitalaria destino = obtenerUnidadAsistencial(codigoDestino);
        return redTraslados.rutaMenorCosto(origen, destino);
    }

    public String verRedTraslados() {
        return redTraslados.representacion();
    }

    public int totalUnidadesEnRed() {
        return redTraslados.cantidadVertices();
    }

    public int totalTraslados() {
        return redTraslados.cantidadConexiones();
    }
}
