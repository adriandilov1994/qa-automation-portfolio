import { AppPage } from './base-page';

/** The confirmation after Finish. */
export class CheckoutCompletePage extends AppPage {
  readonly path = '/checkout-complete.html';

  get confirmationHeader() {
    return cy.getByTestId('complete-header');
  }

  protected loadedMarker() {
    return this.confirmationHeader;
  }
}
