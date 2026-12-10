/**
 * Models: zod schemas that describe and validate the API's JSON (the contract), and their TypeScript types.
 * `Author.parse(json)` returns a typed Author, or fails the test if a field is missing, renamed,
 * of the wrong type, or unknown.
 */
export { Author, AuthorList } from './author';
export { Book, BookList } from './book';
export { ProblemDetails } from './problem-details';
