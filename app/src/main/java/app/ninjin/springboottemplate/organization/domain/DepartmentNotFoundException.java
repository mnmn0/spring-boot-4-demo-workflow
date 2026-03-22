package app.ninjin.springboottemplate.organization.domain;

/** 指定された ID の部署が見つからない場合にスローされる例外。 */
public class DepartmentNotFoundException extends RuntimeException {

  public DepartmentNotFoundException(Long id) {
    super("部署が見つかりません: id=" + id);
  }
}
