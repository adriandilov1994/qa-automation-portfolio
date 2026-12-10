package io.github.adriandilov1994.ui.pages;

import io.github.adriandilov1994.ui.config.Settings;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * The few browser interactions every page and component uses, each with an explicit wait.
 *
 * <p>Elements are always found again by their locator ({@link By}) right before they are used, never kept:
 * the site is a React app that redraws elements, and a kept element would go stale.
 */
public class Ui {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public Ui(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Settings.get().timeout());
        // Retried until the timeout instead of failing at once: the element was redrawn or is still moving.
        wait.ignoring(StaleElementReferenceException.class).ignoring(ElementClickInterceptedException.class);
    }

    public WebDriver driver() {
        return driver;
    }

    public WebDriverWait await() {
        return wait;
    }

    /** Waits until the element is visible and enabled, then clicks it. */
    public void click(By locator) {
        wait.until(d -> {
            WebElement element = d.findElement(locator);
            if (!element.isDisplayed() || !element.isEnabled()) {
                return false;
            }
            element.click(); // a click that something covers (e.g. a menu still sliding in) is retried
            return true;
        });
    }

    /** Waits until the field is visible, clears it and types the text. */
    public void type(By locator, String text) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        field.clear();
        field.sendKeys(text);
    }

    /** The visible text of the element, after waiting until it is visible. */
    public String text(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator))
                .getText();
    }

    /** The texts of all elements that match, in page order. No wait: an empty list is a valid answer. */
    public List<String> texts(By locator) {
        return driver.findElements(locator).stream().map(WebElement::getText).toList();
    }

    /** Whether the element is on the page and visible right now. No wait. */
    public boolean isShown(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    public int count(By locator) {
        return driver.findElements(locator).size();
    }

    public void waitUntilVisible(By locator) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Saucedemo marks its elements with data-test="..."; this is the locator for one. */
    public static By testId(String value) {
        return By.cssSelector("[data-test='" + value + "']");
    }
}
