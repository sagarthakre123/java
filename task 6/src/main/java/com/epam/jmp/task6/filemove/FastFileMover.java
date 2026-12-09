package com.epam.jmp.task6.filemove;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public final class FastFileMover {
    private static final int BUFFER_SIZE = 100 * 1024;
    private static final int STREAM_BUFFER_SIZE = 8 * 1024;
    private static final int FALLBACK_BUFFER_SIZE = 64 * 1024;
    private static final Map<Strategy, FileMover> COPY_STRATEGIES = createStrategies();

    private FastFileMover() {
    }

    public enum Strategy {
        FILE_STREAMS,
        BUFFERED_STREAMS,
        FILE_CHANNEL,
        NIO2;

        public static Strategy parse(String value) {
            try {
                return valueOf(value.replace('-', '_').toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException exception) {
                throw new IllegalArgumentException(
                        "Strategy must be file-streams, buffered-streams, file-channel, or nio2.", exception);
            }
        }
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Usage: FastFileMover <strategy> <source-file> <destination-file>");
            System.exit(2);
        }
        try {
            move(Strategy.parse(args[0]), Path.of(args[1]), Path.of(args[2]));
        } catch (IOException | IllegalArgumentException exception) {
            System.err.println("File move failed: " + exception.getMessage());
            System.exit(1);
        }
    }

    public static void move(Strategy strategy, Path source, Path destination) throws IOException {
        copy(strategy, source, destination);
        Files.delete(source);
    }

    public static void copy(Strategy strategy, Path source, Path destination) throws IOException {
        Objects.requireNonNull(strategy, "strategy");
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(destination, "destination");
        validatePaths(source, destination);
        Path target = destination.toAbsolutePath().normalize();
        Path parent = target.getParent();
        Path temporary = Files.createTempFile(parent, ".fast-file-mover-", ".tmp");
        boolean installed = false;
        try {
            FileMover copier = COPY_STRATEGIES.get(strategy);
            if (copier == null) {
                throw new IllegalArgumentException("Unsupported file-copy strategy: " + strategy);
            }
            copier.copy(source, temporary);
            install(temporary, target);
            installed = true;
        } finally {
            if (!installed) {
                Files.deleteIfExists(temporary);
            }
        }
    }

    private static void validatePaths(Path source, Path destination) throws IOException {
        Path normalizedSource = source.toAbsolutePath().normalize();
        Path normalizedDestination = destination.toAbsolutePath().normalize();
        if (normalizedSource.equals(normalizedDestination)
                || (Files.exists(normalizedDestination) && Files.isSameFile(source, destination))) {
            throw new IllegalArgumentException("Source and destination must be different files.");
        }
        if (!Files.isRegularFile(source) || !Files.isReadable(source)) {
            throw new IOException("Source must be a readable regular file: " + source);
        }
        Path parent = normalizedDestination.getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new IOException("Destination directory does not exist: " + parent);
        }
    }

    private static void copyWithStreams(Path source, Path destination, boolean buffered) throws IOException {
        if (buffered) {
            try (BufferedInputStream input = new BufferedInputStream(
                    new FileInputStream(source.toFile()), BUFFER_SIZE);
                 BufferedOutputStream output = new BufferedOutputStream(
                         new FileOutputStream(destination.toFile()), BUFFER_SIZE)) {
                transfer(input, output, BUFFER_SIZE);
            }
        } else {
            try (FileInputStream input = new FileInputStream(source.toFile());
                 FileOutputStream output = new FileOutputStream(destination.toFile())) {
                transfer(input, output, STREAM_BUFFER_SIZE);
            }
        }
    }

    private static void transfer(java.io.InputStream input, java.io.OutputStream output, int bufferSize)
            throws IOException {
        byte[] buffer = new byte[bufferSize];
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
        }
    }

    private static void copyWithFileChannel(Path source, Path destination) throws IOException {
        try (FileChannel input = FileChannel.open(source, StandardOpenOption.READ);
             FileChannel output = FileChannel.open(destination, StandardOpenOption.WRITE,
                     StandardOpenOption.TRUNCATE_EXISTING)) {
            long position = 0;
            long size = input.size();
            while (position < size) {
                long transferred = input.transferTo(position, size - position, output);
                if (transferred == 0) {
                    ByteBuffer buffer = ByteBuffer.allocate(FALLBACK_BUFFER_SIZE);
                    input.position(position);
                    int read = input.read(buffer);
                    if (read < 0) {
                        throw new IOException("Source file changed during channel transfer.");
                    }
                    while (read == 0) {
                        read = input.read(buffer);
                        if (read < 0) {
                            throw new IOException("Source file changed during channel transfer.");
                        }
                    }
                    buffer.flip();
                    while (buffer.hasRemaining()) {
                        output.write(buffer);
                    }
                    transferred = read;
                }
                position += transferred;
            }
        }
    }

    private static void install(Path temporary, Path destination) throws IOException {
        try {
            Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static Map<Strategy, FileMover> createStrategies() {
        Map<Strategy, FileMover> strategies = new EnumMap<>(Strategy.class);
        strategies.put(Strategy.FILE_STREAMS, (source, destination) ->
                copyWithStreams(source, destination, false));
        strategies.put(Strategy.BUFFERED_STREAMS, (source, destination) ->
                copyWithStreams(source, destination, true));
        strategies.put(Strategy.FILE_CHANNEL, FastFileMover::copyWithFileChannel);
        strategies.put(Strategy.NIO2, (source, destination) ->
                Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING));
        return Map.copyOf(strategies);
    }
}
