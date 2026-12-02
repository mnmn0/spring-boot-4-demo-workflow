---
paths:
  - "app/src/test/**/*.java"
---

# Java テストコーディングルール

## テストコードの NullAway

テストコードは NullAway の対象外。`build.gradle` で `compileTestJava` の errorprone を無効化済み。

---

## テストの命名規約

- クラス名：`{テスト対象クラス名}Test`
- メソッド名：スネークケースで意図が伝わる名前
- `@DisplayName`：日本語で「〜の場合、〜になること」の形式

```java
@Test
@DisplayName("IDが存在しない場合、空を返すこと")
void findById_returns_empty_when_not_found() { ... }
```

---

## テスト設計の3軸

テストを設計する前に以下を明確にする：

1. **何を検証するか** — どんなバグを検出したいか
2. **いつ検出するか** — 早く検出するほど修正コストが低い
3. **スコープはどこか** — 何を動かし、何をモックするか

---

## アーキテクチャ層別のテスト方針

### Controller 層（`@WebMvcTest`）

HTTP の入出力（リクエスト・レスポンス）を検証する。ビジネスロジックはここでテストしない。

```java
@WebMvcTest(UserController.class)
class UserControllerTest {
    @Autowired MockMvc mockMvc;
    @MockitoBean UserService userService;

    @Test
    void getUser_shouldReturn200() throws Exception {
        given(userService.findById(1L)).willReturn(new UserDto(...));
        mockMvc.perform(get("/users/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Alice"));
    }
}
```

> `@WebMvcTest` は Auto Configuration の一部が無効化されるため、Security 設定などで本番と差異が出やすい。迷ったら `@SpringBootTest` に統一する。

### Service 層（POJO + Mockito）

ビジネスロジックに注力する。Spring コンテキスト不要。

```java
@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock UserRepository userRepository;
    @InjectMocks UserService userService;

    @Test
    void findById_shouldThrowWhenNotFound() {
        given(userRepository.findById(99L)).willReturn(Optional.empty());
        assertThatThrownBy(() -> userService.findById(99L))
            .isInstanceOf(UserNotFoundException.class);
    }
}
```

- **偶有的複雑性（DBの挙動・HTTP通信など）は Service 層でテストしない**

### Repository 層（`@SpringBootTest` + 実DB）

DDL・DB制約・トランザクションの挙動を検証する。

```java
@SpringBootTest
@Transactional
class UserRepositoryTest {
    @Autowired UserRepository userRepository;

    @Test
    void save_shouldPersistUser() {
        var user = new User("Alice");
        var saved = userRepository.save(user);
        assertThat(saved.getId()).isNotNull();
    }
}
```

- 実DB（Testcontainers または Docker Compose 連携）を使う。DDL や制約の挙動はモックでは確かめられないため
- `@Transactional` でテストごとにロールバックしてデータを独立させる

### 外部通信（`MockRestServiceServer` または Testcontainers）

| 方法 | 速度 | 現実性 | 用途 |
|---|---|---|---|
| `MockRestServiceServer` | 速い | 中 | JSON変換・エラーハンドラの検証 |
| Testcontainers（WireMock等） | 遅い | 高 | 実通信を含む検証 |

### `@SpringBootTest` に統一する判断基準

迷ったら `@SpringBootTest` に統一する（Auto Configuration の差異によるバグを防ぐ）。

---

## RestTestClient

`MockMvc` の後継。Spring Framework 7 から利用可能。

```java
// 推奨: MockMvc と統合
@WebMvcTest(MessageController.class)
class MessageControllerTest {
    @Autowired MockMvc mockMvc;
    RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindTo(mockMvc).build();
    }

    @Test
    void getMessages() {
        client.get().uri("/messages")
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$[0].text").isEqualTo("Hello!");
    }
}
```

| 方式 | 軽量度 | 統合度 | 用途 |
|---|---|---|---|
| `bindToController` | ★★★★★ | ★☆☆☆☆ | 単体テスト |
| `bindTo(mockMvc)` | ★★★★☆ | ★★★☆☆ | 結合テスト（推奨） |
| `bindToApplicationContext` | ★★☆☆☆ | ★★★★☆ | DI 込み結合テスト |
| `bindToServer` | ★☆☆☆☆ | ★★★★★ | E2E テスト |

---

## private メソッドのテスト方針

`private` を直接テストしたい場合は、ロジックを別クラスに切り出すか `package-private` に変更する。

- リフレクションで `private` メソッドにアクセスしない。テストが実装の内部構造に結び付き、リファクタリングのたびに壊れるため
- `private` メソッドを増やして対応するのではなく、まず責務分割で解決する
- テストしたいロジックが `private` になっているなら設計を見直すサイン

---

## モック戦略

「小さなモック（メソッド単位）」より「大きなモック（層単位）」を優先する：

```java
// 推奨: 層の境界（Repository 全体）でモック
@Mock UserRepository userRepository;
```

- モックは「層の境界」に置く（Controller→Service、Service→Repository）
- モックが多くなってきたら、テスト対象クラスの責務が大きすぎるサイン

---

## テストの独立性

- 各テストは他のテストの実行順序に依存してはいけない
- DB を使うテストは `@Transactional` でロールバックするか、テストごとにデータをクリーンアップする
- テスト間で共有する状態（`static` フィールド等）は持たない

---

## Testcontainers Reusable Containers（ローカル開発の高速化）

`~/.testcontainers.properties`（各開発者のホームディレクトリ）:

```properties
testcontainers.reuse.enable=true
```

コード側:

```java
@Container
static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17")
    .withReuse(true);
```

- **CI 環境では使わない**（ローカル開発専用）
- `.stop()` や try-with-resources での停止を使わない（再利用されなくなる）

---

## ArchUnit によるアーキテクチャ検証

`ArchitectureTest.java` は実際の package 構成に効くルールで維持する。

- `adapter.in` は `application.port.in` と表示補助用コンポーネント以外へ直接依存させない
- `domain` は Spring / Web / MyBatis に依存させない
- `adapter.out` は `adapter.in` に依存させない
- 旧来の `service` / `repository` / `controller` 命名だけを前提にしたルールで満足しない

構造変更時は、ArchUnit のルール自体がまだ有効かを見直す。
