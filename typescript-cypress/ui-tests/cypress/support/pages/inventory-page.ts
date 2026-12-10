import { step } from '../utils';
import { AppPage } from './base-page';
import { ProductCard } from './components/product-card';

/** Values of the sort dropdown (the <option value="...">), with readable names. */
export const SortOption = {
  NAME_A_TO_Z: 'az',
  NAME_Z_TO_A: 'za',
  PRICE_LOW_TO_HIGH: 'lohi',
  PRICE_HIGH_TO_LOW: 'hilo',
} as const;
export type SortOption = (typeof SortOption)[keyof typeof SortOption];

/** The product list, the first page after login. */
export class InventoryPage extends AppPage {
  readonly path = '/inventory.html';

  get sortDropdown() {
    return cy.getByTestId('product-sort-container');
  }

  get items() {
    return cy.getByTestId('inventory-item');
  }

  /** All names in page order. */
  get itemNames() {
    return cy.getByTestId('inventory-item-name');
  }

  /** All prices in page order. */
  get itemPrices() {
    return cy.getByTestId('inventory-item-price');
  }

  protected loadedMarker() {
    return this.sortDropdown;
  }

  /** The card of the product with exactly this name. */
  product(name: string): ProductCard {
    return ProductCard.named(name);
  }

  addToCart(...names: string[]): void {
    step(`Add to the cart: ${names.join(', ')}`, () => {
      for (const name of names) this.product(name).addToCart();
    });
  }

  sortBy(option: SortOption): void {
    step(`Sort the products: ${option}`, () => {
      this.sortDropdown.select(option);
    });
  }
}
