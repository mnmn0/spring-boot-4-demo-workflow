import { type Page, expect } from '@playwright/test';

export async function login(page: Page, email: string): Promise<void> {
  await page.goto('/login');
  // local プロファイルのボタンをクリックしてログイン
  if (email === 'admin@example.com') {
    await page.getByRole('button', { name: '管理者としてログイン', exact: true }).click();
  } else {
    await page.getByRole('button', { name: 'ユーザーとしてログイン', exact: true }).click();
  }
  await expect(page).not.toHaveURL(/\/login/);
}

export async function switchUser(page: Page, email: string): Promise<void> {
  await page.context().clearCookies();
  await login(page, email);
}

/**
 * 申請種別・フォームフィールド・ルートテンプレートを一括作成する。
 * 管理者でログインした状態で呼び出すこと。
 */
export async function setupApplicationType(
  page: Page,
  appTypeName: string,
  field: { name: string; label: string; type: string },
  step: { approvalType: string }
): Promise<void> {
  await page.goto('/application-types');
  await page.click('button:has-text("申請種別を追加")');
  await expect(page.locator('#addModal')).toBeVisible();
  await page.fill('#appTypeName', appTypeName);
  await page.locator('#addModal button[type="submit"]').click();
  await expect(page.locator('.alert-success')).toContainText('作成しました');

  const row = page.locator('tr', { hasText: appTypeName }).first();
  await row.locator('a[title="フィールド管理"]').click();
  await page.waitForURL(/\/form-fields/);
  await page.click('button:has-text("フィールドを追加")');
  await expect(page.locator('#fieldModal')).toBeVisible();
  await page.fill('#fieldName', field.name);
  await page.fill('#fieldLabel', field.label);
  await page.selectOption('#fieldType', field.type);
  await page.locator('#fieldModal button[type="submit"]').click();
  await expect(page.locator('.alert-success')).toContainText('作成しました');

  await page.goto('/application-types');
  const row2 = page.locator('tr', { hasText: appTypeName }).first();
  await row2.locator('a[title="ルートテンプレート"]').click();
  await page.waitForURL(/\/route-template/);
  await page.click('button:has-text("ルートテンプレートを作成")');
  await expect(page.locator('.alert-success')).toContainText('作成しました');

  await page.click('button:has-text("ステップを追加")');
  await expect(page.locator('#stepModal')).toBeVisible();
  await page.selectOption('#stepType', 'SPECIFIC_USER');
  await page.selectOption('#approvalType', step.approvalType);
  await page.selectOption('#assigneeUserId', { label: 'Admin User' });
  await page.locator('#stepModal button[type="submit"]').click();
  await expect(page.locator('.alert-success')).toContainText('追加しました');
}

/**
 * 申請を作成・提出し、申請IDを返す。
 * 呼び出し前に対象ユーザーでログイン済みであること。
 */
export async function createAndSubmitApplication(
  page: Page,
  appTypeName: string,
  title: string,
  fields: Array<{ label: string; value: string }>
): Promise<string> {
  await page.goto('/applications/new');
  const typeId = await page
    .locator('#applicationTypeSelect option', { hasText: appTypeName })
    .getAttribute('value');
  await page.goto(`/applications/new?applicationTypeId=${typeId}`);

  await page.fill('#title', title);
  for (const { label, value } of fields) {
    await page.getByLabel(label).fill(value);
  }
  await page.getByRole('button', { name: '下書き保存' }).click();
  await page.waitForURL(/\/applications\/\d+\/edit/);

  const appId = page.url().match(/\/applications\/(\d+)\//)?.[1] ?? '';

  page.once('dialog', (d) => d.accept());
  await page.getByRole('button', { name: '提出', exact: true }).click();
  await page.waitForURL(/\/applications\/\d+$/);

  return appId;
}
