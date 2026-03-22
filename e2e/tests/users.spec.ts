import { test, expect } from '@playwright/test';

test.describe('ユーザー管理', () => {
  test.describe.configure({ mode: 'serial' });
  const suffix = Date.now().toString().slice(-6);

  test.beforeEach(async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[name="username"]', 'admin@example.com');
    await page.fill('input[name="password"]', 'password');
    await page.click('button[type="submit"]');
    await expect(page).not.toHaveURL(/\/login/);
  });

  test('ユーザー管理ページが表示されること', async ({ page }) => {
    await page.goto('/users');
    await expect(page).toHaveTitle(/ユーザー管理/);
    await expect(page.locator('h2')).toHaveText('ユーザー管理');
    await expect(
      page.getByRole('button', { name: 'ユーザーを追加', exact: true }),
    ).toBeVisible();
  });

  test('サイドバーにユーザー管理リンクがあること', async ({ page }) => {
    await page.goto('/users');
    const link = page.locator('.sidebar-link', { hasText: 'ユーザー管理' }).first();
    await expect(link).toBeVisible();
    await expect(link).toHaveClass(/active/);
  });

  test('ユーザーを追加できること', async ({ page }) => {
    await page.goto('/users');

    await page
      .getByRole('button', { name: 'ユーザーを追加', exact: true })
      .click();
    await expect(page.locator('#userModal')).toBeVisible();

    await page.fill('#userName', `E2Eテストユーザー${suffix}`);
    await page.fill('#userEmail', `e2euser${suffix}@example.com`);
    await page.fill('#userPassword', 'password123');
    await page.selectOption('#userRole', 'USER');
    await page.locator('#userModal button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      `E2Eテストユーザー${suffix}`,
    );
  });

  test('追加したユーザーが一覧に表示されること', async ({ page }) => {
    await page.goto('/users');

    const row = page
      .locator('tr', { hasText: `E2Eテストユーザー${suffix}` })
      .first();
    await expect(row).toBeVisible();
    await expect(row.locator('td').nth(1)).toContainText(
      `e2euser${suffix}@example.com`,
    );
    await expect(row.locator('.badge', { hasText: 'USER' })).toBeVisible();
    await expect(row.locator('.badge', { hasText: '有効' })).toBeVisible();
  });

  test('ユーザーを編集できること', async ({ page }) => {
    await page.goto('/users');

    const row = page
      .locator('tr', { hasText: `E2Eテストユーザー${suffix}` })
      .first();
    await row.locator('button[title="編集"]').click();
    await expect(page.locator('#userModal')).toBeVisible();

    await page.fill('#userName', `E2E編集済み${suffix}`);
    await page.locator('#userModal button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      `E2E編集済み${suffix}`,
    );
  });

  test('パスワードをリセットできること', async ({ page }) => {
    await page.goto('/users');

    const row = page
      .locator('tr', { hasText: `E2E編集済み${suffix}` })
      .first();
    await row.locator('button[title="パスワードリセット"]').click();
    await expect(page.locator('#passwordModal')).toBeVisible();

    await page.fill('#newPassword', 'newpassword123');
    await page.locator('#passwordModal button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      'パスワードをリセットしました',
    );
  });

  test('ユーザーを無効にできること', async ({ page }) => {
    await page.goto('/users');

    page.on('dialog', (dialog) => dialog.accept());
    const row = page
      .locator('tr', { hasText: `E2E編集済み${suffix}` })
      .first();
    await row.locator('button[title="有効/無効切替"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      '有効/無効を切り替えました',
    );
  });

  test('無効にしたユーザーのバッジが「無効」になること', async ({ page }) => {
    await page.goto('/users');

    const row = page
      .locator('tr', { hasText: `E2E編集済み${suffix}` })
      .first();
    await expect(row.locator('.badge', { hasText: '無効' })).toBeVisible();
  });

  test('ユーザーを再度有効にできること', async ({ page }) => {
    await page.goto('/users');

    page.on('dialog', (dialog) => dialog.accept());
    const row = page
      .locator('tr', { hasText: `E2E編集済み${suffix}` })
      .first();
    await row.locator('button[title="有効/無効切替"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      '有効/無効を切り替えました',
    );
  });

  test('一般ユーザーはユーザー管理にアクセスできないこと', async ({ page }) => {
    // ログアウト
    await page.goto('/login');
    await page.evaluate(() => {
      const csrfInput = document.querySelector('input[name="_csrf"]') as HTMLInputElement;
      const form = document.createElement('form');
      form.method = 'POST';
      form.action = '/logout';
      if (csrfInput) {
        const csrf = document.createElement('input');
        csrf.type = 'hidden';
        csrf.name = '_csrf';
        csrf.value = csrfInput.value;
        form.appendChild(csrf);
      }
      document.body.appendChild(form);
      form.submit();
    });
    await expect(page).toHaveURL(/\/login/);

    // 一般ユーザーでログイン
    await page.fill('input[name="username"]', 'user@example.com');
    await page.fill('input[name="password"]', 'password');
    await page.click('button[type="submit"]');
    await expect(page).not.toHaveURL(/\/login/);

    // ユーザー管理ページにアクセス → 403
    const response = await page.goto('/users');
    expect(response?.status()).toBe(403);
  });
});
