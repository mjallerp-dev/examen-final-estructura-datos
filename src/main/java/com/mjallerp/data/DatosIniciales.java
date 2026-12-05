package com.mjallerp.data;

import com.mjallerp.model.TipoUnidad;
import com.mjallerp.model.UnidadHospitalaria;
import com.mjallerp.service.HospitalService;

public final class DatosIniciales {

    private DatosIniciales() {
    }

    public static HospitalService crearHospital() {
        HospitalService hospital = new HospitalService(
                new UnidadHospitalaria("HU", "Hospital Universitario", TipoUnidad.HOSPITAL, "Dra. Laura Méndez", 0));
        cargarOrganigrama(hospital);
        cargarRedTraslados(hospital);
        return hospital;
    }

    private static void cargarOrganigrama(HospitalService h) {
        registrar(h, "HU", "AUR", "Área de Urgencias", TipoUnidad.AREA, "Dr. Andrés Torres", 0);
        registrar(h, "HU", "ACL", "Área Clínica", TipoUnidad.AREA, "Dra. Paola Ríos", 0);
        registrar(h, "HU", "AQX", "Área Quirúrgica", TipoUnidad.AREA, "Dr. Jorge Salas", 0);
        registrar(h, "HU", "ACC", "Área de Cuidado Crítico", TipoUnidad.AREA, "Dra. Carmen Vega", 0);
        registrar(h, "HU", "ADX", "Área de Apoyo Diagnóstico", TipoUnidad.AREA, "Dr. Luis Herrera", 0);

        registrar(h, "AUR", "URA", "Urgencias Adultos", TipoUnidad.SERVICIO, "Dr. Felipe Rojas", 30);
        registrar(h, "AUR", "URP", "Urgencias Pediátricas", TipoUnidad.SERVICIO, "Dra. Ana Castro", 15);
        registrar(h, "ACL", "MIN", "Medicina Interna", TipoUnidad.SERVICIO, "Dr. Ricardo Peña", 40);
        registrar(h, "ACL", "PED", "Pediatría", TipoUnidad.SERVICIO, "Dra. Sofía Navarro", 25);
        registrar(h, "AQX", "CGE", "Cirugía General", TipoUnidad.SERVICIO, "Dr. Martín Ortiz", 20);
        registrar(h, "AQX", "ORT", "Ortopedia", TipoUnidad.SERVICIO, "Dr. Camilo Duarte", 18);
        registrar(h, "ACC", "UCIA", "UCI Adultos", TipoUnidad.SERVICIO, "Dra. Valeria Suárez", 12);
        registrar(h, "ACC", "UCIN", "UCI Neonatal", TipoUnidad.SERVICIO, "Dra. Isabel Mora", 10);
        registrar(h, "ADX", "IMG", "Imagenología", TipoUnidad.SERVICIO, "Dr. Esteban Gil", 0);
        registrar(h, "ADX", "LAB", "Laboratorio Clínico", TipoUnidad.SERVICIO, "Dra. Natalia Cruz", 0);

        registrar(h, "MIN", "CARD", "Cardiología", TipoUnidad.ESPECIALIDAD, "Dra. Elena Pérez", 14);
        registrar(h, "MIN", "NEUM", "Neumología", TipoUnidad.ESPECIALIDAD, "Dr. Hugo Lozano", 10);
        registrar(h, "PED", "NEO", "Neonatología", TipoUnidad.ESPECIALIDAD, "Dra. Lucía Ramos", 8);
        registrar(h, "CGE", "CVA", "Cirugía Vascular", TipoUnidad.ESPECIALIDAD, "Dr. Daniel Acosta", 6);
        registrar(h, "ORT", "COL", "Cirugía de Columna", TipoUnidad.ESPECIALIDAD, "Dr. Sergio Molina", 5);

        registrar(h, "CARD", "HEMO", "Hemodinamia", TipoUnidad.SUBESPECIALIDAD, "Dr. Iván Paredes", 4);
        registrar(h, "CARD", "ELEC", "Electrofisiología", TipoUnidad.SUBESPECIALIDAD, "Dra. Marta Silva", 3);
    }

    private static void cargarRedTraslados(HospitalService h) {
        h.registrarTraslado("URA", "UCIA", 25);
        h.registrarTraslado("URA", "CARD", 5);
        h.registrarTraslado("URA", "IMG", 4);
        h.registrarTraslado("URA", "CGE", 8);
        h.registrarTraslado("URA", "ORT", 7);

        h.registrarTraslado("CARD", "HEMO", 3);
        h.registrarTraslado("CARD", "ELEC", 6);
        h.registrarTraslado("CARD", "UCIA", 15);
        h.registrarTraslado("HEMO", "UCIA", 4);
        h.registrarTraslado("ELEC", "CARD", 6);

        h.registrarTraslado("IMG", "NEUM", 6);
        h.registrarTraslado("IMG", "CVA", 9);
        h.registrarTraslado("IMG", "LAB", 2);
        h.registrarTraslado("NEUM", "UCIA", 10);

        h.registrarTraslado("CGE", "CVA", 5);
        h.registrarTraslado("CVA", "UCIA", 7);
        h.registrarTraslado("ORT", "COL", 6);
        h.registrarTraslado("COL", "UCIA", 12);

        h.registrarTraslado("UCIA", "MIN", 10);
        h.registrarTraslado("MIN", "CARD", 4);
        h.registrarTraslado("MIN", "NEUM", 5);
        h.registrarTraslado("MIN", "LAB", 3);

        h.registrarTraslado("URP", "PED", 5);
        h.registrarTraslado("URP", "UCIN", 20);
        h.registrarTraslado("PED", "NEO", 6);
        h.registrarTraslado("NEO", "UCIN", 3);
        h.registrarTraslado("UCIN", "PED", 8);
    }

    private static void registrar(HospitalService h, String codigoPadre, String codigo, String nombre,
                                  TipoUnidad tipo, String responsable, int camas) {
        h.registrarUnidad(codigoPadre, new UnidadHospitalaria(codigo, nombre, tipo, responsable, camas));
    }
}
