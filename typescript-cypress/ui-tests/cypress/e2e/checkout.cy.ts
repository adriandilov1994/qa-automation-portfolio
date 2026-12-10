/** Checkout: the full purchase and the required fields of the form. */
import { randomCustomer, type Customer } from '../support/data';
import { startOnCart } from '../support/start';
import { reportAs } from '../support/utils';

// Observed on saucedemo (e.g. $29.99 -> tax $2.40). Not documented anywhere: in a real project, confirm with the PO.
const TAX_RATE = 0.08;

const REQUIRED_FIELDS: { field: keyof Customer; error: string }[] = [
  { field: 'firstName', error: 'Error: First Name is required' },
  { field: 'lastName', error: 'Error: Last Name is required' },
  { field: 'postalCode', error: 'Error: Postal Code is required' },
];

describe('Checkout', () => {
  reportAs('Checkout');

  it('completes an order with correct totals', { tags: '@smoke' }, () => {
    const cart = startOnCart();

    cart.itemNames.then(($names) => {
      const names = Cypress._.map($names, 'innerText');
      const prices: number[] = [];
      for (const name of names)
        cart
          .product(name)
          .priceCents()
          .then((price) => prices.push(price));

      const overview = cart.checkout().continueToOverview(randomCustomer());

      overview.itemNames.should(($overviewNames) =>
        expect(Cypress._.map($overviewNames, 'innerText')).to.deep.equal(names),
      );
      overview.subtotalCents().then((subtotal) => {
        expect(subtotal, 'item total = sum of the cart prices').to.equal(Cypress._.sum(prices));
        overview.taxCents().then((tax) => {
          expect(tax, 'tax = 8% of the item total, rounded to the cent').to.equal(Math.round(subtotal * TAX_RATE));
          overview.totalCents().should('equal', subtotal + tax);
        });
      });

      const complete = overview.finish();

      complete.confirmationHeader.should('have.text', 'Thank you for your order!');
      complete.header.cartBadge.should('not.exist'); // the cart is emptied after the order
    });
  });

  for (const { field, error } of REQUIRED_FIELDS) {
    it(`the form requires ${field}`, () => {
      const info = startOnCart().checkout();

      info.submitForm({ ...randomCustomer(), [field]: '' });

      info.errorMessage.should('have.text', error);
      cy.location('pathname').should('eq', info.path);
    });
  }
});
