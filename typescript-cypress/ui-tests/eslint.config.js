// Lint rules: ESLint + typescript-eslint (type-aware) + the Cypress plugin. Formatting is Prettier's job.
import js from '@eslint/js';
import pluginCypress from 'eslint-plugin-cypress';
import tseslint from 'typescript-eslint';

export default tseslint.config(
  { ignores: ['node_modules/', 'allure-results/', 'allure-report/', 'cypress/screenshots/', 'cypress/downloads/'] },
  js.configs.recommended,
  ...tseslint.configs.recommendedTypeChecked,
  pluginCypress.configs.recommended,
  {
    languageOptions: {
      parserOptions: { projectService: true, tsconfigRootDir: import.meta.dirname },
    },
    rules: {
      // Cypress chains look like floating promises but are queued commands, not promises.
      '@typescript-eslint/no-floating-promises': 'off',
      // A fixed wait hides a race condition; the client's retry pause is the only allowed one.
      'cypress/no-unnecessary-waiting': 'error',
    },
  },
  { files: ['eslint.config.js'], ...tseslint.configs.disableTypeChecked },
);
