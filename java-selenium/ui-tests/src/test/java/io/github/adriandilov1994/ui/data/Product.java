package io.github.adriandilov1994.ui.data;

/**
 * Products of the demo shop: the id saucedemo uses internally and the name shown on the page.
 *
 * <p>Prices are left out on purpose: tests compare the price on one page with the price on another, so a
 * price change on the site does not break them.
 */
public enum Product {
    BACKPACK(4, "Sauce Labs Backpack"),
    BIKE_LIGHT(0, "Sauce Labs Bike Light"),
    BOLT_T_SHIRT(1, "Sauce Labs Bolt T-Shirt"),
    FLEECE_JACKET(5, "Sauce Labs Fleece Jacket"),
    ONESIE(2, "Sauce Labs Onesie"),
    RED_T_SHIRT(3, "Test.allTheThings() T-Shirt (Red)");

    private final int id;
    private final String title;

    Product(int id, String title) {
        this.id = id;
        this.title = title;
    }

    public int id() {
        return id;
    }

    public String title() {
        return title;
    }
}
