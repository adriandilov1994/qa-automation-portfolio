package io.github.adriandilov1994.api.tests;

import io.github.adriandilov1994.api.clients.AuthorsClient;
import io.github.adriandilov1994.api.clients.BooksClient;
import io.github.adriandilov1994.api.config.Settings;
import io.github.adriandilov1994.api.data.AuthorFactory;
import io.github.adriandilov1994.api.data.BookFactory;
import io.github.adriandilov1994.api.data.Ids;
import io.github.adriandilov1994.api.models.Author;
import io.github.adriandilov1994.api.models.Book;
import io.github.adriandilov1994.api.models.Json;
import java.util.List;

/**
 * Base of every test class: the clients and the test data every test starts from (the "fixtures").
 *
 * <p>The clients are created once for the whole run and shared: they keep no state between requests, so it
 * is safe in parallel. The data methods give every test its own data, so no test depends on another.
 */
public abstract class ApiTest {

    protected static final AuthorsClient authorsClient = new AuthorsClient(Settings.get());
    protected static final BooksClient booksClient = new BooksClient(Settings.get());

    /** An author that already exists in the API (the first one in the list). */
    protected static Author existingAuthor() {
        return allAuthors().getFirst();
    }

    /** A valid author whose id does not exist yet. Not sent to the API: the test does that. */
    protected static Author newAuthor() {
        List<Integer> existingIds = allAuthors().stream().map(Author::id).toList();
        return AuthorFactory.build(Ids.freeId(existingIds));
    }

    /** A book that already exists in the API (the first one in the list). */
    protected static Book existingBook() {
        return allBooks().getFirst();
    }

    /** A valid book whose id does not exist yet. Not sent to the API: the test does that. */
    protected static Book newBook() {
        List<Integer> existingIds = allBooks().stream().map(Book::id).toList();
        return BookFactory.build(Ids.freeId(existingIds));
    }

    protected static List<Author> allAuthors() {
        return Json.parseList(authorsClient.getAuthors(), Author.class);
    }

    protected static List<Book> allBooks() {
        return Json.parseList(booksClient.getBooks(), Book.class);
    }

    // ---------- Cleanup (not needed here, on purpose) ----------
    // A real API saves what a test creates, so the test must delete it afterwards: otherwise the test
    // environment fills up with test data. This fake API saves nothing (POST and DELETE change nothing), so
    // there is nothing to clean up. With a real API, a test that creates a record would register it and an
    // @AfterEach method would delete it, which runs even if the test failed:
    //
    //   private final List<Integer> createdAuthorIds = new ArrayList<>();
    //
    //   @AfterEach
    //   void deleteCreatedAuthors() {
    //       createdAuthorIds.forEach(authorsClient::deleteAuthor);
    //   }
}
