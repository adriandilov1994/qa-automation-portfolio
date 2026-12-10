package io.github.adriandilov1994.ui.pages.components;

import io.github.adriandilov1994.ui.pages.CartPage;
import io.github.adriandilov1994.ui.pages.LoginPage;
import io.github.adriandilov1994.ui.pages.Ui;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;

/** The header on every page behind the login: menu (burger) and cart icon. */
public class Header {

    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By LOGOUT_LINK = Ui.testId("logout-sidebar-link");
    private static final By CART_LINK = Ui.testId("shopping-cart-link");
    // Only present when the cart is not empty; an empty cart has no badge at all.
    private static final By CART_BADGE = Ui.testId("shopping-cart-badge");

    private final Ui ui;

    public Header(Ui ui) {
        this.ui = ui;
    }

    public LoginPage logout() {
        return Allure.step("Log out", () -> {
            ui.click(MENU_BUTTON);
            // No wait for the menu animation: click() retries until the link can really be clicked.
            ui.click(LOGOUT_LINK);
            return new LoginPage(ui.driver()).waitUntilLoaded();
        });
    }

    public CartPage openCart() {
        return Allure.step("Open the cart", () -> {
            ui.click(CART_LINK);
            return new CartPage(ui.driver()).waitUntilLoaded();
        });
    }

    public boolean isCartBadgeShown() {
        return ui.isShown(CART_BADGE);
    }

    /** The number on the cart icon, or "" when there is no badge (empty cart). */
    public String cartBadge() {
        return ui.texts(CART_BADGE).stream().findFirst().orElse("");
    }
}
