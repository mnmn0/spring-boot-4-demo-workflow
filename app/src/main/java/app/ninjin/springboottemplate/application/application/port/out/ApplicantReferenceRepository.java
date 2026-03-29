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

  /**
   * メールアドレスからユーザー ID を取得する（有効なユーザーのみ）。
   *
   * @param email メールアドレス
   * @return ユーザー ID（存在しない場合は空）
   */
  Optional<Long> findUserIdByEmail(String email);

  /**
   * 指定された ID のユーザー参照を取得する（有効なユーザーのみ）。
   *
   * @param userId ユーザー ID
   * @return ユーザー参照（存在しない場合は空）
   */
  Optional<UserReference> findUserById(Long userId);

  /**
   * 指定された ID のユーザー名を取得する。
   *
   * @param userId ユーザー ID
   * @return ユーザー名（存在しない場合は空）
   */
  Optional<String> findUserNameById(Long userId);

  /**
   * 指定された部署に所属するユーザー一覧を取得する（有効なユーザーのみ）。
   *
   * @param departmentId 部署 ID
   * @return ユーザー参照のリスト
   */
  List<UserReference> findUsersByDepartmentId(Long departmentId);

  /**
   * 指定された ID の部署参照を取得する。
   *
   * @param departmentId 部署 ID
   * @return 部署参照（存在しない場合は空）
   */
  Optional<DepartmentReference> findDepartmentById(Long departmentId);

  /**
   * 指定された ID の役職参照を取得する。
   *
   * @param positionId 役職 ID
   * @return 役職参照（存在しない場合は空）
   */
  Optional<PositionReference> findPositionById(Long positionId);

  /**
   * 有効なユーザーの参照を全件返す（画面の選択肢表示用）。
   *
   * @return ユーザー参照のリスト
   */
  List<UserReference> findAllEnabledUsers();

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
