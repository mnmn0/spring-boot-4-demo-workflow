---
sidebar_position: 1
---

# API設計概要

## 共通仕様

| 項目 | 値 |
|---|---|
| ベースURL | `http://localhost:8080` |
| レスポンス形式 | JSON |
| 文字コード | UTF-8 |
| 認証方式 | セッションベース（Spring Security） |

## APIバージョニング

`X-Api-Version` ヘッダーまたは `?api-version=` クエリパラメータでバージョンを指定する。

```
GET /api/users
X-Api-Version: 1.0
```

現在サポートしているバージョン: `1.0`

## 認証が必要なエンドポイント

未認証リクエストは `401 Unauthorized` を返す。
認可されていない操作は `403 Forbidden` を返す。

## エラーレスポンス形式

```json
{
  "message": "エラーの概要",
  "errors": [
    {
      "field": "フィールド名（バリデーションエラーのみ）",
      "message": "詳細メッセージ"
    }
  ]
}
```

| ステータスコード | 用途 |
|---|---|
| `400 Bad Request` | バリデーションエラー |
| `401 Unauthorized` | 未認証 |
| `403 Forbidden` | 認可エラー |
| `404 Not Found` | リソースが存在しない |
| `409 Conflict` | 競合（重複登録など） |
| `500 Internal Server Error` | サーバー内部エラー |

## エンドポイント一覧

| メソッド | パス | 機能 | 認証 | ロール |
|---|---|---|---|---|
| POST | `/login` | ログイン | 不要 | - |
| POST | `/logout` | ログアウト | 必要 | 全ロール |
| GET | `/api/users` | ユーザー一覧取得 | 必要 | 管理者 |
| POST | `/api/users` | ユーザー登録 | 必要 | 管理者 |
| GET | `/api/users/{id}` | ユーザー取得 | 必要 | 管理者 |
| PUT | `/api/users/{id}` | ユーザー更新 | 必要 | 管理者 |
| DELETE | `/api/users/{id}` | ユーザー削除 | 必要 | 管理者 |
