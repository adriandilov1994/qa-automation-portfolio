// Loaded by Cypress before every spec file.
import { register as registerCypressGrep } from '@cypress/grep';
import 'allure-cypress';
import { registerKnownBugHandler } from './helpers/known-bug';

// Lets a run pick tests by tag: npx cypress run --expose grepTags=@smoke
registerCypressGrep();

// Must come after the Allure import: Allure lets the last 'fail' handler decide.
registerKnownBugHandler();
