package io.github.adriandilov1994.api.models;

import java.util.List;
import java.util.Map;

/**
 * Error body the API returns for 400 and 404 (standard "Problem Details", RFC 7807).
 *
 * <p>Every field is optional: the standard allows any of them to be missing. {@code errors} is only on 400
 * validation errors, e.g. {"id": ["The value 'abc' is not valid."]}.
 */
public record ProblemDetails(
        String type,
        String title,
        Integer status,
        String detail,
        String instance,
        String traceId,
        Map<String, List<String>> errors) {}
