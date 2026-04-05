package app.ninjin.springboottemplate.master.application.port.in;

import app.ninjin.springboottemplate.master.domain.ApplicationType;
import org.jspecify.annotations.Nullable;

/** 申請種別の更新系ユースケースを定義するインターフェース。 */
public interface ApplicationTypeCommandUseCase {

  /** 新しい申請種別を作成する。 */
  ApplicationType create(String name, @Nullable String description);

  /** 申請種別の情報を更新する。 */
  ApplicationType update(Long id, String name, @Nullable String description);

  /** 申請種別の有効/無効を切り替える。 */
  ApplicationType toggleEnabled(Long id);
}
