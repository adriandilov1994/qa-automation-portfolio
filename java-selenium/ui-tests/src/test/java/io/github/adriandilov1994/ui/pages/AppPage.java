package io.github.adriandilov1994.ui.pages;

import io.github.adriandilov1994.ui.pages.components.Header;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** A page behind the login: it has the header with the menu and the cart, and a page title. */
public abstract class AppPage<P extends AppPage<P>> extends BasePage<P> {

    private static final By TITLE = Ui.testId("title");

    private final Header header;

    protected AppPage(WebDriver driver, String path, By loadedMarker) {
        super(driver, path, loadedMarker);
        this.header = new Header(ui);
    }

    public Header header() {
        return header;
    }

    public String title() {
        return ui.text(TITLE);
    }
}
