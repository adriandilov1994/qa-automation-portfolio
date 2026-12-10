/** Login, logout and access to pages behind the login. */
import { User } from '../support/data';
import { CartPage, CheckoutInfoPage, InventoryPage, LoginPage } from '../support/pages';
import { startOnInventory } from '../support/start';
import { reportAs } from '../support/utils';

/** null = the real password; the case is about something else (e.g. a locked user). */
const REFUSED_LOGINS = [
  {
    caseName: 'locked-out user',
    username: User.LOCKED_OUT,
    password: null,
    error: 'Sorry, this user has been locked out.',
  },
  {
    caseName: 'wrong password',
    username: User.STANDARD,
    password: 'wrong_password',
    error: 'Username and password do not match',
  },
  { caseName: 'empty username', username: '', password: null, error: 'Username is required' },
  { caseName: 'empty password', username: User.STANDARD, password: '', error: 'Password is required' },
];

const notLoggedInError = (path: string) => `Epic sadface: You can only access '${path}' when you are logged in.`;

describe('Login', () => {
  reportAs('Login');

  it('valid login opens the product list', { tags: '@smoke' }, () => {
    cy.env(['password']).then(({ password }) => {
      const inventory = new LoginPage().open().login(String(Cypress.expose('username')), String(password));

      cy.location('pathname').should('eq', '/inventory.html');
      inventory.title.should('have.text', 'Products');
      inventory.items.should('have.length.greaterThan', 0);
    });
  });

  for (const { caseName, username, password, error } of REFUSED_LOGINS) {
    it(`login is refused with a clear error: ${caseName}`, () => {
      cy.env(['password']).then((secrets) => {
        const loginPage = new LoginPage().open();

        loginPage.submitCredentials(username, password ?? String(secrets.password));

        loginPage.errorMessage.should('contain.text', error);
        cy.location('pathname').should('not.eq', '/inventory.html');
      });
    });
  }

  for (const ProtectedPage of [InventoryPage, CartPage, CheckoutInfoPage]) {
    const protectedPage = new ProtectedPage();

    it(`${protectedPage.path} cannot be opened without logging in`, () => {
      protectedPage.open();

      const loginPage = new LoginPage();
      loginPage.loginButton.should('be.visible');
      loginPage.errorMessage.should('have.text', notLoggedInError(protectedPage.path));
    });
  }

  it('logout ends the session', () => {
    const inventory = startOnInventory();

    const loginPage = inventory.header.logout();
    loginPage.loginButton.should('be.visible');

    // The browser's Back button must not bring the user back into the shop.
    cy.go('back');

    loginPage.errorMessage.should('have.text', notLoggedInError(inventory.path));
    inventory.items.should('not.exist');
  });
});
