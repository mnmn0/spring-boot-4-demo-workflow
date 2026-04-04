---
paths:
  - "app/src/main/java/**/application/event/**"
  - "app/src/main/java/**/adapter/out/events/**"
  - "app/src/main/java/**/*Listener.java"
  - "app/src/main/java/**/*EventPublisher.java"
---

# ドメインイベント設計ルール

## イベントの粒度

- 操作ごとに個別のイベント record を定義する（例: `ApplicationSubmitted`, `ApplicationApproved`）
- 汎用イベント 1 つに `type` フィールドを詰める設計にしない
- 既存のサービスメソッド・`ActionType` の粒度に合わせる

## イベント payload の原則

- **通知先ユーザー ID は発行元モジュールで解決して payload に含める**（`Set<Long> recipientUserIds`）
- 受信モジュールが発行元の内部モデルを参照して通知先を解決する設計にしない（Modulith の疎結合原則に反する）
- payload には受信側が処理に必要な情報を過不足なく載せる: `applicationId`, `title`, `actorUserId`, `applicantId`, `proxyOriginalUserId` 等
- Aggregate 本体をイベントに含めない（必要な情報のみ）

## パッケージ構成

- イベント record は `{module}/application/event/` に配置する
- `package-info.java` に `@NamedInterface("events")` を付けて公開面を明示する
- 発行ポートは `{module}/application/port/out/{Module}EventPublisher.java`
- 発行アダプターは `{module}/adapter/out/events/Spring{Module}EventPublisher.java`

## 受信側

- `@ApplicationModuleListener` を使う（新規トランザクションで非同期実行）
- 受信モジュールの `allowedDependencies` に `{module}::events` を追加する
- リスナークラスは `{EventName}Listener` として受信モジュール内の適切なパッケージに配置する

## event_publication テーブル

`@ApplicationModuleListener` を durable に使うには、Spring Modulith の JDBC イベント publication registry が必要。

- **Flyway マイグレーションで `event_publication` テーブルを管理する**（他のテーブルと同じスキーマ管理方針を維持）
- `spring.modulith.events.jdbc.schema-initialization.enabled` による auto-init は使わない（スキーマ権限の二重管理を避ける）

## テスト

- 発行側: `PublishedEvents` を使ってイベントが正しく発行されることを検証する
- 受信側: リスナーの単体テスト（Mockito）で受信時の処理を検証する
- 結合テスト: `@SpringBootTest` でイベント発行→受信の一連の流れを検証する
