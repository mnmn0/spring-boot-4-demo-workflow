package app.ninjin.springboottemplate.organization.domain;

/** 部署の親子関係で循環参照が検出された場合にスローされる例外。 */
public class CircularReferenceException extends RuntimeException {

  public CircularReferenceException() {
    super("循環参照が検出されました");
  }
}
