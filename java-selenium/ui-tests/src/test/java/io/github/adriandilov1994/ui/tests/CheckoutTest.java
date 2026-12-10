package io.github.adriandilov1994.ui.tests;

import static io.github.adriandilov1994.ui.support.Eventually.eventually;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.ui.data.Customer;
import io.github.adriandilov1994.ui.pages.CartPage;
import io.github.adriandilov1994.ui.pages.CheckoutCompletePage;
import io.github.adriandilov1994.ui.pages.CheckoutInfoPage;
import io.github.adriandilov1994.ui.pages.CheckoutOverviewPage;
import io.qameta.allure.Feature;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Checkout: the full purchase and the required fields of the form. */
@Feature("Checkout")
class CheckoutTest extends UiTest {

    /** Observed on saucedemo (e.g. $29.99 -> tax $2.40). Not documented anywhere: confirm with the PO. */
    private static final BigDecimal TAX_RATE = new BigDecimal("0.08");

    @Test
    @Tag("smoke")
    void checkoutCompletesAnOrderWithCorrectTotals(CartPage cart) {
        List<String> names = cart.itemNames();
        BigDecimal itemsSum =
                names.stream().map(name -> cart.product(name).price()).reduce(BigDecimal.ZERO, BigDecimal::add);

        CheckoutOverviewPage overview = cart.checkout().continueToOverview(Customer.random());

        assertThat(overview.itemNames()).isEqualTo(names);
        assertThat(overview.subtotal()).isEqualByComparingTo(itemsSum);
        assertThat(overview.tax())
                .isEqualByComparingTo(overview.subtotal().multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP));
        assertThat(overview.total()).isEqualByComparingTo(overview.subtotal().add(overview.tax()));

        CheckoutCompletePage complete = overview.finish();

        assertThat(complete.confirmationHeader()).isEqualTo("Thank you for your order!");
        // The cart is emptied after the order.
        eventually(() -> assertThat(complete.header().isCartBadgeShown()).isFalse());
    }

    @ParameterizedTest(name = "{0} empty")
    @CsvSource({
        "firstName,  Error: First Name is required",
        "lastName,   Error: Last Name is required",
        "postalCode, Error: Postal Code is required"
    })
    void checkoutFormRequiresEveryField(String emptyField, String expectedError, CartPage cart) {
        CheckoutInfoPage info = cart.checkout();

        info.submitForm(Customer.random().without(emptyField));

        eventually(() -> assertThat(info.errorMessage()).isEqualTo(expectedError));
        assertThat(info.driver().getCurrentUrl()).endsWith(CheckoutInfoPage.PATH);
    }
}
