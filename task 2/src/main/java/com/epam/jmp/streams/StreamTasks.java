package com.epam.jmp.streams;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public final class StreamTasks {
    private StreamTasks() {
    }

    public static Predicate<String> longerThanFourCharacters() {
        return value -> value.length() > 4;
    }

    public static Function<String, String> wrapInParentheses() {
        return value -> "(" + value + ")";
    }

    public static Consumer<StringBuilder> appendAbc() {
        return builder -> builder.append("abc");
    }

    public static Supplier<StringBuilder> newAbcBuilder() {
        return () -> new StringBuilder("abc");
    }

    public static Stream<Prop> generate(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("Number of items must not be negative");
        }
        return IntStream.range(0, n)
                .mapToObj(value -> new Prop(UUID.randomUUID(), "prop-" + value, value));
    }

    public static Stream<UUID> toIds(List<List<Prop>> props) {
        return props.stream()
                .flatMap(List::stream)
                .map(Prop::id);
    }

    public static long countEven(Stream<Integer> numbers) {
        return numbers.filter(Objects::nonNull)
                .filter(number -> number % 2 == 0)
                .count();
    }

    public static Stream<Character> firstWord(Stream<Character> characters) {
        return characters.dropWhile(Character::isWhitespace)
                .takeWhile(character -> !Character.isWhitespace(character));
    }

    public static Stream<String> nonNullProperties(Stream<Prop> props) {
        return props.flatMap(prop -> Stream.<Object>of(prop.id(), prop.name(), prop.value())
                .filter(Objects::nonNull)
                .map(Object::toString));
    }

    public static List<Prop> sortByValueThenName(Stream<Prop> props) {
        return props.sorted(Comparator.comparingInt(Prop::value)
                .thenComparing(Prop::name, Comparator.nullsFirst(String::compareTo)))
                .toList();
    }

    public static List<Prop> withNonNullNames(Stream<Prop> props) {
        return props.filter(prop -> prop.name() != null).toList();
    }

    public static Stream<Prop> withoutDuplicateIds(Stream<Prop> props) {
        Set<UUID> ids = new HashSet<>();
        return props.sequential().filter(prop -> ids.add(prop.id()));
    }

    public static Optional<String> nameWithHighestValue(Stream<Prop> props) {
        return props.max((left, right) -> Integer.compare(left.value(), right.value()))
                .map(Prop::name);
    }

    public static Map<String, Set<UUID>> nameConflicts(Stream<Prop> props) {
        Map<String, Set<UUID>> idsByName = new LinkedHashMap<>();
        props.sequential()
                .filter(prop -> prop.name() != null)
                .forEachOrdered(prop -> idsByName
                        .computeIfAbsent(prop.name(), ignored -> new LinkedHashSet<>())
                        .add(prop.id()));

        Map<String, Set<UUID>> conflicts = new LinkedHashMap<>();
        idsByName.forEach((name, ids) -> {
            if (ids.size() > 1) {
                conflicts.put(name, Set.copyOf(ids));
            }
        });
        return conflicts;
    }

    public static Map<String, Integer> sumValuesByName(Stream<Prop> props) {
        Map<String, Integer> sums = new LinkedHashMap<>();
        props.sequential()
                .forEachOrdered(prop -> sums.merge(prop.name(), prop.value(), Integer::sum));
        return sums;
    }

    public static OddEvenSums sumOddAndEven(Stream<Integer> numbers) {
        Map<Boolean, Long> sums = numbers.filter(Objects::nonNull)
                .collect(Collectors.partitioningBy(
                        number -> number % 2 == 0,
                        Collectors.summingLong(Integer::longValue)));
        return new OddEvenSums(sums.get(false), sums.get(true));
    }

    public static ValueExtremes namesWithHighestAndLowestValues(Stream<Prop> props) {
        List<Prop> values = props.toList();
        Optional<String> highest = values.stream()
                .max((left, right) -> Integer.compare(left.value(), right.value()))
                .map(Prop::name);
        Optional<String> lowest = values.stream()
                .min((left, right) -> Integer.compare(left.value(), right.value()))
                .map(Prop::name);
        return new ValueExtremes(highest, lowest);
    }

    public static <T> Function<T, T> fold(Stream<Function<T, T>> functions) {
        return functions.reduce(Function.identity(), Function::andThen);
    }

    public static <T, RT, AT, RF, AF, R> Collector<T, ?, R> partitioningCollector(
            Predicate<? super T> predicate,
            Collector<? super T, AT, RT> collTrue,
            Collector<? super T, AF, RF> collFalse,
            BiFunction<RT, RF, R> constructor) {
        return Collector.of(
                () -> new PartitionState<>(collTrue.supplier().get(), collFalse.supplier().get()),
                (state, item) -> {
                    if (predicate.test(item)) {
                        collTrue.accumulator().accept(state.trueState, item);
                    } else {
                        collFalse.accumulator().accept(state.falseState, item);
                    }
                },
                (left, right) -> new PartitionState<>(
                        collTrue.combiner().apply(left.trueState, right.trueState),
                        collFalse.combiner().apply(left.falseState, right.falseState)),
                state -> constructor.apply(
                        collTrue.finisher().apply(state.trueState),
                        collFalse.finisher().apply(state.falseState)));
    }

    public static SumAndNullCount sumAndNullCount(Stream<Integer> numbers) {
        return numbers.collect(partitioningCollector(
                Objects::isNull,
                Collectors.counting(),
                Collectors.summingLong(Integer::longValue),
                (nullCount, sum) -> new SumAndNullCount(sum, nullCount)));
    }

    public record OddEvenSums(long oddSum, long evenSum) {
    }

    public record ValueExtremes(Optional<String> highest, Optional<String> lowest) {
    }

    public record SumAndNullCount(long sum, long nullCount) {
    }

    private static final class PartitionState<AT, AF> {
        private final AT trueState;
        private final AF falseState;

        private PartitionState(AT trueState, AF falseState) {
            this.trueState = trueState;
            this.falseState = falseState;
        }
    }
}
