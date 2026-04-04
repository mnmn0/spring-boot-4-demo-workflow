import { test, expect } from '@playwright/test';

test.describe('ログイン機能（ローカルモード）', () => {
  test('ログイン画面に管理者・ユーザーボタンが表示されること', async ({ page }) => {
    await page.goto('/login');
    await expect(page).toHaveTitle(/ログイン/);
    await expect(page.locator('h1')).toHaveText('ワークフローシステム');
    await expect(page.getByRole('button', { name: '管理者としてログイン', exact: true })).toBeVisible();
    await expect(page.getByRole('button', { name: 'ユーザーとしてログイン', exact: true })).toBeVisible();
  });

  test('管理者ボタンでログインできること', async ({ page }) => {
    await page.goto('/login');
    await page.getByRole('button', { name: '管理者としてログイン', exact: true }).click();

    await expect(page).not.toHaveURL(/\/login/);
  });

  test('ユーザーボタンでログインできること', async ({ page }) => {
    await page.goto('/login');
    await page.getByRole('button', { name: 'ユーザーとしてログイン', exact: true }).click();

    await expect(page).not.toHaveURL(/\/login/);
  });

  test('未認証ユーザーが保護されたページにアクセスするとログイン画面にリダイレクトされること', async ({ page }) => {
    await page.goto('/');
    await expect(page).toHaveURL(/\/login/);
  });

  test('ログアウトできること', async ({ page }) => {
    // ログイン
    await page.goto('/login');
    await page.getByRole('button', { name: '管理者としてログイン', exact: true }).click();
    await expect(page).not.toHaveURL(/\/login/);

    // ログアウト（サイドバーのログアウトリンクを使用）
    await page.goto('/login');
    await page.evaluate(() => {
      const form = document.createElement('form');
      form.method = 'POST';
      form.action = '/logout';
      // login.html には CSRF hidden input がフォーム内にあるのでそこから取得
      const existingForms = document.querySelectorAll('form');
      for (const f of existingForms) {
        const csrfInput = f.querySelector('input[name="_csrf"]') as HTMLInputElement;
        if (csrfInput) {
          const csrf = document.createElement('input');
          csrf.type = 'hidden';
          csrf.name = '_csrf';
          csrf.value = csrfInput.value;
          form.appendChild(csrf);
          break;
        }
      }
      document.body.appendChild(form);
      form.submit();
    });

    await expect(page).toHaveURL(/\/login\?logout/);
    await expect(page.locator('body')).toContainText('ログアウトしました');
  });
});
