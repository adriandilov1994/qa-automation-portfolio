/** Page Objects: one class per page, one class per reusable part of a page (components/). */
import { CartPage } from './cart-page';
import { InventoryPage } from './inventory-page';
import { LoginPage } from './login-page';
import { ProductPage } from './product-page';
import { pageClasses } from './registry';

// Lets the header and the product card return these pages without a circular import (see registry.ts).
Object.assign(pageClasses, { CartPage, InventoryPage, LoginPage, ProductPage });

export { AppPage, BasePage } from './base-page';
export { CartPage } from './cart-page';
export { CheckoutCompletePage } from './checkout-complete-page';
export { CheckoutInfoPage } from './checkout-info-page';
export { CheckoutOverviewPage } from './checkout-overview-page';
export { Header } from './components/header';
export { ProductCard } from './components/product-card';
export { InventoryPage, SortOption } from './inventory-page';
export { LoginPage } from './login-page';
export { ProductPage } from './product-page';
