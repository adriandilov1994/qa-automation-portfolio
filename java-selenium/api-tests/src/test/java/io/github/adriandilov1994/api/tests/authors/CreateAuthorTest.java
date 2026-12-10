package io.github.adriandilov1994.api.tests.authors;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;
import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.data.Ids;
import io.github.adriandilov1994.api.helpers.KnownBug;
import io.github.adriandilov1994.api.models.Author;
import io.github.adriandilov1994.api.models.Json;
import io.github.adriandilov1994.api.tests.ApiTest;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * POST /api/v1/Authors
 *
 * <p>Note: this fake API does not save anything, so we check the response only. A GET after the POST would
 * not find the author.
 */
@Tag("regression")
@Feature("Authors")
@Story("Create author")
class CreateAuthorTest extends ApiTest {

    @Test
    @Tag("smoke")
    void createAuthor() {
        Author author = newAuthor();

        var response = authorsClient.createAuthor(author);

        assertStatus(response, 200); // Swagger documents 200 for POST
        assertThat(Json.parse(response, Author.class)).isEqualTo(author); // every field comes back as sent
    }

    @ParameterizedTest(name = "first name: {0}")
    @MethodSource("io.github.adriandilov1994.api.data.EdgeCases#edgeCaseNames")
    void createAuthorWithUnusualFirstName(String name) {
        Author author = newAuthor().withFirstName(name);

        var response = authorsClient.createAuthor(author);

        assertStatus(response, 200);
        assertThat(Json.parse(response, Author.class).firstName()).isEqualTo(name);
    }

    /** Swagger marks firstName and lastName as nullable, so null is allowed. */
    @Test
    void createAuthorWithoutNames() {
        Author author = newAuthor().withNames(null, null);

        var response = authorsClient.createAuthor(author);

        assertStatus(response, 200);
        Author created = Json.parse(response, Author.class);
        assertThat(created.firstName()).isNull();
        assertThat(created.lastName()).isNull();
    }

    // ---------- Negative ----------
    // These send maps, not models: the model would not even let us build wrong data.

    @ParameterizedTest(name = "id = {0}")
    @MethodSource("invalidIdTypes")
    @Tag("negative")
    void createAuthorWithInvalidIdType(Object badId) {
        Map<String, Object> payload = Json.toPayload(newAuthor());
        payload.put("id", badId);

        var response = authorsClient.createAuthor(payload);

        assertStatus(response, 400);
    }

    static Object[] invalidIdTypes() {
        return new Object[] {"abc", (long) Ids.INT32_MAX + 1};
    }

    /**
     * Expected: 409 Conflict, ids must be unique. Assumption: REST convention, not written in Swagger. BUG:
     * the API returns 200 and accepts the duplicate.
     */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for a duplicate id, expected 409")
    void createAuthorWithExistingId() {
        var response = authorsClient.createAuthor(existingAuthor());

        assertStatus(response, 409);
    }

    /**
     * Expected: 400, id and idBook are required. Source: Swagger marks them as not nullable (it does not list
     * "required" fields). BUG: the API returns 200 and fills in id=0, idBook=0.
     */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for an empty body, expected 400")
    void createAuthorWithEmptyBody() {
        var response = authorsClient.createAuthor(Map.of());

        assertStatus(response, 400);
    }

    /**
     * Expected: 400, unknown fields are not allowed. Source: Swagger says additionalProperties: false. BUG:
     * the API returns 200 and silently drops the field.
     */
    @Test
    @Tag("negative")
    @KnownBug("returns 200 for an unknown field, expected 400")
    void createAuthorWithUnknownField() {
        Map<String, Object> payload = Json.toPayload(newAuthor());
        payload.put("nickname", "unknown field");

        var response = authorsClient.createAuthor(payload);

        assertStatus(response, 400);
    }
}
