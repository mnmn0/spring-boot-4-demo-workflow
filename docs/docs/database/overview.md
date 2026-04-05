---
sidebar_position: 1
---

# データベース設計概要

## 接続情報（ローカル）

| 項目 | 値 |
|---|---|
| ホスト | `localhost` |
| データベース名 | `spring-boot-template` |
| ユーザー | `appuser` |
| パスワード | `secret` |

`compose.yaml` で起動される Docker コンテナの設定。Spring Boot 起動時に自動起動される。

## マイグレーション方針

- Flyway を使用
- ファイルは `src/main/resources/db/migration/` に配置
- 命名規則: `V{連番}__{説明}.sql`（例: `V1__create_organization_tables.sql`）
- マイグレーションファイルは一度適用したら変更しない

### マイグレーションファイル一覧

| ファイル | 内容 | Phase |
|---|---|---|
| `V1__init.sql` | users（初期スキーマ） | Phase 1: 基盤 |
| `V2__add_password_hash_to_users.sql` | users.password_hash 追加 | Phase 1: 基盤 |
| `V3__create_departments_and_positions.sql` | departments, positions | Phase 1: 基盤 |
| `V4__extend_users_for_management.sql` | users のユーザー管理向け拡張 | Phase 1: 基盤 |
| `V5__add_users_position_index_and_role_check.sql` | インデックス・ロール制約 | Phase 1: 基盤 |
| `V6__create_application_types.sql` | application_types | Phase 2: ワークフロー定義 |
| `V7__add_unique_constraint_to_application_type_name.sql` | application_types.name UNIQUE | Phase 2: ワークフロー定義 |
| `V8__create_form_field_definitions.sql` | form_field_definitions | Phase 2: ワークフロー定義 |
| `V9__create_route_templates.sql` | route_templates, route_template_steps | Phase 2: ワークフロー定義 |
| `V10__create_applications.sql` | applications, application_form_values, approval_routes, approval_steps | Phase 3: ワークフロー実行 |
| `V11__create_approval_actions.sql` | approval_actions | Phase 3: ワークフロー実行 |
| `V12__create_proxy_approvals.sql` | proxy_approvals | Phase 3: ワークフロー実行 |
| `V13__create_magic_link_tokens.sql` | magic_link_tokens（パスワードレス認証） | Phase 4: 認証強化 |
| `V14__make_password_hash_nullable.sql` | users.password_hash を NULL 許容に変更 | Phase 4: 認証強化 |
| `V15__create_event_publication.sql` | event_publication（Spring Modulith JDBC） | Phase 5: イベント基盤 |
| `V16__create_notifications.sql` | notifications | Phase 5: UX |
| `V17__upgrade_event_publication_to_v2_schema.sql` | event_publication に V2 スキーマの status・completion_attempts・last_resubmission_date を冪等に追加 | Phase 5: イベント基盤 |

## モジュールとテーブルの対応

| Spring Modulith モジュール | テーブル | 対応 Issue |
|---|---|---|
| `organization` | departments, positions | #5 |
| `user` | users | #4, #6 |
| `master` | application_types, form_field_definitions, route_templates, route_template_steps | #7, #8, #9 |
| `application` | applications, application_form_values, approval_routes, approval_steps, approval_actions, proxy_approvals | #10, #11, #12, #13 |
| `notification` | notifications | #14 |

## ER 図

