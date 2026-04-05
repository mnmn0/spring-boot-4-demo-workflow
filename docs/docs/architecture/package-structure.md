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
| **Hexagonal**（Template A） | ドメインロジックが複雑、または他モジュールから参照される API を持つ | `organization`, `user`, `master`, `application`, `notification` |
| **Flat**（Template C） | ドメインロジックを持たない横断的関心事 | `auth`, `web` |

---

## Template A: Hexagonal Architecture

`organization`・`user`・`master`・`application`・`notification` モジュールが採用する 5 層構造。

```
{module}/
├── package-info.java                    # @NullMarked @ApplicationModule
├── domain/                              # ドメインモデル（Record）・例外
├── application/                         # アプリケーション層
│   ├── {Name}ApplicationService.java    # ビジネスロジック実装
│   ├── presenter/                       # （任意）画面向けView組立コンポーネント
│   └── port/
│       ├── in/                          # 駆動ポート（UseCase インターフェース）
│       ├── in/dto/                      # 公開DTO（port.in で使う値オブジェクト）
│       │   └── {feature}/               # 大きいモジュールでは機能単位にサブ分割
│       └── out/                         # 被駆動ポート（Repository インターフェース）
└── adapter/
    ├── in/web/
    │   ├── controller/                  # Controller
    │   ├── command/                     # Command DTO（入力）
    │   └── support/                     # View・Response DTO／画面ヘルパー
    └── out/persistence/                 # MyBatis*Repository・*Mapper・*Row
```

`adapter/in/web/` は `controller/` / `command/` / `support/` の 3 サブパッケージに分割する（`support/` や `command/` が空になる場合は作らない）。

`application/port/in/dto/` は DTO が多いモジュール（目安 6 個以上）では機能単位のサブパッケージに分割する：

- `application` モジュール: `applications/`・`approvals/`・`proxy/`・`dashboard/`・`forms/`・`shared/`
- `master` モジュール: `applicationtype/`・`formfield/`・`routetemplate/`・`shared/`
- `user`・`organization`・`notification` モジュール: DTO 数が少ないためフラット配置

DTO サブパッケージごとに `package-info.java` で `@NullMarked` と `@NamedInterface("api")` を宣言して公開面に含める。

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
│   │   └── *Exception.java                  # ドメイン例外（14 クラス）
│   │
│   ├── application/
│   │   ├── ApplicationCommandService.java   # 申請の更新系ユースケース
│   │   ├── ApplicationQueryService.java     # 申請の参照系ユースケース
│   │   ├── ApprovalCommandService.java      # 承認操作の更新系ユースケース
│   │   ├── ApprovalQueryService.java        # 承認操作の参照系ユースケース
│   │   ├── ProxyApprovalCommandService.java # 代理承認設定の更新系ユースケース
│   │   ├── ProxyApprovalQueryService.java   # 代理承認設定の参照系ユースケース
│   │   ├── DashboardQueryService.java
│   │   ├── RouteResolutionService.java
│   │   ├── presenter/
│   │   │   └── ApplicationDetailPresenter.java
│   │   └── port/
│   │       ├── in/                          # @NamedInterface("api")
│   │       │   ├── ApplicationCommandUseCase.java
│   │       │   ├── ApplicationQueryUseCase.java
│   │       │   ├── ApprovalCommandUseCase.java
│   │       │   ├── ApprovalQueryUseCase.java
│   │       │   ├── DashboardQueryUseCase.java
│   │       │   ├── ProxyApprovalCommandUseCase.java
│   │       │   ├── ProxyApprovalQueryUseCase.java
│   │       │   └── dto/                     # サブパッケージごとに @NamedInterface("api")
│   │       │       ├── applications/        # 申請本体 DTO（5 クラス）
│   │       │       ├── approvals/           # 承認 DTO（8 クラス）
│   │       │       ├── proxy/               # 代理承認 DTO（2 クラス）
│   │       │       ├── dashboard/           # ダッシュボード DTO（1 クラス）
│   │       │       ├── forms/               # フォーム表示 DTO（4 クラス）
│   │       │       └── shared/              # 共有/参照 DTO（3 クラス）
│   │       └── out/
│   │           ├── ApplicationRepository.java
│   │           ├── ApprovalRouteRepository.java
│   │           ├── ApprovalActionRepository.java
│   │           ├── ProxyApprovalRepository.java
│   │           ├── ApplicantReferenceRepository.java
│   │           ├── ApplicationTypeReferenceRepository.java
│   │           ├── FormFieldReferenceRepository.java
│   │           └── RouteTemplateReferenceRepository.java
│   │
│   └── adapter/
│       ├── in/web/
│       │   ├── controller/                  # Controller（4 クラス）
│       │   ├── command/                     # 入力 Command DTO（8 クラス）
│       │   └── support/                     # 画面ヘルパー（FormValueExtractor, ApplicationStatusQueryParser）
│       └── out/persistence/
│           ├── MyBatis*Repository.java       # Repository 実装（8 クラス）
│           ├── *Mapper.java                  # MyBatis @Mapper
│           └── *Row.java                     # DB 行マッピング用 Record
```

`master` モジュールも同様に `port/in/dto/` を機能単位（`applicationtype/`・`formfield/`・`routetemplate/`・`shared/`）でサブ分割する。`organization`・`user`・`notification` モジュールは DTO 数が少ないため `port/in/dto/` 配下はフラット配置を維持する。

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
│   │       │   └── dto/                     # @NamedInterface("api")
│   │       │       ├── UserDto.java
│   │       │       └── UserListItem.java
│   │       └── out/
│   │           └── UserRepository.java
│   └── adapter/
│       ├── in/web/
│       │   ├── controller/
│       │   │   ├── UserController.java
│       │   │   └── UserApiController.java
│       │   ├── command/
│       │   │   ├── CreateUserCommand.java
│       │   │   └── UpdateUserCommand.java
│       │   └── support/
│       │       └── UserResponse.java
│       └── out/persistence/
│           ├── MyBatisUserRepository.java
│           └── UserMapper.java
```

