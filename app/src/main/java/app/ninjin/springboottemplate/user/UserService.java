package app.ninjin.springboottemplate.user;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  private final UserMapper userMapper;

  UserService(UserMapper userMapper) {
    this.userMapper = userMapper;
  }

  public List<User> findAll() {
    return userMapper.findAll();
  }

  public Optional<User> findById(Long id) {
    return Optional.ofNullable(userMapper.findById(id));
  }
}
