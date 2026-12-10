package io.github.adriandilov1994.ui.support;

import io.github.adriandilov1994.ui.data.Product;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The products a {@code CartPage} parameter starts with. Without it: the backpack and the bike light.
 *
 * <pre>{@code
 * @Test
 * @CartWith(Product.ONESIE)
 * void someTest(CartPage cart) { ... }
 * }</pre>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface CartWith {
    Product[] value();
}
