/** Client for the Books endpoints: /api/v1/Books. */
import { BaseClient, type ApiResponse } from './base-client';

/** One method per endpoint. Tests call these methods and never build URLs themselves. */
export class BooksClient extends BaseClient {
  static readonly ENDPOINT = '/api/v1/Books';

  getBooks(): Cypress.Chainable<ApiResponse> {
    return this.get(BooksClient.ENDPOINT);
  }

  // The id is "number | string" on purpose: negative tests send things like "abc".
  getBook(id: number | string): Cypress.Chainable<ApiResponse> {
    return this.get(`${BooksClient.ENDPOINT}/${id}`);
  }

  createBook(payload: object): Cypress.Chainable<ApiResponse> {
    return this.post(BooksClient.ENDPOINT, payload);
  }

  updateBook(id: number | string, payload: object): Cypress.Chainable<ApiResponse> {
    return this.put(`${BooksClient.ENDPOINT}/${id}`, payload);
  }

  deleteBook(id: number | string): Cypress.Chainable<ApiResponse> {
    return this.delete(`${BooksClient.ENDPOINT}/${id}`);
  }
}
