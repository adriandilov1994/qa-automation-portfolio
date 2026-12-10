/** First check of a run: is the API up at all? If this fails, every other failure is noise. */
import { AuthorsClient, BooksClient } from '../support/api';
import { expectStatus, reportAs } from '../support/helpers';

const authorsClient = new AuthorsClient();
const booksClient = new BooksClient();

describe('Health check', () => {
  reportAs('Health check');

  it('Authors endpoint is up', { tags: '@smoke' }, () => {
    authorsClient.getAuthors().then((response) => expectStatus(response, 200));
  });

  it('Books endpoint is up', { tags: '@smoke' }, () => {
    booksClient.getBooks().then((response) => expectStatus(response, 200));
  });
});
