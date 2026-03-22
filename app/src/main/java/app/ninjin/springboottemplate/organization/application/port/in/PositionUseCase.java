package app.ninjin.springboottemplate.organization.application.port.in;

import app.ninjin.springboottemplate.organization.domain.Position;
import java.util.List;
import java.util.Optional;

/** 役職に関するユースケースを定義するインターフェース。 */
public interface PositionUseCase {

  /** すべての役職を取得する。 */
  List<Position> findAll();

  /** 指定された ID の役職を取得する。 */
  Optional<Position> findById(Long id);

  /** 新しい役職を作成する。 */
  Position create(String name, int level);

  /** 役職の情報を更新する。 */
  Position update(Long id, String name, int level);

  /** 指定された ID の役職を削除する。 */
  void delete(Long id);
}
