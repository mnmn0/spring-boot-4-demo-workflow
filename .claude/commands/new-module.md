# New Module Scaffold

引数として Bounded Context 名（キャメルケース、例: `UserProfile`）を受け取り、Spring Modulith + Hexagonal Architecture のパッケージ構成を生成する。

## 手順

1. 引数からモジュール名を取得する（例: `$ARGUMENTS` が `UserProfile` なら、パッケージ名は `userProfile` → スネークケース変換で `user_profile` は使わず、Java パッケージ規約に従い全小文字 `userprofile` にする）。

   - パッケージ名 = 引数を全小文字にしたもの（例: `UserProfile` → `userprofile`）
   - クラス名プレフィックス = 引数そのまま（例: `UserProfile`）

2. ベースパッケージ: `app.ninjin.springboottemplate`
   ベースディレクトリ: `app/src/main/java/app/ninjin/springboottemplate/`

3. 以下のファイルをすべて生成する。

---

## 生成ファイル一覧

### `{module}/package-info.java`

```java
@NullMarked
@ApplicationModule
package app.ninjin.springboottemplate.{module};

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.ApplicationModule;
```

> `allowedDependencies` は現時点で `shared` モジュールが存在すれば `"shared"` を追加する。なければ省略。

---

### `{module}/domain/package-info.java`

```java
@NullMarked
package app.ninjin.springboottemplate.{module}.domain;

import org.jspecify.annotations.NullMarked;
```

### `{module}/domain/{Entity}.java`（Aggregate Root skeleton）

```java
package app.ninjin.springboottemplate.{module}.domain;

public class {Entity} {

    private final {Entity}Id id;

    private {Entity}({Entity}Id id) {
        this.id = id;
    }

    public static {Entity} create({Entity}Id id) {
        return new {Entity}(id);
    }

    public {Entity}Id getId() {
        return id;
    }
}
```

### `{module}/domain/{Entity}Id.java`（Value Object skeleton）

```java
package app.ninjin.springboottemplate.{module}.domain;

public record {Entity}Id(Long value) {
}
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

### `{module}/application/port/in/{Entity}UseCase.java`（UseCase interface skeleton）

```java
package app.ninjin.springboottemplate.{module}.application.port.in;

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

### `{module}/application/port/out/{Entity}Repository.java`（Repository port skeleton）

```java
package app.ninjin.springboottemplate.{module}.application.port.out;

import app.ninjin.springboottemplate.{module}.domain.{Entity};
import app.ninjin.springboottemplate.{module}.domain.{Entity}Id;
import org.jspecify.annotations.Nullable;
import java.util.Optional;

public interface {Entity}Repository {
    void save({Entity} {entityVar});
    Optional<{Entity}> findById({Entity}Id id);
}
```

### `{module}/application/event/package-info.java`

```java
@NullMarked
@NamedInterface("events")
package app.ninjin.springboottemplate.{module}.application.event;

import org.jspecify.annotations.NullMarked;
import org.springframework.modulith.NamedInterface;
```

### `{module}/application/{Entity}ApplicationService.java`（ApplicationService skeleton）

```java
package app.ninjin.springboottemplate.{module}.application;

import app.ninjin.springboottemplate.{module}.application.port.in.{Entity}UseCase;
import app.ninjin.springboottemplate.{module}.application.port.out.{Entity}Repository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class {Entity}ApplicationService implements {Entity}UseCase {

    private final {Entity}Repository {entityVar}Repository;

    {Entity}ApplicationService({Entity}Repository {entityVar}Repository) {
        this.{entityVar}Repository = {entityVar}Repository;
    }
}
```

---

### `{module}/adapter/in/web/controller/package-info.java`

```java
@NullMarked
package app.ninjin.springboottemplate.{module}.adapter.in.web.controller;

import org.jspecify.annotations.NullMarked;
```

### `{module}/adapter/in/web/controller/{Entity}Controller.java`（Controller skeleton）

```java
package app.ninjin.springboottemplate.{module}.adapter.in.web.controller;

import app.ninjin.springboottemplate.{module}.application.port.in.{Entity}UseCase;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/{module}")
class {Entity}Controller {

    private final {Entity}UseCase {entityVar}UseCase;

    {Entity}Controller({Entity}UseCase {entityVar}UseCase) {
        this.{entityVar}UseCase = {entityVar}UseCase;
    }
}
```

> `adapter/in/web/` は `controller/` / `command/` / `support/` の 3 サブパッケージに分割する（`docs/docs/architecture/package-structure.md` 参照）。入力 DTO を追加するときは `{module}/adapter/in/web/command/` に、画面用ヘルパー・View/Response DTO は `{module}/adapter/in/web/support/` に配置する（必要になった時点で `package-info.java` とサブパッケージを作成する）。

---

### `{module}/adapter/out/persistence/package-info.java`

```java
@NullMarked
package app.ninjin.springboottemplate.{module}.adapter.out.persistence;

import org.jspecify.annotations.NullMarked;
```

### `{module}/adapter/out/persistence/{Entity}Mapper.java`（MyBatis Mapper skeleton）

```java
package app.ninjin.springboottemplate.{module}.adapter.out.persistence;

import org.apache.ibatis.annotations.Mapper;
import org.jspecify.annotations.Nullable;

@Mapper
interface {Entity}Mapper {
    // TODO: SQL マッピングメソッドを追加する
}
```

### `{module}/adapter/out/persistence/MyBatis{Entity}Repository.java`（Repository impl skeleton）

```java
package app.ninjin.springboottemplate.{module}.adapter.out.persistence;

import app.ninjin.springboottemplate.{module}.application.port.out.{Entity}Repository;
import app.ninjin.springboottemplate.{module}.domain.{Entity};
import app.ninjin.springboottemplate.{module}.domain.{Entity}Id;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
class MyBatis{Entity}Repository implements {Entity}Repository {

    private final {Entity}Mapper mapper;

    MyBatis{Entity}Repository({Entity}Mapper mapper) {
        this.mapper = mapper;
    }

    @Override
    public void save({Entity} {entityVar}) {
        // TODO: 実装
    }

    @Override
    public Optional<{Entity}> findById({Entity}Id id) {
        // TODO: 実装
        return Optional.empty();
    }
}
```

---

## テストファイル

テストベースディレクトリ: `app/src/test/java/app/ninjin/springboottemplate/`

### `{module}/{Entity}ModuleTest.java`

```java
package app.ninjin.springboottemplate.{module};

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.PublishedEvents;

import static org.assertj.core.api.Assertions.assertThat;

@ApplicationModuleTest
@Import(TestcontainersConfiguration.class)
class {Entity}ModuleTest {

    // TODO: テスト対象の ApplicationService を @Autowired で追加する

    @Test
    void contextLoads() {
        // モジュール単体でコンテキストが起動できることを確認
    }
}
```

---

## 完了後にすること

- `ModuleStructureTest`（`src/test/java/app/ninjin/springboottemplate/ModuleStructureTest.java`）が存在しない場合は以下を生成する:

```java
package app.ninjin.springboottemplate;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModuleStructureTest {

    ApplicationModules modules = ApplicationModules.of(SpringBootTemplateApplication.class);

    @Test
    void verifyModularStructure() {
        modules.verify();
    }
}
```

- 生成したファイルの一覧を表示する
- `{module}` を `allowedDependencies` に追加する必要があるモジュールがあれば提案する
