package app.ninjin.springboottemplate;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "app.ninjin.springboottemplate")
class ArchitectureTest {

  @ArchTest
  static final ArchRule domain_should_not_depend_on_spring_or_mybatis =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "org.springframework..",
              "org.apache.ibatis..",
              "jakarta.servlet..",
              "jakarta.validation..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule application_layer_should_not_depend_on_adapters =
      noClasses()
          .that()
          .resideInAPackage("..application..")
          .and()
          .resideOutsideOfPackage("..adapter..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule adapter_in_should_not_depend_on_adapter_out =
      noClasses()
          .that()
          .resideInAPackage("..adapter.in..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter.out..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule adapter_out_should_not_depend_on_adapter_in =
      noClasses()
          .that()
          .resideInAPackage("..adapter.out..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..adapter.in..")
          .allowEmptyShould(true);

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

  @ArchTest
  static final ArchRule only_auth_should_access_security_context_holder =
      noClasses()
          .that()
          .resideOutsideOfPackage("..auth..")
          .should()
          .dependOnClassesThat()
          .haveFullyQualifiedName("org.springframework.security.core.context.SecurityContextHolder")
          .allowEmptyShould(true);
}
