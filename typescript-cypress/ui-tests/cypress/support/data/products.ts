/**
 * Products of the demo shop: the id saucedemo uses internally and the name shown on the page.
 *
 * Prices are left out on purpose: tests compare the price on one page with the price on another,
 * so a price change on the site does not break them.
 */
export interface Product {
  readonly id: number;
  readonly title: string;
}

export const Products = {
  BACKPACK: { id: 4, title: 'Sauce Labs Backpack' },
  BIKE_LIGHT: { id: 0, title: 'Sauce Labs Bike Light' },
  BOLT_T_SHIRT: { id: 1, title: 'Sauce Labs Bolt T-Shirt' },
  FLEECE_JACKET: { id: 5, title: 'Sauce Labs Fleece Jacket' },
  ONESIE: { id: 2, title: 'Sauce Labs Onesie' },
  RED_T_SHIRT: { id: 3, title: 'Test.allTheThings() T-Shirt (Red)' },
} as const satisfies Record<string, Product>;
