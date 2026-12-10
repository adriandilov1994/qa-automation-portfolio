package io.github.adriandilov1994.ui.data;

import java.util.concurrent.ThreadLocalRandom;

/** What the checkout form asks for. */
public record Customer(String firstName, String lastName, String postalCode) {

    /** A new customer for every call, so no test depends on fixed data (and parallel tests never collide). */
    public static Customer random() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        StringBuilder suffix = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            suffix.append((char) ('a' + random.nextInt(26)));
        }
        return new Customer("Test" + suffix, "User" + suffix, String.valueOf(random.nextInt(1000, 10_000)));
    }

    /** The same customer with one field left empty, for the required-field checks. */
    public Customer without(String field) {
        return switch (field) {
            case "firstName" -> new Customer("", lastName, postalCode);
            case "lastName" -> new Customer(firstName, "", postalCode);
            case "postalCode" -> new Customer(firstName, lastName, "");
            default -> throw new IllegalArgumentException("Unknown field: " + field);
        };
    }
}
