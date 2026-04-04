package app.ninjin.springboottemplate.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * マジックリンク認証のコントローラー。
 *
 * <p>認証フロー:
 *
 * <ol>
 *   <li>{@code GET /login} — メールアドレス入力画面
 *   <li>{@code POST /login/magic-link} — マジックリンク発行（常に「送信しました」画面へ）
 *   <li>{@code GET /login/verify?token=xxx} — トークン確認画面（ボタン表示）
 *   <li>{@code POST /login/verify} — トークン消費 → セッション作成 → ホームへリダイレクト
 * </ol>
 */
@Controller
@RequiredArgsConstructor
class LoginController {

  private final MagicLinkService magicLinkService;
  private final SecurityContextRepository securityContextRepository;
  private final Environment environment;
  private final SecurityContextHolderStrategy securityContextHolderStrategy =
      SecurityContextHolder.getContextHolderStrategy();

  /** ログイン画面（メールアドレス入力フォーム）を返す。 */
  @GetMapping("/login")
  String login(Model model) {
    boolean localProfile = List.of(environment.getActiveProfiles()).contains("local");
    model.addAttribute("localProfile", localProfile);
    return "login";
  }

  /**
   * マジックリンクを発行し、常に「送信しました」画面へリダイレクトする。
   *
   * <p>メールアドレスが存在しない場合も同じレスポンスを返す（列挙防止）。
   */
  @PostMapping("/login/magic-link")
  String requestMagicLink(@Valid MagicLinkRequestCommand command) {
    magicLinkService.requestMagicLink(command.email());
    return "redirect:/login?sent";
  }

  /**
   * トークン確認画面を表示する。
   *
   * <p>メールスキャナ対策のため、GET ではトークンを消費せず確認画面のみ表示する。 ユーザーが「ログイン」ボタンを押すと POST /login/verify で消費される。
   */
  @GetMapping("/login/verify")
  String showVerifyPage(
      @RequestParam @jakarta.validation.constraints.Size(max = 64) String token, Model model) {
    model.addAttribute("token", token);
    return "login-verify";
  }

  /**
   * トークンを消費してセッションを作成し、ホーム画面へリダイレクトする。
   *
   * <p>トークンが無効・期限切れ・使用済みの場合はログイン画面へリダイレクトする。
   */
  @PostMapping("/login/verify")
  String verifyToken(
      @RequestParam String token, HttpServletRequest request, HttpServletResponse response) {
    try {
      AuthUser authUser = magicLinkService.verifyToken(token);
      createSession(authUser, request, response);
      return "redirect:/applications";
    } catch (InvalidTokenException e) {
      return "redirect:/login?tokenError";
    }
  }

  private void createSession(
      AuthUser authUser, HttpServletRequest request, HttpServletResponse response) {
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
  }
}
