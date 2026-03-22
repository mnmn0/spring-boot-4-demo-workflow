package app.ninjin.springboottemplate.organization.domain;

public class PositionNotFoundException extends RuntimeException {

  public PositionNotFoundException(Long id) {
    super("役職が見つかりません: id=" + id);
  }
}