### auth（Template C — 認証 / パスワードレス）

マジックリンクによるパスワードレス認証を提供する Flat モジュール。

```
├── auth/
│   ├── package-info.java
│   ├── api/                               # @NamedInterface("api") — 他モジュールの公開面
│   │   ├── package-info.java
│   │   └── AuthenticatedUserHolder.java
│   ├── SecurityConfig.java
│   ├── AuthConfig.java
│   ├── ActiveUserCheckFilter.java
│   ├── AuthUser.java
│   ├── AuthUserDetails.java
│   ├── AuthUserMapper.java
│   ├── LoginController.java
│   ├── MagicLinkService.java
│   ├── MagicLinkToken.java
│   ├── MagicLinkTokenMapper.java
│   ├── MagicLinkProperties.java
│   ├── MagicLinkRequestCommand.java
│   ├── InvalidTokenException.java
│   ├── EmailSender.java
│   ├── LogEmailSender.java
│   ├── SesEmailSender.java
│   ├── DevLoginController.java
│   └── DevDataInitializer.java
```

### web（Template C — Web 横断的関心事）

```
├── web/
│   ├── package-info.java                   # @NullMarked @ApplicationModule
│   └── ActiveMenuAdvice.java               # 全Controller共通のactiveMenu自動設定（@ControllerAdvice）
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
│   ├── V12__create_proxy_approvals.sql
│   ├── V13__create_magic_link_tokens.sql        # auth: マジックリンク認証
│   ├── V14__make_password_hash_nullable.sql     # auth: パスワード欄の廃止準備
│   ├── V15__create_event_publication.sql        # Spring Modulith JDBC 永続イベント
│   ├── V16__create_notifications.sql            # notification: アプリ内通知
│   └── V17__upgrade_event_publication_to_v2_schema.sql  # Modulith V2 スキーマへの冪等な不足カラム追加
└── mapper/
    ├── DepartmentMapper.xml
    ├── PositionMapper.xml
    ├── PositionReferenceMapper.xml
    ├── UserMapper.xml
    ├── UserReferenceMapper.xml
    ├── AuthUserMapper.xml
    ├── MagicLinkTokenMapper.xml
    ├── ApplicationTypeMapper.xml
    ├── FormFieldDefinitionMapper.xml
    ├── RouteTemplateMapper.xml
    ├── application/                     # application モジュールのサブディレクトリ
    │   ├── ApplicationMapper.xml
    │   ├── ApplicantRefMapper.xml
    │   ├── ApplicationTypeRefMapper.xml
    │   ├── ApprovalActionMapper.xml
    │   ├── ApprovalRouteMapper.xml
    │   ├── FormFieldRefMapper.xml
    │   ├── NotificationCountMapper.xml
    │   ├── ProxyApprovalMapper.xml
    │   └── RouteTemplateRefMapper.xml
    └── notification/                    # notification モジュールのサブディレクトリ
        ├── NotificationMapper.xml
        └── NotificationUserRefMapper.xml
```

