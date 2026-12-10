package io.github.adriandilov1994.ui.data;

/**
 * The demo users saucedemo lists on its login page. All of them use the same password (SAUCE_PASSWORD).
 */
public enum User {
    STANDARD("standard_user"),
    LOCKED_OUT("locked_out_user"), // the login is refused
    PROBLEM("problem_user"), // the site has deliberate bugs for this user
    PERFORMANCE_GLITCH("performance_glitch_user"), // the login is slow
    ERROR("error_user"),
    VISUAL("visual_user");

    private final String username;

    User(String username) {
        this.username = username;
    }

    public String username() {
        return username;
    }
}
