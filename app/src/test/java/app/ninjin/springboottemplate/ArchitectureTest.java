package app.ninjin.springboottemplate;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/**
 * ヘキサゴナルアーキテクチャの依存方向を検証するテスト。
 *
 * <p>モジュール境界の検証は {@link ModuleStructureTest}（Spring Modulith）が担う。 本テストはモジュール内部のレイヤー方向を検証する。
 *
 * <p>プロダクションコードを対象とし、テストクラスは解析対象外とする。テストは fixture 用途で境界を越える Repository を直接呼ぶことがあるため。
 */
@AnalyzeClasses(
    packages = "app.ninjin.springboottemplate",
    importOptions = ImportOption.DoNotIncludeTests.class)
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

  /**
   * UseCase の公開 API シグネチャに他モジュールのドメイン型が現れてはならない。
   *
   * <p>{@code ..application.port.in..} 配下（UseCase インターフェースと公開 DTO）は、自モジュール内外を問わず {@code ..domain..}
   * パッケージに依存してはならない。ドメイン型は {@code port.in.dto} パッケージの DTO で 置き換えて境界を守る。
   */
  @ArchTest
  static final ArchRule port_in_should_not_depend_on_domain_types =
      noClasses()
          .that()
          .resideInAPackage("..application.port.in..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..domain..");

  /**
   * UseCase の公開 API シグネチャに自モジュール内でも出力ポート型が現れてはならない。
   *
   * <p>{@code ..application.port.in..} 配下は {@code ..application.port.out..} に依存してはならない。 公開 DTO
   * と出力ポートの型（Reference 型など）が混在すると、モジュール境界に出力ポート都合のスキーマが漏れる。
   */
  @ArchTest
  static final ArchRule port_in_should_not_depend_on_port_out_types =
      noClasses()
          .that()
          .resideInAPackage("..application.port.in..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..application.port.out..");

  // ==================================================================================
  // モジュール内部実装への外部からの直接依存を禁止するルール群。
  //
  // Spring Modulith の @ApplicationModule(allowedDependencies) と重複する制約だが、
  // ArchUnit のルールとして明示することで、Spring コンテキストの起動を待たずに違反を
  // 検出でき、エラーメッセージも直接的になる。
  //
  // 公開面:
  //   - auth:          auth.api
  //   - organization:  organization.application.port.in (dto サブパッケージ含む)
  //   - user:          user.application.port.in
  //   - master:        master.application.port.in
  //   - application:   application.application.port.in + application.application.event
  //   - notification:  notification.application.port.in
  // ==================================================================================

  private static final DescribedPredicate<JavaClass> authInternals =
      resideInAPackage("..auth..").and(not(resideInAPackage("..auth.api..")));

  /** auth モジュールの内部実装（auth.api 以外）は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule auth_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("..auth..")
          .should()
          .dependOnClassesThat(authInternals);

  private static final DescribedPredicate<JavaClass> organizationInternals =
      resideInAnyPackage(
              "..organization.domain..", "..organization.adapter..", "..organization.application..")
          .and(not(resideInAPackage("..organization.application.port.in..")));

  /** organization モジュールの内部実装は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule organization_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("..organization..")
          .should()
          .dependOnClassesThat(organizationInternals);

  private static final DescribedPredicate<JavaClass> userInternals =
      resideInAnyPackage("..user.domain..", "..user.adapter..", "..user.application..")
          .and(not(resideInAPackage("..user.application.port.in..")));

  /** user モジュールの内部実装は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule user_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("..user..")
          .should()
          .dependOnClassesThat(userInternals);

  private static final DescribedPredicate<JavaClass> masterInternals =
      resideInAnyPackage("..master.domain..", "..master.adapter..", "..master.application..")
          .and(not(resideInAPackage("..master.application.port.in..")));

  /** master モジュールの内部実装は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule master_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("..master..")
          .should()
          .dependOnClassesThat(masterInternals);

  // application モジュールはトップレベル名も "application" のため、フルパッケージ名で指定する
  private static final DescribedPredicate<JavaClass> applicationModuleInternals =
      resideInAnyPackage(
              "app.ninjin.springboottemplate.application.domain..",
              "app.ninjin.springboottemplate.application.adapter..",
              "app.ninjin.springboottemplate.application.application..")
          .and(
              not(
                  resideInAnyPackage(
                      "app.ninjin.springboottemplate.application.application.port.in..",
                      "app.ninjin.springboottemplate.application.application.event..")));

  /** application モジュールの内部実装は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule application_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("app.ninjin.springboottemplate.application..")
          .should()
          .dependOnClassesThat(applicationModuleInternals);

  private static final DescribedPredicate<JavaClass> notificationInternals =
      resideInAnyPackage(
              "..notification.domain..", "..notification.adapter..", "..notification.application..")
          .and(not(resideInAPackage("..notification.application.port.in..")));

  /** notification モジュールの内部実装は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule notification_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("..notification..")
          .should()
          .dependOnClassesThat(notificationInternals);
}
