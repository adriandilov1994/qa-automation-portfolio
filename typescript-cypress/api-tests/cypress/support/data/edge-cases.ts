/**
 * Edge-case values for data-driven tests. Each list was checked against the real API.
 *
 * Keeping them here (and not inside the tests) means:
 * - the test reads as "for every invalid id, expect 400", without a wall of values;
 * - Authors and Books tests share the same lists.
 */
import { INT32_MAX } from './factories';

// Valid format, but nothing has this id -> 404 Not Found
export const NOT_FOUND_IDS = [0, -1, INT32_MAX];

// The API can't even read it as an int32 -> 400 Bad Request
export const INVALID_IDS = ['abc', '1.5', INT32_MAX + 1];

// Unusual but allowed names: the API must store and return them unchanged.
// The key is the readable name of the case in the test title.
export const EDGE_CASE_NAMES: Record<string, string> = {
  empty: '',
  single_char: 'A',
  cyrillic: 'Иван',
  apostrophe: "O'Brien",
  hyphen: 'Anne-Marie',
  '255_chars': 'x'.repeat(255),
};
