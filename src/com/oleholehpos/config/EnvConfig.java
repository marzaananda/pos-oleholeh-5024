package com.oleholehpos.config;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class EnvConfig {
    private static final Map<String, String> ENV = new HashMap<>();

    static {
        loadEnv(".env");
    }

    private EnvConfig() {
    }

    private static void loadEnv(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                int idx = line.indexOf('=');
                String key = line.substring(0, idx).trim();
                String value = line.substring(idx + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\"")) ||
                    (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                ENV.put(key, value);
            }
        } catch (IOException e) {
            System.err.println("Gagal membaca file .env: " + e.getMessage());
        }
    }

    public static String get(String key, String defaultValue) {
        if (ENV.containsKey(key)) {
            return ENV.get(key);
        }
        String sysVal = System.getenv(key);
        return sysVal != null ? sysVal : defaultValue;
    }
    public static String getRequired(String key) {
        if (ENV.containsKey(key)) {
            return ENV.get(key);
        }
        String sysVal = System.getenv(key);
        if (sysVal != null) {
            return sysVal;
        }
        throw new IllegalStateException("Konfigurasi '" + key + "' belum diatur di file .env");
    }
}