package com.mjallerp;

import com.mjallerp.data.DatosIniciales;
import com.mjallerp.service.HospitalService;
import com.mjallerp.ui.MenuConsola;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        HospitalService hospital = DatosIniciales.crearHospital();
        MenuConsola menu = new MenuConsola(hospital, new Scanner(System.in));
        menu.iniciar();
    }
}
