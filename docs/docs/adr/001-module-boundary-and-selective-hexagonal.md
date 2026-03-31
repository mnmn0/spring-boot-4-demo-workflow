---
sidebar_position: 2
---

# ADR-001: Spring Modulith モジュール境界 + 選択的 Hexagonal Architecture の採用

- **状態**: 採用
- **日付**: 2026-03-31

## 背景

Issue #38 以前の実装では、モジュールによってパッケージ構成が混在していた。

- `organization`・`master`・`application` モジュール：`domain/`・`application/port/in`・`application/port/out`・`adapter/in/web`・`adapter/out/persistence` という Hexagonal Architecture（ポート＆アダプター）構成が実装されていた
- `user`・`auth` モジュール：全クラスが最上位パッケージにフラットに配置されていた

`docs/docs/architecture/package-structure.md` は旧設計（全モジュールフラット構成）のままで更新されておらず、ドキュメントと実装が大きく乖離していた。どちらのスタイルを「正」とするかの方針が文書化されていなかったため、新しいモジュールを追加・変更する際の判断基準が存在しなかった。

## 検討した選択肢

### 選択肢 A: 全モジュールを完全な Hexagonal Architecture に統一する

`user`・`auth` を含む全モジュールに Hexagonal 構造を適用する。

- メリット：コードベース全体の構造が一貫する
- デメリット：`user` や `auth` はポート抽象化の恩恵が薄い。シンプルなモジュールへの適用が形骸化するリスクがある

### 選択肢 B: 混在パターンを公式方針として文書化する

モジュールの複雑度に応じて 3 段階のテンプレートで構造を定義する。

- メリット：シンプルなモジュールに不要な抽象を課さない。既存の実装変更を最小限に抑えつつ方針を明文化できる
- デメリット：モジュールごとにスタイルが異なり、テンプレート選択の判断が必要

### 選択肢 C: 全モジュールをフラット構造に戻す

既存の Hexagonal 構成をフラット化し、全体を Controller → Service → Mapper の 3 層に統一する。

- メリット：構造がシンプルで学習コストが低い
- デメリット：`application` モジュールのような複雑なドメインロジックで、インフラ依存とドメインロジックの境界が曖昧になる。過去の Hexagonal 移行の実装コストが無駄になる

## 決定

**選択肢 B を採用する。**

モジュールの複雑度と他モジュールへの公開 API 要件に応じて、以下の 3 テンプレートから選択する。

### Template A（Hexagonal）

複数モジュールから参照される API を持ち、ドメインロジックが複雑なモジュールに適用する。

**適用基準：**

- 他モジュールが `port/in` の UseCase インターフェースを注入して使う
- ドメインモデルに複数のビジネスルールが集中している
- インフラ実装の独立テストが有効な規模

**現在の適用モジュール：** `organization`・`master`・`application`

### Template B（Middle-Ground）

ドメインモデルは持つが、UseCase インターフェースによる公開 API が不要なモジュールに適用する。Template A と同じパッケージ命名規則（`adapter/in/web`・`adapter/out/persistence`）を使うが、`port/in`・`port/out` 層は設けない。

**適用基準：**

- ドメインロジックはあるが、外部から差し替え可能な永続化抽象化が不要
- フラット構造よりは責務分離したいが、ポート定義ほどの抽象化は不要

**移行予定モジュール：** `user`

### Template C（Flat）

ドメインロジックを持たない横断的関心事のモジュールに適用する。

**適用基準：**

- Security・認証など、ドメインモデルを持たない横断的関心事
- ロジックの大半がフレームワーク設定に相当する

**現在の適用モジュール：** `auth`

### 共通ルール

- Spring Modulith のモジュール境界（トップレベルパッケージ + `@ApplicationModule`）が主たる強制手段
- `ModuleStructureTest`（`ApplicationModules.verify()`）でモジュール間の不正な依存を検出する
- `ArchitectureTest`（ArchUnit）で Hexagonal モジュール内の依存方向を検証する
- 他モジュールへ公開する API パッケージには `@NamedInterface` を付ける

## 結果

### ポジティブな影響

- アーキテクチャ方針が文書化され、新規モジュール追加時の判断基準が明確になった
- `docs/docs/architecture/package-structure.md` を実装に合わせて更新し、ドキュメントと実装の乖離が解消された
- シンプルなモジュールに不要な抽象を課さずに済む

### ネガティブな影響

- モジュールによってパッケージ構造が異なるため、コードベース全体を読む際の認知負荷は残る
- テンプレート選択の判断はチームの合意に依存する
- `user` モジュールの Template B 移行は別途対応が必要
