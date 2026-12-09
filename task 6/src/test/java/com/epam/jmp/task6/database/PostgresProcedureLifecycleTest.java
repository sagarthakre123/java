package com.epam.jmp.task6.database;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.sql.Connection;

@EnabledIfSystemProperty(named = "task6.postgres.lifecycle.test", matches = "true")
class PostgresProcedureLifecycleTest {
    @Test
    void dropsManagedProceduresAndCreatesCustomerProceduresFromJava() throws Exception {
        try (Connection connection = DatabaseConnections.open()) {
            PostgresProcedureManager manager = new PostgresProcedureManager();
            manager.dropApplicationProcedures(connection);
            manager.createCustomerProcedures(connection);
        }
    }
}
