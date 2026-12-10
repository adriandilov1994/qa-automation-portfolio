/** Turns prices shown on the page into numbers. */

const AMOUNT = /\$(\d+)(?:\.(\d{1,2}))?/;

/**
 * '$29.99' or 'Item total: $29.99' -> 2999 (cents).
 *
 * Whole cents, never a float of dollars: 0.1 + 0.2 === 0.30000000000000004 in JavaScript,
 * so sums of prices would not match. Integers add up exactly.
 */
export function parseCents(text: string): number {
  const match = AMOUNT.exec(text);
  if (!match) throw new Error(`No $ amount in '${text}'`);
  const [, dollars, cents = '0'] = match;
  return Number(dollars) * 100 + Number(cents.padEnd(2, '0'));
}
