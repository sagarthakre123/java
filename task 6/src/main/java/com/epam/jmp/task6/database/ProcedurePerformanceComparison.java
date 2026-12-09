package com.epam.jmp.task6.database;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.UUID;

public final class ProcedurePerformanceComparison {
    private static final int DEFAULT_ITERATIONS = 1_000;

    private ProcedurePerformanceComparison() {
    }

    public static void main(String[] args) throws SQLException, IOException {
        int iterations = args.length == 0 ? DEFAULT_ITERATIONS : Integer.parseInt(args[0]);
        if (iterations < 1) {
            throw new IllegalArgumentException("Iteration count must be positive.");
        }
        String prefix = "procedure-benchmark-" + UUID.randomUUID() + "-";
        try (Connection connection = DatabaseConnections.open()) {
            long directNanos = timeDirectInserts(connection, prefix, iterations);
            long procedureNanos = timeProcedureInserts(connection, prefix, iterations);
            System.out.printf("Iterations: %d%n", iterations);
            System.out.printf("Prepared INSERT average: %.3f ms%n",
                    directNanos / (double) iterations / 1_000_000);
            System.out.printf("Stored procedure average: %.3f ms%n",
                    procedureNanos / (double) iterations / 1_000_000);
        } finally {
            removeBenchmarkRows(prefix);
        }
    }

    private static long timeDirectInserts(Connection connection, String prefix, int iterations) throws SQLException {
        long start = System.nanoTime();
        try (PreparedStatement insert = connection.prepareStatement(
                "INSERT INTO customers (email, full_name) VALUES (?, ?)")) {
            for (int index = 0; index < iterations; index++) {
                insert.setString(1, prefix + "direct-" + index + "@example.test");
                insert.setString(2, "Direct insert " + index);
                insert.executeUpdate();
            }
        }
        return System.nanoTime() - start;
    }

    private static long timeProcedureInserts(Connection connection, String prefix, int iterations)
            throws SQLException {
        long start = System.nanoTime();
        try (var call = connection.prepareCall("{call app_create_customer(?, ?, ?)}")) {
            for (int index = 0; index < iterations; index++) {
                call.setString(1, prefix + "procedure-" + index + "@example.test");
                call.setString(2, "Procedure insert " + index);
                call.setNull(3, Types.BIGINT);
                call.registerOutParameter(3, Types.BIGINT);
                call.execute();
            }
        }
        return System.nanoTime() - start;
    }

    private static void removeBenchmarkRows(String prefix) throws SQLException, IOException {
        try (Connection connection = DatabaseConnections.open();
             PreparedStatement delete = connection.prepareStatement(
                     "DELETE FROM customers WHERE email LIKE ?")) {
            delete.setString(1, prefix + "%");
            delete.executeUpdate();
        }
    }
}
