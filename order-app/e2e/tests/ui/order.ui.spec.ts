import { test, expect } from '@playwright/test';

const BASE_URL = 'http://localhost:8080';

test.describe('Order UI', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto(BASE_URL + '/');
  });

  test('page loads with the form', async ({ page }) => {
    await expect(page.getByRole('heading', { name: 'Place an order' })).toBeVisible();
    await expect(page.locator('#customerId')).toBeVisible();
    await expect(page.locator('#quantity')).toBeVisible();
    await expect(page.locator('#unitPrice')).toBeVisible();
    await expect(page.locator('#submit')).toBeVisible();
  });

  test('valid order is accepted', async ({ page }) => {
    await page.fill('#customerId', 'C-1001');
    await page.fill('#quantity', '3');
    await page.fill('#unitPrice', '10.50');
    await page.click('#submit');

    const result = page.locator('#result');
    await expect(result).toHaveClass('ok');
    await expect(result).toContainText('total');
  });

  test('invalid order is rejected', async ({ page }) => {
    await page.fill('#customerId', 'C-1001');
    await page.fill('#quantity', '0');
    await page.fill('#unitPrice', '10.50');
    await page.click('#submit');

    const result = page.locator('#result');
    await expect(result).toHaveClass('error');
    await expect(result).toContainText('Request rejected');
  });
});
