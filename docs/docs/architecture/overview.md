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
    Service[Service]
    MyBatis[MyBatis / Mapper]
    Flyway[Flyway]
    DB[(PostgreSQL)]

    Browser -->|HTTP| App
    App --> Security
    Security --> MVC
    MVC --> Thymeleaf
    MVC --> Service
    Service --> MyBatis
    MyBatis --> DB
    Flyway -->|マイグレーション| DB
```

## 技術スタック

| 項目 | 技術 | バージョン |
|---|---|---|
| 言語 | Java | 25 |
| フレームワーク | Spring Boot | 4.0.4 |
| ビルドツール | Gradle | 9.4 |
| データベース | PostgreSQL | latest |
| O/Rマッパー | MyBatis | 4.0.1 |
| マイグレーション | Flyway | Spring Boot管理 |
| 認証 | Spring Security | Spring Boot管理 |
| テンプレートエンジン | Thymeleaf | Spring Boot管理 |
| 観測性 | Micrometer (OTLP / Prometheus) | Spring Boot管理 |

## レイヤー構成

```mermaid
flowchart LR
    C[Controller\nHTTP入出力・バリデーション]
    S[Service\nビジネスロジック]
    M[Mapper\nDB アクセス]
    DB[(PostgreSQL)]

    C --> S --> M --> DB
```

各レイヤーの責務：

| レイヤー | 責務 | 持ってはいけないもの |
|---|---|---|
| Controller | HTTPリクエスト/レスポンス・バリデーション | ビジネスロジック |
| Service | ビジネスルール・トランザクション管理 | HTTPの知識・SQL |
| Mapper | SQLの実行・結果マッピング | ビジネスロジック |
