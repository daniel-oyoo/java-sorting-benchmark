package org.example.sortingbenchmark.algorithms;

public class InsertionSort implements SortAlgorithm {
    @Override
    public void sort(int[] array) {
        for (int i = 1; i < array.length; i++) {
            int key = array[i];
            int j = i - 1;

            while (j >= 0 && array[j] > key) {
                array[j + 1] = array[j];
                j--;
            }
            array[j + 1] = key;
        }
    }

    @Override
    public String getName() { return "Insertion Sort"; }

    @Override
    public String getTimeComplexity() { return "O(n²)"; }

    @Override
    public String getSpaceComplexity() { return "O(1)"; }
}