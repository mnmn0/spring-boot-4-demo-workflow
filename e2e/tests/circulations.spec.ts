import { test, expect } from '@playwright/test';
import { login, switchUser, createAndSubmitApplication, setupApplicationType } from './helpers';

test.describe('回覧機能 (Issue #13)', () => {
  test.describe.configure({ mode: 'serial' });
  const suffix = Date.now().toString().slice(-6);
  const appTypeName = `E2E回覧${suffix}`;

  test('セットアップ: 回覧ステップを含む申請種別を作成', async ({ page }) => {
    await login(page, 'admin@example.com');
    await setupApplicationType(
      page,
      appTypeName,
      { name: 'note', label: '備考', type: 'TEXT' },
      { approvalType: 'CIRCULATION' }
    );
  });

  test('回覧確認: ユーザーが申請 → 管理者が回覧確認 → 承認済み', async ({ page }) => {
    await login(page, 'user@example.com');
    const appId = await createAndSubmitApplication(
      page, appTypeName, `回覧テスト${suffix}`, [{ label: '備考', value: '回覧テスト内容' }]
    );

    await switchUser(page, 'admin@example.com');
    await page.goto(`/applications/${appId}`);
    await expect(page.locator('h3:has-text("回覧確認")')).toBeVisible();
    await page.getByRole('button', { name: '確認済みにする' }).click();
    await expect(page.locator('.alert-success')).toContainText('回覧確認しました');
    await expect(page.locator('.page-header-actions .badge')).toHaveText('承認済み');
  });

  test('回覧待ち一覧に表示され、一覧から確認できる', async ({ page }) => {
    await login(page, 'user@example.com');
    await createAndSubmitApplication(
      page, appTypeName, `回覧一覧${suffix}`, [{ label: '備考', value: '回覧一覧テスト' }]
    );

    await switchUser(page, 'admin@example.com');
    await page.goto('/circulations');
    await expect(page.locator('h2')).toHaveText('回覧待ち一覧');
    const row = page.locator('tr', { hasText: `回覧一覧${suffix}` });
    await expect(row).toBeVisible();

    await row.locator('button:has-text("確認済み")').click();
    await expect(page.locator('.alert-success')).toContainText('回覧確認しました');
  });
});
