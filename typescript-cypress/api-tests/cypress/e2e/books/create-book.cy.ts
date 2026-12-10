/**
 * POST /api/v1/Books
 *
 * Note: this fake API does not save anything, so we check the response only.
 */
import { BooksClient } from '../../support/api';
import { existingBook, newBook } from '../../support/data';
import { expectStatus, itKnownBug, reportAs } from '../../support/helpers';
import { Book } from '../../support/models';

const booksClient = new BooksClient();

// A field with a value of the wrong type: the API can't read it -> 400.
const WRONG_FIELD_TYPES = [
  { caseName: 'id not a number', field: 'id', badValue: 'abc' },
  { caseName: 'pageCount not a number', field: 'pageCount', badValue: 'many' },
  { caseName: 'publishDate not a date', field: 'publishDate', badValue: 'not-a-date' },
];

describe('Create book', { tags: '@regression' }, () => {
  reportAs('Books', 'Create book');

  it('creates a book', { tags: '@smoke' }, () => {
    newBook().then((book) => {
      booksClient.createBook(book).then((response) => {
        expectStatus(response, 200); // Swagger documents 200 for POST
        expect(Book.parse(response.body)).to.deep.equal(book); // every field comes back exactly as sent
      });
    });
  });

  it('creates a book without the optional texts (Swagger marks them as nullable)', () => {
    newBook().then((newOne) => {
      const book = { ...newOne, title: null, description: null, excerpt: null };
      booksClient.createBook(book).then((response) => {
        expectStatus(response, 200);
        expect(Book.parse(response.body)).to.deep.equal(book);
      });
    });
  });

  describe('negative', { tags: '@negative' }, () => {
    for (const { caseName, field, badValue } of WRONG_FIELD_TYPES) {
      it(`rejects a field of the wrong type: ${caseName}`, () => {
        newBook().then((book) => {
          booksClient.createBook({ ...book, [field]: badValue }).then((response) => expectStatus(response, 400));
        });
      });
    }

    // Expected: 409 Conflict, ids must be unique. Assumption: REST convention, not written in Swagger.
    itKnownBug('rejects an id that already exists', 'returns 200 for a duplicate id, expected 409', () => {
      existingBook().then((book) => {
        booksClient.createBook(book).then((response) => expectStatus(response, 409));
      });
    });

    // Expected: 400, id, pageCount and publishDate are required. Source: Swagger marks them as not nullable.
    itKnownBug('rejects an empty body', 'returns 200 for an empty body, expected 400', () => {
      booksClient.createBook({}).then((response) => expectStatus(response, 400));
    });

    // Expected: 400, unknown fields are not allowed. Source: Swagger says additionalProperties: false.
    itKnownBug('rejects an unknown field', 'returns 200 for an unknown field, expected 400', () => {
      newBook().then((book) => {
        booksClient.createBook({ ...book, isbn: 'unknown field' }).then((response) => expectStatus(response, 400));
      });
    });
  });
});
