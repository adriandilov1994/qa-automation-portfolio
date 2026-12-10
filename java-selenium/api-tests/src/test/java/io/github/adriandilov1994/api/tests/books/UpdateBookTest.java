package io.github.adriandilov1994.api.tests.books;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.data.BookFactory;
import io.github.adriandilov1994.api.helpers.KnownBug;
import io.github.adriandilov1994.api.models.Book;
import io.github.adriandilov1994.api.models.Json;
import io.github.adriandilov1994.api.tests.ApiTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** PUT /api/v1/Books/{id} */
@Tag("regression")
@Feature("Books")
@Story("Update book")
class UpdateBookTest extends ApiTest {

    @Test
    @Tag("smoke")
    void updateBook() {
        Book existing = existingBook();
        Book changed = BookFactory.build(existing.id()); // same id, new values

        var response = booksClient.updateBook(existing.id(), changed);

        assertStatus(response, 200);
        assertThat(Json.parse(response, Book.class)).isEqualTo(changed);
    }

    @Test
    @Tag("negative")
    void updateBookWithInvalidId() {
        assertStatus(booksClient.updateBook("abc", newBook()), 400);
    }

    /** Expected: 404, there is nothing to update. Assumption: REST convention, not written in Swagger. */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for a missing book, expected 404")
    void updateBookThatDoesNotExist() {
        Book book = newBook();

        var response = booksClient.updateBook(book.id(), book);

        assertStatus(response, 404);
    }

    // Not tested on purpose: PUT with a different id in the URL and in the body. Swagger does not say if
    // changing an id via PUT is allowed. Add the test once that is clarified.
}
