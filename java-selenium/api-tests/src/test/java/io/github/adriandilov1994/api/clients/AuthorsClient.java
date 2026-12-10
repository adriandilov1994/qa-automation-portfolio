package io.github.adriandilov1994.api.clients;

import io.github.adriandilov1994.api.config.Settings;
import io.restassured.response.Response;

/**
 * Client for the Authors endpoints: /api/v1/Authors. One method per endpoint; tests call these methods and
 * never build URLs themselves.
 *
 * <p>Ids are {@code Object} on purpose: negative tests send things like "abc" or a number bigger than int32.
 */
public class AuthorsClient extends BaseClient {

    private static final String ENDPOINT = "/api/v1/Authors";

    public AuthorsClient(Settings settings) {
        super(settings);
    }

    public Response getAuthors() {
        return get(ENDPOINT);
    }

    public Response getAuthor(Object authorId) {
        return get(ENDPOINT + "/" + authorId);
    }

    public Response getAuthorsByBook(Object bookId) {
        return get(ENDPOINT + "/authors/books/" + bookId);
    }

    /** The payload is a model (valid data) or a map (anything, for negative tests). */
    public Response createAuthor(Object payload) {
        return post(ENDPOINT, payload);
    }

    public Response updateAuthor(Object authorId, Object payload) {
        return put(ENDPOINT + "/" + authorId, payload);
    }

    public Response deleteAuthor(Object authorId) {
        return delete(ENDPOINT + "/" + authorId);
    }
}
