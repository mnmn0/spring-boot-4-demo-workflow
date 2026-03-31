---
sidebar_position: 2
---

# パッケージ構成

## Spring Modulith モジュール構成

Spring Modulith により、機能ごとにモジュール（トップレベルパッケージ）を分割する。
各モジュールはトップレベルの `package-info.java` に `@ApplicationModule` を付けることで境界を宣言し、
`ModuleStructureTest`（`ApplicationModules.verify()`）がモジュール間の不正な依存を検出する。

このプロジェクトはモジュールの複雑度に応じて **3 種類の内部構造テンプレート** を使い分ける（[ADR-001](../adr/001-module-boundary-and-selective-hexagonal) 参照）。

| テンプレート | 適用基準 | 適用モジュール |
|---|---|---|
| **Template A**（Hexagonal） | 複数モジュールから参照される API を持ち、ドメインロジックが複雑 | `organization`, `master`, `application` |
| **Template B**（Middle-Ground） | ドメインモデルはあるが公開 API が少なく、ポート抽象化が不要 | `user`（移行予定） |
| **Template C**（Flat） | ドメインロジックを持たない横断的関心事 | `auth` |

現時点では `user` は Template C 相当の Flat 構造だが、Template B への移行を予定している。

---

## Template A: Hexagonal Architecture

`organization`・`master`・`application` モジュールが採用する 5 層構造。

```
{module}/
├── package-info.java                    # @NullMarked @ApplicationModule
├── domain/                              # ドメインモデル（Record）・例外
├── application/                         # アプリケーション層
│   ├── {Name}ApplicationService.java    # ビジネスロジック実装
│   └── port/
│       ├── in/                          # 駆動ポート（UseCase インターフェース）
│       └── out/                         # 被駆動ポート（Repository インターフェース）
└── adapter/
    ├── in/web/                          # Controller・Command DTO
    └── out/persistence/                 # MyBatis*Repository・*Mapper・*Row
```

### Template B: Middle-Ground

ドメインモデルを持つが、UseCase インターフェースやポート層を設けないモジュール向け。

```
{module}/
├── package-info.java                    # @NullMarked @ApplicationModule
├── domain/                              # ドメインモデル（Record）・例外
├── application/                         # サービス（UseCase インターフェースなし）
│   └── {Name}Service.java
├── adapter/
│   ├── in/web/                          # Controller・Command DTO
│   └── out/persistence/                 # MyBatis Mapper
```

### Template C: Flat

ドメインロジックを持たない横断的関心事のモジュール。

```
{module}/
├── package-info.java                    # @NullMarked @ApplicationModule
└── *.java                               # 全クラスをフラットに配置
```

---

## モジュール別パッケージ構成

### application（Template A — ワークフロー実行）

```
app/src/main/java/app/ninjin/springboottemplate/
│
├── application/
│   ├── package-info.java
│   │
│   ├── domain/
│   │   ├── Application.java
│   │   ├── ApplicationFormValue.java
│   │   ├── ApplicationStatus.java           # Enum
│   │   ├── ApprovalRoute.java
│   │   ├── ApprovalStep.java
│   │   ├── ApprovalStepStatus.java          # Enum
│   │   ├── ApprovalStepType.java            # Enum
│   │   ├── ApprovalAction.java
│   │   ├── ApprovalActionType.java          # Enum
│   │   ├── ProxyApproval.java
│   │   ├── ResolvedStep.java
│   │   └── *Exception.java                  # ドメイン例外（11 クラス）
│   │
│   ├── application/
│   │   ├── ApplicationService.java
│   │   ├── ApprovalService.java
│   │   ├── ProxyApprovalService.java
│   │   ├── RouteResolutionService.java
│   │   ├── port/
│   │   │   ├── in/                          # @NamedInterface("api")
│   │   │   │   ├── ApplicationUseCase.java
│   │   │   │   ├── ApprovalUseCase.java
│   │   │   │   ├── ProxyApprovalUseCase.java
│   │   │   │   └── FormValueDisplay.java
│   │   │   └── out/
│   │   │       ├── ApplicationRepository.java
│   │   │       ├── ApprovalRouteRepository.java
│   │   │       ├── ApprovalActionRepository.java
│   │   │       ├── ProxyApprovalRepository.java
│   │   │       ├── ApplicantReferenceRepository.java
│   │   │       ├── ApplicationTypeReferenceRepository.java
│   │   │       ├── FormFieldReferenceRepository.java
│   │   │       └── RouteTemplateReferenceRepository.java
│   │
│   └── adapter/
│       ├── in/web/
│       │   ├── ApplicationController.java
│       │   ├── ApprovalController.java
│       │   ├── ProxyApprovalController.java
│       │   └── *Command.java                # 入力 DTO（9 クラス）
│       └── out/persistence/
│           ├── MyBatis*Repository.java       # Repository 実装（8 クラス）
│           ├── *Mapper.java                  # MyBatis @Mapper
│           └── *Row.java                     # DB 行マッピング用 Record
```

