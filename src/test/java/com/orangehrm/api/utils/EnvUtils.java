package com.orangehrm.api.utils;

import io.github.cdimascio.dotenv.Dotenv;

public final class EnvUtils {
    private static final Dotenv dotenv = Dotenv.configure()
            .ignoreIfMissing()
            .load();

    private EnvUtils() {}

    public static String getEnv(String key) {
        return dotenv.get(key);
    }   

    public static String getEnvOrDefault(String key, String defaultValue) {
        String value = dotenv.get(key);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : defaultValue;
    }
}
