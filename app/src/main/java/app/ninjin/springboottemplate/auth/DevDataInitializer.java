package app.ninjin.springboottemplate.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!production")
class DevDataInitializer implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(DevDataInitializer.class);

  private final AuthUserMapper authUserMapper;
  private final PasswordEncoder passwordEncoder;

  DevDataInitializer(AuthUserMapper authUserMapper, PasswordEncoder passwordEncoder) {
    this.authUserMapper = authUserMapper;
    this.passwordEncoder = passwordEncoder;
  }

  @Override
  public void run(ApplicationArguments args) {
    if (authUserMapper.findByEmail("admin@example.com") != null) {
      return;
    }
    var hash = passwordEncoder.encode("password");
    if (hash == null) {
      throw new IllegalStateException("PasswordEncoder returned null");
    }
    authUserMapper.insertWithPassword("Admin User", "admin@example.com", hash);
    log.info("Dev user created: admin@example.com / password");
  }
}
