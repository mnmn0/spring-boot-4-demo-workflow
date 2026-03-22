---
sidebar_position: 1
---

# 非機能要件

## パフォーマンス要件

| 項目 | 目標値 |
|---|---|
| 画面レスポンスタイム（p95） | 500ms 以内 |
| 同時接続数 | 100 ユーザー |
| DBコネクションプール上限 | 200（HikariCP） |
| Tomcat 最大接続数 | 1000 |

Virtual Thread を有効化し（`spring.threads.virtual.enabled: true`）、I/Oバウンドな処理のスループットを確保する。

## セキュリティ要件

| 項目 | 対策 |
|---|---|
| パスワード | BCrypt でハッシュ化（強度: 10） |
| CSRF | Spring Security の CSRF トークン検証を有効化 |
| XSS | Thymeleaf のデフォルトエスケープで対策 |
| セッション固定攻撃 | ログイン後にセッションIDを再発行（Spring Security デフォルト） |
| HTTPSの強制 | 本番環境では HTTPS のみ許可 |
| スタックトレースの非公開 | エラーレスポンスにスタックトレースを含めない |

## 可用性・運用要件

| 項目 | 要件 |
|---|---|
| ログ形式 | JSON（ECS形式）、ログ収集基盤で集約 |
| ヘルスチェック | `/actuator/health`（Spring Actuator） |
| メトリクス | `/actuator/prometheus`（Micrometer + Prometheus） |
| DBマイグレーション | デプロイ時に Flyway が自動適用 |

## 観測性（Observability）

```mermaid
flowchart LR
    App[Spring Boot]
    Prometheus[(Prometheus)]
    OTLP[OTLP Collector]
    Grafana[Grafana]

    App -->|メトリクス /actuator/prometheus| Prometheus
    App -->|トレース・メトリクス| OTLP
    Prometheus --> Grafana
    OTLP --> Grafana
```
