package com.mjallerp.ui;

import com.mjallerp.graph.Arista;
import com.mjallerp.graph.Ruta;
import com.mjallerp.model.TipoUnidad;
import com.mjallerp.model.UnidadHospitalaria;
import com.mjallerp.service.HospitalService;

import java.util.List;
import java.util.Scanner;

public class MenuConsola {

    private final HospitalService hospital;
    private final Scanner entrada;

    public MenuConsola(HospitalService hospital, Scanner entrada) {
        this.hospital = hospital;
        this.entrada = entrada;
    }

    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ");
            System.out.println();
            try {
                ejecutar(opcion);
            } catch (IllegalArgumentException e) {
                System.out.println("[!] " + e.getMessage());
            }
            if (opcion != 0) {
                pausar();
            }
        } while (opcion != 0);
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("==========================================================");
        System.out.println("     SISTEMA HOSPITALARIO - ORGANIGRAMA Y TRASLADOS");
        System.out.println("==========================================================");
        System.out.println(" ORGANIGRAMA DEL HOSPITAL");
        System.out.println("  1. Registrar unidad hospitalaria");
        System.out.println("  2. Ver organigrama del hospital");
        System.out.println("  3. Buscar unidad");
        System.out.println("  4. Consultar dependencias y unidad superior");
        System.out.println("  5. Recorrer organigrama");
        System.out.println("  6. Consultar nivel y altura");
        System.out.println("  7. Modificar datos de una unidad");
        System.out.println("  8. Reubicar unidad en el organigrama");
        System.out.println("  9. Eliminar unidad");
        System.out.println(" RED DE TRASLADOS DE PACIENTES");
        System.out.println(" 10. Registrar ruta de traslado");
        System.out.println(" 11. Eliminar ruta de traslado");
        System.out.println(" 12. Modificar tiempo de traslado");
        System.out.println(" 13. Ver remisiones de una unidad");
        System.out.println(" 14. Verificar traslado directo entre unidades");
        System.out.println(" 15. Explorar red de remisiones por niveles (BFS)");
        System.out.println(" 16. Explorar red de remisiones en profundidad (DFS)");
        System.out.println(" 17. Buscar ruta con menos traslados");
        System.out.println(" 18. Buscar ruta de traslado más rápida (Dijkstra)");
        System.out.println(" 19. Ver red completa de traslados");
        System.out.println(" SISTEMA");
        System.out.println(" 20. Resumen completo del sistema");
        System.out.println("  0. Salir");
        System.out.println("----------------------------------------------------------");
    }

    private void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrarUnidad();
            case 2 -> verOrganigrama();
            case 3 -> buscarUnidad();
            case 4 -> consultarDependencias();
            case 5 -> recorrerOrganigrama();
            case 6 -> consultarNivelYAltura();
            case 7 -> modificarUnidad();
            case 8 -> reubicarUnidad();
            case 9 -> eliminarUnidad();
            case 10 -> registrarTraslado();
            case 11 -> eliminarTraslado();
            case 12 -> modificarTiempoTraslado();
            case 13 -> verRemisiones();
            case 14 -> verificarTrasladoDirecto();
            case 15 -> explorarPorNiveles();
            case 16 -> explorarEnProfundidad();
            case 17 -> buscarRutaMenosTraslados();
            case 18 -> buscarRutaMasRapida();
            case 19 -> System.out.print(hospital.verRedTraslados());
            case 20 -> mostrarResumen();
            case 0 -> System.out.println("Saliendo del sistema hospitalario. Hasta pronto.");
            default -> System.out.println("[!] Opción no válida. Elija un número del menú.");
        }
    }

    private void registrarUnidad() {
        System.out.println("--- Registrar unidad hospitalaria ---");
        String codigoPadre = leerTexto("Código de la unidad superior (ej. ACL): ");
        String codigo = leerTexto("Código de la nueva unidad: ");
        String nombre = leerTexto("Nombre: ");
        TipoUnidad tipo = leerTipoUnidad();
        String responsable = leerTextoOpcional("Responsable (Enter para dejar sin asignar): ");
        int camas = leerEntero("Número de camas: ");
        hospital.registrarUnidad(codigoPadre, new UnidadHospitalaria(codigo, nombre, tipo, responsable, camas));
        System.out.println("[OK] Unidad registrada. Así queda su unidad superior:");
        System.out.print(hospital.verOrganigrama(codigoPadre));
        if (tipo.puedeRecibirPacientes()) {
            System.out.println("La unidad también se agregó a la red de traslados.");
        }
    }

    private void verOrganigrama() {
        String codigo = leerTextoOpcional("Código de la unidad a mostrar (Enter para el hospital completo): ");
        System.out.println();
        System.out.print(codigo.isBlank() ? hospital.verOrganigrama() : hospital.verOrganigrama(codigo));
    }

    private void buscarUnidad() {
        String codigo = leerTexto("Código de la unidad a buscar: ");
        UnidadHospitalaria unidad = hospital.buscarUnidad(codigo);
        if (unidad == null) {
            System.out.println("[!] No se encontró ninguna unidad con el código " + codigo.toUpperCase());
            return;
        }
        System.out.println("[OK] Unidad encontrada:");
        System.out.println(unidad.detalle());
        UnidadHospitalaria superior = hospital.unidadSuperior(codigo);
        System.out.println("Depende de: " + (superior == null ? "ninguna (es la raíz)" : superior));
        System.out.println("Nivel en el organigrama: " + hospital.nivel(codigo));
    }

    private void consultarDependencias() {
        String codigo = leerTexto("Código de la unidad: ");
        UnidadHospitalaria superior = hospital.unidadSuperior(codigo);
        List<UnidadHospitalaria> dependientes = hospital.unidadesDependientes(codigo);
        System.out.println("Unidad superior: " + (superior == null ? "ninguna (es la raíz del organigrama)" : superior));
        if (dependientes.isEmpty()) {
            System.out.println("Unidades dependientes: ninguna (es una hoja del organigrama)");
        } else {
            System.out.println("Unidades dependientes directas (" + dependientes.size() + "):");
            for (UnidadHospitalaria unidad : dependientes) {
                System.out.println("  - " + unidad + " | " + unidad.getTipo());
            }
        }
    }

    private void recorrerOrganigrama() {
        System.out.println("--- Recorrido en profundidad (preorden) ---");
        System.out.println("Visita cada unidad y luego baja por todas sus dependencias antes de pasar a la siguiente rama.");
        List<UnidadHospitalaria> preorden = hospital.recorridoPreorden();
        for (int i = 0; i < preorden.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + preorden.get(i));
        }
        System.out.println();
        System.out.println("--- Recorrido por niveles ---");
        System.out.println("Usa una cola: muestra todas las unidades de un nivel antes de bajar al siguiente.");
        List<List<UnidadHospitalaria>> niveles = hospital.recorridoPorNiveles();
        for (int i = 0; i < niveles.size(); i++) {
            System.out.println("  Nivel " + i + ": " + niveles.get(i));
        }
    }

    private void consultarNivelYAltura() {
        String codigo = leerTextoOpcional("Código de la unidad (Enter para solo la altura del organigrama): ");
        if (!codigo.isBlank()) {
            UnidadHospitalaria unidad = hospital.buscarUnidad(codigo);
            if (unidad == null) {
                System.out.println("[!] No existe la unidad con el código " + codigo.toUpperCase());
                return;
            }
            System.out.println(unidad + " está en el nivel " + hospital.nivel(codigo)
                    + " (pasos desde el Hospital).");
            System.out.println("Altura de su subárbol: " + hospital.altura(codigo)
                    + " (niveles de dependencias por debajo).");
        }
        System.out.println("Altura del organigrama completo: " + hospital.alturaOrganigrama());
    }

    private void modificarUnidad() {
        String codigo = leerTexto("Código de la unidad a modificar: ");
        UnidadHospitalaria unidad = hospital.buscarUnidad(codigo);
        if (unidad == null) {
            System.out.println("[!] No existe la unidad con el código " + codigo.toUpperCase());
            return;
        }
        System.out.println("Datos actuales: " + unidad.detalle());
        System.out.println("Deje en blanco lo que no desea cambiar.");
        String nombre = leerTextoOpcional("Nuevo nombre: ");
        String responsable = leerTextoOpcional("Nuevo responsable: ");
        Integer camas = leerEnteroOpcional("Nuevo número de camas: ");
        hospital.modificarUnidad(codigo, nombre, responsable, camas);
        System.out.println("[OK] Datos actualizados: " + unidad.detalle());
    }

    private void reubicarUnidad() {
        String codigo = leerTexto("Código de la unidad a reubicar: ");
        String nuevoPadre = leerTexto("Código de la nueva unidad superior: ");
        hospital.reubicarUnidad(codigo, nuevoPadre);
        System.out.println("[OK] Unidad reubicada junto con sus dependencias:");
        System.out.print(hospital.verOrganigrama(nuevoPadre));
    }

    private void eliminarUnidad() {
        String codigo = leerTexto("Código de la unidad a eliminar: ");
        UnidadHospitalaria unidad = hospital.buscarUnidad(codigo);
        int trasladosAntes = hospital.totalTraslados();
        UnidadHospitalaria eliminada = hospital.eliminarUnidad(codigo);
        System.out.println("[OK] Se eliminó " + eliminada + " del organigrama.");
        if (unidad != null && unidad.puedeRecibirPacientes()) {
            System.out.println("También se eliminó de la red con " + (trasladosAntes - hospital.totalTraslados())
                    + " ruta(s) de traslado asociada(s).");
        }
    }

    private void registrarTraslado() {
        String origen = leerTexto("Código de la unidad que remite: ");
        String destino = leerTexto("Código de la unidad que recibe: ");
        double minutos = leerDecimal("Tiempo de traslado en minutos: ");
        hospital.registrarTraslado(origen, destino, minutos);
        System.out.println("[OK] Ruta registrada: " + hospital.buscarUnidad(origen) + " -> "
                + hospital.buscarUnidad(destino) + " (" + formatoMinutos(minutos) + ")");
    }

    private void eliminarTraslado() {
        String origen = leerTexto("Código de la unidad que remite: ");
        String destino = leerTexto("Código de la unidad que recibe: ");
        if (hospital.eliminarTraslado(origen, destino)) {
            System.out.println("[OK] Ruta de traslado eliminada.");
        } else {
            System.out.println("[!] No existía una ruta de traslado directa entre esas unidades.");
        }
    }

    private void modificarTiempoTraslado() {
        String origen = leerTexto("Código de la unidad que remite: ");
        String destino = leerTexto("Código de la unidad que recibe: ");
        double minutos = leerDecimal("Nuevo tiempo de traslado en minutos: ");
        hospital.modificarTiempoTraslado(origen, destino, minutos);
        System.out.println("[OK] Tiempo actualizado a " + formatoMinutos(minutos) + ".");
    }

    private void verRemisiones() {
        String codigo = leerTexto("Código de la unidad: ");
        List<Arista<UnidadHospitalaria>> remisiones = hospital.remisionesDesde(codigo);
        System.out.println("Remisiones desde " + hospital.buscarUnidad(codigo) + ":");
        if (remisiones.isEmpty()) {
            System.out.println("  (no remite a ninguna unidad)");
        }
        for (Arista<UnidadHospitalaria> remision : remisiones) {
            System.out.println("  -> " + remision.getDestino() + " | " + formatoMinutos(remision.getPeso()));
        }
        System.out.println("Remisiones enviadas (grado de salida): " + hospital.remisionesEnviadas(codigo));
        System.out.println("Remisiones recibidas (grado de entrada): " + hospital.remisionesRecibidas(codigo));
    }

    private void verificarTrasladoDirecto() {
        String origen = leerTexto("Código de la unidad que remite: ");
        String destino = leerTexto("Código de la unidad que recibe: ");
        if (hospital.existeTrasladoDirecto(origen, destino)) {
            System.out.println("[OK] Sí existe traslado directo de " + hospital.buscarUnidad(origen)
                    + " a " + hospital.buscarUnidad(destino) + ".");
        } else {
            System.out.println("[!] No existe traslado directo de " + hospital.buscarUnidad(origen)
                    + " a " + hospital.buscarUnidad(destino) + ".");
        }
    }

    private void explorarPorNiveles() {
        String codigo = leerTexto("Código de la unidad de inicio: ");
        System.out.println("BFS usa una cola: primero las remisiones directas, luego las que requieren 2 traslados, y así.");
        List<List<UnidadHospitalaria>> niveles = hospital.explorarRedPorNiveles(codigo);
        for (int i = 0; i < niveles.size(); i++) {
            String etiqueta = i == 0 ? "inicio" : i + " traslado(s)";
            System.out.println("  Nivel " + i + " (" + etiqueta + "): " + niveles.get(i));
        }
    }

    private void explorarEnProfundidad() {
        String codigo = leerTexto("Código de la unidad de inicio: ");
        System.out.println("DFS sigue una cadena de remisiones hasta el final antes de regresar y tomar otra.");
        List<UnidadHospitalaria> recorrido = hospital.explorarRedEnProfundidad(codigo);
        for (int i = 0; i < recorrido.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + recorrido.get(i));
        }
    }

    private void buscarRutaMenosTraslados() {
        String origen = leerTexto("Código de la unidad de origen: ");
        String destino = leerTexto("Código de la unidad de destino: ");
        Ruta<UnidadHospitalaria> ruta = hospital.rutaConMenosTraslados(origen, destino);
        mostrarRuta("Ruta con menos traslados (BFS)", ruta);
    }

    private void buscarRutaMasRapida() {
        String origen = leerTexto("Código de la unidad de origen: ");
        String destino = leerTexto("Código de la unidad de destino: ");
        Ruta<UnidadHospitalaria> rapida = hospital.rutaMasRapida(origen, destino);
        mostrarRuta("Ruta más rápida (Dijkstra)", rapida);
        if (rapida.existe()) {
            Ruta<UnidadHospitalaria> menosTraslados = hospital.rutaConMenosTraslados(origen, destino);
            System.out.println();
            mostrarRuta("Comparación: ruta con menos traslados", menosTraslados);
        }
    }

    private void mostrarRuta(String titulo, Ruta<UnidadHospitalaria> ruta) {
        System.out.println(titulo + ":");
        if (!ruta.existe()) {
            System.out.println("  [!] No existe una ruta de traslado entre esas unidades.");
            return;
        }
        System.out.println("  " + ruta);
        System.out.println("  Traslados: " + ruta.cantidadSaltos() + " | Tiempo total: " + formatoMinutos(ruta.getCostoTotal()));
    }

    private void mostrarResumen() {
        System.out.println("=== ORGANIGRAMA ===");
        System.out.print(hospital.verOrganigrama());
        System.out.println("Unidades registradas: " + hospital.totalUnidades());
        System.out.println("Altura del organigrama: " + hospital.alturaOrganigrama());
        System.out.println();
        System.out.println("=== RED DE TRASLADOS ===");
        System.out.print(hospital.verRedTraslados());
        System.out.println("Unidades en la red: " + hospital.totalUnidadesEnRed());
        System.out.println("Rutas de traslado: " + hospital.totalTraslados());
    }

    private String formatoMinutos(double minutos) {
        if (minutos == Math.rint(minutos)) {
            return (long) minutos + " min";
        }
        return minutos + " min";
    }

    private TipoUnidad leerTipoUnidad() {
        while (true) {
            System.out.println("Tipo de unidad:");
            System.out.print(TipoUnidad.opcionesMenu());
            int codigo = leerEntero("Seleccione el número del tipo: ");
            try {
                return TipoUnidad.desdeCodigo(codigo);
            } catch (IllegalArgumentException e) {
                System.out.println("[!] " + e.getMessage());
            }
        }
    }

    private String leerTexto(String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = entrada.nextLine().trim();
            if (!texto.isEmpty()) {
                return texto;
            }
            System.out.println("[!] Este dato es obligatorio.");
        }
    }

    private String leerTextoOpcional(String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje);
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("[!] Debe ingresar un número entero.");
            }
        }
    }

    private Integer leerEnteroOpcional(String mensaje) {
        while (true) {
            String texto = leerTextoOpcional(mensaje);
            if (texto.isEmpty()) {
                return null;
            }
            try {
                return Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                System.out.println("[!] Debe ingresar un número entero o dejarlo en blanco.");
            }
        }
    }

    private double leerDecimal(String mensaje) {
        while (true) {
            String texto = leerTexto(mensaje).replace(',', '.');
            try {
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.println("[!] Debe ingresar un número, por ejemplo 12 o 7.5");
            }
        }
    }

    private void pausar() {
        System.out.print("\nPresione Enter para volver al menú...");
        if (entrada.hasNextLine()) {
            entrada.nextLine();
        }
    }
}
