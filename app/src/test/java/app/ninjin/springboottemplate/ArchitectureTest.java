package app.ninjin.springboottemplate;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * ヘキサゴナルアーキテクチャの依存方向を検証するテスト。
 *
 * <p>対象: organization, master, application モジュール（ヘキサゴナル構造）。 user および auth はフラット構造のため、これらのルールの対象外。
 *
 * <p>モジュール境界の検証は {@link ModuleStructureTest}（Spring Modulith）が担う。
 */
@AnalyzeClasses(packages = "app.ninjin.springboottemplate")
class ArchitectureTest {

  /** domain パッケージは adapter パッケージに依存してはならない。 */
  @ArchTest
  static final ArchRule domain_must_not_depend_on_adapters =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter..");

  /** adapter.in.web は adapter.out.persistence に依存してはならない。 */
  @ArchTest
  static final ArchRule web_adapter_must_not_depend_on_persistence_adapter =
      noClasses()
          .that()
          .resideInAPackage("..adapter.in.web..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter.out.persistence..");

  /** application.port.in（ユースケースインターフェース）は adapter に依存してはならない。 */
  @ArchTest
  static final ArchRule input_ports_must_not_depend_on_adapters =
      noClasses()
          .that()
          .resideInAPackage("..application.port.in..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter..");
}
