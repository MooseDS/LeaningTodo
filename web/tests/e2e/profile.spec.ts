import { test, expect } from '@playwright/test';
import fs from 'fs';
import path from 'path';

const BASE = process.env.BASE_URL || 'http://localhost:3000/';
const OUT_DIR = path.join(process.cwd(), 'playwright-traces');

test.describe('UI profiling trace', () => {
  test('record representative interactions and save trace', async ({ page }) => {
    if (!fs.existsSync(OUT_DIR)) fs.mkdirSync(OUT_DIR, { recursive: true });
    await page.goto(BASE, { waitUntil: 'networkidle' });

    // start tracing
    await page.context().tracing.start({ screenshots: true, snapshots: true });

    // initial mount (wait to stabilize)
    await page.waitForTimeout(800);

    // open sidebar (mobile menu) if visible
    const menuBtn = await page.$('button[aria-label="Open menu"], button:has(svg)');
    if (menuBtn) {
      await menuBtn.click().catch(() => {});
      await page.waitForTimeout(300);
      // close
      await menuBtn.click().catch(() => {});
    }

    // switch views: today -> all
    await page.click('text=전체').catch(() => {});
    await page.waitForTimeout(300);
    // switch to project view (pick first project)
    await page.click('text=프로젝트').catch(() => {});
    await page.waitForTimeout(300);

    // Try to open add project form and add a project
    const addBtn = await page.$('button:has-text("추가"), button[aria-label="Add project"]');
    if (addBtn) {
      await addBtn.click().catch(() => {});
      await page.waitForTimeout(200);
      const nameInput = await page.$('input[placeholder="프로젝트 이름"]');
      if (nameInput) {
        await nameInput.fill('Trace Project');
        const colorBtn = await page.$('button[type="button"]');
        if (colorBtn) await colorBtn.click().catch(() => {});
        const submit = await page.$('button:has-text("추가")');
        if (submit) await submit.click().catch(() => {});
        await page.waitForTimeout(500);
      }
    }

    // Add a todo via TodoForm: expand, fill, submit
    const addTodoToggle = await page.$('button:has-text("할 일 추가")');
    if (addTodoToggle) {
      await addTodoToggle.click();
      await page.waitForTimeout(200);
      const title = await page.$('input[placeholder="할 일 이름"]');
      if (title) {
        await title.fill('Trace Todo Item');
        const submitTodo = await page.$('button[type="submit"]');
        if (submitTodo) await submitTodo.click().catch(() => {});
        await page.waitForTimeout(500);
      }
    }

    // Toggle the todo we just added
    const todo = await page.locator('text=Trace Todo Item').first();
    if (await todo.count()) {
      await todo.click().catch(() => {});
      await page.waitForTimeout(300);
    }

    // Delete the sample project if possible (cleanup)
    const trash = await page.$('button:has(svg[name="trash"]), button:has(svg[class*="Trash"])');
    if (trash) {
      await trash.click().catch(() => {});
      await page.waitForTimeout(300);
    }

    // stop tracing and save
    const outPath = path.join(OUT_DIR, 'trace.zip');
    await page.context().tracing.stop({ path: outPath });
    test.info().attachments.push({ name: 'trace', path: outPath, contentType: 'application/zip' });

    // simple check that trace exists
    expect(fs.existsSync(outPath)).toBeTruthy();
  });
});
