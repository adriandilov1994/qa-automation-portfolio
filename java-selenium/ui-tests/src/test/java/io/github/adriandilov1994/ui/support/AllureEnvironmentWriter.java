package io.github.adriandilov1994.ui.support;

import io.github.adriandilov1994.ui.config.Settings;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestPlan;

/**
 * Writes the "Environment" block of the Allure report once, at the end of the run. Registered in
 * src/test/resources/META-INF/services/org.junit.platform.launcher.TestExecutionListener.
 */
public class AllureEnvironmentWriter implements TestExecutionListener {

    private static final Path RESULTS_DIR = Path.of("target", "allure-results");

    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {
        if (!Files.isDirectory(RESULTS_DIR)) {
            return; // no test wrote results, e.g. the run selected nothing
        }
        Settings settings = Settings.get();
        List<String> lines = List.of(
                "Base.URL=" + settings.baseUrl(),
                "User=" + settings.username(),
                "Browser=" + settings.browser() + (settings.headless() ? " (headless)" : ""),
                "Java=" + System.getProperty("java.version"),
                "OS=" + System.getProperty("os.name") + " " + System.getProperty("os.version"));
        try {
            Files.write(RESULTS_DIR.resolve("environment.properties"), lines);
        } catch (IOException e) {
            System.err.println("Could not write the Allure environment: " + e.getMessage());
        }
    }
}
