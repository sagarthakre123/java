package com.epam.jmp.task5.search;

import java.util.Objects;

public final class RecursiveBinarySearch implements BinarySearcher {
    @Override
    public int search(int[] sortedValues, int target) {
        Objects.requireNonNull(sortedValues, "sortedValues");
        return search(sortedValues, target, 0, sortedValues.length - 1);
    }

    private int search(int[] values, int target, int low, int high) {
        if (low > high) {
            return -1;
        }
        int middle = low + (high - low) / 2;
        if (values[middle] == target) {
            return middle;
        }
        if (values[middle] < target) {
            return search(values, target, middle + 1, high);
        }
        return search(values, target, low, middle - 1);
    }
}
