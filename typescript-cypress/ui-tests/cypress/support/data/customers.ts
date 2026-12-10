import { faker } from '@faker-js/faker';

/** What the checkout form asks for. */
export interface Customer {
  firstName: string;
  lastName: string;
  postalCode: string;
}

/** A new customer for every call, so no test depends on fixed data. */
export function randomCustomer(): Customer {
  return {
    firstName: faker.person.firstName(),
    lastName: faker.person.lastName(),
    postalCode: faker.location.zipCode('#####'),
  };
}
