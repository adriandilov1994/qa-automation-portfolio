/**
 * Custom commands. Only one: find elements by their data-test attribute, the stable locator saucedemo
 * gives every element. CSS classes and XPath change with the design; data-test is there for tests.
 */
declare global {
  // eslint-disable-next-line @typescript-eslint/no-namespace
  namespace Cypress {
    interface Chainable {
      /** `cy.getByTestId('login-button')` finds `[data-test="login-button"]` (in the subject, if chained). */
      getByTestId(testId: string): Chainable<JQuery<HTMLElement>>;
    }
  }
}

Cypress.Commands.add('getByTestId', { prevSubject: ['optional', 'element'] }, (subject, testId) => {
  const selector = `[data-test="${testId}"]`;
  return subject ? cy.wrap(subject, { log: false }).find(selector) : cy.get(selector);
});

export {};
