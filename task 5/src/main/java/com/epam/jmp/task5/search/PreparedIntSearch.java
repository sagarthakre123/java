package com.epam.jmp.task5.search;

import com.epam.jmp.task5.sort.IntSorter;
import java.util.Objects;

public final class PreparedIntSearch {
    private final int[] sortedValues;
    private final BinarySearcher searcher;

    public PreparedIntSearch(int[] values, IntSorter sorter, BinarySearcher searcher) {
        Objects.requireNonNull(values, "values");
        this.searcher = Objects.requireNonNull(searcher, "searcher");
        sortedValues = values.clone();
        Objects.requireNonNull(sorter, "sorter").sort(sortedValues);
    }

    public int search(int target) {
        return searcher.search(sortedValues, target);
    }

    public int[] sortedValues() {
        return sortedValues.clone();
    }
}
