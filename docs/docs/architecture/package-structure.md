---
sidebar_position: 2
---

# パッケージ構成

## Spring Modulith モジュール構成

Spring Modulith により、機能ごとにモジュール（トップレベルパッケージ）を分割する。
モジュール間の依存はドメインイベントを介して疎結合に保つ。

```
app/src/main/java/app/ninjin/springboottemplate/
├── package-info.java                  # @NullMarked 宣言
├── SpringBootTemplateApplication.java
├── SecurityConfig.java
│
├── organization/    # 組織管理モジュール (#5)
│   ├── package-info.java
│   ├── Department.java           # Record
│   ├── DepartmentMapper.java     # MyBatis Mapper
│   ├── DepartmentService.java
│   ├── DepartmentController.java
│   ├── Position.java
│   ├── PositionMapper.java
│   ├── PositionService.java
│   └── PositionController.java
│
├── user/            # ユーザー管理モジュール (#4, #6, #43)
│   ├── package-info.java
│   ├── domain/
│   │   ├── User.java
│   │   ├── UserNotFoundException.java
│   │   └── EmailAlreadyExistsException.java
│   ├── application/
│   │   ├── UserApplicationService.java
│   │   └── port/
│   │       ├── in/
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
│
├── master/          # ワークフロー定義モジュール (#7, #8, #9)
│   ├── package-info.java
│   ├── ApplicationType.java
│   ├── ApplicationTypeMapper.java
│   ├── ApplicationTypeService.java
│   ├── ApplicationTypeController.java
│   ├── FormFieldDefinition.java
│   ├── FormFieldDefinitionMapper.java
│   ├── FormFieldDefinitionService.java
│   ├── FormFieldDefinitionController.java
│   ├── RouteTemplate.java
│   ├── RouteTemplateStep.java
│   ├── RouteTemplateMapper.java
│   ├── RouteTemplateService.java
│   └── RouteTemplateController.java
│
├── application/     # ワークフロー実行モジュール (#10, #11, #12, #13)
│   ├── package-info.java
│   ├── domain/
│   │   ├── Application.java
│   │   ├── ApplicationFormValue.java
│   │   ├── ApprovalRoute.java
│   │   ├── ApprovalStep.java
│   │   └── ...（ドメイン例外含む）
│   ├── application/
│   │   ├── ApplicationCommandService.java  # 更新系ユースケース
│   │   ├── ApplicationQueryService.java    # 参照系ユースケース
│   │   ├── ApprovalService.java
│   │   ├── ProxyApprovalService.java
│   │   ├── RouteResolutionService.java
│   │   ├── port/in/
│   │   │   ├── ApplicationCommandUseCase.java
│   │   │   ├── ApplicationQueryUseCase.java
│   │   │   ├── ApprovalUseCase.java
│   │   │   ├── ProxyApprovalUseCase.java
│   │   │   └── FormValueDisplay.java
│   │   └── port/out/
│   │       ├── ApplicationRepository.java
│   │       ├── ApprovalRouteRepository.java
│   │       └── ...（参照リポジトリ含む）
│   ├── adapter/in/web/
│   │   ├── ApplicationController.java
│   │   ├── ApprovalController.java
│   │   └── ProxyApprovalController.java
│   └── adapter/out/persistence/
│       └── ...（MyBatis 実装）
│
└── notification/    # 通知モジュール (#14)
    ├── package-info.java
    ├── Notification.java
    ├── NotificationMapper.java
    ├── NotificationService.java
    └── NotificationController.java

app/src/main/resources/
├── application.yaml
├── db/migration/
│   ├── V1__create_organization_tables.sql
│   ├── V2__create_users.sql
│   ├── V3__create_application_types.sql
│   ├── V4__create_form_field_definitions.sql
│   ├── V5__create_route_templates.sql
│   ├── V6__create_applications.sql
│   ├── V7__create_approval_actions.sql
│   ├── V8__create_proxy_approvals.sql
│   └── V9__create_notifications.sql
└── mapper/
    ├── DepartmentMapper.xml
    ├── PositionMapper.xml
    ├── UserMapper.xml
    ├── ApplicationTypeMapper.xml
    ├── FormFieldDefinitionMapper.xml
    ├── RouteTemplateMapper.xml
    ├── ApplicationMapper.xml
    ├── ApprovalMapper.xml
    ├── ProxyApprovalMapper.xml
    └── NotificationMapper.xml

app/src/test/java/app/ninjin/springboottemplate/
├── ArchitectureTest.java          # ArchUnit によるアーキテクチャテスト
├── organization/
├── user/
├── master/
├── application/
└── notification/
```

