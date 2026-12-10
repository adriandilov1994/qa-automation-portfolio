import { parseCents, step } from '../utils';
import { AppPage } from './base-page';
import { CheckoutCompletePage } from './checkout-complete-page';
import { ProductCard } from './components/product-card';

/** Checkout step 2: the items, the sums and the Finish button. */
export class CheckoutOverviewPage extends AppPage {
  readonly path = '/checkout-step-two.html';

  get itemNames() {
    return cy.getByTestId('inventory-item-name');
  }

  get finishButton() {
    return cy.getByTestId('finish');
  }

  protected loadedMarker() {
    return this.finishButton;
  }

  product(name: string): ProductCard {
    return ProductCard.named(name);
  }

  /** "Item total: $39.98" -> 3998 (cents). */
  subtotalCents(): Cypress.Chainable<number> {
    return cy.getByTestId('subtotal-label').invoke('text').then(parseCents);
  }

  taxCents(): Cypress.Chainable<number> {
    return cy.getByTestId('tax-label').invoke('text').then(parseCents);
  }

  totalCents(): Cypress.Chainable<number> {
    return cy.getByTestId('total-label').invoke('text').then(parseCents);
  }

  finish(): CheckoutCompletePage {
    step('Finish the order', () => {
      this.finishButton.click();
    });
    return new CheckoutCompletePage().waitUntilLoaded();
  }
}
