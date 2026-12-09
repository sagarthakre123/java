package com.epam.jmp.task6.filemove;

import java.io.IOException;
import java.nio.file.Path;

@FunctionalInterface
public interface FileMover {
    void copy(Path source, Path destination) throws IOException;
}
