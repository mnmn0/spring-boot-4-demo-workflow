package app.ninjin.springboottemplate.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

/** Spring Security の認証・認可設定。マジックリンク認証、ログアウトを構成する。 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

  /** セッションベースの SecurityContextRepository を提供する。 */
  @Bean
  SecurityContextRepository securityContextRepository() {
    return new HttpSessionSecurityContextRepository();
  }

  /** 認証済みリクエストごとにユーザーの有効状態を DB で再検証するフィルタ。 */
  @Bean
  ActiveUserCheckFilter activeUserCheckFilter(AuthUserMapper authUserMapper) {
    return new ActiveUserCheckFilter(authUserMapper);
  }

  /**
   * セキュリティフィルターチェーンを構成する。
   *
   * <p>認可ルール:
   *
   * <ul>
   *   <li>ヘルスチェック・ログイン関連・静的リソースは未認証でアクセス可
   *   <li>{@code /users/**} および {@code /api/users/**} は ADMIN ロール必須
   *   <li>その他は認証済みユーザーのみアクセス可
   * </ul>
   */
  @Bean
  SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      SecurityContextRepository securityContextRepository,
      ActiveUserCheckFilter activeUserCheckFilter)
      throws Exception {
    return http.addFilterBefore(activeUserCheckFilter, UsernamePasswordAuthenticationFilter.class)
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(
                        "/actuator/health",
                        "/login",
                        "/login/magic-link",
                        "/login/verify",
                        "/login/dev",
                        "/css/**",
                        "/js/**")
                    .permitAll()
                    .requestMatchers("/users/**", "/api/users/**")
                    .hasRole("ADMIN")
                    .anyRequest()
                    .authenticated())
        .formLogin(AbstractHttpConfigurer::disable)
        .exceptionHandling(
            ex -> ex.authenticationEntryPoint(new LoginUrlAuthenticationEntryPoint("/login")))
        .securityContext(context -> context.securityContextRepository(securityContextRepository))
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
