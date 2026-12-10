/** PUT /api/v1/Authors/{id} */
import { AuthorsClient } from '../../support/api';
import { buildAuthor, existingAuthor, newAuthor } from '../../support/data';
import { expectStatus, itKnownBug, reportAs } from '../../support/helpers';
import { Author } from '../../support/models';

const authorsClient = new AuthorsClient();

describe('Update author', { tags: '@regression' }, () => {
  reportAs('Authors', 'Update author');

  it('updates an author', { tags: '@smoke' }, () => {
    existingAuthor().then((existing) => {
      const changed = buildAuthor(existing.id); // same id, new values
      authorsClient.updateAuthor(existing.id, changed).then((response) => {
        expectStatus(response, 200);
        expect(Author.parse(response.body)).to.deep.equal(changed);
      });
    });
  });

  describe('negative', { tags: '@negative' }, () => {
    it('rejects an invalid id', () => {
      newAuthor().then((author) => {
        authorsClient.updateAuthor('abc', author).then((response) => expectStatus(response, 400));
      });
    });

    // Expected: 404, there is nothing to update. Assumption: REST convention, not written in Swagger.
    itKnownBug(
      'returns 404 for an author that does not exist',
      'returns 200 for a missing author, expected 404',
      () => {
        newAuthor().then((author) => {
          authorsClient.updateAuthor(author.id, author).then((response) => expectStatus(response, 404));
        });
      },
    );
  });

  // Not tested on purpose: PUT with a different id in the URL and in the body.
  // Swagger does not say if changing an id via PUT is allowed. Add the test once that is clarified.
});
