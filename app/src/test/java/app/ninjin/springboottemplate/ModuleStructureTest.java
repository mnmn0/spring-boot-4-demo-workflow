package app.ninjin.springboottemplate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModuleStructureTest {

  ApplicationModules modules = ApplicationModules.of(SpringBootTemplateApplication.class);

  @Test
  @DisplayName("モジュール構造が正しく保たれていること")
  void verifyModularStructure() {
    modules.verify();
  }
}
