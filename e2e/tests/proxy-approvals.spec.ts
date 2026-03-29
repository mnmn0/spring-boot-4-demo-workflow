import { test, expect } from '@playwright/test';
import { login } from './helpers';

test.describe('代理承認設定 (Issue #12)', () => {
  test.describe.configure({ mode: 'serial' });

  test('代理承認設定ページが表示される', async ({ page }) => {
    await login(page, 'admin@example.com');
    await page.goto('/proxy-approvals');
    await expect(page.locator('h2')).toHaveText('代理承認設定');
    await expect(page.locator('.page-header-text p')).toContainText('不在時に代わりに承認操作を行うユーザーを設定します');
  });

  test('代理承認設定を作成できる', async ({ page }) => {
    await login(page, 'admin@example.com');
    await page.goto('/proxy-approvals');

    await page.click('button:has-text("代理承認を追加")');
    await expect(page.locator('#proxyModal')).toBeVisible();
    await page.selectOption('#proxyUserId', { label: 'Test User' });
    await page.fill('#startDate', '2026-04-01');
    await page.fill('#endDate', '2026-04-30');
    await page.locator('#proxyModal button[type="submit"]').click();
    await expect(page.locator('.alert-success')).toContainText('作成しました');

    // リストに表示される
    const row = page.locator('tr', { hasText: 'Test User' }).first();
    await expect(row).toBeVisible();
    await expect(row).toContainText('2026-04-01');
    await expect(row).toContainText('2026-04-30');
  });

  test('代理承認設定を削除できる', async ({ page }) => {
    await login(page, 'admin@example.com');
    await page.goto('/proxy-approvals');

    const row = page.locator('tr', { hasText: 'Test User' }).first();
    page.once('dialog', (d) => d.accept());
    await row.locator('button[title="削除"]').click();
    await expect(page.locator('.alert-success')).toContainText('削除しました');
  });

  test('自分自身を代理者に設定するとエラー', async ({ page }) => {
    await login(page, 'admin@example.com');
    await page.goto('/proxy-approvals');

    await page.click('button:has-text("代理承認を追加")');
    await page.selectOption('#proxyUserId', { label: 'Admin User' });
    await page.fill('#startDate', '2026-05-01');
    await page.fill('#endDate', '2026-05-31');
    await page.locator('#proxyModal button[type="submit"]').click();
    await expect(page.locator('.alert-danger')).toContainText(
      '自分自身を代理者に設定することはできません'
    );
  });
});
