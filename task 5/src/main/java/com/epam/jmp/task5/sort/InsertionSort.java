package com.epam.jmp.task5.sort;

import java.util.Objects;

public final class InsertionSort implements IntSorter {
    @Override
    public void sort(int[] values) {
        Objects.requireNonNull(values, "values");
        for (int index = 1; index < values.length; index++) {
            int current = values[index];
            int insertionPoint = index;
            while (insertionPoint > 0 && values[insertionPoint - 1] > current) {
                values[insertionPoint] = values[insertionPoint - 1];
                insertionPoint--;
            }
            values[insertionPoint] = current;
        }
    }
}
