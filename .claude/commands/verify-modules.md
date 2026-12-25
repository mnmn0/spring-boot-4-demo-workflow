---
description: Spring Modulith のモジュール境界とレイヤー規則を検証し、違反箇所と修正方法を報告する。モジュール構造・package-info・公開 API を変えた後に使う。
---

# Verify Modules

Spring Modulith のモジュール構造を検証し、境界違反・不正な依存関係を検出する。

## 手順

1. `app/` で構造テストを実行する。モジュール境界と循環依存は `ModuleStructureTest`（Modulith の `verify()`）が、モジュール内のレイヤー方向は `ArchitectureTest`（ArchUnit）が検証する。

```sh
cd app && ./gradlew test \
  --tests "app.ninjin.springboottemplate.ModuleStructureTest" \
  --tests "app.ninjin.springboottemplate.ArchitectureTest"
```

クラス名は完全修飾名で指定する。`*ArchitectureTest` のような glob は、Gradle のバージョンや実行環境によって `No tests found` になることがあるため。

2. 結果を報告する。

   成功の場合:
   - 検出されたモジュール一覧と、各モジュールの `allowedDependencies` から読み取れる依存関係を示す

   失敗の場合:
   - エラーメッセージから違反箇所を特定する
   - どのモジュールのどのクラスが、どのモジュールの内部パッケージを参照しているかを示す
   - 修正方法を提案する（例: `@NamedInterface` の追加、`allowedDependencies` の修正、import の削除、公開 API や参照用 port の追加）

テストを通すために検証ルールのほうを緩めない。ルールが現状の設計に合わなくなっていると判断した場合は、その理由を報告してユーザーの判断を待つ。

## 確認する観点

- 他モジュールの `domain/`・`application/`・`adapter/` 配下を直接参照していないか
- `@ApplicationModule(allowedDependencies = ...)` に宣言のない依存がないか
- 循環依存が発生していないか
- `@ApplicationModule` のないパッケージがルートパッケージ直下に増えていないか

ArchUnit のルールを書く・変える場合は `.claude/rules/archunit.md` に従う。
