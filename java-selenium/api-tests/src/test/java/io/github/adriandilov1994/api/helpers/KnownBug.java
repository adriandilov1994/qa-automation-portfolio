package io.github.adriandilov1994.api.helpers;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Marks a test that fails because of a known bug in the API (see README, "Findings").
 *
 * <p>The test still checks the expected behaviour. Handled by {@link KnownBugExtension}:
 *
 * <ul>
 *   <li>the check fails as expected (AssertionError): the test is reported as skipped (aborted) with the
 *       reason, so the run stays green and the bug stays visible in the summary and in Allure;
 *   <li>the test passes: the bug was fixed, and the test FAILS, so we notice and remove the annotation;
 *   <li>any other error (no connection, timeout, invalid JSON) still fails the run.
 * </ul>
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ExtendWith(KnownBugExtension.class)
@Tag("known-bug")
public @interface KnownBug {
    /** What is wrong, e.g. "returns 200 for a duplicate id, expected 409". */
    String value();
}
