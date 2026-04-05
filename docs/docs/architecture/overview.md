---
sidebar_position: 1
---

# アーキテクチャ概要

## システム構成

```mermaid
graph TD
    Browser[ブラウザ]
    App["Spring Boot アプリ (Tomcat)"]
    Security[Spring Security]
    MVC[Spring MVC / Controller]
    Thymeleaf[Thymeleaf]
    Modulith[Spring Modulith\nモジュール境界]
    Domain[ドメインロジック]
    MyBatis[MyBatis / Mapper]
    Flyway[Flyway]
    DB[(PostgreSQL)]

    Browser -->|HTTP| App
    App --> Security
    Security --> MVC
    MVC --> Thymeleaf
    MVC --> Modulith
    Modulith --> Domain
    Domain --> MyBatis
    MyBatis --> DB
    Flyway -->|マイグレーション| DB
```

## 技術スタック

| 項目 | 技術 | バージョン |
|---|---|---|
| 言語 | Java | 25 |
| フレームワーク | Spring Boot | 4.0.5 |
| モジュール管理 | Spring Modulith | Spring Boot管理 |
| ビルドツール | Gradle | 9.4 |
| データベース | PostgreSQL | latest |
| O/Rマッパー | MyBatis | 4.0.1 |
| マイグレーション | Flyway | Spring Boot管理 |
| 認証 | Spring Security | Spring Boot管理 |
| テンプレートエンジン | Thymeleaf | Spring Boot管理 |
| 観測性 | Micrometer (OTLP / Prometheus) | Spring Boot管理 |

## モジュール構成

アプリケーション全体を Spring Modulith で 6 つのモジュールに分割する。各モジュールの公開面は以下のみに限定される：

- `application/port/in/` — UseCase インターフェース（`@NamedInterface("api")`）
- `application/port/in/dto/` — 公開 DTO（`@NamedInterface("api")`）
- `application/event/` — ドメインイベント（`@NamedInterface("events")`、発行元のみ）
- `auth/api/` — 認証 API（`@NamedInterface("api")`、auth モジュールのみ）

モジュール間の依存は上記の公開面を経由するか、Reference Repository（SQL 直接参照）を使う。UseCase の戻り値・引数にドメイン型（`domain.*`）や出力ポート型（`port.out.*`）は現れない。

```mermaid
graph LR
    auth[auth\n認証]
    org[organization\n組織管理]
    user[user\nユーザー管理]
    master[master\nワークフロー定義]
    app[application\nワークフロー実行]
    notif[notification\n通知]

    user -->|UseCase| org
    master -->|Reference| org
    master -->|Reference| user
    app -->|Reference| org
    app -->|Reference| user
    app -->|Reference| master
    notif -->|Events| app
```

## モジュール内部のレイヤー構成

モジュールの複雑度に応じて内部構造が異なる（[パッケージ構成](./package-structure)参照）。

主要モジュール（`organization`・`user`・`master`・`application`・`notification`）は **Hexagonal Architecture（Template A）** を採用している。

```mermaid
flowchart LR
    subgraph "Template A（Hexagonal）"
        direction LR
        C["adapter/in/web/controller\nController"]
        UC["port/in\nUseCase"]
        S["application\nService"]
        RP["port/out\nRepository"]
        MA["adapter/out/persistence\nMyBatis実装"]
        DB[(PostgreSQL)]

        C -->|呼び出し| UC
        UC -.->|実装| S
        S -->|呼び出し| RP
        RP -.->|実装| MA
        MA --> DB
    end
```

`auth`（Template C）はシンプルな Flat 構成を採用している。

```mermaid
flowchart LR
    subgraph "Template C（Flat）"
        direction LR
        C2[Controller]
        S2[Service]
        M2[Mapper]
        DB2[(PostgreSQL)]

        C2 --> S2 --> M2 --> DB2
    end
```

各レイヤーの責務：

| レイヤー | 責務 | 持ってはいけないもの |
|---|---|---|
| Controller（adapter/in/web/controller） | HTTP 入出力・バリデーション・認証ユーザー解決 | ビジネスロジック |
| イベントリスナー（adapter/in/events） | ドメインイベントの受信・UseCase 呼び出しへの変換 | ビジネスロジック |
| UseCase（port/in） | ビジネス操作のインターフェース定義 | 実装・SQL |
| Service（application） | ビジネスルール・トランザクション管理 | HTTP の知識・SQL |
| ドメインイベント（application/event） | モジュール間イベントの型定義（`@NamedInterface("events")`） | 実装・副作用 |
| Repository（port/out） | 永続化操作のインターフェース定義 | 実装・SQL |
| MyBatis 実装（adapter/out/persistence） | SQL の実行・結果マッピング | ビジネスロジック |
