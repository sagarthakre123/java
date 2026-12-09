package com.epam.jmp.task6.filemove;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.Random;

public final class FastFileMoverBenchmark {
    private static final long[] SIZES = {1_024L, 100 * 1_024L, 10 * 1_024 * 1_024L,
        1_024L * 1_024 * 1_024};

    private FastFileMoverBenchmark() {
    }

    public static void main(String[] args) throws IOException {
        int iterations = args.length > 1 ? Integer.parseInt(args[1]) : 1_000;
        int largeFileIterations = args.length > 2 ? Integer.parseInt(args[2]) : iterations;
        if (iterations < 1 || largeFileIterations < 1) {
            throw new IllegalArgumentException("Iteration count must be positive.");
        }
        Path report = args.length > 0 ? Path.of(args[0])
                : Path.of("benchmark-results", "fast-file-mover-results.csv");
        Path reportDirectory = report.toAbsolutePath().getParent();
        if (reportDirectory != null) {
            Files.createDirectories(reportDirectory);
        }
        Path directory = Files.createTempDirectory("fast-file-mover-benchmark-");
        try {
            run(directory, report, iterations, largeFileIterations);
        } finally {
            try (var files = Files.list(directory)) {
                for (Path file : files.toList()) {
                    Files.deleteIfExists(file);
                }
            }
            Files.deleteIfExists(directory);
        }
        System.out.println("Benchmark results written to " + report.toAbsolutePath());
    }

    private static void run(Path directory, Path report, int iterations, int largeFileIterations)
            throws IOException {
        try (var output = Files.newBufferedWriter(report)) {
            output.write("size_bytes,strategy,iterations,average_milliseconds");
            output.newLine();
            for (long size : SIZES) {
                int sizeIterations = size == SIZES[SIZES.length - 1] ? largeFileIterations : iterations;
                Path source = directory.resolve("source-" + size + ".bin");
                Path destination = directory.resolve("destination-" + size + ".bin");
                createReferenceFile(source, size);
                for (FastFileMover.Strategy strategy : FastFileMover.Strategy.values()) {
                    long elapsed = 0;
                    for (int iteration = 0; iteration < sizeIterations; iteration++) {
                        long start = System.nanoTime();
                        FastFileMover.copy(strategy, source, destination);
                        elapsed += System.nanoTime() - start;
                    }
                    double averageMilliseconds = elapsed / (double) sizeIterations / 1_000_000;
                    output.write(String.format(Locale.ROOT, "%d,%s,%d,%.3f",
                            size, strategy, sizeIterations, averageMilliseconds));
                    output.newLine();
                    output.flush();
                    Files.deleteIfExists(destination);
                }
                Files.deleteIfExists(source);
            }
        }
    }

    private static void createReferenceFile(Path path, long size) throws IOException {
        try (FileChannel file = FileChannel.open(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            byte[] pattern = new byte[64 * 1024];
            new Random(size).nextBytes(pattern);
            long written = 0;
            while (written < size) {
                int length = (int) Math.min(pattern.length, size - written);
                ByteBuffer buffer = ByteBuffer.wrap(pattern, 0, length);
                while (buffer.hasRemaining()) {
                    file.write(buffer);
                }
                written += length;
            }
        }
    }
}
