package app.ninjin.springboottemplate;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ソースツリーの衛生状態を検証するテスト。
 *
 * <p>ブレース展開の失敗で生まれる `{port` や `{port/in}` のような壊れたディレクトリ名、 生成物置き場に紛れ込んだ中間ファイルの残骸を検出する。
 */
class SourceTreeHygieneTest {

  @Test
  @DisplayName("ソースツリーにブレース展開の残骸ディレクトリが存在しないこと")
  void sourceTreeHasNoBraceExpansionLeftovers() throws IOException {
    Path projectRoot = Paths.get("").toAbsolutePath();
    List<Path> sourceRoots =
        List.of(
            projectRoot.resolve("src/main/java"),
            projectRoot.resolve("src/main/resources"),
            projectRoot.resolve("src/test/java"));

    List<Path> offenders =
        sourceRoots.stream()
            .filter(Files::exists)
            .flatMap(SourceTreeHygieneTest::walkSafely)
            .filter(p -> containsBrace(p.getFileName().toString()))
            .toList();

    assertThat(offenders)
        .as(
            "壊れたディレクトリ名（ブレース展開の残骸）が残っています。\n"
                + "シェルでブレース展開が失敗した結果 `{port` や `{port/in}` のようなディレクトリが生成された可能性があります。\n"
                + "物理的に削除してください。")
        .isEmpty();
  }

  private static Stream<Path> walkSafely(Path root) {
    try {
      return Files.walk(root);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private static boolean containsBrace(String name) {
    return name.contains("{") || name.contains("}");
  }
}
