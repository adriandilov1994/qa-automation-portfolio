package io.github.adriandilov1994.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** The confirmation after Finish. */
public class CheckoutCompletePage extends AppPage<CheckoutCompletePage> {

    private static final By CONFIRMATION_HEADER = Ui.testId("complete-header");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver, "/checkout-complete.html", CONFIRMATION_HEADER);
    }

    public String confirmationHeader() {
        return ui.text(CONFIRMATION_HEADER);
    }
}
