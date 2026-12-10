package io.github.adriandilov1994.ui.pages;

import io.github.adriandilov1994.ui.config.Settings;
import io.qameta.allure.Allure;
import java.util.regex.Pattern;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Base of all pages. {@code P} is the page class itself, so {@code open()} and {@code waitUntilLoaded()}
 * return the concrete page and a test can chain {@code new InventoryPage(driver).open().addToCart(...)}.
 *
 * <p>Rules for every page object in this project:
 *
 * <ul>
 *   <li>Locators are {@link By} constants: they describe how to find an element, and the element is found
 *       again every time it is used, so it is never stale.
 *   <li>Methods are user actions ("add to cart", "checkout"), not clicks on CSS selectors.
 *   <li>An action that leads to another page returns that page's object, and waits until that page is
 *       shown ({@link #waitUntilLoaded()}), so the next step never runs against the old one.
 *   <li>No assertions here. The page says HOW to reach things; the test decides WHAT is correct.
 *   <li>User actions are Allure steps ({@code Allure.step("...", () -> ...)}), so the report reads like a
 *       manual test case. The step names are written by hand, so the password never appears in the report.
 * </ul>
 */
public abstract class BasePage<P extends BasePage<P>> {

    protected final Ui ui;
    private final String path;
    private final By loadedMarker;

    /**
     * @param path the page's URL relative to the base URL, e.g. "/inventory.html"
     * @param loadedMarker an element only this page has (not the page we come from)
     */
    protected BasePage(WebDriver driver, String path, By loadedMarker) {
        this.ui = new Ui(driver);
        this.path = path;
        this.loadedMarker = loadedMarker;
    }

    public String path() {
        return path;
    }

    public WebDriver driver() {
        return ui.driver();
    }

    /** Go straight to this page by its URL (the base URL comes from the settings). */
    public P open() {
        Allure.step("Open " + path, () -> ui.driver().get(Settings.get().baseUrl() + path));
        return self();
    }

    /**
     * Wait until the browser shows this page.
     *
     * <p>The URL alone is not enough: saucedemo is a single-page (React) app, it changes the URL first and
     * draws the new page a moment later. So we also wait for an element that only this page has.
     */
    public P waitUntilLoaded() {
        ui.await().until(ExpectedConditions.urlMatches(Pattern.quote(path) + "(\\?.*)?$"));
        ui.waitUntilVisible(loadedMarker);
        return self();
    }

    @SuppressWarnings("unchecked")
    private P self() {
        return (P) this;
    }
}
