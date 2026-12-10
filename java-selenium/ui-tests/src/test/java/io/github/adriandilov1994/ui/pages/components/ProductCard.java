package io.github.adriandilov1994.ui.pages.components;

import io.github.adriandilov1994.ui.pages.ProductPage;
import io.github.adriandilov1994.ui.pages.Ui;
import io.github.adriandilov1994.ui.utils.Money;
import io.qameta.allure.Allure;
import java.math.BigDecimal;
import org.openqa.selenium.By;
import org.openqa.selenium.support.pagefactory.ByChained;

/**
 * One product: in the list, on the details page, in the cart and on the checkout overview.
 *
 * <p>It knows the locator of the product's root element and searches every child only inside it. That is
 * why the same class works on four pages: the button is found by its text ("Add to cart" / "Remove") inside
 * this card, not by its data-test value, which differs per page.
 */
public class ProductCard {

    private static final By ITEM = Ui.testId("inventory-item");
    private static final By NAME = Ui.testId("inventory-item-name");
    private static final By DESCRIPTION = Ui.testId("inventory-item-desc");
    private static final By PRICE = Ui.testId("inventory-item-price");
    private static final By QUANTITY = Ui.testId("item-quantity"); // only in the cart and the overview
    private static final By ADD_BUTTON = By.xpath(".//button[normalize-space()='Add to cart']");
    private static final By REMOVE_BUTTON = By.xpath(".//button[normalize-space()='Remove']");

    private final Ui ui;
    private final By root;

    public ProductCard(Ui ui, By root) {
        this.ui = ui;
        this.root = root;
    }

    /** The only product on the page (the details page). */
    public static ProductCard single(Ui ui) {
        return new ProductCard(ui, ITEM);
    }

    /**
     * The product whose name is exactly {@code name}. The name is matched only in the name element, so a
     * description that mentions another product can never select the wrong card.
     */
    public static ProductCard withName(Ui ui, String name) {
        return new ProductCard(
                ui,
                By.xpath("//*[@data-test='inventory-item'][.//*[@data-test='inventory-item-name']"
                        + "[normalize-space()=" + xpathLiteral(name) + "]]"));
    }

    public String name() {
        return ui.text(inside(NAME));
    }

    public String description() {
        return ui.text(inside(DESCRIPTION));
    }

    public BigDecimal price() {
        return Money.parse(ui.text(inside(PRICE)));
    }

    public String quantity() {
        return ui.text(inside(QUANTITY));
    }

    public void addToCart() {
        ui.click(inside(ADD_BUTTON));
    }

    public void remove() {
        ui.click(inside(REMOVE_BUTTON));
    }

    public boolean isAddButtonShown() {
        return ui.isShown(inside(ADD_BUTTON));
    }

    public boolean isRemoveButtonShown() {
        return ui.isShown(inside(REMOVE_BUTTON));
    }

    public ProductPage openDetails() {
        return Allure.step("Open the product details", () -> {
            ui.click(inside(NAME));
            return new ProductPage(ui.driver()).waitUntilLoaded();
        });
    }

    /** A child of this product: found inside the root element, again on every use. */
    private By inside(By child) {
        return new ByChained(root, child);
    }

    /** The text as an XPath string literal, also when it contains a quote ("O'Brien"). */
    private static String xpathLiteral(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        }
        return "concat('" + text.replace("'", "', \"'\", '") + "')";
    }
}
