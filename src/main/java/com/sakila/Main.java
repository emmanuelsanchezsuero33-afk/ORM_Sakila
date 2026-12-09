package com.sakila;

import com.sakila.data.DatabaseConnection;
import com.sakila.views.ActorView;
import com.sakila.views.FilmView;
import com.sakila.views.CategoryView;
import com.sakila.views.CustomerView;
import com.sakila.views.CountryView;
import com.sakila.views.CityView;
import com.sakila.views.AddressView;
import com.sakila.views.LanguageView;
import com.sakila.views.StoreView;
import com.sakila.views.StaffView;
import com.sakila.views.InventoryView;
import com.sakila.views.RentalView;
import com.sakila.views.PaymentView;
import com.sakila.views.FilmActorView;
import com.sakila.views.FilmCategoryView;
import com.sakila.views.FilmTextView;
import com.sakila.views.ExportView;
import com.sakila.views.StatisticsView;
import com.sakila.views.Menu;

import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        System.out.println("PROYECTO ORM SAKILA");
        System.out.println("--------------------");

        try (Connection conexion = DatabaseConnection.getConnection()) {

            if (conexion != null) {
                System.out.println("Conexion exitosa con MySQL.");
                System.out.println("Base de datos Sakila conectada.");
            }

        } catch (SQLException e) {
            System.out.println("Error al conectar con MySQL.");
            System.out.println(e.getMessage());
            return;
        }

        Menu menu = new Menu();

        ActorView actorView = new ActorView(menu.getScanner());
        FilmView filmView = new FilmView(menu.getScanner());
        CategoryView categoryView = new CategoryView(menu.getScanner());
        CustomerView customerView = new CustomerView(menu.getScanner());
        CountryView countryView = new CountryView(menu.getScanner());
        CityView cityView = new CityView(menu.getScanner());
        AddressView addressView = new AddressView(menu.getScanner());
        LanguageView languageView = new LanguageView(menu.getScanner());
        StoreView storeView = new StoreView(menu.getScanner());
        StaffView staffView = new StaffView(menu.getScanner());
        InventoryView inventoryView = new InventoryView(menu.getScanner());
        RentalView rentalView = new RentalView(menu.getScanner());
        PaymentView paymentView = new PaymentView(menu.getScanner());
        FilmActorView filmActorView = new FilmActorView(menu.getScanner());
        FilmCategoryView filmCategoryView = new FilmCategoryView(menu.getScanner());
        FilmTextView filmTextView = new FilmTextView(menu.getScanner());
        ExportView exportView = new ExportView(menu.getScanner());
        StatisticsView statisticsView = new StatisticsView(menu.getScanner());
        int opcion;

        do {
            opcion = menu.mostrarMenuPrincipal();
            System.out.println("Opcion recibida: " + opcion);
            switch (opcion) {
                case 1:
                    actorView.mostrarMenu();
                    System.out.println("Entrando al modulo de actores.");
                    break;
                case 2:
                    filmView.mostrarMenu();
                    break;
                case 3:
                    categoryView.mostrarMenu();
                    break;
                case 4:
                    customerView.mostrarMenu();
                    break;
                case 5:
                    countryView.mostrarMenu();
                    break;
                case 6:
                    cityView.mostrarMenu();
                    break;
                case 7:
                    addressView.mostrarMenu();
                    break;
                case 8:
                    languageView.mostrarMenu();
                    break;
                case 9:
                    storeView.mostrarMenu();
                    break;
                case 10:
                    staffView.mostrarMenu();
                    break;
                case 11:
                    inventoryView.mostrarMenu();
                    break;
                case 12:
                    rentalView.mostrarMenu();
                    break;
                case 13:
                    paymentView.mostrarMenu();
                    break;
                case 14:
                    filmActorView.mostrarMenu();
                    break;
                case 15:
                    filmCategoryView.mostrarMenu();
                    break;
                case 16:
                    filmTextView.mostrarMenu();
                    break;
                case 17:
                    exportView.mostrarMenu();
                    break;
                case 18:
                    statisticsView.mostrarEstadisticas();
                    break;
                case 0:
                    System.out.println("Saliendo del sistema ORM Sakila.");
                    break;

                case -1:
                    System.out.println("Opcion no valida.");
                    break;

                default:
                    System.out.println(
                            "El modulo seleccionado esta pendiente de integracion.");
                    break;
            }

        } while (opcion != 0);
    }
}