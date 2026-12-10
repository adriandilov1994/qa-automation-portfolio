import type { Customer } from '../data';
import { step } from '../utils';
import { AppPage } from './base-page';
import { CheckoutOverviewPage } from './checkout-overview-page';

/** Checkout step 1: the customer's name and postal code. */
export class CheckoutInfoPage extends AppPage {
  readonly path = '/checkout-step-one.html';

  get firstNameInput() {
    return cy.getByTestId('firstName');
  }

  get lastNameInput() {
    return cy.getByTestId('lastName');
  }

  get postalCodeInput() {
    return cy.getByTestId('postalCode');
  }

  get continueButton() {
    return cy.getByTestId('continue');
  }

  get errorMessage() {
    return cy.getByTestId('error');
  }

  protected loadedMarker() {
    return this.continueButton;
  }

  /** Fill in and submit. For tests that expect a validation error. An empty value leaves the field empty. */
  submitForm(customer: Customer): void {
    step(`Submit customer details: "${customer.firstName}", "${customer.lastName}", "${customer.postalCode}"`, () => {
      if (customer.firstName) this.firstNameInput.type(customer.firstName);
      if (customer.lastName) this.lastNameInput.type(customer.lastName);
      if (customer.postalCode) this.postalCodeInput.type(customer.postalCode);
      this.continueButton.click();
    });
  }

  continueToOverview(customer: Customer): CheckoutOverviewPage {
    this.submitForm(customer);
    return new CheckoutOverviewPage().waitUntilLoaded();
  }
}
