package app.ninjin.springboottemplate.auth.api;

import app.ninjin.springboottemplate.auth.AuthUserDetails;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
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
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || auth instanceof AnonymousAuthenticationToken) {
      throw new IllegalStateException("No authenticated user in SecurityContext");
    }
    return auth.getName();
  }

  /**
   * 現在ログイン中のユーザーの DB 上の ID を返す。
   *
   * <p>無効化ユーザーの拒否は {@code ActiveUserCheckFilter} が担うため、ここでは enabled チェックを行わない。
   *
   * @return ユーザー ID
   * @throws IllegalStateException 未認証、匿名ユーザー、またはプリンシパルが AuthUserDetails でない場合
   */
  public Long getCurrentUserId() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || auth instanceof AnonymousAuthenticationToken) {
      throw new IllegalStateException("No authenticated user in SecurityContext");
    }
    if (!(auth.getPrincipal() instanceof AuthUserDetails details)) {
      throw new IllegalStateException("Principal is not AuthUserDetails");
    }
    return details.getUserId();
  }

  /**
   * 現在ログイン中のユーザーが管理者権限を持つかどうかを返す。
   *
   * @return 管理者の場合 true
   */
  public boolean isCurrentUserAdmin() {
    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null) {
      return false;
    }
    return auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
  }
}
