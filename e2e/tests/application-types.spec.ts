import { test, expect } from '@playwright/test';

test.describe('申請種別管理', () => {
  test.describe.configure({ mode: 'serial' });
  const suffix = Date.now().toString().slice(-6);

  test.beforeEach(async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[name="username"]', 'admin@example.com');
    await page.fill('input[name="password"]', 'password');
    await page.click('button[type="submit"]');
    await expect(page).not.toHaveURL(/\/login/);
  });

  test('申請種別管理ページが表示されること', async ({ page }) => {
    await page.goto('/application-types');
    await expect(page).toHaveTitle(/申請種別管理/);
    await expect(page.locator('h2')).toHaveText('申請種別管理');
    await expect(
      page.getByRole('button', { name: '申請種別を追加', exact: true }),
    ).toBeVisible();
  });

  test('申請種別を追加できること', async ({ page }) => {
    await page.goto('/application-types');

    await page
      .getByRole('button', { name: '申請種別を追加', exact: true })
      .click();
    await expect(page.locator('#addModal')).toBeVisible();

    await page.fill('#appTypeName', `E2E経費精算${suffix}`);
    await page.fill('#appTypeDescription', 'E2Eテスト用の経費精算申請');
    await page.locator('#addModal button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      `E2E経費精算${suffix}`,
    );
  });

  test('追加した申請種別が一覧に表示されること', async ({ page }) => {
    await page.goto('/application-types');

    const row = page
      .locator('tr', { hasText: `E2E経費精算${suffix}` })
      .first();
    await expect(row).toBeVisible();
    await expect(row.locator('td').nth(1)).toContainText(
      'E2Eテスト用の経費精算申請',
    );
    await expect(row.locator('.badge-success')).toHaveText('有効');
  });

  test('申請種別を編集できること', async ({ page }) => {
    await page.goto('/application-types');

    const row = page
      .locator('tr', { hasText: `E2E経費精算${suffix}` })
      .first();
    await row.locator('button[title="編集"]').click();
    await expect(page.locator('#addModal')).toBeVisible();

    await page.fill('#appTypeName', `E2E稟議${suffix}`);
    await page.fill('#appTypeDescription', 'E2Eテスト用の稟議申請');
    await page.locator('#addModal button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      `E2E稟議${suffix}`,
    );
  });

  test('申請種別を無効にできること', async ({ page }) => {
    await page.goto('/application-types');

    page.on('dialog', (dialog) => dialog.accept());
    const row = page.locator('tr', { hasText: `E2E稟議${suffix}` }).first();
    await row.locator('button[title="無効にする"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      '有効/無効を切り替えました',
    );
    const updatedRow = page
      .locator('tr', { hasText: `E2E稟議${suffix}` })
      .first();
    await expect(updatedRow.locator('.badge-danger')).toHaveText('無効');
  });

  test('無効な申請種別を有効に戻せること', async ({ page }) => {
    await page.goto('/application-types');

    page.on('dialog', (dialog) => dialog.accept());
    const row = page.locator('tr', { hasText: `E2E稟議${suffix}` }).first();
    await row.locator('button[title="有効にする"]').click();

    await expect(page.locator('.alert-success')).toContainText(
      '有効/無効を切り替えました',
    );
    const updatedRow = page
      .locator('tr', { hasText: `E2E稟議${suffix}` })
      .first();
    await expect(updatedRow.locator('.badge-success')).toHaveText('有効');
  });

  test('名前が空の場合はバリデーションエラーになること', async ({ page }) => {
    await page.goto('/application-types');

    await page
      .getByRole('button', { name: '申請種別を追加', exact: true })
      .click();
    await expect(page.locator('#addModal')).toBeVisible();

    await page.fill('#appTypeName', '');
    await page.locator('#addModal button[type="submit"]').click();

    // HTML5 required validation prevents submission, or server-side validation returns error
    const nameInput = page.locator('#appTypeName');
    const isInvalid = await nameInput.evaluate(
      (el: HTMLInputElement) => !el.validity.valid,
    );
    expect(isInvalid).toBeTruthy();
  });

  test('サイドバーの申請種別管理リンクがアクティブになること', async ({
    page,
  }) => {
    await page.goto('/application-types');

    const sidebarLink = page.locator('a.sidebar-link', {
      hasText: '申請種別管理',
    });
    await expect(sidebarLink).toHaveClass(/active/);
  });
});
