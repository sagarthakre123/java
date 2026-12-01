package com.epam.jmp.streams;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StreamTasksTest {
    @Test
    void implementsFunctionalInterfaces() {
        Predicate<String> predicate = StreamTasks.longerThanFourCharacters();
        assertTrue(predicate.test("abcde"));
        assertFalse(predicate.test("abcd"));
        assertFalse(predicate.test(""));

        Function<String, String> function = StreamTasks.wrapInParentheses();
        assertEquals("(abc)", function.apply("abc"));
        assertEquals("()", function.apply(""));

        StringBuilder builder = new StringBuilder("xyz");
        Consumer<StringBuilder> consumer = StreamTasks.appendAbc();
        consumer.accept(builder);
        assertEquals("xyzabc", builder.toString());

        Supplier<StringBuilder> supplier = StreamTasks.newAbcBuilder();
        assertEquals("abc", supplier.get().toString());
        assertNotSame(supplier.get(), supplier.get());
    }

    @Test
    void generatesPropsWithIncrementingValuesAndFlattensIds() {
        List<Prop> generated = StreamTasks.generate(3).toList();
        assertEquals(List.of(0, 1, 2), generated.stream().map(Prop::value).toList());
        assertEquals(3, generated.stream().map(Prop::id).distinct().count());
        assertEquals(0, StreamTasks.generate(0).count());

        List<List<Prop>> nested = List.of(generated.subList(0, 1), generated.subList(1, 3));
        assertEquals(generated.stream().map(Prop::id).toList(), StreamTasks.toIds(nested).toList());
    }

    @Test
    void performsStreamShorteningAndMapping() {
        assertEquals(List.of('h', 'e', 'l', 'l', 'o'),
                StreamTasks.firstWord("  hello world".chars()
                        .mapToObj(character -> (char) character)).toList());

        UUID id = UUID.randomUUID();
        Prop prop = new Prop(id, null, 12);
        assertEquals(List.of(id.toString(), "12"),
                StreamTasks.nonNullProperties(Stream.of(prop)).toList());
    }

    @Test
    void filtersSortsAndAggregatesProps() {
        UUID duplicateId = UUID.randomUUID();
        Prop first = new Prop(duplicateId, "zeta", 2);
        Prop duplicate = new Prop(duplicateId, "alpha", 1);
        Prop last = new Prop(UUID.randomUUID(), null, 1);
        List<Prop> props = List.of(first, duplicate, last);

        assertEquals(List.of(last, duplicate, first),
                StreamTasks.sortByValueThenName(props.stream()));
        assertEquals(List.of(first, duplicate),
                StreamTasks.withNonNullNames(props.stream()));
        assertEquals(List.of(first, last), StreamTasks.withoutDuplicateIds(props.stream()).toList());
        assertEquals("zeta", StreamTasks.nameWithHighestValue(props.stream()).orElseThrow());
        UUID conflictingId = UUID.randomUUID();
        assertEquals(Map.of("zeta", Set.of(duplicateId, conflictingId)), StreamTasks.nameConflicts(
                Stream.of(first, new Prop(conflictingId, "zeta", 3))));
        Map<String, Integer> expectedSums = new LinkedHashMap<>();
        expectedSums.put("zeta", 2);
        expectedSums.put("alpha", 1);
        expectedSums.put(null, 1);
        assertEquals(expectedSums, StreamTasks.sumValuesByName(props.stream()));
        assertEquals(new StreamTasks.ValueExtremes(
                        java.util.Optional.of("zeta"), java.util.Optional.of("alpha")),
                StreamTasks.namesWithHighestAndLowestValues(props.stream()));
    }

    @Test
    void foldsFunctionsAndCombinesPartitionCollectors() {
        Function<String, String> folded = StreamTasks.fold(Stream.of(
                String::trim,
                value -> value.replace('b', 'c')));
        assertEquals("cat", folded.apply("  bat"));
        assertEquals("value", StreamTasks.<String>fold(Stream.empty()).apply("value"));

        assertEquals(new StreamTasks.OddEvenSums(3, 2),
                StreamTasks.sumOddAndEven(Stream.of(1, 2, 3, -1)));
        assertEquals(new StreamTasks.SumAndNullCount(3, 2),
                StreamTasks.sumAndNullCount(Stream.of(1, null, 2, null)));
    }
}
