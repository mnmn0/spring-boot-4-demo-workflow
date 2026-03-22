package app.ninjin.springboottemplate.organization;

import static org.assertj.core.api.Assertions.assertThat;

import app.ninjin.springboottemplate.TestcontainersConfiguration;
import app.ninjin.springboottemplate.organization.application.port.out.PositionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class PositionRepositoryTest {

  @Autowired PositionRepository positionRepository;

  @Test
  @DisplayName("役職を登録して全件取得できること")
  void insert_and_findAll() {
    var id = positionRepository.insert("部長", 2);

    var positions = positionRepository.findAll();

    assertThat(positions).anyMatch(p -> p.id().equals(id) && p.name().equals("部長"));
  }

  @Test
  @DisplayName("IDで役職を取得できること")
  void findById_returns_position_when_found() {
    var id = positionRepository.insert("課長", 3);

    var result = positionRepository.findById(id);

    assertThat(result).isPresent();
    assertThat(result.get().name()).isEqualTo("課長");
    assertThat(result.get().level()).isEqualTo(3);
  }

  @Test
  @DisplayName("存在しないIDを指定した場合、空のOptionalを返すこと")
  void findById_returns_empty_when_not_found() {
    assertThat(positionRepository.findById(99999L)).isEmpty();
  }

  @Test
  @DisplayName("役職名とレベルを更新できること")
  void update_changes_name_and_level() {
    var id = positionRepository.insert("旧名", 3);

    positionRepository.update(id, "新名", 4);

    var updated = positionRepository.findById(id);
    assertThat(updated).isPresent();
    assertThat(updated.get().name()).isEqualTo("新名");
    assertThat(updated.get().level()).isEqualTo(4);
  }

  @Test
  @DisplayName("役職を削除できること")
  void delete_removes_position() {
    var id = positionRepository.insert("削除対象", 5);

    positionRepository.delete(id);

    assertThat(positionRepository.findById(id)).isEmpty();
  }
}
