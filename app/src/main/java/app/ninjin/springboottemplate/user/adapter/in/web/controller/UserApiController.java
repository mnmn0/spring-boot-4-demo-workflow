package app.ninjin.springboottemplate.user.adapter.in.web.controller;

import app.ninjin.springboottemplate.user.adapter.in.web.support.UserResponse;
import app.ninjin.springboottemplate.user.application.port.in.UserUseCase;
import app.ninjin.springboottemplate.user.application.port.in.dto.UserListItem;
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

  private final UserUseCase userUseCase;

  /** 全ユーザーを一覧で返す。 */
  @GetMapping
  List<UserListItem> findAll() {
    return userUseCase.findAll();
  }

  /**
   * IDを指定してユーザーを取得する。
   *
   * @param id ユーザーID
   * @return ユーザー情報。見つからない場合は 404
   */
  @GetMapping("/{id}")
  ResponseEntity<UserResponse> findById(@PathVariable Long id) {
    return userUseCase
        .findById(id)
        .map(UserResponse::from)
        .map(ResponseEntity::ok)
        .orElse(ResponseEntity.notFound().build());
  }
}
