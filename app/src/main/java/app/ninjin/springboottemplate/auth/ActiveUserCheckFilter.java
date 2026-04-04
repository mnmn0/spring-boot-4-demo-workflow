package app.ninjin.springboottemplate.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 認証済みリクエストごとにユーザーの有効状態を DB で再検証するフィルタ。
 *
 * <p>セッション中にユーザーが無効化された場合、次のリクエストで即座にアクセスを拒否する。
 */
@RequiredArgsConstructor
public class ActiveUserCheckFilter extends OncePerRequestFilter {

  private final AuthUserMapper authUserMapper;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth != null && auth.getPrincipal() instanceof AuthUserDetails details) {
      AuthUser dbUser = authUserMapper.findByEmail(details.getUsername());
      if (dbUser == null || !dbUser.enabled()) {
        SecurityContextHolder.clearContext();
        request.getSession().invalidate();
        response.sendRedirect("/login?disabled");
        return;
      }
    }

    filterChain.doFilter(request, response);
  }
}
