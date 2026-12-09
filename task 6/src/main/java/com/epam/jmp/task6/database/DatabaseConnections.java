package com.epam.jmp.task6.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnections {
    private DatabaseConnections() {
    }

    public static Connection open() throws SQLException, IOException {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnections.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new IOException("Missing classpath resource db.properties.");
            }
            properties.load(input);
        }
        String url = value("TASK6_DB_URL", properties, "db.url");
        String user = value("TASK6_DB_USER", properties, "db.user");
        String password = value("TASK6_DB_PASSWORD", properties, "db.password");
        return DriverManager.getConnection(url, user, password);
    }

    private static String value(String environmentName, Properties properties, String propertyName) {
        String environmentValue = System.getenv(environmentName);
        return environmentValue == null ? properties.getProperty(propertyName) : environmentValue;
    }
}