```mermaid
erDiagram
    %% ===== Phase 1: 基盤 =====
    departments ||--o{ departments : "parent"
    departments ||--o{ users : "所属"
    positions ||--o{ users : "役職"

    departments {
        bigint id PK
        varchar name
        bigint parent_department_id FK "NULL = ルート部署"
        int level "階層レベル (1-10)"
        timestamptz created_at
        timestamptz updated_at
    }

    positions {
        bigint id PK
        varchar name
        int level "役職レベル (大きいほど上位)"
        timestamptz created_at
        timestamptz updated_at
    }

    users {
        bigint id PK
        varchar name
        varchar email "UNIQUE"
        varchar password_hash "NULL 許容 - マジックリンク認証に移行済み"
        bigint department_id FK
        bigint position_id FK
        varchar role "ADMIN / USER"
        boolean enabled "DEFAULT TRUE"
        timestamptz created_at
        timestamptz updated_at
    }

    %% ===== Phase 2: ワークフロー定義 =====
    application_types ||--o{ form_field_definitions : "フォーム定義"
    application_types ||--|| route_templates : "承認ルート定義"
    route_templates ||--o{ route_template_steps : "ステップ定義"
    users ||--o{ route_template_steps : "特定ユーザー指定"
    positions ||--o{ route_template_steps : "特定役職指定"

    application_types {
        bigint id PK
        varchar name
        text description
        boolean enabled "DEFAULT TRUE"
        timestamptz created_at
        timestamptz updated_at
    }

    form_field_definitions {
        bigint id PK
        bigint application_type_id FK
        int field_order
        varchar field_name "UNIQUE with type_id"
        varchar label
        varchar field_type "TEXT/TEXTAREA/NUMBER/DATE/SELECT/FILE"
        boolean required "DEFAULT FALSE"
        jsonb options "SELECT の選択肢"
        boolean used_for_condition "DEFAULT FALSE"
        timestamptz created_at
        timestamptz updated_at
    }

    route_templates {
        bigint id PK
        bigint application_type_id FK "UNIQUE"
        timestamptz created_at
        timestamptz updated_at
    }

    route_template_steps {
        bigint id PK
        bigint route_template_id FK
        int step_order "UNIQUE with template_id"
        varchar step_type "SPECIFIC_USER 等"
        varchar approval_type "APPROVE / CIRCULATION"
        bigint assignee_user_id FK "NULL"
        bigint assignee_position_id FK "NULL"
        jsonb condition "NULL = 常に実行"
        timestamptz created_at
        timestamptz updated_at
    }

    %% ===== Phase 3: ワークフロー実行 =====
    application_types ||--o{ applications : "種別"
    users ||--o{ applications : "申請者"
    applications ||--o{ application_form_values : "入力値"
    form_field_definitions ||--o{ application_form_values : "フィールド定義"
    applications ||--|| approval_routes : "承認ルート"
    approval_routes ||--o{ approval_steps : "ステップ"
    users ||--o{ approval_steps : "担当者"
    approval_steps ||--o{ approval_actions : "操作履歴"
    users ||--o{ approval_actions : "操作者"
    users ||--o{ proxy_approvals : "元の承認者"
    users ||--o{ proxy_approvals : "代理者"

    applications {
        bigint id PK
        bigint application_type_id FK
        bigint applicant_id FK
        varchar title
        varchar status "DRAFT/IN_PROGRESS/APPROVED/REJECTED/SENT_BACK"
        timestamptz created_at
        timestamptz updated_at
    }

    application_form_values {
        bigint id PK
        bigint application_id FK
        bigint form_field_definition_id FK
        text value
        timestamptz created_at
    }

    approval_routes {
        bigint id PK
        bigint application_id FK "UNIQUE"
        timestamptz created_at
    }

    approval_steps {
        bigint id PK
        bigint approval_route_id FK
        int step_order "UNIQUE with route_id"
        bigint assignee_id FK
        varchar approval_type "APPROVE / CIRCULATION"
        varchar status "WAITING/CURRENT/APPROVED 等"
        timestamptz created_at
        timestamptz updated_at
    }

    approval_actions {
        bigint id PK
        bigint approval_step_id FK
        bigint actor_id FK
        varchar action_type "APPROVE/REJECT/SEND_BACK/CIRCULATE"
        text comment
        int send_back_to_step_order
        bigint proxy_for_user_id FK "NULL = 本人操作"
        timestamptz created_at
    }

    proxy_approvals {
        bigint id PK
        bigint original_user_id FK
        bigint proxy_user_id FK
        date start_date
        date end_date
        timestamptz created_at
        timestamptz updated_at
    }

    %% ===== Phase 4: 認証強化（パスワードレス） =====
    users ||--o{ magic_link_tokens : "ログイントークン"

    magic_link_tokens {
        bigint id PK
        varchar email
        varchar token_hash "UNIQUE - SHA-256"
        timestamptz expires_at
        timestamptz used_at "NULL = 未使用"
        timestamptz created_at
    }

    %% ===== Phase 5: UX =====
    users ||--o{ notifications : "通知先"
    applications ||--o{ notifications : "関連申請"

    notifications {
        bigint id PK
        bigint recipient_user_id FK
        varchar type "APPROVAL_REQUEST 等"
        bigint application_id FK "関連する申請（NULL 可）"
        varchar title
        text message
        boolean read "DEFAULT FALSE"
        timestamptz created_at
    }
```

## 状態遷移

### 申請ステータス (`applications.status`)

```mermaid
stateDiagram-v2
    [*] --> DRAFT : 下書き保存
    DRAFT --> IN_PROGRESS : 提出
    IN_PROGRESS --> APPROVED : 最終承認
    IN_PROGRESS --> REJECTED : 却下
    IN_PROGRESS --> SENT_BACK : 差し戻し
    SENT_BACK --> IN_PROGRESS : 再申請
```

### 承認ステップステータス (`approval_steps.status`)

```mermaid
stateDiagram-v2
    [*] --> WAITING
    WAITING --> CURRENT : 前ステップ完了
    WAITING --> SKIPPED : 条件不一致
    CURRENT --> APPROVED : 承認
    CURRENT --> REJECTED : 却下
    CURRENT --> SENT_BACK : 差し戻し
    SENT_BACK --> WAITING : リセット
    SENT_BACK --> CURRENT : 差し戻し先
```

## 設計上の決定事項

| 項目 | 決定 | 理由 |
|---|---|---|
| 通知の既読カラム | カラム名は `read`（`is_read` ではない） | V16 で採用。ドメイン語彙としても簡潔 |
| 認証方式 | マジックリンク（パスワードレス） | V14 で `password_hash` を NULL 許容化、V13 で `magic_link_tokens` を追加 |
| `approval_actions.action_type` | APPROVE / REJECT / SEND_BACK / CIRCULATE | 回覧確認（#13）を操作履歴として統一的に記録 |
| `approval_actions.proxy_for_user_id` | 代理承認時に元ユーザーを記録 | 操作履歴で「誰の代理か」を追跡可能にする（#12） |
| タイムスタンプ型 | `TIMESTAMP WITH TIME ZONE` | タイムゾーン対応。Java 側は `OffsetDateTime` にマッピング |
| 主キー生成 | `BIGSERIAL` / `GENERATED ALWAYS AS IDENTITY` | MyBatis + PostgreSQL で扱いやすい自動採番方式 |
