package io.github.adriandilov1994.api.clients;

import static io.restassured.RestAssured.given;

import io.github.adriandilov1994.api.config.Settings;
import io.github.adriandilov1994.api.models.Json;
import io.qameta.allure.Allure;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Sends HTTP requests to the API. Endpoint clients ({@link AuthorsClient}, {@link BooksClient}) extend it.
 *
 * <p>It does NOT check status codes: a 404 is a valid answer that a negative test wants to see. Checking
 * the response is the job of the test.
 */
public abstract class BaseClient {

    private static final Logger log = LoggerFactory.getLogger(BaseClient.class);

    /** Temporary server problems that are worth retrying. */
    private static final Set<Integer> RETRY_STATUS_CODES = Set.of(502, 503, 504);

    /** Only safe methods are retried. POST is never sent twice. */
    private static final Set<Method> RETRY_METHODS = Set.of(Method.GET, Method.PUT, Method.DELETE);

    private final Settings settings;
    private final RequestSpecification spec;

    protected BaseClient(Settings settings) {
        this.settings = settings;
        this.spec = new RequestSpecBuilder()
                .setBaseUri(settings.baseUrl())
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .setConfig(RestAssuredConfig.config()
                        .httpClient(HttpClientConfig.httpClientConfig()
                                .connectTimeout(settings.timeout())
                                .readTimeout(settings.timeout())))
                // Attaches the request and the response to the current Allure step.
                .addFilter(new AllureRestAssured())
                .build();
    }

    protected Response get(String path) {
        return request(Method.GET, path, null);
    }

    protected Response post(String path, Object body) {
        return request(Method.POST, path, body);
    }

    protected Response put(String path, Object body) {
        return request(Method.PUT, path, body);
    }

    protected Response delete(String path) {
        return request(Method.DELETE, path, null);
    }

    /** The one place where every request goes out: every request is one step in the Allure report. */
    private Response request(Method method, String path, Object body) {
        return Allure.step(method + " " + path, () -> sendWithRetry(method, path, body));
    }

    private Response sendWithRetry(Method method, String path, Object body) throws InterruptedException {
        // The body is serialized here, with our mapper, so the JSON on the wire is exactly what the test built.
        String json = body == null ? null : Json.write(body);
        int attempt = 0;
        while (true) {
            Response response = send(method, path, json);
            boolean retry = RETRY_METHODS.contains(method)
                    && RETRY_STATUS_CODES.contains(response.statusCode())
                    && attempt < settings.retryTotal();
            if (!retry) {
                return response;
            }
            // Pause grows: 0.5s, 1s, 2s ... (RETRY_BACKOFF_FACTOR * 2^attempt)
            long pauseMs = Math.round(settings.retryBackoffFactor() * 1000 * Math.pow(2, attempt));
            log.warn("{} {} returned {}, retry {} in {} ms", method, path, response.statusCode(), attempt + 1, pauseMs);
            Thread.sleep(pauseMs);
            attempt++;
        }
    }

    private Response send(Method method, String path, String json) {
        log.info("--> {} {}{}", method, settings.baseUrl(), path);
        if (json != null) {
            log.debug("    request body: {}", json);
        }
        RequestSpecification request = given().spec(spec);
        if (json != null) {
            request.body(json);
        }
        Response response = request.request(method, path);
        log.info("<-- {} {}{} ({} ms)", response.statusCode(), settings.baseUrl(), path, response.time());
        log.debug("    response body: {}", response.asString());
        return response;
    }
}
