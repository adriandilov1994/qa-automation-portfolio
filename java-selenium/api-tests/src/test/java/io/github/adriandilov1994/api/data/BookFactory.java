package io.github.adriandilov1994.api.data;

import io.github.adriandilov1994.api.models.Book;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;
import net.datafaker.Faker;

/** One call gives a valid, random book for a test, with the id the test passes. */
public final class BookFactory {

    private static final Faker FAKER = new Faker();

    private BookFactory() {}

    public static Book build(int bookId) {
        OffsetDateTime publishDate = FAKER.timeAndDate()
                .past(365 * 30, java.util.concurrent.TimeUnit.DAYS)
                .atOffset(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.SECONDS);
        return new Book(
                bookId,
                FAKER.book().title(),
                FAKER.lorem().paragraph(),
                FAKER.number().numberBetween(1, 1_001),
                FAKER.lorem().maxLengthSentence(200),
                publishDate);
    }
}
