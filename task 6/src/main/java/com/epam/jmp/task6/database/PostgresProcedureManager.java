package com.epam.jmp.task6.database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public final class PostgresProcedureManager {
    public void dropApplicationProcedures(Connection connection) throws SQLException {
        String query = """
                SELECT format('DROP PROCEDURE IF EXISTS %I.%I(%s)',
                              n.nspname, p.proname,
                              pg_catalog.pg_get_function_identity_arguments(p.oid))
                FROM pg_catalog.pg_proc p
                JOIN pg_catalog.pg_namespace n ON n.oid = p.pronamespace
                WHERE p.prokind = 'p'
                  AND n.nspname = 'public'
                  AND (left(p.proname, 4) = 'app_' OR left(p.proname, 6) = 'share_')
                ORDER BY p.proname
                """;
        List<String> dropCommands = new ArrayList<>();
        try (Statement queryStatement = connection.createStatement();
             ResultSet procedures = queryStatement.executeQuery(query)) {
            while (procedures.next()) {
                dropCommands.add(procedures.getString(1));
            }
        }
        try (Statement dropStatement = connection.createStatement()) {
            for (String command : dropCommands) {
                dropStatement.execute(command);
            }
        }
    }

    public void createCustomerProcedures(Connection connection) throws SQLException {
        List<String> procedures = List.of(
                """
                CREATE PROCEDURE app_create_customer(
                    IN p_email VARCHAR,
                    IN p_full_name VARCHAR,
                    INOUT p_customer_id BIGINT
                )
                LANGUAGE plpgsql
                AS $$
                BEGIN
                    INSERT INTO customers (email, full_name)
                    VALUES (p_email, p_full_name)
                    RETURNING customer_id INTO p_customer_id;
                END;
                $$
                """,
                """
                CREATE PROCEDURE app_delete_customer(IN p_customer_id BIGINT)
                LANGUAGE plpgsql
                AS $$
                BEGIN
                    DELETE FROM customers WHERE customer_id = p_customer_id;
                    IF NOT FOUND THEN
                        RAISE EXCEPTION 'Customer % does not exist', p_customer_id;
                    END IF;
                END;
                $$
                """);
        try (Statement statement = connection.createStatement()) {
            for (String procedure : procedures) {
                statement.execute(procedure);
            }
        }
    }
}
