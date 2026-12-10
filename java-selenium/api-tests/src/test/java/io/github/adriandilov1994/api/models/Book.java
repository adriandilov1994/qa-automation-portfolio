package io.github.adriandilov1994.api.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.OffsetDateTime;

/**
 * Book resource, as described in Swagger (components/schemas/Book).
 *
 * <p>Every field must be in the JSON ({@code required = true}); title, description and excerpt are
 * "nullable" in Swagger, so their value may be null.
 */
public record Book(
        @JsonProperty(required = true) int id,
        @JsonProperty(required = true) String title,
        @JsonProperty(required = true) String description,
        @JsonProperty(required = true) int pageCount,
        @JsonProperty(required = true) String excerpt,
        // JSON has text like "2026-12-03T10:00:00+00:00"; Jackson turns it into a date-time in UTC.
        @JsonProperty(required = true) OffsetDateTime publishDate) {

    public Book withoutOptionalTexts() {
        return new Book(id, null, null, pageCount, null, publishDate);
    }
}
