package io.github.adriandilov1994.api.tests.books;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertError;
import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.models.Book;
import io.github.adriandilov1994.api.models.Json;
import io.github.adriandilov1994.api.models.ProblemDetails;
import io.github.adriandilov1994.api.tests.ApiTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** GET /api/v1/Books, GET /api/v1/Books/{id} */
@Tag("regression")
@Feature("Books")
@Story("Get books")
class GetBooksTest extends ApiTest {

    // ---------- GET /Books ----------

    @Test
    @Tag("smoke")
    void getAllBooksReturnsValidList() {
        var response = booksClient.getBooks();

        assertStatus(response, 200);
        List<Book> books = Json.parseList(response, Book.class); // every item must match the model
        assertThat(books).isNotEmpty();
    }

    @Test
    void getAllBooksHaveUniqueIds() {
        List<Integer> ids = allBooks().stream().map(Book::id).toList();

        assertThat(ids).as("book ids").doesNotHaveDuplicates();
    }

    // ---------- GET /Books/{id} ----------

    @Test
    @Tag("smoke")
    void getBookById() {
        Book existing = existingBook();

        var response = booksClient.getBook(existing.id());

        assertStatus(response, 200);
        assertThat(Json.parse(response, Book.class).id()).isEqualTo(existing.id());
    }

    @ParameterizedTest(name = "id = {0}")
    @MethodSource("io.github.adriandilov1994.api.data.EdgeCases#notFoundIds")
    @Tag("negative")
    void getBookNotFound(Object bookId) {
        var response = booksClient.getBook(bookId);

        ProblemDetails error = assertError(response, 404);
        assertThat(error.title()).isEqualTo("Not Found");
    }

    @ParameterizedTest(name = "id = {0}")
    @MethodSource("io.github.adriandilov1994.api.data.EdgeCases#invalidIds")
    @Tag("negative")
    void getBookWithInvalidId(Object bookId) {
        var response = booksClient.getBook(bookId);

        ProblemDetails error = assertError(response, 400);
        assertThat(error.errors()).containsKey("id"); // the error points at the wrong field
    }
}
