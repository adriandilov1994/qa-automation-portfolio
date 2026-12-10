package io.github.adriandilov1994.ui.pages;

import io.github.adriandilov1994.ui.utils.Money;
import io.qameta.allure.Allure;
import java.math.BigDecimal;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Checkout step 2: the items, the sums and the Finish button. */
public class CheckoutOverviewPage extends AppPage<CheckoutOverviewPage> {

    private static final By ITEM_NAMES = Ui.testId("inventory-item-name");
    private static final By SUBTOTAL = Ui.testId("subtotal-label");
    private static final By TAX = Ui.testId("tax-label");
    private static final By TOTAL = Ui.testId("total-label");
    private static final By FINISH_BUTTON = Ui.testId("finish");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver, "/checkout-step-two.html", FINISH_BUTTON);
    }

    public List<String> itemNames() {
        return ui.texts(ITEM_NAMES);
    }

    public BigDecimal subtotal() {
        return Money.parse(ui.text(SUBTOTAL));
    }

    public BigDecimal tax() {
        return Money.parse(ui.text(TAX));
    }

    public BigDecimal total() {
        return Money.parse(ui.text(TOTAL));
    }

    public CheckoutCompletePage finish() {
        return Allure.step("Finish the order", () -> {
            ui.click(FINISH_BUTTON);
            return new CheckoutCompletePage(driver()).waitUntilLoaded();
        });
    }
}
