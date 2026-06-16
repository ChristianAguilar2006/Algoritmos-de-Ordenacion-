package com.lab.ordenacion;

import java.util.Random;

// Quick Sort - Promedio: O(n log n). Peor caso: O(n²) cuando h ≈ n.
public class QuickSort {

  private boolean pivoteAleatorio;
  private Random random = new Random();

  private int alturaMax = 0;
  private int nivel = 0;
  private long llamadas = 0;

  public QuickSort(boolean pivoteAleatorio) {
    this.pivoteAleatorio = pivoteAleatorio;
  }

  public int getAlturaMax() { return alturaMax; }
  public long getLlamadas() { return llamadas; }

  public long ordenar(int[] arr) {
    alturaMax = 0;
    nivel = 0;
    llamadas = 0;

    long inicio = System.nanoTime();
    quickSort(arr, 0, arr.length - 1);
    long fin = System.nanoTime();
    return fin - inicio;
  }

  private void quickSort(int[] arr, int bajo, int alto) {
    nivel++;
    llamadas++;
    if (nivel > alturaMax) alturaMax = nivel;

    if (bajo < alto) {
      int p = particionar(arr, bajo, alto);
      quickSort(arr, bajo, p - 1);
      quickSort(arr, p + 1, alto);
    }
    nivel--;
  }

  private int particionar(int[] arr, int bajo, int alto) {
    int pivoteIndex = bajo;
    if (pivoteAleatorio) {
      pivoteIndex = bajo + random.nextInt(alto - bajo + 1);
    }

    int temp = arr[pivoteIndex];
    arr[pivoteIndex] = arr[alto];
    arr[alto] = temp;

    int pivote = arr[alto];
    int i = bajo - 1;

    for (int j = bajo; j < alto; j++) {
      if (arr[j] <= pivote) {
        i++;
        temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
      }
    }

    temp = arr[i + 1];
    arr[i + 1] = arr[alto];
    arr[alto] = temp;
    return i + 1;
  }
}
