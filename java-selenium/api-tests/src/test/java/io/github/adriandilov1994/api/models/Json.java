package io.github.adriandilov1994.api.models;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.restassured.response.Response;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON in and out of the models, with the contract rules of this project.
 *
 * <ul>
 *   <li>Unknown fields are an error: if the API starts sending a field we don't know about, the contract
 *       changed and the test should fail.
 *   <li>Missing fields are an error (fields are marked {@code required} in the models), and so is null
 *       for a number.
 * </ul>
 */
public final class Json {

    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS) // dates as "2026-12-03T10:00:00Z"
            .build();

    private Json() {}

    /** Parse and validate the body as one {@code type}. Fails the test if the body breaks the contract. */
    public static <T> T parse(Response response, Class<T> type) {
        try {
            return MAPPER.readValue(response.asString(), type);
        } catch (JsonProcessingException e) {
            throw new AssertionError(
                    "Response does not match " + type.getSimpleName() + ": " + e.getOriginalMessage() + "\n  Body: "
                            + response.asString(),
                    e);
        }
    }

    /** Parse and validate a JSON array where every item must be a {@code type}. */
    public static <T> List<T> parseList(Response response, Class<T> type) {
        try {
            return MAPPER.readValue(
                    response.asString(), MAPPER.getTypeFactory().constructCollectionType(List.class, type));
        } catch (JsonProcessingException e) {
            throw new AssertionError(
                    "Response is not a list of " + type.getSimpleName() + ": " + e.getOriginalMessage(), e);
        }
    }

    /**
     * The model as a JSON-ready map with the API's field names. Negative tests change one entry of it to
     * send data the model would not even allow (e.g. "id": "abc").
     */
    public static Map<String, Object> toPayload(Object model) {
        return MAPPER.convertValue(model, new TypeReference<LinkedHashMap<String, Object>>() {});
    }

    public static String write(Object value) {
        try {
            return MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Cannot write JSON for " + value, e);
        }
    }
}
