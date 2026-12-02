# CLAUDE.md

このプロジェクトの Spring Boot アプリに関するガイダンス。

## Stack

- **Java 25**, Spring Boot 4.0.5, Gradle
- **Database**: PostgreSQL / MyBatis / Flyway
- **Web**: Spring MVC / Thymeleaf / Spring Security
- **Modulith**: Spring Modulith（モジュール境界の強制）
- **Null safety**: JSpecify + NullAway（コンパイル時 Null 安全）
- **Testing**: JUnit 5, Testcontainers, ArchUnit, RestTestClient
- **Code quality**: Spotless（フォーマット）、JaCoCo（カバレッジ）、OWASP Dependency-Check
- **Local infra**: `spring-boot-docker-compose` が `compose.yaml`（PostgreSQL）をアプリ起動時に自動起動

## Architecture

Spring Modulith による **6 モジュール構成**。モジュール間の依存は UseCase インターフェースまたは Reference Repository 経由で疎結合を保つ。

| モジュール | 内部構造 | 説明 |
|---|---|---|
| `auth` | Flat | 認証（Spring Security + マジックリンク / パスワードレス） |
| `organization` | Hexagonal | 組織管理（部署・役職） |
| `user` | Hexagonal | ユーザー管理 |
| `master` | Hexagonal | ワークフロー定義（申請種別・フォーム・承認ルート） |
| `application` | Hexagonal | ワークフロー実行（申請・承認・代理承認） |
| `notification` | Hexagonal | 通知（ワークフローイベント駆動のアプリ内通知） |

### Hexagonal モジュールの内部構造

```
<module>/
  domain/                     ドメインモデル（Record）・例外
  application/
    port/in/                  駆動ポート（*UseCase インターフェース）
    port/in/dto/              公開 DTO（モジュール外へ返す型）
    port/out/                 被駆動ポート（*Repository インターフェース）
    *Service.java             ビジネスロジック実装
  adapter/
    in/web/                   Controller・*Command
    out/persistence/          MyBatis*Repository・*Mapper・*Row
```

`port/in/` と `port/in/dto/` の両方に `@NamedInterface("api")` を付与して「api」名義で公開する。UseCase の戻り値・引数はドメイン型（`domain.*`）や出力ポート型（`port.out.*`）を避け、`port/in/dto/` の DTO のみを使う。

### Flat モジュールの内部構造（auth）

```
<module>/
  api/                        他モジュールに公開するクラス（@NamedInterface("api")）
  *.java                      モジュール内部実装（全クラスをフラットに配置）
```

他モジュールは `auth.api` のみ参照可能で、`auth` 直下のクラスは内部実装として隠蔽する。

詳細は `docs/docs/architecture/package-structure.md` を参照。

### 命名ルール

- Controller の入力 DTO は `Command`（`Request` は使わない）
- DB 行マッピングは `Row`（例: `ApplicationRow`）
- 駆動ポートは `*UseCase`、被駆動ポートは `*Repository`
- MyBatis 永続化実装は `MyBatis*Repository`

### その他

- 新規パッケージは `package-info.java` に `@NullMarked` を付ける（サブパッケージには引き継がれない）
- Virtual Threads：`spring.threads.virtual.enabled: true` — Virtual Thread をプールしない
- Jackson 3：`tools.jackson` パッケージ / `JsonMapper` を使う（`ObjectMapper` は非推奨）
- `RestTemplate` は非推奨 → `RestClient` または `@HttpExchange` + `@ImportHttpServices`
- `org.springframework.lang.Nullable` は非推奨（Spring 7+）→ `org.jspecify.annotations.Nullable` を使う
