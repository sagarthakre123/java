package com.epam.jmp.task6.disk;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiskAnalyzerTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void reportsMaximumSFileLargestFilesAndAverageAcrossSubdirectories() throws IOException {
        Path nested = Files.createDirectory(temporaryDirectory.resolve("Assets"));
        Path manyS = Files.writeString(nested.resolve("mississippi.txt"), "12345");
        Files.writeString(temporaryDirectory.resolve("a.txt"), "12");

        assertTrue(DiskAnalyzer.analyze(temporaryDirectory, 1).contains(manyS.toString()));
        String largest = DiskAnalyzer.analyze(temporaryDirectory, 2);
        assertTrue(largest.startsWith("5 bytes"));
        assertTrue(DiskAnalyzer.analyze(temporaryDirectory, 3).contains("Average size: 3.5 bytes"));
    }

    @Test
    void countsFilesAndFoldersByInitialLetter() throws IOException {
        Path folder = Files.createDirectory(temporaryDirectory.resolve("Reports"));
        Files.writeString(folder.resolve("summary.txt"), "data");
        Files.writeString(temporaryDirectory.resolve("other.txt"), "data");

        String report = DiskAnalyzer.analyze(temporaryDirectory, 4);

        assertTrue(report.contains("R: files=0, folders=1"));
        assertTrue(report.contains("S: files=1, folders=0"));
        assertTrue(report.contains("O: files=1, folders=0"));
    }

    @Test
    void rejectsUnsupportedFunctionNumbersAndNonDirectories() {
        assertThrows(IllegalArgumentException.class, () -> DiskAnalyzer.analyze(temporaryDirectory, 0));
        assertThrows(IOException.class, () -> DiskAnalyzer.analyze(
                temporaryDirectory.resolve("missing"), 1));
    }

    @Test
    void commandLineWritesReportsAndReturnsErrorsForInvalidInput() throws IOException {
        Files.writeString(temporaryDirectory.resolve("result.txt"), "some content");
        Path output = temporaryDirectory.resolve("analysis.txt");

        assertEquals(0, DiskAnalyzer.run(new String[] {temporaryDirectory.toString(), "2", output.toString()}));
        assertTrue(Files.readString(output).contains("result.txt"));
        assertEquals(2, DiskAnalyzer.run(new String[] {
                temporaryDirectory.toString(), "5", output.toString()}));
        assertEquals(2, DiskAnalyzer.run(new String[] {
                temporaryDirectory.resolve("missing").toString(), "1", output.toString()}));
    }
}
