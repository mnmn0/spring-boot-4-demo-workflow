---
sidebar_position: 2
---

# テーブル定義

## Phase 1: 基盤

### departments（部署）

組織の部署を階層構造で管理する。Materialized Path パターンで階層を表現し、`parent_department_id` で参照整合性を担保する。最大10階層まで。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGINT | ○ | GENERATED ALWAYS | 主キー |
| name | VARCHAR(255) | ○ | - | 部署名 |
| parent_department_id | BIGINT | - | NULL | 親部署 ID（NULL = ルート部署） |
| path | VARCHAR(1000) | ○ | '/' | Materialized Path（例: `/1/2/3/`） |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

- 階層の深さ（depth）は `path` 内の `/` の数 - 1 で算出
- 子孫の取得: `WHERE path LIKE '/1/2/%'`
- 循環参照の検出: 新しい親の `path` が自身の `path` で始まっていないか確認

**制約:**

- `PK`: id
- `FK`: parent_department_id → departments(id)

**インデックス:**

- `idx_departments_path` ON (path)
- `idx_departments_parent` ON (parent_department_id)

```sql
CREATE TABLE departments (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name                 VARCHAR(255)  NOT NULL,
    parent_department_id BIGINT        REFERENCES departments(id),
    path                 VARCHAR(1000) NOT NULL DEFAULT '/',
    created_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_departments_path ON departments(path);
CREATE INDEX idx_departments_parent ON departments(parent_department_id);
```

---

### positions（役職）

役職マスタ。`level` が大きいほど上位の役職を表す。承認ルートの動的解決に使用する。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| name | VARCHAR(255) | ○ | - | 役職名（例: 部長、課長） |
| level | INT | ○ | - | 役職レベル（大きいほど上位） |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

**制約:**

- `PK`: id

```sql
CREATE TABLE positions (
    id         BIGSERIAL PRIMARY KEY,
    name       VARCHAR(255) NOT NULL,
    level      INT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);
```

---

### users（ユーザー）

システムのユーザーを管理する。認証はマジックリンク（パスワードレス）を採用しており、`password_hash` は NULL 許容で残している（V14）。組織上の所属（department + position）を持つ。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| name | VARCHAR(255) | ○ | - | 表示名 |
| email | VARCHAR(255) | ○ | - | メールアドレス（ログイン ID） |
| password_hash | VARCHAR(255) | - | NULL | BCrypt ハッシュ（マジックリンク移行後は未使用。V14 で NULL 許容に変更） |
| department_id | BIGINT | - | NULL | 所属部署 |
| position_id | BIGINT | - | NULL | 役職 |
| role | VARCHAR(50) | ○ | 'USER' | ロール（ADMIN / USER） |
| enabled | BOOLEAN | ○ | TRUE | 有効フラグ（FALSE = 論理削除） |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

**制約:**

- `PK`: id
- `UNIQUE`: email
- `FK`: department_id → departments(id)
- `FK`: position_id → positions(id)

**インデックス:**

- `idx_users_department` ON (department_id)

```sql
CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255),                 -- V14 で NULL 許容に変更
    department_id BIGINT REFERENCES departments(id),
    position_id   BIGINT REFERENCES positions(id),
    role          VARCHAR(50) NOT NULL DEFAULT 'USER',
    enabled       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_department ON users(department_id);
```

---

## Phase 2: ワークフロー定義

### application_types（申請種別）

経費精算・稟議・購入申請など、申請の種類を管理するマスタテーブル。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| name | VARCHAR(255) | ○ | - | 申請種別名 |
| description | TEXT | - | NULL | 説明 |
| enabled | BOOLEAN | ○ | TRUE | 有効フラグ |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

**制約:**

- `PK`: id

```sql
CREATE TABLE application_types (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(255) NOT NULL,
    description TEXT,
    enabled     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);
```

---

### form_field_definitions（フォームフィールド定義）

