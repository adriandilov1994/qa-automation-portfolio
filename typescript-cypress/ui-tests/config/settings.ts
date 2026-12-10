/**
 * Settings from .env and environment variables (environment variables win).
 *
 * Nothing about the environment is hardcoded. A required value that is missing, or an invalid one,
 * stops the run before the first test with one message that names it.
 * Runs in Node (cypress.config.ts).
 */
import { existsSync, readFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseEnv } from 'node:util';

const ENV_FILE = join(dirname(fileURLToPath(import.meta.url)), '..', '.env');

const REQUIRED = ['SAUCE_BASE_URL', 'SAUCE_PASSWORD'] as const;
const DEFAULTS = { SAUCE_USERNAME: 'standard_user', SAUCE_TIMEOUT: '10' };

export interface Settings {
  readonly baseUrl: string;
  readonly username: string;
  /** The password of the demo users. Passed to the tests as a Cypress secret (cy.env), never logged. */
  readonly password: string;
  readonly timeoutMs: number;
}

export function loadSettings(): Settings {
  const fromFile = existsSync(ENV_FILE) ? (parseEnv(readFileSync(ENV_FILE, 'utf-8')) as Record<string, string>) : {};
  const read = (key: string): string | undefined => process.env[key] || fromFile[key] || undefined;

  const missing = REQUIRED.filter((key) => !read(key));
  if (missing.length > 0) {
    throw new Error(
      `Missing settings: ${missing.join(', ')}. Copy .env.example to .env, or set them as environment variables.`,
    );
  }

  const timeoutText = read('SAUCE_TIMEOUT') ?? DEFAULTS.SAUCE_TIMEOUT;
  const timeout = Number(timeoutText);
  if (!Number.isFinite(timeout) || timeout <= 0) {
    throw new Error(`SAUCE_TIMEOUT must be a positive number of seconds, got '${timeoutText}'`);
  }

  return {
    baseUrl: read('SAUCE_BASE_URL')!.replace(/\/+$/, ''),
    username: read('SAUCE_USERNAME') ?? DEFAULTS.SAUCE_USERNAME,
    password: read('SAUCE_PASSWORD')!,
    timeoutMs: timeout * 1000,
  };
}
