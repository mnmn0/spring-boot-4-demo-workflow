package app.ninjin.springboottemplate;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * ヘキサゴナルアーキテクチャの依存方向を検証するテスト。
 *
 * <p>モジュール境界の検証は {@link ModuleStructureTest}（Spring Modulith）が担う。 本テストはモジュール内部のレイヤー方向を検証する。
 */
@AnalyzeClasses(packages = "app.ninjin.springboottemplate")
class ArchitectureTest {

  /** domain パッケージは Spring / MyBatis / Web フレームワークに依存してはならない。 */
  @ArchTest
  static final ArchRule domain_should_not_depend_on_frameworks =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework..",
              "org.apache.ibatis..",
              "jakarta.servlet..",
              "jakarta.validation..");

  /** domain パッケージは adapter パッケージに依存してはならない。 */
  @ArchTest
  static final ArchRule domain_must_not_depend_on_adapters =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter..");

  /** application 層（adapter 以外）は adapter に依存してはならない。 */
  @ArchTest
  static final ArchRule application_layer_must_not_depend_on_adapters =
      noClasses()
          .that()
          .resideInAPackage("..application..")
          .and()
          .resideOutsideOfPackage("..adapter..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter..");

  /** adapter.in は adapter.out に依存してはならない。 */
  @ArchTest
  static final ArchRule adapter_in_must_not_depend_on_adapter_out =
      noClasses()
          .that()
          .resideInAPackage("..adapter.in..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter.out..");

  /** adapter.out は adapter.in に依存してはならない。 */
  @ArchTest
  static final ArchRule adapter_out_must_not_depend_on_adapter_in =
      noClasses()
          .that()
          .resideInAPackage("..adapter.out..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter.in..");
}
