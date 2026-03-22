# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 概要

Spring Boot アプリ（`http://localhost:8080`）に対する Playwright E2E テスト。
ランタイムは Bun、テストランナーは `@playwright/test`、ブラウザは Chromium のみ。

## コマンド

```sh
bun test                        # ヘッドレスで全テスト実行
bun run test:headed             # ブラウザを表示して実行
bun run test:ui                 # Playwright UI モード（デバッグ用）
bunx playwright test --debug    # ステップ実行デバッグ
bunx playwright show-report     # 最後のテスト結果レポートを表示
```

テスト実行前に Spring Boot アプリを起動しておくこと（`app/` で `./gradlew bootRun`）。

## テストの置き場所

`tests/` ディレクトリ以下に `*.spec.ts` として作成する。

## 設定

`playwright.config.ts` で管理。主な設定値：

- `baseURL`: `http://localhost:8080`
- `testDir`: `./tests`
- CI 環境では `retries: 2`、`workers: 1`

## パッケージ管理

`bun install` / `bun add` を使う（`npm` / `yarn` は使わない）。
