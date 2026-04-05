---
name: architecture-guard
description: Use when adding modules, moving packages, splitting services, or changing Spring Modulith boundaries in this repository. Prevents mixed architecture styles, fat controllers, stale architecture docs, and leftover generated directories.
---

# Architecture Guard

このスキルは、構造変更でリポジトリを壊さないための最小チェックリスト。

## 使う場面

- 新規モジュール追加
- パッケージ移動 / リネーム
- `*ApplicationService` の分割
- Controller の責務整理
- `@ApplicationModule` / `@NamedInterface` / ArchUnit の変更

## 先に確認すること

1. 変更対象モジュールの現在構成を読む
2. 同じ責務を持つ近いモジュールの構成に合わせる
3. 新しい流儀を足すのではなく、既存方針へ寄せる

## 守るルール

- Controller から `application.port.out` や MyBatis Mapper を直接参照しない
- 画面用データ整形、JSON 解析、現在ユーザー解決は Controller に書かない
- 更新系ユースケースと参照系組み立てを同じ service に混在させない
- 他モジュールの内部実装を直接 import しない
- パッケージ追加時は `package-info.java` を作る

## 変更後チェック

1. 空ディレクトリ、壊れたディレクトリ名、未使用パッケージが残っていないか確認する
2. `docs/docs/architecture/` の該当文書を更新する
3. `ModuleStructureTest` と ArchUnit の前提が崩れていないか確認する
4. 変更が大きい場合は ADR 追記を検討する

ArchUnit / Modulith テストを変更する場合は `.claude/rules/archunit.md` のルールに従う（`..application..` 名前衝突、`allowEmptyShould` の使い所、`areMetaAnnotatedWith` の活用、新モジュール追加時のチェックリスト）。

## このリポジトリで特に防ぎたい崩れ方

- `user` だけフラット構成、他は ports/adapters という混在
- Controller が query service の代わりに port.out を直接呼ぶ
- `ApplicationService` が command と query を両方抱える
- 実装を動かしたあと `docs/docs/architecture/` が古いまま残る
- 生成途中の誤ディレクトリや空パッケージがコミットされる
