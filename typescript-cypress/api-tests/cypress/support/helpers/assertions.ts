/**
 * Assertions for API responses that explain themselves when they fail.
 *
 * A plain `expect(response.status).to.equal(200)` fails with only "expected 404 to equal 200".
 * These helpers add what you need to understand the failure without running it again:
 * the request, the response status and the response body.
 */
import type { ApiResponse } from '../api';
import { ProblemDetails } from '../models';

// Long bodies (e.g. the list of 600 authors) are cut, so the message stays readable.
const MAX_BODY_CHARS = 1_000;

/** A status check failed. Its own class, so a known bug (see known-bug.ts) can tell it from other errors. */
export class StatusMismatchError extends Error {
  override name = 'StatusMismatchError';
}

/** The request and the response as readable text, for failure messages. */
export function describeResponse(response: ApiResponse): string {
  let body = response.text || '<empty>';
  if (body.length > MAX_BODY_CHARS) body = `${body.slice(0, MAX_BODY_CHARS)}... (cut)`;
  return (
    `\n  Request:  ${response.request.method} ${response.request.url}` +
    `\n  Response: ${response.status} ${response.statusText}` +
    `\n  Body:     ${body}`
  );
}

/** Fail with the full request and response if the status code is not the expected one. */
export function expectStatus(response: ApiResponse, expected: number): void {
  if (response.status !== expected) {
    throw new StatusMismatchError(`Expected status ${expected}, got ${response.status}${describeResponse(response)}`);
  }
  // Shown in the Cypress command log (and as a step in Allure), like a passed assertion.
  Cypress.log({ name: 'status', message: `${response.status} as expected` });
}

/**
 * Check the status code AND that the body is a valid error (Problem Details).
 * Returns the parsed error, so the test can check more (e.g. which field was wrong).
 */
export function expectError(response: ApiResponse, expectedStatus: number): ProblemDetails {
  expectStatus(response, expectedStatus);
  const error = ProblemDetails.parse(response.body);
  expect(error.status, `status in the error body${describeResponse(response)}`).to.equal(expectedStatus);
  return error;
}
