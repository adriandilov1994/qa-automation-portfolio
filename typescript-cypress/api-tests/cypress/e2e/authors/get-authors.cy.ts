/** GET /api/v1/Authors, GET /api/v1/Authors/{id}, GET /api/v1/Authors/authors/books/{idBook} */
import { AuthorsClient } from '../../support/api';
import { existingAuthor, INVALID_IDS, NOT_FOUND_IDS } from '../../support/data';
import { expectError, expectStatus, reportAs } from '../../support/helpers';
import { Author, AuthorList } from '../../support/models';

const authorsClient = new AuthorsClient();

describe('Get authors', { tags: '@regression' }, () => {
  reportAs('Authors', 'Get authors');

  // ---------- GET /Authors ----------

  it('returns a valid list of authors', { tags: '@smoke' }, () => {
    authorsClient.getAuthors().then((response) => {
      expectStatus(response, 200);
      const authors = AuthorList.parse(response.body); // every item must match the Author schema
      expect(authors).to.have.length.greaterThan(0);
    });
  });

  it('returns authors with unique ids', () => {
    authorsClient.getAuthors().then((response) => {
      const ids = AuthorList.parse(response.body).map((author) => author.id);
      expect(new Set(ids).size, 'found duplicated author ids').to.equal(ids.length);
    });
  });

  // ---------- GET /Authors/{id} ----------

  it('returns an author by id', { tags: '@smoke' }, () => {
    existingAuthor().then((existing) => {
      authorsClient.getAuthor(existing.id).then((response) => {
        expectStatus(response, 200);
        expect(Author.parse(response.body).id).to.equal(existing.id);
      });
    });
  });

  describe('negative', { tags: '@negative' }, () => {
    for (const id of NOT_FOUND_IDS) {
      it(`returns 404 for an author that does not exist: ${id}`, () => {
        authorsClient.getAuthor(id).then((response) => {
          const error = expectError(response, 404);
          expect(error.title).to.equal('Not Found');
        });
      });
    }

    for (const id of INVALID_IDS) {
      it(`returns 400 for an invalid id: ${id}`, () => {
        authorsClient.getAuthor(id).then((response) => {
          const error = expectError(response, 400);
          expect(error.errors, 'the error points at the wrong field').to.have.property('id');
        });
      });
    }
  });

  // ---------- GET /Authors/authors/books/{idBook} ----------

  it('returns only the authors of the given book', () => {
    const bookId = 1;
    authorsClient.getAuthorsByBook(bookId).then((response) => {
      expectStatus(response, 200);
      const authors = AuthorList.parse(response.body);
      expect(authors).to.have.length.greaterThan(0);
      expect(authors.every((author) => author.idBook === bookId)).to.equal(true);
    });
  });

  it('returns an empty list for a book without authors', () => {
    // A filter that matches nothing is not an error: 200 with an empty list.
    authorsClient.getAuthorsByBook(999_999).then((response) => {
      expectStatus(response, 200);
      expect(response.body).to.deep.equal([]);
    });
  });

  it('returns 400 for an invalid book id', { tags: '@negative' }, () => {
    authorsClient.getAuthorsByBook('abc').then((response) => expectStatus(response, 400));
  });
});
