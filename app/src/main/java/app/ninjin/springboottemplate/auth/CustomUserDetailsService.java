package app.ninjin.springboottemplate.auth;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
class CustomUserDetailsService implements UserDetailsService {

  private final AuthUserMapper authUserMapper;

  CustomUserDetailsService(AuthUserMapper authUserMapper) {
    this.authUserMapper = authUserMapper;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    var authUser = authUserMapper.findByEmail(username);
    if (authUser == null) {
      throw new UsernameNotFoundException("User not found");
    }
    return User.withUsername(authUser.email())
        .password(authUser.passwordHash())
        .authorities(List.of(new SimpleGrantedAuthority("ROLE_USER")))
        .build();
  }
}
