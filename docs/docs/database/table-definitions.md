---
sidebar_position: 2
---

# テーブル定義

## users（ユーザー）

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | bigint | ○ | GENERATED ALWAYS | 主キー |
| username | varchar(100) | ○ | - | ログインID（一意制約あり） |
| password | varchar(255) | ○ | - | ハッシュ済みパスワード（BCrypt） |
| role | varchar(50) | ○ | - | ロール（`ROLE_USER` / `ROLE_ADMIN`） |
| created_at | timestamp | ○ | now() | 作成日時 |
| updated_at | timestamp | ○ | now() | 更新日時 |

```sql
CREATE TABLE users (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username   VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    role       VARCHAR(50)  NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP    NOT NULL DEFAULT NOW()
);
```
