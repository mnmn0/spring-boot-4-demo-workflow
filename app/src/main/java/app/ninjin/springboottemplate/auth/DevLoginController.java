package app.ninjin.springboottemplate.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * ローカル開発用の簡易ログインコントローラー。
 *
 * <p>{@code local} プロファイルでのみ有効。マジックリンクを使わず、 メールアドレスを指定するだけで即座にセッションを作成する。
 */
@Controller
@Profile("local")
@RequiredArgsConstructor
class DevLoginController {

  private final AuthUserMapper authUserMapper;
  private final SecurityContextRepository securityContextRepository;
  private final SecurityContextHolderStrategy securityContextHolderStrategy =
      SecurityContextHolder.getContextHolderStrategy();

  /**
   * 指定されたメールアドレスのユーザーとして即座にログインする。
   *
   * @param email ログイン対象のメールアドレス
   */
  @PostMapping("/login/dev")
  String devLogin(
      @RequestParam String email, HttpServletRequest request, HttpServletResponse response) {
    AuthUser authUser = authUserMapper.findByEmail(email);
    if (authUser == null || !authUser.enabled()) {
      return "redirect:/login?error";
    }

    request.changeSessionId();
    List<SimpleGrantedAuthority> authorities =
        List.of(new SimpleGrantedAuthority("ROLE_" + authUser.role()));
    AuthUserDetails principal =
        new AuthUserDetails(authUser.id(), authUser.email(), "", authUser.enabled(), authorities);
    SecurityContext context = securityContextHolderStrategy.createEmptyContext();
    UsernamePasswordAuthenticationToken authentication =
        UsernamePasswordAuthenticationToken.authenticated(principal, null, authorities);
    context.setAuthentication(authentication);
    securityContextHolderStrategy.setContext(context);
    securityContextRepository.saveContext(context, request, response);

    return "redirect:/applications";
  }
}
