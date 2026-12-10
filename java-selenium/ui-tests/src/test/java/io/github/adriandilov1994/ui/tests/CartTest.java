package io.github.adriandilov1994.ui.tests;

import static io.github.adriandilov1994.ui.support.Eventually.eventually;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.ui.data.Product;
import io.github.adriandilov1994.ui.pages.CartPage;
import io.github.adriandilov1994.ui.pages.InventoryPage;
import io.github.adriandilov1994.ui.pages.components.ProductCard;
import io.qameta.allure.Feature;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** The cart: what is added through the UI is what the cart shows, and it survives a reload. */
@Feature("Cart")
class CartTest extends UiTest {

    @Test
    void cartShowsTheAddedProductsAndRemovingWorks(InventoryPage inventory) {
        List<Product> chosen = List.of(Product.BACKPACK, Product.ONESIE);
        Map<String, BigDecimal> prices = new LinkedHashMap<>();
        chosen.forEach(product ->
                prices.put(product.title(), inventory.product(product.title()).price()));
        inventory.addToCart(prices.keySet().toArray(String[]::new));

        CartPage cart = inventory.header().openCart();

        eventually(() -> assertThat(cart.itemNames()).containsExactlyElementsOf(prices.keySet()));
        prices.forEach((title, price) -> {
            ProductCard item = cart.product(title);
            assertThat(item.quantity()).isEqualTo("1");
            assertThat(item.price()).as("%s: price in the cart", title).isEqualByComparingTo(price);
        });

        cart.remove(Product.BACKPACK.title());
        eventually(() -> assertThat(cart.itemNames()).containsExactly(Product.ONESIE.title()));
        eventually(() -> assertThat(cart.header().cartBadge()).isEqualTo("1"));

        cart.driver().navigate().refresh();
        cart.waitUntilLoaded();
        eventually(() -> assertThat(cart.itemNames()).containsExactly(Product.ONESIE.title()));
    }
}
