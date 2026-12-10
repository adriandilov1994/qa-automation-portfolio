package io.github.adriandilov1994.ui.pages;

import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage<LoginPage> {

    private static final By USERNAME = Ui.testId("username");
    private static final By PASSWORD = Ui.testId("password");
    private static final By LOGIN_BUTTON = Ui.testId("login-button");
    private static final By ERROR_MESSAGE = Ui.testId("error");

    public LoginPage(WebDriver driver) {
        super(driver, "/", LOGIN_BUTTON);
    }

    /** Fill in and submit the form. For tests that expect the login to fail. */
    public void submitCredentials(String username, String password) {
        Allure.step("Submit the login form as \"" + username + "\"", () -> {
            ui.type(USERNAME, username);
            ui.type(PASSWORD, password);
            ui.click(LOGIN_BUTTON);
        });
    }

    /** Log in a user who is expected to get in. */
    public InventoryPage login(String username, String password) {
        return Allure.step("Log in as \"" + username + "\"", () -> {
            submitCredentials(username, password);
            return new InventoryPage(driver()).waitUntilLoaded();
        });
    }

    public boolean isLoginButtonShown() {
        return ui.isShown(LOGIN_BUTTON);
    }

    /** The error under the form, or "" if there is none. */
    public String errorMessage() {
        return ui.texts(ERROR_MESSAGE).stream().findFirst().orElse("");
    }
}