---

## テスト構成

```
app/src/test/java/app/ninjin/springboottemplate/
├── ArchitectureTest.java          # ArchUnit: Hexagonal 依存方向の検証
├── ModuleStructureTest.java       # Spring Modulith: モジュール境界の検証
├── organization/
├── user/
├── master/
├── application/
├── notification/
└── auth/
```

---

## 命名規則

| 種類 | 接尾辞 / パターン | 配置先 | 例 |
|---|---|---|---|
| ドメインレコード | なし | `domain/` | `User`, `Department` |
| ドメイン例外 | `Exception` | `domain/` | `UserNotFoundException` |
| 入力ポート | `UseCase` | `application/port/in/` | `UserUseCase` |
| 出力ポート | `Repository` | `application/port/out/` | `UserRepository` |
| アプリケーションサービス | `ApplicationService` | `application/` | `UserApplicationService` |
| コントローラ | `Controller` | `adapter/in/web/controller/` | `UserController` |
| コマンド DTO | `Command` | `adapter/in/web/command/` | `CreateUserCommand` |
| レスポンス DTO | `Response` | `adapter/in/web/support/` | `UserResponse` |
| 表示用 DTO | `View` | `adapter/in/web/support/` | `DepartmentView` |
| 永続化アダプタ | `MyBatis*Repository` | `adapter/out/persistence/` | `MyBatisUserRepository` |
| マッパー | `Mapper` | `adapter/out/persistence/` | `UserMapper` |
| DB 行マッピング | `Row` | `adapter/out/persistence/` | `ApplicationRow` |
| 参照ポート（他モジュール DB） | `*ReferenceRepository` | `application/port/out/` | `ApplicantReferenceRepository` |
| ドメインイベント | `Event` | `application/event/` | `ApprovalRequestedEvent` |
| イベントリスナー | `Listener` | `adapter/in/events/` | `ApprovalRequestedListener` |

---

## モジュール公開境界（Named Interface）

Spring Modulith の `@NamedInterface` により、各モジュールの公開 API を `application/port/in/` パッケージに限定している。`@NamedInterface` が宣言されたモジュールでは、宣言されていないサブパッケージは内部実装として外部からアクセスできなくなる。

### 公開面の定義

各モジュールは UseCase インターフェースを `application/port/in/`、公開 DTO を `application/port/in/dto/` に配置する（両方に `@NamedInterface("api")` を付与して「api」名義に含める）。他モジュールは `port/in` と `port/in/dto` のみ参照でき、`port/out` や `domain` の型は境界を越えない。

| モジュール | Named Interface | パッケージ | 公開する型 |
|---|---|---|---|
| `auth` | `api` | `auth/api/` | `AuthenticatedUserHolder` |
| `organization` | `api` | `application/port/in/` + `application/port/in/dto/` | `DepartmentUseCase`, `PositionUseCase`, `DepartmentDto`, `PositionDto`, `DepartmentTreeNode` |
| `user` | `api` | `application/port/in/` + `application/port/in/dto/` | `UserUseCase`, `UserDto`, `UserListItem` |
| `master` | `api` | `application/port/in/` + `application/port/in/dto/` | `ApplicationTypeUseCase`, `FormFieldDefinitionUseCase`, `RouteTemplateUseCase`, `*Dto` 群（`ApplicationTypeDto`, `FormFieldDefinitionDto`, `RouteTemplateDto`, `RouteTemplateStepDto` 等 + enum DTO） |
| `application` | `api` | `application/port/in/` + `application/port/in/dto/` | `ApplicationCommandUseCase`, `ApplicationQueryUseCase`, `ApprovalCommandUseCase`, `ApprovalQueryUseCase`, `DashboardQueryUseCase`, `ProxyApprovalCommandUseCase`, `ProxyApprovalQueryUseCase` + `*Dto` 群 |
| `application` | `events` | `application/event/` | ワークフローイベント（`ApprovalRequestedEvent` 等） |
| `notification` | `api` | `application/port/in/` + `application/port/in/dto/` | `NotificationCommandUseCase`, `NotificationQueryUseCase`, `NotificationSummary`, `NotificationPage`, `NotificationTypeDto` |

新しいモジュール間参照を追加する際は、参照先パッケージに `@NamedInterface` を付けてから依存を宣言する。

### allowedDependencies

`@ApplicationModule(allowedDependencies = {...})` で許可する依存先を明示し、意図しないモジュール間依存を `ModuleStructureTest` で検出する。

