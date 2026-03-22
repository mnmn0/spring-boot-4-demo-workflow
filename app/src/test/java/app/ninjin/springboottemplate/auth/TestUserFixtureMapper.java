package app.ninjin.springboottemplate.auth;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
interface TestUserFixtureMapper {

  void insertUser(
      @Param("name") String name,
      @Param("email") String email,
      @Param("passwordHash") String passwordHash);
}
