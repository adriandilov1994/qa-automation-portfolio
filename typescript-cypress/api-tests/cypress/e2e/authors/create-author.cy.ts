/**
 * POST /api/v1/Authors
 *
 * Note: this fake API does not save anything, so we check the response only.
 * A GET after the POST would not find the author.
 */
import { AuthorsClient } from '../../support/api';
import { EDGE_CASE_NAMES, existingAuthor, INT32_MAX, newAuthor } from '../../support/data';
import { expectStatus, itKnownBug, reportAs } from '../../support/helpers';
import { Author } from '../../support/models';

const authorsClient = new AuthorsClient();

describe('Create author', { tags: '@regression' }, () => {
  reportAs('Authors', 'Create author');

  it('creates an author', { tags: '@smoke' }, () => {
    newAuthor().then((author) => {
      authorsClient.createAuthor(author).then((response) => {
        expectStatus(response, 200); // Swagger documents 200 for POST
        expect(Author.parse(response.body)).to.deep.equal(author); // every field comes back exactly as sent
      });
    });
  });

  for (const [caseName, name] of Object.entries(EDGE_CASE_NAMES)) {
    it(`creates an author with an unusual first name: ${caseName}`, () => {
      newAuthor().then((author) => {
        authorsClient.createAuthor({ ...author, firstName: name }).then((response) => {
          expectStatus(response, 200);
          expect(Author.parse(response.body).firstName).to.equal(name);
        });
      });
    });
  }

  it('creates an author without names (Swagger marks them as nullable)', () => {
    newAuthor().then((author) => {
      authorsClient.createAuthor({ ...author, firstName: null, lastName: null }).then((response) => {
        expectStatus(response, 200);
        const created = Author.parse(response.body);
        expect(created.firstName).to.equal(null);
        expect(created.lastName).to.equal(null);
      });
    });
  });

  // ---------- Negative ----------
  // These send hand-made payloads on purpose: the Author type would not even let us build wrong data.

  describe('negative', { tags: '@negative' }, () => {
    for (const badId of ['abc', INT32_MAX + 1]) {
      it(`rejects an id that is not an int32: ${badId}`, () => {
        newAuthor().then((author) => {
          authorsClient.createAuthor({ ...author, id: badId }).then((response) => expectStatus(response, 400));
        });
      });
    }

    // Expected: 409 Conflict, ids must be unique.
    // Assumption: REST convention, not written in Swagger. The API returns 200 and accepts the duplicate.
    itKnownBug('rejects an id that already exists', 'returns 200 for a duplicate id, expected 409', () => {
      existingAuthor().then((author) => {
        authorsClient.createAuthor(author).then((response) => expectStatus(response, 409));
      });
    });

    // Expected: 400, id and idBook are required.
    // Source: Swagger marks them as not nullable. The API returns 200 and fills in id=0, idBook=0.
    itKnownBug('rejects an empty body', 'returns 200 for an empty body, expected 400', () => {
      authorsClient.createAuthor({}).then((response) => expectStatus(response, 400));
    });

    // Expected: 400, unknown fields are not allowed.
    // Source: Swagger says additionalProperties: false. The API returns 200 and silently drops the field.
    itKnownBug('rejects an unknown field', 'returns 200 for an unknown field, expected 400', () => {
      newAuthor().then((author) => {
        authorsClient
          .createAuthor({ ...author, nickname: 'unknown field' })
          .then((response) => expectStatus(response, 400));
      });
    });
  });
});
