package com.epam.jmp.task10.access;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public final class ServerConfig {
    private static final String CONFIG_FILE_PATH = "server-access.properties";

    private final Map<String, AccessLevel> userLevels;
    private final Map<String, AccessLevel> pathLevels;

    private ServerConfig() {
        Properties properties = new Properties();
        try (InputStream input = ServerConfig.class.getClassLoader()
                .getResourceAsStream(CONFIG_FILE_PATH)) {
            if (input == null) {
                throw new IllegalStateException("Missing configuration file: " + CONFIG_FILE_PATH);
            }
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load " + CONFIG_FILE_PATH, exception);
        }

        userLevels = new HashMap<>();
        pathLevels = new HashMap<>();
        for (String key : properties.stringPropertyNames()) {
            String value = properties.getProperty(key).trim();
            if (key.startsWith("user.")) {
                String userName = key.substring("user.".length());
                if (userName.isBlank()) {
                    throw new IllegalStateException("Configuration contains a blank user name");
                }
                putLevel(userLevels, userName, value, key);
            } else if (key.startsWith("path.")) {
                String path = key.substring("path.".length());
                if (!path.startsWith("/") || path.contains("..")) {
                    throw new IllegalStateException("Invalid configured path: " + path);
                }
                putLevel(pathLevels, path, value, key);
            } else {
                throw new IllegalStateException("Unknown configuration key: " + key);
            }
        }
        if (userLevels.isEmpty() || pathLevels.isEmpty()) {
            throw new IllegalStateException("Configuration must define users and protected paths");
        }
    }

    public static ServerConfig getInstance() {
        return InstanceHolder.INSTANCE;
    }

    public AccessLevel getAccessLevel(User user) {
        if (user == null) {
            return null;
        }
        return userLevels.get(user.getName());
    }

    AccessLevel getRequiredAccessLevel(String path) {
        if (path == null || !path.startsWith("/") || path.contains("..")) {
            return null;
        }

        AccessLevel requiredLevel = null;
        int longestMatch = -1;
        for (Map.Entry<String, AccessLevel> entry : pathLevels.entrySet()) {
            String configuredPath = entry.getKey();
            if ((path.equals(configuredPath) || path.startsWith(configuredPath + "/"))
                    && configuredPath.length() > longestMatch) {
                requiredLevel = entry.getValue();
                longestMatch = configuredPath.length();
            }
        }
        return requiredLevel;
    }

    private static void putLevel(
            Map<String, AccessLevel> levels, String key, String value, String propertyName) {
        try {
            levels.put(key, AccessLevel.valueOf(value));
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("Invalid access level for " + propertyName, exception);
        }
    }

    private static final class InstanceHolder {
        private static final ServerConfig INSTANCE = new ServerConfig();
    }
}
