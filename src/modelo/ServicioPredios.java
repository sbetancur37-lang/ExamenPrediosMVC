package modelo;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ServicioPredios {
    private Predio[] predios = new Predio[0];
    private int columnaOrdenada = 0;

    public int cargarCSV(String rutaArchivo) throws IOException {
        File archivo = new File(rutaArchivo);
        if (!archivo.exists()) {
            archivo = new File("data/predios.csv");
        }
        if (!archivo.exists()) {
            throw new IOException("No se encontró el archivo CSV en: " + archivo.getAbsolutePath());
        }

        List<Predio> lista = new ArrayList<>(50000);
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            String linea;
            boolean esEncabezado = true;
            while ((linea = br.readLine()) != null) {
                if (esEncabezado) {
                    esEncabezado = false;
                    continue;
                }
                if (linea.trim().isEmpty()) {
                    continue;
                }
                String[] partes = linea.split(",", -1);
                if (partes.length < 4) {
                    continue;
                }
                String npn = partes[0].trim();
                String municipio = partes[1].trim();
                String ficha = partes[partes.length - 1].trim();
                StringBuilder dirBuilder = new StringBuilder();
                for (int i = 2; i < partes.length - 1; i++) {
                    if (i > 2) {
                        dirBuilder.append(",");
                    }
                    dirBuilder.append(partes[i]);
                }
                String direccion = dirBuilder.toString().trim();
                lista.add(new Predio(npn, municipio, direccion, ficha));
            }
        }

        predios = lista.toArray(new Predio[0]);
        columnaOrdenada = 0;
        return predios.length;
    }

    public int getCantidadPredios() {
        return predios.length;
    }

    public int getColumnaOrdenada() {
        return columnaOrdenada;
    }

    public long ordenarPorColumnaQuicksort(int columna) {
        long inicio = System.nanoTime();
        if (predios.length > 1) {
            quicksort(0, predios.length - 1, columna);
        }
        columnaOrdenada = columna;
        return System.nanoTime() - inicio;
    }

    private void quicksort(int bajo, int alto, int columna) {
        while (bajo < alto) {
            int medio = bajo + (alto - bajo) / 2;
            String pivote = predios[medio].getValorPorColumna(columna);

            int lt = bajo;      // menor que pivote
            int gt = alto;      // mayor que pivote
            int i = bajo;       // elemento actual

            while (i <= gt) {
                String actual = predios[i].getValorPorColumna(columna);
                int cmp = actual.compareToIgnoreCase(pivote);
                if (cmp < 0) {
                    intercambiar(lt++, i++);
                } else if (cmp > 0) {
                    intercambiar(i, gt--);
                } else {
                    i++;
                }
            }

            // Recursar primero en la partición más pequeña para mantener poca profundidad de pila
            if ((lt - bajo) < (alto - gt)) {
                quicksort(bajo, lt - 1, columna);
                bajo = gt + 1;
            } else {
                quicksort(gt + 1, alto, columna);
                alto = lt - 1;
            }
        }
    }

    private void intercambiar(int i, int j) {
        if (i != j) {
            Predio temp = predios[i];
            predios[i] = predios[j];
            predios[j] = temp;
        }
    }

    public ResultadoBusqueda buscarBinario(int columna, String valorBuscado) {
        long inicio = System.nanoTime();
        String objetivo = valorBuscado != null ? valorBuscado.trim() : "";
        int izquierda = 0;
        int derecha = predios.length - 1;
        int indiceEncontrado = -1;

        while (izquierda <= derecha) {
            int medio = izquierda + (derecha - izquierda) / 2;
            String valorMedio = predios[medio].getValorPorColumna(columna);
            int cmp = valorMedio.compareToIgnoreCase(objetivo);

            if (cmp == 0) {
                indiceEncontrado = medio;
                derecha = medio - 1; // Buscar la primera ocurrencia
            } else if (cmp < 0) {
                izquierda = medio + 1;
            } else {
                derecha = medio - 1;
            }
        }

        List<Predio> coincidencias = new ArrayList<>();
        if (indiceEncontrado != -1) {
            int idx = indiceEncontrado;
            while (idx < predios.length &&
                    predios[idx].getValorPorColumna(columna).equalsIgnoreCase(objetivo)) {
                coincidencias.add(predios[idx]);
                idx++;
            }
        }

        long duracion = System.nanoTime() - inicio;
        return new ResultadoBusqueda(coincidencias, duracion);
    }

    public static class ResultadoBusqueda {
        private final List<Predio> resultados;
        private final long tiempoNanosegundos;

        public ResultadoBusqueda(List<Predio> resultados, long tiempoNanosegundos) {
            this.resultados = resultados;
            this.tiempoNanosegundos = tiempoNanosegundos;
        }

        public List<Predio> getResultados() {
            return resultados;
        }

        public long getTiempoNanosegundos() {
            return tiempoNanosegundos;
        }
    }
}