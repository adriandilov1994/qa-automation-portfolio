import { step } from '../utils';
import { BasePage } from './base-page';
import { InventoryPage } from './inventory-page';

export class LoginPage extends BasePage {
  readonly path = '/';

  get usernameInput() {
    return cy.getByTestId('username');
  }

  get passwordInput() {
    return cy.getByTestId('password');
  }

  get loginButton() {
    return cy.getByTestId('login-button');
  }

  get errorMessage() {
    return cy.getByTestId('error');
  }

  protected loadedMarker() {
    return this.loginButton;
  }

  /** Fill in and submit the form. For tests that expect the login to fail. */
  submitCredentials(username: string, password: string): void {
    step(`Submit the login form as "${username}"`, () => {
      // type() refuses an empty string, and an empty field is a test case here: leave it empty instead.
      if (username) this.usernameInput.type(username);
      // log: false keeps the password out of the command log and the Allure report.
      if (password) this.passwordInput.type(password, { log: false });
      this.loginButton.click();
    });
  }

  /** Log in a user who is expected to get in. */
  login(username: string, password: string): InventoryPage {
    this.submitCredentials(username, password);
    return new InventoryPage().waitUntilLoaded();
  }
}
