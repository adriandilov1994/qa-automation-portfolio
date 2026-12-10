/**
 * Cross-API test: a real book from the Books API, and its authors from the Authors API.
 * It checks that the two APIs agree with each other, which no single-endpoint test can do.
 */
import { AuthorsClient, BooksClient } from '../support/api';
import { expectStatus, reportAs } from '../support/helpers';
import { AuthorList, BookList } from '../support/models';

const authorsClient = new AuthorsClient();
const booksClient = new BooksClient();

// Both ends of the list.
const POSITIONS = [
  { caseName: 'first book', pick: <T>(items: T[]) => items[0] },
  { caseName: 'last book', pick: <T>(items: T[]) => items[items.length - 1] },
];

describe('Authors of a book', { tags: '@regression' }, () => {
  reportAs('Books + Authors', 'Authors of a book');

  for (const { caseName, pick } of POSITIONS) {
    it(`a real book has its authors: ${caseName}`, { tags: '@smoke' }, () => {
      // Arrange: take a real book from the Books API.
      booksClient.getBooks().then((booksResponse) => {
        const book = pick(BookList.parse(booksResponse.body));

        // Act: ask the Authors API for the authors of that book.
        authorsClient.getAuthorsByBook(book.id).then((response) => {
          // Assert: the book has authors, and every one of them really belongs to it.
          expectStatus(response, 200);
          const authors = AuthorList.parse(response.body);
          expect(authors, `authors of book ${book.id}`).to.have.length.greaterThan(0);
          expect(authors.every((author) => author.idBook === book.id)).to.equal(true);
        });
      });
    });
  }
});
