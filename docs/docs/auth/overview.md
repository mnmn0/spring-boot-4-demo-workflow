---
sidebar_position: 1
---

# 認証・認可設計

## 認証フロー（マジックリンク / パスワードレス）

本プロジェクトでは Spring Security 上にマジックリンク認証を構築し、パスワードレスでログインする方式を採用している（V13–V14 で移行済み）。

```mermaid
sequenceDiagram
    actor User as ユーザー
    participant Browser as ブラウザ
    participant App as Spring Boot
    participant DB as PostgreSQL
    participant Mail as メール送信

    User ->> Browser: GET /login（メールアドレス入力画面）
    User ->> Browser: メールアドレス入力
    Browser ->> App: POST /login/magic-link（email）
    App ->> DB: users から email で検索
    App ->> DB: magic_link_tokens にトークン（ハッシュ）を発行
    App ->> Mail: マジックリンク URL を送付
    App -->> Browser: /login?sent へリダイレクト（列挙防止のため常に同じ応答）
    Mail -->> User: メール受信
    User ->> Browser: メール内リンクをクリック
    Browser ->> App: GET /login/verify?token=xxx
    App -->> Browser: 確認画面を表示（メールスキャナ対策でトークンは未消費）
    User ->> Browser: 「ログイン」ボタンをクリック
    Browser ->> App: POST /login/verify（token）
    App ->> DB: token_hash を検索し有効性を確認
    App ->> DB: used_at を設定（使い捨て）
    App -->> Browser: セッション発行・リダイレクト（/applications）
```

## 主なコンポーネント

| クラス | 役割 |
|---|---|
| `MagicLinkService` | トークン発行・検証・使用済み化 |
| `MagicLinkTokenMapper` | `magic_link_tokens` テーブルへのアクセス |
| `LoginController` | ログイン画面表示・メールアドレス受付・トークン検証 |
| `EmailSender` / `LogEmailSender` / `SesEmailSender` | メール送信抽象と Profile ごとの実装 |
| `ActiveUserCheckFilter` | セッション途中で `enabled=false` になったユーザーを即時拒否 |
| `DevLoginController` | `local` プロファイル専用の固定ユーザーログイン |

## ロール定義

| ロール | 説明 |
|---|---|
| `ROLE_USER` | 一般ユーザー |
| `ROLE_ADMIN` | 管理者。全機能にアクセス可能 |

## 認可マトリクス

| 機能 | ROLE_USER | ROLE_ADMIN |
|---|---|---|
| ログイン・ログアウト | ○ | ○ |
| 申請作成・承認 | ○ | ○ |
| ユーザー管理 | ✕ | ○ |
| マスタ管理 | ✕ | ○ |

## セッション管理

- セッション管理: Spring Security デフォルト（サーバーサイドセッション）
- セッションタイムアウト: `server.servlet.session.timeout` で設定
- 同一ユーザーの多重ログイン: 許可（要件に応じて `maximumSessions` で制限可能）
- 無効化済みユーザーは `ActiveUserCheckFilter` でリクエスト毎にチェックし即座に拒否する

## トークンポリシー

| 項目 | ルール |
|---|---|
| 保存形式 | SHA-256 ハッシュ（平文トークンは DB に残さない） |
| 使い捨て | 1 回使用で `used_at` を記録し再利用不可 |
| 有効期限 | `MagicLinkService` で 15 分固定 |
| 列挙防止 | 存在しないメールアドレスに対しても常に同じ応答を返す |
| メールスキャナ対策 | GET `/login/verify` ではトークンを消費せず、POST `/login/verify` で消費する |
| 開発時のメール送信 | `LogEmailSender` でログ出力のみ（`SesEmailSender` は本番プロファイルで有効化） |

`MagicLinkProperties`（`auth.magic-link.*`）は送信元メールアドレス（`fromEmail`）とアプリのベース URL（`baseUrl`）のみを保持する。
