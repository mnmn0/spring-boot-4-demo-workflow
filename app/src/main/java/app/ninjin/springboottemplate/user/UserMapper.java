package app.ninjin.springboottemplate.user;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.jspecify.annotations.Nullable;

@Mapper
public interface UserMapper {

  List<User> findAll();

  @Nullable User findById(Long id);

  void insert(@Param("name") String name, @Param("email") String email);
}
