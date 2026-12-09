package com.epam.jmp.task5.search;

import java.util.Objects;

public final class IterativeBinarySearch implements BinarySearcher {
    @Override
    public int search(int[] sortedValues, int target) {
        Objects.requireNonNull(sortedValues, "sortedValues");
        int low = 0;
        int high = sortedValues.length - 1;
        while (low <= high) {
            int middle = low + (high - low) / 2;
            if (sortedValues[middle] == target) {
                return middle;
            }
            if (sortedValues[middle] < target) {
                low = middle + 1;
            } else {
                high = middle - 1;
            }
        }
        return -1;
    }
}
