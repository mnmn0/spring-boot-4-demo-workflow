package app.ninjin.springboottemplate.auth;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** SecurityContext からログイン済みユーザーの情報を取得するユーティリティ。 */
@Component
public class AuthenticatedUserHolder {

  /**
   * 現在ログイン中のユーザーのメールアドレスを返す。
   *
   * @return メールアドレス
   * @throws IllegalStateException 未認証または匿名ユーザーの場合
   */
  public String getCurrentUserEmail() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || auth instanceof AnonymousAuthenticationToken) {
      throw new IllegalStateException("No authenticated user in SecurityContext");
    }
    return auth.getName();
  }
}