| モジュール | 宣言 | 意味 |
|---|---|---|
| `organization` | `allowedDependencies = {}` | 他モジュールへの Java 依存を一切持たない（基盤モジュール） |
| `auth` | `allowedDependencies = {}` | 他モジュールへの Java 依存を一切持たない（横断的関心事） |
| `master` | `allowedDependencies = {}` | Java 型の依存は持たず、`user` / `organization` のテーブルを Reference Repository で SQL 直接参照 |
| `user` | `allowedDependencies = {"organization :: api"}` | `organization` の公開 API のみ参照 |
| `application` | `allowedDependencies = {"auth :: api"}` | `auth` の公開 API のみ Java 依存。`user` / `master` / `organization` のデータは Reference Repository で参照 |
| `notification` | `allowedDependencies = {"auth :: api", "application :: events"}` | `auth` の公開 API とワークフローイベントのみ参照 |
| `web` | `allowedDependencies = {}` | 他モジュールへの Java 依存を一切持たない（横断的 Web 関心事、`@ControllerAdvice` 等） |

`allowedDependencies` を宣言しない場合 Modulith は全依存を許可する（センチネル値）。基盤・横断モジュールでは `{}` を明示して「依存ゼロ」を意図として固定する。

### UseCase の戻り値と DTO

UseCase インターフェースの戻り値・引数にはドメインオブジェクト（`domain.*`）や被駆動ポートの型（`port.out.*`）を使わず、`port/in/dto/` に定義した DTO レコードを使用する。これにより、ドメインモデルやインフラ都合のスキーマがモジュール境界を越えて伝播しない。

```java
// NG: ドメイン型を外部に漏洩
List<Department> findAll();

// OK: DTO で公開
List<DepartmentDto> findAll();
```

**enum の扱い**：ドメイン層の enum（例：`ApplicationStatus`, `ApprovalActionType`, `NotificationType`）は `port/in/dto/` に同名・同値の DTO enum（`ApplicationStatusDto` 等）を作成し、Service 層で `Enum.valueOf(name())` により 1:1 変換する。Thymeleaf SpEL が `T(...).DRAFT` 等で文字列比較できるよう、定数名は維持する。

**検証**：ArchUnit ルール `port_in_should_not_depend_on_domain_types` と `port_in_should_not_depend_on_port_out_types` が、`port/in/` 配下から `..domain..` または `..application.port.out..` への依存を検出する。さらにモジュールごとに `*_internals_should_not_be_accessed_from_other_modules` ルールが、`domain` / `adapter` / `application`（`port.in`・`event` 以外）への他モジュールからの直接参照を禁止する。

### ArchUnit と Modulith の役割分担

`ModuleStructureTest`（`ApplicationModules.verify()`）と `ArchitectureTest`（ArchUnit）は目的が異なる。

| 観点 | Modulith `verify()` | ArchUnit |
|---|---|---|
| モジュール境界（`allowedDependencies` / `@NamedInterface`） | **唯一の真実**として検証 | エラーメッセージ明確化のため一部重複して検証 |
| 循環依存 | 検知 | — |
| モジュール内レイヤー方向（domain / application / adapter） | — | 検証 |
| port.in の公開 API 純度 | — | 検証 |
| Spring stereotype の配置 | — | 検証 |
| `SecurityContextHolder` の使用制限 | — | 検証 |

`ArchitectureTest.java` の 21 ルールは 7 セクションに整理されている：

1. **Domain 純度**：`domain` は Spring / MyBatis / Web / adapter / application に依存しない
2. **Application 層境界**：`application` 層は adapter / Web / Servlet に依存しない
3. **Adapter 境界**：`adapter.in ↔ adapter.out` 相互禁止、`adapter.in → port.out` 禁止、`adapter.out → Web/Servlet` 禁止
4. **port.in 公開 API 純度**：`port.in` は `domain` と `port.out` に依存しない
5. **Spring stereotype 配置**：`@Controller` / `@Service` / `@Repository` / `@Mapper` は正しい層に配置（Flat モジュール `auth` は例外）
6. **Security アクセス制限**：`SecurityContextHolder` は `auth` モジュール外から参照禁止
7. **モジュール内部隠蔽**：各モジュールの `domain` / `adapter` / 非公開 `application` は他モジュールから直接参照禁止

