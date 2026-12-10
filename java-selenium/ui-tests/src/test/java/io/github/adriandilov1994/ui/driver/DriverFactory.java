package io.github.adriandilov1994.ui.driver;

import io.github.adriandilov1994.ui.config.Settings;
import java.util.Map;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * Starts a new browser. Selenium Manager (built into Selenium) finds or downloads the matching driver, so
 * there is no chromedriver to install by hand.
 */
public final class DriverFactory {

    private static final String WINDOW_SIZE = "1400,1000";

    private DriverFactory() {}

    public static WebDriver create(Settings settings) {
        WebDriver driver = switch (settings.browser()) {
            case "chrome" -> new ChromeDriver(chromeOptions(settings));
            case "firefox" -> new FirefoxDriver(firefoxOptions(settings));
            case "edge" -> new EdgeDriver(edgeOptions(settings));
            default ->
                throw new IllegalStateException(
                        "Unknown BROWSER '" + settings.browser() + "'. Use chrome, firefox or edge.");
        };
        // No implicit wait: every wait is explicit (WebDriverWait / Awaitility), so it is visible in the code.
        driver.manage().timeouts().pageLoadTimeout(settings.timeout().multipliedBy(3));
        return driver;
    }

    private static ChromeOptions chromeOptions(Settings settings) {
        ChromeOptions options = new ChromeOptions();
        if (settings.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=" + WINDOW_SIZE);
        // Chrome's password manager would pop up "Change your password" (the demo password is in a known
        // leak list) and cover the page. Turn it off.
        options.setExperimentalOption(
                "prefs",
                Map.of(
                        "credentials_enable_service", false,
                        "profile.password_manager_enabled", false,
                        "profile.password_manager_leak_detection", false));
        if ("root".equals(System.getProperty("user.name"))) {
            options.addArguments("--no-sandbox"); // Chrome refuses to start as root (Docker) without it
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions(Settings settings) {
        FirefoxOptions options = new FirefoxOptions();
        if (settings.headless()) {
            options.addArguments("-headless");
        }
        String[] size = WINDOW_SIZE.split(",");
        options.addArguments("--width=" + size[0], "--height=" + size[1]);
        return options;
    }

    private static EdgeOptions edgeOptions(Settings settings) {
        EdgeOptions options = new EdgeOptions();
        if (settings.headless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=" + WINDOW_SIZE);
        return options;
    }
}
