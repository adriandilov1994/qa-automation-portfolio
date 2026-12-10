package io.github.adriandilov1994.ui.utils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Turns prices shown on the page into numbers. */
public final class Money {

    private static final Pattern AMOUNT = Pattern.compile("\\$(\\d+(?:\\.\\d{1,2})?)");

    private Money() {}

    /**
     * "$29.99" or "Item total: $29.99" -> 29.99.
     *
     * <p>BigDecimal, not double: 0.1 + 0.2 == 0.30000000000000004 as double, so sums of prices would not match.
     */
    public static BigDecimal parse(String text) {
        Matcher matcher = AMOUNT.matcher(text);
        if (!matcher.find()) {
            throw new IllegalArgumentException("No $ amount in '" + text + "'");
        }
        return new BigDecimal(matcher.group(1));
    }
}
