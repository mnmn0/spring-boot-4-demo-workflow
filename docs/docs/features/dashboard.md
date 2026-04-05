---
sidebar_position: 5
---

# ダッシュボード

ログインユーザーが自分に関連する情報を一目で把握できるダッシュボード画面を提供する。

関連 Issue: [#15](https://github.com/mnmn0/spring-boot-4-demo-workflow/issues/15)

## 概要

ダッシュボードは以下の情報を集約して表示するホーム画面。

- 自分の申請のステータス別件数サマリー
- 承認待ち件数・回覧待ち件数
- 未読通知件数
- 直近の申請一覧（最新5件）
- 承認待ち一覧（最新5件）
- 回覧待ち一覧（最新5件）

## 機能一覧

| 機能ID | 機能名 | 概要 |
|---|---|---|
| F-DASH-001 | ダッシュボードサマリー | ステータス別申請件数・承認待ち・回覧待ち・未読通知の件数を表示 |
| F-DASH-002 | 直近の申請一覧 | 自分の申請を最新5件表示 |
| F-DASH-003 | 承認待ち一覧（ダッシュボード） | 承認すべき申請を最新5件表示（代理分含む） |
| F-DASH-004 | 回覧待ち一覧（ダッシュボード） | 回覧すべき申請を最新5件表示 |
| F-DASH-005 | 通知バッジ | ヘッダーベルアイコンに未読通知件数を表示 |
| F-DASH-006 | 申請一覧フィルタ拡張 | 既存の申請一覧に申請種別・日付範囲フィルタを追加 |
| F-DASH-007 | 承認待ちフィルタ拡張 | 既存の承認待ち一覧に申請種別・申請者フィルタと代理バッジを追加 |
| F-DASH-008 | 操作履歴表示 | 申請詳細画面に承認操作の履歴を表示 |

## 画面仕様

### ダッシュボード画面（`GET /`）

#### サマリーカード（4枚）

| カード | 値 | リンク先 |
|---|---|---|
| 自分の申請 | 全ステータス合計件数 | `/applications` |
| 承認待ち | 承認待ち件数（代理含む） | `/approvals` |
| 回覧待ち | 回覧待ち件数（代理含む） | `/circulations` |
| 未読通知 | 未読通知件数 | `/notifications`（将来） |

各カードの下に補助テキストとしてステータス別内訳を表示（例: 「下書き 2 / 承認待ち 3」）。

#### 直近の申請セクション

- 自分の申請を `updated_at` 降順で最新5件表示
- カラム: タイトル、申請種別、ステータス（バッジ）、作成日
- 「すべて見る →」リンクで `/applications` に遷移

#### 承認待ちセクション

- 自分が承認すべき申請（代理分含む）を最新5件表示
- カラム: タイトル、申請種別、申請者、代理バッジ
- 「すべて見る →」リンクで `/approvals` に遷移

#### 回覧待ちセクション

- 自分が回覧すべき申請を最新5件表示
- カラム: タイトル、申請種別、申請者
- 「すべて見る →」リンクで `/circulations` に遷移

### 通知バッジ

- `layout.html` のトップバーベルアイコンに未読件数バッジを追加
- ページ読み込み時に `GET /api/notifications/unread-count` を JS fetch で取得
- 0件の場合はバッジ非表示、100件以上は `99+` と表示

### 申請一覧フィルタ拡張（`GET /applications`）

既存のステータスフィルタに加えて以下を追加:

| フィルタ | パラメータ | 型 | 説明 |
|---|---|---|---|
| 申請種別 | `applicationTypeId` | Long | ドロップダウン選択 |
| 申請日(From) | `dateFrom` | String (yyyy-MM-dd) | date input |
| 申請日(To) | `dateTo` | String (yyyy-MM-dd) | date input |

### 承認待ちフィルタ拡張（`GET /approvals`）

| フィルタ | パラメータ | 型 | 説明 |
|---|---|---|---|
| 申請種別 | `applicationTypeId` | Long | ドロップダウン選択 |
| 申請者 | `applicantName` | String | テキスト入力（部分一致） |

代理承認分には「代理」バッジを表示する。

### 操作履歴表示（`GET /applications/{id}`）

申請詳細画面の承認ルートテーブルの下に操作履歴セクションを追加。

| カラム | 説明 |
|---|---|
| ステップ | ステップ番号 |
| 操作者 | 操作したユーザー名 |
| 操作 | 承認/却下/差し戻し/回覧確認（バッジ） |
| コメント | コメント（任意） |
| 日時 | 操作日時（yyyy/MM/dd HH:mm） |

## API 仕様

### 既存 API（変更なし）

| メソッド | パス | 用途 |
|---|---|---|
| GET | `/api/notifications/unread-count` | 未読通知件数（通知バッジで使用） |

### MVC エンドポイント

| メソッド | パス | 用途 |
|---|---|---|
| GET | `/` | ダッシュボード画面 |
| GET | `/applications` | 申請一覧（フィルタ拡張） |
| GET | `/approvals` | 承認待ち一覧（フィルタ拡張） |
| GET | `/applications/{id}` | 申請詳細（操作履歴追加） |

## アーキテクチャ

### モジュール配置

ダッシュボードは既存の `application` モジュール内に実装する。

```
application/
  application/
    port/in/
      DashboardQueryUseCase.java      ← 新規
      ApplicationQueryUseCase.java    ← 拡張
      ApprovalQueryUseCase.java       ← 拡張
    port/out/
      ApplicationRepository.java      ← 拡張
      ApprovalActionRepository.java   ← 拡張
      ApprovalRouteRepository.java    ← 拡張
    DashboardQueryService.java        ← 新規
    ApplicationQueryService.java      ← 拡張
    ApprovalQueryService.java         ← 拡張
  adapter/
    in/web/
      DashboardController.java        ← 新規
      ApplicationController.java      ← 拡張
      ApprovalController.java         ← 拡張
    out/persistence/
      StatusCountRow.java             ← 新規
      ApprovalActionSummaryRow.java   ← 新規
```

### モジュール依存

ダッシュボードでの未読通知件数取得は Reference Repository パターンを使い、`application` モジュール内の `NotificationCountReferenceRepository` から SQL で `notifications` テーブルを直接参照する（Java 型依存を増やさず読み取り専用参照のみ）。

## DB 仕様

新規テーブル・マイグレーションは不要。既存テーブルに対する新規クエリのみ。

### 新規クエリ

| クエリ | テーブル | 用途 |
|---|---|---|
| ステータス別件数 | `applications` | `GROUP BY status WHERE applicant_id = ?` |
| 直近の申請 | `applications` JOIN `application_types` | `ORDER BY updated_at DESC LIMIT 5` |
| 操作履歴 | `approval_actions` JOIN `approval_steps` JOIN `users` | 申請に紐づく全操作を時系列で取得 |
| フィルタ付き申請一覧 | `applications` JOIN `application_types` | 種別・日付の `<if>` 条件追加 |
| フィルタ付き承認待ち | `approval_steps` JOIN ... | 種別・申請者の `<if>` 条件追加 |

## スコープ外

- 統計・分析機能（承認にかかった平均日数など）
- CSV エクスポート
- 管理者向けダッシュボード
- 通知一覧画面（`/notifications` ページ）— 別 Issue で対応
