---
paths:
  - "app/src/main/java/**/*.java"
---

# Java / Spring Boot コーディングルール

## 型推論

- **プロダクトコードで `var` は使用禁止**。明示的な型宣言を使うこと
- テストコードでは `var` を使用してよい

## メッセージ管理

- UI に表示するメッセージはリテラル文字列で管理しない
- `messages.properties` にメッセージキーとテンプレートを定義し、`MessageSource` 経由で取得する
- 例外の `getMessage()` を直接 UI に表示しない

## Null 安全性：JSpecify + NullAway

### 基本方針

- すべてのパッケージは `package-info.java` に `@NullMarked` を付ける
- `@NullMarked` が付いたパッケージ内では、**すべての型はデフォルトで non-null**
- `null` になりえる型には明示的に `@Nullable` を付ける
- `@NonNull` は基本的に使わない（`@NullMarked` 配下ではデフォルトが non-null）
- `org.springframework.lang.Nullable` は Spring Framework 7 で非推奨 → **`org.jspecify.annotations.Nullable` を使うこと**

### 新規パッケージ

必ず `package-info.java` を作成する：

```java
@NullMarked
package app.ninjin.springboottemplate.your.package;

import org.jspecify.annotations.NullMarked;
```

> `@NullMarked` はサブパッケージに自動適用されない。各パッケージに個別に設定する。

### `@Nullable` の使い方

```java
public @Nullable String findName(Long id) { ... }
public void process(@Nullable String value) { ... }
private @Nullable String cachedResult;
```

### `@NullUnmarked`

ビジネスロジックを持たないエンティティ・DTO など、Null チェックが煩雑になるクラスに使う：

```java
@NullUnmarked
public class UserEntity { ... }
```

### オーバーライド時のルール

- 戻り値：親が non-null を返す場合、サブクラスで `@Nullable` にしてはいけない（LSP 違反）
- 引数：親が `@Nullable` を受け取る場合、サブクラスでも `@Nullable` を維持する

### Lombok との連携

`@Builder` を使うクラスはすべてのフィールドに nullability を明示する：

```java
// OK
@Builder
public class UserCommand {
    private String name;            // non-null（デフォルト）
    private @Nullable String email; // null になりえる
}
```

### コレクションは null より空を返す

```java
// OK
public List<User> findAll() {
    return Collections.emptyList();
}
```

- `List`・`Set`・`Map` の戻り値は原則 `@Nullable` にしない

### MyBatis Mapper の戻り値

`selectOne` 相当のメソッドは見つからないと `null` を返すため `@Nullable` を付ける：

```java
public interface UserMapper {
    @Nullable User findById(Long id);   // @Nullable 必須
    List<User> findAll();               // 空リストで返るので不要
}
```

### Spring MVC の引数

`required = false` の `@RequestParam` / `@RequestHeader` は `@Nullable` を併記する：

```java
public String search(@RequestParam(required = false) @Nullable String keyword) { ... }
```

### Optional と `@Nullable` の使い分け

| 用途 | 推奨 |
|---|---|
| メソッドの戻り値（Repository・Service 層） | `Optional<T>` |
| メソッドの引数 | `@Nullable T` |
| フィールド | `@Nullable T` |

---

## 依存性注入（DI）

- コンストラクタインジェクションを使う（`@Autowired` は使わない）
- **Lombok `@RequiredArgsConstructor` でコンストラクタを省略する**（手書きのコンストラクタは書かない）
- 依存が 1 つでも `@RequiredArgsConstructor` を使い、一貫性を保つ

```java
@Service
@RequiredArgsConstructor
class UserService {
    private final UserMapper userMapper;  // Lombok が自動でコンストラクタ生成
}
```

---

## Javadoc

- **すべての public / package-private クラスに Javadoc を付ける**
- メソッドレベルの Javadoc は public API や `@Override` で意図が不明な場合に付ける
- `private` メソッドは原則追加しない
- 抽出したいロジックがある場合は、まず package-private な別クラスや値オブジェクトへ切り出せないか検討する
- どうしても `private` メソッドが必要な場合は、その理由が明確であること
- 例外的に `private` メソッドを追加した場合は Javadoc を付ける
- その場合も、コメントでごまかさず、まずメソッド名・引数・分割で意図が伝わる形に直す
- `@param` / `@return` / `@throws` は必要に応じて記載する
- 自明な getter / setter には不要

---

## Jackson 3

Spring Boot 4 からパッケージ名が変わった：

| 項目 | Jackson 2 | Jackson 3 |
|---|---|---|
| パッケージ | `com.fasterxml.jackson` | `tools.jackson` |
| JSON マッパー | `ObjectMapper` | `JsonMapper`（推奨） |
| 例外 | チェック例外 | **非チェック例外** |

```java
import tools.jackson.databind.json.JsonMapper;

// 例外キャッチ不要
return jsonMapper.readValue(json, Message.class);
```

---

## HTTP クライアント

