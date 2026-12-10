package io.github.adriandilov1994.api.models;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Author resource, as described in Swagger (components/schemas/Author).
 *
 * <p>Every field must be in the JSON ({@code required = true}); firstName and lastName are "nullable" in
 * Swagger, so their value may be null.
 */
public record Author(
        @JsonProperty(required = true) int id,
        @JsonProperty(required = true) int idBook,
        @JsonProperty(required = true) String firstName,
        @JsonProperty(required = true) String lastName) {

    public Author withId(int newId) {
        return new Author(newId, idBook, firstName, lastName);
    }

    public Author withFirstName(String newFirstName) {
        return new Author(id, idBook, newFirstName, lastName);
    }

    public Author withNames(String newFirstName, String newLastName) {
        return new Author(id, idBook, newFirstName, newLastName);
    }
}
