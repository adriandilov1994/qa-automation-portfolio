package io.github.adriandilov1994.api.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * All settings of the framework in one typed, read-only object.
 *
 * <p>Where values come from, in order (a later source overrides an earlier one):
 *
 * <ol>
 *   <li>{@code src/test/resources/environments/<TEST_ENV>.properties}: committed, one file per environment
 *   <li>{@code .env} in the project folder: your local overrides, NOT committed
 *   <li>environment variables: e.g. set in the terminal or by CI
 *   <li>JVM system properties: {@code mvn test -DBASE_URL=...}
 * </ol>
 *
 * <p>Which environment file is used is decided by TEST_ENV (default: "dev"). A missing or invalid
 * setting stops the run with a message that names it.
 */
public record Settings(String env, String baseUrl, Duration timeout, int retryTotal, double retryBackoffFactor) {

    private static final String DEFAULT_ENV = "dev";
    private static final Path LOCAL_ENV_FILE = Path.of(".env");
    private static final List<String> KNOWN_KEYS =
            List.of("BASE_URL", "TIMEOUT", "RETRY_TOTAL", "RETRY_BACKOFF_FACTOR");

    /** Loaded once, on first use. */
    private static volatile Settings instance;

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
        Map<String, String> local = DotEnv.read(LOCAL_ENV_FILE);
        String envName = firstNonBlank(
                System.getProperty("TEST_ENV"), System.getenv("TEST_ENV"), local.get("TEST_ENV"), DEFAULT_ENV);

        Map<String, String> merged = new HashMap<>(readEnvironmentFile(envName));
        merged.putAll(local);
        for (String key : KNOWN_KEYS) {
            putIfPresent(merged, key, System.getenv(key));
            putIfPresent(merged, key, System.getProperty(key));
        }

        List<String> missing = new ArrayList<>();
        for (String key : KNOWN_KEYS) {
            if (merged.get(key) == null || merged.get(key).isBlank()) {
                missing.add(key);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("Missing settings for environment '" + envName + "': " + missing);
        }

        return new Settings(
                envName,
                merged.get("BASE_URL").replaceAll("/+$", ""),
                Duration.ofMillis(Math.round(toDouble(merged, "TIMEOUT") * 1000)),
                toInt(merged, "RETRY_TOTAL"),
                toDouble(merged, "RETRY_BACKOFF_FACTOR"));
    }

    private static Map<String, String> readEnvironmentFile(String envName) {
        String resource = "environments/" + envName + ".properties";
        try (InputStream stream = Settings.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IllegalStateException(
                        "Unknown TEST_ENV '" + envName + "': there is no " + "src/test/resources/" + resource);
            }
            Properties properties = new Properties();
            properties.load(stream);
            Map<String, String> values = new HashMap<>();
            properties
                    .stringPropertyNames()
                    .forEach(key -> values.put(key, properties.getProperty(key).trim()));
            return values;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + resource, e);
        }
    }

    private static int toInt(Map<String, String> values, String key) {
        try {
            return Integer.parseInt(values.get(key).trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException(key + " must be a whole number, got '" + values.get(key) + "'");
        }
    }

    private static double toDouble(Map<String, String> values, String key) {
        try {
            return Double.parseDouble(values.get(key).trim());
        } catch (NumberFormatException e) {
            throw new IllegalStateException(key + " must be a number, got '" + values.get(key) + "'");
        }
    }

    private static void putIfPresent(Map<String, String> target, String key, String value) {
        if (value != null && !value.isBlank()) {
            target.put(key, value);
        }
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        throw new IllegalArgumentException("no value");
    }

    /** Reads a .env file: KEY=VALUE lines, # comments. A missing file simply gives no values. */
    static final class DotEnv {
        private DotEnv() {}

        static Map<String, String> read(Path path) {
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
                    String value = trimmed.substring(equals + 1).strip();
                    if (value.length() >= 2 && (value.startsWith("\"") || value.startsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    values.put(trimmed.substring(0, equals).strip(), value);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Cannot read " + path.toAbsolutePath(), e);
            }
            return values;
        }
    }
}
