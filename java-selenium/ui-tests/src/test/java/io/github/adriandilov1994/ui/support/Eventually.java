package io.github.adriandilov1994.ui.support;

import io.github.adriandilov1994.ui.config.Settings;
import java.time.Duration;
import org.awaitility.Awaitility;
import org.awaitility.core.ConditionTimeoutException;
import org.awaitility.core.ThrowingRunnable;
import org.openqa.selenium.StaleElementReferenceException;

/**
 * An assertion that is retried until it passes or the timeout ends. The page changes a moment after a click
 * (React redraws it), so a check right after an action must wait for the expected state, without a fixed
 * sleep.
 *
 * <pre>{@code
 * eventually(() -> assertThat(inventory.header().cartBadge()).isEqualTo("2"));
 * }</pre>
 *
 * When the timeout ends, the last assertion error is the failure, so the message is the usual AssertJ one.
 */
public final class Eventually {

    private static final Duration POLL_INTERVAL = Duration.ofMillis(100);

    private Eventually() {}

    public static void eventually(ThrowingRunnable assertion) {
        try {
            Awaitility.await()
                    .atMost(Settings.get().timeout())
                    .pollDelay(Duration.ZERO)
                    .pollInterval(POLL_INTERVAL)
                    .ignoreException(StaleElementReferenceException.class)
                    .untilAsserted(assertion);
        } catch (ConditionTimeoutException timeout) {
            // Report the last failed assertion itself (a test failure, with AssertJ's message), not the timeout.
            if (timeout.getCause() instanceof AssertionError lastFailure) {
                throw lastFailure;
            }
            throw timeout;
        }
    }
}
