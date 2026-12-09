package com.epam.jmp.task6.serialization;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class SerializationDemo {
    private SerializationDemo() {
    }

    public static void write(Path path, List<? extends Serializable> values) throws IOException {
        try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(path))) {
            output.writeObject(new ArrayList<>(values));
        }
    }

    public static List<Object> read(Path path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(path))) {
            Object value = input.readObject();
            if (!(value instanceof List<?> values)) {
                throw new IOException("Serialized content is not a list.");
            }
            return new ArrayList<>(values);
        }
    }
}