申請種別ごとの動的フォームフィールドを定義する。管理者がフォーム項目を自由に構築できる。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| application_type_id | BIGINT | ○ | - | 申請種別 |
| field_order | INT | ○ | - | 表示順 |
| field_name | VARCHAR(255) | ○ | - | フィールド名（プログラム上の識別子） |
| label | VARCHAR(255) | ○ | - | 表示ラベル |
| field_type | VARCHAR(50) | ○ | - | フィールド型 |
| required | BOOLEAN | ○ | FALSE | 必須フラグ |
| options | JSONB | - | NULL | SELECT の選択肢（例: `["交通費","宿泊費"]`） |
| used_for_condition | BOOLEAN | ○ | FALSE | 承認ルートの条件分岐に使用するか |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

**`field_type` の値:**

| 値 | 説明 |
|---|---|
| `TEXT` | 1行テキスト |
| `TEXTAREA` | 複数行テキスト |
| `NUMBER` | 数値 |
| `DATE` | 日付 |
| `SELECT` | プルダウン選択（`options` に選択肢を設定） |
| `FILE` | ファイル添付（定義のみ、実装は後続） |

**制約:**

- `PK`: id
- `FK`: application_type_id → application_types(id)
- `UNIQUE`: (application_type_id, field_name)

```sql
CREATE TABLE form_field_definitions (
    id                  BIGSERIAL PRIMARY KEY,
    application_type_id BIGINT NOT NULL REFERENCES application_types(id),
    field_order         INT NOT NULL,
    field_name          VARCHAR(255) NOT NULL,
    label               VARCHAR(255) NOT NULL,
    field_type          VARCHAR(50) NOT NULL,
    required            BOOLEAN NOT NULL DEFAULT FALSE,
    options             JSONB,
    used_for_condition  BOOLEAN NOT NULL DEFAULT FALSE,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (application_type_id, field_name)
);
```

---

### route_templates（ルートテンプレート）

申請種別ごとに 1 つの承認ルートテンプレートを定義する。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| application_type_id | BIGINT | ○ | - | 申請種別（1対1） |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

**制約:**

- `PK`: id
- `FK`: application_type_id → application_types(id)
- `UNIQUE`: application_type_id

```sql
CREATE TABLE route_templates (
    id                  BIGSERIAL PRIMARY KEY,
    application_type_id BIGINT NOT NULL UNIQUE REFERENCES application_types(id),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);
```

---

### route_template_steps（ルートテンプレートステップ）

ルートテンプレートの各承認ステップを定義する。条件分岐の設定が可能。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| route_template_id | BIGINT | ○ | - | ルートテンプレート |
| step_order | INT | ○ | - | ステップ順序 |
| step_type | VARCHAR(50) | ○ | - | ステップタイプ |
| approval_type | VARCHAR(20) | ○ | - | 承認タイプ（APPROVE / CIRCULATION） |
| assignee_user_id | BIGINT | - | NULL | 特定ユーザー（SPECIFIC_USER 用） |
| assignee_position_id | BIGINT | - | NULL | 特定役職（SPECIFIC_ROLE 用） |
| condition | JSONB | - | NULL | 条件分岐（NULL = 常に実行） |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

**`step_type` の値:**

| 値 | 説明 | 使用カラム |
|---|---|---|
| `SPECIFIC_USER` | 特定ユーザー指定 | assignee_user_id |
| `APPLICANT_MANAGER` | 申請者の直属上長 | - （動的解決） |
| `DEPARTMENT_MANAGER` | 申請者の所属部長 | - （動的解決） |
| `UPPER_DEPARTMENT_MANAGER` | 上位部署の部長 | - （動的解決） |
| `SPECIFIC_ROLE` | 特定役職の人 | assignee_position_id |

**`condition` の JSON 形式:**

```json
{
  "fieldName": "amount",
  "operator": ">=",
  "value": 100000
}
```

対応演算子: `==`, `!=`, `>`, `>=`, `<`, `<=`

**制約:**

