package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.application.port.in.dto.applicationtype.ApplicationTypeDto;
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/** 申請種別に関するユースケースを定義するインターフェース。 */
public interface ApplicationTypeUseCase {

  /** すべての申請種別を取得する。 */
  List<ApplicationTypeDto> findAll();

  /** 有効な申請種別のみ取得する。 */
  List<ApplicationTypeDto> findAllEnabled();

  /** 指定された ID の申請種別を取得する。 */
  Optional<ApplicationTypeDto> findById(Long id);

  /** 新しい申請種別を作成する。 */
  ApplicationTypeDto create(String name, @Nullable String description);

  /** 申請種別の情報を更新する。 */
  ApplicationTypeDto update(Long id, String name, @Nullable String description);

  /** 申請種別の有効/無効を切り替える。 */
  ApplicationTypeDto toggleEnabled(Long id);
}