`organization`・`master` モジュールも同一構造。

### user（現在 Flat → Template B 移行予定）

```
├── user/
│   ├── package-info.java
│   ├── User.java
│   ├── UserListItem.java
│   ├── UserResponse.java
│   ├── UserService.java
│   ├── UserMapper.java
│   ├── UserController.java
│   ├── UserApiController.java
│   ├── CreateUserCommand.java
│   ├── UpdateUserCommand.java
│   ├── ResetPasswordCommand.java
│   ├── UserNotFoundException.java
│   └── EmailAlreadyExistsException.java
```

### auth（Template C — 認証）

```
├── auth/
│   ├── package-info.java
│   ├── SecurityConfig.java
│   ├── AuthUser.java
│   ├── AuthUserMapper.java
│   ├── CustomUserDetailsService.java
│   ├── AuthenticatedUserHolder.java
│   ├── LoginController.java
│   └── DevDataInitializer.java
```

---

## リソース構成

```
app/src/main/resources/
├── application.yaml
├── messages.properties
├── db/migration/
│   ├── V1__init.sql
│   ├── V2__add_password_hash_to_users.sql
│   ├── V3__create_departments_and_positions.sql
│   ├── V4__extend_users_for_management.sql
│   ├── V5__add_users_position_index_and_role_check.sql
│   ├── V6__create_application_types.sql
│   ├── V7__add_unique_constraint_to_application_type_name.sql
│   ├── V8__create_form_field_definitions.sql
│   ├── V9__create_route_templates.sql
│   ├── V10__create_applications.sql
│   ├── V11__create_approval_actions.sql
│   └── V12__create_proxy_approvals.sql
└── mapper/
    ├── DepartmentMapper.xml
    ├── PositionMapper.xml
    ├── PositionReferenceMapper.xml
    ├── UserMapper.xml
    ├── UserReferenceMapper.xml
    ├── AuthUserMapper.xml
    ├── ApplicationTypeMapper.xml
    ├── FormFieldDefinitionMapper.xml
    ├── RouteTemplateMapper.xml
    └── application/                     # application モジュールのみサブディレクトリ
        ├── ApplicationMapper.xml
        ├── ApplicantRefMapper.xml
        ├── ApplicationTypeRefMapper.xml
        ├── ApprovalActionMapper.xml
        ├── ApprovalRouteMapper.xml
        ├── FormFieldRefMapper.xml
        ├── ProxyApprovalMapper.xml
        └── RouteTemplateRefMapper.xml
```

---

## テスト構成

```
app/src/test/java/app/ninjin/springboottemplate/
├── ArchitectureTest.java          # ArchUnit: Hexagonal 依存方向の検証
├── ModuleStructureTest.java       # Spring Modulith: モジュール境界の検証
├── organization/
├── master/
├── application/
├── user/
└── auth/
```

---

## 命名規則

