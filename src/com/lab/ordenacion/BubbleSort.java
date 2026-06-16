package com.lab.ordenacion;

// Bubble Sort - Complejidad: O(n²). No usa recursión (h = 0).
public class BubbleSort {

  public long ordenar(int[] arr) {
    long inicio = System.nanoTime();

    int n = arr.length;
    for (int i = 0; i < n - 1; i++) {
      boolean cambio = false;
      for (int j = 0; j < n - 1 - i; j++) {
        if (arr[j] > arr[j + 1]) {
          int temp = arr[j];
          arr[j] = arr[j + 1];
          arr[j + 1] = temp;
          cambio = true;
        }
      }
      if (!cambio) break;
    }

    long fin = System.nanoTime();
    return fin - inicio;
  }
}
