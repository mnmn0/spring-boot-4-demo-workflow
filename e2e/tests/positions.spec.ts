import { test, expect } from '@playwright/test';

test.describe('役職管理', () => {
  test.describe.configure({ mode: 'serial' });
  const suffix = Date.now().toString().slice(-6);

  test.beforeEach(async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[name="username"]', 'admin@example.com');
    await page.fill('input[name="password"]', 'password');
    await page.click('button[type="submit"]');
    await expect(page).not.toHaveURL(/\/login/);
  });

  test('役職管理ページが表示されること', async ({ page }) => {
    await page.goto('/positions');
    await expect(page).toHaveTitle(/役職管理/);
    await expect(page.locator('h2')).toHaveText('役職管理');
    await expect(
      page.getByRole('button', { name: '役職を追加', exact: true }),
    ).toBeVisible();
  });

  test('役職を追加できること', async ({ page }) => {
    await page.goto('/positions');

    await page
      .getByRole('button', { name: '役職を追加', exact: true })
      .click();
    await expect(page.locator('#addModal')).toBeVisible();

    await page.fill('#posName', `E2E部長${suffix}`);
    await page.fill('#posLevel', '6');
    await page.locator('#addModal button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      `E2E部長${suffix}`,
    );
  });

  test('役職を編集できること', async ({ page }) => {
    await page.goto('/positions');

    const row = page.locator('tr', { hasText: `E2E部長${suffix}` }).first();
    await row.locator('button[title="編集"]').click();
    await expect(page.locator('#addModal')).toBeVisible();

    await page.fill('#posName', `E2E本部長${suffix}`);
    await page.fill('#posLevel', '8');
    await page.locator('#addModal button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      `E2E本部長${suffix}`,
    );
  });

  test('レベルがバッジで表示されること', async ({ page }) => {
    await page.goto('/positions');

    const row = page.locator('tr', { hasText: `E2E本部長${suffix}` }).first();
    await expect(row.locator('.badge').first()).toHaveText('8');
  });

  test('役職を削除できること', async ({ page }) => {
    await page.goto('/positions');

    page.on('dialog', (dialog) => dialog.accept());
    const row = page.locator('tr', { hasText: `E2E本部長${suffix}` }).first();
    await row.locator('button[title="削除"]').click();

    await expect(page.locator('.alert-success')).toContainText('削除しました');
  });
});
