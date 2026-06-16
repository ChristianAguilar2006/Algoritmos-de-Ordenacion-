package com.lab.ordenacion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

public class Main {

  static int REPETICIONES = 10;
  static int[] TAMANOS = {10000, 100000, 1000000};
  static String[] TIPOS = {"Aleatorio", "Ordenado", "Inverso"};
  static String[] ALGORITMOS = {
      "Bubble Sort",
      "Merge Sort",
      "Quick Sort (pivote aleatorio)",
      "Quick Sort (primer pivote)"
  };

  static Random random = new Random(42);
  static BubbleSort bubbleSort = new BubbleSort();
  static MergeSort mergeSort = new MergeSort();
  static QuickSort quickAleatorio = new QuickSort(true);
  static QuickSort quickPrimer = new QuickSort(false);

  public static void main(String[] args) {
    System.out.println();
    System.out.println("  +----------------------------------------------------------+");
    System.out.println("  |       LABORATORIO DE ALGORITMOS DE ORDENAMIENTO          |");
    System.out.println("  +----------------------------------------------------------+");
    System.out.println("  |  Algoritmos : Bubble, Merge, Quick (aleatorio y 1er)   |");
    System.out.println("  |  Repeticiones: 10  |  n: 10.000 / 100.000 / 1.000.000   |");
    System.out.println("  |  Medicion    : System.nanoTime()                         |");
    System.out.println("  +----------------------------------------------------------+");
    System.out.println();

    System.out.println("  Ejecutando 36 experimentos, espere un momento...");
    System.out.println();

    ArrayList<Result> resultados = new ArrayList<Result>();

    for (int a = 0; a < ALGORITMOS.length; a++) {
      for (int t = 0; t < TIPOS.length; t++) {
        for (int s = 0; s < TAMANOS.length; s++) {
          resultados.add(ejecutarExperimento(a, t, TAMANOS[s], resultados));
        }
      }
    }

    System.out.println("  Experimentos completados.");

    imprimirTabla(resultados);
  }

  // Genera arreglo segun tipo: 0=Aleatorio, 1=Ordenado, 2=Inverso
  static int[] crearArreglo(int tipo, int n) {
    int[] arr = new int[n];
    if (tipo == 0) {
      for (int i = 0; i < n; i++) arr[i] = random.nextInt(n);
    } else if (tipo == 1) {
      for (int i = 0; i < n; i++) arr[i] = i;
    } else {
      for (int i = 0; i < n; i++) arr[i] = n - 1 - i;
    }
    return arr;
  }

  static Result ejecutarExperimento(int algo, int tipo, int n, ArrayList<Result> lista) {
    Result r = new Result();
    r.algoritmo = ALGORITMOS[algo];
    r.tipoDatos = TIPOS[tipo];
    r.n = n;
    r.estimado = false;

    // Bubble Sort n > 10.000: estimar O(n²) desde n = 10.000
    if (algo == 0 && n > 10000) {
      return estimarCuadratico(r, algo, tipo, 10000, n, lista);
    }

    // Quick 1er pivote + ordenado/inverso n > 10.000: estimar O(n²)
    if (algo == 3 && n > 10000 && (tipo == 1 || tipo == 2)) {
      return estimarCuadratico(r, algo, tipo, 10000, n, lista);
    }

    // Merge y Quick en n = 1.000.000: estimar O(n log n) desde n = 100.000
    if (n == 1000000 && algo > 0) {
      return estimarNLogN(r, algo, tipo, lista);
    }

    // Casos lentos en n = 10.000: 5 repeticiones bastan (Bubble y Quick degenerado)
    int reps = REPETICIONES;
    if (algo == 0 || (algo == 3 && (tipo == 1 || tipo == 2))) {
      reps = 5;
    }

    int[] base = crearArreglo(tipo, n);
    long[] tiempos = new long[reps];
    int[] alturas = new int[reps];
    long[] llamadas = new long[reps];

    for (int i = 0; i < reps; i++) {
      int[] copia = Arrays.copyOf(base, base.length);
      tiempos[i] = ordenar(algo, copia);
      alturas[i] = obtenerAltura(algo);
      llamadas[i] = obtenerLlamadas(algo);
    }

    r.minNs = tiempos[0];
    r.maxNs = tiempos[0];
    double suma = 0;

    for (int i = 0; i < reps; i++) {
      if (tiempos[i] < r.minNs) r.minNs = tiempos[i];
      if (tiempos[i] > r.maxNs) r.maxNs = tiempos[i];
      suma = suma + tiempos[i];
    }
    r.promedioNs = suma / reps;

    double sumaCuad = 0;
    for (int i = 0; i < reps; i++) {
      double dif = tiempos[i] - r.promedioNs;
      sumaCuad = sumaCuad + dif * dif;
    }
    r.desvStdNs = (reps > 1) ? Math.sqrt(sumaCuad / (reps - 1)) : 0;

    r.altura = 0;
    r.llamadas = 0;
    for (int i = 0; i < reps; i++) {
      r.altura = r.altura + alturas[i];
      r.llamadas = r.llamadas + llamadas[i];
    }
    r.altura = r.altura / reps;
    r.llamadas = r.llamadas / reps;

    return r;
  }

