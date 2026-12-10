/** The product list: sorting, adding to the cart, product details. */
import { Products } from '../support/data';
import { SortOption } from '../support/pages';
import { startOnInventory } from '../support/start';
import { parseCents, reportAs } from '../support/utils';

const texts = ($elements: JQuery<HTMLElement>) => Cypress._.map($elements, (element) => element.innerText);

describe('Product list', () => {
  reportAs('Product list');

  for (const [optionName, option] of Object.entries({
    'name Z to A': SortOption.NAME_Z_TO_A,
    'price low to high': SortOption.PRICE_LOW_TO_HIGH,
    'price high to low': SortOption.PRICE_HIGH_TO_LOW,
  })) {
    it(`sorting orders the products: ${optionName}`, () => {
      const inventory = startOnInventory();
      // The expected order is computed from what the page shows, not hardcoded: new products don't break the test.
      inventory.itemNames.then(texts).then((names) => {
        inventory.itemPrices.then(texts).then((prices) => {
          inventory.sortBy(option);

          if (option === SortOption.NAME_Z_TO_A) {
            inventory.itemNames.should(($names) => expect(texts($names)).to.deep.equal([...names].sort().reverse()));
          } else {
            // Prices only: two products with the same price may come in either order.
            const byPrice = [...prices].sort((a, b) => parseCents(a) - parseCents(b));
            const expected = option === SortOption.PRICE_HIGH_TO_LOW ? byPrice.reverse() : byPrice;
            inventory.itemPrices.should(($prices) => expect(texts($prices)).to.deep.equal(expected));
          }
        });
      });
    });
  }

  it('add and remove from the list update the cart badge', { tags: '@smoke' }, () => {
    const inventory = startOnInventory();
    const backpack = inventory.product(Products.BACKPACK.title);
    const onesie = inventory.product(Products.ONESIE.title);

    backpack.addToCart();
    onesie.addToCart();
    inventory.header.cartBadge.should('have.text', '2');
    backpack.removeButton.should('be.visible');
    onesie.removeButton.should('be.visible');

    backpack.remove();
    inventory.header.cartBadge.should('have.text', '1');
    backpack.addButton.should('be.visible');

    onesie.remove();
    inventory.header.cartBadge.should('not.exist'); // an empty cart shows no badge, not "0"
  });

  for (const [key, product] of Object.entries(Products)) {
    it(`the details page matches the list: ${key.toLowerCase()}`, () => {
      const inventory = startOnInventory();
      const card = inventory.product(product.title);

      card.description.invoke('text').then((description) => {
        card.priceCents().then((price) => {
          const details = card.openDetails().product;

          details.name.should('have.text', product.title);
          details.description.should('have.text', description);
          details.priceCents().should('equal', price);
        });
      });
    });
  }
});
