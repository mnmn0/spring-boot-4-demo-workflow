---
sidebar_position: 2
---

# パッケージ構成

## Spring Modulith モジュール構成

Spring Modulith により、機能ごとにモジュール（トップレベルパッケージ）を分割する。
各モジュールはトップレベルの `package-info.java` に `@ApplicationModule` を付けることで境界を宣言し、
`ModuleStructureTest`（`ApplicationModules.verify()`）がモジュール間の不正な依存を検出する。

このプロジェクトはモジュールの複雑度に応じて内部構造を使い分ける（[ADR-001](../adr/001-module-boundary-and-selective-hexagonal) 参照）。

| 内部構造 | 適用基準 | 適用モジュール |
|---|---|---|
| **Hexagonal**（Template A） | ドメインロジックが複雑、または他モジュールから参照される API を持つ | `organization`, `master`, `application`, `user` |
| **Flat**（Template C） | ドメインロジックを持たない横断的関心事 | `auth`, `web` |

---

## Template A: Hexagonal Architecture

`organization`・`master`・`application`・`user` モジュールが採用する 5 層構造。

```
{module}/
├── package-info.java                    # @NullMarked @ApplicationModule
├── domain/                              # ドメインモデル（Record）・例外
├── application/                         # アプリケーション層
│   ├── {Name}QueryService.java          # 参照系ビジネスロジック実装
│   ├── {Name}CommandService.java        # 更新系ビジネスロジック実装
│   ├── presenter/                       # （任意）画面表示向けの組み立てコンポーネント
│   └── port/
│       ├── in/                          # 駆動ポート（*QueryUseCase / *CommandUseCase）
│       └── out/                         # 被駆動ポート（Repository インターフェース）
└── adapter/
    ├── in/web/                          # Controller・Command DTO・View
    └── out/persistence/                 # MyBatis*Repository・*Mapper・*Row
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
│   │   └── *Exception.java                  # ドメイン例外（13 クラス）
│   │
│   ├── application/
│   │   ├── ApplicationCommandService.java   # 更新系ユースケース
│   │   ├── ApplicationQueryService.java     # 参照系ユースケース
│   │   ├── ApprovalCommandService.java
│   │   ├── ApprovalQueryService.java
│   │   ├── ProxyApprovalCommandService.java
│   │   ├── ProxyApprovalQueryService.java
│   │   ├── RouteResolutionService.java
│   │   ├── presenter/                       # 画面向けビュー組立
│   │   │   └── ApplicationDetailPresenter.java
│   │   ├── port/
│   │   │   ├── in/                          # @NamedInterface("api")
│   │   │   │   ├── ApplicationCommandUseCase.java
│   │   │   │   ├── ApplicationQueryUseCase.java
│   │   │   │   ├── ApprovalCommandUseCase.java
│   │   │   │   ├── ApprovalQueryUseCase.java
│   │   │   │   ├── ProxyApprovalCommandUseCase.java
│   │   │   │   ├── ProxyApprovalQueryUseCase.java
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
│       │   ├── ApplicationListView.java      # 画面向けView record
│       │   ├── ApprovalController.java
│       │   ├── ProxyApprovalController.java
│       │   └── *Command.java                 # 入力 DTO（8 クラス）
│       └── out/persistence/
│           ├── MyBatis*Repository.java       # Repository 実装（8 クラス）
│           ├── *Mapper.java                  # MyBatis @Mapper
│           └── *Row.java                     # DB 行マッピング用 Record
```

`organization`・`master` モジュールも同一構造。

### user（Template A — ユーザー管理）

```
├── user/
│   ├── package-info.java
│   ├── domain/
│   │   ├── User.java
│   │   ├── UserNotFoundException.java
│   │   └── EmailAlreadyExistsException.java
│   ├── application/
│   │   ├── UserApplicationService.java
│   │   └── port/
│   │       ├── in/                          # @NamedInterface("api")
│   │       │   ├── UserUseCase.java
│   │       │   └── UserListItem.java
│   │       └── out/
│   │           └── UserRepository.java
│   └── adapter/
│       ├── in/web/
│       │   ├── UserController.java
│       │   ├── UserApiController.java
│       │   ├── UserResponse.java
│       │   ├── CreateUserCommand.java
│       │   ├── UpdateUserCommand.java
│       │   └── ResetPasswordCommand.java
│       └── out/persistence/
│           ├── MyBatisUserRepository.java
│           └── UserMapper.java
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
│   ├── ActiveUserCheckFilter.java
│   ├── LoginController.java
│   └── DevDataInitializer.java
```

### web（Template C — Web 横断的関心事）