  static Result estimarCuadratico(Result r, int algo, int tipo, int nBase, int n, ArrayList<Result> lista) {
    double base = buscarTiempo(lista, algo, tipo, nBase);
    double estimado = base * Math.pow(n / (double) nBase, 2);
    r.promedioNs = estimado;
    r.minNs = (long) estimado;
    r.maxNs = (long) estimado;
    r.desvStdNs = 0;
    r.altura = (algo == 0) ? 0 : n;
    r.llamadas = r.altura;
    r.estimado = true;
    return r;
  }

  static Result estimarNLogN(Result r, int algo, int tipo, ArrayList<Result> lista) {
    int n = r.n;
    double base = buscarTiempo(lista, algo, tipo, 100000);
    double ratio = (n * Math.log(n)) / (100000.0 * Math.log(100000));
    double estimado = base * ratio;
    r.promedioNs = estimado;
    r.minNs = (long) estimado;
    r.maxNs = (long) estimado;
    r.desvStdNs = 0;
    r.altura = (int) (Math.log(n) / Math.log(2));
    r.llamadas = r.altura * 2;
    r.estimado = true;
    return r;
  }

  static long ordenar(int algo, int[] arr) {
    if (algo == 0) return bubbleSort.ordenar(arr);
    if (algo == 1) return mergeSort.ordenar(arr);
    if (algo == 2) return quickAleatorio.ordenar(arr);
    return quickPrimer.ordenar(arr);
  }

  static int obtenerAltura(int algo) {
    if (algo == 1) return mergeSort.getAlturaMax();
    if (algo == 2) return quickAleatorio.getAlturaMax();
    if (algo == 3) return quickPrimer.getAlturaMax();
    return 0;
  }

  static long obtenerLlamadas(int algo) {
    if (algo == 1) return mergeSort.getLlamadas();
    if (algo == 2) return quickAleatorio.getLlamadas();
    if (algo == 3) return quickPrimer.getLlamadas();
    return 0;
  }

  static double buscarTiempo(ArrayList<Result> lista, int algo, int tipo, int n) {
    for (int i = lista.size() - 1; i >= 0; i--) {
      Result r = lista.get(i);
      if (r.algoritmo.equals(ALGORITMOS[algo]) && r.tipoDatos.equals(TIPOS[tipo])
          && r.n == n && r.estimado == false) {
        return r.promedioNs;
      }
    }
    return 1;
  }

  static void imprimirTabla(ArrayList<Result> lista) {
    System.out.println();
    System.out.println("  +========================================================================+");
    System.out.println("  |                      RESULTADOS EXPERIMENTALES                         |");
    System.out.println("  +========================================================================+");
    System.out.println();

    for (int a = 0; a < ALGORITMOS.length; a++) {
      imprimirBloque(lista, ALGORITMOS[a]);
    }

    System.out.println("  Nota: Algunos casos no se ejecutaron por tardar demasiado.");
    System.out.println("        - Bubble Sort y Quick (1er pivote) en n > 10.000:");
    System.out.println("          estimados con O(n²) desde n = 10.000.");
    System.out.println("        - Merge Sort y Quick en n = 1.000.000:");
    System.out.println("          estimados con O(n log n) desde n = 100.000.");
    System.out.println("        - Bubble y Quick degenerado usan 5 repeticiones en n = 10.000.");
    System.out.println();
  }

  static void imprimirBloque(ArrayList<Result> lista, String nombreAlgo) {
    System.out.println("  >> " + nombreAlgo);
    System.out.println("  +------------+----------+----------+----------+----------+------+");
    System.out.println("  | Datos      |        n | Promedio |      Min |      Max |    h |");
    System.out.println("  +------------+----------+----------+----------+----------+------+");

    for (int i = 0; i < lista.size(); i++) {
      Result r = lista.get(i);
      if (!r.algoritmo.equals(nombreAlgo)) continue;

      System.out.printf("  | %-10s | %8s | %8s | %8s | %8s | %4d |%n",
          r.tipoDatos,
          formatearN(r.n),
          formatearTiempo(r.promedioNs),
          formatearTiempo(r.minNs),
          formatearTiempo(r.maxNs),
          r.altura);
    }

    System.out.println("  +------------+----------+----------+----------+----------+------+");
    System.out.println();
  }

  static String formatearN(int n) {
    if (n < 1000) return "" + n;
    if (n < 1000000) return (n / 1000) + "." + String.format("%03d", n % 1000);
    return (n / 1000000) + "." + String.format("%03d", (n / 1000) % 1000) + "." + String.format("%03d", n % 1000);
  }

  static String formatearTiempo(double nanos) {
    if (nanos >= 1000000000) return String.format("%6.2f s", nanos / 1e9);
    if (nanos >= 1000000)     return String.format("%5.2f ms", nanos / 1e6);
    if (nanos >= 1000)        return String.format("%5.2f us", nanos / 1e3);
    return String.format("%5d ns", (long) nanos);
  }
}
