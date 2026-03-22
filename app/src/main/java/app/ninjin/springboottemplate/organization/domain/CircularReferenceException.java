package app.ninjin.springboottemplate.organization.domain;

public class CircularReferenceException extends RuntimeException {

  public CircularReferenceException() {
    super("循環参照が検出されました");
  }
}