`adapter.in` レイヤーは port.in（UseCase）のみを呼び出し、`port.out`（Repository インターフェース）にも `adapter.out`（MyBatis 実装）にも一切触れない。この制約は ArchUnit ルール `adapter_in_must_not_depend_on_port_out` / `adapter_in_must_not_depend_on_adapter_out` で機械的に保証される。`adapter.in.events`（notification のイベントリスナー）は `adapter.in` のサブパッケージなのでこれらのルールで自動的にカバーされる。`adapter.out` も `adapter.in` や Web/Servlet 層に依存できない（`adapter_out_must_not_depend_on_adapter_in` / `adapter_out_must_not_depend_on_web_layer`）。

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
         └─────┬─────┘
               │ events
               ↓
       ┌──────────────┐
       │ notification │  通知
       └──────────────┘
```

- **auth**: 他モジュールに依存しない。`auth.api.AuthenticatedUserHolder` を各モジュールの Controller が参照
- **organization**: 他モジュールに依存しない。`@NamedInterface("api")` で UseCase を公開
- **user**: `organization :: api` に依存
- **master**: Reference Repository パターンで `user`・`organization` のテーブルを参照
- **application**: `auth :: api` に依存。`master`・`user`・`organization` のデータを Reference Repository 経由で参照。`@NamedInterface("events")` でワークフローイベントを公開
- **notification**: `auth :: api` と `application :: events` に依存。ワークフローイベントを受信して通知を生成。ユーザー情報は Reference Repository パターンで参照

---

## イベント駆動アダプター（`adapter/in/events/`）

HTTP コントローラー（`adapter/in/web/`）と対称的に、ドメインイベントのリスナーは `adapter/in/events/` に配置する。リスナーは inbound adapter として、外部モジュールのドメインイベントを受信し、自モジュールの UseCase 呼び出しに変換する。

- リスナークラスには `@ApplicationModuleListener` を使う（Spring Modulith の非同期・新規トランザクション実行）
- 1 リスナー = 1 イベント型（薄く保つ）
- ビジネスロジックはリスナーに書かない（UseCase に委譲する）

ドメインイベントの型定義は発行元モジュールの `application/event/` に `@NamedInterface("events")` 付きで配置する。

---

## Spring Modulith JDBC 永続イベント

`spring-modulith-starter-jdbc` を有効化し、`@ApplicationModuleListener` が受信したイベントを `event_publication` テーブルに永続化する。リスナー側でトランザクションが失敗・未完了でも再実行できる。

### 採用方針

- **発行元モジュール**：`application`（`application/event/` 配下の 6 イベント型）
- **リスナー側モジュール**：`notification`（全 6 リスナーが `@ApplicationModuleListener`）
- **ユースケース**：ワークフロー状態遷移（承認依頼・承認完了・却下・差戻し・回覧・代理承認）に対応する通知生成

### スキーマ管理

- `event_publication` テーブルは **Flyway V15** が管理する（V17 で V2 スキーマ 9 カラムへの冪等アップグレードを提供）
- Spring Modulith 自前のスキーマ初期化は `application.yaml` で明示的に無効化している：
  ```yaml
  spring:
    modulith:
      events:
        jdbc:
          schema-initialization:
            enabled: false
  ```
- これにより Modulith と Flyway の二重管理を防ぎ、起動時の `EVENT_PUBLICATION` 関連警告を出さない

### 新規イベント追加の流れ

1. 発行元モジュールの `application/event/` に `record` を追加（`@NamedInterface("events")` 配下）
2. 発行元モジュールの Service から `ApplicationEventPublisher#publishEvent` で発行する
3. 受信側モジュールの `adapter/in/events/` に `@ApplicationModuleListener` 実装を追加
4. 受信側モジュールの `package-info.java` の `allowedDependencies` に `"<発行元> :: events"` を追加
   （依存宣言は常に受信側モジュール側で行う。発行元は宣言を必要としない）

---

## 通知（notification）モジュール

`application` モジュールが発行するワークフローイベントを `@ApplicationModuleListener` で受信し、アプリ内通知を生成する。

```
notification/
  domain/                          Notification, NotificationType, 例外
  application/
    port/in/                       NotificationCommandUseCase, NotificationQueryUseCase
    port/out/                      NotificationRepository, NotificationUserReferenceRepository
    NotificationCommandService.java
    NotificationQueryService.java
  adapter/
    in/
      web/                         NotificationApiController（REST API）
      events/                      ワークフローイベントリスナー（6リスナー）
    out/
      persistence/                 MyBatisNotificationRepository, NotificationMapper
```

### 依存関係

- `allowedDependencies = {"auth :: api", "application :: events"}`
- `application` モジュールのイベントのみ参照（`application :: api` や内部型には依存しない）
- ユーザー情報は Reference Repository パターンで `users` テーブルを直接参照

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
