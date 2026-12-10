/** The cart: what is added through the UI is what the cart shows, and it survives a reload. */
import { Products } from '../support/data';
import { startOnInventory } from '../support/start';
import { reportAs } from '../support/utils';

describe('Cart', () => {
  reportAs('Cart');

  it('shows the added products and removing works', () => {
    const inventory = startOnInventory();
    const chosen = [Products.BACKPACK, Products.ONESIE];
    inventory.product(Products.BACKPACK.title).priceCents().as('backpackPrice');
    inventory.product(Products.ONESIE.title).priceCents().as('onesiePrice');
    inventory.addToCart(...chosen.map((product) => product.title));

    const cart = inventory.header.openCart();

    cart.itemNames.should(($names) =>
      expect(Cypress._.map($names, 'innerText')).to.deep.equal(chosen.map((p) => p.title)),
    );
    for (const [product, alias] of [
      [Products.BACKPACK, '@backpackPrice'],
      [Products.ONESIE, '@onesiePrice'],
    ] as const) {
      const item = cart.product(product.title);
      item.quantity.should('have.text', '1');
      cy.get<number>(alias).then((listPrice) => {
        item.priceCents().should('equal', listPrice); // the cart shows the price of the list
      });
    }

    cart.remove(Products.BACKPACK.title);
    cart.itemNames.should('have.length', 1).and('have.text', Products.ONESIE.title);
    cart.header.cartBadge.should('have.text', '1');

    cy.reload();
    cart.itemNames.should('have.length', 1).and('have.text', Products.ONESIE.title);
  });
});
