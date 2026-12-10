package io.github.adriandilov1994.ui.pages;

import io.github.adriandilov1994.ui.pages.components.ProductCard;
import io.github.adriandilov1994.ui.utils.Money;
import io.qameta.allure.Allure;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

/** The product list, the first page after login. */
public class InventoryPage extends AppPage<InventoryPage> {

    public static final String PATH = "/inventory.html";

    private static final By SORT_DROPDOWN = Ui.testId("product-sort-container");
    private static final By ITEMS = Ui.testId("inventory-item");
    private static final By ITEM_NAMES = Ui.testId("inventory-item-name");
    private static final By ITEM_PRICES = Ui.testId("inventory-item-price");

    public InventoryPage(WebDriver driver) {
        super(driver, PATH, SORT_DROPDOWN);
    }

    /** The card of the product with exactly this name. */
    public ProductCard product(String name) {
        return ProductCard.withName(ui, name);
    }

    public void addToCart(String... names) {
        Allure.step("Add to the cart: " + String.join(", ", names), () -> {
            for (String name : names) {
                product(name).addToCart();
            }
        });
    }

    public void sortBy(SortOption option) {
        Allure.step(
                "Sort the products: " + option,
                () -> new Select(ui.driver().findElement(SORT_DROPDOWN)).selectByValue(option.value()));
    }

    public ProductPage openProduct(String name) {
        return Allure.step("Open the details of " + name, () -> product(name).openDetails());
    }

    /** All product names, in page order. */
    public List<String> itemNames() {
        return ui.texts(ITEM_NAMES);
    }

    /** All prices, in page order. */
    public List<BigDecimal> itemPrices() {
        return ui.texts(ITEM_PRICES).stream().map(Money::parse).toList();
    }

    public int itemCount() {
        return ui.count(ITEMS);
    }
}
