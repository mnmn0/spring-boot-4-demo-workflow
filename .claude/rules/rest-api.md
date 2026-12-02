---
paths:
  - "app/src/main/java/**/adapter/in/web/*ApiController.java"
  - "app/src/main/java/**/adapter/in/web/*Api*.java"
---

# REST API 設計ルール

## CSRF 対応

- `SecurityConfig` は CSRF を無効化していない（デフォルト有効）
- ブラウザの `fetch` から更新系 REST API（POST / PUT / DELETE）を叩く場合は CSRF トークンが必要
- `<meta name="_csrf">` タグから取得して `X-CSRF-TOKEN` ヘッダーまたはリクエストボディに含める
- テストでは `csrf()` を `MockMvc` リクエストに付与する

## リソース所有者チェック

- ユーザー固有のリソースを操作する更新系エンドポイントでは、リソースの所有者と現在の認証ユーザーが一致することを検証する。URL の ID を書き換えるだけで他人のリソースを操作できる状態を防ぐため
- 所有者チェックは Controller ではなく UseCase / ApplicationService 層で行う
- 一覧取得でも、認証ユーザー自身のデータのみを返すようにする

## 認証ユーザーの解決

- `AuthenticatedUserHolder.getCurrentUserEmail()` でメールアドレスを取得する
- メールアドレスからユーザー ID への変換は Reference Repository パターンで行う
- Controller が `port/out` を直接参照するのは既知の逸脱事項だが、新規実装では UseCase 経由を優先する

## 命名規約

- REST API コントローラーは `*ApiController`（MVC コントローラーの `*Controller` と区別する）
- 入力 DTO は `*Command`（`*Request` は使わない）
- レスポンス DTO は `*Response`（`record` + `static from(Domain)` ファクトリメソッド）

## エンドポイント設計

- 一覧取得: `GET /api/{resources}` — ページネーション対応（`page` パラメータ、1始まり）
- 個別取得: `GET /api/{resources}/{id}`
- 更新: `PUT /api/{resources}/{id}/{action}` — 特定の操作を表す場合
- 存在しないリソースは `404 Not Found` を返す
- 権限エラーは `403 Forbidden` を返す
