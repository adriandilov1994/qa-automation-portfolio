// Loaded by Cypress before every spec file.
import { register as registerCypressGrep } from '@cypress/grep';
import 'allure-cypress';
import './commands';

// Lets a run pick tests by tag: npx cypress run --expose grepTags=@smoke
registerCypressGrep();
