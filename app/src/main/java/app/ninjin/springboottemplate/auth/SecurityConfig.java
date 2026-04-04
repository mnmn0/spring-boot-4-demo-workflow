package app.ninjin.springboottemplate.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/** Spring Security の認証・認可設定。フォームログイン、ログアウト、BCrypt を構成する。 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  /** BCrypt パスワードエンコーダーを提供する。 */
  @Bean
  PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * セキュリティフィルターチェーンを構成する。
   *
   * <p>認可ルール:
   *
   * <ul>
   *   <li>ヘルスチェック・ログイン・静的リソースは未認証でアクセス可
   *   <li>{@code /users/**} および {@code /api/users/**} は ADMIN ロール必須
   *   <li>その他は認証済みユーザーのみアクセス可
   * </ul>
   */
  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http.authorizeHttpRequests(
            auth ->
                auth.requestMatchers("/actuator/health", "/login", "/css/**", "/js/**")
                    .permitAll()
                    .requestMatchers("/users/**", "/api/users/**")
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated())
        .formLogin(
            form ->
                form.loginPage("/login")
                    .defaultSuccessUrl("/applications", true)
                    .failureUrl("/login?error")
                    .permitAll())
        .logout(
            logout ->
                logout
                    .logoutUrl("/logout")
                    .logoutSuccessUrl("/login?logout")
                    .invalidateHttpSession(true)
                    .deleteCookies("JSESSIONID"))
        .build();
  }
}
