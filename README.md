# spring-boot-template

Spring Boot 4 を使った Web アプリケーションのテンプレートリポジトリです。

## 構成

| ディレクトリ | 内容 |
|---|---|
| `app/` | Spring Boot アプリケーション（Java 25 / Gradle） |
| `docs/` | 設計書サイト（Docusaurus） |
| `e2e/` | E2E テスト（Playwright / Bun） |

## 技術スタック

- **Java 25** + **Spring Boot 4.0.5**
- **PostgreSQL**（ローカルは Docker Compose で自動起動）
- **MyBatis** + **Flyway**
- **Spring Security** + **Thymeleaf**
- **JSpecify** + **NullAway**（コンパイル時 Null 安全）
- **Virtual Threads**
- **Testcontainers**（結合テスト）
- **Playwright**（E2E テスト）

## 必要な環境

| ツール | バージョン |
|---|---|
| Java | 25 |
| Docker | 最新 |
| Bun | 最新 |

## 開発を始める

### 0. Git フックをセットアップする

リポジトリをクローンしたら最初に一度だけ実行してください。コミットメッセージの形式チェックが有効になります。

```sh
bun install
```

### 1. アプリを起動する

```sh
cd app
./gradlew bootRun
```

Docker が起動していれば PostgreSQL が自動で立ち上がります。DB 接続設定は不要です。

### 2. テストを実行する

```sh
cd app
./gradlew test
```

### 3. 設計書を確認する

```sh
cd docs
bun install
bun run start
```

`http://localhost:3000` で設計書が開きます。

---

## Claude Code スキル・コマンドの使い方

### pstack（作業の進め方）

エージェントの作業手順には [pstack](https://github.com/cursor/plugins/tree/main/pstack) を使います。`.claude/settings.json` でマーケットプレイス `cursor-plugins` とプラグイン `pstack` を有効化しています。

1. リポジトリのフォルダを信頼した状態で Claude Code を起動します。「enabled in project settings but isn't installed」と表示された場合は、次を実行します。

   ```sh
   claude plugin install pstack@cursor-plugins --scope project
   ```

2. `/pstack:setup-pstack` を一度実行し、推論予算とモデルを選びます。設定は `~/.claude/rules/pstack-models.md` に書かれます。pstack の既定はコード作業を Opus 5.5 の `xhigh` に割り当てますが、Opus 5.5 の既定 effort は `medium` です。まず低い予算で試し、品質の差を確認できた作業だけ上げてください。
3. 設計判断や検証が要る作業は `/pstack:poteto-mode` で始めます。迷ったら `/pstack:poteto-help` を使います。

サードパーティのマーケットプレイスは自動更新が既定でオフです。更新するときは `claude plugin update pstack@cursor-plugins` を実行します。

### このリポジトリ固有のスキルとコマンド

| 種類 | 名前 | 用途 |
|---|---|---|
| skill | `architecture-guard` | 構造変更・新規モジュール追加時に守るべき観点をチェックリスト化 |
| command | `/new-module` | 新しいモジュール（Spring Modulith + Hexagonal）の雛形を生成する |
| command | `/add-domain-event` | ドメインイベントを追加する |
| command | `/verify-modules` | Spring Modulith のモジュール境界を検証する |

pstack とこのリポジトリの決まりが食い違う場合の扱いと、その他の開発ガイドラインは `.claude/rules/` 配下（`development-flow.md`・`architecture.md`・`java.md` 等）を参照してください。

### context7 による最新ドキュメントの参照

Spring Boot 4 / Spring Framework 7 / Jackson 3 のように近年 API が変わったライブラリを使うときは、**context7** MCP ツールで現行の公式ドキュメントを参照してから実装してください。古い情報に基づいた実装を防ぐためです。

---

## ブランチ保護の設定

リポジトリを作成したら、GitHub の **Settings → Branches → Add branch ruleset** で `main` ブランチに以下のルールを設定してください。

| 設定項目 | 値 |
|---|---|
| Require status checks to pass | ✅ `build`（CI ワークフロー） |
| Require a pull request before merging | ✅ |
| Do not allow bypassing the above settings | ✅ |

これにより `main` への直接プッシュが禁止され、CI が通った PR のみマージできるようになります。

---

## このテンプレートを使い始めるときに変更する箇所

GitHub の **"Use this template"** からリポジトリを作成したあと、以下を自分のプロジェクト用に置き換えてください。

### 1. アプリ名・パッケージ名

| ファイル | 変更箇所 | 例 |
|---|---|---|
| `app/settings.gradle` | `rootProject.name` | `'my-app'` |
| `app/build.gradle` | `group` | `'com.example'` |
| `app/build.gradle` | `description` | `'my-app'` |

パッケージ名（`app.ninjin.springboottemplate`）はディレクトリごとリネームしてください。

```
app/src/main/java/
  app/ninjin/springboottemplate/   ← com/example/myapp/ に変更
```

あわせて `SpringBootTemplateApplication.java` と `package-info.java` 内のパッケージ宣言も更新してください。

### 2. DB 接続情報

| ファイル | 変更箇所 |
|---|---|
| `app/compose.yaml` | `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` |

### 3. 設計書サイト

| ファイル | 変更箇所 |
|---|---|
| `docs/docusaurus.config.ts` | `title` / `tagline` / `organizationName` / `projectName` / `url` |

### 4. GitHub Template の有効化

リポジトリの **Settings → General → "Template repository"** にチェックを入れると、他のメンバーが "Use this template" でコピーできるようになります。
