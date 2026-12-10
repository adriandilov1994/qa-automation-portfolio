/**
 * Data a test starts from, fetched from the API: the Cypress version of pytest fixtures.
 * Every call gets fresh data, so no test depends on another and they can run in any order.
 */
import { AuthorsClient, BooksClient } from '../api';
import { AuthorList, BookList, type Author, type Book } from '../models';
import { buildAuthor, buildBook, freeId } from './factories';

const authorsClient = new AuthorsClient();
const booksClient = new BooksClient();

/** An author that already exists in the API (the first one in the list). */
export function existingAuthor(): Cypress.Chainable<Author> {
  return authorsClient.getAuthors().then((response) => AuthorList.parse(response.body)[0]);
}

/** A valid author whose id does not exist yet. Not sent to the API: the test does that. */
export function newAuthor(): Cypress.Chainable<Author> {
  return authorsClient
    .getAuthors()
    .then((response) => buildAuthor(freeId(AuthorList.parse(response.body).map((author) => author.id))));
}

/** A book that already exists in the API (the first one in the list). */
export function existingBook(): Cypress.Chainable<Book> {
  return booksClient.getBooks().then((response) => BookList.parse(response.body)[0]);
}

/** A valid book whose id does not exist yet. Not sent to the API: the test does that. */
export function newBook(): Cypress.Chainable<Book> {
  return booksClient
    .getBooks()
    .then((response) => buildBook(freeId(BookList.parse(response.body).map((book) => book.id))));
}

// ---------- Cleanup (not needed here, on purpose) ----------
// A real API saves what a test creates, so the test must delete it afterwards: otherwise the
// test environment fills up with test data. The Cypress way is an afterEach() that deletes what the
// test created (it runs even if the test failed). This fake API saves nothing (POST and DELETE change
// nothing), so such a cleanup would do nothing and is left out.
