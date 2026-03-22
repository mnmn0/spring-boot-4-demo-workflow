package app.ninjin.springboottemplate.auth;

import org.apache.ibatis.annotations.Mapper;
import org.jspecify.annotations.Nullable;

@Mapper
interface AuthUserMapper {

  @Nullable AuthUser findByEmail(String email);
}
