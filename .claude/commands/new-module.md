---
description: 新しい Spring Modulith モジュール（Hexagonal 構成）のパッケージと雛形クラスを生成する。新しい Bounded Context を追加するときに使う。
argument-hint: "<BoundedContext名（パスカルケース。例 UserProfile）>"
---

# New Module Scaffold

`$ARGUMENTS` で受け取った Bounded Context 名から、既存の Hexagonal モジュール（`organization`・`user`・`master`・`application`・`notification`）と同じ構成のモジュール雛形を生成する。

雛形は出発点であり、形に迷ったら `master` モジュールを読んで合わせる。構成の決まりは `app/CLAUDE.md` と `docs/docs/architecture/package-structure.md` にある。

## 名前の決め方

- `{Entity}` = 引数そのまま（例: `UserProfile`）。クラス名の接頭辞に使う
- `{module}` = 引数を全小文字にしたもの（例: `userprofile`）。Java のパッケージ規約に合わせ、アンダースコアやキャメルケースは使わない
- `{entityVar}` = 引数の先頭を小文字にしたもの（例: `userProfile`）
- `{path}` = 引数をケバブケースの複数形にしたもの（例: `user-profiles`）。URL に使う。既存の `/application-types` と同じ形

引数がない場合はユーザーに確認する。

- ベースパッケージ: `app.ninjin.springboottemplate`
- ベースディレクトリ: `app/src/main/java/app/ninjin/springboottemplate/`

各パッケージに `package-info.java` を置き `@NullMarked` を付ける。`@NullMarked` はサブパッケージに引き継がれないため、パッケージごとに必要になる。クラスには Javadoc を 1 文付ける（`.claude/rules/java.md`）。

---

## 生成ファイル

### `{module}/package-info.java`

```java
@NullMarked
@ApplicationModule(allowedDependencies = {})
package app.ninjin.springboottemplate.{module};

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;
```

他モジュールに依存する場合だけ、`"auth :: api"` のように `<モジュール> :: <NamedInterface>` の形で `allowedDependencies` に足す。

---

### `{module}/domain/package-info.java`

```java
@NullMarked
package app.ninjin.springboottemplate.{module}.domain;

import org.jspecify.annotations.NullMarked;
```

### `{module}/domain/{Entity}.java`

ドメインモデルは record で定義する。Spring / MyBatis / Web には依存させない。

```java
package app.ninjin.springboottemplate.{module}.domain;

/** TODO: このドメインレコードが何を表すかを 1 文で書く。 */
public record {Entity}(Long id) {}
```

---

### `{module}/application/package-info.java`

```java
@NullMarked
package app.ninjin.springboottemplate.{module}.application;

import org.jspecify.annotations.NullMarked;
```

### `{module}/application/port/in/package-info.java`

```java
@NullMarked
@NamedInterface("api")
package app.ninjin.springboottemplate.{module}.application.port.in;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.NamedInterface;
```

### `{module}/application/port/in/dto/package-info.java`

`port/in` と `port/in/dto` の両方を `api` として公開する。UseCase の引数と戻り値には、ドメイン型ではなくこのパッケージの DTO を使う（ArchUnit が検証する）。

```java
@NullMarked
@NamedInterface("api")
package app.ninjin.springboottemplate.{module}.application.port.in.dto;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.NamedInterface;
```

### `{module}/application/port/in/dto/{Entity}Dto.java`

```java
package app.ninjin.springboottemplate.{module}.application.port.in.dto;

/** {@code {module}} モジュールが公開する {Entity} の DTO。 */
public record {Entity}Dto(Long id) {}
```

### `{module}/application/port/in/{Entity}UseCase.java`

```java
package app.ninjin.springboottemplate.{module}.application.port.in;

/** {Entity} に関するユースケースの入力ポート。 */
public interface {Entity}UseCase {
  // TODO: ユースケースメソッドを追加する
}
```

### `{module}/application/port/out/package-info.java`

```java
@NullMarked
package app.ninjin.springboottemplate.{module}.application.port.out;

import org.jspecify.annotations.NullMarked;
```

### `{module}/application/port/out/{Entity}Repository.java`

```java
package app.ninjin.springboottemplate.{module}.application.port.out;

import app.ninjin.springboottemplate.{module}.domain.{Entity};
import java.util.Optional;

/** {Entity} の永続化を抽象化する出力ポート。 */
public interface {Entity}Repository {

  Optional<{Entity}> findById(Long id);
}
```

### `{module}/application/{Entity}ApplicationService.java`

```java
package app.ninjin.springboottemplate.{module}.application;

import app.ninjin.springboottemplate.{module}.application.port.in.{Entity}UseCase;
import app.ninjin.springboottemplate.{module}.application.port.out.{Entity}Repository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** {Entity} に関するユースケースを実装するアプリケーションサービス。 */
@Service
@Transactional
@RequiredArgsConstructor
public class {Entity}ApplicationService implements {Entity}UseCase {

  private final {Entity}Repository {entityVar}Repository;
}
```

