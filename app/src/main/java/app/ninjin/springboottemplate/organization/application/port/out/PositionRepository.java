package app.ninjin.springboottemplate.organization.application.port.out;

import app.ninjin.springboottemplate.organization.domain.Position;
import java.util.List;
import java.util.Optional;

/** 役職の永続化を担うリポジトリポート。 */
public interface PositionRepository {

  /** すべての役職を取得する。 */
  List<Position> findAll();

  /** 指定された ID の役職を取得する。 */
  Optional<Position> findById(Long id);

  /** 新しい役職を挿入し、生成された ID を返す。 */
  Long insert(String name, int level);

  /** 役職の情報を更新する。 */
  void update(Long id, String name, int level);

  /** 指定された ID の役職を削除する。 */
  void delete(Long id);
}
