/**
 * Known bugs: the Cypress version of pytest's strict xfail.
 *
 * A test for a known bug still checks the EXPECTED behaviour, so it fails while the bug is there.
 * That failure is turned into "pending" (Allure: skipped, with the bug in the title), so:
 * - the run stays green and CI shows a real regression instead of being always red;
 * - the bug stays visible in the summary ("10 pending") and in the report;
 * - if the bug is fixed, the test reaches its end and FAILS on purpose ("XPASS"),
 *   a reminder to remove itKnownBug() and turn it into a normal it().
 * Only a failed status check (StatusMismatchError) counts as the bug. Any other error,
 * such as no connection or an invalid body, still fails the run.
 */
import * as allure from 'allure-js-commons';
import { StatusMismatchError } from './assertions';

// The bug description is stored on the Mocha test itself: the support file and the spec files are
// bundled separately, so a module variable would not be shared between them.
type KnownBugTest = Mocha.Runnable & { knownBug?: string };

/** Called once from cypress/support/e2e.ts. Registered after Allure, so it decides last. */
export function registerKnownBugHandler(): void {
  Cypress.on('fail', (error, runnable: KnownBugTest) => {
    if (runnable.knownBug !== undefined && error.name === StatusMismatchError.name) {
      runnable.skip(); // the expected failure: report the test as pending, not failed
    }
    throw error;
  });
}

/** Like it(), for a test that fails because of a known bug in the API (see README, "Findings"). */
export function itKnownBug(title: string, bug: string, testFn: () => void): void {
  const test: KnownBugTest = it(`${title} [BUG: ${bug}]`, { tags: ['@known-bug'] }, () => {
    void allure.tag('known-bug');
    void allure.description(`Known bug: ${bug}. The test checks the expected behaviour and is reported as skipped.`);
    testFn();
    cy.then(() => {
      throw new Error(`XPASS: the bug "${bug}" seems fixed, the test passed. Replace itKnownBug() with it().`);
    });
  });
  test.knownBug = bug;
}
