import { test, expect } from '@playwright/test';

test.describe('ログイン機能', () => {
  test('ログイン画面が表示されること', async ({ page }) => {
    await page.goto('/login');
    await expect(page).toHaveTitle(/ログイン/);
    await expect(page.locator('h1')).toHaveText('ワークフローシステム');
    await expect(page.locator('input[name="username"]')).toBeVisible();
    await expect(page.locator('input[name="password"]')).toBeVisible();
    await expect(page.locator('button[type="submit"]')).toHaveText('ログイン');
  });

  test('正しい認証情報でログインできること', async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[name="username"]', 'admin@example.com');
    await page.fill('input[name="password"]', 'password');
    await page.click('button[type="submit"]');

    await expect(page).not.toHaveURL(/\/login/);
  });

  test('間違ったパスワードでログインに失敗すること', async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[name="username"]', 'admin@example.com');
    await page.fill('input[name="password"]', 'wrongpassword');
    await page.click('button[type="submit"]');

    await expect(page).toHaveURL(/\/login\?error/);
    await expect(page.locator('.login-error')).toBeVisible();
    await expect(page.locator('.login-error')).toContainText('メールアドレスまたはパスワードが正しくありません');
  });

  test('存在しないユーザーでログインに失敗すること', async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[name="username"]', 'unknown@example.com');
    await page.fill('input[name="password"]', 'password');
    await page.click('button[type="submit"]');

    await expect(page).toHaveURL(/\/login\?error/);
  });

  test('未認証ユーザーが保護されたページにアクセスするとログイン画面にリダイレクトされること', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/login/);
  });

  test('ログアウトできること', async ({ page }) => {
    // ログイン
    await page.goto('/login');
    await page.fill('input[name="username"]', 'admin@example.com');
    await page.fill('input[name="password"]', 'password');
    await page.click('button[type="submit"]');
    await expect(page).not.toHaveURL(/\/login/);

    // ログイン画面に戻り CSRF トークンを取得して POST /logout を実行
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

    await expect(page).toHaveURL(/\/login\?logout/);
    await expect(page.locator('body')).toContainText('ログアウトしました');
  });
});
