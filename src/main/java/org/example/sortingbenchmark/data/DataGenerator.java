package org.example.sortingbenchmark.data;

import java.util.Arrays;
import java.util.Random;

public class DataGenerator {
    private static final Random random = new Random();

    public static int[] generateArray(DataType type, int size) {
        return switch (type) {
            case RANDOM -> generateRandomArray(size);
            case SORTED -> generateSortedArray(size);
            case REVERSED -> generateReversedArray(size);
            case NEARLY_SORTED -> generateNearlySortedArray(size);
            case FEW_UNIQUE -> generateFewUniqueArray(size);
        };
    }

    private static int[] generateRandomArray(int size) {
        int[] array = new int[size];
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(size * 2);
        }
        return array;
    }

    private static int[] generateSortedArray(int size) {
        int[] array = generateRandomArray(size);
        Arrays.sort(array);
        return array;
    }

    private static int[] generateReversedArray(int size) {
        int[] array = generateSortedArray(size);
        for (int i = 0; i < size / 2; i++) {
            int temp = array[i];
            array[i] = array[size - 1 - i];
            array[size - 1 - i] = temp;
        }
        return array;
    }

    private static int[] generateNearlySortedArray(int size) {
        int[] array = generateSortedArray(size);
        // Swap ~1% of elements
        int swaps = Math.max(1, size / 100);
        for (int i = 0; i < swaps; i++) {
            int idx1 = random.nextInt(size);
            int idx2 = random.nextInt(size);
            int temp = array[idx1];
            array[idx1] = array[idx2];
            array[idx2] = temp;
        }
        return array;
    }

    private static int[] generateFewUniqueArray(int size) {
        int[] array = new int[size];
        int uniqueValues = Math.max(2, size / 100); // 1% unique values
        for (int i = 0; i < size; i++) {
            array[i] = random.nextInt(uniqueValues);
        }
        return array;
    }
}