package com.cobo.valde.emi.cajero.service;

import java.util.Scanner;

public class Cajero {
    public static void menu() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Bienvenido al cajero automático");
        System.out.println("Ingrese su numero de cuenta: ");
        int cuenta = scanner.nextInt();
        System.out.println("Ingrese su pin: ");
        int pin = scanner.nextInt();


    }
}
