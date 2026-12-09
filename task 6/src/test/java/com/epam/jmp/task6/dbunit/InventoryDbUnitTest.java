package com.epam.jmp.task6.dbunit;

import org.dbunit.database.DatabaseConnection;
import org.dbunit.database.IDatabaseConnection;
import org.dbunit.dataset.IDataSet;
import org.dbunit.dataset.xml.FlatXmlDataSetBuilder;
import org.dbunit.operation.DatabaseOperation;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InventoryDbUnitTest {
    @Test
    void datasetSeedsTwoInventoryItems() throws Exception {
        withSeedData(connection -> {
            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM INVENTORY")) {
                result.next();
                assertEquals(2, result.getInt(1));
            }
        });
    }

    @Test
    void datasetContainsNotebookFixture() throws Exception {
        withSeedData(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT ITEM_NAME, QUANTITY FROM INVENTORY WHERE SKU = ?")) {
                statement.setString(1, "A-100");
                try (ResultSet result = statement.executeQuery()) {
                    result.next();
                    assertEquals("Notebook", result.getString(1));
                    assertEquals(5, result.getInt(2));
                }
            }
        });
    }

    @Test
    void insertsInventoryItem() throws Exception {
        withSeedData(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "INSERT INTO INVENTORY (SKU, ITEM_NAME, QUANTITY, UNIT_PRICE) VALUES (?, ?, ?, ?)")) {
                statement.setString(1, "C-300");
                statement.setString(2, "Folder");
                statement.setInt(3, 3);
                statement.setBigDecimal(4, new java.math.BigDecimal("1.25"));
                assertEquals(1, statement.executeUpdate());
            }
            assertEquals(3, countRows(connection));
        });
    }

    @Test
    void updatesInventoryQuantity() throws Exception {
        withSeedData(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "UPDATE INVENTORY SET QUANTITY = ? WHERE SKU = ?")) {
                statement.setInt(1, 8);
                statement.setString(2, "A-100");
                assertEquals(1, statement.executeUpdate());
            }
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT QUANTITY FROM INVENTORY WHERE SKU = ?")) {
                statement.setString(1, "A-100");
                try (ResultSet result = statement.executeQuery()) {
                    result.next();
                    assertEquals(8, result.getInt(1));
                }
            }
        });
    }

    @Test
    void deletesInventoryItem() throws Exception {
        withSeedData(connection -> {
            try (PreparedStatement statement = connection.prepareStatement(
                    "DELETE FROM INVENTORY WHERE SKU = ?")) {
                statement.setString(1, "B-200");
                assertEquals(1, statement.executeUpdate());
            }
            assertEquals(1, countRows(connection));
        });
    }

    private static long countRows(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM INVENTORY")) {
            result.next();
            return result.getLong(1);
        }
    }

    private static void withSeedData(DatabaseVerification verification) throws Exception {
        try (Connection connection = DriverManager.getConnection("jdbc:h2:mem:dbunit;DB_CLOSE_DELAY=-1");
             Statement statement = connection.createStatement()) {
            statement.execute("DROP TABLE IF EXISTS INVENTORY");
            statement.execute("CREATE TABLE INVENTORY (SKU VARCHAR(40) PRIMARY KEY, "
                    + "ITEM_NAME VARCHAR(100) NOT NULL, QUANTITY INTEGER NOT NULL, UNIT_PRICE DECIMAL(10, 2) NOT NULL)");
            IDatabaseConnection database = new DatabaseConnection(connection);
            try {
                IDataSet dataset;
                try (InputStream input = InventoryDbUnitTest.class.getClassLoader()
                        .getResourceAsStream("inventory-dataset.xml")) {
                    if (input == null) {
                        throw new IllegalStateException("Missing inventory-dataset.xml.");
                    }
                    dataset = new FlatXmlDataSetBuilder().setColumnSensing(true).build(input);
                }
                DatabaseOperation.CLEAN_INSERT.execute(database, dataset);
                verification.run(connection);
            } finally {
                database.close();
            }
        }
    }

    @FunctionalInterface
    private interface DatabaseVerification {
        void run(Connection connection) throws Exception;
    }
}
