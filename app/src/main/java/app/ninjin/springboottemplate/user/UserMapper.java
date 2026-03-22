package app.ninjin.springboottemplate.user;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

/** ユーザーテーブルへのMyBatisマッパー。 */
@Mapper
public interface UserMapper {

  List<UserListItem> findAllWithOrganization();

  @Nullable User findById(Long id);

  Long insert(
      @Param("name") String name,
      @Param("email") String email,
      @Param("passwordHash") String passwordHash,
      @Param("departmentId") @Nullable Long departmentId,
      @Param("positionId") @Nullable Long positionId,
      @Param("role") String role);

  void update(
      @Param("id") Long id,
      @Param("name") String name,
      @Param("email") String email,
      @Param("departmentId") @Nullable Long departmentId,
      @Param("positionId") @Nullable Long positionId,
      @Param("role") String role);

  void updatePassword(@Param("id") Long id, @Param("passwordHash") String passwordHash);

  void updateEnabled(@Param("id") Long id, @Param("enabled") boolean enabled);

  boolean existsByEmail(String email);

  boolean existsByEmailExcludingId(@Param("email") String email, @Param("id") Long id);
}
