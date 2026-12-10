import * as allure from 'allure-js-commons';

/**
 * A user action as one Allure step, so the report reads like a manual test case:
 * "Log in as standard_user" with its Cypress commands inside.
 * The body only queues Cypress commands; it returns nothing.
 */
export function step(name: string, body: () => void): void {
  void allure.step(name, () => {
    body();
  });
}

/** Where the tests of a spec file appear in the Allure report (Behaviors tab). Call it in a describe(). */
export function reportAs(feature: string): void {
  beforeEach(() => {
    void allure.feature(feature);
  });
}
