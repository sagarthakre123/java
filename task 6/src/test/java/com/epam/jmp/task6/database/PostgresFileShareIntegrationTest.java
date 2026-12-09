package com.epam.jmp.task6.database;

import com.epam.jmp.task6.fileshare.FileShareDao;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

@EnabledIfSystemProperty(named = "task6.postgres.integration", matches = "true")
class PostgresFileShareIntegrationTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void storesAndStreamsFileThroughPostgresLargeObjectAndProcedures() throws Exception {
        byte[] content = new byte[512 * 1024];
        Arrays.fill(content, (byte) 37);
        Path source = Files.write(temporaryDirectory.resolve("source.bin"), content);
        Path destination = temporaryDirectory.resolve("restored.bin");
        FileShareDao dao = new FileShareDao();

        FileShareDao.FileShare stored = dao.save(source, null);
        FileShareDao.FileShare restored = dao.retrieve(stored.id(), destination);

        assertEquals(content.length, restored.size());
        assertArrayEquals(content, Files.readAllBytes(destination));
    }
}
