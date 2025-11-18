package org.example.sortingbenchmark.algorithms;

public interface SortAlgorithm {
    void sort(int[] array);
    String getName();
    String getTimeComplexity();
    String getSpaceComplexity();
}