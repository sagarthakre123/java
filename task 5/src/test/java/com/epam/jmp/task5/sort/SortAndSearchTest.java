package com.epam.jmp.task5.sort;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.epam.jmp.task5.search.BinarySearcher;
import com.epam.jmp.task5.search.IterativeBinarySearch;
import com.epam.jmp.task5.search.PreparedIntSearch;
import com.epam.jmp.task5.search.RecursiveBinarySearch;
import java.util.Arrays;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

class SortAndSearchTest {
    @ParameterizedTest(name = "{0} sorts varied arrays")
    @MethodSource("sorters")
    void sortsEmptySingletonDuplicatesAndExtremes(String name, IntSorter sorter) {
        int[][] cases = {
            {},
            {4},
            {3, -1, 3, 0, Integer.MAX_VALUE, Integer.MIN_VALUE},
            {5, 4, 3, 2, 1},
            {-3, -2, -1, 0, 1}
        };
        for (int[] values : cases) {
            int[] expected = values.clone();
            Arrays.sort(expected);
            sorter.sort(values);
            assertArrayEquals(expected, values, name);
        }
    }

    @ParameterizedTest(name = "{0} + {1} searches sorted values")
    @MethodSource("sorterSearcherPairs")
    void preparedSearchSortsOnceAndFindsPresentAndMissingValues(
            String name, IntSorter sorter, BinarySearcher searcher) {
        int[] input = {9, -4, 2, 2, 15, 0};
        PreparedIntSearch prepared = new PreparedIntSearch(input, sorter, searcher);

        assertArrayEquals(new int[] {-4, 0, 2, 2, 9, 15}, prepared.sortedValues(), name);
        int found = prepared.search(2);
        assertTrue(found >= 0);
        assertEquals(2, prepared.sortedValues()[found]);
        assertEquals(-1, prepared.search(100));
        assertArrayEquals(new int[] {9, -4, 2, 2, 15, 0}, input, "input is not mutated");
    }

    @Test
    void binarySearchHandlesEmptyAndSingletonArrays() {
        assertEquals(-1, new IterativeBinarySearch().search(new int[0], 1));
        assertEquals(-1, new RecursiveBinarySearch().search(new int[0], 1));
        assertEquals(0, new IterativeBinarySearch().search(new int[] {7}, 7));
        assertEquals(0, new RecursiveBinarySearch().search(new int[] {7}, 7));
    }

    private static Stream<Arguments> sorters() {
        return Stream.of(
                Arguments.of("merge sort", new MergeSort()),
                Arguments.of("insertion sort", new InsertionSort()));
    }

    private static Stream<Arguments> sorterSearcherPairs() {
        return Stream.of(
                Arguments.of("merge sort", new MergeSort(), new IterativeBinarySearch()),
                Arguments.of("merge sort", new MergeSort(), new RecursiveBinarySearch()),
                Arguments.of("insertion sort", new InsertionSort(), new IterativeBinarySearch()),
                Arguments.of("insertion sort", new InsertionSort(), new RecursiveBinarySearch()));
    }
}
