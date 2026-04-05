package app.ninjin.springboottemplate.auth;

import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

/**
 * ユーザー ID を保持するカスタム {@link org.springframework.security.core.userdetails.UserDetails}。
 *
 * <p>Spring Security の標準 {@link User} を拡張し、DB 上のユーザー ID をプリンシパルに載せる。 Controller が認証情報から直接ユーザー ID
 * を取得できるようにすることで、email → ID の再検索を不要にする。
 */
public class AuthUserDetails extends User {

  private final Long userId;

  public AuthUserDetails(
      Long userId,
      String email,
      String password,
      boolean enabled,
      Collection<? extends GrantedAuthority> authorities) {
    super(email, password, enabled, true, true, true, authorities);
    this.userId = userId;
  }

  /**
   * DB 上のユーザー ID を返す。
   *
   * @return ユーザー ID
   */
  public Long getUserId() {
    return userId;
  }
}
