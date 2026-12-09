package com.epam.jmp.task6.database;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfSystemProperty(named = "task6.postgres.integration", matches = "true")
class PostgresProcedureIntegrationTest {
    @Test
    void customerCrudUsesStoredProcedures() throws Exception {
        CustomerProcedureDao dao = new CustomerProcedureDao();
        String email = "task6-" + UUID.randomUUID() + "@example.test";
        long id = dao.create(email, "Task Six Test");
        try {
            assertEquals("Task Six Test", dao.find(id).orElseThrow().fullName());
            dao.update(id, email, "Updated Task Six Test");
            assertEquals("Updated Task Six Test", dao.find(id).orElseThrow().fullName());
        } finally {
            dao.delete(id);
        }
        assertTrue(dao.find(id).isEmpty());
    }

}
