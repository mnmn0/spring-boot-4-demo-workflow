package app.ninjin.springboottemplate.organization.domain;

/** 指定された ID の役職が見つからない場合にスローされる例外。 */
public class PositionNotFoundException extends RuntimeException {

  public PositionNotFoundException(Long id) {
    super("役職が見つかりません: id=" + id);
  }
}
