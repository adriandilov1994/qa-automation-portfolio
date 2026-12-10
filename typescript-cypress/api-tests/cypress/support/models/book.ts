/** Book resource, as described in Swagger (components/schemas/Book). */
import { z } from 'zod';

export const Book = z.strictObject({
  id: z.int32(),
  // Swagger marks these as "nullable": the API may send null.
  title: z.string().nullable(),
  description: z.string().nullable(),
  pageCount: z.int32(),
  excerpt: z.string().nullable(),
  // e.g. "2026-12-03T10:00:00Z" or "2026-12-09T15:01:19.6105414+00:00"; must be a real date-time.
  publishDate: z.iso.datetime({ offset: true, local: true }),
});
export type Book = z.infer<typeof Book>;

export const BookList = z.array(Book);
