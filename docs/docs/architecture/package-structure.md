---
sidebar_position: 2
---

# パッケージ構成

## ディレクトリ構成

```
app/src/main/java/app/ninjin/springboottemplate/
├── controller/       # Spring MVC コントローラ
├── service/          # ビジネスロジック
├── mapper/           # MyBatis マッパーインターフェース
├── entity/           # DBテーブルに対応するエンティティ
├── dto/              # リクエスト/レスポンス DTO
├── config/           # Spring の設定クラス
├── exception/        # カスタム例外クラス
└── package-info.java # @NullMarked 宣言

app/src/main/resources/
├── application.yaml           # アプリケーション設定
├── db/migration/              # Flyway マイグレーションファイル
│   └── V1__create_tables.sql
└── mapper/                    # MyBatis XMLマッパー（任意）

app/src/test/java/app/ninjin/springboottemplate/
├── controller/                # @WebMvcTest
├── service/                   # POJO + Mockito
└── mapper/                    # @SpringBootTest + Testcontainers
```

## 命名規則

| 種類 | 接尾辞 | 例 |
|---|---|---|
| コントローラ | `Controller` | `UserController` |
| サービス | `Service` | `UserService` |
| マッパー | `Mapper` | `UserMapper` |
| エンティティ | `Entity` | `UserEntity` |
| リクエストDTO | `Request` | `CreateUserRequest` |
| レスポンスDTO | `Response` | `UserResponse` |
| カスタム例外 | `Exception` | `UserNotFoundException` |

## パッケージへの @NullMarked 追加

新しいパッケージを追加するときは必ず `package-info.java` を作成する。

```java
@NullMarked
package app.ninjin.springboottemplate.your.package;

import org.jspecify.annotations.NullMarked;
```
