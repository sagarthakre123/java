package com.epam.jmp.task6.fileshare;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FileShareDaoTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void rejectsFilesLargerThanTwoHundredMegabytesBeforeDatabaseAccess() throws Exception {
        Path oversized = temporaryDirectory.resolve("oversized.bin");
        try (FileChannel file = FileChannel.open(oversized, StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE)) {
            file.position(FileShareDao.MAX_FILE_SIZE);
            file.write(ByteBuffer.wrap(new byte[] {0}));
        }

        assertThrows(IllegalArgumentException.class, () -> new FileShareDao().save(oversized, null));
    }
}
