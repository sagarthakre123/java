package com.epam.jmp.task6.database;

import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;

public final class CustomerProcedureDao {
    public long create(String email, String fullName) throws SQLException, IOException {
        try (Connection connection = DatabaseConnections.open();
             CallableStatement call = connection.prepareCall("{call app_create_customer(?, ?, ?)}")) {
            call.setString(1, email);
            call.setString(2, fullName);
            call.setNull(3, Types.BIGINT);
            call.registerOutParameter(3, Types.BIGINT);
            call.execute();
            long id = call.getLong(3);
            if (call.wasNull()) {
                throw new SQLException("Customer creation procedure returned no ID.");
            }
            return id;
        }
    }

    public Optional<Customer> find(long id) throws SQLException, IOException {
        try (Connection connection = DatabaseConnections.open();
             CallableStatement call = connection.prepareCall("{call app_get_customer(?, ?, ?)}")) {
            call.setLong(1, id);
            call.setNull(2, Types.VARCHAR);
            call.setNull(3, Types.VARCHAR);
            call.registerOutParameter(2, Types.VARCHAR);
            call.registerOutParameter(3, Types.VARCHAR);
            call.execute();
            String email = call.getString(2);
            String fullName = call.getString(3);
            return email == null ? Optional.empty() : Optional.of(new Customer(id, email, fullName));
        }
    }

    public void update(long id, String email, String fullName) throws SQLException, IOException {
        try (Connection connection = DatabaseConnections.open();
             CallableStatement call = connection.prepareCall("{call app_update_customer(?, ?, ?)}")) {
            call.setLong(1, id);
            call.setString(2, email);
            call.setString(3, fullName);
            call.execute();
        }
    }

    public void delete(long id) throws SQLException, IOException {
        try (Connection connection = DatabaseConnections.open();
             CallableStatement call = connection.prepareCall("{call app_delete_customer(?)}")) {
            call.setLong(1, id);
            call.execute();
        }
    }

    public record Customer(long id, String email, String fullName) {
    }
}
