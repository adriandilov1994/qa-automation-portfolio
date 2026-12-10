package io.github.adriandilov1994.api.data;

import io.github.adriandilov1994.api.models.Author;
import net.datafaker.Faker;

/**
 * One call gives a valid, random author for a test. The client chooses the id of a new record, so the test
 * passes one that does not exist yet ({@link Ids#freeId}). A variation for an edge case changes one field:
 * {@code AuthorFactory.build(id).withFirstName("")}.
 */
public final class AuthorFactory {

    private static final Faker FAKER = new Faker();

    private AuthorFactory() {}

    public static Author build(int authorId) {
        return new Author(
                authorId,
                FAKER.number().numberBetween(1, 201),
                FAKER.name().firstName(),
                FAKER.name().lastName());
    }
}