`RestTemplate` は非推奨 → `RestClient` または `@HttpExchange` を使う：

```java
@Bean
RestClient restClient(RestClient.Builder builder) {
    return builder.baseUrl("https://api.example.com").build();
}
```

繰り返し呼ぶ外部 API は `@HttpExchange` インターフェースで定義し、`@ImportHttpServices` でグループ管理する：

```java
@HttpExchange
public interface UserClient {
    @GetExchange("/users/{id}")
    User getUser(@PathVariable Long id);
}

@Configuration(proxyBeanMethods = false)
@ImportHttpServices(group = "external-api", types = { UserClient.class })
class HttpClientConfig {}
```

```yaml
spring:
  http:
    serviceclient:
      external-api:
        base-url: https://api.example.com
        read-timeout: 5s
```

---

## Virtual Thread

```yaml
spring:
  threads:
    virtual:
      enabled: true
```

### やってはいけないこと

- **Virtual Thread をプールしない**：生成コストが低いため `ExecutorService` でキャッシュするのは誤り。同時数を制限したい場合は `Semaphore` を使う
- **CPU バウンド処理に使わない**
- **重いオブジェクトを `ThreadLocal` に入れない**：ヒープが枯渇する。プール + `Semaphore` で管理する

### `ScopedValue`（Java 25 推奨）

```java
static final ScopedValue<User> CURRENT_USER = ScopedValue.newInstance();

ScopedValue.where(CURRENT_USER, user).run(() -> {
    service.doSomething();
});
```

### DB 接続プールの調整

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 200
server:
  tomcat:
    max-connections: 1000
```

---

## レジリエンス（@Retryable / @ConcurrencyLimit）

Spring Framework 7 からリトライ機能がコアに統合された。`@SpringBootApplication` に `@EnableResilientMethods` を付ける。

```java
@Retryable(
    includes = { ConnectionTimeoutException.class },
    maxRetries = 3,
    delayString = "1000ms",
    multiplier = 2  // 指数バックオフ: 1s → 2s → 4s
)
public ResponseEntity<Dto> callExternalApi() { ... }
```

```java
@ConcurrencyLimit(limit = 3)
public void checkout() { ... }
```

- **リトライ対象の処理は必ず冪等にすること**
- リトライしても無意味な例外（SQL文法エラー、認証エラー、404）は `excludes` で除外する

---

## API バージョニング

```yaml
spring:
  mvc:
    apiversion:
      default: "1.0"
      supported: "1.0,2.0"
      use:
        header: X-Api-Version
```

```java
@GetMapping(path = "/messages", version = "1.0")
public List<Message> getMessages() { ... }

@GetMapping(path = "/messages", version = "2.0")
public Map<String, Object> getMessagesV2() { ... }
```

---

## バリデーション

```java
// @RequestBody
@PostMapping("/users")
public User create(@RequestBody @Valid CreateUserRequest request) { ... }

// @RequestParam
@GetMapping("/users")
public List<User> search(@RequestParam @Length(min = 1, max = 50) String name) { ... }
```

- エラーハンドリングは `@RestControllerAdvice` で一元化する
- スタックトレースをレスポンスに含めない
- エラーメッセージは `ValidationMessages.properties` に集約する

---

## ロギング

```yaml
logging:
  structured:
    format:
      console: ecs
```

リクエスト ID は MDC で付与する：

```java
@Component
public class RequestIdFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        try (var ignored = MDC.putCloseable("request_id", UUID.randomUUID().toString())) {
            chain.doFilter(req, res);
        }
    }
}
```

---

## ローカル開発環境

`spring-boot-docker-compose` により、アプリ起動時に `compose.yaml` のミドルウェアが自動起動する。DB 接続情報を `application.yaml` に書く必要はない。

外部システムとの連携はインターフェースで抽象化し、プロファイルで実装を切り替える：

```java
@Component @Profile("local")
public class MockExternalService implements ExternalService { ... }

@Component @Profile("production")
public class RealExternalService implements ExternalService { ... }
```

**ゴール：`git clone` → IDE 起動だけで開発が始められる状態を維持すること。**

---

## テスト容易性を高めるコード設計

テストが書きにくいと感じたら、コード設計の見直しサイン。

- **1メソッドはバリデーション・計算・永続化のいずれか1つのみを担う**（複数混在するとモックが爆発する）
- **コンストラクタの引数（依存）が3つを超えたらクラス分割を検討する**
- **DB アクセスなしで完結する計算ロジックを純粋メソッドに分離する**（モックなしで高速にテストできる）
- `Optional.get()` を使わない → `.orElseThrow(() -> new AppException("..."))` で明示的なメッセージを付ける
- 同一メソッド内で同じクエリを複数回呼ばない（N+1 問題 + モック設定の複雑化を防ぐ）

---

## その他

- **springdoc-openapi**：Spring Boot 4（Spring 7）対応の安定版は未リリース。利用可能になった時点で導入する。
