---
paths:
  - "app/src/main/resources/db/migration/**"
---

# Flyway マイグレーションファイルの命名規約

```
V{連番}__{説明}.sql
```

- 例：`V1__create_users_table.sql`、`V2__add_email_to_users.sql`
- 連番は整数の昇順（1, 2, 3, ...）で採番する
- 説明はスネークケースの英語で書く（Flyway のパース仕様に合わせるため）
- 一度コミット・デプロイしたマイグレーションファイルは**絶対に編集しない**（新しいマイグレーションで修正する）
