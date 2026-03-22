# Add Domain Event

引数として `<モジュール名> <イベント名>` を受け取り、Domain Event の record と `@ApplicationModuleListener` の受信 skeleton を生成する。

例: `/add-domain-event user UserRegistered`

## 引数の解釈

- 第1引数: モジュール名（全小文字、例: `user`）
- 第2引数: イベント名（パスカルケース、例: `UserRegistered`）

引数が不足している場合はユーザーに確認する。

## 手順

### 1. イベント record の生成

`app/src/main/java/app/ninjin/springboottemplate/{module}/application/event/{EventName}.java`:

```java
package app.ninjin.springboottemplate.{module}.application.event;

/**
 * {module} モジュールが発行するドメインイベント。
 * TODO: フィールドを追加する（必要な情報のみを含める。Aggregate 本体は含めない）
 */
public record {EventName}(
    // TODO: イベントに必要なフィールドを追加する
    // 例: {Entity}Id {entityVar}Id
) {
}
```

`application/event/package-info.java` が存在しない場合は合わせて生成する:

```java
@NullMarked
@NamedInterface("events")
package app.ninjin.springboottemplate.{module}.application.event;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.NamedInterface;
```

---

### 2. イベント発行ポートの生成（まだ存在しない場合）

`app/src/main/java/app/ninjin/springboottemplate/{module}/application/port/out/{Module}EventPublisher.java`:

```java
package app.ninjin.springboottemplate.{module}.application.port.out;

import app.ninjin.springboottemplate.{module}.application.event.{EventName};

public interface {Module}EventPublisher {
    void publish({EventName} event);
}
```

> すでに `{Module}EventPublisher` が存在する場合は、既存インターフェースに `publish({EventName} event)` メソッドを追加する。

---

### 3. イベント発行アダプターの生成（まだ存在しない場合）

`app/src/main/java/app/ninjin/springboottemplate/{module}/adapter/out/events/Spring{Module}EventPublisher.java`:

```java
package app.ninjin.springboottemplate.{module}.adapter.out.events;

import app.ninjin.springboottemplate.{module}.application.event.{EventName};
import app.ninjin.springboottemplate.{module}.application.port.out.{Module}EventPublisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
class Spring{Module}EventPublisher implements {Module}EventPublisher {

    private final ApplicationEventPublisher publisher;

    Spring{Module}EventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publish({EventName} event) {
        publisher.publishEvent(event);
    }
}
```

`adapter/out/events/package-info.java` が存在しない場合は合わせて生成する:

```java
@NullMarked
package app.ninjin.springboottemplate.{module}.adapter.out.events;

import org.jspecify.annotations.NullMarked;
```

---

### 4. `ApplicationService` へのポート追加提案

`{Module}ApplicationService` にまだ `{Module}EventPublisher` が注入されていない場合、以下の変更を提案する（自動適用はせずユーザーに確認を取る）:

```java
// コンストラクタ引数に追加
{Module}EventPublisher eventPublisher;

// ユースケースの最後でイベント発行
eventPublisher.publish(new {EventName}(/* フィールド */));
```

---

### 5. 受信側 skeleton の生成

ユーザーに「どのモジュールがこのイベントを受信しますか？」と確認する。

受信モジュールが指定された場合、`{receiverModule}/` 内に以下を生成する:

`app/src/main/java/app/ninjin/springboottemplate/{receiverModule}/.../{EventName}Listener.java`:

```java
package app.ninjin.springboottemplate.{receiverModule}.{適切なサブパッケージ};

import app.ninjin.springboottemplate.{module}.application.event.{EventName};
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class {EventName}Listener {

    @ApplicationModuleListener
    void on({EventName} event) {
        // TODO: イベント受信時の処理を実装する
        // このメソッドは {module} モジュールのトランザクションとは独立した
        // 新規トランザクションで非同期実行される
    }
}
```

受信モジュールの `package-info.java` の `allowedDependencies` に `{module}::events` が含まれているか確認し、含まれていなければ追加する。

---

### 6. テストコードの生成

発行側モジュールのテストに `PublishedEvents` アサーションの例を追記することを提案する:

```java
@Test
void someAction_publishes{EventName}(PublishedEvents events) {
    // TODO: アクションを実行

    assertThat(events.ofType({EventName}.class))
        .hasSize(1);
}
```

---

## 完了後にすること

- 生成・変更したファイルの一覧を表示する
- `event_publication` テーブルが Flyway マイグレーションで管理されているか確認し、なければ以下の設定を `application.yaml` に追加するよう提案する:

```yaml
spring:
  modulith:
    events:
      jdbc:
        schema-initialization:
          enabled: true
```
