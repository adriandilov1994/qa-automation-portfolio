package io.github.adriandilov1994.ui.tests;

import static io.github.adriandilov1994.ui.support.Eventually.eventually;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.ui.data.Product;
import io.github.adriandilov1994.ui.pages.InventoryPage;
import io.github.adriandilov1994.ui.pages.SortOption;
import io.github.adriandilov1994.ui.pages.components.ProductCard;
import io.qameta.allure.Feature;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** The product list: sorting, adding to the cart, product details. */
@Feature("Product list")
class InventoryTest extends UiTest {

    @ParameterizedTest(name = "{0}")
    @EnumSource(
            value = SortOption.class,
            names = {"NAME_Z_TO_A", "PRICE_LOW_TO_HIGH", "PRICE_HIGH_TO_LOW"})
    void sortingOrdersTheProducts(SortOption option, InventoryPage inventory) {
        // The expected order is computed from what the page shows, not hardcoded: new products don't break it.
        List<String> names = inventory.itemNames();
        List<BigDecimal> prices = inventory.itemPrices();

        inventory.sortBy(option);

        switch (option) {
            case NAME_Z_TO_A -> {
                List<String> expected =
                        names.stream().sorted(Comparator.reverseOrder()).toList();
                eventually(() -> assertThat(inventory.itemNames()).isEqualTo(expected));
            }
            // Prices only: two products with the same price may come in either order.
            case PRICE_LOW_TO_HIGH -> {
                List<BigDecimal> expected = prices.stream().sorted().toList();
                eventually(() -> assertThat(inventory.itemPrices()).isEqualTo(expected));
            }
            case PRICE_HIGH_TO_LOW -> {
                List<BigDecimal> expected =
                        prices.stream().sorted(Comparator.reverseOrder()).toList();
                eventually(() -> assertThat(inventory.itemPrices()).isEqualTo(expected));
            }
            default -> throw new IllegalArgumentException("Not covered: " + option);
        }
    }

    @Test
    @Tag("smoke")
    void addAndRemoveFromTheListUpdatesTheCartBadge(InventoryPage inventory) {
        ProductCard backpack = inventory.product(Product.BACKPACK.title());
        ProductCard onesie = inventory.product(Product.ONESIE.title());

        backpack.addToCart();
        onesie.addToCart();
        eventually(() -> assertThat(inventory.header().cartBadge()).isEqualTo("2"));
        assertThat(backpack.isRemoveButtonShown()).isTrue();
        assertThat(onesie.isRemoveButtonShown()).isTrue();

        backpack.remove();
        eventually(() -> assertThat(inventory.header().cartBadge()).isEqualTo("1"));
        assertThat(backpack.isAddButtonShown()).isTrue();

        onesie.remove();
        // An empty cart shows no badge, not "0".
        eventually(() -> assertThat(inventory.header().isCartBadgeShown()).isFalse());
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(Product.class)
    void productDetailsMatchTheList(Product product, InventoryPage inventory) {
        ProductCard card = inventory.product(product.title());
        String description = card.description();
        BigDecimal price = card.price();

        ProductCard details = card.openDetails().product();

        assertThat(details.name()).isEqualTo(product.title());
        assertThat(details.description()).isEqualTo(description);
        assertThat(details.price()).isEqualByComparingTo(price);
    }
}
