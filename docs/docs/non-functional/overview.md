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
| 認証 | マジックリンク（パスワードレス）。トークンは SHA-256 ハッシュで保存、使い捨て、15 分で失効 |
| メール列挙防止 | 存在しないメールアドレスでも同一の応答を返す |
| メールスキャナ対策 | `GET /login/verify` ではトークンを消費せず、ユーザー操作後の POST で消費する |
| CSRF | Spring Security の CSRF トークン検証を有効化 |
| XSS | Thymeleaf のデフォルトエスケープで対策 |
| セッション固定攻撃 | ログイン成功後にセッションIDを再発行（`HttpServletRequest#changeSessionId`） |
| アカウント無効化の即時反映 | `ActiveUserCheckFilter` がリクエスト毎に `users.enabled` を確認し即時拒否 |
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
