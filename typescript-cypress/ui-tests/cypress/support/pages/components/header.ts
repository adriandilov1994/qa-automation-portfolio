/** The header on every page behind the login: menu (burger) and cart icon. */
import { step } from '../../utils';
import type { CartPage } from '../cart-page';
import type { LoginPage } from '../login-page';
import { pageClasses } from '../registry';

export class Header {
  get menuButton() {
    return cy.contains('button', 'Open Menu');
  }

  get logoutLink() {
    return cy.getByTestId('logout-sidebar-link');
  }

  get cartLink() {
    return cy.getByTestId('shopping-cart-link');
  }

  /** Only present when the cart is not empty; an empty cart has no badge at all. */
  get cartBadge() {
    return cy.getByTestId('shopping-cart-badge');
  }

  logout(): LoginPage {
    step('Log out', () => {
      this.menuButton.click();
      // No wait for the menu animation: click() waits until the link is visible and actionable.
      this.logoutLink.click();
    });
    return new pageClasses.LoginPage().waitUntilLoaded();
  }

  openCart(): CartPage {
    step('Open the cart', () => {
      this.cartLink.click();
    });
    return new pageClasses.CartPage().waitUntilLoaded();
  }
}
