package com.epam.jmp.task6.disk;

import java.io.IOException;
import java.math.BigInteger;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public final class DiskAnalyzer {
    private DiskAnalyzer() {
    }

    public static void main(String[] args) {
        int exitCode = run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    public static int run(String[] args) {
        if (args.length < 2 || args.length > 3) {
            System.err.println("Usage: DiskAnalyzer <directory> <function 1-4> [output-file]");
            return 2;
        }
        try {
            Path root = parseInputPath(args[0]);
            int function = Integer.parseInt(args[1]);
            Path output = args.length == 3 ? Path.of(args[2]) : Path.of("disk-analyzer-result.txt");
            String report = analyze(root, function);
            Files.writeString(output, report);
            System.out.println("Analysis written to " + output.toAbsolutePath());
            return 0;
        } catch (IllegalArgumentException | IOException exception) {
            System.err.println("Disk analysis failed: " + exception.getMessage());
            return 2;
        }
    }

    public static String analyze(Path root, int function) throws IOException {
        if (function < 1 || function > 4) {
            throw new IllegalArgumentException("Function number must be from 1 to 4.");
        }
        if (!Files.isDirectory(root)) {
            throw new IOException("Input path is not an accessible directory: " + root);
        }

        List<FileInfo> files = new ArrayList<>();
        Map<Character, Counts> alphabet = new TreeMap<>();
        List<String> warnings = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) {
                increment(directory, true);
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                if (attributes.isRegularFile()) {
                    files.add(new FileInfo(file, attributes.size()));
                    increment(file, false);
                }
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFileFailed(Path file, IOException exception) {
                warnings.add("Skipped " + file + ": " + exception.getMessage());
                return FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult postVisitDirectory(Path directory, IOException exception) {
                if (exception != null) {
                    warnings.add("Could not finish " + directory + ": " + exception.getMessage());
                }
                return FileVisitResult.CONTINUE;
            }

            private void increment(Path path, boolean directory) {
                Path namePath = path.getFileName();
                String name = namePath == null ? "" : namePath.toString();
                char first = firstLetter(name);
                Counts counts = alphabet.computeIfAbsent(first, ignored -> new Counts());
                if (directory) {
                    counts.directories++;
                } else {
                    counts.files++;
                }
            }
        });

        StringBuilder report = new StringBuilder();
        switch (function) {
            case 1 -> appendMaximumSFile(report, files);
            case 2 -> appendLargestFiles(report, files);
            case 3 -> appendAverageSize(report, files);
            case 4 -> appendAlphabetCounts(report, alphabet);
            default -> throw new IllegalArgumentException("Function number must be from 1 to 4.");
        }
        if (!warnings.isEmpty()) {
            report.append(System.lineSeparator()).append("Warnings:").append(System.lineSeparator());
            warnings.forEach(warning -> report.append(warning).append(System.lineSeparator()));
        }
        return report.toString();
    }

    private static Path parseInputPath(String value) {
        String normalized = value.matches("(?i)^[a-z]:$") ? value + "\\" : value;
        return Path.of(normalized);
    }

    private static char firstLetter(String name) {
        if (name.isEmpty()) {
            return '#';
        }
        char first = Character.toUpperCase(name.charAt(0));
        return first >= 'A' && first <= 'Z' ? first : '#';
    }

    private static void appendMaximumSFile(StringBuilder report, List<FileInfo> files) {
        FileInfo result = files.stream()
                .max(Comparator.<FileInfo>comparingInt(file -> countS(file.path()))
                        .thenComparing(file -> file.path().toString(), Comparator.reverseOrder()))
                .orElse(null);
        if (result == null) {
            report.append("No files found.");
        } else {
            report.append("File with the most 's' letters: ").append(result.path())
                    .append(" (").append(countS(result.path())).append(')');
        }
    }

    private static int countS(Path file) {
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        int count = 0;
        for (int index = 0; index < name.length(); index++) {
            if (name.charAt(index) == 's') {
                count++;
            }
        }
        return count;
    }

    private static void appendLargestFiles(StringBuilder report, List<FileInfo> files) {
        if (files.isEmpty()) {
            report.append("No files found.");
            return;
        }
        List<String> lines = new ArrayList<>();
        for (FileInfo file : files.stream()
                .sorted(Comparator.comparingLong(FileInfo::size).reversed()
                        .thenComparing(info -> info.path().toString()))
                .limit(5)
                .collect(Collectors.toList())) {
            lines.add(file.size() + " bytes\t" + file.path());
        }
        report.append(String.join(System.lineSeparator(), lines));
    }

    private static void appendAverageSize(StringBuilder report, List<FileInfo> files) {
        if (files.isEmpty()) {
            report.append("No files found; average size is undefined.");
            return;
        }
        BigInteger totalBytes = BigInteger.ZERO;
        for (FileInfo file : files) {
            totalBytes = totalBytes.add(BigInteger.valueOf(file.size()));
        }
        report.append("Files: ").append(files.size())
                .append(System.lineSeparator())
                .append("Average size: ")
                .append(totalBytes.doubleValue() / files.size())
                .append(" bytes");
    }

    private static void appendAlphabetCounts(StringBuilder report, Map<Character, Counts> counts) {
        for (char letter = 'A'; letter <= 'Z'; letter++) {
            Counts values = counts.getOrDefault(letter, Counts.EMPTY);
            report.append(letter).append(": files=").append(values.files)
                    .append(", folders=").append(values.directories)
                    .append(System.lineSeparator());
        }
        Counts other = counts.getOrDefault('#', Counts.EMPTY);
        report.append("#: files=").append(other.files)
                .append(", folders=").append(other.directories);
    }

    private static final class Counts {
        private static final Counts EMPTY = new Counts();

        private long files;
        private long directories;
    }

    private record FileInfo(Path path, long size) {
    }
}
