package com.epam.jmp.task5.benchmark;

import com.epam.jmp.task5.search.IterativeBinarySearch;
import com.epam.jmp.task5.search.RecursiveBinarySearch;
import com.epam.jmp.task5.sort.InsertionSort;
import com.epam.jmp.task5.sort.MergeSort;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;

@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Threads(1)
public class AlgorithmBenchmarks {
    @Benchmark
    public int[] mergeSort(SortState state) {
        int[] working = state.source.clone();
        state.mergeSort.sort(working);
        return working;
    }

    @Benchmark
    public int[] insertionSort(SortState state) {
        int[] working = state.source.clone();
        state.insertionSort.sort(working);
        return working;
    }

    @Benchmark
    public int iterativeBinarySearch(SearchState state) {
        return state.iterativeSearch.search(state.sorted, state.target);
    }

    @Benchmark
    public int recursiveBinarySearch(SearchState state) {
        return state.recursiveSearch.search(state.sorted, state.target);
    }

    @State(Scope.Thread)
    public static class SortState {
        @Param({"64", "512", "4096"})
        public int size;

        private final MergeSort mergeSort = new MergeSort();
        private final InsertionSort insertionSort = new InsertionSort();
        private int[] source;

        @Setup
        public void prepare() {
            Random random = new Random(17);
            source = new int[size];
            for (int index = 0; index < size; index++) {
                source[index] = random.nextInt();
            }
        }
    }

    @State(Scope.Thread)
    public static class SearchState {
        @Param({"64", "512", "4096"})
        public int size;

        private final IterativeBinarySearch iterativeSearch = new IterativeBinarySearch();
        private final RecursiveBinarySearch recursiveSearch = new RecursiveBinarySearch();
        private int[] sorted;
        private int target;

        @Setup
        public void prepare() {
            Random random = new Random(17);
            sorted = new int[size];
            for (int index = 0; index < size; index++) {
                sorted[index] = random.nextInt();
            }
            java.util.Arrays.sort(sorted);
            target = sorted[size / 2];
        }
    }
}
