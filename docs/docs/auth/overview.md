---
sidebar_position: 1
---

# 認証・認可設計

## 認証フロー

```mermaid
sequenceDiagram
    actor User as ユーザー
    participant Browser as ブラウザ
    participant App as Spring Boot
    participant DB as PostgreSQL

    User ->> Browser: ログイン情報入力
    Browser ->> App: POST /login
    App ->> DB: ユーザー検索（username）
    DB -->> App: ユーザー情報
    App ->> App: BCryptでパスワード検証
    alt 認証成功
        App -->> Browser: セッション発行・リダイレクト（/）
    else 認証失敗
        App -->> Browser: リダイレクト（/login?error）
    end
```

## ロール定義

| ロール | 説明 |
|---|---|
| `ROLE_USER` | 一般ユーザー |
| `ROLE_ADMIN` | 管理者。全機能にアクセス可能 |

## 認可マトリクス

| 機能 | ROLE_USER | ROLE_ADMIN |
|---|---|---|
| ログイン・ログアウト | ○ | ○ |
| パスワード変更（自分） | ○ | ○ |
| ユーザー管理 | ✕ | ○ |
| マスタ管理 | ✕ | ○ |

## セッション管理

- セッション管理: Spring Security デフォルト（サーバーサイドセッション）
- セッションタイムアウト: `server.servlet.session.timeout` で設定
- 同一ユーザーの多重ログイン: 許可（要件に応じて `maximumSessions` で制限可能）

## パスワードポリシー

| 項目 | ルール |
|---|---|
| 最小文字数 | 8文字以上 |
| ハッシュアルゴリズム | BCrypt（強度: 10） |
| 有効期限 | なし（要件に応じて追加） |
