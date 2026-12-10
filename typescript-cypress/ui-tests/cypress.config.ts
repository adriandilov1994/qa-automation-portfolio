import { plugin as cypressGrepPlugin } from '@cypress/grep/plugin';
import { allureCypress } from 'allure-cypress/reporter';
import { defineConfig } from 'cypress';
import { loadSettings } from './config/settings';

// Read and checked once, before the first spec: a wrong setting stops the run with one clear message.
const settings = loadSettings();

export default defineConfig({
  // How long commands (get, click) and assertions (should) keep retrying before they fail.
  defaultCommandTimeout: settings.timeoutMs,
  pageLoadTimeout: settings.timeoutMs * 3,
  viewportWidth: 1280,
  viewportHeight: 800,
  // A failed test keeps a screenshot (attached to the Allure report); no videos.
  video: false,
  screenshotOnRunFailure: true,
  // Public values, read with Cypress.expose().
  expose: { username: settings.username },
  // Secrets, read with cy.env(): not visible to code running in the page, and kept out of the command log.
  env: { password: settings.password },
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
          'Base URL': settings.baseUrl,
          User: settings.username,
          Node: process.version,
          OS: `${process.platform} ${process.arch}`,
        },
      });
      return config;
    },
  },
});
