/** One product in a list: on the inventory, in the cart, on the checkout overview and on the details page. */
import { parseCents, step } from '../../utils';
import type { ProductPage } from '../product-page';
import { pageClasses } from '../registry';

type Query = () => Cypress.Chainable<JQuery<HTMLElement>>;

/**
 * Wraps the root element of one product; every element is searched only inside it.
 *
 * That is why the same class works on four pages: the button is found by its text ("Add to cart" /
 * "Remove") inside this card, not by its data-test value, which differs per product and page.
 */
export class ProductCard {
  /**
   * The card among the `inventory-item` elements whose product name is exactly `name`.
   * The name is matched only in the name element, so a description that mentions another
   * product can never select the wrong card.
   */
  static named(name: string): ProductCard {
    return new ProductCard(() =>
      cy
        .getByTestId('inventory-item')
        .filter((_, item) => Cypress.$(item).find('[data-test="inventory-item-name"]').text() === name),
    );
  }

  constructor(private readonly root: Query) {}

  get name() {
    return this.root().getByTestId('inventory-item-name');
  }

  get description() {
    return this.root().getByTestId('inventory-item-desc');
  }

  get price() {
    return this.root().getByTestId('inventory-item-price');
  }

  /** Only in the cart and on the overview. */
  get quantity() {
    return this.root().getByTestId('item-quantity');
  }

  get addButton() {
    return this.root().contains('button', 'Add to cart');
  }

  get removeButton() {
    return this.root().contains('button', 'Remove');
  }

  addToCart(): void {
    this.addButton.click();
  }

  remove(): void {
    this.removeButton.click();
  }

  openDetails(): ProductPage {
    step('Open the product details', () => {
      this.name.click();
    });
    return new pageClasses.ProductPage().waitUntilLoaded();
  }

  /** The price in cents, e.g. 2999 for "$29.99". */
  priceCents(): Cypress.Chainable<number> {
    return this.price.invoke('text').then(parseCents);
  }
}
