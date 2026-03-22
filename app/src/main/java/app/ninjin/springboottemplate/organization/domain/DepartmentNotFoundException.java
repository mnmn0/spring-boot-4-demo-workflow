package app.ninjin.springboottemplate.organization.domain;

public class DepartmentNotFoundException extends RuntimeException {

  public DepartmentNotFoundException(Long id) {
    super("部署が見つかりません: id=" + id);
  }
}
