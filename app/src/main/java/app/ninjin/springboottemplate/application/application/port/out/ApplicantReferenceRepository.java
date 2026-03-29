package app.ninjin.springboottemplate.application.application.port.out;

import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * 申請者・ユーザー・組織参照のための出力ポート。application モジュールがユーザー・部署・役職テーブルを疎結合で参照するために使用する。
 *
 * <p>ルート解決に必要なユーザー・部署・役職情報を提供する。
 */
public interface ApplicantReferenceRepository {

  Optional<Long> findUserIdByEmail(String email);

  Optional<UserReference> findUserById(Long userId);

  Optional<String> findUserNameById(Long userId);

  List<UserReference> findUsersByDepartmentId(Long departmentId);

  Optional<DepartmentReference> findDepartmentById(Long departmentId);

  Optional<PositionReference> findPositionById(Long positionId);

  /**
   * ユーザー参照レコード。
   *
   * @param id ユーザー ID
   * @param name ユーザー名
   * @param departmentId 所属部署 ID
   * @param positionId 役職 ID
   */
  record UserReference(
      Long id, String name, @Nullable Long departmentId, @Nullable Long positionId) {}

  /**
   * 部署参照レコード。
   *
   * @param id 部署 ID
   * @param name 部署名
   * @param parentDepartmentId 親部署 ID
   */
  record DepartmentReference(Long id, String name, @Nullable Long parentDepartmentId) {}

  /**
   * 役職参照レコード。
   *
   * @param id 役職 ID
   * @param name 役職名
   * @param level 役職レベル
   */
  record PositionReference(Long id, String name, int level) {}
}
