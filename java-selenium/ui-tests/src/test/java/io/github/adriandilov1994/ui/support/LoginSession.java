package io.github.adriandilov1994.ui.support;

import io.github.adriandilov1994.ui.config.Settings;
import io.github.adriandilov1994.ui.driver.DriverFactory;
import io.github.adriandilov1994.ui.pages.LoginPage;
import io.qameta.allure.Allure;
import java.util.Set;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.WebDriver;

/**
 * Logs in through the UI once per run and keeps the session cookies.
 *
 * <p>Every test that needs a logged-in user starts a fresh browser and gets these cookies instead of typing
 * the login again: faster, and the login page is then tested only by the login tests.
 *
 * <p>Limit: saucedemo's session cookie lives 10 minutes, so a run must finish within that time (the whole
 * suite takes about a minute); a longer suite would refresh the cookies.
 */
final class LoginSession {

    private static Set<Cookie> cookies;

    private LoginSession() {}

    /** Puts the saved session into this browser. It must be on the site's domain (a cookie needs one). */
    static void restoreInto(WebDriver driver) {
        Set<Cookie> saved = cookies();
        Allure.step("Restore the saved login of " + Settings.get().username(), () -> {
            driver.get(Settings.get().baseUrl() + "/");
            // Added without a domain, as host-only cookies like the site's own. With an explicit domain the
            // browser would make it a domain cookie, and the site's logout (which deletes its host-only
            // cookie) would leave it behind: the user would stay logged in.
            saved.forEach(cookie -> driver.manage()
                    .addCookie(new Cookie(cookie.getName(), cookie.getValue(), cookie.getPath(), cookie.getExpiry())));
        });
    }

    /** Tests run in parallel; the first one to get here logs in, the others wait for it. */
    private static synchronized Set<Cookie> cookies() {
        if (cookies == null) {
            Settings settings = Settings.get();
            WebDriver driver = DriverFactory.create(settings);
            try {
                new LoginPage(driver).open().login(settings.username(), settings.password());
                cookies = Set.copyOf(driver.manage().getCookies());
            } finally {
                driver.quit();
            }
        }
        return cookies;
    }
}
