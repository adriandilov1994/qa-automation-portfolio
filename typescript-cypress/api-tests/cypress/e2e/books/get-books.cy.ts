/** GET /api/v1/Books, GET /api/v1/Books/{id} */
import { BooksClient } from '../../support/api';
import { existingBook, INVALID_IDS, NOT_FOUND_IDS } from '../../support/data';
import { expectError, expectStatus, reportAs } from '../../support/helpers';
import { Book, BookList } from '../../support/models';

const booksClient = new BooksClient();

describe('Get books', { tags: '@regression' }, () => {
  reportAs('Books', 'Get books');

  it('returns a valid list of books', { tags: '@smoke' }, () => {
    booksClient.getBooks().then((response) => {
      expectStatus(response, 200);
      const books = BookList.parse(response.body); // every item must match the Book schema
      expect(books).to.have.length.greaterThan(0);
    });
  });

  it('returns books with unique ids', () => {
    booksClient.getBooks().then((response) => {
      const ids = BookList.parse(response.body).map((book) => book.id);
      expect(new Set(ids).size, 'found duplicated book ids').to.equal(ids.length);
    });
  });

  it('returns a book by id', { tags: '@smoke' }, () => {
    existingBook().then((existing) => {
      booksClient.getBook(existing.id).then((response) => {
        expectStatus(response, 200);
        expect(Book.parse(response.body).id).to.equal(existing.id);
      });
    });
  });

  describe('negative', { tags: '@negative' }, () => {
    for (const id of NOT_FOUND_IDS) {
      it(`returns 404 for a book that does not exist: ${id}`, () => {
        booksClient.getBook(id).then((response) => {
          const error = expectError(response, 404);
          expect(error.title).to.equal('Not Found');
        });
      });
    }

    for (const id of INVALID_IDS) {
      it(`returns 400 for an invalid id: ${id}`, () => {
        booksClient.getBook(id).then((response) => {
          const error = expectError(response, 400);
          expect(error.errors, 'the error points at the wrong field').to.have.property('id');
        });
      });
    }
  });
});
