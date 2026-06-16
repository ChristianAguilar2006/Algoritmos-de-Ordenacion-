package com.lab.ordenacion;

// Merge Sort - Complejidad: O(n log n). Altura recursiva h ≈ log₂(n).
public class MergeSort {

  private int alturaMax = 0;
  private int nivel = 0;
  private long llamadas = 0;

  public int getAlturaMax() { return alturaMax; }
  public long getLlamadas() { return llamadas; }

  public long ordenar(int[] arr) {
    alturaMax = 0;
    nivel = 0;
    llamadas = 0;

    long inicio = System.nanoTime();
    mergeSort(arr, 0, arr.length - 1);
    long fin = System.nanoTime();
    return fin - inicio;
  }

  private void mergeSort(int[] arr, int izq, int der) {
    nivel++;
    llamadas++;
    if (nivel > alturaMax) alturaMax = nivel; // alturaMaxima = max(alturaMaxima, nivelActual)

    if (izq < der) {
      int medio = (izq + der) / 2;
      mergeSort(arr, izq, medio);
      mergeSort(arr, medio + 1, der);
      fusionar(arr, izq, medio, der);
    }
    nivel--;
  }

  private void fusionar(int[] arr, int izq, int medio, int der) {
    int n1 = medio - izq + 1;
    int n2 = der - medio;
    int[] izquierda = new int[n1];
    int[] derecha = new int[n2];

    for (int i = 0; i < n1; i++) izquierda[i] = arr[izq + i];
    for (int j = 0; j < n2; j++) derecha[j] = arr[medio + 1 + j];

    int i = 0, j = 0, k = izq;
    while (i < n1 && j < n2) {
      if (izquierda[i] <= derecha[j]) {
        arr[k] = izquierda[i];
        i++;
      } else {
        arr[k] = derecha[j];
        j++;
      }
      k++;
    }
    while (i < n1) { arr[k] = izquierda[i]; i++; k++; }
    while (j < n2) { arr[k] = derecha[j]; j++; k++; }
  }
}
