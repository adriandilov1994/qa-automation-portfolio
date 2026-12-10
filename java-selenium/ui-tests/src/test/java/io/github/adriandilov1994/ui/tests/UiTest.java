package io.github.adriandilov1994.ui.tests;

import io.github.adriandilov1994.ui.config.Settings;
import io.github.adriandilov1994.ui.support.BrowserExtension;
import org.junit.jupiter.api.extension.ExtendWith;

/** Base of every UI test class: a browser per test ({@link BrowserExtension}) and the settings. */
@ExtendWith(BrowserExtension.class)
public abstract class UiTest {

    protected static final Settings settings = Settings.get();
}
