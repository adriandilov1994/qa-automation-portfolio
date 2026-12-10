package io.github.adriandilov1994.api.tests.authors;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertError;
import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.models.Author;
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

/** GET /api/v1/Authors, GET /api/v1/Authors/{id}, GET /api/v1/Authors/authors/books/{idBook} */
@Tag("regression")
@Feature("Authors")
@Story("Get authors")
class GetAuthorsTest extends ApiTest {

    // ---------- GET /Authors ----------

    @Test
    @Tag("smoke")
    void getAllAuthorsReturnsValidList() {
        var response = authorsClient.getAuthors();

        assertStatus(response, 200);
        List<Author> authors = Json.parseList(response, Author.class); // every item must match the model
        assertThat(authors).isNotEmpty();
    }

    @Test
    void getAllAuthorsHaveUniqueIds() {
        List<Integer> ids = allAuthors().stream().map(Author::id).toList();

        assertThat(ids).as("author ids").doesNotHaveDuplicates();
    }

    // ---------- GET /Authors/{id} ----------

    @Test
    @Tag("smoke")
    void getAuthorById() {
        Author existing = existingAuthor();

        var response = authorsClient.getAuthor(existing.id());

        assertStatus(response, 200);
        assertThat(Json.parse(response, Author.class).id()).isEqualTo(existing.id());
    }

    @ParameterizedTest(name = "id = {0}")
    @MethodSource("io.github.adriandilov1994.api.data.EdgeCases#notFoundIds")
    @Tag("negative")
    void getAuthorNotFound(Object authorId) {
        var response = authorsClient.getAuthor(authorId);

        ProblemDetails error = assertError(response, 404);
        assertThat(error.title()).isEqualTo("Not Found");
    }

    @ParameterizedTest(name = "id = {0}")
    @MethodSource("io.github.adriandilov1994.api.data.EdgeCases#invalidIds")
    @Tag("negative")
    void getAuthorWithInvalidId(Object authorId) {
        var response = authorsClient.getAuthor(authorId);

        ProblemDetails error = assertError(response, 400);
        assertThat(error.errors()).containsKey("id"); // the error points at the wrong field
    }

    // ---------- GET /Authors/authors/books/{idBook} ----------

    @Test
    void getAuthorsByBookReturnsOnlyThatBook() {
        int bookId = 1;

        var response = authorsClient.getAuthorsByBook(bookId);

        assertStatus(response, 200);
        List<Author> authors = Json.parseList(response, Author.class);
        assertThat(authors).isNotEmpty();
        assertThat(authors).allSatisfy(author -> assertThat(author.idBook()).isEqualTo(bookId));
    }

    /** A filter that matches nothing is not an error: 200 with an empty list. */
    @Test
    void getAuthorsByBookWithoutAuthorsReturnsEmptyList() {
        var response = authorsClient.getAuthorsByBook(999_999);

        assertStatus(response, 200);
        assertThat(Json.parseList(response, Author.class)).isEmpty();
    }

    @Test
    @Tag("negative")
    void getAuthorsByBookWithInvalidId() {
        assertStatus(authorsClient.getAuthorsByBook("abc"), 400);
    }
}
