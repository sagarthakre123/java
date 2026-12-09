package com.epam.jmp.task5.cache;

public record CacheStatistics(long putCount, double averagePutTimeNanos, long evictionCount) {
}
