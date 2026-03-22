import { test, expect } from '@playwright/test';

test.describe('部署管理', () => {
  test.describe.configure({ mode: 'serial' });
  const suffix = Date.now().toString().slice(-6);

  test.beforeEach(async ({ page }) => {
    await page.goto('/login');
    await page.fill('input[name="username"]', 'admin@example.com');
    await page.fill('input[name="password"]', 'password');
    await page.click('button[type="submit"]');
    await expect(page).not.toHaveURL(/\/login/);
  });

  test('部署管理ページが表示されること', async ({ page }) => {
    await page.goto('/departments');
    await expect(page).toHaveTitle(/部署管理/);
    await expect(page.locator('h2')).toHaveText('部署管理');
    await expect(
      page.getByRole('button', { name: '部署を追加', exact: true }),
    ).toBeVisible();
  });

  test('ルート部署を追加できること', async ({ page }) => {
    await page.goto('/departments');

    await page
      .getByRole('button', { name: '部署を追加', exact: true })
      .click();
    await expect(page.locator('#addModal').first()).toBeVisible();

    await page.fill('#deptName', `E2Eルート${suffix}`);
    await page.locator('#addModal').first().locator('button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(`E2Eルート${suffix}`);
    await expect(
      page.locator('.tree-label', { hasText: `E2Eルート${suffix}` }).first(),
    ).toBeVisible();
  });

  test('子部署を追加できること', async ({ page }) => {
    await page.goto('/departments');

    // 子部署を追加（前のテストで作成したルート部署に）
    const parentRow = page.locator('.tree-item', {
      hasText: `E2Eルート${suffix}`,
    }).first();
    await parentRow.locator('button[title="子部署を追加"]').click();
    await expect(page.locator('#addModal').first()).toBeVisible();
    await expect(page.locator('#addModalTitle').first()).toContainText(
      `E2Eルート${suffix}`,
    );

    await page.fill('#deptName', `E2E子${suffix}`);
    await page.locator('#addModal').first().locator('button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(`E2E子${suffix}`);
    await expect(
      page.locator('.tree-label', { hasText: `E2E子${suffix}` }),
    ).toBeVisible();
  });

  test('部署名を編集できること', async ({ page }) => {
    await page.goto('/departments');

    const row = page.locator('.tree-item', { hasText: `E2Eルート${suffix}` }).first();
    await row.locator('button[title="編集"]').click();
    await expect(page.locator('#addModal').first()).toBeVisible();

    await page.fill('#deptName', `E2E編集済${suffix}`);
    await page.locator('#addModal').first().locator('button[type="submit"]').click();

    await expect(page.locator('.alert-success')).toContainText(`E2E編集済${suffix}`);
    await expect(
      page.locator('.tree-label', { hasText: `E2E編集済${suffix}` }).first(),
    ).toBeVisible();
  });

  test('子部署がある部署は削除できないこと', async ({ page }) => {
    await page.goto('/departments');

    page.on('dialog', (dialog) => dialog.accept());
    // 編集済ルート部署（子部署あり）の削除を試みる
    const parentRow = page
      .locator('.tree-item', { hasText: `E2E編集済${suffix}` })
      .first();
    await parentRow.locator('button[title="削除"]').click();

    await expect(page.locator('.alert-danger')).toContainText(
      '子部署が存在するため削除できません',
    );
  });

  test('子部署がない部署を削除できること', async ({ page }) => {
    await page.goto('/departments');

    page.on('dialog', (dialog) => dialog.accept());
    // 子部署（子なし）を削除
    const row = page.locator('.tree-item', { hasText: `E2E子${suffix}` }).first();
    await row.locator('button[title="削除"]').click();

    await expect(page.locator('.alert-success')).toContainText('削除しました');
  });
});
