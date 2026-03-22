---
sidebar_position: 2
---

# 組織管理画面

Thymeleaf による画面（`@Controller`）で実装。フォーム送信は PRG パターン（Post → Redirect → Get）。

## 部署管理（`/departments`）

| メソッド | パス | 機能 |
|---|---|---|
| GET | `/departments` | 部署一覧（ツリー表示） |
| POST | `/departments` | 部署登録 |
| POST | `/departments/{id}/edit` | 部署名更新 |
| POST | `/departments/{id}/delete` | 部署削除 |

### パラメータ

**登録（POST `/departments`）**

| パラメータ | 型 | 必須 | バリデーション | 説明 |
|---|---|---|---|---|
| name | String | ○ | `@NotBlank` `@Size(max=255)` | 部署名 |
| parentDepartmentId | Long | - | - | 親部署 ID（省略時はルート部署） |

**更新（POST `/departments/{id}/edit`）**

| パラメータ | 型 | 必須 | バリデーション | 説明 |
|---|---|---|---|---|
| name | String | ○ | `@NotBlank` `@Size(max=255)` | 部署名 |

### ビジネスルールエラー

| エラー | 条件 |
|---|---|
| 階層超過 | 部署の深さが 10 を超える |
| 循環参照 | 親部署を自身の子孫に変更しようとした |
| 子部署あり | 子部署が存在する部署を削除しようとした |
| 部署不在 | 指定した部署または親部署が存在しない |

---

## 役職管理（`/positions`）

| メソッド | パス | 機能 |
|---|---|---|
| GET | `/positions` | 役職一覧（テーブル表示） |
| POST | `/positions` | 役職登録 |
| POST | `/positions/{id}/edit` | 役職更新 |
| POST | `/positions/{id}/delete` | 役職削除 |

### パラメータ

**登録・更新共通**

| パラメータ | 型 | 必須 | バリデーション | 説明 |
|---|---|---|---|---|
| name | String | ○ | `@NotBlank` `@Size(max=255)` | 役職名 |
| level | int | ○ | `@Min(1)` | レベル（大きいほど上位） |

### ビジネスルールエラー

| エラー | 条件 |
|---|---|
| 役職不在 | 指定した役職が存在しない |
