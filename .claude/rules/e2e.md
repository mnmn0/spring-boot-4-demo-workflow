---
paths:
  - "e2e/**"
---

# E2E テスト（Playwright）

Spring Boot アプリ（`http://localhost:8080`）に対する Playwright E2E テスト。ブラウザは Chromium のみ。

## コマンド（`e2e/` で実行）

```sh
npm test                        # ヘッドレスで全テスト実行
npm run test:headed             # ブラウザを表示して実行
npm run test:ui                 # Playwright UI モード（デバッグ用）
npx playwright test --debug     # ステップ実行デバッグ
npx playwright show-report      # 最後のテスト結果レポートを表示
```

テスト実行前に Spring Boot アプリを起動しておくこと（`app/` で `./gradlew bootRun`）。

## テストの置き場所

`tests/` ディレクトリ以下に `*.spec.ts` として作成する。

## 設定

`playwright.config.ts` で管理。主な設定値：

- `baseURL`: `http://localhost:8080`
- `testDir`: `./tests`
- CI 環境では `retries: 2`、`workers: 1`

## パッケージ管理

`npm install` / `npm install <pkg>` を使う。

## 認証

テスト実行前に `beforeEach` でログインする：

```typescript
test.beforeEach(async ({ page }) => {
  await page.goto('/login');
  await page.fill('input[name="username"]', 'admin@example.com');
  await page.fill('input[name="password"]', 'password');
  await page.click('button[type="submit"]');
  await expect(page).not.toHaveURL(/\/login/);
});
```

## テストデータの一意性

DB が永続化されるため、テスト間でデータが残る。テストデータ名にタイムスタンプ suffix を付けて一意にする：

```typescript
const suffix = Date.now().toString().slice(-6);
await page.fill('#name', `テスト部署${suffix}`);
```

## テストの実行順序

データの作成→編集→削除のように依存関係があるテストは `serial` モードで実行する：

```typescript
test.describe('機能名', () => {
  test.describe.configure({ mode: 'serial' });
  // ...
});
```

## ロケーター

- ボタンは `getByRole('button', { name: 'テキスト', exact: true })` で特定する
- テーブル行は `page.locator('tr', { hasText: 'テキスト' }).first()` で特定する
- ツリーアイテムは `page.locator('.tree-item', { hasText: 'テキスト' }).first()` で特定する
- 複数マッチする可能性がある要素には `.first()` を付ける
- `text=` セレクタは複数マッチしやすいため避ける

## フォーム操作

- フォーム入力は `page.fill('#id', 'value')` を使う
- フォーム送信は `page.locator('#modal button[type="submit"]').click()` を使う
- 確認ダイアログは `page.on('dialog', (dialog) => dialog.accept())` で承認する

## JavaScript

- `var` は使用禁止。`const` / `let` を使用すること

## 注意

- E2E テストは正式な動作検証として使う
- UI/UX 品質の確認には `/playwright-skill` スキルを使い、動作検証とは区別する