- `PK`: id
- `FK`: route_template_id → route_templates(id)
- `FK`: assignee_user_id → users(id)
- `FK`: assignee_position_id → positions(id)
- `UNIQUE`: (route_template_id, step_order)

```sql
CREATE TABLE route_template_steps (
    id                   BIGSERIAL PRIMARY KEY,
    route_template_id    BIGINT NOT NULL REFERENCES route_templates(id),
    step_order           INT NOT NULL,
    step_type            VARCHAR(50) NOT NULL,
    approval_type        VARCHAR(20) NOT NULL,
    assignee_user_id     BIGINT REFERENCES users(id),
    assignee_position_id BIGINT REFERENCES positions(id),
    condition            JSONB,
    created_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (route_template_id, step_order)
);
```

---

## Phase 3: ワークフロー実行

### applications（申請）

ユーザーが作成・提出する申請を管理する。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| application_type_id | BIGINT | ○ | - | 申請種別 |
| applicant_id | BIGINT | ○ | - | 申請者 |
| title | VARCHAR(255) | ○ | - | 申請タイトル |
| status | VARCHAR(20) | ○ | 'DRAFT' | 申請ステータス |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

**`status` の値:** DRAFT / IN_PROGRESS / APPROVED / REJECTED / SENT_BACK

**制約:**

- `PK`: id
- `FK`: application_type_id → application_types(id)
- `FK`: applicant_id → users(id)

**インデックス:**

- `idx_applications_applicant` ON (applicant_id)
- `idx_applications_status` ON (status)

```sql
CREATE TABLE applications (
    id                  BIGSERIAL PRIMARY KEY,
    application_type_id BIGINT NOT NULL REFERENCES application_types(id),
    applicant_id        BIGINT NOT NULL REFERENCES users(id),
    title               VARCHAR(255) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_applications_applicant ON applications(applicant_id);
CREATE INDEX idx_applications_status ON applications(status);
```

---

### application_form_values（申請フォーム入力値）

申請ごとの動的フォーム入力値を保存する。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| application_id | BIGINT | ○ | - | 申請 |
| form_field_definition_id | BIGINT | ○ | - | フォームフィールド定義 |
| value | TEXT | - | NULL | 入力値（全型を文字列で保存） |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |

**制約:**

- `PK`: id
- `FK`: application_id → applications(id)
- `FK`: form_field_definition_id → form_field_definitions(id)
- `UNIQUE`: (application_id, form_field_definition_id)

```sql
CREATE TABLE application_form_values (
    id                       BIGSERIAL PRIMARY KEY,
    application_id           BIGINT NOT NULL REFERENCES applications(id),
    form_field_definition_id BIGINT NOT NULL REFERENCES form_field_definitions(id),
    value                    TEXT,
    created_at               TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (application_id, form_field_definition_id)
);
```

---

### approval_routes（承認ルート）

申請提出時にルートテンプレートから生成される実際の承認ルート。申請と 1 対 1。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| application_id | BIGINT | ○ | - | 申請（1対1） |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |

**制約:**

- `PK`: id
- `FK`: application_id → applications(id)
- `UNIQUE`: application_id

```sql
CREATE TABLE approval_routes (
    id             BIGSERIAL PRIMARY KEY,
    application_id BIGINT NOT NULL UNIQUE REFERENCES applications(id),
    created_at     TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);
```

---

### approval_steps（承認ステップ）

承認ルートの各ステップ。テンプレートの動的ステップが実ユーザーに解決された状態で保存される。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| approval_route_id | BIGINT | ○ | - | 承認ルート |
| step_order | INT | ○ | - | ステップ順序 |
| assignee_id | BIGINT | ○ | - | 担当者（解決済み実ユーザー） |
| approval_type | VARCHAR(20) | ○ | - | 承認タイプ（APPROVE / CIRCULATION） |
| status | VARCHAR(20) | ○ | 'WAITING' | ステップステータス |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

