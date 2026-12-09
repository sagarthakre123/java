package com.epam.jmp.task6.database;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class PostgresDiagnostics {
    private PostgresDiagnostics() {
    }

    public static void main(String[] args) throws SQLException, IOException {
        try (Connection connection = DatabaseConnections.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT current_database(), current_setting('server_version'), "
                             + "pg_size_pretty(pg_database_size(current_database()))");
             ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                throw new SQLException("PostgreSQL database size query returned no result.");
            }
            System.out.printf("Database %s uses %s; server version %s.%n",
                    result.getString(1), result.getString(3), result.getString(2));
        }
    }
}