| 種類 | 接尾辞 | 配置先 | 例 |
|---|---|---|---|
| ドメインモデル（Record） | なし | `domain/` | `Application`, `Department` |
| ドメイン例外 | `Exception` | `domain/` | `ApplicationNotFoundException` |
| 駆動ポート | `UseCase` | `application/port/in/` | `ApplicationUseCase` |
| 被駆動ポート | `Repository` | `application/port/out/` | `ApplicationRepository` |
| アプリケーションサービス | `Service` or `ApplicationService` | `application/` | `ApprovalService` |
| Controller | `Controller` | `adapter/in/web/` | `ApplicationController` |
| 入力 DTO（書き込み操作） | `Command` | `adapter/in/web/` | `CreateApplicationCommand` |
| 表示用 DTO | `View` | `adapter/in/web/` | `DepartmentView` |
| API レスポンス DTO | `Response` | モジュール直下 | `UserResponse` |
| 永続化アダプター | `MyBatis*Repository` | `adapter/out/persistence/` | `MyBatisApplicationRepository` |
| MyBatis Mapper | `Mapper` | `adapter/out/persistence/` | `ApplicationMapper` |
| DB 行マッピング | `Row` | `adapter/out/persistence/` | `ApplicationRow` |
| 参照ポート（他モジュール DB） | `*ReferenceRepository` | `application/port/out/` | `ApplicantReferenceRepository` |

---

## `@NamedInterface` ポリシー

`@NamedInterface` を付けたパッケージは他モジュールからの参照を許可する公開 API となる。

| モジュール | パッケージ | `@NamedInterface` | 用途 |
|---|---|---|---|
| `organization` | `application/port/in` | `"api"` | `user`, `master` が UseCase を参照 |
| `organization` | `application/event` | `"events"` | ドメインイベント（将来用） |
| `master` | `application/port/in` | `"api"` | 将来のモジュール間参照用 |
| `application` | `application/port/in` | `"api"` | 将来のモジュール間参照用 |

新しいモジュール間参照を追加する際は、参照先パッケージに `@NamedInterface` を付けてから依存を宣言する。

---

## モジュール間の依存ルール

```
                 ┌───────────┐
                 │   auth    │  認証（横断的。他モジュールに依存しない）
                 └───────────┘

┌──────────────┐ ┌───────────┐
│ organization │←│   user    │
│   （基盤）   │ │           │
└──────┬───────┘ └─────┬─────┘
       │                │
       └────────┬───────┘
                ↓
         ┌───────────┐
         │  master   │  ワークフロー定義
         └─────┬─────┘
               ↓
         ┌───────────┐
         │application│  ワークフロー実行
         └───────────┘
```

- **auth**: 他モジュールに依存しない。`AuthenticatedUserHolder` を各モジュールの Controller が参照
- **organization**: 他モジュールに依存しない。`@NamedInterface("api")` で UseCase を公開
- **user**: `organization` の UseCase に依存
- **master**: `organization` の UseCase に依存。`user` テーブルを Reference Repository 経由で参照
- **application**: `master`・`user`・`organization` のデータを Reference Repository 経由で参照。モジュール間でドメインオブジェクトを直接受け渡さず、ID + Reference Repository で疎結合を保つ

---

## 既知の逸脱事項

### Controller が出力ポートを直接参照している

`application` モジュールの Controller（`ApplicationController`・`ApprovalController`・`ProxyApprovalController`）は、画面表示用の参照データ取得のため UseCase を経由せず `*ReferenceRepository`（`port/out`）を直接注入している。

`master` モジュールの `RouteTemplateController` も同様に `UserReferenceRepository`・`PositionReferenceRepository` を直接注入している。

これは読み取り専用の参照データに対する実用上の判断だが、Hexagonal の原則（Controller は `port/in` のみ参照）からは逸脱している。クエリユースケースの導入による改善を予定している。

---

## 通知（notification）モジュールについて

通知モジュールは現時点では未実装。メール通知等のニーズが生じた時点で、`application` モジュールからのドメインイベント（`@ApplicationModuleListener`）を起点として別モジュールとして追加する設計を想定している。

---

## `@NullMarked` の付け方

新しいパッケージを追加するときは必ず `package-info.java` を作成する。

```java
@NullMarked
package app.ninjin.springboottemplate.your.module.subpackage;

import org.jspecify.annotations.NullMarked;
```

新モジュールのトップレベルには `@ApplicationModule` も追加する：

```java
@NullMarked
@ApplicationModule
package app.ninjin.springboottemplate.yourmodule;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;
```
