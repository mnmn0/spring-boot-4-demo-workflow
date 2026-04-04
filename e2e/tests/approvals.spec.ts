import { test, expect } from '@playwright/test';
import { login, switchUser, createAndSubmitApplication, setupApplicationType } from './helpers';

test.describe('承認・却下・差し戻し (Issue #11)', () => {
  test.describe.configure({ mode: 'serial' });
  const suffix = Date.now().toString().slice(-6);
  const appTypeName = `E2E承認${suffix}`;

  test('セットアップ: 申請種別・フォームフィールド・承認ルートを作成', async ({ page }) => {
    await login(page, 'admin@example.com');
    await setupApplicationType(
      page,
      appTypeName,
      { name: 'amount', label: '金額', type: 'NUMBER' },
      { approvalType: 'APPROVE' }
    );
  });

  test('承認: ユーザーが申請提出 → 管理者が承認 → 承認済み', async ({ page }) => {
    await login(page, 'user@example.com');
    const appId = await createAndSubmitApplication(
      page, appTypeName, `承認テスト${suffix}`, [{ label: '金額', value: '50000' }]
    );
    await expect(page.locator('.page-header-actions .badge')).toHaveText('承認待ち');

    await switchUser(page, 'admin@example.com');
    await page.goto(`/applications/${appId}`);
    const approveForm = page.locator('form[action$="/approve"]');
    await approveForm.locator('textarea[name="comment"]').fill('承認します');
    await approveForm.locator('button[type="submit"]').click();
    await expect(page.locator('.alert-success')).toContainText('承認しました');
    await expect(page.locator('.page-header-actions .badge')).toHaveText('承認済み');
  });

  test('却下: ユーザーが申請提出 → 管理者が却下 → 却下', async ({ page }) => {
    await login(page, 'user@example.com');
    const appId = await createAndSubmitApplication(
      page, appTypeName, `却下テスト${suffix}`, [{ label: '金額', value: '30000' }]
    );

    await switchUser(page, 'admin@example.com');
    await page.goto(`/applications/${appId}`);
    const rejectForm = page.locator('form[action$="/reject"]');
    await rejectForm.locator('textarea[name="comment"]').fill('却下理由です');
    page.once('dialog', (d) => d.accept());
    await rejectForm.locator('button[type="submit"]').click();
    await expect(page.locator('.alert-success')).toContainText('却下しました');
    await expect(page.locator('.page-header-actions .badge')).toHaveText('却下');
  });

  test('差し戻し・再申請: 管理者が差し戻し → ユーザーが再申請 → 管理者が承認', async ({ page }) => {
    await login(page, 'user@example.com');
    const appId = await createAndSubmitApplication(
      page, appTypeName, `差戻テスト${suffix}`, [{ label: '金額', value: '80000' }]
    );

    await switchUser(page, 'admin@example.com');
    await page.goto(`/applications/${appId}`);
    const sendBackForm = page.locator('form[action$="/send-back"]');
    await sendBackForm.locator('select[name="sendBackToStepOrder"]').selectOption('-1');
    await sendBackForm.locator('textarea[name="comment"]').fill('修正してください');
    page.once('dialog', (d) => d.accept());
    await sendBackForm.locator('button[type="submit"]').click();
    await expect(page.locator('.alert-success')).toContainText('差し戻しました');

    await switchUser(page, 'user@example.com');
    await page.goto(`/applications/${appId}`);
    await expect(page.locator('.page-header-actions .badge')).toHaveText('差し戻し');
    await page.click('a:has-text("修正して再申請")');
    await page.waitForURL(/\/edit/);
    await page.fill('#title', `再申請${suffix}`);
    page.once('dialog', (d) => d.accept());
    await page.getByRole('button', { name: '再申請' }).click();
    await page.waitForURL(/\/applications\/\d+$/);
    await expect(page.locator('.alert-success')).toContainText('再申請しました');
    await expect(page.locator('.page-header-actions .badge')).toHaveText('承認待ち');

    await switchUser(page, 'admin@example.com');
    await page.goto(`/applications/${appId}`);
    const approveForm = page.locator('form[action$="/approve"]');
    await approveForm.locator('textarea[name="comment"]').fill('再申請を承認');
    await approveForm.locator('button[type="submit"]').click();
    await expect(page.locator('.alert-success')).toContainText('承認しました');
    await expect(page.locator('.page-header-actions .badge')).toHaveText('承認済み');
  });

  test('承認待ち一覧に申請が表示される', async ({ page }) => {
    await login(page, 'user@example.com');
    await createAndSubmitApplication(
      page, appTypeName, `一覧テスト${suffix}`, [{ label: '金額', value: '10000' }]
    );

    await switchUser(page, 'admin@example.com');
    await page.goto('/approvals');
    await expect(page.locator('h2')).toHaveText('承認待ち一覧');
    await expect(page.locator('tr', { hasText: `一覧テスト${suffix}` })).toBeVisible();
  });
});
