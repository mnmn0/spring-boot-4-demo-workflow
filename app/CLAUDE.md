# CLAUDE.md

このプロジェクトの Spring Boot アプリに関するガイダンス。

## Stack

- **Java 25**, Spring Boot 4.0.4, Gradle
- **Database**: PostgreSQL / MyBatis / Flyway
- **Web**: Spring MVC / Thymeleaf / Spring Security
- **Null safety**: JSpecify + NullAway（コンパイル時 Null 安全）
- **Testing**: JUnit 5, Testcontainers, ArchUnit, RestTestClient
- **Code quality**: Spotless（フォーマット）、JaCoCo（カバレッジ）、OWASP Dependency-Check
- **Local infra**: `spring-boot-docker-compose` が `compose.yaml`（PostgreSQL）をアプリ起動時に自動起動

## Architecture

レイヤードアーキテクチャ：Controller → Service → Repository (MyBatis Mapper)

- 新規パッケージは `package-info.java` に `@NullMarked` を必ず付ける
- Virtual Threads：`spring.threads.virtual.enabled: true` — Virtual Thread をプールしない
- Jackson 3：`tools.jackson` パッケージ / `JsonMapper` を使う（`ObjectMapper` は非推奨）
- `RestTemplate` は非推奨 → `RestClient` または `@HttpExchange` + `@ImportHttpServices`
- `org.springframework.lang.Nullable` は非推奨（Spring 7+）→ `org.jspecify.annotations.Nullable` を使う