## 命名規則

| 種類 | 接尾辞 / パターン | 配置先 | 例 |
|---|---|---|---|
| ドメインレコード | なし | `domain/` | `User`, `Department` |
| ドメイン例外 | `Exception` | `domain/` | `UserNotFoundException` |
| 入力ポート | `UseCase` | `application/port/in/` | `UserUseCase` |
| 出力ポート | `Repository` | `application/port/out/` | `UserRepository` |
| アプリケーションサービス | `ApplicationService` | `application/` | `UserApplicationService` |
| コントローラ | `Controller` | `adapter/in/web/` | `UserController` |
| コマンド DTO | `Command` | `adapter/in/web/` | `CreateUserCommand` |
| レスポンス DTO | `Response` | `adapter/in/web/` | `UserResponse` |
| 永続化アダプタ | `MyBatis*Repository` | `adapter/out/persistence/` | `MyBatisUserRepository` |
| マッパー | `Mapper` | `adapter/out/persistence/` | `UserMapper` |
| ドメインイベント | `Event` | `domain/` | `ApplicationSubmittedEvent` |

## パッケージへの @NullMarked 追加

新しいパッケージを追加するときは必ず `package-info.java` を作成する。

```java
@NullMarked
package app.ninjin.springboottemplate.your.module;

import org.jspecify.annotations.NullMarked;
```

## モジュール間の依存ルール

```
organization ← user ← application → notification
                ↑           ↑
              master ───────┘
```

- **organization**: 他モジュールに依存しない（基盤）
- **user**: organization に依存（部署・役職の参照）
- **master**: organization, user に依存（ルートテンプレートでユーザー・役職を参照）
- **application**: user, master に依存（申請の作成・承認ルート生成）
- **notification**: user に依存（通知先ユーザー）。application からはドメインイベント経由で通知を生成

モジュール間の直接依存を最小限にし、特に **application → notification** はドメインイベント（`@ApplicationModuleListener`）で疎結合にする。

## モジュール公開境界（Named Interface）

Spring Modulith の `@NamedInterface` により、各モジュールの公開 API を `application/port/in/` パッケージに限定している。`@NamedInterface` が宣言されたモジュールでは、宣言されていないサブパッケージは内部実装として外部からアクセスできなくなる。

### 公開面の定義

| モジュール | Named Interface | パッケージ | 公開する型 |
|---|---|---|---|
| `organization` | `api` | `application/port/in/` | `DepartmentUseCase`, `PositionUseCase`, `DepartmentDto`, `PositionDto`, `DepartmentTreeNode` |
| `organization` | `events` | `application/event/` | （ドメインイベント用、将来利用） |
| `application` | `api` | `application/port/in/` | `ApplicationCommandUseCase`, `ApplicationQueryUseCase`, `ApprovalUseCase`, `ProxyApprovalUseCase` 等 |
| `master` | `api` | `application/port/in/` | `ApplicationTypeUseCase`, `FormFieldDefinitionUseCase`, `RouteTemplateUseCase` |
| `auth` | （デフォルト） | ルートパッケージ | `AuthenticatedUserHolder` 等（フラット構造） |
| `user` | `api` | `application/port/in/` | `UserUseCase`, `UserListItem` |

### allowedDependencies

`@ApplicationModule(allowedDependencies = {...})` で許可する依存先を明示し、意図しないモジュール間依存をテストで検出する。

| モジュール | 許可する依存 |
|---|---|
| `organization` | なし（基盤モジュール） |
| `auth` | なし |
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
