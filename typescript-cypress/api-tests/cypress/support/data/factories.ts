/**
 * Factories: one call gives you a valid, random object for a test.
 *
 * The client chooses the id of a new record, so it must be one that does not exist yet:
 *
 *     const author = buildAuthor(freeId(existingAuthors.map((a) => a.id)));
 *
 * A variation for an edge case changes just one field:
 *
 *     const author = { ...buildAuthor(id), firstName: '' };
 */
import { faker } from '@faker-js/faker';
import type { Author, Book } from '../models';

// Limits of a C# int32, the type Swagger gives for every id and number in this API.
export const INT32_MAX = 2_147_483_647;

// This fake API builds its data again on every request, so the number of authors moves
// between calls (we saw 594 to 619). A margin above the highest id keeps us clear of that.
const FREE_ID_MARGIN = 1_000;

/** An id that is not used by any existing record. */
export function freeId(existingIds: number[]): number {
  return Math.max(0, ...existingIds) + FREE_ID_MARGIN;
}

/** A valid author with the given id and random but realistic values. */
export function buildAuthor(id: number): Author {
  return {
    id,
    idBook: faker.number.int({ min: 1, max: 200 }),
    firstName: faker.person.firstName(),
    lastName: faker.person.lastName(),
  };
}

/** A valid book with the given id and random but realistic values. */
export function buildBook(id: number): Book {
  return {
    id,
    title: faker.lorem.words(4),
    description: faker.lorem.paragraph(),
    pageCount: faker.number.int({ min: 1, max: 1_000 }),
    excerpt: faker.lorem.sentence(),
    // Whole seconds in UTC ("2021-03-04T05:06:07Z"): the API returns the date exactly as it was sent.
    publishDate: faker.date
      .past({ years: 30 })
      .toISOString()
      .replace(/\.\d{3}Z$/, 'Z'),
  };
}
