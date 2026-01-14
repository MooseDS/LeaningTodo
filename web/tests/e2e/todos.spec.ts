import { test, expect } from '@playwright/test';

test.describe('Todos E2E', () => {
  test('create todo via UI', async ({ page }) => {
    await page.goto('http://localhost:5173/'); // ensure dev server is running

    // try to find the add todo form (assumes TodoForm exists on dashboard)
    await page.waitForSelector('form');

    // fill a title if present - adjust selectors as needed
    const titleInput = await page.$('input[type="text"]');
    if (titleInput) {
      await titleInput.fill('E2E Test Todo');
    }

    // submit - try to find a submit button
    const submit = await page.$('button[type="submit"]');
    if (submit) {
      await submit.click();
    }

    // expect new todo to appear in list
    await page.waitForTimeout(500); // small wait for optimistic update
    await expect(page.locator('text=E2E Test Todo')).toHaveCount(1);
  });
});
