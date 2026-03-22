package app.ninjin.springboottemplate.auth;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** 認証用のユーザーデータアクセス。users テーブルから認証に必要な情報のみ取得する。 */
@Mapper
interface AuthUserMapper {

  /** メールアドレスでユーザーを検索する。見つからない場合は {@code null} を返す。 */
  @Nullable AuthUser findByEmail(String email);

  /** ユーザーをパスワードハッシュ・ロール付きで登録する。 */
  void insertWithPassword(
      @Param("name") String name,
      @Param("email") String email,
      @Param("passwordHash") String passwordHash,
      @Param("role") String role);

  /** ユーザーのロールを更新する。 */
  void updateRole(@Param("email") String email, @Param("role") String role);
}