```
├── web/
│   ├── package-info.java
│   └── ActiveMenuAdvice.java                # 全Controller共通のactiveMenu自動設定（@ControllerAdvice）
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

| 種類 | 接尾辞 / パターン | 配置先 | 例 |
|---|---|---|---|
| ドメインレコード | なし | `domain/` | `User`, `Department` |
| ドメイン例外 | `Exception` | `domain/` | `UserNotFoundException` |
| 入力ポート（クエリ） | `QueryUseCase` | `application/port/in/` | `ApplicationQueryUseCase` |
| 入力ポート（コマンド） | `CommandUseCase` | `application/port/in/` | `ApplicationCommandUseCase` |
| 出力ポート | `Repository` | `application/port/out/` | `UserRepository` |
| アプリケーションサービス | `QueryService` / `CommandService` | `application/` | `ApplicationQueryService` |
| Presenter | `Presenter` | `application/presenter/` | `ApplicationDetailPresenter` |
| コントローラ | `Controller` | `adapter/in/web/` | `UserController` |
| コマンド DTO | `Command` | `adapter/in/web/` | `CreateUserCommand` |
| レスポンス DTO | `Response` | `adapter/in/web/` | `UserResponse` |
| 表示用 DTO | `View` | `adapter/in/web/` | `DepartmentView` |
| 永続化アダプタ | `MyBatis*Repository` | `adapter/out/persistence/` | `MyBatisUserRepository` |
| マッパー | `Mapper` | `adapter/out/persistence/` | `UserMapper` |
| DB 行マッピング | `Row` | `adapter/out/persistence/` | `ApplicationRow` |
| 参照ポート（他モジュール DB） | `*ReferenceRepository` | `application/port/out/` | `ApplicantReferenceRepository` |
| ドメインイベント | `Event` | `domain/` | `ApplicationSubmittedEvent` |

---

## モジュール公開境界（Named Interface）

Spring Modulith の `@NamedInterface` により、各モジュールの公開 API を `application/port/in/` パッケージに限定している。`@NamedInterface` が宣言されたモジュールでは、宣言されていないサブパッケージは内部実装として外部からアクセスできなくなる。

### 公開面の定義

| モジュール | Named Interface | パッケージ | 公開する型 |
|---|---|---|---|
| `organization` | `api` | `application/port/in/` | `DepartmentUseCase`, `PositionUseCase`, `DepartmentDto`, `PositionDto`, `DepartmentTreeNode` |
| `organization` | `events` | `application/event/` | （ドメインイベント用、将来利用） |
| `user` | `api` | `application/port/in/` | `UserUseCase`, `UserListItem` |
| `master` | `api` | `application/port/in/` | `ApplicationTypeQueryUseCase`, `ApplicationTypeCommandUseCase`, `FormFieldDefinitionQueryUseCase`, `FormFieldDefinitionCommandUseCase`, `RouteTemplateQueryUseCase`, `RouteTemplateCommandUseCase` |
| `application` | `api` | `application/port/in/` | `ApplicationQueryUseCase`, `ApplicationCommandUseCase`, `ApprovalQueryUseCase`, `ApprovalCommandUseCase`, `ProxyApprovalQueryUseCase`, `ProxyApprovalCommandUseCase` 等 |
| `auth` | （デフォルト） | ルートパッケージ | `AuthenticatedUserHolder` 等（フラット構造） |
| `web` | （デフォルト） | ルートパッケージ | `ActiveMenuAdvice`（フラット構造） |

新しいモジュール間参照を追加する際は、参照先パッケージに `@NamedInterface` を付けてから依存を宣言する。

### allowedDependencies

`@ApplicationModule(allowedDependencies = {...})` で許可する依存先を明示し、意図しないモジュール間依存をテストで検出する。

| モジュール | 許可する依存 |
|---|---|
| `organization` | なし（基盤モジュール） |
| `auth` | なし |
| `web` | なし |
| `user` | `organization :: api` |
| `application` | `auth` |
| `master` | なし（Reference Repository パターンで SQL 直接参照） |

### UseCase の戻り値と DTO

UseCase インターフェースの戻り値にはドメインオブジェクトを使わず、`port/in/` に定義した DTO レコードを使用する。これにより、ドメインモデルの変更がモジュール境界を超えて伝播しない。

```java
// NG: ドメイン型を外部に漏洩
List<Department> findAll();

// OK: DTO で公開
List<DepartmentDto> findAll();
```

### Reference Repository パターン

モジュール間のデータ参照で Java 型の依存を避けたい場合は、参照元モジュール内に Reference Repository（出力ポート）を定義し、SQL で直接他モジュールのテーブルを参照する。

```
application/application/port/out/ApplicantReferenceRepository  → users, departments テーブル
master/application/port/out/UserReferenceRepository             → users テーブル
```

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
- **user**: `organization :: api` に依存
- **master**: Reference Repository パターンで `user`・`organization` のテーブルを参照
- **application**: `auth` に依存。`master`・`user`・`organization` のデータを Reference Repository 経由で参照

---

## Controller を薄く保つ方針

Controller は以下の責務に集中させる:

- HTTP 入力の受付とバリデーション結果の分岐
- UseCase の呼び出し（`port/in` の `*QueryUseCase` / `*CommandUseCase`）
- 画面遷移（`redirect:` or `view name`）
- Presenter による画面向け組立結果を単一の `view` attribute として Model に載せる

Controller から `application.port.out`, MyBatis Mapper, `adapter.out` を直接参照しない。現在ユーザー ID の取得は `auth.AuthenticatedUserHolder` 経由のみ。画面共通の `activeMenu` 設定は `ActiveMenuAdvice`（`@ControllerAdvice`）が URL から自動推論する。

### Query/Command 分離

複雑な UseCase は `{Name}QueryUseCase` と `{Name}CommandUseCase` に分離する（`application` モジュールの `ApplicationQueryUseCase`/`ApplicationCommandUseCase` が参考例）。Service 実装もそれぞれ `{Name}QueryService`・`{Name}CommandService` に分かれる。

Query Service は `@Transactional(readOnly = true)` を付け、画面組立用の record（`*Detail`/`*FormData`/`*IndexData`/`*ListData` 等）を `port/in` に定義する。View 固有の計算や現在ユーザー解決は、`application/presenter/` に置いた Presenter コンポーネントが担う。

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
