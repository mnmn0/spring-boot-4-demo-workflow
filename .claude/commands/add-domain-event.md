---
description: Spring Modulith のドメインイベント（record）と、受信側の @ApplicationModuleListener を追加する。モジュール間の連携をイベントで行うときに使う。
argument-hint: "<発行元モジュール名> <イベント名>"
---

# Add Domain Event

発行元モジュールにドメインイベントの record を追加し、受信側モジュールにリスナーの雛形を追加する。

例: `/add-domain-event application ApplicationWithdrawnEvent`

既存の実装（`application` モジュールが発行し、`notification` モジュールが受信する 6 イベント）と同じ形に揃える。迷ったら `application/application/event/` と `notification/adapter/in/events/` を読んで合わせる。設計上の決まりは `.claude/rules/domain-event.md` と `docs/docs/architecture/package-structure.md` にある。

## 引数

`$ARGUMENTS` を次のように解釈する。

- 第 1 引数: 発行元モジュール名（全小文字、例: `application`）
- 第 2 引数: イベント名（パスカルケース、例: `ApplicationWithdrawnEvent`）。接尾辞 `Event` がなければ付ける

引数が足りない場合はユーザーに確認する。

## 手順

### 1. イベント record を追加する

`app/src/main/java/app/ninjin/springboottemplate/{module}/application/event/{EventName}.java`:

```java
package app.ninjin.springboottemplate.{module}.application.event;

/**
 * TODO: いつ発行されるイベントかを 1 文で書く。
 *
 * @param applicationId TODO: フィールドの説明
 */
public record {EventName}(Long applicationId) {}
```

- フィールドは、受信側が処理に必要とする値に絞る。Aggregate 本体は含めない
- 通知先のユーザー ID は発行元で解決して payload に入れる（1 人なら `Long recipientUserId`、複数なら `Set<Long> recipientUserIds`）
- `Set` などのコレクションを持つ場合は、コンパクトコンストラクタで `Set.copyOf(...)` して不変にする

`application/event/package-info.java` がまだない場合は作る。`@NamedInterface("events")` が、このパッケージを他モジュールへ公開する宣言になる。

```java
@NullMarked
@NamedInterface("events")
package app.ninjin.springboottemplate.{module}.application.event;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.NamedInterface;
```

### 2. 発行元の Service から発行する

発行元の Service に Spring の `ApplicationEventPublisher` を注入し、ユースケースの状態更新が終わった位置で発行する。このリポジトリは発行用のポートやアダプターを挟まない。

```java
private final ApplicationEventPublisher eventPublisher;

eventPublisher.publishEvent(new {EventName}(/* フィールド */));
```

既存のユースケースに発行処理を足す場合は、どのメソッドのどの位置で発行するかをユーザーに提案し、合意してから編集する。発行タイミングは業務上の判断を含むため。

### 3. 受信側のリスナーを追加する

どのモジュールが受信するかが引数や会話から分からない場合は、ユーザーに確認する。

`app/src/main/java/app/ninjin/springboottemplate/{receiverModule}/adapter/in/events/{EventNameからEventを除いた名前}Listener.java`:

```java
package app.ninjin.springboottemplate.{receiverModule}.adapter.in.events;

import app.ninjin.springboottemplate.{module}.application.event.{EventName};
import lombok.RequiredArgsConstructor;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

/** TODO: 何のイベントを受信して何をするリスナーかを 1 文で書く。 */
@Component
@RequiredArgsConstructor
class {Name}Listener {

  // TODO: 呼び出す UseCase を private final フィールドで追加する

  @ApplicationModuleListener
  void on({EventName} event) {
    // TODO: UseCase を呼び出す。ビジネスロジックはここに書かない
  }
}
```

- 1 リスナー = 1 イベント型にする
- `@ApplicationModuleListener` は、発行元のトランザクションとは別の新規トランザクションで非同期に実行される
- `adapter/in/events/package-info.java` がなければ `@NullMarked` 付きで作る

受信側モジュールの `package-info.java` の `allowedDependencies` に `"{module} :: events"` がなければ追加する。依存の宣言は受信側だけに書く。

```java
@ApplicationModule(allowedDependencies = {"auth :: api", "{module} :: events"})
```

### 4. テストを追加する

`.claude/rules/development-flow.md` の TDD に従い、発行・受信のコードより先にテストを書く。

- 発行側: Service の単体テストで `ApplicationEventPublisher` をモックし、期待する内容のイベントが `publishEvent` されることを検証する（モックの用意は `ApprovalCommandServiceTest` と同じ形にする）。`@ApplicationModuleTest` の `PublishedEvents` で検証してもよい
- 受信側: リスナーの単体テストで、イベントを渡したときに UseCase が期待する引数で呼ばれることを検証する

### 5. 検証する

```sh
cd app && ./gradlew test \
  --tests "app.ninjin.springboottemplate.ModuleStructureTest" \
  --tests "app.ninjin.springboottemplate.ArchitectureTest"
```

`event_publication` テーブルは Flyway（V15・V17）が管理しており、イベント型を追加してもマイグレーションは要らない。`spring.modulith.events.jdbc.schema-initialization.enabled` は `false` のままにする。

## 完了時の報告

- 追加・変更したファイルの一覧
- 発行位置など、ユーザーの判断を待っている点があればその内容
- `docs/docs/architecture/package-structure.md` のイベント一覧・依存関係の記述を更新したかどうか
