import * as allure from 'allure-js-commons';

/** Where the tests of a spec file appear in the Allure report (Behaviors tab). Call it in a describe(). */
export function reportAs(feature: string, story?: string): void {
  beforeEach(() => {
    void allure.feature(feature);
    if (story) void allure.story(story);
  });
}
