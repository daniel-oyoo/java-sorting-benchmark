package org.example.sortingbenchmark.algorithms;

public class BubbleSort implements SortAlgorithm {
    @Override
    public void sort(int[] array) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - i - 1; j++) {
                if (array[j] > array[j + 1]) {
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) break;
        }
    }

    @Override
    public String getName() { return "Bubble Sort"; }

    @Override
    public String getTimeComplexity() { return "O(n²)"; }

    @Override
    public String getSpaceComplexity() { return "O(1)"; }
}