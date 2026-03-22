package app.ninjin.springboottemplate.organization.domain;

public class HasChildDepartmentsException extends RuntimeException {

  public HasChildDepartmentsException(Long id) {
    super("子部署が存在するため削除できません: id=" + id);
  }
}
