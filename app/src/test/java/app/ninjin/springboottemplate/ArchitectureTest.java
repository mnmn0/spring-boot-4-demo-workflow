package app.ninjin.springboottemplate;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

/**
 * ヘキサゴナル / Flat アーキテクチャの依存方向と配置を検証する ArchUnit テスト。
 *
 * <h2>Modulith との役割分担</h2>
 *
 * <ul>
 *   <li>{@link ModuleStructureTest} が {@code ApplicationModules.verify()} により <b>モジュール間境界</b>
 *       （{@code @ApplicationModule(allowedDependencies)} / {@code @NamedInterface}）を唯一の真実として検証する。
 *   <li>本テストは <b>モジュール内部のレイヤー方向</b>（domain / application / adapter.in / adapter.out / port.in /
 *       port.out）と、Spring stereotype の配置を検証する。
 *   <li>セクション 7 のモジュール内部隠蔽ルールは Modulith と一部重複するが、ArchUnit
 *       側で違反クラスを直接示すエラーメッセージを得ることを目的として残す（Modulith 側より違反発生箇所が明確になる）。
 * </ul>
 *
 * <p>プロダクションコードを対象とし、テストクラスは解析対象外とする。テストは fixture 用途で境界を越えて Repository を直接呼ぶことがあるため。
 *
 * <p><b>{@code application} モジュールの命名衝突について</b>：トップレベルのモジュール名も {@code application}、ヘキサゴナル層名も {@code
 * application} のため、{@code ..application..} ワイルドカードでは両方にヒットしてしまう。本テストでは application 層を指す述語は FQN で 5
 * つのモジュールを明示列挙して曖昧さを排除する。
 */
