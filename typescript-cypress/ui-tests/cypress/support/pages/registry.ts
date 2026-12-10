/**
 * Page classes that a component needs to return, looked up when the action runs.
 *
 * Pages extend AppPage, AppPage has a Header, and the Header returns pages (logout -> LoginPage,
 * open cart -> CartPage). Importing them directly would be a circular import, and a class that
 * extends a not-yet-loaded class fails at start-up. pages/index.ts fills this registry once.
 */
import type { CartPage } from './cart-page';
import type { InventoryPage } from './inventory-page';
import type { LoginPage } from './login-page';
import type { ProductPage } from './product-page';

export const pageClasses = {} as {
  CartPage: new () => CartPage;
  InventoryPage: new () => InventoryPage;
  LoginPage: new () => LoginPage;
  ProductPage: new () => ProductPage;
};
