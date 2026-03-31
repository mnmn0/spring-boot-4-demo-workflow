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
  static final ArchRule services_should_not_depend_on_controllers =
      noClasses()
          .that()
          .resideInAPackage("..service..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..controller..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule repositories_should_not_depend_on_services_or_controllers =
      noClasses()
          .that()
          .resideInAPackage("..repository..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..service..", "..controller..")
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
