package io.github.adriandilov1994.api.tests;

import static io.github.adriandilov1994.api.helpers.ResponseAssertions.assertStatus;

import io.qameta.allure.Feature;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** First check of a run: is the API up at all? If this fails, every other failure is noise. */
@Feature("Health check")
class ApiHealthTest extends ApiTest {

    @Test
    @Tag("smoke")
    void authorsEndpointIsUp() {
        assertStatus(authorsClient.getAuthors(), 200);
    }

    @Test
    @Tag("smoke")
    void booksEndpointIsUp() {
        assertStatus(booksClient.getBooks(), 200);
    }
}
