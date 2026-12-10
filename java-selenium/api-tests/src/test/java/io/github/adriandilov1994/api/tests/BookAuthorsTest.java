package io.github.adriandilov1994.api.tests;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.models.Author;
import io.github.adriandilov1994.api.models.Book;
import io.github.adriandilov1994.api.models.Json;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Cross-API test: a real book from the Books API, and its authors from the Authors API. It checks that the
 * two APIs agree with each other, which no single-endpoint test can do.
 */
@Tag("regression")
@Feature("Books + Authors")
@Story("Authors of a book")
class BookAuthorsTest extends ApiTest {

    @Tag("smoke")
    @ParameterizedTest(name = "{0} book")
    @ValueSource(strings = {"first", "last"}) // both ends of the list
    void realBookHasItsAuthors(String position) {
        // Arrange: take a real book from the Books API.
        List<Book> books = allBooks();
        Book book = position.equals("first") ? books.getFirst() : books.getLast();

        // Act: ask the Authors API for the authors of that book.
        var response = authorsClient.getAuthorsByBook(book.id());

        // Assert: the book has authors, and every one of them really belongs to it.
        assertStatus(response, 200);
        List<Author> authors = Json.parseList(response, Author.class);
        assertThat(authors).as("authors of book %d", book.id()).isNotEmpty();
        assertThat(authors).allSatisfy(author -> assertThat(author.idBook()).isEqualTo(book.id()));
    }
}
