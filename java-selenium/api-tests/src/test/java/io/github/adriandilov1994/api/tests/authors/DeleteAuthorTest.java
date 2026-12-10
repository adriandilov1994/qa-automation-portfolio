package io.github.adriandilov1994.api.tests.authors;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.helpers.KnownBug;
import io.github.adriandilov1994.api.tests.ApiTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** DELETE /api/v1/Authors/{id} */
@Tag("regression")
@Feature("Authors")
@Story("Delete author")
class DeleteAuthorTest extends ApiTest {

    @Test
    @Tag("smoke")
    void deleteAuthor() {
        var response = authorsClient.deleteAuthor(existingAuthor().id());

        assertStatus(response, 200);
        assertThat(response.asString()).isEmpty(); // nothing to return after a delete
    }

    @Test
    @Tag("negative")
    void deleteAuthorWithInvalidId() {
        assertStatus(authorsClient.deleteAuthor("abc"), 400);
    }

    /** Expected: 404, there is nothing to delete. Assumption: REST convention, not written in Swagger. */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for a missing author, expected 404")
    void deleteAuthorThatDoesNotExist() {
        var response = authorsClient.deleteAuthor(newAuthor().id());

        assertStatus(response, 404);
    }
}
