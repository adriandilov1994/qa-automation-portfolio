/** Error body the API returns for 400 and 404 (standard "Problem Details", RFC 7807). */
import { z } from 'zod';

export const ProblemDetails = z.strictObject({
  // Every field is optional: the standard allows any of them to be missing.
  type: z.string().optional(),
  title: z.string().optional(),
  status: z.int().optional(),
  detail: z.string().optional(),
  instance: z.string().optional(),
  traceId: z.string().optional(),
  // Only on 400 validation errors, e.g. {"id": ["The value 'abc' is not valid."]}
  errors: z.record(z.string(), z.array(z.string())).optional(),
});
export type ProblemDetails = z.infer<typeof ProblemDetails>;
