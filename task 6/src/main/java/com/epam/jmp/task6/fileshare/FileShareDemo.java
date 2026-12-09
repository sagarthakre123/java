package com.epam.jmp.task6.fileshare;

import java.nio.file.Path;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

public final class FileShareDemo {
    private FileShareDemo() {
    }

    public static void main(String[] args) throws Exception {
        FileShareDao dao = new FileShareDao();
        if (args.length == 2 && "save".equalsIgnoreCase(args[0])) {
            FileShareDao.FileShare saved = dao.save(Path.of(args[1]), null);
            System.out.printf("Saved %s as %s (%d bytes).%n",
                    saved.name(), saved.id(), saved.size());
            return;
        }
        if (args.length == 3 && "save".equalsIgnoreCase(args[0])) {
            long expirationDays = Long.parseLong(args[2]);
            if (expirationDays < 1) {
                throw new IllegalArgumentException("Expiration days must be positive.");
            }
            FileShareDao.FileShare saved = dao.save(
                    Path.of(args[1]), Instant.now().plus(expirationDays, ChronoUnit.DAYS));
            System.out.printf("Saved %s as %s (%d bytes), expires %s.%n",
                    saved.name(), saved.id(), saved.size(), saved.expiresAt());
            return;
        }
        if (args.length == 3 && "get".equalsIgnoreCase(args[0])) {
            UUID id = UUID.fromString(args[1]);
            FileShareDao.FileShare retrieved = dao.retrieve(id, Path.of(args[2]));
            System.out.printf("Retrieved %s (%d bytes).%n", retrieved.name(), retrieved.size());
            return;
        }
        System.err.println("Usage: FileShareDemo save <file> [expiration-days]"
                + " | get <file-id> <destination>");
        System.exit(2);
    }
}
