/** DELETE /api/v1/Books/{id} */
import { BooksClient } from '../../support/api';
import { existingBook, newBook } from '../../support/data';
import { expectStatus, itKnownBug, reportAs } from '../../support/helpers';

const booksClient = new BooksClient();

describe('Delete book', { tags: '@regression' }, () => {
  reportAs('Books', 'Delete book');

  it('deletes a book', { tags: '@smoke' }, () => {
    existingBook().then((book) => {
      booksClient.deleteBook(book.id).then((response) => {
        expectStatus(response, 200);
        expect(response.text).to.equal(''); // nothing to return after a delete
      });
    });
  });

  describe('negative', { tags: '@negative' }, () => {
    it('rejects an invalid id', () => {
      booksClient.deleteBook('abc').then((response) => expectStatus(response, 400));
    });

    // Expected: 404, there is nothing to delete. Assumption: REST convention, not written in Swagger.
    itKnownBug('returns 404 for a book that does not exist', 'returns 200 for a missing book, expected 404', () => {
      newBook().then((book) => {
        booksClient.deleteBook(book.id).then((response) => expectStatus(response, 404));
      });
    });
  });
});
