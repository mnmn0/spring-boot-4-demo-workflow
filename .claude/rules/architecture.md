---
paths:
  - "app/src/main/java/**/*.java"
  - "app/src/test/**/*.java"
  - "docs/docs/architecture/**/*.md"
---

# Spring Modulith / Architecture ルール

このリポジトリでは、機能ごとのトップレベルモジュール配下を次の責務に揃える。

- `domain`: ドメインモデル。Spring / MyBatis / Web に依存しない
- `application`: ユースケース実装
- `application/port/in`: モジュール外へ公開する入力境界
- `application/port/out`: 外部依存の抽象
- `adapter/in`: Web / API / messaging など入力アダプタ
- `adapter/out`: persistence / external API など出力アダプタ

## 既存モジュールに新しい流儀を混ぜない

- 既存モジュールを編集するときは、まず同一モジュール配下の既存構成に合わせる
- フラット構成と ports/adapters 構成を同時に増やさない
- 新しいトップレベルパッケージやレイヤー名を独自に生やさない
- モジュール構造を変える場合は、関連ドキュメントと構造テストも同じ変更で更新する

## Controller を薄く保つ

- Controller は入力受付、バリデーション結果の分岐、画面遷移、HTTP レスポンスに集中する
- Controller から `application.port.out`、MyBatis Mapper、`adapter.out` を直接参照しない
- Controller に JSON 解析、フォーム値抽出、認証ユーザー解決、表示用 ViewModel 組み立てを書き込まない
- それらが必要な場合は `application` 配下の query service / facade / presenter-support へ切り出す

## Application Service の責務を分ける

- 更新系ユースケースと参照系画面組み立てを 1 クラスに混在させない
- `*ApplicationService` が肥大化したら、command 側と query 側へ分離する
- 画面都合の DTO 整形は domain でも Controller でもなく、application の専用コンポーネントで扱う

## モジュール境界を明示する

- ルートモジュールには `@ApplicationModule` を置く
- モジュール外へ公開する入口は `application.port.in` を基本とし、必要なら `@NamedInterface` を付ける
- 他モジュールの `domain`、`application` 実装、`adapter` 実装を直接 import しない
- 参照が必要なら公開 API か参照用 port を追加する

## 生成物の後始末

- 中間生成物の空ディレクトリ、誤った brace 展開ディレクトリ、未使用パッケージを残さない
- 構造変更後は `package-info.java` の有無を確認する
- パッケージを追加したら `package-info.java` に `@NullMarked` を付ける（サブパッケージには引き継がれないため、パッケージごとに必要）

## 構造変更時のチェック

次のいずれかに当てはまる変更は、実装に加えてドキュメントと構造テストの更新までを 1 つの変更として扱う。実装だけが先に進むと、文書とテストが古い構成を前提にしたまま残るため。

- パッケージ追加・移動・削除
- モジュール公開 API の変更
- Controller / ApplicationService の責務移動
- ArchUnit / Modulith のルール変更

その場合は以下を行う。

1. `docs/docs/architecture/` の該当ドキュメントを更新する
2. `ModuleStructureTest` と ArchUnit テストの妥当性を確認する
3. 不要なファイル・空ディレクトリが残っていないことを確認する
