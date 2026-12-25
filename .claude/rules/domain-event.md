---
paths:
  - "app/src/main/java/**/application/event/**"
  - "app/src/main/java/**/adapter/in/events/**"
  - "app/src/main/java/**/*Listener.java"
---

# ドメインイベント設計ルール

## イベントの粒度

- 操作ごとに個別のイベント record を定義する（例: `ApprovalRequestedEvent`, `ApplicationApprovedEvent`）
- 汎用イベント 1 つに `type` フィールドを詰める設計にしない。受信側が `type` で分岐することになり、イベント型でリスナーを分けられなくなるため
- 既存のサービスメソッド・`ActionType` の粒度に合わせる
- record 名には接尾辞 `Event` を付ける

## イベント payload の原則

- 通知先ユーザー ID は発行元モジュールで解決して payload に含める（1 人なら `Long recipientUserId`、複数なら `Set<Long> recipientUserIds`）
- 受信モジュールが発行元の内部モデルを参照して通知先を解決する設計にしない（Modulith の疎結合原則に反する）
- payload には受信側が処理に必要な情報を過不足なく載せる: `applicationId`, `applicationTitle`, `recipientUserId` 等
- Aggregate 本体をイベントに含めない（必要な情報のみ）

## パッケージ構成と発行

- イベント record は `{module}/application/event/` に配置する
- `package-info.java` に `@NamedInterface("events")` を付けて公開面を明示する
- 発行元モジュールの Service から、Spring の `ApplicationEventPublisher#publishEvent` で発行する。発行用のポートやアダプターは挟まない

## 受信側

- リスナーは受信モジュールの `adapter/in/events/` に `{イベント名から Event を除いた名前}Listener` として配置する（例: `ApprovalRequestedListener`）
- `@ApplicationModuleListener` を使う（新規トランザクションで非同期実行）
- 1 リスナー = 1 イベント型にし、処理は UseCase に委譲する。リスナーにビジネスロジックを書かない
- 受信モジュールの `package-info.java` の `allowedDependencies` に `"{module} :: events"` を追加する。依存の宣言は受信側だけに書く

## event_publication テーブル

`@ApplicationModuleListener` を durable に使うため、Spring Modulith の JDBC イベント publication registry を有効にしている。

- `event_publication` テーブルは Flyway マイグレーション（V15・V17）で管理する（他のテーブルと同じスキーマ管理方針を維持）
- `spring.modulith.events.jdbc.schema-initialization.enabled` は `false` のままにする（Modulith と Flyway によるスキーマの二重管理を避ける）

## テスト

- 発行側: Service の単体テストで `ApplicationEventPublisher` をモックするか、`@ApplicationModuleTest` の `PublishedEvents` を使って、イベントが正しく発行されることを検証する
- 受信側: リスナーの単体テスト（Mockito）で受信時の処理を検証する
- 結合テスト: `@SpringBootTest` でイベント発行→受信の一連の流れを検証する