**`status` の値:** WAITING / CURRENT / APPROVED / SENT_BACK / REJECTED / SKIPPED

**制約:**

- `PK`: id
- `FK`: approval_route_id → approval_routes(id)
- `FK`: assignee_id → users(id)
- `UNIQUE`: (approval_route_id, step_order)

**インデックス:**

- `idx_approval_steps_assignee_status` ON (assignee_id, status)

```sql
CREATE TABLE approval_steps (
    id                BIGSERIAL PRIMARY KEY,
    approval_route_id BIGINT NOT NULL REFERENCES approval_routes(id),
    step_order        INT NOT NULL,
    assignee_id       BIGINT NOT NULL REFERENCES users(id),
    approval_type     VARCHAR(20) NOT NULL,
    status            VARCHAR(20) NOT NULL DEFAULT 'WAITING',
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (approval_route_id, step_order)
);

CREATE INDEX idx_approval_steps_assignee_status ON approval_steps(assignee_id, status);
```

---

### approval_actions（承認操作履歴）

承認・却下・差し戻し・回覧確認の操作を記録する。代理承認の場合は `proxy_for_user_id` に元ユーザーを記録する。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| approval_step_id | BIGINT | ○ | - | 対象の承認ステップ |
| actor_id | BIGINT | ○ | - | 操作者 |
| action_type | VARCHAR(20) | ○ | - | 操作種別 |
| comment | TEXT | - | NULL | コメント（REJECT / SEND_BACK は必須） |
| send_back_to_step_order | INT | - | NULL | 差し戻し先ステップ順序 |
| proxy_for_user_id | BIGINT | - | NULL | 代理承認時の元ユーザー |
| created_at | TIMESTAMPTZ | ○ | NOW() | 操作日時 |

**`action_type` の値:**

| 値 | 説明 |
|---|---|
| `APPROVE` | 承認 |
| `REJECT` | 却下（comment 必須） |
| `SEND_BACK` | 差し戻し（comment 必須、send_back_to_step_order 必須） |
| `CIRCULATE` | 回覧確認 |

**制約:**

- `PK`: id
- `FK`: approval_step_id → approval_steps(id)
- `FK`: actor_id → users(id)
- `FK`: proxy_for_user_id → users(id)

```sql
CREATE TABLE approval_actions (
    id                      BIGSERIAL PRIMARY KEY,
    approval_step_id        BIGINT NOT NULL REFERENCES approval_steps(id),
    actor_id                BIGINT NOT NULL REFERENCES users(id),
    action_type             VARCHAR(20) NOT NULL,
    comment                 TEXT,
    send_back_to_step_order INT,
    proxy_for_user_id       BIGINT REFERENCES users(id),
    created_at              TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);
```

---

### proxy_approvals（代理承認設定）

承認者の不在時に代理者を設定するためのテーブル。期間指定で有効化する。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGSERIAL | ○ | auto | 主キー |
| original_user_id | BIGINT | ○ | - | 元の承認者 |
| proxy_user_id | BIGINT | ○ | - | 代理者 |
| start_date | DATE | ○ | - | 開始日 |
| end_date | DATE | ○ | - | 終了日 |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |
| updated_at | TIMESTAMPTZ | ○ | NOW() | 更新日時 |

**制約:**

- `PK`: id
- `FK`: original_user_id → users(id)
- `FK`: proxy_user_id → users(id)
- `CHECK`: start_date <= end_date
- `CHECK`: original_user_id != proxy_user_id

**インデックス:**

- `idx_proxy_approvals_proxy` ON (proxy_user_id, start_date, end_date)

```sql
CREATE TABLE proxy_approvals (
    id               BIGSERIAL PRIMARY KEY,
    original_user_id BIGINT NOT NULL REFERENCES users(id),
    proxy_user_id    BIGINT NOT NULL REFERENCES users(id),
    start_date       DATE NOT NULL,
    end_date         DATE NOT NULL,
    created_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CHECK (start_date <= end_date),
    CHECK (original_user_id != proxy_user_id)
);

CREATE INDEX idx_proxy_approvals_proxy ON proxy_approvals(proxy_user_id, start_date, end_date);
```

