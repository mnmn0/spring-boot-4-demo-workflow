package app.ninjin.springboottemplate;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.core.domain.JavaClass;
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

  /** web adapter は port.out の Repository インターフェースをフィールド注入してはならない。 */
  @ArchTest
  static final ArchRule web_adapters_should_not_inject_port_out_repositories =
      noFields()
          .that()
          .areDeclaredInClassesThat()
          .resideInAPackage("..adapter.in.web..")
          .should()
          .haveRawType(
              JavaClass.Predicates.resideInAPackage("..port.out..")
                  .and(JavaClass.Predicates.simpleNameEndingWith("Repository")))
          .allowEmptyShould(true);

  /** auth パッケージ以外から SecurityContextHolder に直接アクセスしてはならない。 */
  @ArchTest
  static final ArchRule only_auth_should_access_security_context_holder =
      noClasses()
          .that()
          .resideOutsideOfPackage("..auth..")
          .should()
          .dependOnClassesThat()
          .haveFullyQualifiedName("org.springframework.security.core.context.SecurityContextHolder")
          .allowEmptyShould(true);

  /** Presenter は application/presenter/ 配下にのみ配置すること。 */
  @ArchTest
  static final ArchRule presenters_should_reside_in_application_presenter_package =
      com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes()
          .that()
          .haveSimpleNameEndingWith("Presenter")
          .should()
          .resideInAPackage("..application.presenter..")
          .allowEmptyShould(true);
}
