package io.github.adriandilov1994.ui.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * All settings in one typed, read-only object.
 *
 * <p>Values come from the {@code .env} file (template: {@code .env.example}), environment variables and JVM
 * system properties ({@code -DNAME=value}); a later source wins. If a required setting is missing, the run
 * stops with one message that names it.
 */
public record Settings(
        String baseUrl, String username, String password, Duration timeout, String browser, boolean headless) {

    private static final Path ENV_FILE = Path.of(".env");
    private static final List<String> REQUIRED = List.of("SAUCE_BASE_URL", "SAUCE_PASSWORD");

    private static volatile Settings instance;

    /** The settings, loaded once per run. */
    public static Settings get() {
        if (instance == null) {
            synchronized (Settings.class) {
                if (instance == null) {
                    instance = load();
                }
            }
        }
        return instance;
    }

    static Settings load() {
        Map<String, String> values = readDotEnv(ENV_FILE);
        for (String key :
                List.of("SAUCE_BASE_URL", "SAUCE_PASSWORD", "SAUCE_USERNAME", "SAUCE_TIMEOUT", "BROWSER", "HEADLESS")) {
            putIfPresent(values, key, System.getenv(key));
            putIfPresent(values, key, System.getProperty(key));
        }

        List<String> missing = new ArrayList<>();
        for (String key : REQUIRED) {
            if (!values.containsKey(key)) {
                missing.add(key);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing settings: " + missing
                    + ". Copy .env.example to .env, or set them as environment variables.");
        }

        String timeout = values.getOrDefault("SAUCE_TIMEOUT", "10");
        Duration timeoutDuration;
        try {
            timeoutDuration = Duration.ofMillis(Math.round(Double.parseDouble(timeout) * 1000));
        } catch (NumberFormatException e) {
            throw new IllegalStateException("SAUCE_TIMEOUT must be a number of seconds, got '" + timeout + "'");
        }

        return new Settings(
                values.get("SAUCE_BASE_URL").replaceAll("/+$", ""),
                values.getOrDefault("SAUCE_USERNAME", "standard_user"),
                values.get("SAUCE_PASSWORD"),
                timeoutDuration,
                values.getOrDefault("BROWSER", "chrome").toLowerCase(),
                Boolean.parseBoolean(values.getOrDefault("HEADLESS", "true")));
    }

    private static void putIfPresent(Map<String, String> target, String key, String value) {
        if (value != null && !value.isBlank()) {
            target.put(key, value.strip());
        }
    }

    /** Reads a .env file: KEY=VALUE lines, # comments. A missing file simply gives no values. */
    private static Map<String, String> readDotEnv(Path path) {
        Map<String, String> values = new HashMap<>();
        if (!Files.exists(path)) {
            return values;
        }
        try {
            for (String line : Files.readAllLines(path)) {
                String trimmed = line.strip();
                int equals = trimmed.indexOf('=');
                if (trimmed.isEmpty() || trimmed.startsWith("#") || equals < 1) {
                    continue;
                }
                putIfPresent(values, trimmed.substring(0, equals).strip(), trimmed.substring(equals + 1));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + path.toAbsolutePath(), e);
        }
        return values;
    }
}
