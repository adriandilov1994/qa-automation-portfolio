package io.github.adriandilov1994.api.tests.books;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.helpers.KnownBug;
import io.github.adriandilov1994.api.tests.ApiTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** DELETE /api/v1/Books/{id} */
@Tag("regression")
@Feature("Books")
@Story("Delete book")
class DeleteBookTest extends ApiTest {

    @Test
    @Tag("smoke")
    void deleteBook() {
        var response = booksClient.deleteBook(existingBook().id());

        assertStatus(response, 200);
        assertThat(response.asString()).isEmpty(); // nothing to return after a delete
    }

    @Test
    @Tag("negative")
    void deleteBookWithInvalidId() {
        assertStatus(booksClient.deleteBook("abc"), 400);
    }

    /** Expected: 404, there is nothing to delete. Assumption: REST convention, not written in Swagger. */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for a missing book, expected 404")
    void deleteBookThatDoesNotExist() {
        var response = booksClient.deleteBook(newBook().id());

        assertStatus(response, 404);
    }
}
