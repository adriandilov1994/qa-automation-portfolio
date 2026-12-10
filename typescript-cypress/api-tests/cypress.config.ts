import { plugin as cypressGrepPlugin } from '@cypress/grep/plugin';
import { allureCypress } from 'allure-cypress/reporter';
import { defineConfig } from 'cypress';
import { loadSettings } from './config/settings';

// Read and checked once, before the first spec: a wrong setting stops the run with one clear message.
const settings = loadSettings();

export default defineConfig({
  // API tests only: no pages are opened, so no videos or screenshots.
  video: false,
  screenshotOnRunFailure: false,
  // Every request waits this long for an answer.
  responseTimeout: settings.timeoutMs,
  // Public values the tests read with Cypress.expose(). No secrets here: this API has none.
  expose: {
    env: settings.env,
    retryTotal: settings.retryTotal,
    retryBackoffMs: settings.retryBackoffMs,
  },
  e2e: {
    baseUrl: settings.baseUrl,
    specPattern: 'cypress/e2e/**/*.cy.ts',
    supportFile: 'cypress/support/e2e.ts',
    setupNodeEvents(on, config) {
      // Run only tests with a tag: npx cypress run --expose grepTags=@smoke
      cypressGrepPlugin(config);
      allureCypress(on, config, {
        resultsDir: 'allure-results',
        environmentInfo: {
          Environment: settings.env,
          'Base URL': settings.baseUrl,
          Node: process.version,
          OS: `${process.platform} ${process.arch}`,
        },
      });
      return config;
    },
  },
});
