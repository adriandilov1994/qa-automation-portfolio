package io.github.adriandilov1994.api.helpers;

import io.qameta.allure.Allure;
import java.lang.reflect.Method;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.InvocationInterceptor;
import org.junit.jupiter.api.extension.ReflectiveInvocationContext;
import org.opentest4j.TestAbortedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The "expected failure" of a {@link KnownBug} test, strict: a fixed bug fails the run. */
public class KnownBugExtension implements InvocationInterceptor {

    private static final Logger log = LoggerFactory.getLogger(KnownBugExtension.class);

    @Override
    public void interceptTestMethod(
            Invocation<Void> invocation,
            ReflectiveInvocationContext<Method> invocationContext,
            ExtensionContext extensionContext)
            throws Throwable {
        String reason = extensionContext
                .getRequiredTestMethod()
                .getAnnotation(KnownBug.class)
                .value();
        Allure.description("BUG: " + reason);
        try {
            invocation.proceed();
        } catch (AssertionError expected) {
            // Only a failed check counts as the bug; anything else (IOException, ...) propagates and fails.
            log.warn("KNOWN BUG in {}: {}", extensionContext.getDisplayName(), reason);
            throw new TestAbortedException("BUG: " + reason, expected);
        }
        throw new AssertionError(
                "Known bug seems to be fixed (" + reason + "): the test passed. " + "Remove @KnownBug from this test.");
    }
}
