package com.epam.jmp.task6.filemove;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FastFileMoverTest {
    @TempDir
    Path temporaryDirectory;

    @ParameterizedTest
    @EnumSource(FastFileMover.Strategy.class)
    void allStrategiesCopyWithoutChangingSource(FastFileMover.Strategy strategy) throws Exception {
        Path source = Files.write(temporaryDirectory.resolve("source-" + strategy), new byte[] {1, 2, 3, 4});
        Path destination = temporaryDirectory.resolve("destination-" + strategy);

        FastFileMover.copy(strategy, source, destination);

        assertArrayEquals(Files.readAllBytes(source), Files.readAllBytes(destination));
        assertTrue(Files.exists(source));
    }

    @ParameterizedTest
    @EnumSource(FastFileMover.Strategy.class)
    void allStrategiesMoveAndRemoveSourceOnlyAfterCopy(FastFileMover.Strategy strategy) throws Exception {
        Path source = Files.writeString(temporaryDirectory.resolve("move-" + strategy), "content");
        Path destination = temporaryDirectory.resolve("moved-" + strategy);

        FastFileMover.move(strategy, source, destination);

        assertFalse(Files.exists(source));
        assertArrayEquals("content".getBytes(java.nio.charset.StandardCharsets.UTF_8),
                Files.readAllBytes(destination));
    }

    @Test
    void rejectsTheSamePathAndMissingSources() throws Exception {
        Path source = Files.writeString(temporaryDirectory.resolve("same.txt"), "value");
        assertThrows(IllegalArgumentException.class,
                () -> FastFileMover.copy(FastFileMover.Strategy.NIO2, source, source));
        assertThrows(java.io.IOException.class, () -> FastFileMover.copy(
                FastFileMover.Strategy.NIO2, temporaryDirectory.resolve("missing"),
                temporaryDirectory.resolve("target")));
    }
}
