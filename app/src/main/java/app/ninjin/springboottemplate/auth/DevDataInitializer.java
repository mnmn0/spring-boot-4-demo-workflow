package app.ninjin.springboottemplate.auth;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** 開発環境向けに初期ユーザーを自動作成する。本番環境では無効。 */
@Component
@Profile("!production")
@RequiredArgsConstructor
class DevDataInitializer implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(DevDataInitializer.class);

  private final AuthUserMapper authUserMapper;
  private final PasswordEncoder passwordEncoder;

  @Override
  public void run(ApplicationArguments args) {
    createUserIfNotExists("Admin User", "admin@example.com", "password", "ADMIN");
    createUserIfNotExists("Test User", "user@example.com", "password", "USER");
  }

  private void createUserIfNotExists(String name, String email, String rawPassword, String role) {
    AuthUser existing = authUserMapper.findByEmail(email);
    if (existing != null) {
      if (!existing.role().equals(role)) {
        authUserMapper.updateRole(email, role);
        log.info("Dev user role updated: {} (role: {})", email, role);
      }
      return;
    }
    String hash = passwordEncoder.encode(rawPassword);
    if (hash == null) {
      throw new IllegalStateException("PasswordEncoder returned null");
    }
    authUserMapper.insertWithPassword(name, email, hash, role);
    log.info("Dev user created: {} / password (role: {})", email, role);
  }
}
