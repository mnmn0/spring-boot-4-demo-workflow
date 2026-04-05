package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.domain.ApplicationType;
import java.util.List;
import java.util.Optional;

/** 申請種別の参照系ユースケースを定義するインターフェース。 */
public interface ApplicationTypeQueryUseCase {

  /** すべての申請種別を取得する。 */
  List<ApplicationType> findAll();

  /** 有効な申請種別のみ取得する。 */
  List<ApplicationType> findAllEnabled();

  /** 指定された ID の申請種別を取得する。 */
  Optional<ApplicationType> findById(Long id);
}
