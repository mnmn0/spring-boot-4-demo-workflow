---
sidebar_position: 1
---

# データベース設計概要

## 接続情報（ローカル）

| 項目 | 値 |
|---|---|
| ホスト | `localhost` |
| データベース名 | `mydatabase` |
| ユーザー | `myuser` |
| パスワード | `secret` |

`compose.yaml` で起動される Docker コンテナの設定。Spring Boot 起動時に自動起動される。

## マイグレーション方針

- Flyway を使用
- ファイルは `src/main/resources/db/migration/` に配置
- 命名規則: `V{バージョン}__{説明}.sql`（例: `V1__create_users.sql`）
- マイグレーションファイルは一度適用したら変更しない

## ER図

```mermaid
erDiagram
    users {
        bigint id PK
        varchar username
        varchar password
        varchar role
        timestamp created_at
        timestamp updated_at
    }
```
