package app.ninjin.springboottemplate.organization.domain;

/** 子部署が存在する部署を削除しようとした場合にスローされる例外。 */
public class HasChildDepartmentsException extends RuntimeException {

  public HasChildDepartmentsException(Long id) {
    super("子部署が存在するため削除できません: id=" + id);
  }
}
