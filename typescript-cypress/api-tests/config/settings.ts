/**
 * Loads the test framework settings from files and environment variables.
 *
 * Where values come from, in order (a later source overrides an earlier one):
 *
 * 1. config/environments/<TEST_ENV>.env - committed, one file per environment
 * 2. .env in the project root            - your local overrides, NOT committed
 * 3. Real environment variables          - e.g. set in the terminal or by CI
 *
 * Which environment file is used is decided by TEST_ENV (default: "dev").
 * Runs in Node (cypress.config.ts), before the first test: a missing or invalid value stops the run.
 */
import { existsSync, readdirSync, readFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';
import { parseEnv } from 'node:util';

const PROJECT_ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const ENVIRONMENTS_DIR = join(PROJECT_ROOT, 'config', 'environments');
const LOCAL_ENV_FILE = join(PROJECT_ROOT, '.env');
const DEFAULT_ENV = 'dev';

// Every setting the framework knows about. Anything else in the files is ignored.
const KNOWN_KEYS = ['BASE_URL', 'TIMEOUT', 'RETRY_TOTAL', 'RETRY_BACKOFF_FACTOR'] as const;
type Key = (typeof KNOWN_KEYS)[number];

/** All settings in one typed, read-only object. */
export interface Settings {
  readonly env: string;
  readonly baseUrl: string;
  readonly timeoutMs: number;
  readonly retryTotal: number;
  readonly retryBackoffMs: number;
}

/** Read a .env-style file; a missing file simply gives no values. */
function readFile(path: string): Record<string, string> {
  if (!existsSync(path)) return {};
  return parseEnv(readFileSync(path, 'utf-8')) as Record<string, string>;
}

function toNumber(values: Record<Key, string>, key: Key): number {
  const value = Number(values[key]);
  if (values[key].trim() === '' || !Number.isFinite(value) || value < 0) {
    throw new Error(`${key} must be a number, 0 or more, got '${values[key]}'`);
  }
  return value;
}

function toWholeNumber(values: Record<Key, string>, key: Key): number {
  const value = toNumber(values, key);
  if (!Number.isInteger(value)) throw new Error(`${key} must be a whole number, got '${values[key]}'`);
  return value;
}

/** Build Settings by merging all sources. Fails fast if something is missing or invalid. */
export function loadSettings(): Settings {
  const localValues = readFile(LOCAL_ENV_FILE);
  const envName = process.env.TEST_ENV || localValues.TEST_ENV || DEFAULT_ENV;

  const envFile = join(ENVIRONMENTS_DIR, `${envName}.env`);
  if (!existsSync(envFile)) {
    const available = readdirSync(ENVIRONMENTS_DIR)
      .filter((name) => name.endsWith('.env'))
      .map((name) => name.replace(/\.env$/, ''));
    throw new Error(`Unknown TEST_ENV '${envName}'. Available environments: ${available.join(', ')}`);
  }

  const merged: Record<string, string> = { ...readFile(envFile), ...localValues };
  for (const key of KNOWN_KEYS) {
    const fromProcess = process.env[key];
    if (fromProcess) merged[key] = fromProcess;
  }

  const missing = KNOWN_KEYS.filter((key) => !merged[key]);
  if (missing.length > 0) {
    throw new Error(`Missing settings for environment '${envName}': ${missing.join(', ')}`);
  }
  const values = merged as Record<Key, string>;

  return {
    env: envName,
    baseUrl: values.BASE_URL.replace(/\/+$/, ''),
    timeoutMs: toNumber(values, 'TIMEOUT') * 1000,
    retryTotal: toWholeNumber(values, 'RETRY_TOTAL'),
    retryBackoffMs: toNumber(values, 'RETRY_BACKOFF_FACTOR') * 1000,
  };
}
