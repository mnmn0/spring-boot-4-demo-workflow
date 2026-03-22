package app.ninjin.springboottemplate.auth;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** ログイン画面を表示するコントローラー。認証処理自体は Spring Security が担当する。 */
@Controller
class LoginController {

  /** ログイン画面を返す。 */
  @GetMapping("/login")
  String login() {
    return "login";
  }
}
