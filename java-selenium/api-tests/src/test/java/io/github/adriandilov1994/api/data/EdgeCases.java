package io.github.adriandilov1994.api.data;

import static org.junit.jupiter.api.Named.named;

import java.util.stream.Stream;
import org.junit.jupiter.api.Named;

/**
 * Edge-case values for parameterized tests. Each list was checked against the real API.
 *
 * <p>Keeping them here (and not inside the tests) means the test reads as "for every invalid id, expect
 * 400", without a wall of values, and Authors and Books tests share the same lists. They are public static
 * methods, so a test points at them with {@code @MethodSource("...data.EdgeCases#invalidIds")}.
 */
public final class EdgeCases {

    private EdgeCases() {}

    /** Valid format, but nothing has this id: 404 Not Found. */
    public static Stream<Object> notFoundIds() {
        return Stream.of(0, -1, Ids.INT32_MAX);
    }

    /** The API can't even read it as an int32: 400 Bad Request. */
    public static Stream<Object> invalidIds() {
        return Stream.of("abc", "1.5", (long) Ids.INT32_MAX + 1);
    }

    /**
     * Unusual but allowed names: the API must store and return them unchanged. Named, so every case has a
     * readable name in the report.
     */
    public static Stream<Named<String>> edgeCaseNames() {
        return Stream.of(
                named("empty", ""),
                named("single char", "A"),
                named("cyrillic", "Иван"),
                named("apostrophe", "O'Brien"),
                named("hyphen", "Anne-Marie"),
                named("255 chars", "x".repeat(255)));
    }
}
