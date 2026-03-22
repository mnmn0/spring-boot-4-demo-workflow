package app.ninjin.springboottemplate.user;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** ユーザー情報のREST APIコントローラー。 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserApiController {

  private final UserService userService;

  @GetMapping
  List<UserListItem> findAll() {
    return userService.findAll();
  }

  @GetMapping("/{id}")
  ResponseEntity<UserResponse> findById(@PathVariable Long id) {
    return userService
        .findById(id)
        .map(UserResponse::from)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }
}
