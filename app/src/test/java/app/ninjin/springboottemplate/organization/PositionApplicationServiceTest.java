package app.ninjin.springboottemplate.organization;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import app.ninjin.springboottemplate.organization.application.PositionApplicationService;
import app.ninjin.springboottemplate.organization.application.port.in.dto.PositionDto;
import app.ninjin.springboottemplate.organization.application.port.out.PositionRepository;
import app.ninjin.springboottemplate.organization.domain.Position;
import app.ninjin.springboottemplate.organization.domain.PositionNotFoundException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PositionApplicationServiceTest {

  @Mock PositionRepository positionRepository;

  @InjectMocks PositionApplicationService positionService;

  private static final OffsetDateTime NOW = OffsetDateTime.now();

  private Position pos(Long id, String name, int level) {
    return new Position(id, name, level, NOW, NOW);
  }

  @Test
  @DisplayName("全件取得でリポジトリの結果を DTO に変換して返すこと")
  void findAll_returns_all() {
    var positions = List.of(pos(1L, "社長", 1));
    given(positionRepository.findAll()).willReturn(positions);

    var result = positionService.findAll();

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().name()).isEqualTo("社長");
    assertThat(result.getFirst()).isInstanceOf(PositionDto.class);
  }

  @Test
  @DisplayName("IDで役職を DTO に変換して取得できること")
  void findById_returns_position() {
    var position = pos(1L, "部長", 2);
    given(positionRepository.findById(1L)).willReturn(Optional.of(position));

    var result = positionService.findById(1L);

    assertThat(result).isPresent();
    assertThat(result.get().name()).isEqualTo("部長");
    assertThat(result.get()).isInstanceOf(PositionDto.class);
  }

  @Test
  @DisplayName("役職を作成できること")
  void create_inserts_and_returns() {
    given(positionRepository.insert("課長", 3)).willReturn(1L);
    given(positionRepository.findById(1L)).willReturn(Optional.of(pos(1L, "課長", 3)));

    var result = positionService.create("課長", 3);

    assertThat(result.name()).isEqualTo("課長");
    assertThat(result.level()).isEqualTo(3);
  }

  @Test
  @DisplayName("役職を更新できること")
  void update_changes_name_and_level() {
    given(positionRepository.findById(1L)).willReturn(Optional.of(pos(1L, "旧名", 3)));
    given(positionRepository.findById(1L))
        .willReturn(Optional.of(pos(1L, "旧名", 3)))
        .willReturn(Optional.of(pos(1L, "新名", 4)));

    var result = positionService.update(1L, "新名", 4);

    assertThat(result.name()).isEqualTo("新名");
    then(positionRepository).should().update(1L, "新名", 4);
  }

  @Test
  @DisplayName("存在しない役職を更新しようとすると例外が発生すること")
  void update_throws_when_not_found() {
    given(positionRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> positionService.update(99L, "名前", 1))
        .isInstanceOf(PositionNotFoundException.class);
  }

  @Test
  @DisplayName("役職を削除できること")
  void delete_removes_position() {
    given(positionRepository.findById(1L)).willReturn(Optional.of(pos(1L, "部長", 2)));

    positionService.delete(1L);

    then(positionRepository).should().delete(1L);
  }

  @Test
  @DisplayName("存在しない役職を削除しようとすると例外が発生すること")
  void delete_throws_when_not_found() {
    given(positionRepository.findById(99L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> positionService.delete(99L))
        .isInstanceOf(PositionNotFoundException.class);
  }
}