更新系と参照系の両方が増えてきたら、`*CommandService` と `*QueryService` に分ける（`.claude/rules/architecture.md`）。

---

### `{module}/adapter/in/web/package-info.java`

```java
@NullMarked
package app.ninjin.springboottemplate.{module}.adapter.in.web;

import org.jspecify.annotations.NullMarked;
```

### `{module}/adapter/in/web/{Entity}Controller.java`

画面用のコントローラーは `@Controller` で作る。REST API が必要な場合は、別に `{Entity}ApiController`（`@RestController`）を作る（`.claude/rules/rest-api.md`）。

```java
package app.ninjin.springboottemplate.{module}.adapter.in.web;

import app.ninjin.springboottemplate.{module}.application.port.in.{Entity}UseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

/** TODO: どの画面のコントローラーかを 1 文で書く。 */
@Controller
@RequestMapping("/{path}")
@RequiredArgsConstructor
public class {Entity}Controller {

  private final {Entity}UseCase {entityVar}UseCase;
}
```

---

### `{module}/adapter/out/persistence/package-info.java`

```java
@NullMarked
package app.ninjin.springboottemplate.{module}.adapter.out.persistence;

import org.jspecify.annotations.NullMarked;
```

### `{module}/adapter/out/persistence/{Entity}Mapper.java`

SQL は `app/src/main/resources/mapper/{Entity}Mapper.xml` に書く（`namespace` はこのインターフェースの FQN）。1 件取得のメソッドは、見つからないと `null` を返すので `@Nullable` を付ける。

```java
package app.ninjin.springboottemplate.{module}.adapter.out.persistence;

import app.ninjin.springboottemplate.{module}.domain.{Entity};
import org.apache.ibatis.annotations.Mapper;
import org.jspecify.annotations.Nullable;

/** TODO: 対象テーブルを書く。MyBatis マッパーインターフェース。 */
@Mapper
interface {Entity}Mapper {

  @Nullable {Entity} findById(Long id);
}
```

### `{module}/adapter/out/persistence/MyBatis{Entity}Repository.java`

```java
package app.ninjin.springboottemplate.{module}.adapter.out.persistence;

import app.ninjin.springboottemplate.{module}.application.port.out.{Entity}Repository;
import app.ninjin.springboottemplate.{module}.domain.{Entity};
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/** {@link {Entity}Repository} の MyBatis による実装。 */
@Repository
@RequiredArgsConstructor
class MyBatis{Entity}Repository implements {Entity}Repository {

  private final {Entity}Mapper mapper;

  @Override
  public Optional<{Entity}> findById(Long id) {
    return Optional.ofNullable(mapper.findById(id));
  }
}
```

テーブルが必要な場合は、Flyway マイグレーションを新しい連番で追加する（`.claude/rules/flyway.md`）。

---

## テスト

テストベースディレクトリ: `app/src/test/java/app/ninjin/springboottemplate/`

### `{module}/{Entity}ModuleTest.java`

モジュール単体でコンテキストが起動できることを確認する。

```java
package app.ninjin.springboottemplate.{module};

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;

@ApplicationModuleTest
@Import(TestcontainersConfiguration.class)
class {Entity}ModuleTest {

  @Test
  @DisplayName("{module} モジュール単体でコンテキストが起動できること")
  void contextLoads() {}
}
```

振る舞いのテストは雛形では作らない。実装するときに `.claude/rules/development-flow.md` の TDD に従って先に書き、既存モジュールと同じ単位で置く。

- `{Entity}ApplicationServiceTest`（Mockito による単体テスト）
- `{Entity}ControllerTest`
- `{Entity}RepositoryTest`（実 DB）

## アーキテクチャテストへの登録

新しいモジュールは、次を済ませるまでレイヤー規則の検証対象に入らない。

1. `ArchitectureTest.java` の `APPLICATION_LAYER_PACKAGES` に `app.ninjin.springboottemplate.{module}.application..` を追加する
2. `hexagonalInternals("{module}")` の述語と、対応する `*_internals_should_not_be_accessed_from_other_modules` ルールを追加する
3. `docs/docs/architecture/package-structure.md` のモジュール一覧と公開境界の表を更新する
4. 次を実行して両方が通ることを確認する

```sh
cd app && ./gradlew test \
  --tests "app.ninjin.springboottemplate.ArchitectureTest" \
  --tests "app.ninjin.springboottemplate.ModuleStructureTest"
```

詳細は `.claude/rules/archunit.md` の「新モジュール追加時のチェックリスト」にある。

## 完了時の報告

- 生成したファイルの一覧
- 上記テストの実行結果
- このモジュールへの依存を `allowedDependencies` に足す必要がある既存モジュールがあれば、その提案