@AnalyzeClasses(
    packages = "app.ninjin.springboottemplate",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  /**
   * application 層（ヘキサゴナル 5 モジュールの {@code {module}/application/} 配下）を FQN で列挙した配列。
   *
   * <p>{@code ..application..} ワイルドカードは {@code application} モジュール自身と衝突するため、アプリケーション層を狙う述語では本定数を使う。
   */
  private static final String[] APPLICATION_LAYER_PACKAGES = {
    "app.ninjin.springboottemplate.organization.application..",
    "app.ninjin.springboottemplate.user.application..",
    "app.ninjin.springboottemplate.master.application..",
    "app.ninjin.springboottemplate.application.application..",
    "app.ninjin.springboottemplate.notification.application..",
  };

  // ==================================================================================
  // Section 1: Domain 層の純度
  //
  // domain は JDK と JSpecify annotation にのみ依存する「純粋な」レイヤーとして固定する。
  // Spring / MyBatis / Web / adapter / application に対する依存を一切禁止する。
  // ==================================================================================

  /** domain パッケージは Spring / MyBatis / Servlet / Validation フレームワークに依存してはならない。 */
  @ArchTest
  static final ArchRule domain_must_not_depend_on_frameworks =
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

  /** domain パッケージは application 層に依存してはならない（domain は application の知識を持たない）。 */
  @ArchTest
  static final ArchRule domain_must_not_depend_on_application =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(APPLICATION_LAYER_PACKAGES);

  // ==================================================================================
  // Section 2: Application 層の境界
  //
  // application 層（port.in / port.out / *Service.java / event）は domain と port.out のみを
  // 経由してデータを扱い、Web フレームワーク実装や adapter 実装には依存しない。
  // ==================================================================================

  /** application 層は adapter に依存してはならない。 */
  @ArchTest
  static final ArchRule application_layer_must_not_depend_on_adapters =
      noClasses()
          .that()
          .resideInAnyPackage(APPLICATION_LAYER_PACKAGES)
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter..");

  /** application 層は Web / Servlet フレームワークに依存してはならない（Spring MVC は adapter.in.web 専用）。 */
  @ArchTest
  static final ArchRule application_layer_must_not_depend_on_web =
      noClasses()
          .that()
          .resideInAnyPackage(APPLICATION_LAYER_PACKAGES)
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework.web..", "org.springframework.ui..", "jakarta.servlet..");

  // ==================================================================================
  // Section 3: Adapter 境界
  //
  // adapter.in と adapter.out は互いに参照しない。adapter.in は port.in（UseCase）経由でのみ
  // application 層を呼び出し、port.out / adapter.out には直接触れない。
  //
  // adapter.in.events（notification モジュールのイベントリスナー）も ..adapter.in.. の
  // サブパッケージなので、このセクションのルールですべて自動的にカバーされる。
  // ==================================================================================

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

  /**
   * adapter.out は Web / Servlet フレームワークに依存してはならない。
   *
   * <p>永続化・外部 API 呼び出しなどの出力アダプタが Controller / Servlet API / UI コンポーネントを参照することは設計崩れ。 Spring MVC は
   * adapter.in.web 専用。
   */
  @ArchTest
  static final ArchRule adapter_out_must_not_depend_on_web_layer =
      noClasses()
          .that()
          .resideInAPackage("..adapter.out..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework.web..", "org.springframework.ui..", "jakarta.servlet..");

  /**
   * adapter.in は port.out（出力ポート）に一切依存してはならない。
   *
   * <p>Controller / Listener は UseCase インターフェース（port.in）のみを呼び出し、Repository などの出力ポート実装詳細を知らない。
   */
  @ArchTest
  static final ArchRule adapter_in_must_not_depend_on_port_out =
      noClasses()
          .that()
          .resideInAPackage("..adapter.in..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..application.port.out..");

  // ==================================================================================
  // Section 4: port.in の公開 API 純度
  //
  // port.in（UseCase インターフェースと公開 DTO）はモジュール外に露出する境界面。
  // ドメイン型や port.out 型がこの境界に漏れてはならない。
  // ==================================================================================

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
  // Section 5: Spring stereotype の配置
  //
  // @Controller / @Service / @Repository が貼られたクラスは、そのアノテーションが想定する
  // レイヤーに物理配置されていなければならない。auth は Flat モジュールのため例外扱いとする。
  //
  // areMetaAnnotatedWith() は meta-annotation 経由と直接付与の両方を true と判定するため、
  // @RestController（@Controller を meta-annotation で持つ）も @Controller 一本で捕捉できる。
  // ==================================================================================

  /** {@code @Controller} / {@code @RestController} は adapter.in.web か auth（Flat モジュール）に配置する。 */
  @ArchTest
  static final ArchRule controllers_must_reside_in_adapter_in_web_or_auth =
      classes()
          .that()
          .areMetaAnnotatedWith(Controller.class)
          .should()
          .resideInAnyPackage("..adapter.in.web..", "..auth..");

  /** {@code @Service} は各モジュールの application 層か auth（Flat モジュール）に配置する。 */
  @ArchTest
  static final ArchRule services_must_reside_in_application_layer_or_auth =
      classes()
          .that()
          .areMetaAnnotatedWith(Service.class)
          .should()
          .resideInAnyPackage(
              "app.ninjin.springboottemplate.organization.application..",
              "app.ninjin.springboottemplate.user.application..",
              "app.ninjin.springboottemplate.master.application..",
              "app.ninjin.springboottemplate.application.application..",
              "app.ninjin.springboottemplate.notification.application..",
              "..auth..");

  /**
   * {@code @Repository} / MyBatis {@code @Mapper} は adapter.out.persistence か auth（Flat
   * モジュール）に配置する。
   */
  @ArchTest
  static final ArchRule repositories_and_mappers_must_reside_in_adapter_out_or_auth =
      classes()
          .that()
          .areMetaAnnotatedWith(Repository.class)
          .or()
          .areAnnotatedWith(Mapper.class)
          .should()
          .resideInAnyPackage("..adapter.out.persistence..", "..auth..");

  // ==================================================================================
  // Section 6: Security アクセス制限
  //
  // SecurityContextHolder は auth モジュール内部の実装詳細として隠蔽する。
  // 他モジュールは auth.api の AuthenticatedUserHolder 経由でユーザーを解決する。
  // ==================================================================================

  /** auth モジュール外から {@code SecurityContextHolder} に直接アクセスしてはならない。 */
  @ArchTest
  static final ArchRule only_auth_should_access_security_context_holder =
      noClasses()
          .that()
          .resideOutsideOfPackages("..auth..")
          .should()
          .dependOnClassesThat()
          .haveFullyQualifiedName(
              "org.springframework.security.core.context.SecurityContextHolder");

  // ==================================================================================
  // Section 7: モジュール内部実装への外部からの直接依存を禁止
  //
  // Spring Modulith の @ApplicationModule(allowedDependencies) と @NamedInterface が
  // 同じ制約を検証するが、ArchUnit 側でも明示することで違反メッセージに違反元クラス名が
  // 直接載り、原因特定が速くなる（Modulith の verify() 出力はモジュール粒度で集約される）。
  //
  // 公開面:
  //   - auth:          auth.api
  //   - organization:  organization.application.port.in (dto サブパッケージ含む)
  //   - user:          user.application.port.in (dto サブパッケージ含む)
  //   - master:        master.application.port.in (dto サブパッケージ含む)
  //   - application:   application.application.port.in + application.application.event
  //   - notification:  notification.application.port.in (dto サブパッケージ含む)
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
      hexagonalInternals("organization");

  /** organization モジュールの内部実装は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule organization_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("..organization..")
          .should()
          .dependOnClassesThat(organizationInternals);

  private static final DescribedPredicate<JavaClass> userInternals = hexagonalInternals("user");

  /** user モジュールの内部実装は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule user_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("..user..")
          .should()
          .dependOnClassesThat(userInternals);

  private static final DescribedPredicate<JavaClass> masterInternals = hexagonalInternals("master");

  /** master モジュールの内部実装は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule master_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("..master..")
          .should()
          .dependOnClassesThat(masterInternals);

  // application モジュールはトップレベル名も "application" のため、フルパッケージ名で指定する。
  // 他の 4 モジュールと違い event も公開面として除外するため、hexagonalInternals() を使わず手書きする。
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
      hexagonalInternals("notification");

  /** notification モジュールの内部実装は他モジュールから参照されてはならない。 */
  @ArchTest
  static final ArchRule notification_internals_should_not_be_accessed_from_other_modules =
      noClasses()
          .that()
          .resideOutsideOfPackages("..notification..")
          .should()
          .dependOnClassesThat(notificationInternals);

  /** Presenter クラスは application/presenter/ 配下にのみ配置すること。 */
  @ArchTest
  static final ArchRule presenters_should_reside_in_application_presenter_package =
      classes()
          .that()
          .haveSimpleNameEndingWith("Presenter")
          .should()
          .resideInAPackage("..application.presenter..")
          .allowEmptyShould(true);

  /**
   * Hexagonal モジュールの内部実装（domain / adapter / application のうち port.in 以外）を表す述語を生成する。
   *
   * <p>公開面は {@code port.in}（{@code port.in.dto} サブパッケージを含む）のみ。この工場メソッドは 4 モジュール （organization /
   * user / master / notification）で共通の構造を一元化する。{@code application} モジュールは event
   * 名義の公開もあるため、別途手書きで述語を定義する。
   */
  private static DescribedPredicate<JavaClass> hexagonalInternals(String module) {
    return resideInAnyPackage(
            ".." + module + ".domain..",
            ".." + module + ".adapter..",
            ".." + module + ".application..")
        .and(not(resideInAPackage(".." + module + ".application.port.in..")));
  }
}
