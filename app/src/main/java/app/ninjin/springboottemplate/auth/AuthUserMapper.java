package app.ninjin.springboottemplate.auth;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

@Mapper
interface AuthUserMapper {

  @Nullable AuthUser findByEmail(String email);

  void insertWithPassword(
      @Param("name") String name,
      @Param("email") String email,
      @Param("passwordHash") String passwordHash);
}
