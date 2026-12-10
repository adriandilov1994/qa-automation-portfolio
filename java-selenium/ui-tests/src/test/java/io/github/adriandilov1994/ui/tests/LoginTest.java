package io.github.adriandilov1994.ui.tests;

import static io.github.adriandilov1994.ui.support.Eventually.eventually;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Named.named;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import io.github.adriandilov1994.ui.data.User;
import io.github.adriandilov1994.ui.pages.AppPage;
import io.github.adriandilov1994.ui.pages.CartPage;
import io.github.adriandilov1994.ui.pages.CheckoutInfoPage;
import io.github.adriandilov1994.ui.pages.InventoryPage;
import io.github.adriandilov1994.ui.pages.LoginPage;
import io.qameta.allure.Feature;
import java.util.function.Function;
import java.util.stream.Stream;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.WebDriver;

/** Login, logout and access to pages behind the login. */
@Feature("Login")
class LoginTest extends UiTest {

    @Test
    @Tag("smoke")
    void loginWithValidCredentialsOpensInventory(WebDriver driver) {
        InventoryPage inventory = new LoginPage(driver).open().login(settings.username(), settings.password());

        assertThat(driver.getCurrentUrl()).endsWith(InventoryPage.PATH);
        assertThat(inventory.title()).isEqualTo("Products");
        assertThat(inventory.itemCount()).isPositive();
    }

    /** {@code null} password = the real one; the case is about something else (e.g. a locked user). */
    static Stream<Arguments> refusedLogins() {
        return Stream.of(
                arguments(
                        named("locked-out user", User.LOCKED_OUT.username()),
                        null,
                        "Sorry, this user has been locked out."),
                arguments(
                        named("wrong password", User.STANDARD.username()),
                        "wrong_password",
                        "Username and password do not match"),
                arguments(named("empty username", ""), null, "Username is required"),
                arguments(named("empty password", User.STANDARD.username()), "", "Password is required"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("refusedLogins")
    void loginIsRefusedWithAClearError(String username, String password, String expectedError, WebDriver driver) {
        LoginPage loginPage = new LoginPage(driver).open();

        loginPage.submitCredentials(username, password == null ? settings.password() : password);

        eventually(() -> assertThat(loginPage.errorMessage()).contains(expectedError));
        assertThat(driver.getCurrentUrl()).doesNotContain(InventoryPage.PATH);
    }

    static Stream<Named<Function<WebDriver, AppPage<?>>>> protectedPages() {
        return Stream.of(
                named(InventoryPage.PATH, InventoryPage::new),
                named(CartPage.PATH, CartPage::new),
                named(CheckoutInfoPage.PATH, CheckoutInfoPage::new));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("protectedPages")
    void pagesBehindLoginCannotBeOpenedWithoutLoggingIn(Function<WebDriver, AppPage<?>> page, WebDriver driver) {
        AppPage<?> protectedPage = page.apply(driver);

        protectedPage.open();

        LoginPage loginPage = new LoginPage(driver);
        eventually(() -> assertThat(loginPage.isLoginButtonShown()).isTrue());
        assertThat(loginPage.errorMessage())
                .isEqualTo("Epic sadface: You can only access '" + protectedPage.path() + "' when you are logged in.");
    }

    @Test
    void logoutEndsTheSession(InventoryPage inventory) {
        LoginPage loginPage = inventory.header().logout();
        assertThat(loginPage.isLoginButtonShown()).isTrue();

        // The browser's Back button must not bring the user back into the shop.
        inventory.driver().navigate().back();

        eventually(() -> assertThat(loginPage.errorMessage())
                .isEqualTo("Epic sadface: You can only access '" + InventoryPage.PATH + "' when you are logged in."));
        assertThat(inventory.itemCount()).isZero();
    }
}