---

## Phase 4: 認証強化（パスワードレス）

### magic_link_tokens（マジックリンクトークン）

メール宛に発行する 1 回限りの認証トークン。V13 で追加。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGINT | ○ | GENERATED ALWAYS | 主キー |
| email | VARCHAR(255) | ○ | - | 発行先メールアドレス |
| token_hash | VARCHAR(64) | ○ | - | トークンの SHA-256 ハッシュ（UNIQUE） |
| expires_at | TIMESTAMPTZ | ○ | - | 有効期限 |
| used_at | TIMESTAMPTZ | - | NULL | 使用済み日時（NULL = 未使用） |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |

**制約:**

- `PK`: id
- `UNIQUE`: token_hash

**インデックス:**

- `idx_magic_link_tokens_email` ON (email)
- `idx_magic_link_tokens_expires_at` ON (expires_at)

```sql
CREATE TABLE magic_link_tokens (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email      VARCHAR(255) NOT NULL,
    token_hash VARCHAR(64)  NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at    TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_magic_link_tokens_email ON magic_link_tokens(email);
CREATE INDEX idx_magic_link_tokens_expires_at ON magic_link_tokens(expires_at);
```

---

## Phase 5: UX

### notifications（通知）

アプリ内通知を管理する。ワークフローイベント発生時に Spring Modulith の `@ApplicationModuleListener` 経由で生成される。V16 で追加。

| カラム名 | 型 | NOT NULL | デフォルト | 説明 |
|---|---|---|---|---|
| id | BIGINT | ○ | GENERATED ALWAYS | 主キー |
| recipient_user_id | BIGINT | ○ | - | 通知先ユーザー |
| type | VARCHAR(30) | ○ | - | 通知種別（CHECK 制約あり） |
| application_id | BIGINT | - | NULL | 関連する申請 ID |
| title | VARCHAR(255) | ○ | - | 通知タイトル |
| message | TEXT | ○ | - | 通知メッセージ |
| read | BOOLEAN | ○ | FALSE | 既読フラグ |
| created_at | TIMESTAMPTZ | ○ | NOW() | 作成日時 |

**`type` の値:**

| 値 | 説明 |
|---|---|
| `APPROVAL_REQUEST` | 承認依頼 |
| `APPROVED` | 承認完了 |
| `REJECTED` | 却下 |
| `SENT_BACK` | 差し戻し |
| `CIRCULATION` | 回覧 |
| `PROXY_APPROVED` | 代理承認された |

**制約:**

- `PK`: id
- `FK`: recipient_user_id → users(id)
- `FK`: application_id → applications(id)
- `CHECK`: type IN (上記 6 値)

**インデックス:**

- `idx_notifications_recipient` ON (recipient_user_id)
- `idx_notifications_recipient_unread` ON (recipient_user_id, read) WHERE read = FALSE — 未読通知の高速取得用部分インデックス

```sql
CREATE TABLE notifications (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    recipient_user_id BIGINT NOT NULL REFERENCES users(id),
    type              VARCHAR(30) NOT NULL,
    application_id    BIGINT REFERENCES applications(id),
    title             VARCHAR(255) NOT NULL,
    message           TEXT NOT NULL,
    read              BOOLEAN NOT NULL DEFAULT FALSE,
    created_at        TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notifications_recipient ON notifications (recipient_user_id);
CREATE INDEX idx_notifications_recipient_unread ON notifications (recipient_user_id, read) WHERE read = FALSE;

ALTER TABLE notifications
    ADD CONSTRAINT chk_notification_type CHECK (
        type IN ('APPROVAL_REQUEST', 'APPROVED', 'REJECTED', 'SENT_BACK', 'CIRCULATION', 'PROXY_APPROVED')
    );
```
