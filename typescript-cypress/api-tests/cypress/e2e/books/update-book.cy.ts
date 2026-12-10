/** PUT /api/v1/Books/{id} */
import { BooksClient } from '../../support/api';
import { buildBook, existingBook, newBook } from '../../support/data';
import { expectStatus, itKnownBug, reportAs } from '../../support/helpers';
import { Book } from '../../support/models';

const booksClient = new BooksClient();

describe('Update book', { tags: '@regression' }, () => {
  reportAs('Books', 'Update book');

  it('updates a book', { tags: '@smoke' }, () => {
    existingBook().then((existing) => {
      const changed = buildBook(existing.id); // same id, new values
      booksClient.updateBook(existing.id, changed).then((response) => {
        expectStatus(response, 200);
        expect(Book.parse(response.body)).to.deep.equal(changed);
      });
    });
  });

  describe('negative', { tags: '@negative' }, () => {
    it('rejects an invalid id', () => {
      newBook().then((book) => {
        booksClient.updateBook('abc', book).then((response) => expectStatus(response, 400));
      });
    });

    // Expected: 404, there is nothing to update. Assumption: REST convention, not written in Swagger.
    itKnownBug('returns 404 for a book that does not exist', 'returns 200 for a missing book, expected 404', () => {
      newBook().then((book) => {
        booksClient.updateBook(book.id, book).then((response) => expectStatus(response, 404));
      });
    });
  });

  // Not tested on purpose: PUT with a different id in the URL and in the body (see the Authors tests).
});
