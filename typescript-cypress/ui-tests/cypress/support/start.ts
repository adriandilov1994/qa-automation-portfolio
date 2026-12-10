/**
 * Where a test starts: the Cypress version of the pytest fixtures in python/ui-tests.
 *
 * Cypress gives every test a clean browser (cookies, localStorage and the page are reset), so tests
 * are isolated. These functions put a test straight where it needs to start.
 */
import { Products, type Product } from './data';
import { CartPage, InventoryPage, LoginPage } from './pages';
import { step } from './utils';

/**
 * Logs in through the UI once per run and restores that session (cookies + localStorage) in every
 * later test, instead of typing the login again: faster, and the login page is then tested only by
 * the login tests.
 * Limit: saucedemo's session cookie lives 10 minutes; the whole suite takes much less. A longer suite
 * would be fine too: validate() notices an expired session and cy.session logs in again.
 */
export function loginOnce(): void {
  const username = String(Cypress.expose('username'));
  cy.session(
    username,
    () => {
      cy.env(['password']).then(({ password }) => {
        new LoginPage().open().login(username, String(password));
      });
    },
    {
      cacheAcrossSpecs: true,
      validate: () => {
        cy.getCookie('session-username').should('exist');
      },
    },
  );
}

/** Logged in, on the product list. */
export function startOnInventory(): InventoryPage {
  loginOnce();
  return new InventoryPage().open().waitUntilLoaded();
}

/**
 * Logged in, on the cart page, with `products` in the cart.
 *
 * The cart is filled by writing saucedemo's own localStorage entry, not by clicking "Add to cart":
 * the UI is used for what a test checks, and setup takes the shortest reliable way.
 * Trade-off: this depends on how the site stores the cart; the cart tests check adding through the UI.
 */
export function startOnCart(products: Product[] = [Products.BACKPACK, Products.BIKE_LIGHT]): CartPage {
  startOnInventory();
  step(`Put in the cart (via localStorage): ${products.map((product) => product.title).join(', ')}`, () => {
    cy.window({ log: false }).then((win) => {
      win.localStorage.setItem('cart-contents', JSON.stringify(products.map((product) => product.id)));
    });
  });
  return new CartPage().open().waitUntilLoaded();
}
