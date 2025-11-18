package org.example.sortingbenchmark.algorithms;

public class SelectionSort implements SortAlgorithm {
    @Override
    public void sort(int[] array) {
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            int minIdx = i;
            for (int j = i + 1; j < n; j++) {
                if (array[j] < array[minIdx]) {
                    minIdx = j;
                }
            }
            int temp = array[minIdx];
            array[minIdx] = array[i];
            array[i] = temp;
        }
    }

    @Override
    public String getName() { return "Selection Sort"; }

    @Override
    public String getTimeComplexity() { return "O(n²)"; }

    @Override
    public String getSpaceComplexity() { return "O(1)"; }
}