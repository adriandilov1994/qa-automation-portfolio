package io.github.adriandilov1994.api.helpers;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.adriandilov1994.api.models.Json;
import io.github.adriandilov1994.api.models.ProblemDetails;
import io.qameta.allure.Allure;
import io.restassured.response.Response;

/**
 * Assertions for API responses that explain themselves when they fail.
 *
 * <p>A plain {@code assertEquals(200, response.statusCode())} fails with only "expected 200 but was 404".
 * These add what you need to understand the failure without running it again: the request, the response
 * status and the response body.
 */
public final class ResponseAssertions {

    /** Long bodies (e.g. the list of 600 authors) are cut, so the message stays readable. */
    private static final int MAX_BODY_CHARS = 1_000;

    private ResponseAssertions() {}

    /** Fail with the request and the response if the status code is not the expected one. */
    public static void assertStatus(Response response, int expected) {
        Allure.step(
                "Check that the status code is " + expected,
                () -> assertThat(response.statusCode())
                        .withFailMessage(
                                "Expected status %d, got %d%s", expected, response.statusCode(), describe(response))
                        .isEqualTo(expected));
    }

    /**
     * Check the status code AND that the body is a valid error (Problem Details). Returns the parsed error,
     * so the test can check more (e.g. which field was wrong).
     */
    public static ProblemDetails assertError(Response response, int expectedStatus) {
        return Allure.step("Check that the response is a " + expectedStatus + " error", () -> {
            assertStatus(response, expectedStatus);
            ProblemDetails error = Json.parse(response, ProblemDetails.class);
            assertThat(error.status())
                    .withFailMessage(
                            "Error body says status %s, expected %d%s",
                            error.status(), expectedStatus, describe(response))
                    .isEqualTo(expectedStatus);
            return error;
        });
    }

    /** The response as readable text, for failure messages. */
    public static String describe(Response response) {
        String body = response.asString();
        if (body == null || body.isEmpty()) {
            body = "<empty>";
        } else if (body.length() > MAX_BODY_CHARS) {
            body = body.substring(0, MAX_BODY_CHARS) + "... (cut)";
        }
        return "\n  Response: " + response.getStatusLine() + "\n  Body:     " + body;
    }
}
