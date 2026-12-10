package io.github.adriandilov1994.ui.pages;

import io.github.adriandilov1994.ui.data.Customer;
import io.qameta.allure.Allure;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Checkout step 1: the customer's name and postal code. */
public class CheckoutInfoPage extends AppPage<CheckoutInfoPage> {

    public static final String PATH = "/checkout-step-one.html";

    private static final By FIRST_NAME = Ui.testId("firstName");
    private static final By LAST_NAME = Ui.testId("lastName");
    private static final By POSTAL_CODE = Ui.testId("postalCode");
    private static final By CONTINUE_BUTTON = Ui.testId("continue");
    private static final By ERROR_MESSAGE = Ui.testId("error");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver, PATH, CONTINUE_BUTTON);
    }

    /** Fill in and submit. For tests that expect a validation error. */
    public void submitForm(Customer customer) {
        Allure.step(
                "Submit customer details: \"%s\", \"%s\", \"%s\""
                        .formatted(customer.firstName(), customer.lastName(), customer.postalCode()),
                () -> {
                    ui.type(FIRST_NAME, customer.firstName());
                    ui.type(LAST_NAME, customer.lastName());
                    ui.type(POSTAL_CODE, customer.postalCode());
                    ui.click(CONTINUE_BUTTON);
                });
    }

    public CheckoutOverviewPage continueToOverview(Customer customer) {
        submitForm(customer);
        return new CheckoutOverviewPage(driver()).waitUntilLoaded();
    }

    /** The validation error, or "" if there is none. */
    public String errorMessage() {
        return ui.texts(ERROR_MESSAGE).stream().findFirst().orElse("");
    }
}
