package com.epam.jmp.task6.fileshare;

import com.epam.jmp.task6.database.DatabaseConnections;
import org.postgresql.PGConnection;
import org.postgresql.largeobject.LargeObject;
import org.postgresql.largeobject.LargeObjectManager;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public final class FileShareDao {
    public static final long MAX_FILE_SIZE = 200L * 1024 * 1024;
    private static final int BUFFER_SIZE = 64 * 1024;

    public FileShare save(Path source, Instant expiresAt) throws SQLException, IOException {
        if (!Files.isRegularFile(source) || !Files.isReadable(source)) {
            throw new IOException("File must be a readable regular file: " + source);
        }
        long fileSize = Files.size(source);
        if (fileSize > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("File exceeds the 200 MB limit.");
        }
        Path fileNamePath = source.getFileName();
        if (fileNamePath == null || fileNamePath.toString().isBlank()
                || fileNamePath.toString().length() > 255) {
            throw new IllegalArgumentException("File name must contain 1 to 255 characters.");
        }

        UUID fileId = UUID.randomUUID();
        try (Connection connection = DatabaseConnections.open()) {
            connection.setAutoCommit(false);
            try {
                PGConnection postgres = connection.unwrap(PGConnection.class);
                LargeObjectManager manager = postgres.getLargeObjectAPI();
                long objectId = manager.createLO(LargeObjectManager.READ | LargeObjectManager.WRITE);
                LargeObject largeObject = manager.open(objectId, LargeObjectManager.WRITE);
                long copied;
                try {
                    try (InputStream input = Files.newInputStream(source);
                         OutputStream output = largeObject.getOutputStream()) {
                        copied = transfer(input, output);
                    }
                } finally {
                    largeObject.close();
                }
                if (copied != fileSize) {
                    throw new IOException("Source file changed while it was being stored.");
                }

                try (CallableStatement call = connection.prepareCall(
                        "{call share_save_file(?, ?, ?, ?, ?)}")) {
                    call.setObject(1, fileId);
                    call.setString(2, fileNamePath.toString());
                    call.setLong(3, fileSize);
                    call.setLong(4, objectId);
                    setExpiry(call, 5, expiresAt);
                    call.execute();
                }
                connection.commit();
                return new FileShare(fileId, fileNamePath.toString(), fileSize, expiresAt);
            } catch (SQLException | IOException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public FileShare retrieve(UUID fileId, Path destination) throws SQLException, IOException {
        Path target = destination.toAbsolutePath().normalize();
        Path parent = target.getParent();
        if (parent == null || !Files.isDirectory(parent)) {
            throw new IOException("Destination directory does not exist: " + parent);
        }
        Path temporary = Files.createTempFile(parent, ".shared-file-", ".tmp");
        boolean installed = false;
        try (Connection connection = DatabaseConnections.open()) {
            connection.setAutoCommit(false);
            try {
                FileShare metadata;
                long objectId;
                try (CallableStatement call = connection.prepareCall(
                        "{call share_get_file(?, ?, ?, ?, ?)}")) {
                    call.setObject(1, fileId);
                    call.setNull(2, Types.VARCHAR);
                    call.setNull(3, Types.BIGINT);
                    call.setNull(4, Types.BIGINT);
                    call.setNull(5, Types.TIMESTAMP_WITH_TIMEZONE);
                    call.registerOutParameter(2, Types.VARCHAR);
                    call.registerOutParameter(3, Types.BIGINT);
                    call.registerOutParameter(4, Types.BIGINT);
                    call.registerOutParameter(5, Types.TIMESTAMP_WITH_TIMEZONE);
                    call.execute();
                    String fileName = call.getString(2);
                    if (fileName == null) {
                        throw new IOException("File does not exist or has expired: " + fileId);
                    }
                    metadata = new FileShare(fileId, fileName, call.getLong(3),
                            toInstant(call.getObject(5, OffsetDateTime.class)));
                    objectId = call.getLong(4);
                }
                if (metadata.size() < 0 || metadata.size() > MAX_FILE_SIZE) {
                    throw new IOException("Stored file size is outside the supported 200 MB limit.");
                }

                PGConnection postgres = connection.unwrap(PGConnection.class);
                LargeObject largeObject = postgres.getLargeObjectAPI().open(objectId, LargeObjectManager.READ);
                long copied;
                try {
                    try (InputStream input = largeObject.getInputStream();
                         OutputStream output = Files.newOutputStream(temporary)) {
                        copied = transfer(input, output);
                    }
                } finally {
                    largeObject.close();
                }
                if (copied != metadata.size()) {
                    throw new IOException("Stored file length does not match its database metadata.");
                }
                connection.commit();
                install(temporary, target);
                installed = true;
                return metadata;
            } catch (SQLException | IOException | RuntimeException exception) {
                rollback(connection, exception);
                throw exception;
            }
        } finally {
            if (!installed) {
                Files.deleteIfExists(temporary);
            }
        }
    }

    public void deleteExpired() throws SQLException, IOException {
        try (Connection connection = DatabaseConnections.open();
             CallableStatement call = connection.prepareCall("{call share_delete_expired_files()}")) {
            call.execute();
        }
    }

    private static long transfer(InputStream input, OutputStream output) throws IOException {
        byte[] buffer = new byte[BUFFER_SIZE];
        long total = 0;
        int read;
        while ((read = input.read(buffer)) != -1) {
            output.write(buffer, 0, read);
            total += read;
        }
        return total;
    }

    private static void setExpiry(CallableStatement call, int index, Instant expiresAt) throws SQLException {
        if (expiresAt == null) {
            call.setNull(index, Types.TIMESTAMP_WITH_TIMEZONE);
        } else {
            call.setObject(index, OffsetDateTime.ofInstant(expiresAt, ZoneOffset.UTC));
        }
    }

    private static Instant toInstant(OffsetDateTime value) {
        return value == null ? null : value.toInstant();
    }

    private static void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            original.addSuppressed(rollbackFailure);
        }
    }

    private static void install(Path temporary, Path destination) throws IOException {
        try {
            Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException exception) {
            Files.move(temporary, destination, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public record FileShare(UUID id, String name, long size, Instant expiresAt) {
    }
}
