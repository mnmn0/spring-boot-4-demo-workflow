---
paths:
  - "app/src/test/java/**/ArchitectureTest.java"
  - "app/src/test/java/**/ModuleStructureTest.java"
---

# ArchUnit / Spring Modulith テストルール

アーキテクチャテスト（`ArchitectureTest.java` / `ModuleStructureTest.java`）を書く・変えるときに守る前提。

## 役割分担：Modulith verify() vs ArchUnit

| 観点 | `ModuleStructureTest`（Modulith `verify()`） | `ArchitectureTest`（ArchUnit） |
|---|---|---|
| モジュール境界（`allowedDependencies` / `@NamedInterface`） | 唯一の真実として検証 | 重複許容（エラーメッセージ明確化のため） |
| 循環依存 | 検知 | — |
| モジュール内レイヤー方向（domain / application / adapter） | — | 検証 |
| port.in 公開 API 純度（domain/port.out を露出させない） | — | 検証 |
| Spring stereotype の配置 | — | 検証 |
| `SecurityContextHolder` の使用制限 | — | 検証 |

- モジュール境界の決定権は Modulith。ArchUnit 側の `*_internals_should_not_be_accessed_from_other_modules` ルールは **違反クラス名を直接示すため** に残している。「Spring 起動不要だから」を理由にしない（`ModuleStructureTest` も Spring 起動不要）。
- `ApplicationModules.verify()` は同一 instance で 1 回しか走らない。必要なら `detectViolations()` を使う。

## パッケージマッチングの落とし穴

### `..application..` 名前衝突

このリポジトリには `application` モジュール（トップレベル）と `application` ヘキサゴナル層の両方があり、`..application..` は両方にヒットする。application 層を狙う述語は FQN 5 件で明示列挙する：

```java
// NG: application モジュール全体（domain / adapter 含む）に誤ヒット
.resideInAPackage("..application..")

// OK: 5 モジュールの application 層だけを明示
.resideInAnyPackage(
    "app.ninjin.springboottemplate.organization.application..",
    "app.ninjin.springboottemplate.user.application..",
    "app.ninjin.springboottemplate.master.application..",
    "app.ninjin.springboottemplate.application.application..",
    "app.ninjin.springboottemplate.notification.application..")
```

### `..pkg..` ワイルドカードはパッケージ自身とサブパッケージを両方含む

- `..port.in..` は `port.in` と `port.in.dto` を両方カバー
- `..auth..` は `auth`（flat モジュール直下）と `auth.api` を両方カバー

Flat モジュール `auth` はサブパッケージを持たないクラスも多いため、`..auth..` で正しくヒットする（zero-or-more package 意味）。

### サブセット subject のルールは親ルールに subsumed されうる

`..adapter.in.events..` は `..adapter.in..` の strict subset。親ルールが十分広ければ子ルールは冗長。ルール追加前に「親ルールで捕捉できないか？」を必ず確認する。

## `allowEmptyShould` の使いどころ

`allowEmptyShould(true)` は「サブジェクトが現実に空でもテストを通す」指定。以下の場合のみ付ける：

- 対象パッケージ / アノテーションが将来追加される可能性があり、今は空でも妥当
- 段階的移行中で、subject が未存在のケースを許容したい

以下の場合は **付けない**（デフォルト `false` のまま）：

- subject が「○○以外のクラス」のように常に多数マッチする
- subject が現存コードで必ずマッチする（リファクタリング事故で全消滅したら検知したい）

## アノテーション判定：`areMetaAnnotatedWith` を優先

- `@RestController` は `@Controller` を meta-annotation として持つ
- `areAnnotatedWith(Controller.class)` は `@RestController` を捕捉しない
- `areMetaAnnotatedWith(Controller.class)` は直接付与も true を返すので、`@Controller` と `@RestController` を一本で捕捉できる
- `@Service` / `@Repository` も同様に meta-annotation チェックで統合可能
- MyBatis の `@Mapper`（`org.apache.ibatis.annotations.Mapper`）は Spring stereotype ではないので別途 `areAnnotatedWith(Mapper.class)` で扱う

```java
// 1本で @Controller + @RestController を捕捉
classes().that().areMetaAnnotatedWith(Controller.class)
    .should().resideInAnyPackage("..adapter.in.web..", "..auth..");
```

## Stereotype 配置の期待値

| Annotation | 配置先 |
|---|---|
| `@Controller` / `@RestController` | `adapter.in.web` または `auth` |
| `@Service` | ヘキサゴナル 5 モジュールの `application` 層 または `auth` |
| `@Repository` / `@Mapper` | `adapter.out.persistence` または `auth` |

`auth` は Flat モジュールのため全 stereotype が直下に並ぶ。ルールの allowlist には `..auth..` を必ず含める。

## スタイル統一

- `resideOutsideOfPackage`（単数形）と `resideOutsideOfPackages`（複数形）は single argument で同値だが、ファイル内で混在させない。**複数形で統一**する。
- ルールは `static final ArchRule` フィールド + `@ArchTest` アノテーションで宣言する（クラス単位のグルーピング用に section コメント `// ===` で区切る）。
- Javadoc は日本語で、ルールの「意図」を 1〜2 文で書く。

## 新ルール追加時の検証

新ルールはその場では必ず PASS する（既存コードは clean という前提）。scanning logic が正しく動くかを確認したい場合は、ルールを **反転させた** 一時的な smoke test を書いて違反検知を確認する。smoke test は検証後に削除してコミットには含めない。

## 新モジュール追加時のチェックリスト

1. `package-info.java` に `@ApplicationModule(allowedDependencies = {...})` を置く
2. 公開面に `@NamedInterface` を付ける（通常は `application.port.in` と `application.port.in.dto`）
3. `ArchitectureTest.java` に以下を追加：
   - `APPLICATION_LAYER_PACKAGES` に新モジュールの `application..` FQN を追加
   - `hexagonalInternals("<新モジュール名>")` で `*Internals` 述語を作り、対応する `*_internals_should_not_be_accessed_from_other_modules` ルールを追加
4. `docs/docs/architecture/package-structure.md` のモジュール一覧・公開境界表を更新
5. 以下で両テストが PASS することを確認：
   ```sh
   ./gradlew test \
     --tests "app.ninjin.springboottemplate.ArchitectureTest" \
     --tests "app.ninjin.springboottemplate.ModuleStructureTest"
   ```
   （glob パターン `*ArchitectureTest` は Gradle のバージョンや実行環境によって `No tests found` になる場合があるため、完全修飾クラス名で指定する）

## 新 NamedInterface 追加時

- `application` モジュールのように複数 NamedInterface（`api` + `events` 等）を持たせる場合、`hexagonalInternals()` factory では表現できないため、該当モジュールだけ手書きで `*Internals` 述語を定義する
- FQN で exclusion パッケージを列挙する（`..application..` の名前衝突を避けるため）
