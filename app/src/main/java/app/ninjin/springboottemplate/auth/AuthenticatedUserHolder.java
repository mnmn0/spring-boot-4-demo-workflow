package app.ninjin.springboottemplate.auth;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedUserHolder {

  public String getCurrentUserEmail() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    if (auth == null || auth instanceof AnonymousAuthenticationToken) {
      throw new IllegalStateException("No authenticated user in SecurityContext");
    }
    return auth.getName();
  }
}
