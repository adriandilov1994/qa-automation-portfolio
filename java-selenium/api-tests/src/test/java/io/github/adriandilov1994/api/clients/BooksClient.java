package io.github.adriandilov1994.api.clients;

import io.github.adriandilov1994.api.config.Settings;
import io.restassured.response.Response;

/**
 * Client for the Books endpoints: /api/v1/Books. One method per endpoint; tests call these methods and never
 * build URLs themselves.
 *
 * <p>Ids are {@code Object} on purpose: negative tests send things like "abc" or a number bigger than int32.
 */
public class BooksClient extends BaseClient {

    private static final String ENDPOINT = "/api/v1/Books";

    public BooksClient(Settings settings) {
        super(settings);
    }

    public Response getBooks() {
        return get(ENDPOINT);
    }

    public Response getBook(Object bookId) {
        return get(ENDPOINT + "/" + bookId);
    }

    /** The payload is a model (valid data) or a map (anything, for negative tests). */
    public Response createBook(Object payload) {
        return post(ENDPOINT, payload);
    }

    public Response updateBook(Object bookId, Object payload) {
        return put(ENDPOINT + "/" + bookId, payload);
    }

    public Response deleteBook(Object bookId) {
        return delete(ENDPOINT + "/" + bookId);
    }
}
