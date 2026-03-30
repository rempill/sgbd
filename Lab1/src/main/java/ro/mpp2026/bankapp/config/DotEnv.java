package ro.mpp2026.bankapp.config;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class DotEnv {
    private DotEnv() {
    }

    public static Map<String, String> load(String fileName) {
        Map<String, String> values = new HashMap<>();
        Path path = Path.of(fileName);
        if (!Files.exists(path)) {
            return values;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                int sep = trimmed.indexOf('=');
                if (sep <= 0) {
                    continue;
                }

                String key = trimmed.substring(0, sep).trim();
                String value = trimmed.substring(sep + 1).trim();
                if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                values.put(key, value);
            }
        } catch (IOException ignored) {
        }

        return values;
    }

    public static String get(Map<String, String> envFileValues, String key, String defaultValue) {
        String fromFile = envFileValues.get(key);
        if (fromFile != null && !fromFile.isBlank()) {
            return fromFile;
        }

        String fromSystem = System.getenv(key);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem;
        }

        return defaultValue;
    }
}
