package com.epam.jmp.task5.sort;

import java.util.Objects;

public final class MergeSort implements IntSorter {
    @Override
    public void sort(int[] values) {
        Objects.requireNonNull(values, "values");
        if (values.length < 2) {
            return;
        }
        int[] scratch = new int[values.length];
        sort(values, scratch, 0, values.length);
    }

    private void sort(int[] values, int[] scratch, int start, int end) {
        if (end - start < 2) {
            return;
        }
        int middle = start + (end - start) / 2;
        sort(values, scratch, start, middle);
        sort(values, scratch, middle, end);
        merge(values, scratch, start, middle, end);
    }

    private void merge(int[] values, int[] scratch, int start, int middle, int end) {
        int left = start;
        int right = middle;
        int destination = start;
        while (left < middle && right < end) {
            scratch[destination++] = values[left] <= values[right] ? values[left++] : values[right++];
        }
        while (left < middle) {
            scratch[destination++] = values[left++];
        }
        while (right < end) {
            scratch[destination++] = values[right++];
        }
        System.arraycopy(scratch, start, values, start, end - start);
    }
}
