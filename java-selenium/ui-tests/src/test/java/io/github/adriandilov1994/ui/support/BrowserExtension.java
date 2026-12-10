package io.github.adriandilov1994.ui.support;

import io.github.adriandilov1994.ui.config.Settings;
import io.github.adriandilov1994.ui.data.Product;
import io.github.adriandilov1994.ui.driver.DriverFactory;
import io.github.adriandilov1994.ui.pages.CartPage;
import io.github.adriandilov1994.ui.pages.InventoryPage;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * Gives every test a new, isolated browser, and puts the test straight where it needs to start. A test asks
 * for it by its parameters (the JUnit way of fixtures):
 *
 * <ul>
 *   <li>{@code WebDriver driver}: a new browser, not logged in;
 *   <li>{@code InventoryPage inventory}: logged in, on the product list;
 *   <li>{@code CartPage cart}: logged in, on the cart, with products in it (see {@link CartWith}).
 * </ul>
 *
 * <p>After a failed test it attaches a screenshot and the page's HTML to the Allure report (and saves the
 * screenshot to target/screenshots), then closes the browser.
 */
public class BrowserExtension implements ParameterResolver, AfterTestExecutionCallback, AfterEachCallback {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(BrowserExtension.class);
    private static final String DRIVER = "driver";
    private static final List<Product> DEFAULT_CART = List.of(Product.BACKPACK, Product.BIKE_LIGHT);

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        Class<?> type = parameter.getParameter().getType();
        return type == WebDriver.class || type == InventoryPage.class || type == CartPage.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        Class<?> type = parameter.getParameter().getType();
        WebDriver driver = driver(context);
        if (type == WebDriver.class) {
            return driver;
        }
        InventoryPage inventory = loggedInInventory(driver);
        if (type == InventoryPage.class) {
            return inventory;
        }
        List<Product> products = context.getTestMethod()
                .map(method -> method.getAnnotation(CartWith.class))
                .map(annotation -> Arrays.asList(annotation.value()))
                .orElse(DEFAULT_CART);
        return cartWith(inventory, products);
    }

    /** One browser per test, started on first use. */
    private static WebDriver driver(ExtensionContext context) {
        return context.getStore(NAMESPACE)
                .getOrComputeIfAbsent(DRIVER, key -> DriverFactory.create(Settings.get()), WebDriver.class);
    }

    private static InventoryPage loggedInInventory(WebDriver driver) {
        LoginSession.restoreInto(driver);
        return new InventoryPage(driver).open().waitUntilLoaded();
    }

    /**
     * The cart is filled by writing saucedemo's own localStorage entry, not by clicking "Add to cart": the UI
     * is used for what a test checks, and setup takes the shortest reliable way. Trade-off: this depends on
     * how the site stores the cart; the cart tests check adding through the UI.
     */
    private static CartPage cartWith(InventoryPage inventory, List<Product> products) {
        String titles = products.stream().map(Product::title).collect(Collectors.joining(", "));
        String ids =
                products.stream().map(product -> String.valueOf(product.id())).collect(Collectors.joining(","));
        return Allure.step("Put in the cart (via localStorage): " + titles, () -> {
            ((JavascriptExecutor) inventory.driver())
                    .executeScript("localStorage.setItem('cart-contents', JSON.stringify([" + ids + "]))");
            return new CartPage(inventory.driver()).open().waitUntilLoaded();
        });
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        WebDriver driver = context.getStore(NAMESPACE).get(DRIVER, WebDriver.class);
        if (driver == null || context.getExecutionException().isEmpty()) {
            return;
        }
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.attachment(
                    "Screenshot",
                    "image/png",
                    new ByteArrayInputStream(screenshot),
                    AttachmentOptions.withFileExtension("png"));
            Allure.attachment(
                    "Page HTML",
                    "text/html",
                    new ByteArrayInputStream(driver.getPageSource().getBytes(StandardCharsets.UTF_8)),
                    AttachmentOptions.withFileExtension("html"));
            Path file = Path.of("target", "screenshots", context.getUniqueId().replaceAll("[^\\w.-]+", "_") + ".png");
            Files.createDirectories(file.getParent());
            Files.write(file, screenshot);
        } catch (RuntimeException | IOException e) {
            // The browser may already be gone (that may be why the test failed); the failure itself is reported.
            System.err.println("Could not save the screenshot: " + e.getMessage());
        }
    }

    @Override
    public void afterEach(ExtensionContext context) {
        WebDriver driver = context.getStore(NAMESPACE).remove(DRIVER, WebDriver.class);
        if (driver != null) {
            driver.quit();
        }
    }
}
