import { step } from '../utils';
import { AppPage } from './base-page';
import { ProductCard } from './components/product-card';
import type { InventoryPage } from './inventory-page';
import { pageClasses } from './registry';

/** Details of one product (inventory-item.html?id=N). */
export class ProductPage extends AppPage {
  readonly path = '/inventory-item.html';

  // The details use the same data-test values as a card in the list, so the component is reused.
  readonly product = new ProductCard(() => cy.getByTestId('inventory-item'));

  get backButton() {
    return cy.getByTestId('back-to-products');
  }

  protected loadedMarker() {
    return this.backButton;
  }

  backToProducts(): InventoryPage {
    step('Back to the products', () => {
      this.backButton.click();
    });
    return new pageClasses.InventoryPage().waitUntilLoaded();
  }
}
