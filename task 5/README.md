# Task 5 — Effective Java practical

Java 17 project covering concurrent caches, sorting/searching algorithms, and
binary-tree traversals.

## Build and verification

```shell
mvn clean verify
```

Checkstyle and JUnit tests run during the Maven lifecycle. The cache maximum is
100,000 entries and the production expiration-after-access duration is five seconds.

## Cache designs

`SimpleLfuCacheService` is a lock-protected LFU cache. A `TreeMap` of frequency
buckets and insertion-ordered key sets selects the least-frequently-used entry;
ties evict the least-recently-accessed key. Access updates its idle-expiration
timestamp. A daemon cleanup task removes idle entries and reports each removal
through the listener. Capacity and expiration removals are counted as evictions.

`GuavaLruCacheService` uses Guava's thread-safe cache with maximum size,
expiration after access, removal notifications, and recorded hit/miss/eviction
statistics. Both implementations measure average time spent in `put` calls.

## Algorithms and design

Merge sort is stable, takes O(N log N) time, and uses O(N) auxiliary memory.
Insertion sort is in-place with O(1) auxiliary memory, O(N) best-case time, and
O(N^2) worst-case time. The parameterized tests exercise both implementations
against the same inputs.

Iterative and recursive binary search both take O(log N) time and O(1) versus
O(log N) call-stack space. Their input must already be sorted. `PreparedIntSearch`
applies an `IntSorter` strategy exactly once to a defensive copy, then delegates
queries to an iterative or recursive `BinarySearcher`; this keeps repeated
searches at O(log N) instead of sorting for each query.

`BinaryTree` provides pre-order, in-order, and post-order traversals. The JDK
does not expose a general-purpose binary-tree collection; `TreeMap` and
`TreeSet` use red-black trees, while `HashMap` can treeify heavily-colliding
buckets.

## Benchmarks

JMH benchmarks compare merge sort with insertion sort and recursive with
iterative binary search. A short smoke run on JDK 25.0.4.1 (one fork, one
100 ms warmup, one 100 ms measurement) produced these indicative average times:

| Algorithm | 64 values | 512 values | 4,096 values |
|---|---:|---:|---:|
| Insertion sort | 0.840 us/op | 26.625 us/op | 1,805.868 us/op |
| Merge sort | 3.766 us/op | 26.207 us/op | 455.804 us/op |
| Iterative binary search | 0.026 us/op | 0.027 us/op | 0.031 us/op |
| Recursive binary search | 0.016 us/op | 0.023 us/op | 0.035 us/op |

These are smoke-test measurements, not statistically reliable performance
claims. In this run insertion sort was faster for 64 random values, while merge
sort was about 4 times faster at 4,096 values. Recursive search measured lower
than iterative search in this short run, but the differences are too small and
noisy to establish a generally faster method. Use longer warmup, multiple
measurement iterations, and multiple forks before drawing conclusions.

Sorting benchmarks include cloning the same random input on every operation so
each measured sort receives unsorted data. Search benchmarks use a pre-sorted
array and measure only the search call. Run a short benchmark with:

```shell
mvn -Pbenchmarks -DskipTests package
java -jar target/benchmarks.jar -wi 1 -i 1 -f 1 -w 200ms -r 200ms
```

For publishable measurements, use multiple forks and warmup/measurement
iterations on an otherwise idle machine. Expected behavior: insertion sort is
competitive on small or nearly sorted arrays; merge sort scales better as
random input grows. Binary-search throughput is generally close, with iterative
search avoiding recursive call overhead and stack usage.
