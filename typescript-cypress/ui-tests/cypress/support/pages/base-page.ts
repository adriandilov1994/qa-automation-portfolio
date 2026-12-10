/** What every page has in common. */
import { step } from '../utils';
import { Header } from './components/header';

/**
 * Base of all pages.
 *
 * Rules for every page object in this project:
 * - Elements are getters that return a fresh Cypress query: `cy.getByTestId(...)` runs when the getter
 *   is used, so it always finds the current element and retries until it appears.
 * - Methods are user actions ("add to cart", "checkout"), not clicks on CSS selectors.
 * - An action that leads to another page returns that page's object, so a test reads as a flow,
 *   and waits until that page is shown (waitUntilLoaded), so the next step never runs against the old one.
 * - No assertions about what is correct here. The page says HOW to reach things; the test decides
 *   WHAT is correct. (waitUntilLoaded uses should() only to wait.)
 * - User actions are Allure steps, so the report reads like a manual test case.
 */
export abstract class BasePage {
  /** Relative to baseUrl; each page sets its own. */
  abstract readonly path: string;

  /** An element only this page has (not the page we come from). */
  protected abstract loadedMarker(): Cypress.Chainable<JQuery<HTMLElement>>;

  /** Go straight to this page by its URL (baseUrl comes from the settings). */
  open(): this {
    // saucedemo answers every page except "/" with HTTP 404 and then draws it in the browser.
    step(`Open ${this.path}`, () => {
      cy.visit(this.path, { failOnStatusCode: false });
    });
    return this;
  }

  /**
   * Wait until the browser shows this page.
   *
   * The URL alone is not enough: saucedemo is a single-page (React) app, it changes the URL first
   * and draws the new page a moment later. So we also wait for an element that only this page has.
   */
  waitUntilLoaded(): this {
    cy.location('pathname', { log: false }).should('eq', this.path);
    this.loadedMarker().should('be.visible');
    return this;
  }
}

/** A page behind the login: it has the header with the menu and the cart, and a page title. */
export abstract class AppPage extends BasePage {
  readonly header = new Header();

  get title() {
    return cy.getByTestId('title');
  }
}
