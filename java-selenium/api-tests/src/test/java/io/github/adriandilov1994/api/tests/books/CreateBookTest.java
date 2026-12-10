package io.github.adriandilov1994.api.tests.books;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.helpers.KnownBug;
import io.github.adriandilov1994.api.models.Book;
import io.github.adriandilov1994.api.models.Json;
import io.github.adriandilov1994.api.tests.ApiTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * POST /api/v1/Books
 *
 * <p>Note: this fake API does not save anything, so we check the response only. A GET after the POST would
 * not find the book.
 */
@Tag("regression")
@Feature("Books")
@Story("Create book")
class CreateBookTest extends ApiTest {

    @Test
    @Tag("smoke")
    void createBook() {
        Book book = newBook();

        var response = booksClient.createBook(book);

        assertStatus(response, 200); // Swagger documents 200 for POST
        assertThat(Json.parse(response, Book.class)).isEqualTo(book); // every field comes back as sent
    }

    /** Swagger marks title, description and excerpt as nullable, so null is allowed. */
    @Test
    void createBookWithoutOptionalTexts() {
        Book book = newBook().withoutOptionalTexts();

        var response = booksClient.createBook(book);

        assertStatus(response, 200);
        assertThat(Json.parse(response, Book.class)).isEqualTo(book);
    }

    // ---------- Negative ----------
    // These send maps, not models: the model would not even let us build wrong data.

    @ParameterizedTest(name = "{0} = \"{1}\"")
    @CsvSource({"id, abc", "pageCount, many", "publishDate, not-a-date"})
    @Tag("negative")
    void createBookWithWrongFieldType(String field, String badValue) {
        Map<String, Object> payload = Json.toPayload(newBook());
        payload.put(field, badValue);

        var response = booksClient.createBook(payload);

        assertStatus(response, 400);
    }

    /** Expected: 409 Conflict, ids must be unique. Assumption: REST convention, not written in Swagger. */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for a duplicate id, expected 409")
    void createBookWithExistingId() {
        var response = booksClient.createBook(existingBook());

        assertStatus(response, 409);
    }

    /**
     * Expected: 400, id, pageCount and publishDate are required. Source: Swagger marks them as not nullable
     * (it does not list "required" fields). BUG: the API returns 200 and fills in id=0, pageCount=0,
     * publishDate=0001-01-01.
     */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for an empty body, expected 400")
    void createBookWithEmptyBody() {
        var response = booksClient.createBook(Map.of());

        assertStatus(response, 400);
    }

    /** Expected: 400, unknown fields are not allowed. Source: Swagger says additionalProperties: false. */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for an unknown field, expected 400")
    void createBookWithUnknownField() {
        Map<String, Object> payload = Json.toPayload(newBook());
        payload.put("isbn", "unknown field");

        var response = booksClient.createBook(payload);

        assertStatus(response, 400);
    }
}
