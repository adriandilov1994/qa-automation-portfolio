/** Author resource, as described in Swagger (components/schemas/Author). */
import { z } from 'zod';

// strictObject: an unknown field is an error. If the API starts sending a field we don't know about,
// the contract changed and the test should fail.
export const Author = z.strictObject({
  id: z.int32(),
  idBook: z.int32(),
  // Swagger marks these as "nullable": the API may send null.
  firstName: z.string().nullable(),
  lastName: z.string().nullable(),
});
export type Author = z.infer<typeof Author>;

export const AuthorList = z.array(Author);
