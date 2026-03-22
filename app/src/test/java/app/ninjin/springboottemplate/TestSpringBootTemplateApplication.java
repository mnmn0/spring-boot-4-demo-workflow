package app.ninjin.springboottemplate;

import org.springframework.boot.SpringApplication;

public class TestSpringBootTemplateApplication {

  public static void main(String[] args) {
    SpringApplication.from(SpringBootTemplateApplication::main)
        .with(TestcontainersConfiguration.class)
        .run(addDevProfile(args));
  }

  private static String[] addDevProfile(String[] args) {
    String[] newArgs = new String[args.length + 1];
    System.arraycopy(args, 0, newArgs, 0, args.length);
    newArgs[args.length] = "--spring.profiles.active=dev";
    return newArgs;
  }
}
