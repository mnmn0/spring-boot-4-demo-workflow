---
sidebar_position: 1
---

# 環境構成

## 環境一覧

| 環境名 | 用途 | DB |
|---|---|---|
| local | ローカル開発 | Docker Compose (PostgreSQL) |
| staging | 結合テスト・受け入れテスト | 専用PostgreSQL |
| production | 本番 | 専用PostgreSQL |

## 環境別設定の切り替え

Spring Profile で管理する。プロファイルは環境変数で指定する。

```
SPRING_PROFILES_ACTIVE=production
```

ローカル開発はデフォルトで `local` プロファイル（`application.yaml` で設定済み）。

## 環境変数一覧

アプリケーション起動に必要な環境変数。ローカル開発は Docker Compose 連携のため不要。

| 変数名 | 説明 | 例 |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | 有効にするSpringプロファイル | `production` |
| `SPRING_DATASOURCE_URL` | DBのJDBC URL | `jdbc:postgresql://host:5432/db` |
| `SPRING_DATASOURCE_USERNAME` | DBユーザー名 | `myuser` |
| `SPRING_DATASOURCE_PASSWORD` | DBパスワード | `secret` |
| `SERVER_PORT` | 起動ポート（デフォルト: 8080） | `8080` |

## インフラ構成図

```mermaid
graph TD
    subgraph local[ローカル開発]
        LocalApp[Spring Boot]
        LocalDB[(PostgreSQL\nDocker Compose)]
        LocalApp --> LocalDB
    end

    subgraph staging[Staging]
        StagingApp[Spring Boot]
        StagingDB[(PostgreSQL)]
        StagingApp --> StagingDB
    end

    subgraph production[Production]
        ProdApp[Spring Boot]
        ProdDB[(PostgreSQL)]
        ProdApp --> ProdDB
    end
```
