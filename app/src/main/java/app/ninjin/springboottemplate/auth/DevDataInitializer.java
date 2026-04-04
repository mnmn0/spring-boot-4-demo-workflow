package app.ninjin.springboottemplate.auth;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 開発環境向けに初期ユーザーを自動作成する。本番環境では無効。 */
@Component
@Profile({"dev", "local"})
@RequiredArgsConstructor
class DevDataInitializer implements ApplicationRunner {

  private static final Logger log = LoggerFactory.getLogger(DevDataInitializer.class);

  private final AuthUserMapper authUserMapper;

  @Override
  public void run(ApplicationArguments args) {
    createUserIfNotExists("Admin User", "admin@example.com", "ADMIN");
    createUserIfNotExists("Test User", "user@example.com", "USER");
  }

  /**
   * ユーザーが未登録なら新規作成する。
   *
   * @param name ユーザー名
   * @param email メールアドレス
   * @param role ユーザーのロール（{@code ADMIN} / {@code USER}）
   */
  private void createUserIfNotExists(String name, String email, String role) {
    AuthUser existing = authUserMapper.findByEmail(email);
    if (existing != null) {
      return;
    }
    authUserMapper.insert(name, email, role);
    log.info("Dev user created: {} (role: {})", email, role);
  }
}
