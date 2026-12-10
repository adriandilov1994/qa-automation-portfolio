import { step } from '../utils';
import { AppPage } from './base-page';
import { CheckoutInfoPage } from './checkout-info-page';
import { ProductCard } from './components/product-card';

export class CartPage extends AppPage {
  readonly path = '/cart.html';

  get items() {
    return cy.getByTestId('inventory-item');
  }

  get itemNames() {
    return cy.getByTestId('inventory-item-name');
  }

  get checkoutButton() {
    return cy.getByTestId('checkout');
  }

  protected loadedMarker() {
    return this.checkoutButton;
  }

  product(name: string): ProductCard {
    return ProductCard.named(name);
  }

  remove(name: string): void {
    step(`Remove ${name} from the cart`, () => {
      this.product(name).remove();
    });
  }

  checkout(): CheckoutInfoPage {
    step('Go to checkout', () => {
      this.checkoutButton.click();
    });
    return new CheckoutInfoPage().waitUntilLoaded();
  }
}
