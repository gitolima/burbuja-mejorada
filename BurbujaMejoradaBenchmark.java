import java.util.Arrays;
import java.util.Random;

public class BurbujaMejoradaBenchmark {

    // Burbuja mejorada usando el índice del último intercambio
    public static void burbujaMejorada(int[] arreglo) {
        int n = arreglo.length;

        while (n > 1) {
            int ultimoIntercambio = 0;

            for (int i = 1; i < n; i++) {
                if (arreglo[i - 1] > arreglo[i]) {
                    int temporal = arreglo[i - 1];
                    arreglo[i - 1] = arreglo[i];
                    arreglo[i] = temporal;
                    ultimoIntercambio = i;
                }
            }

            // Todo lo que está después del último intercambio ya quedó en su lugar
            n = ultimoIntercambio;

            // Si no hubo intercambios, el arreglo ya estaba ordenado
            if (n == 0) break;
        }
    }

    // Genera un arreglo aleatorio
    private static int[] generarAleatorio(int tamaño, Random random) {
        int[] arreglo = new int[tamaño];
        for (int i = 0; i < tamaño; i++) {
            arreglo[i] = random.nextInt(100000); // rango simple
        }
        return arreglo;
    }

    // Genera un arreglo ordenado ascendente
    private static int[] generarOrdenado(int tamaño) {
        int[] arreglo = new int[tamaño];
        for (int i = 0; i < tamaño; i++) {
            arreglo[i] = i;
        }
        return arreglo;
    }

    // Genera un arreglo ordenado descendente
    private static int[] generarInvertido(int tamaño) {
        int[] arreglo = new int[tamaño];
        for (int i = 0; i < tamaño; i++) {
            arreglo[i] = tamaño - i;
        }
        return arreglo;
    }

    // Mide el tiempo de ejecución UNA vez (en nanosegundos)
    private static long medirTiempoUnaVez(int[] base) {
        int[] copia = Arrays.copyOf(base, base.length);

        long inicio = System.nanoTime();
        burbujaMejorada(copia);
        long fin = System.nanoTime();

        // Verificación rápida (opcional) de que quedó ordenado
        for (int i = 1; i < copia.length; i++) {
            if (copia[i - 1] > copia[i]) {
                throw new IllegalStateException("El ordenamiento falló en el índice " + i);
            }
        }

        return fin - inicio;
    }

    // Calcula la mediana del tiempo (en ms) con varias repeticiones
    private static double medianaEnMilisegundos(int[] base, int repeticiones) {
        long[] tiempos = new long[repeticiones];

        for (int i = 0; i < repeticiones; i++) {
            tiempos[i] = medirTiempoUnaVez(base);
        }

        Arrays.sort(tiempos);
        long mediana = tiempos[repeticiones / 2];
        return mediana / 1_000_000.0;
    }

    public static void main(String[] args) {
        int[] tamaños = {500, 1000, 2000, 4000, 8000};
        int repeticiones = 9; // impar para mediana clara

        Random random = new Random(12345);

        // Pequeño warm-up para estabilizar un poco el JIT
        for (int i = 0; i < 3; i++) {
            int[] w = generarAleatorio(2000, random);
            burbujaMejorada(w);
        }

        for (int tamaño : tamaños) {
            int[] aleatorio = generarAleatorio(tamaño, random);
            int[] ordenado = generarOrdenado(tamaño);
            int[] invertido = generarInvertido(tamaño);

            double tAleatorio = medianaEnMilisegundos(aleatorio, repeticiones);
            double tOrdenado  = medianaEnMilisegundos(ordenado, repeticiones);
            double tInvertido = medianaEnMilisegundos(invertido, repeticiones);

            System.out.println("Tamaño: " + tamaño);
            System.out.printf("Aleatorio: %.3f ms%n", tAleatorio);
            System.out.printf("Ordenado:  %.3f ms%n", tOrdenado);
            System.out.printf("Invertido: %.3f ms%n", tInvertido);
            System.out.println("----------------------------------");
        }
    }
}
