package controlador;

import java.io.IOException;
import modelo.ServicioPredios;
import vista.VistaConsola;

public class ControladorPredios {
    private final ServicioPredios servicio;
    private final VistaConsola vista;

    public ControladorPredios() {
        this.servicio = new ServicioPredios();
        this.vista = new VistaConsola();
    }

    public void iniciar() {
        try {
            long inicioCarga = System.nanoTime();
            int total = servicio.cargarCSV("data/predios.csv");
            long finCarga = System.nanoTime();
            vista.mostrarMensaje("Archivo cargado correctamente. Total de registros: " + total);
            vista.mostrarTiempo("carga del CSV", finCarga - inicioCarga);
        } catch (IOException e) {
            vista.mostrarError(e.getMessage());
            vista.cerrar();
            return;
        }

        boolean ejecutando = true;
        while (ejecutando) {
            int opcion = vista.mostrarMenuPrincipal();
            switch (opcion) {
                case 1 -> manejarOrdenamiento();
                case 2 -> manejarBusqueda();
                case 0 -> {
                    ejecutando = false;
                    vista.mostrarMensaje("Saliendo del programa...");
                }
                default -> vista.mostrarError("Opción no válida.");
            }
        }
        vista.cerrar();
    }

    private void manejarOrdenamiento() {
        int columna = vista.solicitarColumna("ordenar");
        if (columna < 1 || columna > 4) {
            vista.mostrarError("Columna inválida. Debe estar entre 1 y 4.");
            return;
        }
        long tiempoNs = servicio.ordenarPorColumnaQuicksort(columna);
        vista.mostrarMensaje("Predios ordenados por '" + nombreColumna(columna) + "' usando Quicksort.");
        vista.mostrarTiempo("ordenamiento Quicksort", tiempoNs);
    }

    private void manejarBusqueda() {
        int columna = vista.solicitarColumna("buscar");
        if (columna < 1 || columna > 4) {
            vista.mostrarError("Columna inválida. Debe estar entre 1 y 4.");
            return;
        }
        if (servicio.getColumnaOrdenada() != columna) {
            vista.mostrarMensaje("La columna '" + nombreColumna(columna) +
                    "' no estaba ordenada actualmente. Ordenando primero con Quicksort...");
            long tiempoOrden = servicio.ordenarPorColumnaQuicksort(columna);
            vista.mostrarTiempo("ordenamiento previo Quicksort", tiempoOrden);
        }
        String valor = vista.solicitarValorBusqueda(nombreColumna(columna));
        ServicioPredios.ResultadoBusqueda resultado = servicio.buscarBinario(columna, valor);
        vista.mostrarResultados(resultado.getResultados());
        vista.mostrarTiempo("búsqueda binaria", resultado.getTiempoNanosegundos());
    }

    private String nombreColumna(int columna) {
        return switch (columna) {
            case 1 -> "npn";
            case 2 -> "municipio";
            case 3 -> "direccion";
            case 4 -> "ficha";
            default -> "desconocida";
        };
    }

    public static void main(String[] args) {
        new ControladorPredios().iniciar();
    }
}