package app.ninjin.springboottemplate.auth;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/** DB からユーザー情報を取得し、Spring Security の {@link UserDetails} に変換するサービス。 */
@Service
@RequiredArgsConstructor
class CustomUserDetailsService implements UserDetailsService {

  private final AuthUserMapper authUserMapper;

  /**
   * メールアドレスでユーザーを検索し、{@link UserDetails} を返す。
   *
   * @param username メールアドレス
   * @return 認証用ユーザー情報（DB のロールに基づく権限付き）
   * @throws UsernameNotFoundException ユーザーが見つからない場合
   */
  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    AuthUser authUser = authUserMapper.findByEmail(username);
    if (authUser == null) {
      throw new UsernameNotFoundException("User not found");
    }
    return User.withUsername(authUser.email())
        .password(authUser.passwordHash())
        .disabled(!authUser.enabled())
        .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + authUser.role())))
        .build();
  }
}
