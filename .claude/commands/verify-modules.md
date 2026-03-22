# Verify Modules

Spring Modulith のモジュール構造を検証し、境界違反・不正な依存関係を検出する。

## 手順

1. `app/` ディレクトリから `ModuleStructureTest` を実行する:

```sh
cd app && ./gradlew test --tests "app.ninjin.springboottemplate.ModuleStructureTest"
```

2. テストが存在しない場合は以下のファイルを先に生成してから実行する:

`app/src/test/java/app/ninjin/springboottemplate/ModuleStructureTest.java`:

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

3. テスト結果を解析して報告する:

   **成功の場合:**
   - 検出されたモジュール一覧と依存グラフを表示する
   - `ApplicationModules.of(SpringBootTemplateApplication.class)` の出力から現在のモジュール構成を読み取って表示する

   **失敗の場合:**
   - エラーメッセージから違反箇所を特定する
   - どのモジュールのどのクラスが、どのモジュールの内部パッケージを参照しているかを明示する
   - 修正方法を提案する（例: `@NamedInterface` の追加、`allowedDependencies` の修正、import の削除）

## 確認する観点

- 他モジュールの `domain/`・`application/`・`adapter/` 配下を直接参照していないか
- `@ApplicationModule(allowedDependencies = ...)` に宣言のない依存がないか
- 循環依存が発生していないか
- `shared/` 以外のモジュールが `@ApplicationModule` なしでルートパッケージに存在していないか
