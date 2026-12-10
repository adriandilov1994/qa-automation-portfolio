package io.github.adriandilov1994.ui.pages;

import io.github.adriandilov1994.ui.pages.components.ProductCard;
import io.qameta.allure.Allure;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends AppPage<CartPage> {

    public static final String PATH = "/cart.html";

    private static final By ITEM_NAMES = Ui.testId("inventory-item-name");
    private static final By CHECKOUT_BUTTON = Ui.testId("checkout");

    public CartPage(WebDriver driver) {
        super(driver, PATH, CHECKOUT_BUTTON);
    }

    public ProductCard product(String name) {
        return ProductCard.withName(ui, name);
    }

    /** Names of the products in the cart, in page order. */
    public List<String> itemNames() {
        return ui.texts(ITEM_NAMES);
    }

    public void remove(String name) {
        Allure.step("Remove " + name + " from the cart", () -> product(name).remove());
    }

    public CheckoutInfoPage checkout() {
        return Allure.step("Go to checkout", () -> {
            ui.click(CHECKOUT_BUTTON);
            return new CheckoutInfoPage(driver()).waitUntilLoaded();
        });
    }
}
