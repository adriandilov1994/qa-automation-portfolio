/** Base HTTP client: everything that is the same for every endpoint of the API. */
import * as allure from 'allure-js-commons';

export type HttpMethod = 'GET' | 'POST' | 'PUT' | 'DELETE';

// Temporary server problems that are worth retrying.
const RETRY_STATUS_CODES = [502, 503, 504];

/** What a test gets back: the response, plus the request that produced it (for failure messages). */
export interface ApiResponse {
  status: number;
  statusText: string;
  body: unknown;
  /** Raw body text; empty string when the API sent nothing. */
  text: string;
  durationMs: number;
  request: { method: HttpMethod; url: string; body?: object };
}

/**
 * Sends HTTP requests to the API. Endpoint clients (AuthorsClient, BooksClient) extend it.
 *
 * It does NOT check status codes: a 404 is a valid answer that a negative test wants to see.
 * Checking the response is the job of the test.
 */
export class BaseClient {
  protected get(path: string): Cypress.Chainable<ApiResponse> {
    return this.send('GET', path);
  }

  protected post(path: string, body: object): Cypress.Chainable<ApiResponse> {
    return this.send('POST', path, body);
  }

  protected put(path: string, body: object): Cypress.Chainable<ApiResponse> {
    return this.send('PUT', path, body);
  }

  protected delete(path: string): Cypress.Chainable<ApiResponse> {
    return this.send('DELETE', path);
  }

  /** The one place where every request goes out. The base URL comes from the settings. */
  private send(method: HttpMethod, path: string, body?: object, attempt = 0): Cypress.Chainable<ApiResponse> {
    return cy
      .request({
        method,
        url: path,
        body,
        headers: { Accept: 'application/json' },
        // Let the test see 4xx and 5xx answers instead of failing inside the client.
        failOnStatusCode: false,
      })
      .then((response): Cypress.Chainable<ApiResponse> => {
        const retryTotal = Number(Cypress.expose('retryTotal'));
        if (RETRY_STATUS_CODES.includes(response.status) && method !== 'POST' && attempt < retryTotal) {
          // Temporary server problem: wait (0.5s, 1s, 2s ...) and try again. POST is never sent twice.
          const pauseMs = Number(Cypress.expose('retryBackoffMs')) * 2 ** attempt;
          Cypress.log({ name: 'retry', message: `${response.status}, retry ${attempt + 1} of ${retryTotal}` });
          return cy.wait(pauseMs, { log: false }).then(() => this.send(method, path, body, attempt + 1));
        }
        return cy.wrap(this.toApiResponse(method, path, body, response), { log: false });
      });
  }

  private toApiResponse(
    method: HttpMethod,
    path: string,
    body: object | undefined,
    response: Cypress.Response<unknown>,
  ): ApiResponse {
    const text = toText(response.body);
    // The request and the response are attached to the Allure report.
    if (body !== undefined) {
      void allure.attachment(`Request: ${method} ${path}`, JSON.stringify(body, null, 2), 'application/json');
    }
    void allure.attachment(
      `Response ${response.status}: ${method} ${path}`,
      `${response.status} ${response.statusText} (${response.duration} ms)\n\n${text}`,
      'text/plain',
    );
    return {
      status: response.status,
      statusText: response.statusText,
      body: response.body,
      text,
      durationMs: response.duration,
      request: { method, url: `${Cypress.config('baseUrl')}${path}`, body },
    };
  }
}

/** The body as text: a string stays as it is, JSON is turned back into text, no body is "". */
function toText(body: unknown): string {
  if (body === undefined || body === null) return '';
  return typeof body === 'string' ? body : JSON.stringify(body);
}
