package com.sakila.views;

import com.sakila.controllers.PaymentController;
import com.sakila.controllers.CustomerController;
import com.sakila.controllers.StaffController;
import com.sakila.controllers.RentalController;

import com.sakila.models.Payment;
import com.sakila.models.Customer;
import com.sakila.models.Staff;
import com.sakila.models.Rental;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Vista para administrar los pagos de Sakila.
 */
public class PaymentView {

    private final Scanner scanner;
    private final PaymentController controller;
    private final CustomerController customerController;
    private final StaffController staffController;
    private final RentalController rentalController;

    public PaymentView(Scanner scanner) {
        this.scanner = scanner;
        this.controller = new PaymentController();
        this.customerController = new CustomerController();
        this.staffController = new StaffController();
        this.rentalController = new RentalController();
    }

    public void mostrarMenu() {
        int opcion;

        do {
            System.out.println("\n===== ADMINISTRAR PAGOS =====");
            System.out.println("1. Registrar pago");
            System.out.println("2. Buscar pago por ID");
            System.out.println("3. Listar pagos");
            System.out.println("4. Buscar por cliente");
            System.out.println("5. Buscar por empleado");
            System.out.println("6. Buscar por alquiler");
            System.out.println("7. Actualizar pago");
            System.out.println("8. Desactivar pago");
            System.out.println("0. Volver al menú principal");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();

            switch (opcion) {
                case 1:
                    registrarPago();
                    break;
                case 2:
                    buscarPorId();
                    break;
                case 3:
                    listarPagos();
                    break;
                case 4:
                    buscarPorCampo("customer_id");
                    break;
                case 5:
                    buscarPorCampo("staff_id");
                    break;
                case 6:
                    buscarPorCampo("rental_id");
                    break;
                case 7:
                    actualizarPago();
                    break;
                case 8:
                    desactivarPago();
                    break;
                case 0:
                    System.out.println("Volviendo al menú principal...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }

        } while (opcion != 0);
    }

    private int leerEntero() {
        while (!scanner.hasNextInt()) {
            System.out.print("Introduzca un número válido: ");
            scanner.nextLine();
        }

        int numero = scanner.nextInt();
        scanner.nextLine();
        return numero;
    }

    private BigDecimal leerMonto() {
        while (true) {
            try {
                System.out.print("Introduzca el monto del pago: ");
                BigDecimal monto = new BigDecimal(scanner.nextLine());

                if (monto.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("El monto debe ser mayor que cero.");
                    continue;
                }

                return monto;

            } catch (NumberFormatException e) {
                System.out.println("Introduzca un monto válido.");
            }
        }
    }

    private Customer seleccionarCliente() {
        ArrayList<Customer> clientes = customerController.get();

        if (clientes.isEmpty()) {
            System.out.println("No hay clientes disponibles.");
            return null;
        }

        System.out.println("\nClientes disponibles:");

        for (Customer cliente : clientes) {
            System.out.println(cliente);
        }

        System.out.print("Introduzca el ID del cliente: ");
        int id = leerEntero();

        for (Customer cliente : clientes) {
            if (cliente.getId() == id) {
                return cliente;
            }
        }

        System.out.println("Cliente no encontrado.");
        return null;
    }

    private Staff seleccionarEmpleado() {
        ArrayList<Staff> empleados = staffController.get();

        if (empleados.isEmpty()) {
            System.out.println("No hay empleados disponibles.");
            return null;
        }

        System.out.println("\nEmpleados disponibles:");

        for (Staff empleado : empleados) {
            System.out.println(empleado);
        }

        System.out.print("Introduzca el ID del empleado: ");
        int id = leerEntero();

        for (Staff empleado : empleados) {
            if (empleado.getId() == id) {
                return empleado;
            }
        }

        System.out.println("Empleado no encontrado.");
        return null;
    }

    private Rental seleccionarAlquiler() {
        ArrayList<Rental> alquileres = rentalController.get();

        if (alquileres.isEmpty()) {
            System.out.println("No hay alquileres disponibles.");
            return null;
        }

        System.out.println("\nAlquileres disponibles:");

        for (Rental alquiler : alquileres) {
            System.out.println(alquiler);
        }

        System.out.print("Introduzca el ID del alquiler: ");
        int id = leerEntero();

        for (Rental alquiler : alquileres) {
            if (alquiler.getId() == id) {
                return alquiler;
            }
        }

        System.out.println("Alquiler no encontrado.");
        return null;
    }

    private void registrarPago() {
        System.out.println("\n--- REGISTRAR PAGO ---");

        Customer cliente = seleccionarCliente();
        if (cliente == null) {
            return;
        }

        Staff empleado = seleccionarEmpleado();
        if (empleado == null) {
            return;
        }

        Rental alquiler = seleccionarAlquiler();
        if (alquiler == null) {
            return;
        }

        BigDecimal monto = leerMonto();

        Payment pago = new Payment(
                null,
                cliente,
                empleado,
                alquiler,
                monto,
                null);

        if (controller.post(pago)) {
            System.out.println("Pago registrado correctamente.");
        } else {
            System.out.println("No se pudo registrar el pago.");
        }
    }

    private void buscarPorId() {
        System.out.print("Introduzca el ID del pago: ");
        int id = leerEntero();

        Payment pago = controller.get(id);

        if (pago != null) {
            System.out.println(pago);
        } else {
            System.out.println("Pago no encontrado.");
        }
    }

    private void listarPagos() {
        ArrayList<Payment> pagos = controller.get();

        if (pagos.isEmpty()) {
            System.out.println("No hay pagos disponibles.");
            return;
        }

        for (Payment pago : pagos) {
            System.out.println(pago);
        }
    }

    private void buscarPorCampo(String campo) {
        System.out.print("Introduzca el ID correspondiente: ");
        String id = scanner.nextLine();

        ArrayList<Payment> pagos = controller.get(campo, id);

        if (pagos.isEmpty()) {
            System.out.println("No se encontraron pagos.");
            return;
        }

        for (Payment pago : pagos) {
            System.out.println(pago);
        }
    }

    private void actualizarPago() {
        System.out.print("ID del pago que desea actualizar: ");
        int id = leerEntero();

        Payment pago = controller.get(id);

        if (pago == null) {
            System.out.println("Pago no encontrado.");
            return;
        }

        System.out.println("Pago actual: " + pago);

        Customer cliente = seleccionarCliente();
        if (cliente == null) {
            return;
        }

        Staff empleado = seleccionarEmpleado();
        if (empleado == null) {
            return;
        }

        Rental alquiler = seleccionarAlquiler();
        if (alquiler == null) {
            return;
        }

        BigDecimal monto = leerMonto();

        pago.setCustomer(cliente);
        pago.setStaff(empleado);
        pago.setRental(alquiler);
        pago.setAmount(monto);

        if (controller.put(pago)) {
            System.out.println("Pago actualizado correctamente.");
        } else {
            System.out.println("No se pudo actualizar el pago.");
        }
    }

    private void desactivarPago() {
        System.out.print("ID del pago que desea desactivar: ");
        int id = leerEntero();

        Payment pago = controller.get(id);

        if (pago == null) {
            System.out.println("Pago no encontrado.");
            return;
        }

        if (controller.delete(id)) {
            System.out.println("Pago desactivado correctamente.");
        } else {
            System.out.println("No se pudo desactivar el pago.");
        }
    }
}