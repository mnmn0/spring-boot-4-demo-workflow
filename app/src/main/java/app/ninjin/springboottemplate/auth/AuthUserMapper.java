package app.ninjin.springboottemplate.auth;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** 認証用のユーザーデータアクセス。users テーブルから認証に必要な情報のみ取得する。 */
@Mapper
public interface AuthUserMapper {

  /**
   * メールアドレスでユーザーを検索する。見つからない場合は {@code null} を返す。
   *
   * @param email 検索するメールアドレス
   * @return 該当するユーザー情報。見つからない場合は {@code null}
   */
  @Nullable AuthUser findByEmail(String email);

  /**
   * ユーザーをパスワードハッシュ・ロール付きで登録する。
   *
   * @param name ユーザー名
   * @param email メールアドレス
   * @param passwordHash BCrypt でハッシュ化されたパスワード
   * @param role ユーザーのロール（{@code ADMIN} / {@code USER}）
   */
  void insertWithPassword(
      @Param("name") String name,
      @Param("email") String email,
      @Param("passwordHash") String passwordHash,
      @Param("role") String role);

  /**
   * ユーザーのロールを更新する。
   *
   * @param email 対象ユーザーのメールアドレス
   * @param role 新しいロール（{@code ADMIN} / {@code USER}）
   */
  void updateRole(@Param("email") String email, @Param("role") String role);
}
