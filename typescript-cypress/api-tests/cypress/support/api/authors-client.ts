/** Client for the Authors endpoints: /api/v1/Authors. */
import { BaseClient, type ApiResponse } from './base-client';

/** One method per endpoint. Tests call these methods and never build URLs themselves. */
export class AuthorsClient extends BaseClient {
  static readonly ENDPOINT = '/api/v1/Authors';

  getAuthors(): Cypress.Chainable<ApiResponse> {
    return this.get(AuthorsClient.ENDPOINT);
  }

  // The id is "number | string" on purpose: negative tests send things like "abc".
  getAuthor(id: number | string): Cypress.Chainable<ApiResponse> {
    return this.get(`${AuthorsClient.ENDPOINT}/${id}`);
  }

  getAuthorsByBook(bookId: number | string): Cypress.Chainable<ApiResponse> {
    return this.get(`${AuthorsClient.ENDPOINT}/authors/books/${bookId}`);
  }

  createAuthor(payload: object): Cypress.Chainable<ApiResponse> {
    return this.post(AuthorsClient.ENDPOINT, payload);
  }

  updateAuthor(id: number | string, payload: object): Cypress.Chainable<ApiResponse> {
    return this.put(`${AuthorsClient.ENDPOINT}/${id}`, payload);
  }

  deleteAuthor(id: number | string): Cypress.Chainable<ApiResponse> {
    return this.delete(`${AuthorsClient.ENDPOINT}/${id}`);
  }
}
