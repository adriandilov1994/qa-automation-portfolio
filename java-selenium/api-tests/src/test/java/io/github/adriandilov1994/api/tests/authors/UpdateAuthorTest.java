package io.github.adriandilov1994.api.tests.authors;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.data.AuthorFactory;
import io.github.adriandilov1994.api.helpers.KnownBug;
import io.github.adriandilov1994.api.models.Author;
import io.github.adriandilov1994.api.models.Json;
import io.github.adriandilov1994.api.tests.ApiTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** PUT /api/v1/Authors/{id} */
@Tag("regression")
@Feature("Authors")
@Story("Update author")
class UpdateAuthorTest extends ApiTest {

    @Test
    @Tag("smoke")
    void updateAuthor() {
        Author existing = existingAuthor();
        Author changed = AuthorFactory.build(existing.id()); // same id, new values

        var response = authorsClient.updateAuthor(existing.id(), changed);

        assertStatus(response, 200);
        assertThat(Json.parse(response, Author.class)).isEqualTo(changed);
    }

    @Test
    @Tag("negative")
    void updateAuthorWithInvalidId() {
        assertStatus(authorsClient.updateAuthor("abc", newAuthor()), 400);
    }

    /** Expected: 404, there is nothing to update. Assumption: REST convention, not written in Swagger. */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for a missing author, expected 404")
    void updateAuthorThatDoesNotExist() {
        Author author = newAuthor();

        var response = authorsClient.updateAuthor(author.id(), author);

        assertStatus(response, 404);
    }

    // Not tested on purpose: PUT with a different id in the URL and in the body. Swagger does not say if
    // changing an id via PUT is allowed. Add the test once that is clarified.
}
