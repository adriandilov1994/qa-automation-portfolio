/** DELETE /api/v1/Authors/{id} */
import { AuthorsClient } from '../../support/api';
import { existingAuthor, newAuthor } from '../../support/data';
import { expectStatus, itKnownBug, reportAs } from '../../support/helpers';

const authorsClient = new AuthorsClient();

describe('Delete author', { tags: '@regression' }, () => {
  reportAs('Authors', 'Delete author');

  it('deletes an author', { tags: '@smoke' }, () => {
    existingAuthor().then((author) => {
      authorsClient.deleteAuthor(author.id).then((response) => {
        expectStatus(response, 200);
        expect(response.text).to.equal(''); // nothing to return after a delete
      });
    });
  });

  describe('negative', { tags: '@negative' }, () => {
    it('rejects an invalid id', () => {
      authorsClient.deleteAuthor('abc').then((response) => expectStatus(response, 400));
    });

    // Expected: 404, there is nothing to delete. Assumption: REST convention, not written in Swagger.
    itKnownBug(
      'returns 404 for an author that does not exist',
      'returns 200 for a missing author, expected 404',
      () => {
        newAuthor().then((author) => {
          authorsClient.deleteAuthor(author.id).then((response) => expectStatus(response, 404));
        });
      },
    );
  });
});
