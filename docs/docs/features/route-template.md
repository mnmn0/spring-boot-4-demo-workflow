# ルートテンプレート管理

申請種別ごとに承認ルート（誰がどの順番で承認するか）を定義するテンプレートを管理する機能。

## 概要

- 申請種別とルートテンプレートは **1:1** の関係
- ルートテンプレートには最大 **20 ステップ** まで設定可能
- 各ステップには **条件分岐** を設定でき、フォームフィールドの値に応じてステップの実行有無を制御できる

## ステップ種別

| ステップ種別 | 説明 |
|---|---|
| `SPECIFIC_USER` | 特定ユーザーを指定 |
| `APPLICANT_MANAGER` | 申請者の直属上長 |
| `DEPARTMENT_MANAGER` | 申請者の所属部長 |
| `UPPER_DEPARTMENT_MANAGER` | 上位部署の部長（本部長など） |
| `SPECIFIC_ROLE` | 特定役職の人（経理担当など） |

## 承認タイプ

| 承認タイプ | 説明 |
|---|---|
| `APPROVE` | 承認（承認・却下の判断が必要） |
| `CIRCULATION` | 回覧（確認のみ） |

## 条件分岐

ステップに条件分岐を設定すると、申請フォームの値に基づいてステップの実行有無を制御できる。

### JSON 形式

```json
{"fieldName": "amount", "operator": ">=", "value": "100000"}
```

### 対応演算子

`==`, `!=`, `>`, `>=`, `<`, `<=`

### 整合性チェック

- 条件分岐で参照するフィールドは、同じ申請種別のフォームフィールドに存在し、かつ `usedForCondition = true` である必要がある

## API エンドポイント

| メソッド | パス | 説明 |
|---|---|---|
| GET | `/application-types/{id}/route-template` | ルートテンプレート管理ページ表示 |
| POST | `/application-types/{id}/route-template` | ルートテンプレート作成 |
| POST | `/application-types/{id}/route-template/steps` | ステップ追加 |
| POST | `/application-types/{id}/route-template/steps/{stepId}/edit` | ステップ更新 |
| POST | `/application-types/{id}/route-template/steps/{stepId}/delete` | ステップ削除 |
| POST | `/application-types/{id}/route-template/steps/reorder` | ステップ並び替え（AJAX） |

## DB スキーマ

### route_templates

| カラム | 型 | 説明 |
|---|---|---|
| id | BIGINT | PK（自動採番） |
| application_type_id | BIGINT | 申請種別 ID（UNIQUE、FK） |
| created_at | TIMESTAMPTZ | 作成日時 |
| updated_at | TIMESTAMPTZ | 更新日時 |

### route_template_steps

| カラム | 型 | 説明 |
|---|---|---|
| id | BIGINT | PK（自動採番） |
| route_template_id | BIGINT | ルートテンプレート ID（FK） |
| step_order | INT | 並び順（0始まり） |
| step_type | VARCHAR(50) | ステップ種別 |
| approval_type | VARCHAR(50) | 承認タイプ |
| assignee_user_id | BIGINT | 特定ユーザー ID（FK なし、疎結合） |
| assignee_position_id | BIGINT | 特定役職 ID（FK なし、疎結合） |
| condition | JSONB | 条件分岐（null = 常に実行） |
| created_at | TIMESTAMPTZ | 作成日時 |
| updated_at | TIMESTAMPTZ | 更新日時 |

## 疎結合設計

`assignee_user_id` と `assignee_position_id` は、`users` テーブルおよび `positions` テーブルへの FK 制約を持たない。これは `master` モジュールから `user` / `organization` モジュールへの依存を排除するためのトレードオフ。

代わりに `master` モジュール内に `UserReferenceRepository` / `PositionReferenceRepository` 出力ポートを定義し、直接 DB を参照する実装で存在確認を行う。
