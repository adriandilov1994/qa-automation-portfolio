package io.github.adriandilov1994.ui.pages;

import io.github.adriandilov1994.ui.pages.components.ProductCard;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Details of one product (inventory-item.html?id=N). */
public class ProductPage extends AppPage<ProductPage> {

    private static final By BACK_BUTTON = Ui.testId("back-to-products");

    public ProductPage(WebDriver driver) {
        super(driver, "/inventory-item.html", BACK_BUTTON);
    }

    /** The details use the same data-test values as a card in the list, so the component is reused. */
    public ProductCard product() {
        return ProductCard.single(ui);
    }

    public InventoryPage backToProducts() {
        return Allure.step("Back to the products", () -> {
            ui.click(BACK_BUTTON);
            return new InventoryPage(driver()).waitUntilLoaded();
        });
    }
}
