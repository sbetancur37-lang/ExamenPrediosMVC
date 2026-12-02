package vista;

import java.util.List;
import java.util.Scanner;
import modelo.Predio;

public class VistaConsola {
    private final Scanner scanner = new Scanner(System.in);

    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    public void mostrarError(String error) {
        System.err.println("[ERROR] " + error);
    }

    public int mostrarMenuPrincipal() {
        System.out.println("\n=== CONSULTA DE PREDIOS (QUICKSORT + BÚSQUEDA BINARIA) ===");
        System.out.println("1. Ordenar predios por columna (Quicksort)");
        System.out.println("2. Buscar predio por columna (Búsqueda Binaria)");
        System.out.println("0. Salir");
        System.out.print("Elige una opción: ");
        return leerEntero();
    }

    public int solicitarColumna(String accion) {
        System.out.println("\nSelecciona la columna para " + accion + ":");
        System.out.println("1. npn");
        System.out.println("2. municipio");
        System.out.println("3. direccion");
        System.out.println("4. ficha");
        System.out.print("Columna (1-4): ");
        return leerEntero();
    }

    public String solicitarValorBusqueda(String nombreColumna) {
        System.out.print("Ingresa el valor a buscar en '" + nombreColumna + "': ");
        return scanner.nextLine();
    }

    public void mostrarTiempo(String operacion, long nanosegundos) {
        double milisegundos = nanosegundos / 1_000_000.0;
        System.out.printf("Tiempo de %s: %.3f ms (%d ns)%n", operacion, milisegundos, nanosegundos);
    }

    public void mostrarResultados(List<Predio> resultados) {
        if (resultados.isEmpty()) {
            System.out.println("No se encontraron predios con ese valor exacto.");
            return;
        }
        System.out.println("Coincidencias encontradas: " + resultados.size());
        int limite = Math.min(resultados.size(), 20);
        for (int i = 0; i < limite; i++) {
            System.out.println("  [" + (i + 1) + "] " + resultados.get(i));
        }
        if (resultados.size() > limite) {
            System.out.println("  ... y " + (resultados.size() - limite) + " registros adicionales.");
        }
    }

    private int leerEntero() {
        while (!scanner.hasNextInt()) {
            System.out.print("Por favor ingresa un número válido: ");
            scanner.next();
        }
        int valor = scanner.nextInt();
        scanner.nextLine(); // Limpiar salto de línea
        return valor;
    }

    public void cerrar() {
        scanner.close();
    }
}